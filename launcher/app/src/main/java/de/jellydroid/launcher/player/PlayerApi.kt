package de.jellydroid.launcher.player

import de.jellydroid.launcher.jellyfin.JellyfinClient
import org.json.JSONArray
import org.json.JSONObject

/** Eine Ton- oder Untertitelspur aus Jellyfin (Index = Jellyfin-Stream-Index). */
data class Track(
    val index: Int,
    val label: String,
    val codec: String,
    val language: String?,
    val channels: Int = 0,
    val isDefault: Boolean = false,
    val isForced: Boolean = false,
    val isExternal: Boolean = false,
) {
    /** Bild-Untertitel (PGS, DVD) lassen sich nicht als Text holen. */
    val isImageSub: Boolean get() = codec in setOf("pgssub", "pgs", "dvdsub", "dvbsub", "vobsub", "hdmv_pgs_subtitle", "dvd_subtitle")
}

/** Trickplay-Kacheln für die Vorschau in der Zeitleiste (Jellyfin 10.9+). */
data class Trickplay(val width: Int, val height: Int, val tileW: Int, val tileH: Int, val count: Int, val intervalMs: Int)

data class Segment(val startMs: Long, val endMs: Long)

/** Alles, was der Player zu einem Titel wissen muss. */
data class PlayItem(
    val id: String,
    val type: String,
    val title: String,
    val line: String,
    val seriesId: String?,
    val seasonId: String?,
    val seasonNo: Int,
    val episodeNo: Int,
    val durationMs: Long,
    val resumeMs: Long,
    val image: String?,
    val trickplay: Trickplay?,
)

data class Episode(val id: String, val seasonNo: Int, val episodeNo: Int, val name: String, val runtimeMin: Int?, val played: Boolean, val progress: Float?, val image: String?)

/** Antwort von PlaybackInfo: wie gestreamt wird und welche Spuren es gibt. */
data class Source(
    val id: String,
    val playSessionId: String?,
    val url: String,
    val directPlay: Boolean,
    val container: String,
    val sizeBytes: Long,
    val bitrate: Long,
    val video: String,
    val videoWidth: Int,
    val videoHeight: Int,
    val tech: List<String>,
    val audio: List<Track>,
    val subs: List<Track>,
    val defaultAudio: Int,
    val defaultSub: Int,
    /** Für die Dateiinfo: Bildrate, Farbtiefe/Farbraum, Dateiname. */
    val frameRate: String = "",
    val colorDepth: String = "",
    val fileName: String = "",
)

/** Jellyfin-Aufrufe des Players. Alle blockierend, also aus Dispatchers.IO aufrufen. */
class PlayerApi(val client: JellyfinClient) {
    private val uid get() = client.userId ?: throw IllegalStateException("nicht angemeldet")
    private val base get() = client.baseUrl

    /** Lädt den Titel; bei einer Serie die nächste Folge (Weiterschauen) bzw. die erste. */
    fun item(id: String): PlayItem {
        var o = JSONObject(client.request("/Users/$uid/Items/$id?Fields=Trickplay,MediaSources"))
        if (o.optString("Type") == "Series") {
            val next = JSONObject(client.request("/Shows/NextUp?UserId=$uid&SeriesId=$id&Limit=1&EnableResumable=true")).optJSONArray("Items")?.optJSONObject(0)
                ?: JSONObject(client.request("/Shows/$id/Episodes?UserId=$uid&Limit=1")).optJSONArray("Items")?.optJSONObject(0)
                ?: throw IllegalStateException("Keine Folgen gefunden")
            o = JSONObject(client.request("/Users/$uid/Items/${next.getString("Id")}?Fields=Trickplay,MediaSources"))
        }
        return parseItem(o)
    }

    private fun parseItem(o: JSONObject): PlayItem {
        val id = o.getString("Id")
        val type = o.optString("Type")
        val season = o.optInt("ParentIndexNumber", -1)
        val ep = o.optInt("IndexNumber", -1)
        val ticks = o.optLong("RunTimeTicks", 0L)
        val pos = o.optJSONObject("UserData")?.optLong("PlaybackPositionTicks", 0L) ?: 0L
        val seriesId = o.optString("SeriesId").ifBlank { null }
        val line = if (type == "Episode") listOfNotNull(if (season >= 0 && ep >= 0) "S$season · F$ep" else null, o.optString("Name").ifBlank { null }).joinToString(" · ")
        else listOfNotNull(o.optInt("ProductionYear", 0).takeIf { it > 0 }?.toString(), o.optJSONArray("Genres")?.optString(0)?.ifBlank { null }, o.optString("OfficialRating").ifBlank { null }).joinToString(" · ")
        val img = when {
            o.optJSONArray("BackdropImageTags")?.length() ?: 0 > 0 -> client.img(id, "Backdrop", 1280)
            o.optString("ParentBackdropItemId").isNotBlank() -> client.img(o.optString("ParentBackdropItemId"), "Backdrop", 1280)
            o.optJSONObject("ImageTags")?.has("Primary") == true -> client.img(id, "Primary", 1280)
            else -> null
        }
        return PlayItem(
            id = id, type = type,
            title = o.optString("SeriesName").ifBlank { o.optString("Name") },
            line = line,
            seriesId = seriesId,
            seasonId = o.optString("SeasonId").ifBlank { null },
            seasonNo = season, episodeNo = ep,
            durationMs = ticks / 10_000,
            resumeMs = pos / 10_000,
            image = img,
            trickplay = parseTrickplay(o),
        )
    }

    private fun parseTrickplay(o: JSONObject): Trickplay? {
        val t = o.optJSONObject("Trickplay") ?: return null
        val perSource = t.keys().asSequence().firstOrNull()?.let { t.optJSONObject(it) } ?: return null
        // kleinste Breite ab 240 px reicht für die Vorschau 160 × 90
        val widths = perSource.keys().asSequence().mapNotNull { it.toIntOrNull() }.sorted().toList()
        val w = widths.firstOrNull { it >= 240 } ?: widths.lastOrNull() ?: return null
        val i = perSource.optJSONObject(w.toString()) ?: return null
        return Trickplay(i.optInt("Width"), i.optInt("Height"), i.optInt("TileWidth", 10), i.optInt("TileHeight", 10), i.optInt("ThumbnailCount"), i.optInt("Interval", 10_000))
    }

    fun trickplayTileUrl(itemId: String, t: Trickplay, tile: Int): String {
        val k = client.token ?: ""
        return "$base/Videos/$itemId/Trickplay/${t.width}/$tile.jpg?api_key=$k&ApiKey=$k"
    }

    /**
     * Fragt Jellyfin, wie gestreamt wird. [maxBitrate] null = Original (Direct Play erlaubt).
     * [maxChannels] null = Original, sonst wird der Ton auf 6 bzw. 2 Kanäle umgerechnet.
     */
    fun playbackInfo(item: PlayItem, profile: JSONObject, maxBitrate: Long?, audioIndex: Int?, subIndex: Int?, burnSub: Boolean): Source {
        val body = JSONObject()
            .put("UserId", uid)
            .put("DeviceProfile", profile)
            .put("MaxStreamingBitrate", maxBitrate ?: 200_000_000L)
            .put("EnableDirectPlay", maxBitrate == null)
            .put("EnableDirectStream", maxBitrate == null)
            .put("EnableTranscoding", true)
            .put("AllowVideoStreamCopy", maxBitrate == null)
            .put("AllowAudioStreamCopy", true)
            .put("AutoOpenLiveStream", true)
        audioIndex?.let { body.put("AudioStreamIndex", it) }
        // Text-Untertitel zeichnet der Player selbst; nur Bild-Untertitel brennt Jellyfin beim Umrechnen ein
        if (burnSub && subIndex != null) body.put("SubtitleStreamIndex", subIndex)
        val o = JSONObject(client.request("/Items/${item.id}/PlaybackInfo", "POST", body))
        val ms = o.optJSONArray("MediaSources")?.optJSONObject(0) ?: throw IllegalStateException(errorText(o.optString("ErrorCode")))
        val msId = ms.getString("Id")
        val session = o.optString("PlaySessionId").ifBlank { null }
        val direct = ms.optBoolean("SupportsDirectPlay") && maxBitrate == null
        val url = when {
            direct -> "$base/Videos/${item.id}/stream?static=true&mediaSourceId=$msId" + (session?.let { "&PlaySessionId=$it" } ?: "")
            ms.optString("TranscodingUrl").isNotBlank() -> base + ms.getString("TranscodingUrl")
            else -> throw IllegalStateException("Dieser Titel lässt sich nicht abspielen")
        }
        val streams = ms.optJSONArray("MediaStreams") ?: JSONArray()
        val all = (0 until streams.length()).map { streams.getJSONObject(it) }
        val v = all.firstOrNull { it.optString("Type") == "Video" }
        val audio = all.filter { it.optString("Type") == "Audio" }.map { track(it) }
        val subs = all.filter { it.optString("Type") == "Subtitle" }.map { track(it) }
        return Source(
            id = msId, playSessionId = session, url = url, directPlay = direct,
            container = ms.optString("Container").uppercase(),
            sizeBytes = ms.optLong("Size"), bitrate = ms.optLong("Bitrate"),
            video = v?.let { listOfNotNull(it.optString("Codec").uppercase().ifBlank { null }).joinToString() } ?: "",
            videoWidth = v?.optInt("Width") ?: 0, videoHeight = v?.optInt("Height") ?: 0,
            tech = tech(v, audio.firstOrNull { it.isDefault } ?: audio.firstOrNull()),
            audio = audio, subs = subs,
            defaultAudio = ms.optInt("DefaultAudioStreamIndex", audio.firstOrNull()?.index ?: -1),
            defaultSub = ms.optInt("DefaultSubtitleStreamIndex", -1),
            frameRate = v?.optDouble("RealFrameRate")?.takeIf { !it.isNaN() && it > 0 }
                ?.let { String.format(java.util.Locale.GERMANY, "%.3f", it).trimEnd('0').trimEnd(',') + " fps" } ?: "",
            colorDepth = v?.let { s ->
                listOfNotNull(
                    s.optInt("BitDepth").takeIf { it > 0 }?.let { "$it Bit" },
                    s.optString("ColorPrimaries").takeIf { it.isNotBlank() && it != "null" }?.uppercase()?.replace("BT2020", "BT.2020")?.replace("BT709", "BT.709"),
                ).joinToString(" · ")
            } ?: "",
            fileName = ms.optString("Path").substringAfterLast('/').substringAfterLast('\\').ifBlank { ms.optString("Name") },
        )
    }

    private fun errorText(code: String) = when (code) {
        "NotAllowed" -> "Wiedergabe auf dem Server nicht erlaubt"
        "NoCompatibleStream" -> "Kein passendes Format gefunden"
        "RateLimitExceeded" -> "Server ausgelastet"
        else -> "Titel nicht abspielbar"
    }

    private fun track(s: JSONObject): Track {
        val lang = s.optString("Language").ifBlank { null }
        val title = s.optString("DisplayTitle").ifBlank { s.optString("Title") }.ifBlank { lang ?: "Spur ${s.optInt("Index")}" }
        return Track(
            index = s.optInt("Index"), label = title, codec = s.optString("Codec").lowercase(), language = lang,
            channels = s.optInt("Channels"), isDefault = s.optBoolean("IsDefault"), isForced = s.optBoolean("IsForced"),
            isExternal = s.optBoolean("IsExternal"),
        )
    }

    private fun tech(v: JSONObject?, a: Track?): List<String> {
        val out = mutableListOf<String>()
        if (v != null) {
            val w = v.optInt("Width"); val h = v.optInt("Height")
            when {
                w >= 3200 || h >= 1800 -> "4K"; w >= 1800 || h >= 1000 -> "1080p"; w >= 1200 || h >= 700 -> "720p"; w > 0 -> "SD"; else -> null
            }?.let(out::add)
            val rt = v.optString("VideoRangeType")
            when {
                rt.startsWith("DOVI", true) -> "Dolby Vision"; rt.equals("HDR10Plus", true) -> "HDR10+"; rt.equals("HDR10", true) -> "HDR10"
                rt.equals("HLG", true) -> "HLG"; else -> null
            }?.let(out::add)
        }
        if (a != null) {
            when {
                a.label.contains("Atmos", true) -> "Dolby Atmos"
                a.codec == "truehd" -> "Dolby TrueHD"; a.codec == "eac3" -> "Dolby Digital+"; a.codec == "ac3" -> "Dolby Digital"
                a.codec == "dts" -> "DTS"; else -> null
            }?.let(out::add)
            when (a.channels) { 6 -> "5.1"; 8 -> "7.1"; else -> null }?.let(out::add)
        }
        return out
    }

    /** Text-Untertitel als SRT (Jellyfin wandelt ASS, VTT und eingebettete Spuren selbst um). */
    fun subtitleSrt(itemId: String, sourceId: String, index: Int): String =
        client.request("/Videos/$itemId/$sourceId/Subtitles/$index/0/Stream.srt")

    /** Intro und Abspann: Media Segments (Jellyfin 10.10), sonst der Intro-Skipper-Endpunkt. */
    fun segments(itemId: String): Pair<Segment?, Segment?> {
        runCatching {
            val a = JSONObject(client.request("/MediaSegments/$itemId?includeSegmentTypes=Intro&includeSegmentTypes=Outro")).optJSONArray("Items") ?: JSONArray()
            val list = (0 until a.length()).map { a.getJSONObject(it) }
            fun seg(t: String) = list.firstOrNull { it.optString("Type") == t }?.let { Segment(it.optLong("StartTicks") / 10_000, it.optLong("EndTicks") / 10_000) }
            val intro = seg("Intro"); val outro = seg("Outro")
            if (intro != null || outro != null) return intro to outro
        }
        return runCatching {
            val o = JSONObject(client.request("/Episode/$itemId/IntroTimestamps"))
            if (o.optBoolean("Valid")) Segment((o.optDouble("IntroStart") * 1000).toLong(), (o.optDouble("IntroEnd") * 1000).toLong()) to null else null to null
        }.getOrDefault(null to null)
    }

    /** Alle Folgen der Serie, sortiert (für „Folgen“ und „Nächste Folge“). */
    fun episodes(seriesId: String): List<Episode> {
        val a = JSONObject(client.request("/Shows/$seriesId/Episodes?UserId=$uid&Fields=Overview&EnableImageTypes=Primary,Thumb&ImageTypeLimit=1")).optJSONArray("Items") ?: return emptyList()
        return (0 until a.length()).map { a.getJSONObject(it) }.map { o ->
            val id = o.getString("Id")
            val ticks = o.optLong("RunTimeTicks", 0L)
            val ud = o.optJSONObject("UserData")
            val pos = ud?.optLong("PlaybackPositionTicks", 0L) ?: 0L
            Episode(
                id = id, seasonNo = o.optInt("ParentIndexNumber", 0), episodeNo = o.optInt("IndexNumber", 0), name = o.optString("Name"),
                runtimeMin = if (ticks > 0) (ticks / 600_000_000L).toInt() else null,
                played = ud?.optBoolean("Played") == true,
                progress = if (ticks > 0 && pos > 0) (pos.toFloat() / ticks) else null,
                image = if (o.optJSONObject("ImageTags")?.has("Primary") == true) client.img(id, "Primary", 320) else null,
            )
        }.filter { it.seasonNo > 0 }
    }

    // ---------- Fortschritt an Jellyfin (Weiterschauen) ----------

    private fun report(path: String, item: PlayItem, src: Source, posMs: Long, paused: Boolean, audio: Int?, sub: Int?) {
        val b = JSONObject()
            .put("ItemId", item.id).put("MediaSourceId", src.id)
            .put("PositionTicks", posMs * 10_000).put("IsPaused", paused).put("CanSeek", true)
            .put("PlayMethod", if (src.directPlay) "DirectPlay" else "Transcode")
        src.playSessionId?.let { b.put("PlaySessionId", it) }
        audio?.let { b.put("AudioStreamIndex", it) }
        sub?.let { b.put("SubtitleStreamIndex", it) }
        client.request(path, "POST", b)
    }

    fun started(item: PlayItem, src: Source, posMs: Long, audio: Int?, sub: Int?) = report("/Sessions/Playing", item, src, posMs, false, audio, sub)
    fun progress(item: PlayItem, src: Source, posMs: Long, paused: Boolean, audio: Int?, sub: Int?) = report("/Sessions/Playing/Progress", item, src, posMs, paused, audio, sub)
    fun stopped(item: PlayItem, src: Source, posMs: Long) = report("/Sessions/Playing/Stopped", item, src, posMs, false, null, null)
}
