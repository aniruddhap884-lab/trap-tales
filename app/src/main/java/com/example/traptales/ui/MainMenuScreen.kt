package com.example.traptales.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.traptales.levels.LevelRegistry
import com.example.traptales.save_system.SaveData
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.HeroCoral
import com.example.ui.theme.HeroCoralBright
import com.example.ui.theme.HeroCoralDark
import com.example.ui.theme.LeafDark
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.LeafEmeraldBright
import com.example.ui.theme.LockedDark
import com.example.ui.theme.LockedGray
import com.example.ui.theme.PanelHighlight
import com.example.ui.theme.PanelSlate
import com.example.ui.theme.PanelSlateDeep
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SkyCyanBright
import com.example.ui.theme.SkyCyanDark
import com.example.ui.theme.VoidInk

/**
 * Clean flat-minimalist Level Devil Main Menu floating over the animated warm chamber diorama.
 */
@Composable
fun MainMenuScreen(
  saveData: SaveData,
  sfxEnabled: Boolean,
  musicEnabled: Boolean,
  onPlay: () -> Unit,
  onOpenLevels: () -> Unit,
  onOpenSettings: () -> Unit,
  onToggleSfx: () -> Unit,
  onToggleMusic: () -> Unit,
) {
  val bobTransition = rememberInfiniteTransition(label = "title_bob_transition")
  val titleBobPx by bobTransition.animateFloat(
    initialValue = -5f,
    targetValue = 5f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "title_bob",
  )
  val entrance by animateFloatAsState(
    targetValue = 1f,
    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
    label = "menu_entrance",
  )

  Box(
    modifier = Modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(horizontal = 22.dp, vertical = 14.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        PixelBadge(
          text = "${saveData.completedLevels.size}/${LevelRegistry.totalLevels}",
          glyph = PixelGlyph.CHECK,
          glyphColor = LeafEmerald,
          textColor = CreamWhite,
          borderColor = VoidInk,
        )
        if (saveData.totalDeaths > 0) {
          PixelBadge(
            text = "${saveData.totalDeaths}",
            glyph = PixelGlyph.SKULL,
            glyphColor = HeroCoral,
            textColor = CreamWhite,
            borderColor = VoidInk,
          )
        }
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        PixelIconButton(
          glyph = if (sfxEnabled) PixelGlyph.SFX_ON else PixelGlyph.SFX_OFF,
          contentDescription = stringResource(R.string.cd_sfx),
          onClick = onToggleSfx,
          fill = if (sfxEnabled) PanelSlate else LockedDark,
          highlight = PanelHighlight,
          iconColor = if (sfxEnabled) CreamWhite else HeroCoralBright,
          modifier = Modifier.testTag("sfx_toggle_button"),
        )
        PixelIconButton(
          glyph = if (musicEnabled) PixelGlyph.MUSIC_ON else PixelGlyph.MUSIC_OFF,
          contentDescription = stringResource(R.string.cd_music),
          onClick = onToggleMusic,
          fill = if (musicEnabled) PanelSlate else LockedDark,
          highlight = PanelHighlight,
          iconColor = if (musicEnabled) CoinGold else HeroCoralBright,
          modifier = Modifier.testTag("music_toggle_button"),
        )
        PixelIconButton(
          glyph = PixelGlyph.GEAR,
          contentDescription = stringResource(R.string.cd_settings),
          onClick = onOpenSettings,
          fill = PanelSlate,
          highlight = PanelHighlight,
          iconColor = CreamWhite,
          modifier = Modifier.testTag("settings_icon_button"),
        )
      }
    }

    Column(
      modifier = Modifier
        .align(Alignment.Center)
        .offset(y = (-16).dp)
        .graphicsLayer {
          scaleX = entrance
          scaleY = entrance
        },
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.graphicsLayer { translationY = titleBobPx },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .pixelBevelBox(
              fill = HeroCoral,
              borderTop = HeroCoralBright,
              borderBottom = HeroCoralDark,
              outline = VoidInk,
              shadowDepthDp = 5.dp,
              outlineDp = 3.5.dp,
            )
            .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
          PixelOutlinedTitle(
            text = stringResource(R.string.title_trap),
            color = CreamWhite,
            fontSizeSp = 38f,
            shadowOffsetDp = 2.5.dp,
            shadowColor = VoidInk,
          )
        }
        Box(
          modifier = Modifier
            .pixelBevelBox(
              fill = VoidInk,
              borderTop = PanelSlate,
              borderBottom = VoidInk,
              outline = VoidInk,
              shadowDepthDp = 5.dp,
              outlineDp = 3.5.dp,
            )
            .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
          PixelOutlinedTitle(
            text = stringResource(R.string.title_tales),
            color = CreamWhite,
            fontSizeSp = 38f,
            shadowOffsetDp = 0.dp,
            shadowColor = Color.Transparent,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Box(
        modifier = Modifier
          .pixelBevelBox(
            fill = PanelSlateDeep,
            borderTop = PanelSlate,
            borderBottom = VoidInk,
            outline = VoidInk,
            shadowDepthDp = 2.dp,
            outlineDp = 2.dp,
          )
          .padding(horizontal = 14.dp, vertical = 4.dp),
      ) {
        Text(
          text = stringResource(R.string.title_subtitle),
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.4.sp,
          ),
          color = CreamWhite,
        )
      }

      Spacer(modifier = Modifier.height(22.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        PixelButton(
          text = stringResource(R.string.btn_play),
          onClick = onPlay,
          icon = PixelGlyph.PLAY,
          fill = VoidInk,
          highlight = PanelSlate,
          shade = VoidInk,
          contentColor = CreamWhite,
          fontSizeSp = 17f,
          modifier = Modifier
            .width(172.dp)
            .height(56.dp)
            .testTag("play_button"),
        )

        PixelButton(
          text = stringResource(R.string.btn_levels),
          onClick = onOpenLevels,
          icon = PixelGlyph.GRID,
          fill = SkyCyan,
          highlight = SkyCyanBright,
          shade = SkyCyanDark,
          contentColor = VoidInk,
          fontSizeSp = 15f,
          modifier = Modifier
            .width(158.dp)
            .height(56.dp)
            .testTag("levels_button"),
        )

        PixelButton(
          text = stringResource(R.string.btn_settings),
          onClick = onOpenSettings,
          icon = PixelGlyph.GEAR,
          fill = PanelSlate,
          highlight = PanelHighlight,
          shade = PanelSlateDeep,
          contentColor = CreamWhite,
          fontSizeSp = 14f,
          modifier = Modifier
            .width(146.dp)
            .height(56.dp)
            .testTag("settings_button"),
        )
      }
    }
  }
}
