package com.example.model

enum class HeroFacing {
    DOWN,
    LEFT,
    RIGHT,
    UP
}

enum class SkinTone(val id: String, val labelFr: String, val baseHex: Long, val shadeHex: Long) {
    FAIR("fair", "Clair", 0xFFF7D5B8, 0xFFD9AE8E),
    GOLDEN("golden", "Doré", 0xFFE5B484, 0xFFC48F5F),
    AMBER("amber", "Ambre", 0xFFB87948, 0xFF8F572E),
    DEEP("deep", "Ébène", 0xFF6B3E26, 0xFF4A2816),
    FROST("frost", "Givre", 0xFFC7E4F5, 0xFF8FB8D4),
    UMBRA("umbra", "Ombre", 0xFF9C8BB8, 0xFF6D5D8A);

    companion object {
        fun fromId(id: String?): SkinTone = entries.firstOrNull { it.id == id } ?: GOLDEN
    }
}

enum class HeroHairStyle(val id: String, val labelFr: String) {
    WARRIOR("warrior", "Guerrier"),
    VALKYRIE("valkyrie", "Valkyrie"),
    SPIKY("spiky", "Éclairs"),
    HOOD("hood", "Capuche"),
    CROWN("crown", "Couronne"),
    SAGE("sage", "Longue");

    companion object {
        fun fromId(id: String?): HeroHairStyle = entries.firstOrNull { it.id == id } ?: SPIKY
    }
}

enum class HeroHairColor(val id: String, val labelFr: String, val colorHex: Long) {
    OBSIDIAN("obsidian", "Noir", 0xFF1F2230),
    GOLD("gold", "Or", 0xFFF4C44E),
    CRIMSON("crimson", "Flamme", 0xFFE64848),
    CYAN("cyan", "Givre", 0xFF56E0FF),
    EMERALD("emerald", "Émeraude", 0xFF4CD97B),
    SILVER("silver", "Argent", 0xFFE2E8F0);

    companion object {
        fun fromId(id: String?): HeroHairColor = entries.firstOrNull { it.id == id } ?: GOLD
    }
}

enum class HeroOutfitStyle(
    val id: String,
    val labelFr: String,
    val primaryHex: Long,
    val trimHex: Long,
    val capeHex: Long
) {
    SOLAR_ARMOR("solar", "Armure Solaire", 0xFFD98E2B, 0xFFFFE082, 0xFFB33939),
    PYRO_CLOAK("pyro", "Tunique Pyro", 0xFF9E2A2B, 0xFFFF7B3D, 0xFF591616),
    FROST_ROBE("frost", "Manteau Boréal", 0xFF246A94, 0xFF7BE8FF, 0xFF164361),
    TERRA_PLATE("terra", "Cuirasse Jade", 0xFF286E4A, 0xFF6CE89D, 0xFF1B4730),
    SHADOW_GARB("shadow", "Tenue d'Ombre", 0xFF3E2963, 0xFFC58AFF, 0xFF23153B),
    APEX_ROYAL("apex", "Garde Royale", 0xFF2E3856, 0xFFFFD166, 0xFF6C2BD9);

    companion object {
        fun fromId(id: String?): HeroOutfitStyle = entries.firstOrNull { it.id == id } ?: SOLAR_ARMOR
    }
}

enum class HeroWeapon(val id: String, val labelFr: String, val primaryHex: Long, val glowHex: Long) {
    SOLAR_BLADE("blade", "Épée Solaire", 0xFFE2E8F0, 0xFFFFD166),
    ARCANE_STAFF("staff", "Bâton Arcanique", 0xFF8B5E3C, 0xFF56E0FF),
    FROST_LANCE("lance", "Lance de Givre", 0xFF93E5FF, 0xFFFFFFFF),
    TERRA_HAMMER("hammer", "Marteau Tellurique", 0xFF7A8B99, 0xFF52D17C),
    VOID_SCYTHE("scythe", "Faux du Néant", 0xFF312244, 0xFFD87BFF);

    companion object {
        fun fromId(id: String?): HeroWeapon = entries.firstOrNull { it.id == id } ?: SOLAR_BLADE
    }
}

data class CharacterAppearance(
    val skinTone: SkinTone = SkinTone.GOLDEN,
    val hairStyle: HeroHairStyle = HeroHairStyle.SPIKY,
    val hairColor: HeroHairColor = HeroHairColor.GOLD,
    val outfitStyle: HeroOutfitStyle = HeroOutfitStyle.SOLAR_ARMOR,
    val weapon: HeroWeapon = HeroWeapon.SOLAR_BLADE,
    val hasCape: Boolean = true
)
