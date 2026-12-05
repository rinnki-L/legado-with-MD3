package io.legado.app.ui.widget.components.menu

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 第九轮：最后两处 `AppChoiceDropdown(compact = true)` 纯单选的迁移契约。
 *
 * - `GlobalThemePage` 的翻页动画：trigger 是 `TinySettingItem` 设置行，包在
 *   `Row` 的 `Modifier.weight(1f)` 里；同文件翻页速度已是 `compact = true` 现成模板。
 *
 * 静态契约只保证结构与 ID 一致性，**不证明弹层定位、真机外观或 TalkBack 行为**。
 */
class CompactChoiceMenuContractTest {

    @Test
    fun migratedCompactChoicesUseAppChoiceDropdown() {
        val theme = sourceOf(GLOBAL_THEME)
        assertFalse("GlobalThemePage 仍手画 RoundDropdownMenu", theme.contains("RoundDropdownMenu("))
        assertFalse("GlobalThemePage 仍自带 showPageAnimMenu", theme.contains("showPageAnimMenu"))
        assertTrue("GlobalThemePage 缺少 pageAnimChoices", theme.contains("pageAnimChoices"))
        assertEquals(
            "GlobalThemePage 的 AppChoiceDropdown 数量（原有速度 + 新增动画）",
            2,
            Regex("AppChoiceDropdown\\(").findAll(theme).count(),
        )
        assertEquals(2, Regex("selectedId =").findAll(theme).count())
        assertEquals(2, Regex("compact = true").findAll(theme).count())
        assertEquals(2, Regex("modifier = this\\.modifier").findAll(theme).count())

    }

    @Test
    fun choicesKeepLocalizedAccessibleTitle() {
        assertEquals(
            "翻页动画应有稳定名称（TinySettingItem + AppChoiceDropdown 各一处）",
            2,
            Regex("title = stringResource\\(R\\.string\\.page_anim\\)")
                .findAll(sourceOf(GLOBAL_THEME)).count(),
        )
    }

    private fun sourceOf(path: String): String {
        var directory: File? = File("").absoluteFile
        while (directory != null) {
            val candidate = File(directory, "app/src/main/java/$path")
            if (candidate.isFile) return candidate.readText()
            directory = directory.parentFile
        }
        error("从 ${File("").absolutePath} 向上找不到 $path")
    }

    private companion object {
        const val GLOBAL_THEME = "io/legado/app/ui/book/read/sheet/GlobalThemePage.kt"
    }
}
