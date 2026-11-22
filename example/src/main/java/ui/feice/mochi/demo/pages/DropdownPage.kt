// Copyright 2026, mochi-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.feice.mochi.demo.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.roundToIntRect
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import ui.feice.mochi.anim.MochiMotions
import ui.feice.mochi.basic.MochiAlign
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiDropdown
import ui.feice.mochi.basic.MochiDropdownBehavior
import ui.feice.mochi.basic.MochiDropdownDefaults
import ui.feice.mochi.basic.MochiDropdownMenu
import ui.feice.mochi.basic.MochiIconDropdown
import ui.feice.mochi.basic.MochiItem
import ui.feice.mochi.basic.MochiOpenMode
import ui.feice.mochi.basic.MochiPressStyle
import ui.feice.mochi.basic.MochiToastHost
import ui.feice.mochi.basic.MochiTrigger
import ui.feice.mochi.basic.rememberMochiToastState
import ui.feice.mochi.demo.catalog.CatalogEntry
import ui.feice.mochi.demo.common.Chevron
import ui.feice.mochi.demo.common.DemoIcons
import ui.feice.mochi.demo.common.DemoPage
import ui.feice.mochi.demo.common.DemoSection
import ui.feice.mochi.demo.common.DemoSettingsSection
import ui.feice.mochi.demo.common.Glyph
import ui.feice.mochi.demo.common.MoreDots
import ui.feice.mochi.demo.common.demoItem
import ui.feice.mochi.effect.content.MochiBlurText
import ui.feice.mochi.theme.LocalContentColor
import ui.feice.mochi.theme.MochiTheme

/**
 * 选择列表演示：一屏五个场景
 * - 左上 文字胶囊：动画曲线选择（单选，分离模式）
 * - 右上 ⋯ 圆形按钮：操作菜单（包裹模式，带图标、独立勾选「置顶」、分隔线、行内分组小标题和危险项）
 * - 第二行 排序胶囊：自动选择展开方向的单选
 * - 第二行 + FAB：操作菜单
 * - 第三行「按钮归我」：按钮自己画，菜单只拿锚点矩形（`MochiDropdownMenu`，没有库按钮、没有按住滑选）
 * 前四个场景都支持按住直接滑到选项上松手选中。
 */
@Composable
fun DropdownPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf<String?>(null) }
    var motionIndex by rememberSaveable { mutableIntStateOf(0) }
    var sortIndex by rememberSaveable { mutableIntStateOf(0) }
    var longIndex by rememberSaveable { mutableIntStateOf(0) }
    var trigger by remember { mutableStateOf(MochiTrigger.Press) }
    var forceMode by remember { mutableStateOf<MochiOpenMode?>(null) }
    var pressStyle by remember { mutableStateOf(MochiPressStyle.Grow) }
    var longList by rememberSaveable { mutableStateOf(false) }
    var pinned by rememberSaveable { mutableStateOf(false) }
    var layout by remember { mutableStateOf(MochiItemLayout.Material) }
    var haptic by remember { mutableStateOf(MochiHapticProfile.IosLike) }
    var rubberMax by rememberSaveable { mutableFloatStateOf(72f) }
    // 选了一项：顶部弹一条提示（库里的 MochiToast，不用 Material 的 Snackbar）
    val toast = rememberMochiToastState()

    val motion = MochiMotions.all[motionIndex]
    val cs = MochiTheme.colorScheme
    val ts = MochiTheme.textStyles
    fun behavior(sceneMode: MochiOpenMode, align: MochiAlign = MochiAlign.Start) = MochiDropdownBehavior(
        openMode = forceMode ?: sceneMode,
        trigger = trigger,
        pressStyle = pressStyle,
        align = align,
    )
    val sorts = remember { persistentListOf("最近编辑", "创建时间", "标题", "文件大小") }
    val curveItems = remember { MochiMotions.all.map { MochiItem(it.name) }.toImmutableList() }
    val sortItems = remember(sorts) { sorts.map { MochiItem(it) }.toImmutableList() }
    val longItems = remember { List(80) { MochiItem("选项 ${it + 1}") }.toImmutableList() }

    DemoPage(entry, modifier) {
        demoItem {
            DemoSection(
                "试一试",
                footer = "按住按钮直接滑到选项上，松手即选中。",
                padding = 0.dp,
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MochiDropdown(
                            expanded = open == "curve",
                            onExpandedChange = { open = if (it) "curve" else null },
                            items = curveItems,
                            onItemClick = { motionIndex = it },
                            modifier = Modifier,
                            selectedIndex = motionIndex,
                            behavior = behavior(MochiOpenMode.Detach),
                            motion = motion,
                        ) {
                            MochiBlurText(motion.name, style = ts.labelLarge)
                            Spacer(Modifier.width(8.dp))
                            Chevron(up = open == "curve")
                        }

                        MochiIconDropdown(
                            expanded = open == "more",
                            onExpandedChange = { open = if (it) "more" else null },
                            items = persistentListOf(
                                MochiItem("拷贝链接", id = "copy", icon = { Glyph(DemoIcons.LINK, it) }),
                                // 独立开关：显示勾选圈，和单选菜单的选中态无关
                                MochiItem("置顶", id = "pin", checked = pinned, icon = { Glyph(DemoIcons.PIN, it) }),
                                // 行顶分隔线 + 行内分组小标题，都不额外占行高
                                MochiItem("重命名", id = "rename", dividerBefore = true, icon = { Glyph(DemoIcons.EDIT, it) }),
                                // 一层子菜单：点这一项换成子菜单那一层，返回条 / 返回键回到顶层
                                MochiItem(
                                    "分享",
                                    id = "share",
                                    groupTitleBefore = "协作",
                                    icon = { Glyph(DemoIcons.SHARE, it) },
                                    children = persistentListOf(
                                        MochiItem("复制链接", id = "share-copy"),
                                        MochiItem("导出 PDF", id = "share-pdf"),
                                    ),
                                ),
                                MochiItem("删除", id = "delete", destructive = true, icon = { Glyph(DemoIcons.TRASH, it) }),
                            ),
                            onItemClick = {
                                when (it) {
                                    1 -> {
                                        pinned = !pinned
                                        toast.show(if (pinned) "已置顶" else "已取消置顶")
                                    }

                                    // 带 children 的项点下去是换层，正常选不到这里
                                    3 -> Unit

                                    else -> toast.show(
                                        listOf("已拷贝链接", "", "进入重命名", "", "已移到回收站")[it],
                                    )
                                }
                            },
                            onChildClick = { parent, child ->
                                if (parent == 3) {
                                    toast.show(if (child == 0) "已复制分享链接" else "正在导出 PDF")
                                }
                            },
                            modifier = Modifier,
                            behavior = behavior(MochiOpenMode.Cover, MochiAlign.End),
                            motion = motion,
                        ) { MoreDots() }
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MochiDropdown(
                            expanded = open == "sort",
                            onExpandedChange = { open = if (it) "sort" else null },
                            items = sortItems,
                            onItemClick = { sortIndex = it },
                            modifier = Modifier,
                            selectedIndex = sortIndex,
                            behavior = behavior(MochiOpenMode.Detach),
                            motion = motion,
                            menuWidth = 220.dp,
                        ) {
                            MochiBlurText("排序：${sorts[sortIndex]}", style = ts.labelLarge)
                            Spacer(Modifier.width(8.dp))
                            Chevron(up = open != "sort")
                        }

                        MochiIconDropdown(
                            expanded = open == "fab",
                            onExpandedChange = { open = if (it) "fab" else null },
                            items = persistentListOf(
                                MochiItem("新建笔记", icon = { Glyph(DemoIcons.NOTE, it) }),
                                MochiItem("拍照", icon = { Glyph(DemoIcons.CAMERA, it) }),
                                MochiItem("扫描文稿", icon = { Glyph(DemoIcons.SCAN, it) }),
                                MochiItem("录音", icon = { Glyph(DemoIcons.MIC, it) }),
                            ),
                            onItemClick = { toast.show(listOf("新建了一条笔记", "打开相机", "打开文稿扫描", "开始录音")[it]) },
                            modifier = Modifier,
                            colors = MochiDropdownDefaults.dropdownColors(
                                buttonColor = cs.primaryContainer,
                                buttonContentColor = cs.onPrimaryContainer,
                            ),
                            behavior = behavior(MochiOpenMode.Detach, MochiAlign.End),
                            motion = motion,
                            size = 56.dp,
                        ) { Glyph(DemoIcons.PLUS, LocalContentColor.current, size = 24) }
                    }

                    // 第三行：按钮完全自己画，菜单只从锚点长出来（MochiDropdownMenu 不渲染按钮）
                    var anchoredOpen by remember { mutableStateOf(false) }
                    var anchoredBounds by remember { mutableStateOf(IntRect.Zero) }
                    Box(
                        Modifier.onGloballyPositioned {
                            anchoredBounds = it.boundsInWindow().roundToIntRect()
                        },
                    ) {
                        MochiButton(
                            onClick = { anchoredOpen = true },
                            style = MochiButtonStyle.Tonal,
                            modifier = Modifier.height(40.dp),
                        ) {
                            Text("按钮归我", style = ts.labelLarge)
                        }
                        MochiDropdownMenu(
                            anchorBounds = anchoredBounds,
                            expanded = anchoredOpen,
                            onExpandedChange = { anchoredOpen = it },
                            items = persistentListOf(MochiItem("移到顶部"), MochiItem("移到底部")),
                            onItemClick = { toast.show(listOf("已移到顶部", "已移到底部")[it]) },
                            behavior = behavior(MochiOpenMode.Detach),
                            physics = physics,
                            motion = motion,
                        )
                    }
                }
            }
        }
        demoItem {
            DemoSection("长列表") {
                MochiDropdown(
                    expanded = open == "long",
                    onExpandedChange = { open = if (it) "long" else null },
                    items = longItems,
                    onItemClick = { longIndex = it },
                    selectedIndex = longIndex,
                    behavior = behavior(MochiOpenMode.Cover),
                    motion = motion,
                ) {
                    MochiBlurText(longItems[longIndex].label, style = ts.labelLarge)
                    Spacer(Modifier.width(8.dp))
                    Chevron(up = open == "long")
                }
            }
        }
        demoItem {
            DemoSettingsSection("交互") {
                Toggles("打开方式", listOf("按下即开" to MochiTrigger.Press, "长按开" to MochiTrigger.LongPress), trigger) { trigger = it }
                Toggles("展开形式", listOf("按场景" to null, "全部分离" to MochiOpenMode.Detach, "全部包裹" to MochiOpenMode.Cover), forceMode) {
                    forceMode = it
                    open = null
                }
                Toggles("按压反馈", listOf("放大+发光" to MochiPressStyle.Grow, "缩小" to MochiPressStyle.Shrink), pressStyle) { pressStyle = it }
            }
        }
    }
    MochiToastHost(toast)
}
