package com.example.traptales.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.traptales.GameUiSnapshot
import com.example.traptales.levels.LevelRegistry
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.DangerDark
import com.example.ui.theme.DangerRed
import com.example.ui.theme.HeroCoral
import com.example.ui.theme.HeroCoralBright
import com.example.ui.theme.LeafDark
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.LeafEmeraldBright
import com.example.ui.theme.PanelHighlight
import com.example.ui.theme.PanelSlate
import com.example.ui.theme.PanelSlateDeep
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.VoidInk

/**
 * Full Settings panel in a compact 2-column landscape layout so everything fits cleanly
 * on mobile screens with zero scrolling required.
 */
@Composable
fun SettingsScreen(
  hud: GameUiSnapshot,
  onToggleSfx: () -> Unit,
  onToggleMusic: () -> Unit,
  onToggleHaptics: () -> Unit,
  onToggleAutoRespawn: () -> Unit,
  onResetProgress: () -> Unit,
  onClose: () -> Unit,
) {
  var confirmReset by remember { mutableStateOf(false) }

  PixelModalScrim {
    PixelDialogFrame(
      title = stringResource(R.string.title_settings),
      titleColor = SkyCyan,
      bannerGlyph = PixelGlyph.GEAR,
      bannerColor = SkyCyan,
      modifier = Modifier
        .widthIn(max = 660.dp)
        .fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
      ) {
        // LEFT COLUMN: Real Audio / Haptics / Gameplay toggles
        Column(
          modifier = Modifier.weight(1.3f),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          PixelToggleRow(
            label = stringResource(R.string.label_sfx),
            checked = hud.sfxEnabled,
            onToggle = onToggleSfx,
            glyph = if (hud.sfxEnabled) PixelGlyph.SFX_ON else PixelGlyph.SFX_OFF,
            onText = stringResource(R.string.label_on),
            offText = stringResource(R.string.label_off),
            modifier = Modifier.testTag("setting_sfx"),
          )
          PixelToggleRow(
            label = stringResource(R.string.label_music),
            checked = hud.musicEnabled,
            onToggle = onToggleMusic,
            glyph = if (hud.musicEnabled) PixelGlyph.MUSIC_ON else PixelGlyph.MUSIC_OFF,
            onText = stringResource(R.string.label_on),
            offText = stringResource(R.string.label_off),
            modifier = Modifier.testTag("setting_music"),
          )
          PixelToggleRow(
            label = stringResource(R.string.label_haptics),
            checked = hud.hapticsEnabled,
            onToggle = onToggleHaptics,
            glyph = PixelGlyph.BOLT,
            onText = stringResource(R.string.label_on),
            offText = stringResource(R.string.label_off),
            modifier = Modifier.testTag("setting_haptics"),
          )
          PixelToggleRow(
            label = stringResource(R.string.label_auto_respawn),
            subtitle = stringResource(
              if (hud.autoRespawn) R.string.hint_auto_respawn_on else R.string.hint_auto_respawn_off,
            ),
            checked = hud.autoRespawn,
            onToggle = onToggleAutoRespawn,
            glyph = PixelGlyph.SKULL,
            onText = stringResource(R.string.label_on),
            offText = stringResource(R.string.label_off),
            modifier = Modifier.testTag("setting_auto_respawn"),
          )
        }

        // RIGHT COLUMN: Cumulative stats + Reset Save + Done button
        Column(
          modifier = Modifier.weight(0.95f),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            PixelStatCell(
              label = stringResource(R.string.label_stages),
              value = "${hud.saveData.completedLevels.size}/${LevelRegistry.totalLevels}",
              valueColor = LeafEmerald,
              glyph = PixelGlyph.CHECK,
              modifier = Modifier.weight(1f),
            )
            PixelStatCell(
              label = stringResource(R.string.label_deaths),
              value = hud.saveData.totalDeaths.toString(),
              valueColor = HeroCoral,
              glyph = PixelGlyph.SKULL,
              modifier = Modifier.weight(1f),
            )
          }

          PixelButton(
            text = stringResource(if (confirmReset) R.string.btn_confirm_reset else R.string.btn_reset_save),
            onClick = {
              if (!confirmReset) {
                confirmReset = true
              } else {
                confirmReset = false
                onResetProgress()
              }
            },
            compact = true,
            fontSizeSp = 10f,
            fill = if (confirmReset) DangerRed else PanelSlateDeep,
            highlight = if (confirmReset) HeroCoralBright else PanelHighlight,
            shade = if (confirmReset) DangerDark else VoidInk,
            contentColor = if (confirmReset) CreamWhite else HeroCoralBright,
            icon = PixelGlyph.RESTART,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("reset_save_button"),
          )

          PixelButton(
            text = stringResource(R.string.btn_done),
            onClick = {
              confirmReset = false
              onClose()
            },
            fill = LeafEmerald,
            highlight = LeafEmeraldBright,
            shade = LeafDark,
            contentColor = VoidInk,
            icon = PixelGlyph.CHECK,
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("settings_done_button"),
          )
        }
      }
    }
  }
}
