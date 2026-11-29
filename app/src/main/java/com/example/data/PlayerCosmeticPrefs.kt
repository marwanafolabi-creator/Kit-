package com.example.data

import android.content.Context
import com.example.model.ArenaTheme
import com.example.model.AvatarFrameStyle
import com.example.model.AvatarPreset
import com.example.model.CharacterAppearance
import com.example.model.HeroHairColor
import com.example.model.HeroHairStyle
import com.example.model.HeroOutfitStyle
import com.example.model.HeroWeapon
import com.example.model.SkinTone

data class PlayerCosmetics(
    val avatarPreset: AvatarPreset = AvatarPreset.PYRO,
    val frameStyle: AvatarFrameStyle = AvatarFrameStyle.SOLAR_CROWN,
    val arenaTheme: ArenaTheme = ArenaTheme.VOLCANO,
    val titleTag: String = "Dompteur",
    val character: CharacterAppearance = CharacterAppearance(),
    val characterCreated: Boolean = false
)

object PlayerCosmeticPrefs {
    private const val PREFS_NAME = "apex_monstres_cosmetics"
    private const val KEY_AVATAR = "avatar_preset"
    private const val KEY_FRAME = "avatar_frame"
    private const val KEY_ARENA = "arena_theme"
    private const val KEY_TITLE = "player_title"
    private const val KEY_SKIN = "char_skin"
    private const val KEY_HAIR_STYLE = "char_hair_style"
    private const val KEY_HAIR_COLOR = "char_hair_color"
    private const val KEY_OUTFIT = "char_outfit"
    private const val KEY_WEAPON = "char_weapon"
    private const val KEY_CAPE = "char_cape"
    private const val KEY_CREATED = "char_created"

    fun load(context: Context): PlayerCosmetics {
        val p = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return PlayerCosmetics(
            avatarPreset = AvatarPreset.fromId(p.getString(KEY_AVATAR, AvatarPreset.PYRO.id)),
            frameStyle = AvatarFrameStyle.safeValueOf(p.getString(KEY_FRAME, AvatarFrameStyle.SOLAR_CROWN.name)),
            arenaTheme = ArenaTheme.fromId(p.getString(KEY_ARENA, ArenaTheme.VOLCANO.id)),
            titleTag = p.getString(KEY_TITLE, "Dompteur") ?: "Dompteur",
            character = CharacterAppearance(
                skinTone = SkinTone.fromId(p.getString(KEY_SKIN, SkinTone.GOLDEN.id)),
                hairStyle = HeroHairStyle.fromId(p.getString(KEY_HAIR_STYLE, HeroHairStyle.SPIKY.id)),
                hairColor = HeroHairColor.fromId(p.getString(KEY_HAIR_COLOR, HeroHairColor.GOLD.id)),
                outfitStyle = HeroOutfitStyle.fromId(p.getString(KEY_OUTFIT, HeroOutfitStyle.SOLAR_ARMOR.id)),
                weapon = HeroWeapon.fromId(p.getString(KEY_WEAPON, HeroWeapon.SOLAR_BLADE.id)),
                hasCape = p.getBoolean(KEY_CAPE, true)
            ),
            characterCreated = p.getBoolean(KEY_CREATED, false)
        )
    }

    fun save(context: Context, cosmetics: PlayerCosmetics) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_AVATAR, cosmetics.avatarPreset.id)
            .putString(KEY_FRAME, cosmetics.frameStyle.name)
            .putString(KEY_ARENA, cosmetics.arenaTheme.id)
            .putString(KEY_TITLE, cosmetics.titleTag.take(20))
            .putString(KEY_SKIN, cosmetics.character.skinTone.id)
            .putString(KEY_HAIR_STYLE, cosmetics.character.hairStyle.id)
            .putString(KEY_HAIR_COLOR, cosmetics.character.hairColor.id)
            .putString(KEY_OUTFIT, cosmetics.character.outfitStyle.id)
            .putString(KEY_WEAPON, cosmetics.character.weapon.id)
            .putBoolean(KEY_CAPE, cosmetics.character.hasCape)
            .putBoolean(KEY_CREATED, cosmetics.characterCreated)
            .apply()
    }
}
