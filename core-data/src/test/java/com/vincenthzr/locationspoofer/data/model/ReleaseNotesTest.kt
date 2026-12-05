package com.vincenthzr.locationspoofer.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ReleaseNotesTest {

    private val body = """
        # LocationSpoofer v4.0.1

        - Google Maps works out of the box

        <!-- zh-CN -->
        <details>
        <summary>简体中文</summary>

        # LocationSpoofer v4.0.1

        - 谷歌地图开箱即用

        </details>
    """.trimIndent()

    @Test
    fun `中文界面取中文那份`() {
        assertEquals("# LocationSpoofer v4.0.1\n\n- 谷歌地图开箱即用", ReleaseNotes.pick(body, chinese = true))
    }

    @Test
    fun `其他界面取英文那份`() {
        assertEquals("# LocationSpoofer v4.0.1\n\n- Google Maps works out of the box", ReleaseNotes.pick(body, chinese = false))
    }

    @Test
    fun `没有分隔标记的旧正文原样返回`() {
        assertEquals("- 旧说明", ReleaseNotes.pick("- 旧说明", chinese = false))
        assertEquals("- 旧说明", ReleaseNotes.pick("- 旧说明", chinese = true))
    }

    @Test
    fun `缺一种语言时用另一种`() {
        assertEquals("- English only", ReleaseNotes.pick("- English only\n\n<!-- zh-CN -->\n", chinese = true))
        assertEquals("- 只有中文", ReleaseNotes.pick("<!-- zh-CN -->\n- 只有中文", chinese = false))
    }
}
