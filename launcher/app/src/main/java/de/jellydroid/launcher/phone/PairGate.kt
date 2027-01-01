package de.jellydroid.launcher.phone

/**
 * Codes for pairing. Two ways:
 * - The "Handy verbinden" page is open: QR secret and code are shown there while it is open.
 * - The phone found the TV in the network: code in a notice, valid for 3 minutes.
 * No Android classes.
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
    /** Called after every change (from any thread). */
    var onChange: () -> Unit = {}
    /** Can the TV show the notice right now? Without the accessibility service only on the page itself. */
    var canShowHint: () -> Boolean = { true }
    private val failed = ArrayDeque<Long>()

    fun openPage() = change { page = Page() }
    fun closePage() = change { page = null }
    /** Notice closed on the TV. */
    fun dismissHint() = change { if (hint != null) { hint = null; failed.addLast(now()) } }

    /** Start of a pairing. null = allowed, otherwise an error code. */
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

    /** Checks an attempt; [matches] verifies one code. */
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

    /** Connection gone: close the notice of this phone. */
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
        /** After this many failed codes, typing is locked for 10 minutes (the QR code still works). */
        const val MAX_FAILED = 4
        const val BLOCK_MS = 10 * 60_000L
    }
}
