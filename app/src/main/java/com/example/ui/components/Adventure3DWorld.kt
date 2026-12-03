package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.AdventureCitySpec
import com.example.model.AdventureSeason
import com.example.model.CityId
import com.example.model.HeroFacing
import com.example.model.NatureZoneKind
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class Vec3(val x: Float, val y: Float, val z: Float)

data class Projected3D(
    val x: Float,
    val y: Float,
    val depth: Float,
    val scale: Float
)

/**
 * EvoCreo-style 2.5D Oblique Top-Down RPG Tilemap Camera centered on the hero.
 * World X is East (+right at yaw=0), Y is Up (building walls/roofs/trees), Z is North (+up on screen at yaw=0).
 */
class AdventureCamera3D(
    playerNormX: Float,
    playerNormY: Float,
    val yawRad: Float
) {
    val focusX: Float = normToWorldX(playerNormX)
    val focusZ: Float = normToWorldZ(playerNormY)

    private val sinYaw = sin(yawRad.toDouble()).toFloat()
    private val cosYaw = cos(yawRad.toDouble()).toFloat()

    // Matches AdventureScreen AnalogStick3D world-space transform exactly:
    // screen right = (+cosY, +sinY), screen up = (-sinY, +cosY)
    private val rightX = cosYaw
    private val rightZ = sinYaw
    private val upGroundX = -sinYaw
    private val upGroundZ = cosYaw

    // Apparent camera position slightly south of focus so building front walls face player cleanly
    val camX: Float = focusX - upGroundX * 14f
    val camY: Float = 18f
    val camZ: Float = focusZ - upGroundZ * 14f

    private val obliqueY = 0.84f
    private val heightScale = 0.88f

    private fun tileScaleFor(w: Float, h: Float): Float =
        if (w > h) maxOf(h * 0.088f, w * 0.044f) else maxOf(w * 0.086f, h * 0.044f)

    fun horizonY(h: Float): Float = 0f

    fun project(wx: Float, wy: Float, wz: Float, w: Float, h: Float): Projected3D? {
        val dx = wx - focusX
        val dz = wz - focusZ
        val camRelX = dx * rightX + dz * rightZ
        val camRelZ = dx * upGroundX + dz * upGroundZ

        val tileScale = tileScaleFor(w, h)
        val sx = w * 0.5f + camRelX * tileScale
        val sy = h * 0.52f - (camRelZ * obliqueY + wy * heightScale) * tileScale

        // Larger depth = further North (drawn first in back-to-front painter's sort)
        val depth = 28f + camRelZ - wy * 0.02f
        return Projected3D(
            x = sx,
            y = sy,
            depth = depth,
            scale = tileScale * 4.8f
        )
    }

    private fun projectScreen(wx: Float, wy: Float, wz: Float, w: Float, h: Float): Offset {
        val dx = wx - focusX
        val dz = wz - focusZ
        val camRelX = dx * rightX + dz * rightZ
        val camRelZ = dx * upGroundX + dz * upGroundZ
        val tileScale = tileScaleFor(w, h)
        return Offset(
            x = w * 0.5f + camRelX * tileScale,
            y = h * 0.52f - (camRelZ * obliqueY + wy * heightScale) * tileScale
        )
    }

    fun raycastGround(tapX: Float, tapY: Float, w: Float, h: Float): Pair<Float, Float>? {
        val tileScale = tileScaleFor(w, h).coerceAtLeast(1f)
        val camRelX = (tapX - w * 0.5f) / tileScale
        val camRelZ = -(tapY - h * 0.52f) / (tileScale * obliqueY)

        val hitX = focusX + camRelX * rightX + camRelZ * upGroundX
        val hitZ = focusZ + camRelX * rightZ + camRelZ * upGroundZ
        return worldToNorm(hitX, hitZ)
    }

    fun facingFromNormalizedDelta(dnx: Float, dny: Float): HeroFacing {
        val dwx = dnx * 20f
        val dwz = -dny * 20f
        val camRightProj = dwx * rightX + dwz * rightZ
        val camFwdProj = dwx * upGroundX + dwz * upGroundZ
        return if (abs(camRightProj) > abs(camFwdProj)) {
            if (camRightProj >= 0f) HeroFacing.RIGHT else HeroFacing.LEFT
        } else {
            if (camFwdProj >= 0f) HeroFacing.UP else HeroFacing.DOWN
        }
    }

    companion object {
        fun normToWorldX(nx: Float): Float = (nx - 0.5f) * 20f
        fun normToWorldZ(ny: Float): Float = (0.5f - ny) * 20f
        fun worldToNorm(wx: Float, wz: Float): Pair<Float, Float> {
            val nx = (wx / 20f + 0.5f).coerceIn(0.06f, 0.94f)
            val ny = (0.5f - wz / 20f).coerceIn(0.08f, 0.90f)
            return nx to ny
        }
    }

    internal fun drawProjectedQuad(
        scope: DrawScope,
        p0: Vec3,
        p1: Vec3,
        p2: Vec3,
        p3: Vec3,
        fillColor: Color,
        strokeColor: Color? = null,
        strokeWidth: Float = 1.4f
    ) {
        val w = scope.size.width
        val h = scope.size.height
        val s0 = projectScreen(p0.x, p0.y, p0.z, w, h)
        val s1 = projectScreen(p1.x, p1.y, p1.z, w, h)
        val s2 = projectScreen(p2.x, p2.y, p2.z, w, h)
        val s3 = projectScreen(p3.x, p3.y, p3.z, w, h)
        val path = Path().apply {
            moveTo(s0.x, s0.y)
            lineTo(s1.x, s1.y)
            lineTo(s2.x, s2.y)
            lineTo(s3.x, s3.y)
            close()
        }
        scope.drawPath(path, color = fillColor)
        if (strokeColor != null) {
            scope.drawPath(path, color = strokeColor, style = Stroke(width = strokeWidth))
        }
    }
}

private data class Drawable3DPrimitive(
    val depth: Float,
    val draw: DrawScope.() -> Unit
)

private enum class EvoBuildingKind {
    HOUSE,
    SHOP,
    HEAL_CENTER,
    ARENA_GYM
}

private data class BuildingSpec3D(
    val wx: Float,
    val wz: Float,
    val halfW: Float,
    val halfD: Float,
    val wallH: Float,
    val roofH: Float,
    val kind: EvoBuildingKind = EvoBuildingKind.HOUSE,
    val roofTint: Color? = null
)

fun DrawScope.draw3DCityWorld(
    city: AdventureCitySpec,
    camera: AdventureCamera3D,
    playerNormX: Float,
    playerNormY: Float,
    targetNormX: Float,
    targetNormY: Float,
    timeSec: Float,
    season: AdventureSeason = AdventureSeason.ETE
) {
    val w = size.width
    val h = size.height
    val baseAccent = Color(city.accentHex)
    val rawRoof = Color(city.roofHex)
    val skyWave = 0.5f + 0.5f * sin((timeSec * 0.9f).toDouble()).toFloat()
    val accent = blendColor3D(baseAccent, Color.White, skyWave * 0.14f)

    // EvoCreo paved urban stone courtyard & avenue palette (no green sides around the city!)
    val baseStone = when (city.cityId) {
        CityId.CRYOVALE -> Color(0xFFB4C8D8)
        CityId.PYROFORGE, CityId.OBSIDIANA -> Color(0xFF9C887E)
        CityId.UMBRAHAL, CityId.APEXIA, CityId.CHRONOPOLIS -> Color(0xFF98A3B8)
        CityId.THALASSIA, CityId.CORALLIA -> Color(0xFFD6C9AD)
        else -> Color(0xFFCFC3A8)
    }
    val townPaverLight = when (season) {
        AdventureSeason.ETE -> blendColor3D(baseStone, Color(0xFFEBE2CE), 0.34f)
        AdventureSeason.PLUIE -> blendColor3D(baseStone, Color(0xFF6B7B8C), 0.44f)
        AdventureSeason.HIVER -> blendColor3D(baseStone, Color(0xFFE7F2F8), 0.65f)
    }
    val townPaverShade = when (season) {
        AdventureSeason.ETE -> blendColor3D(baseStone, Color(0xFFB2A388), 0.36f)
        AdventureSeason.PLUIE -> blendColor3D(baseStone, Color(0xFF546373), 0.48f)
        AdventureSeason.HIVER -> blendColor3D(baseStone, Color(0xFFC8DFEE), 0.60f)
    }
    val townOuterStone = when (season) {
        AdventureSeason.ETE -> blendColor3D(baseStone, Color(0xFF686E7D), 0.56f)
        AdventureSeason.PLUIE -> Color(0xFF3E4959)
        AdventureSeason.HIVER -> Color(0xFF9FB4C7)
    }
    val paverMortar = when (season) {
        AdventureSeason.ETE -> Color(0xFF7D725F)
        AdventureSeason.PLUIE -> Color(0xFF343E4D)
        AdventureSeason.HIVER -> Color(0xFF8AA5BA)
    }
    // EvoCreo warm paved road + pale sandstone sidewalk
    val asphaltColor = when (season) {
        AdventureSeason.ETE -> Color(0xFF4F5766)
        AdventureSeason.PLUIE -> Color(0xFF323D4D)
        AdventureSeason.HIVER -> Color(0xFF7D92A6)
    }
    val sidewalkColor = when (season) {
        AdventureSeason.ETE -> Color(0xFFEFE4CC)
        AdventureSeason.PLUIE -> Color(0xFFB8C2CE)
        AdventureSeason.HIVER -> Color(0xFFF2F8FC)
    }
    val sidewalkBorder = when (season) {
        AdventureSeason.ETE -> Color(0xFF8C7A5B)
        AdventureSeason.PLUIE -> Color(0xFF4D5969)
        AdventureSeason.HIVER -> Color(0xFF9AB7C9)
    }
    val footpathColor = when (season) {
        AdventureSeason.ETE -> Color(0xFFE2CCA0)
        AdventureSeason.PLUIE -> Color(0xFF8E8575)
        AdventureSeason.HIVER -> Color(0xFFDCEBF5)
    }
    val plasterWall = when (season) {
        AdventureSeason.ETE -> Color(0xFFF6EFE0)
        AdventureSeason.PLUIE -> Color(0xFFD4DEE6)
        AdventureSeason.HIVER -> Color(0xFFF2F8FC)
    }
    val plasterShade = blendColor3D(plasterWall, Color(0xFF5A657A), 0.32f)

    // 1. Full-bleed EvoCreo Paved Town Stone Backdrop (no green sides or empty sky!)
    drawRect(
        color = townOuterStone,
        topLeft = Offset.Zero,
        size = Size(w, h)
    )

    // 2. 22 x 22 Fine EvoCreo Town Tilemap across [-11.55 .. +11.55]
    val gridN = 22
    val worldSpan = 23.1f
    val halfSpan = worldSpan * 0.5f
    val cell = worldSpan / gridN

    for (gx in 0 until gridN) {
        for (gz in 0 until gridN) {
            val x0 = -halfSpan + gx * cell
            val z0 = -halfSpan + gz * cell
            val x1 = x0 + cell
            val z1 = z0 + cell
            val midX = (x0 + x1) * 0.5f
            val midZ = (z0 + z1) * 0.5f

            val inTownBounds = abs(midX) <= 9.6f && abs(midZ) <= 9.6f
            val isRoadCore = inTownBounds && (abs(midX) < 1.30f || abs(midZ) < 1.30f)
            val isSidewalk = inTownBounds && !isRoadCore && (abs(midX) < 1.92f || abs(midZ) < 1.92f)
            val isTownFootpath = inTownBounds && !isRoadCore && !isSidewalk && (
                (abs(abs(midZ) - 6.3f) < 0.72f && abs(midX) < 8.4f) ||
                    (abs(abs(midX) - 6.0f) < 0.65f && abs(midZ) < 6.8f)
                )

            val tileColor = when {
                isRoadCore -> if ((gx + gz) % 2 == 0) asphaltColor else blendColor3D(asphaltColor, Color.Black, 0.06f)
                isSidewalk -> if ((gx + gz) % 2 == 0) sidewalkColor else blendColor3D(sidewalkColor, sidewalkBorder, 0.08f)
                isTownFootpath -> if ((gx + gz) % 2 == 0) footpathColor else blendColor3D(footpathColor, sidewalkBorder, 0.12f)
                !inTownBounds -> if ((gx + gz) % 2 == 0) townOuterStone else blendColor3D(townOuterStone, Color.Black, 0.08f)
                (gx + gz) % 2 == 0 -> townPaverLight
                else -> townPaverShade
            }
            val tileBorder = when {
                isSidewalk || isTownFootpath -> sidewalkBorder.copy(alpha = 0.45f)
                isRoadCore -> Color(0xFF2E3440).copy(alpha = 0.28f)
                else -> paverMortar.copy(alpha = 0.24f)
            }

            camera.drawProjectedQuad(
                scope = this,
                p0 = Vec3(x0, 0f, z0),
                p1 = Vec3(x1, 0f, z0),
                p2 = Vec3(x1, 0f, z1),
                p3 = Vec3(x0, 0f, z1),
                fillColor = tileColor,
                strokeColor = tileBorder,
                strokeWidth = if (isSidewalk || isTownFootpath) 1.2f else 0.7f
            )

            // Crisp EvoCreo white road lane dashes & crosswalk stripes
            if (isRoadCore) {
                val inPlazaCenter = hypot(midX, midZ) < 2.7f
                if (!inPlazaCenter) {
                    val isCrosswalk = (abs(midX) < 1.25f && abs(abs(midZ) - 3.05f) < 0.45f) ||
                        (abs(midZ) < 1.25f && abs(abs(midX) - 3.05f) < 0.45f)
                    if (isCrosswalk) {
                        val stripeCol = Color(0xFFF5F7FA).copy(alpha = 0.85f)
                        if (abs(midX) < 1.25f) {
                            camera.drawProjectedQuad(
                                scope = this,
                                p0 = Vec3(midX - 0.34f, 0.01f, z0 + 0.12f),
                                p1 = Vec3(midX - 0.08f, 0.01f, z0 + 0.12f),
                                p2 = Vec3(midX - 0.08f, 0.01f, z1 - 0.12f),
                                p3 = Vec3(midX - 0.34f, 0.01f, z1 - 0.12f),
                                fillColor = stripeCol
                            )
                            camera.drawProjectedQuad(
                                scope = this,
                                p0 = Vec3(midX + 0.08f, 0.01f, z0 + 0.12f),
                                p1 = Vec3(midX + 0.34f, 0.01f, z0 + 0.12f),
                                p2 = Vec3(midX + 0.34f, 0.01f, z1 - 0.12f),
                                p3 = Vec3(midX + 0.08f, 0.01f, z1 - 0.12f),
                                fillColor = stripeCol
                            )
                        } else {
                            camera.drawProjectedQuad(
                                scope = this,
                                p0 = Vec3(x0 + 0.12f, 0.01f, midZ - 0.34f),
                                p1 = Vec3(x1 - 0.12f, 0.01f, midZ - 0.34f),
                                p2 = Vec3(x1 - 0.12f, 0.01f, midZ - 0.08f),
                                p3 = Vec3(x0 + 0.12f, 0.01f, midZ - 0.08f),
                                fillColor = stripeCol
                            )
                            camera.drawProjectedQuad(
                                scope = this,
                                p0 = Vec3(x0 + 0.12f, 0.01f, midZ + 0.08f),
                                p1 = Vec3(x1 - 0.12f, 0.01f, midZ + 0.08f),
                                p2 = Vec3(x1 - 0.12f, 0.01f, midZ + 0.34f),
                                p3 = Vec3(x0 + 0.12f, 0.01f, midZ + 0.34f),
                                fillColor = stripeCol
                            )
                        }
                    } else if (abs(midX) < 0.55f && gz % 2 == 0) {
                        camera.drawProjectedQuad(
                            scope = this,
                            p0 = Vec3(-0.07f, 0.01f, z0 + 0.20f),
                            p1 = Vec3(0.07f, 0.01f, z0 + 0.20f),
                            p2 = Vec3(0.07f, 0.01f, z1 - 0.20f),
                            p3 = Vec3(-0.07f, 0.01f, z1 - 0.20f),
                            fillColor = Color(0xFFFFE58F).copy(alpha = 0.72f)
                        )
                    } else if (abs(midZ) < 0.55f && gx % 2 == 0) {
                        camera.drawProjectedQuad(
                            scope = this,
                            p0 = Vec3(x0 + 0.20f, 0.01f, -0.07f),
                            p1 = Vec3(x1 - 0.20f, 0.01f, -0.07f),
                            p2 = Vec3(x1 - 0.20f, 0.01f, 0.07f),
                            p3 = Vec3(x0 + 0.20f, 0.01f, 0.07f),
                            fillColor = Color(0xFFFFE58F).copy(alpha = 0.72f)
                        )
                    }
                }
            }

            // Sidewalk edge curb shadow line
            if (isSidewalk) {
                camera.drawProjectedQuad(
                    scope = this,
                    p0 = Vec3(x0, 0f, z0),
                    p1 = Vec3(x1, 0f, z0),
                    p2 = Vec3(x1, 0f, z0 + 0.08f),
                    p3 = Vec3(x0, 0f, z0 + 0.08f),
                    fillColor = sidewalkBorder.copy(alpha = 0.35f)
                )
            }
        }
    }

    // Coastal Harbor / Wooden Boardwalk on Thalassia & Corallia at southern edge (z < -8.2)
    if (city.cityId == CityId.THALASSIA || city.cityId == CityId.CORALLIA) {
        val sandColor = if (season == AdventureSeason.HIVER) Color(0xFFD5E9F2) else Color(0xFFF0D9A3)
        camera.drawProjectedQuad(
            scope = this,
            p0 = Vec3(-10.5f, 0.01f, -8.5f),
            p1 = Vec3(10.5f, 0.01f, -8.5f),
            p2 = Vec3(10.5f, 0.01f, -7.8f),
            p3 = Vec3(-10.5f, 0.01f, -7.8f),
            fillColor = sandColor,
            strokeColor = Color(0xFFB3955E),
            strokeWidth = 1.5f
        )
        val seaColor = blendColor3D(Color(0xFF1F93C2), accent, skyWave * 0.25f)
        camera.drawProjectedQuad(
            scope = this,
            p0 = Vec3(-11.5f, 0.02f, -11.5f),
            p1 = Vec3(11.5f, 0.02f, -11.5f),
            p2 = Vec3(11.5f, 0.02f, -8.4f),
            p3 = Vec3(-11.5f, 0.02f, -8.4f),
            fillColor = seaColor,
            strokeColor = Color(0xFFD2F7FF).copy(alpha = 0.72f),
            strokeWidth = 2.2f
        )
        // Wooden harbor pier
        camera.drawProjectedQuad(
            scope = this,
            p0 = Vec3(-1.1f, 0.06f, -9.8f),
            p1 = Vec3(1.1f, 0.06f, -9.8f),
            p2 = Vec3(1.1f, 0.06f, -7.8f),
            p3 = Vec3(-1.1f, 0.06f, -7.8f),
            fillColor = Color(0xFF9C6940),
            strokeColor = Color(0xFF4D311B),
            strokeWidth = 1.8f
        )
    }

    // 2b. EvoCreo Tall Grass Wild Beds & Woodland Groves (Herbes Hautes & Forêts)
    val rawGrassTint = when (city.cityId) {
        CityId.CRYOVALE -> Color(0xFF289691)
        CityId.PYROFORGE, CityId.OBSIDIANA -> Color(0xFF568A38)
        CityId.UMBRAHAL, CityId.APEXIA, CityId.CHRONOPOLIS -> Color(0xFF2F8A74)
        CityId.AURELIA, CityId.SOLARA -> Color(0xFF44B33B)
        CityId.THALASSIA, CityId.CORALLIA -> Color(0xFF21A682)
        else -> Color(0xFF2CB84D)
    }
    val baseGrassTint = when (season) {
        AdventureSeason.ETE -> blendColor3D(rawGrassTint, Color(0xFF69E048), 0.24f)
        AdventureSeason.PLUIE -> blendColor3D(rawGrassTint, Color(0xFF195F66), 0.40f)
        AdventureSeason.HIVER -> blendColor3D(rawGrassTint, Color(0xFFD6F1FA), 0.52f)
    }

    city.natureZones.forEach { zone ->
        val zx = AdventureCamera3D.normToWorldX(zone.normX)
        val zz = AdventureCamera3D.normToWorldZ(zone.normY)
        val halfZ = (zone.radiusNorm * 16.5f).coerceIn(1.25f, 1.95f)
        val bedColor = if (zone.kind == NatureZoneKind.FOREST) {
            blendColor3D(baseGrassTint, Color(0xFF1A5C32), 0.35f)
        } else {
            blendColor3D(baseGrassTint, Color(0xFF248C3B), 0.25f)
        }
        val rimColor = if (season == AdventureSeason.HIVER) Color(0xFF8AA8BA) else Color(0xFF1C4F24)
        camera.drawProjectedQuad(
            scope = this,
            p0 = Vec3(zx - halfZ, 0.01f, zz - halfZ * 0.86f),
            p1 = Vec3(zx + halfZ, 0.01f, zz - halfZ * 0.86f),
            p2 = Vec3(zx + halfZ, 0.01f, zz + halfZ * 0.86f),
            p3 = Vec3(zx - halfZ, 0.01f, zz + halfZ * 0.86f),
            fillColor = bedColor,
            strokeColor = rimColor,
            strokeWidth = 2.4f
        )
        // White/wooden RPG border fence posts around wild tall grass bed corners
        val postSpots = listOf(
            (zx - halfZ) to (zz - halfZ * 0.86f),
            (zx + halfZ) to (zz - halfZ * 0.86f),
            (zx - halfZ) to (zz + halfZ * 0.86f),
            (zx + halfZ) to (zz + halfZ * 0.86f)
        )
        postSpots.forEach { (px, pz) ->
            camera.project(px, 0.14f, pz, w, h)?.let { pp ->
                val pr = (pp.scale * 0.09f).coerceIn(2.5f, 6f)
                drawCircle(color = Color(0xFF5D3A22), radius = pr * 1.2f, center = Offset(pp.x, pp.y))
                drawCircle(color = Color(0xFFD7B98E), radius = pr * 0.85f, center = Offset(pp.x, pp.y - 1f))
            }
        }
    }

    // 2c. Central EvoCreo Paved Town Plaza (Cobblestone Square + Radial Ring)
    val plazaHalf = 2.65f
    camera.drawProjectedQuad(
        scope = this,
        p0 = Vec3(-plazaHalf, 0.01f, -plazaHalf),
        p1 = Vec3(plazaHalf, 0.01f, -plazaHalf),
        p2 = Vec3(plazaHalf, 0.01f, plazaHalf),
        p3 = Vec3(-plazaHalf, 0.01f, plazaHalf),
        fillColor = sidewalkColor,
        strokeColor = sidewalkBorder,
        strokeWidth = 2.2f
    )
    camera.drawProjectedQuad(
        scope = this,
        p0 = Vec3(-1.85f, 0.015f, -1.85f),
        p1 = Vec3(1.85f, 0.015f, -1.85f),
        p2 = Vec3(1.85f, 0.015f, 1.85f),
        p3 = Vec3(-1.85f, 0.015f, 1.85f),
        fillColor = blendColor3D(sidewalkColor, Color.White, 0.25f),
        strokeColor = accent.copy(alpha = 0.55f),
        strokeWidth = 1.8f
    )

    // Interactive Pad Highlights under Shop, Heal Center, Boss Arena, and Quest House Doors
    listOf(
        city.shopPos to Color(0xFFF4B942),
        city.healCenterPos to Color(0xFF3FD0A4),
        city.bossPos to Color(0xFFFF5E5B)
    ).forEach { (padPos, padColor) ->
        val px = AdventureCamera3D.normToWorldX(padPos.first)
        val pz = AdventureCamera3D.normToWorldZ(padPos.second)
        camera.project(px, 0.02f, pz, w, h)?.let { proj ->
            val rx = (proj.scale * 0.24f).coerceIn(14f, 44f)
            val ry = rx * 0.65f
            drawOval(
                color = padColor.copy(alpha = 0.24f + skyWave * 0.14f),
                topLeft = Offset(proj.x - rx, proj.y - ry),
                size = Size(rx * 2f, ry * 2f)
            )
            drawOval(
                color = padColor.copy(alpha = 0.85f),
                topLeft = Offset(proj.x - rx, proj.y - ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = 2.2f)
            )
        }
    }
    listOf(-3.4f to 6.55f, 3.6f to -6.55f).forEach { (hx, hz) ->
        camera.project(hx, 0.02f, hz, w, h)?.let { proj ->
            val rx = (proj.scale * 0.18f).coerceIn(11f, 34f)
            val ry = rx * 0.65f
            val doorGlow = Color(0xFFFFB74D)
            drawOval(
                color = doorGlow.copy(alpha = 0.28f + skyWave * 0.18f),
                topLeft = Offset(proj.x - rx, proj.y - ry),
                size = Size(rx * 2f, ry * 2f)
            )
            drawOval(
                color = doorGlow.copy(alpha = 0.88f),
                topLeft = Offset(proj.x - rx, proj.y - ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = 2.0f)
            )
        }
    }

    // Target tap-to-walk indicator on ground
    val walkDist = hypot(targetNormX - playerNormX, targetNormY - playerNormY)
    if (walkDist > 0.018f) {
        val tx = AdventureCamera3D.normToWorldX(targetNormX)
        val tz = AdventureCamera3D.normToWorldZ(targetNormY)
        camera.project(tx, 0.03f, tz, w, h)?.let { tp ->
            val pulse = 0.72f + 0.28f * sin((timeSec * 6f).toDouble()).toFloat()
            val rx = (tp.scale * 0.14f).coerceIn(10f, 30f) * pulse
            val ry = rx * 0.70f
            drawOval(
                color = accent.copy(alpha = 0.90f),
                topLeft = Offset(tp.x - rx, tp.y - ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = 2.5f)
            )
            drawCircle(color = Color.White, radius = (rx * 0.26f).coerceAtLeast(3f), center = Offset(tp.x, tp.y))
        }
    }

    // 3. Depth-Sorted EvoCreo Buildings, Fountain, Trees, Streetlamps & Tall Grass
    val drawList = mutableListOf<Drawable3DPrimitive>()

    val shopX = AdventureCamera3D.normToWorldX(city.shopPos.first)
    val shopZ = AdventureCamera3D.normToWorldZ(city.shopPos.second)
    val healX = AdventureCamera3D.normToWorldX(city.healCenterPos.first)
    val healZ = AdventureCamera3D.normToWorldZ(city.healCenterPos.second)
    val bossX = AdventureCamera3D.normToWorldX(city.bossPos.first)
    val bossZ = AdventureCamera3D.normToWorldZ(city.bossPos.second)

    val evoBuildings = listOf(
        // Residential Town Houses (including the 2 enterable Quest Houses at (-3.4, 7.8) and (3.6, -7.8))
        BuildingSpec3D(-7.6f, 7.8f, 1.38f, 1.02f, 1.35f, 0.78f, EvoBuildingKind.HOUSE, Color(0xFFD45B47)),
        BuildingSpec3D(-3.4f, 7.8f, 1.38f, 1.02f, 1.45f, 0.80f, EvoBuildingKind.HOUSE, Color(0xFF4285C4)),
        BuildingSpec3D(-7.6f, -7.8f, 1.38f, 1.02f, 1.35f, 0.78f, EvoBuildingKind.HOUSE, Color(0xFF3E9C6F)),
        BuildingSpec3D(-3.4f, -7.8f, 1.38f, 1.02f, 1.35f, 0.78f, EvoBuildingKind.HOUSE, Color(0xFFD9953B)),
        BuildingSpec3D(3.6f, -7.8f, 1.38f, 1.02f, 1.45f, 0.80f, EvoBuildingKind.HOUSE, Color(0xFF8C5CC4)),
        // Iconic EvoCreo Magasin (Mart), Centre de Soins (Clinic), and Champion Arena Hall
        BuildingSpec3D(shopX, maxOf(shopZ + 1.52f, 2.46f), 1.42f, 0.98f, 1.42f, 0.72f, EvoBuildingKind.SHOP, Color(0xFF2A6FD1)),
        BuildingSpec3D(healX, maxOf(healZ + 1.52f, 2.46f), 1.45f, 0.98f, 1.42f, 0.72f, EvoBuildingKind.HEAL_CENTER, Color(0xFFD93F4D)),
        BuildingSpec3D(bossX, bossZ + 1.45f, 1.65f, 1.08f, 1.72f, 0.88f, EvoBuildingKind.ARENA_GYM, rawRoof)
    )

    evoBuildings.forEachIndexed { idx, b ->
        camera.project(b.wx, 0f, b.wz, w, h)?.let { bp ->
            val baseRoof = b.roofTint ?: rawRoof
            val seasonalRoof = when (season) {
                AdventureSeason.ETE -> baseRoof
                AdventureSeason.PLUIE -> blendColor3D(baseRoof, Color(0xFF283D52), 0.30f)
                AdventureSeason.HIVER -> blendColor3D(baseRoof, Color(0xFFEAF6FC), 0.45f)
            }
            val winGlow = 0.76f + 0.24f * sin((timeSec * 2.2f + idx * 0.9f).toDouble()).toFloat()
            drawList.add(
                Drawable3DPrimitive(depth = bp.depth) {
                    drawEvoCreoBuilding(
                        camera = camera,
                        b = b,
                        wallColor = plasterWall,
                        wallShade = plasterShade,
                        roofColor = seasonalRoof,
                        accent = accent.copy(alpha = winGlow),
                        timeSec = timeSec,
                        season = season,
                        seed = idx
                    )
                }
            )
        }
    }

    // Central EvoCreo Town Water Fountain at Plaza (0, 0)
    camera.project(0f, 0f, 0f, w, h)?.let { fp ->
        drawList.add(
            Drawable3DPrimitive(depth = fp.depth) {
                drawEvoCreoTownFountain(
                    camera = camera,
                    accent = accent,
                    timeSec = timeSec,
                    season = season
                )
            }
        )
    }

    // Plaza Corner Streetlamps + Flower Planters
    val lampSpots = listOf(
        -2.25f to 2.25f,
        2.25f to 2.25f,
        -2.25f to -2.25f,
        2.25f to -2.25f
    )
    lampSpots.forEachIndexed { idx, (lx, lz) ->
        camera.project(lx, 0f, lz, w, h)?.let { lp ->
            drawList.add(
                Drawable3DPrimitive(depth = lp.depth) {
                    drawEvoCreoStreetLamp(camera = camera, wx = lx, wz = lz, timeSec = timeSec, seed = idx)
                }
            )
        }
    }

    // Perimeter EvoCreo Stone Town Walls & Corner Pillars (replacing green forest borders!)
    val wallStoneTop = blendColor3D(sidewalkColor, Color.White, 0.18f)
    val wallStoneFront = blendColor3D(townOuterStone, plasterShade, 0.35f)
    val wallSegments = mutableListOf<Pair<Pair<Float, Float>, Pair<Float, Float>>>()
    // North & South town walls (with road gate gap around x in [-1.9, +1.9])
    listOf(-9.6f to -5.8f, -5.8f to -2.0f, 2.0f to 5.8f, 5.8f to 9.6f).forEach { (sx0, sx1) ->
        wallSegments.add((sx0 to 9.75f) to (sx1 to 9.75f))
        if (city.cityId != CityId.THALASSIA && city.cityId != CityId.CORALLIA) {
            wallSegments.add((sx0 to -9.75f) to (sx1 to -9.75f))
        }
    }
    // West & East town walls (with road gate gap around z in [-1.9, +1.9])
    listOf(-9.6f to -5.8f, -5.8f to -2.0f, 2.0f to 5.8f, 5.8f to 9.6f).forEach { (sz0, sz1) ->
        wallSegments.add((-9.75f to sz0) to (-9.75f to sz1))
        wallSegments.add((9.75f to sz0) to (9.75f to sz1))
    }
    wallSegments.forEach { (pA, pB) ->
        val midWx = (pA.first + pB.first) * 0.5f
        val midWz = (pA.second + pB.second) * 0.5f
        camera.project(midWx, 0f, midWz, w, h)?.let { wp ->
            drawList.add(
                Drawable3DPrimitive(depth = wp.depth) {
                    drawEvoCreoTownWallSegment(
                        camera = camera,
                        xA = pA.first,
                        zA = pA.second,
                        xB = pB.first,
                        zB = pB.second,
                        wallColor = wallStoneFront,
                        capColor = wallStoneTop
                    )
                }
            )
        }
    }

    // Nature Zone Swaying Tall Grass Tufts & Forest Trees
    city.natureZones.forEachIndexed { zIdx, zone ->
        val zx = AdventureCamera3D.normToWorldX(zone.normX)
        val zz = AdventureCamera3D.normToWorldZ(zone.normY)
        val tuftOffsets = listOf(
            -1.05f to -0.60f,
            0.0f to -0.68f,
            1.05f to -0.60f,
            -0.95f to 0.02f,
            0.0f to 0.05f,
            0.95f to 0.02f,
            -1.00f to 0.65f,
            0.0f to 0.68f,
            1.00f to 0.65f,
            -0.48f to -0.32f,
            0.48f to -0.32f,
            -0.48f to 0.35f,
            0.48f to 0.35f
        )
        tuftOffsets.forEachIndexed { tIdx, (ox, oz) ->
            val gx = zx + ox
            val gz = zz + oz
            camera.project(gx, 0f, gz, w, h)?.let { gp ->
                drawList.add(
                    Drawable3DPrimitive(depth = gp.depth) {
                        draw3DTallGrassTuft(
                            camera = camera,
                            baseTint = baseGrassTint,
                            accent = accent,
                            wx = gx,
                            wz = gz,
                            timeSec = timeSec,
                            seed = zIdx * 17 + tIdx
                        )
                    }
                )
            }
        }
        if (zone.kind == NatureZoneKind.FOREST) {
            val treeOffsets = listOf(
                -1.38f to 1.05f,
                1.38f to 1.05f,
                -1.38f to -1.00f,
                1.38f to -1.00f
            )
            treeOffsets.forEachIndexed { trIdx, (ox, oz) ->
                val tx = zx + ox
                val tz = zz + oz
                camera.project(tx, 0f, tz, w, h)?.let { tp ->
                    drawList.add(
                        Drawable3DPrimitive(depth = tp.depth) {
                            draw3DForestTree(
                                camera = camera,
                                cityId = city.cityId,
                                accent = accent,
                                wx = tx,
                                wz = tz,
                                timeSec = timeSec,
                                seed = zIdx * 23 + trIdx,
                                season = season
                            )
                        }
                    )
                }
            }
        }
    }

    // Rainy season reflective street puddles
    if (season == AdventureSeason.PLUIE) {
        val puddles = listOf(-0.8f to 4.2f, 0.9f to -4.2f, -4.4f to 0.2f, 4.4f to -0.3f)
        puddles.forEachIndexed { pIdx, (px, pz) ->
            camera.project(px, 0.02f, pz, w, h)?.let { pp ->
                val rx = (pp.scale * 0.20f).coerceIn(10f, 38f)
                val ry = rx * 0.65f
                val ripple = ((timeSec * 1.8f + pIdx * 0.35f) % 1f)
                drawOval(
                    color = Color(0xFF56C8FF).copy(alpha = 0.28f),
                    topLeft = Offset(pp.x - rx, pp.y - ry),
                    size = Size(rx * 2f, ry * 2f)
                )
                drawOval(
                    color = Color(0xFFB6EEFF).copy(alpha = (1f - ripple) * 0.62f),
                    topLeft = Offset(pp.x - rx * ripple, pp.y - ry * ripple),
                    size = Size(rx * 2f * ripple, ry * 2f * ripple),
                    style = Stroke(width = 1.4f)
                )
            }
        }
    }

    // Sort back-to-front (largest depth = furthest North drawn first)
    drawList.sortByDescending { it.depth }
    drawList.forEach { it.draw(this) }

    // 4. Seasonal Atmospheric Particles (Sun Pollen / Rain Streaks / Falling Snowflakes)
    when (season) {
        AdventureSeason.ETE -> {
            for (pIdx in 0 until 16) {
                val phase = (timeSec * 0.32f + pIdx * 0.14f) % 1f
                val sx = (((pIdx * 67) % 100) / 100f) * w + sin((timeSec * 1.1f + pIdx).toDouble()).toFloat() * 14f
                val sy = (((pIdx * 43) % 100) / 100f) * h - phase * 28f
                val alpha = sin(phase * PI).toFloat().coerceIn(0f, 1f) * 0.70f
                val rad = 2.5f + (pIdx % 3) * 1.4f
                drawCircle(
                    color = if (pIdx % 2 == 0) Color(0xFFFFD166).copy(alpha = alpha) else Color(0xFFFFF5B8).copy(alpha = alpha),
                    radius = rad,
                    center = Offset(sx, sy)
                )
            }
        }
        AdventureSeason.PLUIE -> {
            for (rIdx in 0 until 44) {
                val dropPhase = (timeSec * 2.15f + (rIdx * 0.137f)) % 1f
                val startX = (((rIdx * 73) % 100) / 100f) * (w + 90f) - 20f
                val dx = -34f
                val dy = h * dropPhase
                val xTop = startX + dx * dropPhase
                val yTop = dy - 38f
                drawLine(
                    color = Color(0xFF9BE7FF).copy(alpha = 0.42f + (rIdx % 3) * 0.14f),
                    start = Offset(xTop, yTop),
                    end = Offset(xTop - 8f, yTop + 28f),
                    strokeWidth = if (rIdx % 4 == 0) 2.2f else 1.5f
                )
            }
        }
        AdventureSeason.HIVER -> {
            for (sIdx in 0 until 34) {
                val fallPhase = (timeSec * 0.36f + sIdx * 0.11f) % 1f
                val sx = (((sIdx * 61) % 100) / 100f) * w + sin((timeSec * 1.8f + sIdx).toDouble()).toFloat() * 18f
                val sy = fallPhase * h
                val r = 2.2f + (sIdx % 4) * 1.4f
                drawCircle(
                    color = Color(0xFFF2FBFF).copy(alpha = 0.72f + (sIdx % 2) * 0.20f),
                    radius = r,
                    center = Offset(sx, sy)
                )
            }
        }
    }
}

private fun blendColor3D(a: Color, b: Color, t: Float): Color {
    val cl = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * cl,
        green = a.green + (b.green - a.green) * cl,
        blue = a.blue + (b.blue - a.blue) * cl,
        alpha = a.alpha + (b.alpha - a.alpha) * cl
    )
}

private fun DrawScope.drawEvoCreoBuilding(
    camera: AdventureCamera3D,
    b: BuildingSpec3D,
    wallColor: Color,
    wallShade: Color,
    roofColor: Color,
    accent: Color,
    timeSec: Float,
    season: AdventureSeason,
    seed: Int
) {
    val w = size.width
    val h = size.height
    val x0 = b.wx - b.halfW
    val x1 = b.wx + b.halfW
    val z0 = b.wz - b.halfD
    val z1 = b.wz + b.halfD
    val wy = b.wallH
    val ry = b.wallH + b.roofH
    val eave = 0.14f
    val outlineCol = Color(0xFF232834)
    val warmWindowGlow = Color(0xFFFFE082).copy(alpha = accent.alpha.coerceIn(0.75f, 0.98f))
    val glassDoorCol = Color(0xFF66D9FF)

    // Soft RPG ground shadow offset slightly south-east
    camera.drawProjectedQuad(
        scope = this,
        p0 = Vec3(x0 + 0.15f, 0.01f, z0 - 0.26f),
        p1 = Vec3(x1 + 0.25f, 0.01f, z0 - 0.26f),
        p2 = Vec3(x1 + 0.25f, 0.01f, z1),
        p3 = Vec3(x0 + 0.15f, 0.01f, z1),
        fillColor = Color.Black.copy(alpha = 0.26f)
    )

    // Front South Facade Wall (always facing the player in 2.5D top-down!)
    camera.drawProjectedQuad(
        scope = this,
        p0 = Vec3(x0, 0f, z0),
        p1 = Vec3(x1, 0f, z0),
        p2 = Vec3(x1, wy, z0),
        p3 = Vec3(x0, wy, z0),
        fillColor = wallColor,
        strokeColor = outlineCol,
        strokeWidth = 2.0f
    )
    // Stone plinth / base trim along bottom of facade
    camera.drawProjectedQuad(
        scope = this,
        p0 = Vec3(x0, 0f, z0 - 0.01f),
        p1 = Vec3(x1, 0f, z0 - 0.01f),
        p2 = Vec3(x1, 0.22f, z0 - 0.01f),
        p3 = Vec3(x0, 0.22f, z0 - 0.01f),
        fillColor = Color(0xFF6E7A8E),
        strokeColor = outlineCol,
        strokeWidth = 1.2f
    )

    // Side shadow trim if rotated slightly
    camera.drawProjectedQuad(
        scope = this,
        p0 = Vec3(x1, 0f, z0),
        p1 = Vec3(x1, 0f, z1),
        p2 = Vec3(x1, wy, z1),
        p3 = Vec3(x1, wy, z0),
        fillColor = wallShade,
        strokeColor = outlineCol,
        strokeWidth = 1.4f
    )

    // Helper for crisp EvoCreo 4-pane window + flower box
    fun drawEvoWindow(wx0: Float, wx1: Float, wy0: Float, wy1: Float, hasFlowerBox: Boolean) {
        val wz = z0 - 0.015f
        camera.drawProjectedQuad(
            this,
            Vec3(wx0 - 0.04f, wy0 - 0.04f, wz),
            Vec3(wx1 + 0.04f, wy0 - 0.04f, wz),
            Vec3(wx1 + 0.04f, wy1 + 0.04f, wz),
            Vec3(wx0 - 0.04f, wy1 + 0.04f, wz),
            Color(0xFF423026)
        )
        camera.drawProjectedQuad(
            this,
            Vec3(wx0, wy0, wz),
            Vec3(wx1, wy0, wz),
            Vec3(wx1, wy1, wz),
            Vec3(wx0, wy1, wz),
            if (b.kind == EvoBuildingKind.HEAL_CENTER || b.kind == EvoBuildingKind.SHOP) Color(0xFF9BE7FF) else warmWindowGlow
        )
        val midX = (wx0 + wx1) * 0.5f
        val midY = (wy0 + wy1) * 0.5f
        val pTop = camera.project(midX, wy1, wz, w, h)
        val pBot = camera.project(midX, wy0, wz, w, h)
        val pL = camera.project(wx0, midY, wz, w, h)
        val pR = camera.project(wx1, midY, wz, w, h)
        if (pTop != null && pBot != null) drawLine(Color(0xFF423026), Offset(pTop.x, pTop.y), Offset(pBot.x, pBot.y), strokeWidth = 1.6f)
        if (pL != null && pR != null) drawLine(Color(0xFF423026), Offset(pL.x, pL.y), Offset(pR.x, pR.y), strokeWidth = 1.6f)

        if (hasFlowerBox && season != AdventureSeason.HIVER) {
            camera.drawProjectedQuad(
                this,
                Vec3(wx0 - 0.05f, wy0 - 0.14f, wz - 0.02f),
                Vec3(wx1 + 0.05f, wy0 - 0.14f, wz - 0.02f),
                Vec3(wx1 + 0.05f, wy0 - 0.03f, wz - 0.02f),
                Vec3(wx0 - 0.05f, wy0 - 0.03f, wz - 0.02f),
                Color(0xFF6B4226),
                strokeColor = outlineCol,
                strokeWidth = 1f
            )
            camera.project(midX, wy0 - 0.02f, wz - 0.02f, w, h)?.let { fb ->
                drawCircle(color = Color(0xFF43A047), radius = 4f, center = Offset(fb.x, fb.y))
                drawCircle(color = Color(0xFFFF5252), radius = 2.4f, center = Offset(fb.x - 3f, fb.y - 1f))
                drawCircle(color = Color(0xFFFFEB3B), radius = 2.4f, center = Offset(fb.x + 3f, fb.y - 1f))
            }
        }
    }

    // Facade Doors, Windows & Building-Specific Signs
    when (b.kind) {
        EvoBuildingKind.HEAL_CENTER -> {
            // Sliding glass automatic entrance + glowing green/red medical trim
            camera.drawProjectedQuad(
                this,
                Vec3(b.wx - 0.42f, 0.02f, z0 - 0.02f),
                Vec3(b.wx + 0.42f, 0.02f, z0 - 0.02f),
                Vec3(b.wx + 0.42f, wy * 0.68f, z0 - 0.02f),
                Vec3(b.wx - 0.42f, wy * 0.68f, z0 - 0.02f),
                glassDoorCol,
                strokeColor = outlineCol,
                strokeWidth = 1.8f
            )
            drawEvoWindow(x0 + 0.22f, x0 + 0.68f, wy * 0.34f, wy * 0.72f, hasFlowerBox = false)
            drawEvoWindow(x1 - 0.68f, x1 - 0.22f, wy * 0.34f, wy * 0.72f, hasFlowerBox = false)
        }
        EvoBuildingKind.SHOP -> {
            // Glass storefront door + blue & white/gold striped awning
            camera.drawProjectedQuad(
                this,
                Vec3(b.wx - 0.38f, 0.02f, z0 - 0.02f),
                Vec3(b.wx + 0.38f, 0.02f, z0 - 0.02f),
                Vec3(b.wx + 0.38f, wy * 0.65f, z0 - 0.02f),
                Vec3(b.wx - 0.38f, wy * 0.65f, z0 - 0.02f),
                glassDoorCol,
                strokeColor = outlineCol,
                strokeWidth = 1.8f
            )
            drawEvoWindow(x0 + 0.20f, x0 + 0.65f, wy * 0.32f, wy * 0.68f, hasFlowerBox = false)
            drawEvoWindow(x1 - 0.65f, x1 - 0.20f, wy * 0.32f, wy * 0.68f, hasFlowerBox = false)
            for (st in 0..5) {
                val sx0 = (x0 + 0.08f) + st * ((b.halfW * 2f - 0.16f) / 6f)
                val sx1 = sx0 + ((b.halfW * 2f - 0.16f) / 6f)
                val stripeCol = if (st % 2 == 0) Color(0xFF1E6CE0) else Color(0xFFFFD54F)
                camera.drawProjectedQuad(
                    this,
                    Vec3(sx0, wy * 0.66f, z0 - 0.24f),
                    Vec3(sx1, wy * 0.66f, z0 - 0.24f),
                    Vec3(sx1, wy * 0.84f, z0 - 0.02f),
                    Vec3(sx0, wy * 0.84f, z0 - 0.02f),
                    stripeCol,
                    strokeColor = outlineCol,
                    strokeWidth = 1f
                )
            }
        }
        EvoBuildingKind.ARENA_GYM -> {
            // Grand Colosseum double doors + twin golden pillars
            camera.drawProjectedQuad(
                this,
                Vec3(b.wx - 0.48f, 0.02f, z0 - 0.02f),
                Vec3(b.wx + 0.48f, 0.02f, z0 - 0.02f),
                Vec3(b.wx + 0.48f, wy * 0.68f, z0 - 0.02f),
                Vec3(b.wx - 0.48f, wy * 0.68f, z0 - 0.02f),
                Color(0xFF3A241E),
                strokeColor = Color(0xFFF4B942),
                strokeWidth = 2.2f
            )
            listOf(x0 + 0.25f, x1 - 0.45f).forEach { px ->
                camera.drawProjectedQuad(
                    this,
                    Vec3(px, 0f, z0 - 0.06f),
                    Vec3(px + 0.20f, 0f, z0 - 0.06f),
                    Vec3(px + 0.20f, wy * 0.92f, z0 - 0.06f),
                    Vec3(px, wy * 0.92f, z0 - 0.06f),
                    Color(0xFFF4B942),
                    strokeColor = outlineCol,
                    strokeWidth = 1.4f
                )
            }
        }
        EvoBuildingKind.HOUSE -> {
            // Classic EvoCreo cottage plank door + 2 mullioned flower-box windows
            camera.drawProjectedQuad(
                this,
                Vec3(b.wx - 0.30f, 0.02f, z0 - 0.02f),
                Vec3(b.wx + 0.30f, 0.02f, z0 - 0.02f),
                Vec3(b.wx + 0.30f, wy * 0.62f, z0 - 0.02f),
                Vec3(b.wx - 0.30f, wy * 0.62f, z0 - 0.02f),
                Color(0xFF7D4E32),
                strokeColor = Color(0xFF3E2416),
                strokeWidth = 1.8f
            )
            drawEvoWindow(x0 + 0.22f, x0 + 0.64f, wy * 0.36f, wy * 0.74f, hasFlowerBox = true)
            drawEvoWindow(x1 - 0.64f, x1 - 0.22f, wy * 0.36f, wy * 0.74f, hasFlowerBox = true)
        }
    }

    // 2.5D Oblique Pitched Roof (Front & Back Slope + Shingle Stripes + Ridge Cap)
    val roofFrontCol = roofColor
    val roofBackCol = blendColor3D(roofColor, Color.Black, 0.16f)
    val roofTrim = blendColor3D(roofColor, Color.White, 0.32f)
    val shingleCol = blendColor3D(roofColor, Color.Black, 0.24f)

    // Back roof slope (north half)
    camera.drawProjectedQuad(
        scope = this,
        p0 = Vec3(x0 - eave, ry, b.wz),
        p1 = Vec3(x1 + eave, ry, b.wz),
        p2 = Vec3(x1 + eave, wy - 0.04f, z1 + eave),
        p3 = Vec3(x0 - eave, wy - 0.04f, z1 + eave),
        fillColor = roofBackCol,
        strokeColor = outlineCol,
        strokeWidth = 2.0f
    )
    // Front roof slope (south half, facing camera)
    camera.drawProjectedQuad(
        scope = this,
        p0 = Vec3(x0 - eave, wy - 0.04f, z0 - eave),
        p1 = Vec3(x1 + eave, wy - 0.04f, z0 - eave),
        p2 = Vec3(x1 + eave, ry, b.wz),
        p3 = Vec3(x0 - eave, ry, b.wz),
        fillColor = roofFrontCol,
        strokeColor = outlineCol,
        strokeWidth = 2.0f
    )
    // Horizontal shingle accent lines on front slope
    for (sh in 1..2) {
        val frac = sh / 3f
        val sy = (wy - 0.04f) + (ry - (wy - 0.04f)) * frac
        val sz = (z0 - eave) + (b.wz - (z0 - eave)) * frac
        val pL = camera.project(x0 - eave * 0.85f, sy, sz, w, h)
        val pR = camera.project(x1 + eave * 0.85f, sy, sz, w, h)
        if (pL != null && pR != null) {
            drawLine(shingleCol, Offset(pL.x, pL.y), Offset(pR.x, pR.y), strokeWidth = 1.6f)
        }
    }
    // Roof ridge beam
    val ridgeL = camera.project(x0 - eave, ry, b.wz, w, h)
    val ridgeR = camera.project(x1 + eave, ry, b.wz, w, h)
    if (ridgeL != null && ridgeR != null) {
        drawLine(roofTrim, Offset(ridgeL.x, ridgeL.y), Offset(ridgeR.x, ridgeR.y), strokeWidth = 3.2f)
    }

    // Iconic Roof Emblem for Clinic, Shop, and Arena
    val roofCenterZ = (z0 + b.wz) * 0.5f
    val roofCenterY = (wy + ry) * 0.52f
    camera.project(b.wx, roofCenterY, roofCenterZ, w, h)?.let { rc ->
        val badgeR = (rc.scale * 0.14f).coerceIn(8f, 20f)
        when (b.kind) {
            EvoBuildingKind.HEAL_CENTER -> {
                drawCircle(color = Color.White, radius = badgeR, center = Offset(rc.x, rc.y))
                drawCircle(color = outlineCol, radius = badgeR, center = Offset(rc.x, rc.y), style = Stroke(width = 1.6f))
                drawLine(Color(0xFFE53935), Offset(rc.x - badgeR * 0.52f, rc.y), Offset(rc.x + badgeR * 0.52f, rc.y), strokeWidth = badgeR * 0.34f)
                drawLine(Color(0xFFE53935), Offset(rc.x, rc.y - badgeR * 0.52f), Offset(rc.x, rc.y + badgeR * 0.52f), strokeWidth = badgeR * 0.34f)
            }
            EvoBuildingKind.SHOP -> {
                drawCircle(color = Color(0xFFFFD54F), radius = badgeR * 0.92f, center = Offset(rc.x, rc.y))
                drawCircle(color = outlineCol, radius = badgeR * 0.92f, center = Offset(rc.x, rc.y), style = Stroke(width = 1.6f))
                drawCircle(color = Color(0xFF1565C0), radius = badgeR * 0.42f, center = Offset(rc.x, rc.y))
            }
            EvoBuildingKind.ARENA_GYM -> {
                drawCircle(color = Color(0xFFFFD54F), radius = badgeR * 1.1f, center = Offset(rc.x, rc.y))
                drawCircle(color = outlineCol, radius = badgeR * 1.1f, center = Offset(rc.x, rc.y), style = Stroke(width = 1.8f))
                drawCircle(color = accent.copy(alpha = 1f), radius = badgeR * 0.56f, center = Offset(rc.x, rc.y))
            }
            EvoBuildingKind.HOUSE -> {
                // Brick chimney & gentle smoke puffs
                val chimneyX = b.wx + b.halfW * 0.55f
                camera.drawProjectedQuad(
                    this,
                    Vec3(chimneyX - 0.16f, ry - 0.1f, b.wz),
                    Vec3(chimneyX + 0.16f, ry - 0.1f, b.wz),
                    Vec3(chimneyX + 0.16f, ry + 0.32f, b.wz),
                    Vec3(chimneyX - 0.16f, ry + 0.32f, b.wz),
                    Color(0xFF7D4838),
                    strokeColor = outlineCol,
                    strokeWidth = 1.3f
                )
                for (pIdx in 0..2) {
                    val phase = ((timeSec * 0.45f + seed * 0.29f + pIdx * 0.33f) % 1f)
                    val puffX = chimneyX + phase * 0.28f + sin((timeSec * 2f + pIdx).toDouble()).toFloat() * 0.06f
                    val puffY = ry + 0.42f + phase * 0.95f
                    camera.project(puffX, puffY, b.wz, w, h)?.let { sp ->
                        val pr = (sp.scale * (0.045f + phase * 0.055f)).coerceIn(3f, 12f)
                        drawCircle(color = Color.White.copy(alpha = (1f - phase) * 0.52f), radius = pr, center = Offset(sp.x, sp.y))
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawEvoCreoTownFountain(
    camera: AdventureCamera3D,
    accent: Color,
    timeSec: Float,
    season: AdventureSeason
) {
    val w = size.width
    val h = size.height
    val base = camera.project(0f, 0f, 0f, w, h) ?: return
    val rx = (base.scale * 0.28f).coerceIn(22f, 64f)
    val ry = rx * 0.72f
    val outline = Color(0xFF3E4A5E)
    val stoneRim = Color(0xFFD5DCE6)
    val waterCol = if (season == AdventureSeason.HIVER) Color(0xFFBBEFFF) else Color(0xFF29B6F6)

    // Outer stone basin shadow & curb
    drawOval(
        color = Color.Black.copy(alpha = 0.22f),
        topLeft = Offset(base.x - rx * 1.06f, base.y - ry * 0.92f),
        size = Size(rx * 2.12f, ry * 2.02f)
    )
    drawOval(
        color = stoneRim,
        topLeft = Offset(base.x - rx, base.y - ry),
        size = Size(rx * 2f, ry * 2f)
    )
    drawOval(
        color = outline,
        topLeft = Offset(base.x - rx, base.y - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 2.4f)
    )
    // Shimmering pool inside basin
    drawOval(
        color = waterCol,
        topLeft = Offset(base.x - rx * 0.80f, base.y - ry * 0.78f),
        size = Size(rx * 1.60f, ry * 1.56f)
    )
    val ripple = (timeSec * 0.9f) % 1f
    drawOval(
        color = Color.White.copy(alpha = (1f - ripple) * 0.65f),
        topLeft = Offset(base.x - rx * 0.75f * ripple, base.y - ry * 0.72f * ripple),
        size = Size(rx * 1.50f * ripple, ry * 1.44f * ripple),
        style = Stroke(width = 1.6f)
    )

    // Central carved fountain pedestal & animated water spout
    val pedTop = camera.project(0f, 0.85f, 0f, w, h) ?: return
    drawLine(
        color = outline,
        start = Offset(base.x, base.y),
        end = Offset(pedTop.x, pedTop.y),
        strokeWidth = (rx * 0.30f).coerceAtLeast(6f)
    )
    drawLine(
        color = stoneRim,
        start = Offset(base.x, base.y),
        end = Offset(pedTop.x, pedTop.y),
        strokeWidth = (rx * 0.22f).coerceAtLeast(4f)
    )
    val upperRx = rx * 0.36f
    val upperRy = upperRx * 0.68f
    drawOval(
        color = stoneRim,
        topLeft = Offset(pedTop.x - upperRx, pedTop.y - upperRy),
        size = Size(upperRx * 2f, upperRy * 2f)
    )
    drawOval(
        color = outline,
        topLeft = Offset(pedTop.x - upperRx, pedTop.y - upperRy),
        size = Size(upperRx * 2f, upperRy * 2f),
        style = Stroke(width = 1.6f)
    )
    val splashH = 8f + 5f * sin((timeSec * 5f).toDouble()).toFloat()
    drawCircle(
        color = Color(0xFFE1F5FE).copy(alpha = 0.90f),
        radius = (upperRx * 0.34f).coerceAtLeast(3.5f),
        center = Offset(pedTop.x, pedTop.y - splashH)
    )
    drawCircle(
        color = accent.copy(alpha = 0.35f),
        radius = (upperRx * 0.55f).coerceAtLeast(5f),
        center = Offset(pedTop.x, pedTop.y - splashH * 0.5f)
    )
}

private fun DrawScope.drawEvoCreoStreetLamp(
    camera: AdventureCamera3D,
    wx: Float,
    wz: Float,
    timeSec: Float,
    seed: Int
) {
    val w = size.width
    val h = size.height
    val base = camera.project(wx, 0f, wz, w, h) ?: return
    val top = camera.project(wx, 1.30f, wz, w, h) ?: return
    val r = (base.scale * 0.055f).coerceIn(3f, 7f)
    val pulse = 0.85f + 0.15f * sin((timeSec * 3.5f + seed).toDouble()).toFloat()

    // Base shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.24f),
        topLeft = Offset(base.x - r * 1.4f, base.y - r * 0.7f),
        size = Size(r * 2.8f, r * 1.4f)
    )
    // Iron post
    drawLine(
        color = Color(0xFF28303D),
        start = Offset(base.x, base.y),
        end = Offset(top.x, top.y),
        strokeWidth = (r * 0.7f).coerceAtLeast(2.4f)
    )
    // Warm lantern glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF8D6), Color(0xFFFFD54F).copy(alpha = 0.55f * pulse), Color.Transparent),
            center = Offset(top.x, top.y),
            radius = r * 3.2f
        ),
        radius = r * 3.2f,
        center = Offset(top.x, top.y)
    )
    drawCircle(
        color = Color(0xFFFFEE93),
        radius = r * 1.05f,
        center = Offset(top.x, top.y)
    )
}

private fun DrawScope.draw3DTallGrassTuft(
    camera: AdventureCamera3D,
    baseTint: Color,
    accent: Color,
    wx: Float,
    wz: Float,
    timeSec: Float,
    seed: Int
) {
    val w = size.width
    val h = size.height
    val base = camera.project(wx, 0f, wz, w, h) ?: return
    val top = camera.project(wx, 0.54f, wz, w, h) ?: return
    val bladeH = abs(base.y - top.y).coerceIn(8f, 26f)
    val spanW = (base.scale * 0.11f).coerceIn(8f, 20f)
    val sway = sin((timeSec * 3.0f + seed * 0.75f).toDouble()).toFloat() * (spanW * 0.24f)

    val darkBlade = blendColor3D(baseTint, Color(0xFF0E3B1D), 0.44f)
    val midBlade = blendColor3D(baseTint, Color(0xFF4BE057), 0.30f)
    val tipBlade = blendColor3D(midBlade, accent, 0.14f)

    listOf(
        Triple(-0.62f, 0.85f, darkBlade),
        Triple(0.0f, 1.10f, midBlade),
        Triple(0.62f, 0.90f, tipBlade)
    ).forEach { (xOff, hMul, col) ->
        val bx = base.x + xOff * spanW * 0.45f
        val by = base.y
        val tipX = bx + xOff * spanW * 0.30f + sway
        val tipY = by - bladeH * hMul
        val bladePath = Path().apply {
            moveTo(bx - spanW * 0.16f, by)
            lineTo(tipX, tipY)
            lineTo(bx + spanW * 0.16f, by)
            close()
        }
        drawPath(bladePath, color = col)
    }
}

private fun DrawScope.draw3DForestTree(
    camera: AdventureCamera3D,
    cityId: CityId,
    accent: Color,
    wx: Float,
    wz: Float,
    timeSec: Float,
    seed: Int,
    season: AdventureSeason = AdventureSeason.ETE
) {
    val w = size.width
    val h = size.height
    val base = camera.project(wx, 0f, wz, w, h) ?: return
    val top = camera.project(wx, 1.48f, wz, w, h) ?: return
    val r = (base.scale * 0.18f).coerceIn(14f, 38f)
    val sway = sin((timeSec * 2.0f + seed * 0.9f).toDouble()).toFloat() * (r * 0.08f)
    val outline = Color(0xFF1A291F)

    // Oval shadow on RPG turf
    drawOval(
        color = Color.Black.copy(alpha = 0.26f),
        topLeft = Offset(base.x - r * 0.96f, base.y - r * 0.40f),
        size = Size(r * 1.92f, r * 0.80f)
    )

    // Chunky RPG bark trunk
    val trunkColor = when (cityId) {
        CityId.CRYOVALE -> Color(0xFF566880)
        CityId.PYROFORGE, CityId.OBSIDIANA -> Color(0xFF472923)
        CityId.UMBRAHAL, CityId.APEXIA, CityId.CHRONOPOLIS -> Color(0xFF3E2F57)
        else -> Color(0xFF7D4E2D)
    }
    drawLine(
        color = outline,
        start = Offset(base.x, base.y),
        end = Offset(top.x + sway * 0.35f, top.y + r * 0.45f),
        strokeWidth = (r * 0.42f).coerceAtLeast(5f)
    )
    drawLine(
        color = trunkColor,
        start = Offset(base.x, base.y),
        end = Offset(top.x + sway * 0.35f, top.y + r * 0.45f),
        strokeWidth = (r * 0.30f).coerceAtLeast(3.5f)
    )

    val (rawDeep, rawMid, rawLight) = when (cityId) {
        CityId.CRYOVALE -> Triple(Color(0xFF1A7382), Color(0xFF2EA6B8), Color(0xFF8BEEFF))
        CityId.PYROFORGE, CityId.OBSIDIANA -> Triple(Color(0xFF52441E), Color(0xFF8C7730), Color(0xFFFFA552))
        CityId.UMBRAHAL, CityId.APEXIA, CityId.CHRONOPOLIS -> Triple(Color(0xFF225763), Color(0xFF348896), accent)
        CityId.THALASSIA, CityId.CORALLIA -> Triple(Color(0xFF116E59), Color(0xFF22A688), Color(0xFF66F2D0))
        CityId.AURELIA, CityId.SOLARA -> Triple(Color(0xFF247334), Color(0xFF3FB34F), Color(0xFFA6F56E))
        else -> Triple(Color(0xFF1A6E36), Color(0xFF31AD56), Color(0xFF82F59D))
    }
    val (canopyDeep, canopyMid, canopyLight) = when (season) {
        AdventureSeason.ETE -> Triple(rawDeep, rawMid, blendColor3D(rawLight, Color(0xFFFFF48C), 0.16f))
        AdventureSeason.PLUIE -> Triple(
            blendColor3D(rawDeep, Color(0xFF123642), 0.38f),
            blendColor3D(rawMid, Color(0xFF205766), 0.34f),
            blendColor3D(rawLight, Color(0xFF4CC4D6), 0.28f)
        )
        AdventureSeason.HIVER -> Triple(
            blendColor3D(rawDeep, Color(0xFF82B2CC), 0.46f),
            blendColor3D(rawMid, Color(0xFFC7E8F7), 0.54f),
            Color(0xFFF7FCFF)
        )
    }

    // Rounded EvoCreo RPG Tree Crown with crisp outline & 3-tone shading
    val cX = top.x + sway
    val cY = top.y + r * 0.12f
    drawCircle(color = outline, radius = r * 1.02f, center = Offset(cX, cY))
    drawCircle(color = canopyDeep, radius = r * 0.94f, center = Offset(cX, cY))
    drawCircle(color = canopyMid, radius = r * 0.80f, center = Offset(cX - r * 0.06f, cY - r * 0.14f))
    drawCircle(color = canopyLight, radius = r * 0.50f, center = Offset(cX - r * 0.14f, cY - r * 0.30f))
}

private fun DrawScope.drawEvoCreoTownWallSegment(
    camera: AdventureCamera3D,
    xA: Float,
    zA: Float,
    xB: Float,
    zB: Float,
    wallColor: Color,
    capColor: Color
) {
    val outline = Color(0xFF282D38)
    val isHorizontal = abs(zA - zB) < 0.05f
    val wallH = 0.68f
    if (isHorizontal) {
        val x0 = minOf(xA, xB)
        val x1 = maxOf(xA, xB)
        val z0 = zA - 0.18f
        val z1 = zA + 0.18f
        // Front vertical masonry face
        camera.drawProjectedQuad(
            scope = this,
            p0 = Vec3(x0, 0f, z0),
            p1 = Vec3(x1, 0f, z0),
            p2 = Vec3(x1, wallH, z0),
            p3 = Vec3(x0, wallH, z0),
            fillColor = wallColor,
            strokeColor = outline,
            strokeWidth = 1.6f
        )
        // Top capstone
        camera.drawProjectedQuad(
            scope = this,
            p0 = Vec3(x0 - 0.04f, wallH, z0 - 0.04f),
            p1 = Vec3(x1 + 0.04f, wallH, z0 - 0.04f),
            p2 = Vec3(x1 + 0.04f, wallH, z1 + 0.04f),
            p3 = Vec3(x0 - 0.04f, wallH, z1 + 0.04f),
            fillColor = capColor,
            strokeColor = outline,
            strokeWidth = 1.4f
        )
    } else {
        val z0 = minOf(zA, zB)
        val z1 = maxOf(zA, zB)
        val x0 = xA - 0.18f
        val x1 = xA + 0.18f
        // Side stone wall face + top stone coping
        camera.drawProjectedQuad(
            scope = this,
            p0 = Vec3(x0, 0f, z0),
            p1 = Vec3(x1, 0f, z0),
            p2 = Vec3(x1, wallH, z0),
            p3 = Vec3(x0, wallH, z0),
            fillColor = wallColor,
            strokeColor = outline,
            strokeWidth = 1.4f
        )
        camera.drawProjectedQuad(
            scope = this,
            p0 = Vec3(x0 - 0.04f, wallH, z0),
            p1 = Vec3(x1 + 0.04f, wallH, z0),
            p2 = Vec3(x1 + 0.04f, wallH, z1),
            p3 = Vec3(x0 - 0.04f, wallH, z1),
            fillColor = capColor,
            strokeColor = outline,
            strokeWidth = 1.6f
        )
    }
}

