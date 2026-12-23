package com.example.traptales.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.HeroCoral
import com.example.ui.theme.LeafDark
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.LeafEmeraldBright
import com.example.ui.theme.LockedDark
import com.example.ui.theme.LockedGray
import com.example.ui.theme.PanelHighlight
import com.example.ui.theme.PanelSlate
import com.example.ui.theme.PanelSlateDeep
import com.example.ui.theme.TextDim
import com.example.ui.theme.VoidInk
import kotlin.math.roundToInt

/**
 * Custom stepped pixel-art icons drawn strictly on integer grid cells.
 * Eliminates generic Material rounded icons so the entire UI matches the game world.
 */
enum class PixelGlyph {
  PLAY,
  PAUSE,
  RESTART,
  HOME,
  BACK,
  GEAR,
  GRID,
  SFX_ON,
  SFX_OFF,
  MUSIC_ON,
  MUSIC_OFF,
  LOCK,
  SKULL,
  CHECK,
  BOLT,
  ARROW_LEFT,
  ARROW_RIGHT,
  ARROW_UP,
}

private val glyphMaps: Map<PixelGlyph, List<String>> = mapOf(
  PixelGlyph.PLAY to listOf(
    "##.....",
    "####...",
    "######.",
    "#######",
    "######.",
    "####...",
    "##.....",
  ),
  PixelGlyph.PAUSE to listOf(
    "##..##",
    "##..##",
    "##..##",
    "##..##",
    "##..##",
    "##..##",
    "##..##",
  ),
  PixelGlyph.RESTART to listOf(
    "..####..",
    ".#...##.",
    "#...###.",
    "#...#...",
    "#..#..#.",
    ".#...#..",
    "..###...",
  ),
  PixelGlyph.HOME to listOf(
    "...#...",
    "..###..",
    ".#####.",
    "#######",
    ".#...#.",
    ".#.#.#.",
    ".#####.",
  ),
  PixelGlyph.BACK to listOf(
    "...##..",
    "..##...",
    ".######",
    "#######",
    ".######",
    "..##...",
    "...##..",
  ),
  PixelGlyph.GEAR to listOf(
    "..###..",
    "#.#.#.#",
    ".#####.",
    "##...##",
    ".#####.",
    "#.#.#.#",
    "..###..",
  ),
  PixelGlyph.GRID to listOf(
    "###.###",
    "###.###",
    "###.###",
    ".......",
    "###.###",
    "###.###",
    "###.###",
  ),
  PixelGlyph.SFX_ON to listOf(
    "...#...",
    "..##.#.",
    "####..#",
    "####..#",
    "####..#",
    "..##.#.",
    "...#...",
  ),
  PixelGlyph.SFX_OFF to listOf(
    "...#...",
    "..##...",
    "####.#.",
    "####..#",
    "####.#.",
    "..##...",
    "...#...",
  ),
  PixelGlyph.MUSIC_ON to listOf(
    "..#####",
    "..#...#",
    "..#####",
    "..#...#",
    ".##..##",
    "###.###",
    ".#...#.",
  ),
  PixelGlyph.MUSIC_OFF to listOf(
    "#..####",
    ".#.#..#",
    "..#.##.",
    "..##...",
    ".###.#.",
    "###...#",
    ".#.....",
  ),
  PixelGlyph.LOCK to listOf(
    "..###..",
    ".#...#.",
    ".#...#.",
    "#######",
    "###.###",
    "###.###",
    "#######",
  ),
  PixelGlyph.SKULL to listOf(
    ".#####.",
    "#######",
    "##.#.##",
    "##.#.##",
    "#######",
    ".#.#.#.",
    ".#####.",
  ),
  PixelGlyph.CHECK to listOf(
    "......#",
    ".....##",
    "....##.",
    "#..##..",
    "####...",
    ".##....",
    ".......",
  ),
  PixelGlyph.BOLT to listOf(
    "...###.",
    "..###..",
    ".#####.",
    "..####.",
    "..###..",
    ".##....",
    "#......",
  ),
  PixelGlyph.ARROW_LEFT to listOf(
    "....##.",
    "...###.",
    "..####.",
    ".#####.",
    "..####.",
    "...###.",
    "....##.",
  ),
  PixelGlyph.ARROW_RIGHT to listOf(
    ".##....",
    ".###...",
    ".####..",
    ".#####.",
    ".####..",
    ".###...",
    ".##....",
  ),
  PixelGlyph.ARROW_UP to listOf(
    "...#...",
    "..###..",
    ".#####.",
    "#######",
    "..###..",
    "..###..",
    ".......",
  ),
)

@Composable
fun PixelIcon(
  glyph: PixelGlyph,
  color: Color,
  modifier: Modifier = Modifier,
  shadowColor: Color? = VoidInk,
) {
  val rows = glyphMaps[glyph] ?: return
  Canvas(modifier = modifier) {
    val rowsCount = rows.size
    val colsCount = rows[0].length
    val cellW = size.width / colsCount
    val cellH = size.height / rowsCount
    val shadowShift = (cellH * 0.35f).coerceAtLeast(1.5f)
    if (shadowColor != null) {
      for (r in 0 until rowsCount) {
        val row = rows[r]
        for (c in 0 until colsCount) {
          if (row[c] == '#') {
            drawRect(
              color = shadowColor,
              topLeft = Offset(c * cellW, r * cellH + shadowShift),
              size = Size(cellW + 0.6f, cellH + 0.6f),
            )
          }
        }
      }
    }
    for (r in 0 until rowsCount) {
      val row = rows[r]
      for (c in 0 until colsCount) {
        if (row[c] == '#') {
          drawRect(
            color = color,
            topLeft = Offset(c * cellW, r * cellH),
            size = Size(cellW + 0.6f, cellH + 0.6f),
          )
        }
      }
    }
  }
}

/**
 * Beveled arcade panel with crisp hard ink outline, top highlight, bottom shade,
 * hard offset drop shadow, and corner pixel rivets.
 */
fun Modifier.pixelBevelBox(
  fill: Color,
  borderTop: Color,
  borderBottom: Color,
  outline: Color = VoidInk,
  shadowDepthDp: Dp = 4.dp,
  bevelDp: Dp = 3.dp,
  outlineDp: Dp = 3.dp,
  showRivets: Boolean = false,
): Modifier = this.drawBehind {
  val s = shadowDepthDp.toPx()
  val b = bevelDp.toPx()
  val o = outlineDp.toPx()
  val w = size.width
  val h = size.height

  // Hard pixel drop shadow
  if (s > 0f) {
    drawRect(color = outline.copy(alpha = 0.62f), topLeft = Offset(0f, s), size = Size(w, h))
  }
  // Outer thick ink frame
  drawRect(color = outline, topLeft = Offset.Zero, size = Size(w, h))
  // Inner fill
  drawRect(color = fill, topLeft = Offset(o, o), size = Size((w - o * 2f).coerceAtLeast(0f), (h - o * 2f).coerceAtLeast(0f)))
  // Top & left highlight bevel
  drawRect(color = borderTop, topLeft = Offset(o, o), size = Size((w - o * 2f).coerceAtLeast(0f), b))
  drawRect(color = borderTop.copy(alpha = 0.65f), topLeft = Offset(o, o), size = Size(b, (h - o * 2f - b).coerceAtLeast(0f)))
  // Bottom & right shade bevel
  drawRect(color = borderBottom, topLeft = Offset(o, (h - o - b).coerceAtLeast(0f)), size = Size((w - o * 2f).coerceAtLeast(0f), b))
  drawRect(color = borderBottom.copy(alpha = 0.7f), topLeft = Offset((w - o - b).coerceAtLeast(0f), o + b), size = Size(b, (h - o * 2f - b).coerceAtLeast(0f)))

  // Optional corner pixel rivets
  if (showRivets) {
    val rSize = (b * 1.15f).coerceAtLeast(4f)
    val pad = o + b + 3f
    val rivetOffsets = listOf(
      Offset(pad, pad),
      Offset(w - pad - rSize, pad),
      Offset(pad, h - pad - rSize),
      Offset(w - pad - rSize, h - pad - rSize),
    )
    for (pt in rivetOffsets) {
      drawRect(color = outline, topLeft = pt, size = Size(rSize, rSize))
      drawRect(color = borderTop.copy(alpha = 0.85f), topLeft = Offset(pt.x, pt.y), size = Size(rSize * 0.6f, rSize * 0.6f))
    }
  }
}

@Composable
fun PixelPanel(
  modifier: Modifier = Modifier,
  fill: Color = PanelSlate,
  highlight: Color = PanelHighlight,
  shade: Color = PanelSlateDeep,
  shadowDepth: Dp = 6.dp,
  showRivets: Boolean = true,
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier = modifier
      .pixelBevelBox(
        fill = fill,
        borderTop = highlight,
        borderBottom = shade,
        outline = VoidInk,
        shadowDepthDp = shadowDepth,
        bevelDp = 3.dp,
        outlineDp = 3.dp,
        showRivets = showRivets,
      )
      .padding(6.dp),
    content = content,
  )
}

/**
 * Tactile press-down arcade button with spring-free crisp pixel drop physics.
 * Enforces >= 48.dp touch target and zero Material default styling.
 */
@Composable
fun PixelButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  fill: Color = LeafEmerald,
  highlight: Color = LeafEmeraldBright,
  shade: Color = LeafDark,
  contentColor: Color = VoidInk,
  icon: PixelGlyph? = null,
  enabled: Boolean = true,
  compact: Boolean = false,
  fontSizeSp: Float = if (compact) 10f else 12f,
) {
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()
  val shiftDp = if (pressed && enabled) 3.dp else 0.dp
  val shadowDp = if (pressed && enabled) 1.dp else 4.dp

  val effectiveFill = if (enabled) fill else LockedGray
  val effectiveHighlight = if (enabled) highlight else PanelHighlight.copy(alpha = 0.4f)
  val effectiveShade = if (enabled) shade else LockedDark
  val effectiveText = if (enabled) contentColor else TextDim

  Box(
    modifier = modifier
      .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
      .offset { IntOffset(0, shiftDp.roundToPx()) }
      .pixelBevelBox(
        fill = effectiveFill,
        borderTop = effectiveHighlight,
        borderBottom = effectiveShade,
        outline = VoidInk,
        shadowDepthDp = shadowDp,
        bevelDp = if (compact) 2.dp else 3.dp,
        outlineDp = 3.dp,
      )
      .clickable(
        interactionSource = interaction,
        indication = null,
        enabled = enabled,
        role = Role.Button,
        onClick = onClick,
      )
      .padding(horizontal = if (compact) 12.dp else 18.dp, vertical = if (compact) 8.dp else 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (icon != null) {
        PixelIcon(
          glyph = icon,
          color = effectiveText,
          shadowColor = if (effectiveText == VoidInk) null else VoidInk,
          modifier = Modifier.size(if (compact) 14.dp else 18.dp),
        )
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
          fontSize = fontSizeSp.sp,
          letterSpacing = 0.8.sp,
        ),
        color = effectiveText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
fun PixelIconButton(
  glyph: PixelGlyph,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  fill: Color = PanelSlate,
  highlight: Color = PanelHighlight,
  shade: Color = PanelSlateDeep,
  iconColor: Color = CreamWhite,
  iconSize: Dp = 20.dp,
) {
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()
  val shiftDp = if (pressed) 2.dp else 0.dp
  val shadowDp = if (pressed) 1.dp else 3.dp

  Box(
    modifier = modifier
      .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
      .offset { IntOffset(0, shiftDp.roundToPx()) }
      .pixelBevelBox(
        fill = fill,
        borderTop = highlight,
        borderBottom = shade,
        outline = VoidInk,
        shadowDepthDp = shadowDp,
        bevelDp = 2.dp,
        outlineDp = 2.5.dp,
      )
      .clickable(
        interactionSource = interaction,
        indication = null,
        role = Role.Button,
        onClickLabel = contentDescription,
        onClick = onClick,
      ),
    contentAlignment = Alignment.Center,
  ) {
    PixelIcon(
      glyph = glyph,
      color = iconColor,
      shadowColor = if (iconColor == VoidInk) null else VoidInk,
      modifier = Modifier.size(iconSize),
    )
  }
}

@Composable
fun PixelBadge(
  text: String,
  modifier: Modifier = Modifier,
  fill: Color = PanelSlateDeep,
  borderColor: Color = PanelHighlight,
  textColor: Color = CreamWhite,
  glyph: PixelGlyph? = null,
  glyphColor: Color = CoinGold,
) {
  Row(
    modifier = modifier
      .pixelBevelBox(
        fill = fill,
        borderTop = borderColor,
        borderBottom = VoidInk,
        outline = VoidInk,
        shadowDepthDp = 2.dp,
        bevelDp = 1.5.dp,
        outlineDp = 2.dp,
      )
      .padding(horizontal = 10.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    if (glyph != null) {
      PixelIcon(
        glyph = glyph,
        color = glyphColor,
        shadowColor = VoidInk,
        modifier = Modifier.size(14.dp),
      )
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
      color = textColor,
      maxLines = 1,
    )
  }
}

/**
 * Stepped pixel title text with hard 2-layer arcade drop shadow.
 */
@Composable
fun PixelOutlinedTitle(
  text: String,
  color: Color,
  fontSizeSp: Float,
  modifier: Modifier = Modifier,
  shadowOffsetDp: Dp = 4.dp,
  shadowColor: Color = VoidInk,
) {
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Text(
      text = text,
      style = MaterialTheme.typography.displayLarge.copy(
        fontSize = fontSizeSp.sp,
        letterSpacing = 2.sp,
      ),
      color = shadowColor,
      modifier = Modifier.offset(x = shadowOffsetDp, y = shadowOffsetDp),
      textAlign = TextAlign.Center,
      maxLines = 1,
    )
    Text(
      text = text,
      style = MaterialTheme.typography.displayLarge.copy(
        fontSize = fontSizeSp.sp,
        letterSpacing = 2.sp,
      ),
      color = color,
      textAlign = TextAlign.Center,
      maxLines = 1,
    )
  }
}

/**
 * Custom chunky pixel-art rocker switch for the Settings panel.
 */
@Composable
fun PixelToggleRow(
  label: String,
  checked: Boolean,
  onToggle: () -> Unit,
  glyph: PixelGlyph,
  onText: String,
  offText: String,
  subtitle: String? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .pixelBevelBox(
        fill = PanelSlateDeep,
        borderTop = PanelHighlight.copy(alpha = 0.5f),
        borderBottom = VoidInk,
        outline = VoidInk,
        shadowDepthDp = 2.dp,
        bevelDp = 2.dp,
        outlineDp = 2.dp,
      )
      .clickable(
        role = Role.Switch,
        onClick = onToggle,
      )
      .sizeIn(minHeight = 52.dp)
      .padding(horizontal = 12.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.weight(1f),
    ) {
      PixelIcon(
        glyph = glyph,
        color = if (checked) CoinGold else LockedGray,
        modifier = Modifier.size(18.dp),
      )
      Column {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
          color = CreamWhite,
          maxLines = 1,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
            color = TextDim,
            maxLines = 1,
          )
        }
      }
    }

    Spacer(modifier = Modifier.width(8.dp))

    Box(
      modifier = Modifier
        .width(68.dp)
        .height(34.dp)
        .pixelBevelBox(
          fill = if (checked) LeafEmerald else LockedGray,
          borderTop = if (checked) LeafEmeraldBright else PanelHighlight,
          borderBottom = if (checked) LeafDark else LockedDark,
          outline = VoidInk,
          shadowDepthDp = 0.dp,
          bevelDp = 2.dp,
          outlineDp = 2.dp,
        ),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = if (checked) onText else offText,
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp),
        color = if (checked) VoidInk else CreamWhite,
      )
    }
  }
}

/**
 * Full-screen overlay scrim that swallows ALL pointer input so zero touches ever leak
 * through menus, pause, settings, game over, or clear screens to the gameplay layer!
 */
@Composable
fun PixelModalScrim(
  scrimColor: Color = Color(0xC2090C16),
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(scrimColor)
      .drawBehind {
        // Subtle retro scanline-grid texture
        val step = 12f
        val lineColor = Color(0x16FFFFFF)
        var y = 0f
        while (y < size.height) {
          drawRect(color = lineColor, topLeft = Offset(0f, y), size = Size(size.width, 1.5f))
          y += step
        }
      }
      .pointerInput(Unit) {
        // Swallow every touch/drag event underneath this modal
        awaitPointerEventScope {
          while (true) {
            val event = awaitPointerEvent()
            event.changes.forEach { it.consume() }
          }
        }
      }
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(horizontal = 20.dp, vertical = 12.dp),
    contentAlignment = Alignment.Center,
    content = content,
  )
}

@Composable
fun PixelDialogFrame(
  title: String,
  titleColor: Color,
  modifier: Modifier = Modifier,
  bannerGlyph: PixelGlyph? = null,
  bannerColor: Color = HeroCoral,
  accentBarColor: Color = titleColor,
  content: @Composable ColumnScope.() -> Unit,
) {
  val pop by animateFloatAsState(
    targetValue = 1f,
    animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
    label = "dialog_pop",
  )

  PixelPanel(
    modifier = modifier
      .graphicsLayer {
        scaleX = pop
        scaleY = pop
      },
    fill = PanelSlate,
    highlight = PanelHighlight,
    shade = PanelSlateDeep,
    shadowDepth = 8.dp,
    showRivets = true,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Colored arcade header strip
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .pixelBevelBox(
            fill = PanelSlateDeep,
            borderTop = accentBarColor,
            borderBottom = VoidInk,
            outline = VoidInk,
            shadowDepthDp = 2.dp,
            bevelDp = 2.dp,
            outlineDp = 2.dp,
          )
          .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (bannerGlyph != null) {
          PixelIcon(
            glyph = bannerGlyph,
            color = bannerColor,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
        }
        PixelOutlinedTitle(
          text = title,
          color = titleColor,
          fontSizeSp = 18f,
          shadowOffsetDp = 2.5.dp,
        )
      }
      content()
    }
  }
}

@Composable
fun PixelStatCell(
  label: String,
  value: String,
  valueColor: Color,
  glyph: PixelGlyph? = null,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .pixelBevelBox(
        fill = PanelSlateDeep,
        borderTop = PanelHighlight.copy(alpha = 0.65f),
        borderBottom = VoidInk,
        outline = VoidInk,
        shadowDepthDp = 2.dp,
        bevelDp = 1.5.dp,
        outlineDp = 2.dp,
      )
      .padding(horizontal = 10.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (glyph != null) {
        PixelIcon(glyph = glyph, color = valueColor, modifier = Modifier.size(11.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
        color = TextDim,
        maxLines = 1,
      )
    }
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
      color = valueColor,
      maxLines = 1,
    )
  }
}

fun formatTimerCompact(seconds: Float): String {
  val total = seconds.toInt().coerceAtLeast(0)
  val m = total / 60
  val s = total % 60
  return "%02d:%02d".format(m, s)
}

val dangerButtonColors = Triple(DangerRed, HeroCoral, VoidInk)
