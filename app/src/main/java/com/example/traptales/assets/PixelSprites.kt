package com.example.traptales.assets

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

enum class Biome {
  MEADOW,
  RUINS,
  CITADEL,
}

data class BiomeTiles(
  val groundTop: ImageBitmap,
  val groundFill: ImageBitmap,
  val hiddenSpikeTop: ImageBitmap,
  val crumbleNormal: ImageBitmap,
  val crumbleCracked: ImageBitmap,
  val movingPlatform: ImageBitmap,
  val gateClosed: ImageBitmap,
  val bushDecor: ImageBitmap,
  val fallingBlock: ImageBitmap,
)

data class SpriteAtlas(
  val heroIdle: List<ImageBitmap>,
  val heroWalk: List<ImageBitmap>,
  val heroRun: List<ImageBitmap>,
  val heroJump: ImageBitmap,
  val heroFall: ImageBitmap,
  val heroDeath: ImageBitmap,
  val spikeUp: ImageBitmap,
  val spikeDown: ImageBitmap,
  val flagInactive: ImageBitmap,
  val flagActive: List<ImageBitmap>,
  val doorLocked: ImageBitmap,
  val doorOpen: List<ImageBitmap>,
  val switchUp: ImageBitmap,
  val switchDown: ImageBitmap,
  val springIdle: ImageBitmap,
  val springUp: ImageBitmap,
  val cloud: ImageBitmap,
  val signRight: ImageBitmap,
  val signLeft: ImageBitmap,
  val signUp: ImageBitmap,
  val decoyDoor: ImageBitmap,
  val rusherBlock: ImageBitmap,
  val biomes: Map<Biome, BiomeTiles>,
)

/**
 * Generates crisp 16x16 and 24x12 pixel-art ImageBitmaps at startup.
 * Rendered with FilterQuality.None on Canvas for authentic razor-sharp pixels.
 */
object PixelSprites {
  private val colorMap = mapOf(
    '.' to 0x00000000,
    'k' to 0xFF1A1423.toInt(), // Deep pixel outline
    // Hero "Pip"
    'r' to 0xFFFF5A4E.toInt(), // Coral hood
    'R' to 0xFFD9363E.toInt(), // Hood shade
    's' to 0xFFFFB2A6.toInt(), // Hood highlight
    'f' to 0xFFFFD5B0.toInt(), // Skin
    'F' to 0xFFE8A882.toInt(), // Cheek/skin shade
    'w' to 0xFFFFF8E7.toInt(), // Cream scarf/trim
    'g' to 0xFF39B56A.toInt(), // Tunic green
    'G' to 0xFF217A4A.toInt(), // Tunic shade
    'b' to 0xFF7A4B31.toInt(), // Boots/gloves
    'B' to 0xFF4D2E1E.toInt(), // Boot dark
    'e' to 0xFF221A2E.toInt(), // Eye
    'p' to 0xFFFF8F8F.toInt(), // Blush
    // Spikes & Metal
    'm' to 0xFFC7D5E8.toInt(), // Light steel
    'M' to 0xFF7E92B0.toInt(), // Mid steel
    'd' to 0xFF44526E.toInt(), // Dark steel
    'x' to 0xFFFFFFFF.toInt(), // Pure shine
    // Gold accents
    'y' to 0xFFFFE259.toInt(), // Bright gold
    'Y' to 0xFFFFBD26.toInt(), // Gold mid
    'o' to 0xFFD97E18.toInt(), // Gold shadow
    // Switch / Spring / Door / Flag
    'c' to 0xFF56E0F5.toInt(), // Cyan banner
    'C' to 0xFF2196C4.toInt(), // Cyan shade
    'n' to 0xFF45D46B.toInt(), // Emerald pressed
    'N' to 0xFF238F46.toInt(), // Emerald shade
    't' to 0xFFB06D3E.toInt(), // Wood light
    'T' to 0xFF784426.toInt(), // Wood dark
    'u' to 0xFF4A2A1A.toInt(), // Door recess
    'v' to 0xFF8EF6FF.toInt(), // Portal glow
    'q' to 0xFFFF385C.toInt(), // Crimson alert
    'Q' to 0xFFB31E40.toInt(), // Crimson dark
    // Cloud
    'l' to 0xFFDCEBFF.toInt(),
  )

  fun buildAtlas(): SpriteAtlas {
    val biomes = Biome.entries.associateWith { buildBiomeTiles(it) }
    return SpriteAtlas(
      heroIdle = listOf(heroIdle0(), heroIdle1()),
      heroWalk = listOf(heroWalk0(), heroWalk1(), heroWalk0(), heroWalk2()),
      heroRun = listOf(heroRun0(), heroRun1()),
      heroJump = heroJump(),
      heroFall = heroFall(),
      heroDeath = heroDeath(),
      spikeUp = spikeUp(),
      spikeDown = spikeDown(),
      flagInactive = flagInactive(),
      flagActive = listOf(flagActive0(), flagActive1()),
      doorLocked = doorLocked(),
      doorOpen = listOf(doorOpen0(), doorOpen1()),
      switchUp = switchTile(pressed = false),
      switchDown = switchTile(pressed = true),
      springIdle = springTile(extended = false),
      springUp = springTile(extended = true),
      cloud = cloudBitmap(),
      signRight = signRightBitmap(),
      signLeft = signLeftBitmap(),
      signUp = signUpBitmap(),
      decoyDoor = decoyDoorBitmap(),
      rusherBlock = rusherBlockBitmap(),
      biomes = biomes,
    )
  }

  private fun parse(rows: List<String>, customPalette: Map<Char, Int> = emptyMap()): ImageBitmap {
    val h = rows.size
    val w = rows[0].length
    val pixels = IntArray(w * h)
    for (y in 0 until h) {
      val row = rows[y]
      for (x in 0 until w) {
        val ch = if (x < row.length) row[x] else '.'
        pixels[y * w + x] = customPalette[ch] ?: colorMap[ch] ?: 0
      }
    }
    val bmp = Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    return bmp.asImageBitmap()
  }

  private fun heroIdle0() = parse(
    listOf(
      ".....kkkkkk.....",
      "....kssrrrkk....",
      "...ksrrrrrrRk...",
      "..krrwwwwwwrrk..",
      "..krwkffffkwRk..",
      "..krwkeffekwrk..",
      "..kRwpfFFfpwRk..",
      "...kRwwwwwwRk...",
      "....kggwwggk....",
      "...kggggggggk...",
      "..kbfgGggGgfBk..",
      "..kBkGGGGGGkBk..",
      "....kbb..bbk....",
      "....kbb..bbk....",
      "...kBBk..kBBk...",
      "...kkkk..kkkk...",
    )
  )

  private fun heroIdle1() = parse(
    listOf(
      "................",
      ".....kkkkkk.....",
      "....kssrrrkk....",
      "...ksrrrrrrRk...",
      "..krrwwwwwwrrk..",
      "..krwkffffkwRk..",
      "..krwkffffkwrk..",
      "..kRwpfFFfpwRk..",
      "...kRwwwwwwRk...",
      "....kggwwggk....",
      "...kggggggggk...",
      "..kbfgGggGgfBk..",
      "...kKGGGGGGk....",
      "....kbb..bbk....",
      "...kBBk..kBBk...",
      "...kkkk..kkkk...",
    ),
    mapOf('K' to 0xFF1A1423.toInt()),
  )

  private fun heroWalk0() = parse(
    listOf(
      ".....kkkkkk.....",
      "....kssrrrkk....",
      "...ksrrrrrrRk...",
      "..krrwwwwwwrrk..",
      "..krwkffffkwRk..",
      "..krwkeffekwrk..",
      "..kRwpfFFfpwRk..",
      "..kkRwwwwwwRk...",
      ".kwwkggwwggk....",
      "..k.kggggggggk..",
      "...kbfGGGGgfBk..",
      "...kBk.GG.kBk...",
      "...kbb....bbk...",
      "..kBBk....kBBk..",
      "..kkkk.....kkk..",
      "................",
    )
  )

  private fun heroWalk1() = parse(
    listOf(
      "................",
      ".....kkkkkk.....",
      "....kssrrrkk....",
      "...ksrrrrrrRk...",
      "..krrwwwwwwrrk..",
      "..krwkffffkwRk..",
      "..krwkeffekwrk..",
      "..kRwpfFFfpwRk..",
      "...kRwwwwwwRk...",
      ".kwkgggwwggk....",
      "..k.kggggggggk..",
      "...kbgGGGGgfk...",
      "....kbb..bbk....",
      "....kBBk.kBBk...",
      "....kkkk.kkkk...",
      "................",
    )
  )

  private fun heroWalk2() = parse(
    listOf(
      ".....kkkkkk.....",
      "....kssrrrkk....",
      "...ksrrrrrrRk...",
      "..krrwwwwwwrrk..",
      "..krwkffffkwRk..",
      "..krwkeffekwrk..",
      "..kRwpfFFfpwRk..",
      "...kRwwwwwwRk...",
      ".kwwkggwwggk....",
      "...kggggggggk...",
      "...kbfGGGGgBk...",
      ".....kbb.bbk....",
      "....kbb...bbk...",
      "...kBBk...kBBk..",
      "...kkkk...kkkk..",
      "................",
    )
  )

  private fun heroRun0() = parse(
    listOf(
      "......kkkkkk....",
      ".....kssrrrkk...",
      "....ksrrrrrrRk..",
      "...krrwwwwwwrrk.",
      "...krwkffffkwRk.",
      "...krwkeffekwrk.",
      "...kRwpfFFfpwRk.",
      ".kkkRwwwwwwRk...",
      "kwwwkggwwggk.k..",
      ".kk.kggggggggfk.",
      "...kbfGGGGgBk...",
      "..kbbk.GG..kbbk.",
      ".kBBk......kBBk.",
      ".kkkk......kkkk.",
      "................",
      "................",
    )
  )

  private fun heroRun1() = parse(
    listOf(
      "................",
      "......kkkkkk....",
      ".....kssrrrkk...",
      "....ksrrrrrrRk..",
      "...krrwwwwwwrrk.",
      "...krwkffffkwRk.",
      "...krwkeffekwrk.",
      "..kkRwpfFFfpwRk.",
      ".kwwkwwwwwwRk...",
      "..kk.kggwwggk...",
      "....kggggggggk..",
      "...kbfGGGGggfk..",
      "....kbb..bbk....",
      "...kBBk..kBBk...",
      "...kkkk..kkkk...",
      "................",
    )
  )

  private fun heroJump() = parse(
    listOf(
      ".k...kkkkkk...k.",
      "kfk.kssrrrkk.kfk",
      ".k.ksrrrrrrRk.k.",
      ".k.krrwwwwwwrrk.",
      "..kkrwkffffkwRk.",
      "...krwkeffekwrk.",
      "...kRwpfFFfpwRk.",
      "...kRwwwwwwRk...",
      "..kggkggwwggk...",
      ".kwwkggggggggk..",
      "..k.kGGGGGGGGk..",
      "....kbb...bbk...",
      "...kBBk...kBBk..",
      "...kkkk...kkkk..",
      "................",
      "................",
    )
  )

  private fun heroFall() = parse(
    listOf(
      "kk...kkkkkk...kk",
      "kfk.kssrrrkk.kfk",
      ".kwksrrrrrrRkwk.",
      "..kkrrwwwwwwrrk.",
      "...krwkffffkwRk.",
      "...krwkeffekwrk.",
      "...kRwkeFFekwrk.",
      "...kRwwwwwwRk...",
      "....kggwwggk....",
      "...kggggggggk...",
      "...kGGGGGGGGk...",
      "....kbb..bbk....",
      "...kBBk..kBBk...",
      "...kkkk..kkkk...",
      "................",
      "................",
    )
  )

  private fun heroDeath() = parse(
    listOf(
      ".....kkkkkk.....",
      "....kssrrrkk....",
      "...ksrrrrrrRk...",
      "..krrwwwwwwrrk..",
      "..krwkekffkeRk..",
      "..krwkfkeekfRk..",
      "..kRwkekffkeRk..",
      "...kRwwwwwwRk...",
      "..kbfggwwggfbk..",
      ".kBkggggggggkBk.",
      "..k.kGGGGGGk.k..",
      "....kbb..bbk....",
      "...kBBk..kBBk...",
      "...kkkk..kkkk...",
      "................",
      "................",
    )
  )

  private fun spikeUp() = parse(
    listOf(
      "................",
      "................",
      "................",
      "................",
      ".......kk.......",
      "......kxxk......",
      ".....kxmmmk.....",
      ".....kxmmMk.....",
      "....kxmmMMMk....",
      "...kxmmMMMMMk...",
      "...kxmmMMMMdk...",
      "..kxmmMMMMdddk..",
      ".kxmmMMMMdddddk.",
      ".kMMMMMMMMddddk.",
      "kkkkkkkkkkkkkkkk",
      "kddddddddddddddk",
    )
  )

  private fun spikeDown() = parse(
    listOf(
      "kddddddddddddddk",
      "kkkkkkkkkkkkkkkk",
      ".kMMMMMMMMddddk.",
      ".kxmmMMMMdddddk.",
      "..kxmmMMMMdddk..",
      "...kxmmMMMMdk...",
      "...kxmmMMMMMk...",
      "....kxmmMMMk....",
      ".....kxmmMk.....",
      ".....kxmmmk.....",
      "......kxxk......",
      ".......kk.......",
      "................",
      "................",
      "................",
      "................",
    )
  )

  private fun flagInactive() = parse(
    listOf(
      ".....kkk........",
      "....kytk........",
      "....ktTk.kk.....",
      "....ktTkkMMk....",
      "....ktTkdMMk....",
      "....ktTkkddk....",
      "....ktTk........",
      "....ktTk........",
      "....ktTk........",
      "....ktTk........",
      "....ktTk........",
      "....ktTk........",
      "....ktTk........",
      "...kkttkk.......",
      "..kTTTTTTk......",
      "..kkkkkkkk......",
    )
  )

  private fun flagActive0() = parse(
    listOf(
      ".....kkk........",
      "....kytkkkkkkkk.",
      "....ktTkccccccck",
      "....ktTkcxxxccCk",
      "....ktTkccxcccCk",
      "....ktTkcccccCCk",
      "....ktTkCCCCCCCk",
      "....ktTkkkkkkkk.",
      "....ktTk........",
      "....ktTk........",
      "....ktTk........",
      "....ktTk........",
      "....ktTk........",
      "...kkttkk.......",
      "..kTTTTTTk......",
      "..kkkkkkkk......",
    )
  )

  private fun flagActive1() = parse(
    listOf(
      ".....kkk........",
      "....kytkkkk.....",
      "....ktTkccckkkk.",
      "....ktTkccxcccck",
      "....ktTkcxxxccCk",
      "....ktTkcccccCCk",
      "....ktTkCCCkkkk.",
      "....ktTkkkk.....",
      "....ktTk........",
      "....ktTk........",
      "....ktTk........",
      "....ktTk........",
      "....ktTk........",
      "...kkttkk.......",
      "..kTTTTTTk......",
      "..kkkkkkkk......",
    )
  )

  private fun doorLocked() = parse(
    listOf(
      "...kkkkkkkkkk...",
      "..kmmmmmmmmmmk..",
      ".kmkTTTTTTTTkmk.",
      ".kmkTttttttTkmk.",
      ".kmkTtTTTTtTkmk.",
      ".kmkTtTuutTtkmk.",
      ".kmkTtTuutTtkmk.",
      ".kmkTTTTTTTTkmk.",
      ".kmkTtTqqTtTkmk.",
      ".kmkTtTqqTtTkmk.",
      ".kmkTTTTTTTTkmk.",
      ".kmkTtTTtTtTkmk.",
      ".kmkTtTTtTtTkmk.",
      ".kmkTtTTtTtTkmk.",
      ".kmkTTTTTTTTkmk.",
      "kkkkkkkkkkkkkkkk",
    )
  )

  private fun doorOpen0() = parse(
    listOf(
      "...kkkkkkkkkk...",
      "..kYYYYYYYYYYk..",
      ".kYkcccccccckYk.",
      ".kYkcvvvvvvckYk.",
      ".kYkcvxvvvxckYk.",
      ".kYkcvvvvvvckYk.",
      ".kYkcvvxxvvckYk.",
      ".kYkcvvvvvvckYk.",
      ".kYkcvvxvvvckYk.",
      ".kYkcvvvvvvckYk.",
      ".kYkcvvvxvvckYk.",
      ".kYkcvvvvvvckYk.",
      ".kYkcvxvvvvckYk.",
      ".kYkcvvvvvvckYk.",
      ".kYkCCCCCCCCkYk.",
      "kkkkkkkkkkkkkkkk",
    )
  )

  private fun doorOpen1() = parse(
    listOf(
      "...kkkkkkkkkk...",
      "..kyyyyyyyyyyk..",
      ".kykcccccccckyk.",
      ".kykcvxvvvvckyk.",
      ".kykcvvvvvvckyk.",
      ".kykcvvvvxvckyk.",
      ".kykcvvvvvvckyk.",
      ".kykcvxvvxvckyk.",
      ".kykcvvvvvvckyk.",
      ".kykcvvvxvvckyk.",
      ".kykcvvxvvvckyk.",
      ".kykcvvvvvvckyk.",
      ".kykcvvvvxxckyk.",
      ".kykcvvvvvvckyk.",
      ".kykCCCCCCCCkyk.",
      "kkkkkkkkkkkkkkkk",
    )
  )

  private fun switchTile(pressed: Boolean): ImageBitmap {
    return if (!pressed) {
      parse(
        listOf(
          "................",
          "................",
          "................",
          "................",
          "................",
          "................",
          "................",
          "................",
          "....kkkkkkkk....",
          "...kqqqqqqqqk...",
          "...kQxxxxxxQk...",
          "..kkQQQQQQQQkk..",
          ".kMMMMMMMMMMMMk.",
          ".kddddddddddddk.",
          "kkkkkkkkkkkkkkkk",
          "kkkkkkkkkkkkkkkk",
        )
      )
    } else {
      parse(
        listOf(
          "................",
          "................",
          "................",
          "................",
          "................",
          "................",
          "................",
          "................",
          "................",
          "................",
          "................",
          "...kkkkkkkkkk...",
          ".kMknnnnnnnnkMk.",
          ".kdkNNNNNNNNkdk.",
          "kkkkkkkkkkkkkkkk",
          "kkkkkkkkkkkkkkkk",
        )
      )
    }
  }

  private fun springTile(extended: Boolean): ImageBitmap {
    return if (!extended) {
      parse(
        listOf(
          "................",
          "................",
          "................",
          "................",
          "................",
          "................",
          "................",
          "................",
          "..kkkkkkkkkkkk..",
          ".kyyyyyyyyyyyyk.",
          ".kYYYYYYYYYYYYk.",
          "..kkdmmkkdmmkk..",
          "...kMMddddMMk...",
          "..kMMMMMMMMMMk..",
          ".kddddddddddddk.",
          "kkkkkkkkkkkkkkkk",
        )
      )
    } else {
      parse(
        listOf(
          "..kkkkkkkkkkkk..",
          ".kyyyyyyyyyyyyk.",
          ".kYYYYYYYYYYYYk.",
          "..kkddddddddkk..",
          "....kmmkkmmk....",
          "...kMMk..kMMk...",
          "....kmmkkmmk....",
          "...kMMk..kMMk...",
          "....kmmkkmmk....",
          "...kMMk..kMMk...",
          "....kmmkkmmk....",
          "...kMMddddMMk...",
          "..kMMMMMMMMMMk..",
          ".kddddddddddddk.",
          "kkkkkkkkkkkkkkkk",
          "kkkkkkkkkkkkkkkk",
        )
      )
    }
  }

  private fun cloudBitmap() = parse(
    listOf(
      "........kkkkkk..........",
      "......kkwwwwwwkk........",
      "....kkwwwwwlwwwwkkk.....",
      "...kwwwwwwwwwwwwwwwkk...",
      "..kwwwwwwwwwwwwwwwwwwk..",
      ".kwwwwwwwwwwlwwwwwwwwwk.",
      "kwwwwwwwwwwwwwwwwwwwwwwk",
      "kwwlwwwwwwwwwwwwwlwwwwwk",
      "kllllllllllllllllllllllk",
      ".kllllllllllllllllllllk.",
      "..kkkkkkkkkkkkkkkkkkkk..",
      "........................",
    )
  )

  private fun signRightBitmap() = parse(
    listOf(
      "................",
      "................",
      "................",
      ".kkkkkkkkkkk....",
      "ktttttttttttkk..",
      "ktwwwwwwwwtwwtk.",
      "ktwttttttwtwwttk",
      "ktwwwwwwwwtwwtk.",
      "kTTTTTTTTTTTkk..",
      ".kkkkkkkkkkk....",
      "......ktTk......",
      "......ktTk......",
      "......ktTk......",
      "......ktTk......",
      ".....kTTTTk.....",
      ".....kkkkkk.....",
    )
  )

  private fun signLeftBitmap() = parse(
    listOf(
      "................",
      "................",
      "................",
      "....kkkkkkkkkkk.",
      "..kktttttttttttk",
      ".ktwwtwwwwwwwwtk",
      "kttwwtwttttttwtk",
      ".ktwwtwwwwwwwwtk",
      "..kkTTTTTTTTTTTk",
      "....kkkkkkkkkkk.",
      "......ktTk......",
      "......ktTk......",
      "......ktTk......",
      "......ktTk......",
      ".....kTTTTk.....",
      ".....kkkkkk.....",
    )
  )

  private fun signUpBitmap() = parse(
    listOf(
      ".......kk.......",
      "......kwwk......",
      ".....kwttwk.....",
      "....kwwttwwk....",
      "...kwttttttwk...",
      "..kttttttttttk..",
      "..kTTTwttwTTTk..",
      "...kkkttttkkk...",
      "......ktTk......",
      "......ktTk......",
      "......ktTk......",
      "......ktTk......",
      "......ktTk......",
      "......ktTk......",
      ".....kTTTTk.....",
      ".....kkkkkk.....",
    )
  )

  // Looks almost like the open exit portal, with a sneaky tiny crimson wink pixel!
  private fun decoyDoorBitmap() = parse(
    listOf(
      "...kkkkkkkkkk...",
      "..kYYYYYYYYYYk..",
      ".kYkcccccccckYk.",
      ".kYkcvvvvvvckYk.",
      ".kYkcvxvvvxckYk.",
      ".kYkcvvk.kvckYk.",
      ".kYkcvvq.qvckYk.",
      ".kYkcvvvvvvckYk.",
      ".kYkcvk..kvckYk.",
      ".kYkcvvkkvvckYk.",
      ".kYkcvvvvvvckYk.",
      ".kYkcvvvxvvckYk.",
      ".kYkcvxvvvvckYk.",
      ".kYkcvvvvvvckYk.",
      ".kYkCCCCCCCCkYk.",
      "kkkkkkkkkkkkkkkk",
    )
  )

  // Angry rushing spike-rimmed troll block!
  private fun rusherBlockBitmap() = parse(
    listOf(
      "k.kxk.kxk.kxk.kk",
      ".kMMk.kMM.kMMk..",
      "kkkkkkkkkkkkkkkk",
      "kQQQQQQQQQQQQQQk",
      "kQqxxxxxxxxxxqQk",
      "kQqQqqqqqqqqQqQk",
      "kQqQkqqkkqqkQqQk",
      "kQqQqkwkkwkqQqQk",
      "kQqQqqqqqqqqQqQk",
      "kQqQqkxxxxkqQqQk",
      "kQqQqkkqqkkqQqQk",
      "kQqQqqqqqqqqQqQk",
      "kQQQQQQQQQQQQQQk",
      "kkkkkkkkkkkkkkkk",
      ".kMMk.kMM.kMMk..",
      "k.kxk.kxk.kxk.kk",
    )
  )

  private fun buildBiomeTiles(biome: Biome): BiomeTiles {
    val pal = when (biome) {
      Biome.MEADOW -> mapOf(
        'a' to 0xFF63E36F.toInt(), // Grass highlight
        'A' to 0xFF32AD54.toInt(), // Grass body
        'z' to 0xFF1F7A3E.toInt(), // Grass shadow
        'p' to 0xFFA66B3F.toInt(), // Dirt light
        'P' to 0xFF7D4B2B.toInt(), // Dirt mid
        'D' to 0xFF59331E.toInt(), // Dirt dark
        'h' to 0xFFCFA07A.toInt(), // Pebble
      )
      Biome.RUINS -> mapOf(
        'a' to 0xFFF2A950.toInt(), // Sandstone highlight
        'A' to 0xFFD17A38.toInt(), // Sandstone body
        'z' to 0xFF944C23.toInt(), // Sandstone edge
        'p' to 0xFFAD6142.toInt(), // Terracotta light
        'P' to 0xFF80402B.toInt(), // Terracotta mid
        'D' to 0xFF52271D.toInt(), // Terracotta dark
        'h' to 0xFFE8B48A.toInt(), // Chip
      )
      Biome.CITADEL -> mapOf(
        'a' to 0xFF7AD2F5.toInt(), // Frost trim
        'A' to 0xFF3E78B2.toInt(), // Slate blue top
        'z' to 0xFF254B78.toInt(), // Trim shadow
        'p' to 0xFF4F5E85.toInt(), // Brick light
        'P' to 0xFF354061.toInt(), // Brick mid
        'D' to 0xFF1F2640.toInt(), // Brick dark
        'h' to 0xFF88A4D6.toInt(), // Highlight chip
      )
    }

    val groundTop = parse(
      listOf(
        "kaaaaaaaaaaaaaak",
        "kaaAAAAAAAAAaaak",
        "kAAAAAAaAAAAAAAk",
        "kAAzzAAAAAAzzAAk",
        "kzzppzzzzzzppzzk",
        "kppPhppPPPPphPPk",
        "kPPPPPPPPPPPPPPk",
        "kPPDDPPPhPPPPDDk",
        "kDDDDPPPPPPDDDDk",
        "kPPPPPDDPPPPPPPk",
        "kPPhPPPPDDPPPhPk",
        "kPPPPPPPPPPPPPPk",
        "kDDPPPPPPPPPPDDk",
        "kPPPPPPDDPPPPPPk",
        "kDDDDDDPPDDDDDDk",
        "kkkkkkkkkkkkkkkk",
      ),
      pal,
    )

    // Hidden spike floor tile: looks identical EXCEPT a cheeky tiny metallic silver glint pixel!
    val hiddenSpikeTop = parse(
      listOf(
        "kaaaaaxaaaxaaaak",
        "kaaAAAAAAAAAaaak",
        "kAAAAAAaAAAAAAAk",
        "kAAzzAAAAAAzzAAk",
        "kzzppzzzzzzppzzk",
        "kppPhppPPPPphPPk",
        "kPPPPPPPPPPPPPPk",
        "kPPDDPPPhPPPPDDk",
        "kDDDDPPPPPPDDDDk",
        "kPPPPPDDPPPPPPPk",
        "kPPhPPPPDDPPPhPk",
        "kPPPPPPPPPPPPPPk",
        "kDDPPPPPPPPPPDDk",
        "kPPPPPPDDPPPPPPk",
        "kDDDDDDPPDDDDDDk",
        "kkkkkkkkkkkkkkkk",
      ),
      pal + ('x' to 0xFFD9E6F5.toInt()),
    )

    val groundFill = parse(
      listOf(
        "kPPPPPPDDPPPPPPk",
        "kPPphPPPPPPphPPk",
        "kPPPPPPDDPPPPPPk",
        "kDDPPPPPPPPPPDDk",
        "kPPPPPPPPPPPPPPk",
        "kPPPDDPPPPhPPPPk",
        "kDDDDPPPPPPPPDDk",
        "kPPPPPPPPPPDDDDk",
        "kPPPhPPDDPPPPPPk",
        "kPPPPPPPPPPPPPPk",
        "kDDPPPPPPPPPPDDk",
        "kPPPPDDPPPPPPPPk",
        "kPPPPPphPPDDPPPk",
        "kDDPPPPPPPPPPDDk",
        "kDDDDDDDDDDDDDDk",
        "kDDDDDDDDDDDDDDk",
      ),
      pal,
    )

    val crumbleNormal = parse(
      listOf(
        "kkkkkkkkkkkkkkkk",
        "kaaaAAAaaAAAaaak",
        "kAAzAAAzAAzAAzzk",
        "kzzppPPkPPPppzzk",
        "kppPPPkPPPPPPPPk",
        "kPPPPkPPPPPPPPPk",
        "kPPPDDkPPPDDPPPk",
        "kPPPPPPkPPPPPPPk",
        "kDDPPPPPPPPPPDDk",
        "kPPPPPPPPkPPPPPk",
        "kPPDDPPPkPPPDDPk",
        "kDDDDPPkPPPDDDDk",
        "kPPPPPkPPPPPPPPk",
        "kDDDDDDPPDDDDDDk",
        "kkkkkkkkkkkkkkkk",
        "................",
      ),
      pal,
    )

    val crumbleCracked = parse(
      listOf(
        "kkkkkkkkkkkkkkkk",
        "kaaakAAkAAAkaaak",
        "kAAzkAAkAAzkAzzk",
        "kzzp.Pk.PPP.pzzk",
        "kppP.kP.PPP.PPPk",
        "kPPP.k.PPPP.PPPk",
        "kPPD.k.PPPD.PPPk",
        "kPPP..k.PPP.PPPk",
        "kDDP.P..PPP.PDDk",
        "kPPP.PPk.PP.PPPk",
        "kPPD.PP.kPP.DDPk",
        "kDDD.PP..PP.DDDk",
        "kPPP.kPP.PP.PPPk",
        "kDDD.DDP.DD.DDDk",
        "kkkkkkkk.kkkkkkk",
        "................",
      ),
      pal,
    )

    val movingPlatform = parse(
      listOf(
        "kkkkkkkkkkkkkkkk",
        "kyyyyyyyyyyyyyyk",
        "kYYmmmmmmmmmmYYk",
        "kYMMkMMMMMMkMMYk",
        "kMMdMMMMMMMMdMMk",
        "kddkddddddddkddk",
        ".kddddddddddddk.",
        "..kkkkkkkkkkkk..",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
      )
    )

    val gateClosed = parse(
      listOf(
        "kkkkkkkkkkkkkkkk",
        "kddMMddMMddMMddk",
        "kddMMddMMddMMddk",
        "kMMMMMMMMMMMMMMk",
        "kddMMddMMddMMddk",
        "kddMMddqqddMMddk",
        "kddMMdqxxqdMMddk",
        "kddMMdqqqqdMMddk",
        "kMMMMMMMMMMMMMMk",
        "kddMMddMMddMMddk",
        "kddMMddMMddMMddk",
        "kMMMMMMMMMMMMMMk",
        "kddMMddMMddMMddk",
        "kddMMddMMddMMddk",
        "kddMMddMMddMMddk",
        "kkkkkkkkkkkkkkkk",
      )
    )

    val bushDecor = parse(
      listOf(
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".....kkkkk......",
        "...kkaaaaakk....",
        "..kaaaAAAaaak...",
        ".kaAAzAAaAAzzk..",
        "kaAAAAAAzAAAAzk.",
        "kAAAAyAAAyAAzzk.",
        "kzzzzzzzzzzzzzk.",
        "kkkkkkkkkkkkkkk.",
        "................",
      ),
      pal + ('y' to 0xFFFFE259.toInt()),
    )

    val fallingBlock = parse(
      listOf(
        "kkkkkkkkkkkkkkkk",
        "kmmmmmmmmmmmmmmk",
        "kmMMMMMMMMMMMMdk",
        "kmMddddddddddMdk",
        "kmMdqddddddqdMdk",
        "kmMdqqddddqqdMdk",
        "kmMddddddddddMdk",
        "kmMddkddddkddMdk",
        "kmMdMkkkkkkMdMdk",
        "kmMddddddddddMdk",
        "kmMMMMMMMMMMMMdk",
        "kddddddddddddddk",
        "kkkkkkkkkkkkkkkk",
        ".kxmk.kxmk.kxmk.",
        "..kM...kM...kM..",
        "...k....k....k..",
      )
    )

    return BiomeTiles(
      groundTop = groundTop,
      groundFill = groundFill,
      hiddenSpikeTop = hiddenSpikeTop,
      crumbleNormal = crumbleNormal,
      crumbleCracked = crumbleCracked,
      movingPlatform = movingPlatform,
      gateClosed = gateClosed,
      bushDecor = bushDecor,
      fallingBlock = fallingBlock,
    )
  }
}
