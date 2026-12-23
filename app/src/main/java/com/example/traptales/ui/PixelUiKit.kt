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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Clean, flat minimalist Level Devil-style icons & UI chrome.
 * Crisp matte solid fills, bold flat borders, sharp flat offset drop shadows,
 * zero glossy candy reflections, zero retro scanlines.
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

@Composable
fun PixelIcon(
  glyph: PixelGlyph,
  color: Color,
  modifier: Modifier = Modifier,
  shadowColor: Color? = null,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val strokeW = (minOf(w, h) * 0.14f).coerceAtLeast(2f)
    val drawPass: (Color, Float) -> Unit = { c, oy ->
      when (glyph) {
        PixelGlyph.PLAY -> {
          val p = Path().apply {
            moveTo(w * 0.24f, h * 0.16f + oy)
            lineTo(w * 0.84f, h * 0.50f + oy)
            lineTo(w * 0.24f, h * 0.84f + oy)
            close()
          }
          drawPath(p, c)
        }
        PixelGlyph.PAUSE -> {
          drawRect(c, Offset(w * 0.20f, h * 0.16f + oy), Size(w * 0.22f, h * 0.68f))
          drawRect(c, Offset(w * 0.58f, h * 0.16f + oy), Size(w * 0.22f, h * 0.68f))
        }
        PixelGlyph.RESTART -> {
          drawArc(
            color = c,
            startAngle = 35f,
            sweepAngle = 290f,
            useCenter = false,
            topLeft = Offset(w * 0.16f, h * 0.16f + oy),
            size = Size(w * 0.68f, h * 0.68f),
            style = Stroke(width = strokeW, cap = StrokeCap.Butt),
          )
          val tip = Path().apply {
            moveTo(w * 0.68f, h * 0.10f + oy)
            lineTo(w * 0.88f, h * 0.30f + oy)
            lineTo(w * 0.60f, h * 0.34f + oy)
            close()
          }
          drawPath(tip, c)
        }
        PixelGlyph.HOME -> {
          val roof = Path().apply {
            moveTo(w * 0.10f, h * 0.48f + oy)
            lineTo(w * 0.50f, h * 0.14f + oy)
            lineTo(w * 0.90f, h * 0.48f + oy)
            close()
          }
          drawPath(roof, c)
          drawRect(c, Offset(w * 0.24f, h * 0.46f + oy), Size(w * 0.52f, h * 0.40f))
        }
        PixelGlyph.BACK, PixelGlyph.ARROW_LEFT -> {
          val p = Path().apply {
            moveTo(w * 0.66f, h * 0.18f + oy)
            lineTo(w * 0.26f, h * 0.50f + oy)
            lineTo(w * 0.66f, h * 0.82f + oy)
          }
          drawPath(p, c, style = Stroke(width = strokeW * 1.15f, cap = StrokeCap.Square, join = StrokeJoin.Miter))
        }
        PixelGlyph.ARROW_RIGHT -> {
          val p = Path().apply {
            moveTo(w * 0.34f, h * 0.18f + oy)
            lineTo(w * 0.74f, h * 0.50f + oy)
            lineTo(w * 0.34f, h * 0.82f + oy)
          }
          drawPath(p, c, style = Stroke(width = strokeW * 1.15f, cap = StrokeCap.Square, join = StrokeJoin.Miter))
        }
        PixelGlyph.ARROW_UP -> {
          val p = Path().apply {
            moveTo(w * 0.18f, h * 0.66f + oy)
            lineTo(w * 0.50f, h * 0.26f + oy)
            lineTo(w * 0.82f, h * 0.66f + oy)
          }
          drawPath(p, c, style = Stroke(width = strokeW * 1.15f, cap = StrokeCap.Square, join = StrokeJoin.Miter))
        }
        PixelGlyph.GEAR -> {
          val cx = w * 0.5f
          val cy = h * 0.5f + oy
          for (i in 0 until 6) {
            val a = i * (PI / 3.0)
            val tx = cx + cos(a).toFloat() * w * 0.32f
            val ty = cy + sin(a).toFloat() * h * 0.32f
            drawRect(c, Offset(tx - w * 0.10f, ty - h * 0.10f), Size(w * 0.20f, h * 0.20f))
          }
          drawCircle(c, w * 0.29f, Offset(cx, cy))
          drawCircle(Color(0x661B1115), w * 0.12f, Offset(cx, cy))
        }
        PixelGlyph.GRID -> {
          val pad = w * 0.14f
          val gap = w * 0.12f
          val sz = (w - pad * 2f - gap) * 0.5f
          drawRect(c, Offset(pad, pad + oy), Size(sz, sz))
          drawRect(c, Offset(pad + sz + gap, pad + oy), Size(sz, sz))
          drawRect(c, Offset(pad, pad + sz + gap + oy), Size(sz, sz))
          drawRect(c, Offset(pad + sz + gap, pad + sz + gap + oy), Size(sz, sz))
        }
        PixelGlyph.SFX_ON, PixelGlyph.SFX_OFF -> {
          val cone = Path().apply {
            moveTo(w * 0.16f, h * 0.36f + oy)
            lineTo(w * 0.34f, h * 0.36f + oy)
            lineTo(w * 0.56f, h * 0.18f + oy)
            lineTo(w * 0.56f, h * 0.82f + oy)
            lineTo(w * 0.34f, h * 0.64f + oy)
            lineTo(w * 0.16f, h * 0.64f + oy)
            close()
          }
          drawPath(cone, c)
          if (glyph == PixelGlyph.SFX_ON) {
            drawArc(c, -45f, 90f, false, Offset(w * 0.44f, h * 0.24f + oy), Size(w * 0.38f, h * 0.52f), style = Stroke(strokeW * 0.9f))
          } else {
            drawLine(c, Offset(w * 0.66f, h * 0.36f + oy), Offset(w * 0.88f, h * 0.64f + oy), strokeW * 0.9f)
            drawLine(c, Offset(w * 0.88f, h * 0.36f + oy), Offset(w * 0.66f, h * 0.64f + oy), strokeW * 0.9f)
          }
        }
        PixelGlyph.MUSIC_ON, PixelGlyph.MUSIC_OFF -> {
          drawRect(c, Offset(w * 0.18f, h * 0.60f + oy), Size(w * 0.24f, h * 0.22f))
          drawRect(c, Offset(w * 0.58f, h * 0.52f + oy), Size(w * 0.24f, h * 0.22f))
          drawLine(c, Offset(w * 0.38f, h * 0.72f + oy), Offset(w * 0.38f, h * 0.22f + oy), strokeW * 0.8f)
          drawLine(c, Offset(w * 0.78f, h * 0.64f + oy), Offset(w * 0.78f, h * 0.16f + oy), strokeW * 0.8f)
          drawLine(c, Offset(w * 0.38f, h * 0.22f + oy), Offset(w * 0.78f, h * 0.16f + oy), strokeW)
          if (glyph == PixelGlyph.MUSIC_OFF) {
            drawLine(c, Offset(w * 0.16f, h * 0.18f + oy), Offset(w * 0.84f, h * 0.84f + oy), strokeW * 0.9f)
          }
        }
        PixelGlyph.LOCK -> {
          drawArc(c, 180f, 180f, false, Offset(w * 0.28f, h * 0.14f + oy), Size(w * 0.44f, h * 0.44f), style = Stroke(strokeW * 0.95f))
          drawRect(c, Offset(w * 0.18f, h * 0.42f + oy), Size(w * 0.64f, h * 0.44f))
        }
        PixelGlyph.SKULL -> {
          drawRect(c, Offset(w * 0.20f, h * 0.16f + oy), Size(w * 0.60f, h * 0.50f))
          drawRect(c, Offset(w * 0.30f, h * 0.62f + oy), Size(w * 0.40f, h * 0.22f))
          drawRect(Color(0xBB1B1115), Offset(w * 0.31f, h * 0.34f + oy), Size(w * 0.13f, h * 0.14f))
          drawRect(Color(0xBB1B1115), Offset(w * 0.56f, h * 0.34f + oy), Size(w * 0.13f, h * 0.14f))
        }
        PixelGlyph.CHECK -> {
          val p = Path().apply {
            moveTo(w * 0.18f, h * 0.52f + oy)
            lineTo(w * 0.42f, h * 0.76f + oy)
            lineTo(w * 0.84f, h * 0.26f + oy)
          }
          drawPath(p, c, style = Stroke(width = strokeW * 1.25f, cap = StrokeCap.Square, join = StrokeJoin.Miter))
        }
        PixelGlyph.BOLT -> {
          val p = Path().apply {
            moveTo(w * 0.56f, h * 0.12f + oy)
            lineTo(w * 0.22f, h * 0.54f + oy)
            lineTo(w * 0.50f, h * 0.54f + oy)
            lineTo(w * 0.42f, h * 0.88f + oy)
            lineTo(w * 0.78f, h * 0.44f + oy)
            lineTo(w * 0.50f, h * 0.44f + oy)
            close()
          }
          drawPath(p, c)
        }
      }
    }
    if (shadowColor != null) {
      drawPass(shadowColor.copy(alpha = 0.40f), (h * 0.06f).coerceAtLeast(1.2f))
    }
    drawPass(color, 0f)
  }
}

/**
 * Clean flat Level Devil geometric card / button modifier:
 * crisp matte fill, thin solid border, hard flat offset shadow.
 */
fun Modifier.pixelBevelBox(
  fill: Color,
  @Suppress("UNUSED_PARAMETER") borderTop: Color,
  @Suppress("UNUSED_PARAMETER") borderBottom: Color,
  outline: Color = VoidInk,
  shadowDepthDp: Dp = 4.dp,
  @Suppress("UNUSED_PARAMETER") bevelDp: Dp = 2.dp,
  outlineDp: Dp = 2.5.dp,
  @Suppress("UNUSED_PARAMETER") showRivets: Boolean = false,
): Modifier = this.drawBehind {
  val s = shadowDepthDp.toPx()
  val o = outlineDp.toPx()
  val w = size.width
  val h = size.height
  val r = CornerRadius(6.dp.toPx(), 6.dp.toPx())

  if (s > 0f) {
    drawRoundRect(
      color = outline,
      topLeft = Offset(s * 0.4f, s),
      size = Size(w, h),
      cornerRadius = r,
    )
  }
  drawRoundRect(
    color = fill,
    topLeft = Offset.Zero,
    size = Size(w, h),
    cornerRadius = r,
  )
  drawRoundRect(
    color = outline,
    topLeft = Offset.Zero,
    size = Size(w, h),
    cornerRadius = r,
    style = Stroke(width = o),
  )
}

@Composable
fun PixelPanel(
  modifier: Modifier = Modifier,
  fill: Color = PanelSlate,
  highlight: Color = PanelHighlight,
  shade: Color = PanelSlateDeep,
  shadowDepth: Dp = 6.dp,
  showRivets: Boolean = false,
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
        outlineDp = 3.dp,
        showRivets = showRivets,
      )
      .padding(6.dp),
    content = content,
  )
}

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
  fontSizeSp: Float = if (compact) 12f else 15f,
) {
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()
  val shiftDp = if (pressed && enabled) 3.dp else 0.dp
  val shadowDp = if (pressed && enabled) 1.dp else 4.dp

  val effectiveFill = if (enabled) fill else LockedGray
  val effectiveText = if (enabled) contentColor else TextDim

  Box(
    modifier = modifier
      .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
      .offset { IntOffset(0, shiftDp.roundToPx()) }
      .pixelBevelBox(
        fill = effectiveFill,
        borderTop = highlight,
        borderBottom = shade,
        outline = VoidInk,
        shadowDepthDp = shadowDp,
        outlineDp = 2.5.dp,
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
          modifier = Modifier.size(if (compact) 15.dp else 18.dp),
        )
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
          fontSize = fontSizeSp.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.6.sp,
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
  iconSize: Dp = 21.dp,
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
      modifier = Modifier.size(iconSize),
    )
  }
}

@Composable
fun PixelBadge(
  text: String,
  modifier: Modifier = Modifier,
  fill: Color = PanelSlateDeep,
  borderColor: Color = VoidInk,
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
        outline = borderColor,
        shadowDepthDp = 2.dp,
        outlineDp = 2.dp,
      )
      .padding(horizontal = 11.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    if (glyph != null) {
      PixelIcon(glyph = glyph, color = glyphColor, modifier = Modifier.size(14.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold),
      color = textColor,
      maxLines = 1,
    )
  }
}

@Composable
fun PixelOutlinedTitle(
  text: String,
  color: Color,
  fontSizeSp: Float,
  modifier: Modifier = Modifier,
  shadowOffsetDp: Dp = 3.dp,
  shadowColor: Color = VoidInk,
) {
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Text(
      text = text,
      style = MaterialTheme.typography.displayLarge.copy(
        fontSize = fontSizeSp.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
      ),
      color = shadowColor,
      modifier = Modifier.offset(x = shadowOffsetDp * 0.45f, y = shadowOffsetDp),
      textAlign = TextAlign.Center,
      maxLines = 1,
    )
    Text(
      text = text,
      style = MaterialTheme.typography.displayLarge.copy(
        fontSize = fontSizeSp.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
      ),
      color = color,
      textAlign = TextAlign.Center,
      maxLines = 1,
    )
  }
}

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
        borderTop = PanelSlate,
        borderBottom = VoidInk,
        outline = VoidInk,
        shadowDepthDp = 2.dp,
        outlineDp = 2.dp,
      )
      .clickable(role = Role.Switch, onClick = onToggle)
      .sizeIn(minHeight = 52.dp)
      .padding(horizontal = 14.dp, vertical = 6.dp),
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
          style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
          color = CreamWhite,
          maxLines = 1,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = TextDim,
            maxLines = 1,
          )
        }
      }
    }

    Spacer(modifier = Modifier.width(8.dp))

    Box(
      modifier = Modifier
        .width(66.dp)
        .height(32.dp)
        .pixelBevelBox(
          fill = if (checked) LeafEmerald else LockedGray,
          borderTop = if (checked) LeafEmeraldBright else PanelHighlight,
          borderBottom = if (checked) LeafDark else LockedDark,
          outline = VoidInk,
          shadowDepthDp = 0.dp,
          outlineDp = 2.dp,
        ),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = if (checked) onText else offText,
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
        color = if (checked) VoidInk else CreamWhite,
      )
    }
  }
}

@Composable
fun PixelModalScrim(
  scrimColor: Color = Color(0xC81A1014),
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(scrimColor)
      .pointerInput(Unit) {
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
    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
    label = "dialog_pop",
  )

  PixelPanel(
    modifier = modifier.graphicsLayer {
      scaleX = pop
      scaleY = pop
    },
    fill = PanelSlate,
    highlight = PanelHighlight,
    shade = PanelSlateDeep,
    shadowDepth = 6.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .pixelBevelBox(
            fill = PanelSlateDeep,
            borderTop = accentBarColor,
            borderBottom = VoidInk,
            outline = accentBarColor,
            shadowDepthDp = 2.dp,
            outlineDp = 2.dp,
          )
          .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (bannerGlyph != null) {
          PixelIcon(glyph = bannerGlyph, color = bannerColor, modifier = Modifier.size(20.dp))
          Spacer(modifier = Modifier.width(10.dp))
        }
        PixelOutlinedTitle(
          text = title,
          color = titleColor,
          fontSizeSp = 21f,
          shadowOffsetDp = 2.dp,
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
        borderTop = PanelSlate,
        borderBottom = VoidInk,
        outline = VoidInk,
        shadowDepthDp = 2.dp,
        outlineDp = 2.dp,
      )
      .padding(horizontal = 10.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(5.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (glyph != null) {
        PixelIcon(glyph = glyph, color = valueColor, modifier = Modifier.size(12.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
        color = TextDim,
        maxLines = 1,
      )
    }
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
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
