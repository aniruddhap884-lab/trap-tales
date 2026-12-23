package com.example.traptales.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.traptales.levels.LevelDefinition
import com.example.traptales.levels.LevelRegistry
import com.example.traptales.levels.WorldCatalog
import com.example.traptales.save_system.SaveData
import com.example.traptales.ui.MinimalArt.drawDoor
import com.example.traptales.ui.MinimalArt.drawHazardBlock
import com.example.traptales.ui.MinimalArt.drawHero
import com.example.traptales.ui.MinimalArt.drawSpikes
import com.example.traptales.ui.MinimalArt.drawSpring
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.LeafDark
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.LockedDark
import com.example.ui.theme.LockedGray
import com.example.ui.theme.PanelHighlight
import com.example.ui.theme.PanelSlate
import com.example.ui.theme.PanelSlateDeep
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.TextDim
import com.example.ui.theme.VoidInk

/**
 * Rebuilt 5-World × 3-Stage Level Selection screen (15 unique stages total).
 * Each world tab adopts that world's calm minimalist Level Devil palette and renders
 * sharp live MinimalArt previews for its 3 chambers.
 */
@Composable
fun LevelSelectScreen(
  saveData: SaveData,
  onSelectLevel: (Int) -> Unit,
  onBack: () -> Unit,
) {
  val initialWorld = remember(saveData.currentLevel) {
    ((saveData.currentLevel - 1) / 3 + 1).coerceIn(1, LevelRegistry.totalWorlds)
  }
  var selectedWorld by remember { mutableIntStateOf(initialWorld) }
  val activeWorldInfo = remember(selectedWorld) { WorldCatalog.byId(selectedWorld) }
  val worldLevels = remember(selectedWorld) { LevelRegistry.levelsForWorld(selectedWorld) }

  PixelModalScrim(scrimColor = Color(0xDC120F16)) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 920.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // TOP HEADER BAR
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        PixelIconButton(
          glyph = PixelGlyph.BACK,
          contentDescription = stringResource(R.string.btn_back),
          onClick = onBack,
          modifier = Modifier.testTag("back_button"),
        )

        PixelOutlinedTitle(
          text = "WORLD $selectedWorld · ${activeWorldInfo.name}",
          color = activeWorldInfo.palette.skyTop,
          fontSizeSp = 17f,
          shadowOffsetDp = 3.dp,
        )

        PixelBadge(
          text = "${saveData.completedLevels.size}/${LevelRegistry.totalLevels}",
          glyph = PixelGlyph.CHECK,
          glyphColor = LeafEmerald,
          textColor = CreamWhite,
        )
      }

      // 7 WORLD SELECTOR TABS
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        WorldCatalog.worlds.forEach { w ->
          val active = selectedWorld == w.id
          val clearedCount = w.stageIds.count { saveData.isCompleted(it) }
          val worldUnlocked = w.stageIds.any { saveData.isUnlocked(it) }
          val label = "${w.shortName}"

          PixelButton(
            text = label,
            onClick = { selectedWorld = w.id },
            compact = true,
            fontSizeSp = 9.5f,
            fill = if (active) w.palette.skyTop else PanelSlate,
            highlight = if (active) CreamWhite else PanelHighlight,
            shade = if (active) w.palette.blockFill else PanelSlateDeep,
            contentColor = if (active) VoidInk else if (worldUnlocked) CreamWhite else TextDim,
            icon = when {
              clearedCount == w.stageIds.size -> PixelGlyph.CHECK
              !worldUnlocked -> PixelGlyph.LOCK
              else -> null
            },
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("world_tab_${w.id}"),
          )
        }
      }

      // Subtitle tagline strip for the active world
      Text(
        text = activeWorldInfo.tagline,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.6.sp),
        color = activeWorldInfo.palette.skyBottom,
        textAlign = TextAlign.Center,
      )

      // ANIMATED 3-STAGE CARTRIDGE ROW FOR ACTIVE WORLD
      AnimatedContent(
        targetState = selectedWorld,
        transitionSpec = {
          (fadeIn(tween(170)) + scaleIn(initialScale = 0.96f, animationSpec = tween(170)))
            .togetherWith(fadeOut(tween(110)))
        },
        label = "world_stage_switch",
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
      ) { worldId ->
        val stages = remember(worldId) { LevelRegistry.levelsForWorld(worldId) }
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 2.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          stages.forEach { lvl ->
            StageTileCard(
              level = lvl,
              unlocked = saveData.isUnlocked(lvl.id),
              completed = saveData.isCompleted(lvl.id),
              bestTime = saveData.bestTime(lvl.id),
              onSelect = { onSelectLevel(lvl.id) },
              modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .testTag("level_card_${lvl.id}"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StageTileCard(
  level: LevelDefinition,
  unlocked: Boolean,
  completed: Boolean,
  bestTime: Float?,
  onSelect: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()

  val frameColor = when {
    completed -> LeafEmerald
    unlocked -> level.palette.skyTop
    else -> LockedGray
  }
  val bgFill = when {
    completed -> Color(0xFF1D332B)
    unlocked -> PanelSlate
    else -> LockedDark
  }

  Column(
    modifier = modifier
      .offset { IntOffset(0, if (pressed && unlocked) 3.dp.roundToPx() else 0) }
      .pixelBevelBox(
        fill = bgFill,
        borderTop = frameColor,
        borderBottom = PanelSlateDeep,
        outline = VoidInk,
        shadowDepthDp = if (pressed && unlocked) 1.dp else 5.dp,
        bevelDp = 3.dp,
        outlineDp = 3.dp,
        showRivets = true,
      )
      .clickable(
        interactionSource = interaction,
        indication = null,
        enabled = unlocked,
        role = Role.Button,
        onClick = onSelect,
      )
      .padding(10.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // Stage number + status pill
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = level.id.toString().padStart(2, '0'),
        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 16.sp),
        color = if (unlocked) CoinGold else LockedGray,
      )
      val statusText = when {
        completed -> stringResource(R.string.label_cleared)
        unlocked -> stringResource(R.string.label_ready)
        else -> stringResource(R.string.label_locked)
      }
      Box(
        modifier = Modifier
          .pixelBevelBox(
            fill = when {
              completed -> LeafDark
              unlocked -> level.palette.blockFill
              else -> VoidInk
            },
            borderTop = frameColor,
            borderBottom = VoidInk,
            shadowDepthDp = 0.dp,
            bevelDp = 1.dp,
            outlineDp = 1.5.dp,
          )
          .padding(horizontal = 6.dp, vertical = 2.dp),
      ) {
        Text(
          text = statusText,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
          color = if (unlocked) CreamWhite else TextDim,
        )
      }
    }

    // Minimalist Level Devil-style miniature chamber preview
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f)
        .padding(vertical = 6.dp)
        .pixelBevelBox(
          fill = VoidInk,
          borderTop = VoidInk,
          borderBottom = frameColor.copy(alpha = 0.55f),
          shadowDepthDp = 0.dp,
          bevelDp = 1.5.dp,
          outlineDp = 2.dp,
        )
        .padding(2.dp),
    ) {
      MinimalStagePreview(level = level, unlocked = unlocked, modifier = Modifier.fillMaxSize())
      if (!unlocked) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PixelIcon(glyph = PixelGlyph.LOCK, color = CreamWhite, modifier = Modifier.size(24.dp))
            Text(
              text = stringResource(R.string.hint_clear_prev, level.id - 1),
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
              color = CoinGold,
            )
          }
        }
      }
    }

    // Title & best clear time
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Text(
        text = level.title,
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp),
        color = if (unlocked) CreamWhite else TextDim,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
      Text(
        text = bestTime?.let { formatTimerCompact(it) } ?: "--:--",
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
        color = if (bestTime != null) SkyCyan else TextDim,
      )
    }
  }
}

@Composable
private fun MinimalStagePreview(
  level: LevelDefinition,
  unlocked: Boolean,
  modifier: Modifier = Modifier,
) {
  val spikePath = remember { Path() }
  val palette = level.palette
  Canvas(modifier = modifier) {
    drawRect(brush = Brush.verticalGradient(colors = listOf(palette.skyTop, palette.skyBottom)))
    val unit = (size.height / 5.5f).coerceAtLeast(10f)
    val groundY = size.height - unit * 1.1f

    // Clean ground silhouette (with pit hint for floor-trap stages)
    if (level.slidingFloors.isNotEmpty() || level.disappearing.isNotEmpty()) {
      drawRect(palette.blockFill, Offset(0f, groundY), Size(size.width * 0.36f, unit * 1.3f))
      drawRect(palette.blockFill, Offset(size.width * 0.56f, groundY), Size(size.width * 0.44f, unit * 1.3f))
      drawRect(palette.blockRim, Offset(0f, groundY), Size(size.width * 0.36f, unit * 0.16f))
      drawRect(palette.blockRim, Offset(size.width * 0.56f, groundY), Size(size.width * 0.44f, unit * 0.16f))
    } else {
      drawRect(palette.blockFill, Offset(0f, groundY), Size(size.width, unit * 1.3f))
      drawRect(palette.blockRim, Offset(0f, groundY), Size(size.width, unit * 0.16f))
    }

    // Mini hero silhouette
    drawHero(
      x = size.width * 0.14f,
      y = groundY - unit * 1.05f,
      w = unit * 0.85f,
      h = unit * 1.05f,
      facingRight = true,
      animTime = 0f,
      running = false,
      airborne = false,
      dead = false,
    )

    // Signature hazard silhouette per trap type
    when {
      level.rushers.isNotEmpty() -> drawHazardBlock(
        size.width * 0.46f, groundY - unit * 0.95f, unit * 0.95f, unit * 0.95f,
        palette.blockFill, palette.hazardColor, warning = false,
      )
      level.springs.isNotEmpty() -> drawSpring(
        size.width * 0.46f, groundY - unit * 0.85f, unit * 0.9f, unit * 0.85f,
        extended = false, inkColor = palette.blockFill,
      )
      level.hiddenSpikes.isNotEmpty() || level.staticSpikes.isNotEmpty() -> drawSpikes(
        size.width * 0.44f, groundY - unit * 0.9f, unit, unit * 0.9f,
        inverted = false, inkColor = palette.blockFill, accentColor = palette.hazardColor, reusablePath = spikePath,
      )
      else -> drawRect(
        color = palette.blockFill.copy(alpha = 0.35f),
        topLeft = Offset(size.width * 0.44f, groundY - unit * 1.15f),
        size = Size(unit * 0.7f, unit * 1.15f),
      )
    }

    // Exit door silhouette
    drawDoor(
      size.width * 0.74f, groundY - unit * 1.35f, unit * 1.1f, unit * 1.35f,
      unlocked = level.door.unlocked, isDecoy = false, time = 0f,
      frameColor = palette.blockFill, glowColor = Color(0xFF4CDDF7),
    )

    if (!unlocked) {
      drawRect(color = Color(0xAE0D0C14), topLeft = Offset.Zero, size = Size(size.width, size.height))
    }
  }
}
