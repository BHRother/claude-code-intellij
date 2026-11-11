package com.claudecode.cli

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TerminalTextTest {

    private val esc = "\u001B"

    @Test
    fun `charset designation from sgr0 leaves no residue`() {
        // ncurses sgr0 for xterm: ESC ( B ESC [ m. Previously left "(B".
        assertEquals("val x = 1\n", TerminalText.strip("val x = 1\n$esc(B$esc[m"))
        assertEquals("abc", TerminalText.strip("$esc)0abc$esc(B"))
    }

    @Test
    fun `CSI sequences are removed including private modes`() {
        assertEquals("red plain", TerminalText.strip("$esc[31mred$esc[0m plain"))
        assertEquals("x", TerminalText.strip("$esc[?25l$esc[?2004hx$esc[?25h"))
        assertEquals("x", TerminalText.strip("$esc[2K$esc[1Gx"))
        assertEquals("x", TerminalText.strip("\u009B31mx"))
    }

    @Test
    fun `control strings are removed with either terminator`() {
        assertEquals("title", TerminalText.strip("$esc]0;window\u0007title"))
        assertEquals("link", TerminalText.strip("$esc]8;;https://e.x$esc\\link$esc]8;;$esc\\"))
        assertEquals("ok", TerminalText.strip("${esc}Pdata$esc\\ok"))
        assertEquals("ok", TerminalText.strip("${esc}_apc\u0007ok"))
    }

    @Test
    fun `single-character escapes are removed`() {
        assertEquals("ab", TerminalText.strip("${esc}7a${esc}8b"))
        assertEquals("ab", TerminalText.strip("$esc=a$esc>b"))
        assertEquals("ab", TerminalText.strip("$esc#8a${esc}Mb"))
    }

    @Test
    fun `control characters are removed but newline tab and CR kept`() {
        assertEquals("a\tb\r\nc", TerminalText.strip("a\tb\r\n\u0007\u0008c\u0000\u007F"))
    }

    @Test
    fun `plain text including brackets and unicode is untouched`() {
        val code = "if (a[0] == '(B') { println(\"é → ✓\") }\n  ]"
        assertEquals(code, TerminalText.strip(code))
    }
}
