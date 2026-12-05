package com.vincenthzr.locationspoofer.data.model

data class GithubRelease(
    val versionName: String,
    val body: String,
    val downloadUrl: String?,
    val downloadUrl32Bit: String?,
    val publishedAt: String,
    val isPrerelease: Boolean
) {
    /** 只留界面语言那一份更新说明，见 [ReleaseNotes.pick]。 */
    fun localized(chinese: Boolean): GithubRelease = copy(body = ReleaseNotes.pick(body, chinese))
}

/**
 * Release 正文是双语的：先是英文，然后是 [ZH_MARKER]，后面是折叠起来的中文：
 *
 * ```
 * <英文说明>
 *
 * <!-- zh-CN -->
 * <details>
 * <summary>简体中文</summary>
 *
 * <中文说明>
 *
 * </details>
 * ```
 */
object ReleaseNotes {
    const val ZH_MARKER = "<!-- zh-CN -->"

    /** 中文界面取中文那份，其他取英文那份；没有分隔标记的旧正文原样返回。 */
    fun pick(body: String, chinese: Boolean): String {
        val at = body.indexOf(ZH_MARKER)
        if (at < 0) return body
        val en = body.substring(0, at).trim()
        val zh = body.substring(at + ZH_MARKER.length)
            .lines()
            .filterNot {
                val line = it.trim()
                line == "<details>" || line == "</details>" ||
                    (line.startsWith("<summary>") && line.endsWith("</summary>"))
            }
            .joinToString("\n")
            .trim()
        return when {
            chinese && zh.isNotEmpty() -> zh
            en.isNotEmpty() -> en
            else -> zh
        }
    }
}
