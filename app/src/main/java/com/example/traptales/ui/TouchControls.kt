package com.example.traptales.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.HeroCoral
import com.example.ui.theme.HeroCoralBright
import com.example.ui.theme.HeroCoralDark
import com.example.ui.theme.PanelHighlight
import com.example.ui.theme.PanelSlate
import com.example.ui.theme.PanelSlateDeep
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.VoidInk

/**
 * Rebuilt tactile pixel-art arcade controls for landscape Android play.
 * - Multi-touch sliding Left/Right cluster in one seamless pointer zone.
 * - Crisp beveled octagonal-feeling coral Jump cap button with press-down drop physics.
 * - Only mounted during ScreenPhase.PLAYING so zero touches leak through menus.
 */
@Composable
fun TouchControls(
  onLeftChanged: (Boolean) -> Unit,
  onRightChanged: (Boolean) -> Unit,
  onJumpChanged: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  var leftPressed by remember { mutableStateOf(false) }
  var rightPressed by remember { mutableStateOf(false) }
  var jumpPressed by remember { mutableStateOf(false) }

  val cdLeft = stringResource(R.string.cd_move_left)
  val cdRight = stringResource(R.string.cd_move_right)
  val cdJump = stringResource(R.string.cd_jump)

  Box(
    modifier = modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(horizontal = 20.dp, vertical = 14.dp),
  ) {
    // Left / Right directional arcade pad cluster
    Row(
      modifier = Modifier
        .align(Alignment.BottomStart)
        .pointerInput(Unit) {
          awaitPointerEventScope {
            while (true) {
              val event = awaitPointerEvent()
              val changes = event.changes
              val midX = size.width * 0.5f
              var l = false
              var r = false
              for (i in 0 until changes.size) {
                val c = changes[i]
                if (c.pressed) {
                  if (c.position.x < midX) l = true else r = true
                }
              }
              if (l != leftPressed) {
                leftPressed = l
                onLeftChanged(l)
              }
              if (r != rightPressed) {
                rightPressed = r
                onRightChanged(r)
              }
            }
          }
        },
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      ArcadeDirectionPad(
        glyph = PixelGlyph.ARROW_LEFT,
        pressed = leftPressed,
        contentDescription = cdLeft,
        modifier = Modifier
          .width(76.dp)
          .height(68.dp)
          .testTag("btn_left"),
      )

      ArcadeDirectionPad(
        glyph = PixelGlyph.ARROW_RIGHT,
        pressed = rightPressed,
        contentDescription = cdRight,
        modifier = Modifier
          .width(76.dp)
          .height(68.dp)
          .testTag("btn_right"),
      )
    }

    // Distinctive Coral Arcade Jump Cap Button
    val jumpShift = if (jumpPressed) 4.dp else 0.dp
    Box(
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .width(96.dp)
        .height(82.dp)
        .offset { IntOffset(0, jumpShift.roundToPx()) }
        .pointerInput(Unit) {
          awaitPointerEventScope {
            while (true) {
              val event = awaitPointerEvent()
              val changes = event.changes
              var down = false
              for (i in 0 until changes.size) {
                if (changes[i].pressed) {
                  down = true
                  break
                }
              }
              if (down != jumpPressed) {
                jumpPressed = down
                onJumpChanged(down)
              }
            }
          }
        }
        .pixelBevelBox(
          fill = if (jumpPressed) HeroCoralBright else HeroCoral.copy(alpha = 0.88f),
          borderTop = if (jumpPressed) CreamWhite else HeroCoralBright,
          borderBottom = HeroCoralDark,
          outline = VoidInk,
          shadowDepthDp = if (jumpPressed) 1.dp else 5.dp,
          bevelDp = 3.dp,
          outlineDp = 3.dp,
        )
        .semantics { contentDescription = cdJump }
        .testTag("btn_jump"),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        PixelIcon(
          glyph = PixelGlyph.ARROW_UP,
          color = CreamWhite,
          shadowColor = HeroCoralDark,
          modifier = Modifier.size(28.dp),
        )
        Text(
          text = stringResource(R.string.btn_jump),
          style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp, letterSpacing = 1.sp),
          color = CreamWhite,
        )
      }
    }
  }
}

@Composable
private fun ArcadeDirectionPad(
  glyph: PixelGlyph,
  pressed: Boolean,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val shift = if (pressed) 3.dp else 0.dp
  Box(
    modifier = modifier
      .offset { IntOffset(0, shift.roundToPx()) }
      .pixelBevelBox(
        fill = if (pressed) SkyCyan.copy(alpha = 0.88f) else PanelSlate.copy(alpha = 0.78f),
        borderTop = if (pressed) CreamWhite else PanelHighlight,
        borderBottom = if (pressed) VoidInk else PanelSlateDeep,
        outline = VoidInk,
        shadowDepthDp = if (pressed) 1.dp else 4.dp,
        bevelDp = 3.dp,
        outlineDp = 3.dp,
      )
      .semantics { this.contentDescription = contentDescription },
    contentAlignment = Alignment.Center,
  ) {
    PixelIcon(
      glyph = glyph,
      color = if (pressed) VoidInk else CreamWhite,
      shadowColor = if (pressed) null else VoidInk,
      modifier = Modifier.size(30.dp),
    )
  }
}
