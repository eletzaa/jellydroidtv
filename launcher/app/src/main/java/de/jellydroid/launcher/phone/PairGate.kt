package de.jellydroid.launcher.phone

/**
 * Codes zum Koppeln. Zwei Wege:
 * - Seite „Handy verbinden“ ist offen: QR-Geheimnis und Code stehen dort, solange sie offen ist.
 * - Das Handy hat den Fernseher im Netz gefunden: Code in einem Hinweis, 3 Minuten gültig.
 * Ohne Android-Klassen.
 */
class PairGate(private val now: () -> Long = System::currentTimeMillis) {
    class Page(val secret: String = PhoneCrypto.secret(), val code: String = PhoneCrypto.code()) { var left = TRIES }
    class Hint(val code: String, val phoneName: String, val until: Long, val owner: Any) { var left = TRIES }

    sealed interface Result {
        class Ok(val code: String) : Result
        class Wrong(val left: Int) : Result
        data object Closed : Result
    }

    var page: Page? = null; private set
    var hint: Hint? = null; private set
    /** Wird nach jeder Änderung aufgerufen (aus beliebigem Thread). */
    var onChange: () -> Unit = {}
    /** Kann der Fernseher den Hinweis gerade zeigen? Ohne Bedienungshilfe nur auf der Seite selbst. */
    var canShowHint: () -> Boolean = { true }
    private val failed = ArrayDeque<Long>()

    fun openPage() = change { page = Page() }
    fun closePage() = change { page = null }
    /** Hinweis am Fernseher geschlossen. */
    fun dismissHint() = change { if (hint != null) { hint = null; failed.addLast(now()) } }

    /** Beginn einer Kopplung. null = darf, sonst Fehlercode. */
    fun begin(owner: Any, qr: Boolean, phoneName: String): String? {
        var error: String? = null
        change {
            expire()
            error = when {
                qr -> if (page == null) "closed" else null
                failed.size >= MAX_FAILED -> "busy"
                page != null -> null
                hint != null && hint?.owner !== owner -> "busy"
                !canShowHint() -> "closed"
                else -> { hint = Hint(PhoneCrypto.code(), phoneName, now() + HINT_MS, owner); null }
            }
        }
        return error
    }

    /** Prüft einen Versuch; [matches] rechnet für einen Code nach. */
    fun check(owner: Any, qr: Boolean, matches: (String) -> Boolean): Result {
        var r: Result = Result.Closed
        change {
            expire()
            val p = page; val h = hint
            r = when {
                qr -> when {
                    p == null -> Result.Closed
                    matches(p.secret) -> { page = Page(); Result.Ok(p.secret) }
                    else -> Result.Wrong(0)
                }
                failed.size >= MAX_FAILED -> Result.Closed
                h != null && h.owner === owner -> when {
                    matches(h.code) -> { hint = null; Result.Ok(h.code) }
                    --h.left > 0 -> Result.Wrong(h.left)
                    else -> { hint = null; failed.addLast(now()); Result.Wrong(0) }
                }
                p != null -> when {
                    matches(p.code) -> { page = Page(); Result.Ok(p.code) }
                    --p.left > 0 -> Result.Wrong(p.left)
                    else -> { page = Page(); failed.addLast(now()); Result.Wrong(0) }
                }
                else -> Result.Closed
            }
        }
        return r
    }

    /** Verbindung weg: Hinweis dieses Handys schließen. */
    fun drop(owner: Any) = change { if (hint?.owner === owner) { hint = null; failed.addLast(now()) } }

    private fun expire() {
        while (failed.isNotEmpty() && now() - failed.first() > BLOCK_MS) failed.removeFirst()
        hint?.let { if (now() > it.until) { hint = null; failed.addLast(now()) } }
    }

    private fun change(f: () -> Unit) {
        val changed = synchronized(this) { val a = page; val b = hint; f(); a !== page || b !== hint }
        if (changed) onChange()
    }

    companion object {
        const val TRIES = 5
        const val HINT_MS = 3 * 60_000L
        /** Nach so vielen erfolglosen Codes ist das Tippen 10 Minuten gesperrt (QR-Code geht weiter). */
        const val MAX_FAILED = 4
        const val BLOCK_MS = 10 * 60_000L
    }
}
