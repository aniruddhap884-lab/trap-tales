package com.example.traptales.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.traptales.GameUiSnapshot
import com.example.traptales.ui.MinimalArt.drawHero
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.DangerDark
import com.example.ui.theme.DangerRed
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
import com.example.ui.theme.TextDim
import com.example.ui.theme.VoidInk
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ultra-minimal gameplay HUD: level number and Pause button only.
 * Zero coin, score, currency, or clutter indicators.
 */
@Composable
fun PlayingHudOverlay(
  hud: GameUiSnapshot,
  onPause: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .windowInsetsPadding(WindowInsets.statusBars)
      .padding(horizontal = 14.dp, vertical = 8.dp),
  ) {
    // Minimal level indicator (left)
    PixelBadge(
      text = "W${hud.worldId}-${hud.levelId}",
      textColor = SkyCyan,
      borderColor = SkyCyan.copy(alpha = 0.7f),
      modifier = Modifier.align(Alignment.CenterStart),
    )

    // Brief floating troll death quip toast during instant auto-respawn
    if (hud.deathBannerAlpha > 0.05f) {
      PixelBadge(
        text = hud.lastDeathQuip,
        fill = DangerDark.copy(alpha = hud.deathBannerAlpha),
        borderColor = CoinGold.copy(alpha = hud.deathBannerAlpha),
        textColor = CreamWhite.copy(alpha = hud.deathBannerAlpha),
        glyph = PixelGlyph.SKULL,
        glyphColor = CoinGold.copy(alpha = hud.deathBannerAlpha),
        modifier = Modifier.align(Alignment.Center),
      )
    }

    // Pause button (right, >= 48.dp touch target)
    PixelIconButton(
      glyph = PixelGlyph.PAUSE,
      contentDescription = stringResource(R.string.cd_pause),
      onClick = onPause,
      fill = CoinGold,
      highlight = CoinGoldBright,
      shade = Color(0xFFD97E18),
      iconColor = VoidInk,
      modifier = Modifier
        .align(Alignment.CenterEnd)
        .testTag("pause_button"),
    )
  }
}

/**
 * Rebuilt beveled arcade Pause Menu with live run stats and SFX/Music quick toggles.
 */
@Composable
fun PauseMenuOverlay(
  hud: GameUiSnapshot,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onLevels: () -> Unit,
  onToggleSfx: () -> Unit,
  onToggleMusic: () -> Unit,
  onHome: () -> Unit,
) {
  PixelModalScrim {
    PixelDialogFrame(
      title = stringResource(R.string.title_paused),
      titleColor = CoinGold,
      bannerGlyph = PixelGlyph.PAUSE,
      bannerColor = CoinGold,
      modifier = Modifier
        .widthIn(max = 460.dp)
        .fillMaxWidth(),
    ) {
      // Stage badge + mini run stats
      PixelBadge(
        text = "W${hud.worldId}-${hud.levelId} · ${hud.levelTitle}",
        borderColor = SkyCyan,
        textColor = SkyCyan,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PixelStatCell(
          label = stringResource(R.string.label_deaths),
          value = "${hud.deathsThisRun}",
          valueColor = HeroCoral,
          glyph = PixelGlyph.SKULL,
          modifier = Modifier.weight(1f),
        )
        PixelStatCell(
          label = stringResource(R.string.label_time),
          value = formatTimerCompact(hud.runTimeSec),
          valueColor = SkyCyan,
          modifier = Modifier.weight(1f),
        )
      }

      // Primary action
      PixelButton(
        text = stringResource(R.string.btn_resume),
        onClick = onResume,
        icon = PixelGlyph.PLAY,
        fill = LeafEmerald,
        highlight = LeafEmeraldBright,
        shade = LeafDark,
        contentColor = VoidInk,
        fontSizeSp = 13f,
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("resume_button"),
      )

      // Secondary row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PixelButton(
          text = stringResource(R.string.btn_restart),
          onClick = onRestart,
          compact = true,
          icon = PixelGlyph.RESTART,
          fill = SkyCyan,
          highlight = SkyCyanBright,
          shade = SkyCyanDark,
          contentColor = VoidInk,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("restart_button"),
        )
        PixelButton(
          text = stringResource(R.string.btn_levels),
          onClick = onLevels,
          compact = true,
          icon = PixelGlyph.GRID,
          fill = PanelSlate,
          highlight = PanelHighlight,
          shade = PanelSlateDeep,
          contentColor = CreamWhite,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("pause_levels_button"),
        )
      }

      // Bottom audio toggles + Home
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        PixelIconButton(
          glyph = if (hud.sfxEnabled) PixelGlyph.SFX_ON else PixelGlyph.SFX_OFF,
          contentDescription = stringResource(R.string.cd_sfx),
          onClick = onToggleSfx,
          fill = if (hud.sfxEnabled) PanelSlate else LockedDark,
          highlight = if (hud.sfxEnabled) SkyCyan else LockedGray,
          iconColor = if (hud.sfxEnabled) CreamWhite else HeroCoralBright,
          modifier = Modifier.testTag("pause_sfx_button"),
        )
        PixelIconButton(
          glyph = if (hud.musicEnabled) PixelGlyph.MUSIC_ON else PixelGlyph.MUSIC_OFF,
          contentDescription = stringResource(R.string.cd_music),
          onClick = onToggleMusic,
          fill = if (hud.musicEnabled) PanelSlate else LockedDark,
          highlight = if (hud.musicEnabled) CoinGold else LockedGray,
          iconColor = if (hud.musicEnabled) CoinGold else HeroCoralBright,
          modifier = Modifier.testTag("pause_music_button"),
        )
        PixelButton(
          text = stringResource(R.string.btn_home),
          onClick = onHome,
          compact = true,
          icon = PixelGlyph.HOME,
          fill = HeroCoral,
          highlight = HeroCoralBright,
          shade = HeroCoralDark,
          contentColor = CreamWhite,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("home_button"),
        )
      }
    }
  }
}

/**
 * Hilarious troll-style Game Over overlay with wobbling dead hero sprite,
 * fail badge, sarcastic death quip, and rapid Retry / Restart / Menu buttons.
 */
@Composable
fun GameOverOverlay(
  hud: GameUiSnapshot,
  elapsedTime: Float,
  onRetry: () -> Unit,
  onRestart: () -> Unit,
  onHome: () -> Unit,
) {
  val wobbleDeg = sin(elapsedTime * 7.5f) * 8f
  val bounceY = -kotlin.math.abs(sin(elapsedTime * 4.5f)) * 8f

  PixelModalScrim(scrimColor = Color(0xCC1E0910)) {
    PixelDialogFrame(
      title = stringResource(R.string.title_game_over),
      titleColor = DangerRed,
      bannerGlyph = PixelGlyph.SKULL,
      bannerColor = DangerRed,
      accentBarColor = DangerRed,
      modifier = Modifier
        .widthIn(max = 440.dp)
        .fillMaxWidth(),
    ) {
      // Animated dead hero mascot + FAIL # badge
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Canvas(
          modifier = Modifier
            .size(54.dp)
            .offset(y = bounceY.dp)
            .graphicsLayer { rotationZ = wobbleDeg },
        ) {
          drawHero(
            x = size.width * 0.1f,
            y = size.height * 0.06f,
            w = size.width * 0.8f,
            h = size.height * 0.88f,
            facingRight = true,
            animTime = elapsedTime,
            running = false,
            airborne = true,
            dead = true,
          )
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          PixelBadge(
            text = stringResource(R.string.label_fail_count, hud.deathsThisRun),
            fill = DangerDark,
            borderColor = DangerRed,
            textColor = CreamWhite,
          )
          Text(
            text = hud.lastDeathQuip,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
            color = CoinGold,
            textAlign = TextAlign.Start,
          )
        }
      }

      PixelButton(
        text = stringResource(R.string.btn_retry),
        onClick = onRetry,
        icon = PixelGlyph.RESTART,
        fill = HeroCoral,
        highlight = HeroCoralBright,
        shade = HeroCoralDark,
        contentColor = CreamWhite,
        fontSizeSp = 13f,
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag("retry_button"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PixelButton(
          text = stringResource(R.string.btn_restart),
          onClick = onRestart,
          compact = true,
          icon = PixelGlyph.BOLT,
          fill = PanelSlate,
          highlight = PanelHighlight,
          shade = PanelSlateDeep,
          contentColor = CreamWhite,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("gameover_restart_button"),
        )
        PixelButton(
          text = stringResource(R.string.btn_home),
          onClick = onHome,
          compact = true,
          icon = PixelGlyph.HOME,
          fill = PanelSlate,
          highlight = PanelHighlight,
          shade = PanelSlateDeep,
          contentColor = CreamWhite,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("home_button"),
        )
      }
    }
  }
}

/**
 * Celebratory Stage Clear overlay with pixel confetti shower,
 * bouncing happy hero Pip sprite, NEW BEST highlight, and Next / Replay / Menu buttons.
 */
@Composable
fun LevelCompleteOverlay(
  hud: GameUiSnapshot,
  elapsedTime: Float,
  onNextLevel: () -> Unit,
  onReplay: () -> Unit,
  onHome: () -> Unit,
) {
  val heroHop = -kotlin.math.abs(sin(elapsedTime * 6.5f)) * 9f

  PixelModalScrim(scrimColor = Color(0xC8091512)) {
    // Fullscreen pixel confetti layer behind dialog card!
    PixelConfettiLayer(elapsedTime = elapsedTime, modifier = Modifier.fillMaxSize())

    PixelDialogFrame(
      title = stringResource(if (hud.isFinalLevel) R.string.title_all_clear else R.string.title_level_complete),
      titleColor = LeafEmerald,
      bannerGlyph = PixelGlyph.CHECK,
      bannerColor = LeafEmeraldBright,
      accentBarColor = LeafEmerald,
      modifier = Modifier
        .widthIn(max = 470.dp)
        .fillMaxWidth(),
    ) {
      // Happy bouncing hero sprite + optional NEW BEST badge
      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Canvas(
          modifier = Modifier
            .size(52.dp)
            .offset(y = heroHop.dp),
        ) {
          drawHero(
            x = size.width * 0.12f,
            y = size.height * 0.08f,
            w = size.width * 0.76f,
            h = size.height * 0.84f,
            facingRight = true,
            animTime = elapsedTime,
            running = false,
            airborne = heroHop < -2f,
            dead = false,
          )
        }
        if (hud.isNewBestTime) {
          PixelBadge(
            text = stringResource(R.string.label_new_best),
            fill = CoinGold,
            borderColor = CoinGoldBright,
            textColor = VoidInk,
          )
        }
      }

      // Crisp progress stats grid (fails & time only)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PixelStatCell(
          label = stringResource(R.string.label_deaths),
          value = "${hud.deathsThisRun}",
          valueColor = HeroCoral,
          glyph = PixelGlyph.SKULL,
          modifier = Modifier.weight(1f),
        )
        PixelStatCell(
          label = stringResource(R.string.label_time),
          value = formatTimerCompact(hud.runTimeSec),
          valueColor = SkyCyan,
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(2.dp))

      PixelButton(
        text = stringResource(if (hud.isFinalLevel) R.string.btn_levels else R.string.btn_next_level),
        onClick = onNextLevel,
        icon = if (hud.isFinalLevel) PixelGlyph.GRID else PixelGlyph.PLAY,
        fill = LeafEmerald,
        highlight = LeafEmeraldBright,
        shade = LeafDark,
        contentColor = VoidInk,
        fontSizeSp = 13f,
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("next_level_button"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PixelButton(
          text = stringResource(R.string.btn_replay),
          onClick = onReplay,
          compact = true,
          icon = PixelGlyph.RESTART,
          fill = SkyCyan,
          highlight = SkyCyanBright,
          shade = SkyCyanDark,
          contentColor = VoidInk,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("replay_button"),
        )
        PixelButton(
          text = stringResource(R.string.btn_home),
          onClick = onHome,
          compact = true,
          icon = PixelGlyph.HOME,
          fill = PanelSlate,
          highlight = PanelHighlight,
          shade = PanelSlateDeep,
          contentColor = CreamWhite,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("home_button"),
        )
      }
    }
  }
}

@Composable
private fun PixelConfettiLayer(
  elapsedTime: Float,
  modifier: Modifier = Modifier,
) {
  val colors = remember {
    listOf(CoinGold, LeafEmerald, HeroCoral, SkyCyan, CreamWhite)
  }
  Canvas(modifier = modifier) {
    for (i in 0 until 28) {
      val speed = 0.22f + (i % 5) * 0.06f
      val px = (((i * 37) % 100) / 100f) * size.width + sin(elapsedTime * 2.2f + i) * 26f
      val py = ((elapsedTime * speed + i * 0.13f) % 1.15f) * size.height - 20f
      val w = if (i % 2 == 0) 10f else 7f
      val h = if (i % 3 == 0) 6f else 10f
      val sway = cos(elapsedTime * 4f + i)
      drawRect(
        color = colors[i % colors.size].copy(alpha = 0.90f),
        topLeft = Offset(px, py),
        size = Size((w * (0.45f + kotlin.math.abs(sway) * 0.55f)).coerceAtLeast(4f), h),
      )
    }
  }
}
