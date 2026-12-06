package de.jellydroid.launcher.player

import android.content.Context
import android.media.MediaCodecList
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.AudioCapabilities
import org.json.JSONArray
import org.json.JSONObject

/**
 * Beschreibt Jellyfin, was dieser Fernseher selbst abspielen kann (Decoder und Tondurchleitung an die Anlage).
 * Alles andere rechnet der Server um (HLS).
 */
object DeviceProfile {

    private fun decoders(): Set<String> = runCatching {
        MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.filter { !it.isEncoder }.flatMap { it.supportedTypes.toList() }.map { it.lowercase() }.toSet()
    }.getOrDefault(emptySet())

    /** [maxChannels]: null = Original (Durchleitung), 6 = 5.1, 2 = Stereo. */
    @OptIn(UnstableApi::class)
    fun build(context: Context, maxChannels: Int?): JSONObject {
        val dec = decoders()
        val caps = AudioCapabilities.getCapabilities(context)
        val video = buildList {
            add("h264")
            if ("video/hevc" in dec) add("hevc")
            if ("video/x-vnd.on2.vp9" in dec) add("vp9")
            if ("video/av01" in dec) add("av1")
            if ("video/mpeg2" in dec) add("mpeg2video")
            if ("video/x-vnd.on2.vp8" in dec) add("vp8")
        }
        // Ton, den Exo selbst dekodiert oder an Fernseher/Anlage durchreicht
        val audio = buildList {
            addAll(listOf("aac", "mp3", "mp2", "opus", "flac", "vorbis", "pcm_s16le", "pcm_s24le", "alac"))
            if ("audio/ac3" in dec || caps.supportsEncoding(C.ENCODING_AC3)) add("ac3")
            if ("audio/eac3" in dec || caps.supportsEncoding(C.ENCODING_E_AC3) || caps.supportsEncoding(C.ENCODING_E_AC3_JOC)) add("eac3")
            if ("audio/vnd.dts" in dec || caps.supportsEncoding(C.ENCODING_DTS)) add("dts")
            if ("audio/true-hd" in dec || caps.supportsEncoding(C.ENCODING_DOLBY_TRUEHD)) add("truehd")
        }
        val transAudio = buildList {
            add("aac")
            if ("ac3" in audio && maxChannels != 2) add(0, "ac3")
            if ("eac3" in audio && maxChannels != 2) add(0, "eac3")
        }
        val direct = JSONArray()
            .put(JSONObject().put("Type", "Video").put("Container", "mkv,webm,mp4,m4v,mov,ts,mpegts,m2ts,avi").put("VideoCodec", video.joinToString(",")).put("AudioCodec", audio.joinToString(",")))
            .put(JSONObject().put("Type", "Audio").put("Container", "mp3,aac,flac,ogg,opus,m4a,wav"))
        val trans = JSONArray()
            .put(JSONObject().put("Type", "Video").put("Container", "ts").put("Protocol", "hls").put("Context", "Streaming")
                .put("VideoCodec", (if ("hevc" in video) "hevc,h264" else "h264")).put("AudioCodec", transAudio.joinToString(","))
                .put("MaxAudioChannels", (maxChannels ?: 6).toString()).put("MinSegments", 1).put("BreakOnNonKeyFrames", true))
            .put(JSONObject().put("Type", "Audio").put("Container", "aac").put("Protocol", "hls").put("AudioCodec", "aac").put("Context", "Streaming"))
        val codec = JSONArray()
        if (maxChannels != null) {
            // 5.1 oder Stereo: mehr Kanäle gelten als nicht direkt abspielbar, Jellyfin rechnet den Ton um
            codec.put(JSONObject().put("Type", "VideoAudio").put("Conditions", JSONArray().put(
                JSONObject().put("Condition", "LessThanEqual").put("Property", "AudioChannels").put("Value", maxChannels.toString()).put("IsRequired", false),
            )))
        }
        val subs = JSONArray()
        // Text-Untertitel holt der Player als SRT, Bild-Untertitel spielt Exo eingebettet ab
        listOf("srt", "subrip", "ass", "ssa", "vtt", "webvtt", "mov_text", "ttml").forEach { subs.put(JSONObject().put("Format", it).put("Method", "External")) }
        listOf("pgssub", "pgs", "dvdsub", "dvbsub").forEach { subs.put(JSONObject().put("Format", it).put("Method", "Embed")) }
        return JSONObject()
            .put("Name", "Jellydroid")
            .put("MaxStreamingBitrate", 200_000_000)
            .put("MaxStaticBitrate", 200_000_000)
            .put("DirectPlayProfiles", direct)
            .put("TranscodingProfiles", trans)
            .put("CodecProfiles", codec)
            .put("SubtitleProfiles", subs)
            .put("ContainerProfiles", JSONArray())
    }
}
