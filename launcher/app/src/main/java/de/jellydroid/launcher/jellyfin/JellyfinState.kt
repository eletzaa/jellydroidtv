package de.jellydroid.launcher.jellyfin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface JellyfinStatus {
    data object Loading : JellyfinStatus
    data object LoggedOut : JellyfinStatus
    data class WaitingForCode(val code: String) : JellyfinStatus
    data object Ready : JellyfinStatus
    data class Error(val message: String) : JellyfinStatus
}

/** Holds login and rows; the UI only observes these values. */
class JellyfinState(val client: JellyfinClient, private val scope: CoroutineScope, val marks: LocalMarks? = null, private val app: android.content.Context) {
    var status by mutableStateOf<JellyfinStatus>(if (client.isLoggedIn) JellyfinStatus.Loading else JellyfinStatus.LoggedOut)
        private set
    var continueWatching by mutableStateOf<List<MediaItem>>(emptyList()); private set
    var popular by mutableStateOf<List<MediaItem>>(emptyList()); private set
    /** Genre rows for the discover tab (name + titles). */
    var genreRows by mutableStateOf<List<Pair<String, List<MediaItem>>>>(emptyList()); private set
    private var genresLoadedAt = 0L
    /** Connection problem despite being logged in (for the hint in the bar). */
    var offline by mutableStateOf(false); private set

    private var qcJob: Job? = null

    fun refresh() {
        scope.launch { ProfileImage.sync(app) }
        if (!client.isLoggedIn) {
            if (status !is JellyfinStatus.WaitingForCode) status = JellyfinStatus.LoggedOut
            return
        }
        scope.launch {
            try {
                val (cw, pop) = withContext(Dispatchers.IO) { client.continueWatching() to client.latest() }
                val hidden = marks?.hiddenSeries ?: emptySet()
                continueWatching = cw.filter { it.seriesId == null || it.seriesId !in hidden }
                popular = pop
                offline = false
                status = JellyfinStatus.Ready
                // Genres rarely change: reload at most every 30 minutes
                if (System.currentTimeMillis() - genresLoadedAt > 30 * 60_000) {
                    genreRows = withContext(Dispatchers.IO) {
                        client.genres().mapNotNull { g -> runCatching { g to client.byGenre(g) }.getOrNull()?.takeIf { it.second.size >= 4 } }
                    }
                    genresLoadedAt = System.currentTimeMillis()
                }
            } catch (e: Exception) {
                if (!client.isLoggedIn) status = JellyfinStatus.LoggedOut
                else {
                    offline = true
                    if (status !is JellyfinStatus.Ready) status = JellyfinStatus.Error("Jellyfin nicht erreichbar")
                }
            }
        }
    }

    fun startQuickConnect() {
        qcJob?.cancel()
        // No preset address: without a configured server there is nothing to connect to
        if (client.baseUrl.isBlank()) {
            status = JellyfinStatus.Error("Keine Jellyfin-Adresse eingetragen (Zahnrad › Konfiguration › Konten)")
            return
        }
        qcJob = scope.launch {
            try {
                // Jellyfin discards a code after 10 minutes. So fetch a new one automatically shortly before
                // (or as soon as the server no longer knows it), for one hour.
                val giveUp = System.currentTimeMillis() + 60 * 60_000
                while (isActive && System.currentTimeMillis() < giveUp) {
                    val start = withContext(Dispatchers.IO) { client.quickConnectStart() }
                    status = JellyfinStatus.WaitingForCode(start.code)
                    val renewAt = System.currentTimeMillis() + 9 * 60_000
                    while (isActive && System.currentTimeMillis() < renewAt) {
                        delay(3000)
                        val approved = try {
                            withContext(Dispatchers.IO) { client.quickConnectApproved(start.secret) }
                        } catch (e: JellyfinClient.HttpException) {
                            if (e.code == 404) break else throw e // expired: new code
                        }
                        if (approved) {
                            withContext(Dispatchers.IO) { client.quickConnectFinish(start.secret) }
                            status = JellyfinStatus.Loading
                            refresh()
                            return@launch
                        }
                    }
                }
                status = JellyfinStatus.LoggedOut
            } catch (e: JellyfinClient.HttpException) {
                status = JellyfinStatus.Error(if (e.code == 401 || e.code == 403) "Quick Connect ist auf dem Server aus" else "Anmeldung fehlgeschlagen (${e.code})")
            } catch (e: Exception) {
                status = JellyfinStatus.Error("Jellyfin nicht erreichbar")
            }
        }
    }

    /** "Abschließen": mark as watched, remove from continue watching immediately, then reload. */
    fun complete(context: android.content.Context, item: MediaItem) {
        continueWatching = continueWatching.filter { it.id != item.id }
        scope.launch {
            val ok = runCatching { withContext(Dispatchers.IO) { client.markPlayed(item.id) } }.isSuccess
            if (!ok) android.widget.Toast.makeText(context, "Konnte nicht als gesehen markieren", android.widget.Toast.LENGTH_SHORT).show()
            refresh()
        }
    }

    /** Series of this title (episode or the series itself), otherwise null. */
    private fun seriesOf(item: MediaItem): String? = item.seriesId ?: item.id.takeIf { item.type == "Series" }

    /** "Serie ausblenden": disappears locally from continue watching, nothing changes in Jellyfin. */
    fun hideSeries(context: android.content.Context, item: MediaItem) {
        val sid = seriesOf(item) ?: return
        marks?.hideSeries(sid)
        continueWatching = continueWatching.filter { it.seriesId != sid }
        android.widget.Toast.makeText(context, "„${item.title}“ ausgeblendet", android.widget.Toast.LENGTH_SHORT).show()
    }

    /** "Serie gesehen": mark all episodes as watched in Jellyfin. */
    fun seriesWatched(context: android.content.Context, item: MediaItem) {
        val sid = seriesOf(item) ?: return
        continueWatching = continueWatching.filter { it.seriesId != sid }
        scope.launch {
            val ok = runCatching { withContext(Dispatchers.IO) { client.markPlayed(sid) } }.isSuccess
            android.widget.Toast.makeText(context, if (ok) "„${item.title}“ als gesehen markiert" else "Konnte nicht als gesehen markieren", android.widget.Toast.LENGTH_SHORT).show()
            refresh()
        }
    }

    /** Video and audio for the detail window (empty if unknown). */
    suspend fun techInfo(item: MediaItem): List<String> =
        runCatching { withContext(Dispatchers.IO) { client.techInfo(item) } }.getOrDefault(emptyList())

    /** Configuration › Jellyfin: new address (logs out) or reconnect via Quick Connect. */
    fun setUrl(url: String) {
        client.baseUrl = url
        continueWatching = emptyList(); popular = emptyList(); genreRows = emptyList(); genresLoadedAt = 0L
        status = if (client.isLoggedIn) JellyfinStatus.Loading else JellyfinStatus.LoggedOut
        refresh()
    }

    fun reconnect() {
        client.logout()
        continueWatching = emptyList(); popular = emptyList()
        status = JellyfinStatus.LoggedOut
        startQuickConnect()
    }

    /** What plays library titles: built-in player ("jellydroid") or an app's package (configuration › "Abspielen mit"). */
    var playerApp: String = de.jellydroid.launcher.player.PlayerActivity.APP_KEY

    fun play(context: android.content.Context, item: MediaItem) {
        if (playerApp == de.jellydroid.launcher.player.PlayerActivity.APP_KEY) {
            // Built-in player: Seerr titles only if they are already in the library
            val id = if (item.isSeerr) item.jellyfinId else item.id
            if (id != null) { de.jellydroid.launcher.player.PlayerActivity.start(context, id); return }
            android.widget.Toast.makeText(context, "„${item.title}“ ist noch nicht in der Mediathek", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        if (playerApp != "com.edde746.plezy") {
            // Other Jellyfin apps offer no link to a single title: open the app, name the title
            val pm = context.packageManager
            val intent = pm.getLeanbackLaunchIntentForPackage(playerApp) ?: pm.getLaunchIntentForPackage(playerApp)
            if (intent != null) {
                context.startActivity(intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                android.widget.Toast.makeText(context, "„${item.title}“ in der App auswählen", android.widget.Toast.LENGTH_LONG).show()
                return
            }
        }
        // Preferred: exact link via server and title ID. The search via TMDB/IMDb did not find
        // titles on the own server ("Couldn't find this title in your library").
        scope.launch {
            val server = runCatching { withContext(Dispatchers.IO) { client.serverId() } }.getOrNull()
            // Seerr titles only carry the Jellyfin ID if they are already in the library
            val itemId = if (item.isSeerr) item.jellyfinId else item.id
            if (server != null && itemId != null) MediaActions.playItem(context, server, itemId)
            else playByCatalog(context, item)
        }
    }

    private fun playByCatalog(context: android.content.Context, item: MediaItem) {
        if (item.type == "Movie") {
            MediaActions.play(context, "movie", item.tmdb, item.imdb, null)
            return
        }
        scope.launch {
            val ids = if (item.type == "Episode" && item.seriesId != null) {
                runCatching { withContext(Dispatchers.IO) { client.seriesIds(item.seriesId) } }.getOrNull()
            } else Triple(item.tmdb, item.imdb, item.tvdb)
            MediaActions.play(context, "show", ids?.first, ids?.second, ids?.third)
        }
    }
}
