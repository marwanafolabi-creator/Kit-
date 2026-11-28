package com.example.data

import android.content.Context
import com.example.model.ArenaTheme
import com.example.model.AvatarFrameStyle
import com.example.model.AvatarPreset

data class PlayerCosmetics(
    val avatarPreset: AvatarPreset = AvatarPreset.PYRO,
    val frameStyle: AvatarFrameStyle = AvatarFrameStyle.SOLAR_CROWN,
    val arenaTheme: ArenaTheme = ArenaTheme.VOLCANO,
    val titleTag: String = "Dompteur"
)

object PlayerCosmeticPrefs {
    private const val PREFS_NAME = "apex_monstres_cosmetics"
    private const val KEY_AVATAR = "avatar_preset"
    private const val KEY_FRAME = "avatar_frame"
    private const val KEY_ARENA = "arena_theme"
    private const val KEY_TITLE = "player_title"

    fun load(context: Context): PlayerCosmetics {
        val p = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return PlayerCosmetics(
            avatarPreset = AvatarPreset.fromId(p.getString(KEY_AVATAR, AvatarPreset.PYRO.id)),
            frameStyle = AvatarFrameStyle.safeValueOf(p.getString(KEY_FRAME, AvatarFrameStyle.SOLAR_CROWN.name)),
            arenaTheme = ArenaTheme.fromId(p.getString(KEY_ARENA, ArenaTheme.VOLCANO.id)),
            titleTag = p.getString(KEY_TITLE, "Dompteur") ?: "Dompteur"
        )
    }

    fun save(context: Context, cosmetics: PlayerCosmetics) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_AVATAR, cosmetics.avatarPreset.id)
            .putString(KEY_FRAME, cosmetics.frameStyle.name)
            .putString(KEY_ARENA, cosmetics.arenaTheme.id)
            .putString(KEY_TITLE, cosmetics.titleTag.take(20))
            .apply()
    }
}
