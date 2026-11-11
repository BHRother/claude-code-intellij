package com.claudecode.cli

/**
 * Removes terminal escape sequences and control characters from text read
 * through a pseudo-TTY (`script`), leaving only printable content.
 *
 * Covers every ECMA-48 / ISO 2022 escape-sequence family, not just the
 * common colour codes, so nothing leaks through as visible residue:
 *  - control strings: OSC `ESC ]`, DCS `ESC P`, SOS `ESC X`, PM `ESC ^`,
 *    APC `ESC _`, terminated by BEL or ST (`ESC \`)
 *  - CSI: `ESC [` (or 8-bit 0x9B) params, intermediates, final byte
 *  - every other escape: `ESC`, optional intermediates (0x20-0x2F), final
 *    byte (0x30-0x7E). This includes the charset designations such as
 *    `ESC ( B` that ncurses' `sgr0` emits; a scrubber that only knew CSI
 *    dropped the ESC byte and left a visible "(B" in inline-edit results.
 *  - C0/C1 control characters, except `\n`, `\t` and `\r` (callers decide
 *    what carriage returns mean for them).
 *
 * Patterns use `\u` escapes, never literal control bytes, so they survive
 * editors and tools that strip invisible characters.
 */
object TerminalText {

    private val CONTROL_STRING = Regex("\u001B[\\]PX^_][\\s\\S]*?(?:\u0007|\u001B\\\\)")
    private val CSI = Regex("(?:\u001B\\[|\u009B)[0-?]*[ -/]*[@-~]")
    private val OTHER_ESCAPE = Regex("\u001B[ -/]*[0-~]")
    private val CONTROL_CHARS = Regex("[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F-\u009F]")

    fun strip(text: String): String = text
        .replace(CONTROL_STRING, "")
        .replace(CSI, "")
        .replace(OTHER_ESCAPE, "")
        .replace(CONTROL_CHARS, "")
}
