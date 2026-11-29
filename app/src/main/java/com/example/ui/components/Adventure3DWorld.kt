package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.AdventureCitySpec
import com.example.model.CityId
import com.example.model.HeroFacing
import com.example.model.NatureZoneKind
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class Vec3(val x: Float, val y: Float, val z: Float)

data class Projected3D(
    val x: Float,
    val y: Float,
    val depth: Float,
    val scale: Float
)

/**
 * Third-person 3D perspective camera orbiting the hero on the Y=0 city ground plane.
 * World X is East (+right at yaw=0), Y is Up, Z is North (+forward at yaw=0).
 */
class AdventureCamera3D(
    playerNormX: Float,
    playerNormY: Float,
    val yawRad: Float
) {
    val focusX: Float = normToWorldX(playerNormX)
    val focusZ: Float = normToWorldZ(playerNormY)

    private val camDist = 8.8f
    private val camHeight = 5.3f
    private val pitchRad = 0.48f

    private val sinYaw = sin(yawRad.toDouble()).toFloat()
    private val cosYaw = cos(yawRad.toDouble()).toFloat()
    private val sinPitch = sin(pitchRad.toDouble()).toFloat()
    private val cosPitch = cos(pitchRad.toDouble()).toFloat()

    val camX: Float = focusX - sinYaw * camDist
    val camY: Float = camHeight
    val camZ: Float = focusZ - cosYaw * camDist

    // Orthonormal camera basis vectors
    private val rightX = cosYaw
    private val rightZ = -sinYaw

    private val fwdX = sinYaw * cosPitch
    private val fwdY = -sinPitch
    private val fwdZ = cosYaw * cosPitch

    private val upX = sinYaw * sinPitch
    private val upY = cosPitch
    private val upZ = cosYaw * sinPitch

    private fun focalFor(w: Float, h: Float): Float = minOf(w, h) * 0.96f

    fun horizonY(h: Float): Float = h * 0.44f - (-sinPitch / cosPitch) * h * 0.45f

    fun project(wx: Float, wy: Float, wz: Float, w: Float, h: Float): Projected3D? {
        val dx = wx - camX
        val dy = wy - camY
        val dz = wz - camZ

        val vx = dx * rightX + dz * rightZ
        val vy = dx * upX + dy * upY + dz * upZ
        val vz = dx * fwdX + dy * fwdY + dz * fwdZ

        if (vz <= 0.45f) return null
        val focal = focalFor(w, h)
        val sx = w * 0.5f + (vx / vz) * focal
        val sy = h * 0.44f - (vy / vz) * focal
        return Projected3D(x = sx, y = sy, depth = vz, scale = focal / vz)
    }

    /**
     * Projects a point even if close to near-plane by clamping vz >= 0.45f (for ground tile quads).
     */
    private fun projectClipped(wx: Float, wy: Float, wz: Float, w: Float, h: Float): Offset {
        val dx = wx - camX
        val dy = wy - camY
        val dz = wz - camZ

        val vx = dx * rightX + dz * rightZ
        val vy = dx * upX + dy * upY + dz * upZ
        val vzRaw = dx * fwdX + dy * fwdY + dz * fwdZ
        val vz = maxOf(vzRaw, 0.55f)
        val focal = focalFor(w, h)
        return Offset(
            x = w * 0.5f + (vx / vz) * focal,
            y = h * 0.44f - (vy / vz) * focal
        )
    }

    fun raycastGround(tapX: Float, tapY: Float, w: Float, h: Float): Pair<Float, Float>? {
        val focal = focalFor(w, h).coerceAtLeast(1f)
        val rxCam = (tapX - w * 0.5f) / focal
        val ryCam = -(tapY - h * 0.44f) / focal

        val dirX = rightX * rxCam + upX * ryCam + fwdX
        val dirY = upY * ryCam + fwdY
        val dirZ = rightZ * rxCam + upZ * ryCam + fwdZ

        if (dirY >= -0.025f) return null
        val t = -camY / dirY
        if (t <= 0.3f || t > 65f) return null

        val hitX = camX + t * dirX
        val hitZ = camZ + t * dirZ
        return worldToNorm(hitX, hitZ)
    }

    fun facingFromNormalizedDelta(dnx: Float, dny: Float): HeroFacing {
        val dwx = dnx * 20f
        val dwz = -dny * 20f
        val camRightProj = dwx * rightX + dwz * rightZ
        val camFwdProj = dwx * sinYaw + dwz * cosYaw
        return if (kotlin.math.abs(camRightProj) > kotlin.math.abs(camFwdProj)) {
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
        strokeWidth: Float = 1.5f
    ) {
        val w = scope.size.width
        val h = scope.size.height
        val s0 = projectClipped(p0.x, p0.y, p0.z, w, h)
        val s1 = projectClipped(p1.x, p1.y, p1.z, w, h)
        val s2 = projectClipped(p2.x, p2.y, p2.z, w, h)
        val s3 = projectClipped(p3.x, p3.y, p3.z, w, h)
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

private data class BuildingSpec3D(
    val wx: Float,
    val wz: Float,
    val halfW: Float,
    val halfD: Float,
    val wallH: Float,
    val roofH: Float
)

fun DrawScope.draw3DCityWorld(
    city: AdventureCitySpec,
    camera: AdventureCamera3D,
    playerNormX: Float,
    playerNormY: Float,
    targetNormX: Float,
    targetNormY: Float,
    timeSec: Float
) {
    val w = size.width
    val h = size.height
    val groundDark = Color(city.groundDarkHex)
    val groundMid = Color(city.groundMidHex)
    val roadColor = Color(city.roadHex)
    val baseAccent = Color(city.accentHex)
    val roofColor = Color(city.roofHex)
    val horY = (h * 0.25f).coerceIn(h * 0.14f, h * 0.34f)

    // Biome secondary animated hue for living city color cycles across all 15 cities
    val secondaryHue = when (city.cityId) {
        CityId.SOLARA -> Color(0xFFFF8C42)
        CityId.PYROFORGE -> Color(0xFFFFC107)
        CityId.CRYOVALE -> Color(0xFF9B7BFF)
        CityId.SYLVALIS -> Color(0xFF9EF01A)
        CityId.THALASSIA -> Color(0xFF2EC4B6)
        CityId.UMBRAHAL -> Color(0xFF64DFDF)
        CityId.APEXIA -> Color(0xFFB97BFF)
        CityId.ZEPHYRIA -> Color(0xFFA8EDEA)
        CityId.FOUDREMONT -> Color(0xFF7209B7)
        CityId.VERDANCIA -> Color(0xFF00F5D4)
        CityId.OBSIDIANA -> Color(0xFFFF6D00)
        CityId.CORALLIA -> Color(0xFF4CC9F0)
        CityId.AURELIA -> Color(0xFFFFE066)
        CityId.CHRONOPOLIS -> Color(0xFFB5179E)
        CityId.ELYSIA -> Color(0xFF56CFE1)
    }
    val skyWave = 0.5f + 0.5f * sin((timeSec * 0.9f).toDouble()).toFloat()
    val accent = blendColor3D(baseAccent, secondaryHue, skyWave * 0.42f)
    val animGroundMid = blendColor3D(groundMid, accent, 0.08f + skyWave * 0.10f)
    val animRoof = blendColor3D(roofColor, accent, skyWave * 0.16f)

    // 1. Animated 3D Sky Dome + Aurora & Horizon Sun/Nebula
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                groundDark.copy(alpha = 0.98f),
                blendColor3D(animGroundMid, accent, 0.26f + skyWave * 0.14f),
                animGroundMid
            ),
            startY = 0f,
            endY = horY + 40f
        ),
        topLeft = Offset.Zero,
        size = androidx.compose.ui.geometry.Size(w, horY + 50f)
    )

    // Shimmering animated sky ribbon across horizon
    val auroraPath = Path().apply {
        moveTo(0f, horY * 0.42f)
        for (i in 0..8) {
            val ax = (i / 8f) * w
            val ay = horY * 0.38f + sin((timeSec * 1.4f + i * 0.9f).toDouble()).toFloat() * 14f
            lineTo(ax, ay)
        }
    }
    drawPath(
        path = auroraPath,
        color = accent.copy(alpha = 0.22f + skyWave * 0.14f),
        style = Stroke(width = 16f)
    )

    // Celestial orb panning with camera yaw + breathing aura
    val yawFrac = ((-camera.yawRad / (2f * PI.toFloat())) % 1f + 1f) % 1f
    val sunX = w * ((0.5f + yawFrac) % 1f)
    val sunY = horY * 0.54f
    val sunRadius = w * (0.22f + skyWave * 0.05f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.72f), accent.copy(alpha = 0.40f), Color.Transparent),
            center = Offset(sunX, sunY),
            radius = sunRadius
        ),
        radius = sunRadius,
        center = Offset(sunX, sunY)
    )
    drawCircle(
        color = accent.copy(alpha = 0.88f),
        radius = w * (0.042f + skyWave * 0.008f),
        center = Offset(sunX, sunY)
    )

    // Distant parallax 3D skyline ridge
    val ridgePath = Path().apply {
        moveTo(0f, horY + 28f)
        val peaks = 14
        val shift = camera.yawRad * 48f
        for (i in 0..peaks) {
            val px = (i.toFloat() / peaks) * w
            val wave = sin((i * 1.15f + shift * 0.04f).toDouble()).toFloat() * 18f +
                cos((i * 2.3f + shift * 0.02f).toDouble()).toFloat() * 10f
            lineTo(px, horY - kotlin.math.abs(wave))
        }
        lineTo(w, horY + 28f)
        close()
    }
    drawPath(ridgePath, color = groundDark.copy(alpha = 0.92f))

    // Ground backdrop below horizon
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(groundDark, animGroundMid, groundDark),
            startY = horY,
            endY = h
        ),
        topLeft = Offset(0f, horY),
        size = androidx.compose.ui.geometry.Size(w, h - horY)
    )

    // 2. 3D Subdivided Perspective Ground Grid (10 x 10 tiles across [-10..10])
    val gridN = 8
    val worldSpan = 21f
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

            val isMainRoad = kotlin.math.abs(midX) < 1.85f || kotlin.math.abs(midZ) < 1.85f
            val isRingRoad = kotlin.math.abs(kotlin.math.abs(midX) - 6.8f) < 1.3f && kotlin.math.abs(midZ) < 8.2f ||
                kotlin.math.abs(kotlin.math.abs(midZ) - 6.8f) < 1.3f && kotlin.math.abs(midX) < 8.2f
            val tilePulse = 0.5f + 0.5f * sin((timeSec * 2.0f + gx * 0.65f + gz * 0.65f).toDouble()).toFloat()

            val tileColor = when {
                isMainRoad -> blendColor3D(roadColor, accent, 0.10f + tilePulse * 0.18f).copy(alpha = 0.94f)
                isRingRoad -> blendColor3D(roadColor, accent, 0.06f + tilePulse * 0.12f).copy(alpha = 0.78f)
                (gx + gz) % 2 == 0 -> blendColor3D(animGroundMid, accent, tilePulse * 0.14f).copy(alpha = 0.92f)
                else -> blendColor3D(groundDark, animGroundMid, tilePulse * 0.24f).copy(alpha = 0.90f)
            }
            val border = if (isMainRoad) accent.copy(alpha = 0.25f + tilePulse * 0.22f) else accent.copy(alpha = 0.05f + tilePulse * 0.06f)
            camera.drawProjectedQuad(
                scope = this,
                p0 = Vec3(x0, 0f, z0),
                p1 = Vec3(x1, 0f, z0),
                p2 = Vec3(x1, 0f, z1),
                p3 = Vec3(x0, 0f, z1),
                fillColor = tileColor,
                strokeColor = border,
                strokeWidth = 1.2f
            )
        }
    }

    // Thalassia & Corallia shimmering harbor water strip at southern edge (z < -8.2)
    if (city.cityId == CityId.THALASSIA || city.cityId == CityId.CORALLIA) {
        val seaColor = blendColor3D(Color(0xFF156D8E), accent, skyWave * 0.35f)
        camera.drawProjectedQuad(
            scope = this,
            p0 = Vec3(-10.5f, 0.02f, -10.5f),
            p1 = Vec3(10.5f, 0.02f, -10.5f),
            p2 = Vec3(10.5f, 0.02f, -8.3f),
            p3 = Vec3(-10.5f, 0.02f, -8.3f),
            fillColor = seaColor.copy(alpha = 0.70f),
            strokeColor = accent.copy(alpha = 0.45f + skyWave * 0.3f),
            strokeWidth = 2f
        )
    }

    // 2b. 3D Grass & Forest Wild Habitats (Herbes Hautes & Forêts where Wild Cards spawn)
    val baseGrassTint = when (city.cityId) {
        CityId.CRYOVALE -> Color(0xFF287C7A)
        CityId.PYROFORGE, CityId.OBSIDIANA -> Color(0xFF4B6B35)
        CityId.UMBRAHAL, CityId.APEXIA, CityId.CHRONOPOLIS -> Color(0xFF2D6B5E)
        CityId.AURELIA, CityId.SOLARA -> Color(0xFF478F3E)
        CityId.THALASSIA, CityId.CORALLIA -> Color(0xFF1F8A70)
        else -> Color(0xFF28964B)
    }
    city.natureZones.forEach { zone ->
        val zx = AdventureCamera3D.normToWorldX(zone.normX)
        val zz = AdventureCamera3D.normToWorldZ(zone.normY)
        val wr = zone.radiusNorm * 21f
        camera.project(zx, 0.02f, zz, w, h)?.let { zp ->
            val rx = (zp.scale * wr).coerceIn(18f, w * 0.42f)
            val ry = rx * 0.44f
            val bedColor = if (zone.kind == NatureZoneKind.FOREST) {
                blendColor3D(baseGrassTint, Color(0xFF134D2A), 0.35f)
            } else {
                blendColor3D(baseGrassTint, accent, 0.14f)
            }
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        bedColor.copy(alpha = 0.72f),
                        bedColor.copy(alpha = 0.42f),
                        Color.Transparent
                    ),
                    center = Offset(zp.x, zp.y),
                    radius = rx * 1.15f
                ),
                topLeft = Offset(zp.x - rx * 1.15f, zp.y - ry * 1.15f),
                size = androidx.compose.ui.geometry.Size(rx * 2.30f, ry * 2.30f)
            )
            drawOval(
                color = bedColor.copy(alpha = 0.48f + skyWave * 0.18f),
                topLeft = Offset(zp.x - rx * 0.88f, zp.y - ry * 0.88f),
                size = androidx.compose.ui.geometry.Size(rx * 1.76f, ry * 1.76f),
                style = Stroke(width = 1.6f)
            )
        }
    }

    // 3D Glowing Pads under Magasin (Gold), Centre de Soins (Emerald), and 2 Enterable Houses (Warm Amber/Cyan)
    listOf(
        city.shopPos to Color(0xFFF4B942),
        city.healCenterPos to Color(0xFF3FD0A4)
    ).forEach { (padPos, padColor) ->
        val px = AdventureCamera3D.normToWorldX(padPos.first)
        val pz = AdventureCamera3D.normToWorldZ(padPos.second)
        camera.project(px, 0.03f, pz, w, h)?.let { proj ->
            val rx = (proj.scale * 0.85f).coerceIn(14f, 52f)
            val ry = rx * 0.44f
            drawOval(
                color = padColor.copy(alpha = 0.24f + skyWave * 0.16f),
                topLeft = Offset(proj.x - rx, proj.y - ry),
                size = androidx.compose.ui.geometry.Size(rx * 2f, ry * 2f)
            )
            drawOval(
                color = padColor.copy(alpha = 0.75f),
                topLeft = Offset(proj.x - rx, proj.y - ry),
                size = androidx.compose.ui.geometry.Size(rx * 2f, ry * 2f),
                style = Stroke(width = 2.2f)
            )
        }
    }
    listOf(-3.4f to 6.55f, 3.6f to -6.55f).forEach { (hx, hz) ->
        camera.project(hx, 0.03f, hz, w, h)?.let { proj ->
            val rx = (proj.scale * 0.56f).coerceIn(10f, 38f)
            val ry = rx * 0.44f
            val doorGlow = Color(0xFFFFB74D)
            drawOval(
                color = doorGlow.copy(alpha = 0.28f + skyWave * 0.20f),
                topLeft = Offset(proj.x - rx, proj.y - ry),
                size = androidx.compose.ui.geometry.Size(rx * 2f, ry * 2f)
            )
            drawOval(
                color = doorGlow.copy(alpha = 0.85f),
                topLeft = Offset(proj.x - rx, proj.y - ry),
                size = androidx.compose.ui.geometry.Size(rx * 2f, ry * 2f),
                style = Stroke(width = 2.0f)
            )
        }
    }

    // Central 3D Glowing Plaza Circle
    val plazaR = 2.6f
    val plazaPath = Path()
    var firstPlaza = true
    for (seg in 0..16) {
        val a = (seg / 16f) * 2f * PI.toFloat()
        val proj = camera.project(cos(a) * plazaR, 0.02f, sin(a) * plazaR, w, h)
        if (proj != null) {
            if (firstPlaza) {
                plazaPath.moveTo(proj.x, proj.y)
                firstPlaza = false
            } else {
                plazaPath.lineTo(proj.x, proj.y)
            }
        }
    }
    if (!firstPlaza) {
        plazaPath.close()
        drawPath(plazaPath, color = blendColor3D(roadColor, accent, skyWave * 0.25f).copy(alpha = 0.88f))
        drawPath(plazaPath, color = accent.copy(alpha = 0.50f + skyWave * 0.35f), style = Stroke(width = 2.6f))
    }

    // Target walk beacon on 3D ground
    val walkDist = kotlin.math.hypot(targetNormX - playerNormX, targetNormY - playerNormY)
    if (walkDist > 0.018f) {
        val tx = AdventureCamera3D.normToWorldX(targetNormX)
        val tz = AdventureCamera3D.normToWorldZ(targetNormY)
        camera.project(tx, 0.04f, tz, w, h)?.let { tp ->
            val pulse = 0.7f + 0.3f * sin((timeSec * 6f).toDouble()).toFloat()
            val rx = (tp.scale * 0.48f).coerceIn(10f, 38f) * pulse
            val ry = rx * 0.45f
            drawOval(
                color = accent.copy(alpha = 0.85f),
                topLeft = Offset(tp.x - rx, tp.y - ry),
                size = androidx.compose.ui.geometry.Size(rx * 2f, ry * 2f),
                style = Stroke(width = 2.6f)
            )
            drawCircle(color = Color.White, radius = (rx * 0.25f).coerceAtLeast(3f), center = Offset(tp.x, tp.y))
        }
    }

    // 3. Collect Depth-Sorted 3D Objects (Buildings, Monument, Trees/Props)
    val drawList = mutableListOf<Drawable3DPrimitive>()

    // 6 Extruded 3D City Houses with Pitched Roofs
    val buildings = listOf(
        BuildingSpec3D(-7.8f, 7.6f, 1.45f, 1.15f, 1.75f, 0.85f),
        BuildingSpec3D(-3.4f, 7.8f, 1.35f, 1.05f, 2.05f, 0.90f),
        BuildingSpec3D(3.5f, 7.8f, 1.45f, 1.10f, 1.85f, 0.85f),
        BuildingSpec3D(-7.8f, -7.6f, 1.40f, 1.15f, 1.70f, 0.80f),
        BuildingSpec3D(-3.3f, -7.8f, 1.35f, 1.05f, 1.95f, 0.85f),
        BuildingSpec3D(3.6f, -7.8f, 1.40f, 1.10f, 1.75f, 0.80f)
    )
    buildings.forEachIndexed { idx, b ->
        val centerProj = camera.project(b.wx, b.wallH * 0.5f, b.wz, w, h)
        if (centerProj != null) {
            val winGlow = 0.65f + 0.35f * sin((timeSec * 2.4f + idx * 1.1f).toDouble()).toFloat()
            drawList.add(
                Drawable3DPrimitive(depth = centerProj.depth) {
                    draw3DHouse(
                        camera = camera,
                        b = b,
                        wallColor = animGroundMid,
                        wallShade = groundDark,
                        roofColor = animRoof,
                        accent = accent.copy(alpha = winGlow)
                    )
                }
            )
        }
    }

    // Central 3D City Landmark Monument (Floating Crystal / Forge / Obelisk at Plaza Center)
    camera.project(0f, 1.0f, 0f, w, h)?.let { mp ->
        drawList.add(
            Drawable3DPrimitive(depth = mp.depth) {
                draw3DCenterMonument(camera = camera, city = city, accent = accent, timeSec = timeSec)
            }
        )
    }

    // Biome 3D Props around avenues
    val propSpots = listOf(
        -8.6f to 3.4f,
        8.6f to 3.4f,
        -8.6f to -3.4f,
        8.6f to -3.4f,
        -4.2f to 3.2f,
        4.2f to -3.2f
    )
    propSpots.forEachIndexed { idx, (px, pz) ->
        camera.project(px, 0.8f, pz, w, h)?.let { pp ->
            drawList.add(
                Drawable3DPrimitive(depth = pp.depth) {
                    draw3DBiomeProp(
                        camera = camera,
                        cityId = city.cityId,
                        wx = px,
                        wz = pz,
                        accent = accent,
                        timeSec = timeSec,
                        seed = idx
                    )
                }
            )
        }
    }

    // 3D Swaying Tall Grass Tufts & Forest Trees inside Nature Zones (Herbes & Forêts)
    city.natureZones.forEachIndexed { zIdx, zone ->
        val zx = AdventureCamera3D.normToWorldX(zone.normX)
        val zz = AdventureCamera3D.normToWorldZ(zone.normY)
        val tuftOffsets = listOf(
            -1.05f to -0.55f,
            0.95f to -0.65f,
            -0.85f to 0.75f,
            1.05f to 0.65f,
            0.05f to -0.95f,
            -0.15f to 0.90f,
            0.48f to 0.15f,
            -0.55f to -0.05f
        )
        tuftOffsets.forEachIndexed { tIdx, (ox, oz) ->
            val gx = zx + ox
            val gz = zz + oz
            camera.project(gx, 0.25f, gz, w, h)?.let { gp ->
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
                -1.30f to 1.05f,
                1.25f to 0.95f,
                -1.20f to -1.00f,
                1.20f to -0.95f
            )
            treeOffsets.forEachIndexed { trIdx, (ox, oz) ->
                val tx = zx + ox
                val tz = zz + oz
                camera.project(tx, 0.85f, tz, w, h)?.let { tp ->
                    drawList.add(
                        Drawable3DPrimitive(depth = tp.depth) {
                            draw3DForestTree(
                                camera = camera,
                                cityId = city.cityId,
                                accent = accent,
                                wx = tx,
                                wz = tz,
                                timeSec = timeSec,
                                seed = zIdx * 23 + trIdx
                            )
                        }
                    )
                }
            }
        }
    }

    // Sort back-to-front (largest camera depth drawn first)
    drawList.sortByDescending { it.depth }
    drawList.forEach { it.draw(this) }

    // 4. Floating 3D Animated City Light Sparks
    for (pIdx in 0 until 14) {
        val phase = (timeSec * 0.32f + pIdx * 0.17f) % 1f
        val px = (((pIdx * 37) % 16) - 8).toFloat() + sin((timeSec + pIdx).toDouble()).toFloat() * 0.8f
        val pz = (((pIdx * 53) % 16) - 8).toFloat() + cos((timeSec + pIdx).toDouble()).toFloat() * 0.8f
        val py = phase * 3.8f
        camera.project(px, py, pz, w, h)?.let { sp ->
            val alpha = sin(phase * PI).toFloat().coerceIn(0f, 1f) * 0.75f
            val rad = (sp.scale * 0.09f).coerceIn(2.5f, 9f)
            drawCircle(
                color = if (pIdx % 2 == 0) accent.copy(alpha = alpha) else Color.White.copy(alpha = alpha * 0.85f),
                radius = rad,
                center = Offset(sp.x, sp.y)
            )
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

private fun DrawScope.draw3DHouse(
    camera: AdventureCamera3D,
    b: BuildingSpec3D,
    wallColor: Color,
    wallShade: Color,
    roofColor: Color,
    accent: Color
) {
    val w = size.width
    val h = size.height
    val x0 = b.wx - b.halfW
    val x1 = b.wx + b.halfW
    val z0 = b.wz - b.halfD
    val z1 = b.wz + b.halfD
    val wy = b.wallH
    val ry = b.wallH + b.roofH

    // Ground drop shadow
    camera.drawProjectedQuad(
        scope = this,
        p0 = Vec3(x0 + 0.35f, 0.01f, z0 - 0.35f),
        p1 = Vec3(x1 + 0.35f, 0.01f, z0 - 0.35f),
        p2 = Vec3(x1 + 0.35f, 0.01f, z1 - 0.35f),
        p3 = Vec3(x0 + 0.35f, 0.01f, z1 - 0.35f),
        fillColor = Color.Black.copy(alpha = 0.34f)
    )

    val bl = camera.project(x0, 0f, z0, w, h) ?: return
    val br = camera.project(x1, 0f, z0, w, h) ?: return
    val fl = camera.project(x0, 0f, z1, w, h) ?: return
    val fr = camera.project(x1, 0f, z1, w, h) ?: return

    val tbl = camera.project(x0, wy, z0, w, h) ?: return
    val tbr = camera.project(x1, wy, z0, w, h) ?: return
    val tfl = camera.project(x0, wy, z1, w, h) ?: return
    val tfr = camera.project(x1, wy, z1, w, h) ?: return

    val ridgeL = camera.project(x0 - 0.1f, ry, b.wz, w, h) ?: return
    val ridgeR = camera.project(x1 + 0.1f, ry, b.wz, w, h) ?: return

    data class Face3D(val depth: Float, val draw: DrawScope.() -> Unit)
    val faces = mutableListOf<Face3D>()

    // South wall (z0)
    if (camera.camZ < z0) {
        val d = (bl.depth + br.depth + tbl.depth + tbr.depth) * 0.25f
        faces.add(Face3D(d) {
            val p = Path().apply {
                moveTo(bl.x, bl.y); lineTo(br.x, br.y); lineTo(tbr.x, tbr.y); lineTo(tbl.x, tbl.y); close()
            }
            drawPath(p, color = wallColor)
            drawPath(p, color = accent.copy(alpha = 0.35f), style = Stroke(width = 1.6f))
            // Arched door & glowing windows projected in 3D
            camera.drawProjectedQuad(
                this,
                Vec3(b.wx - 0.28f, 0f, z0 - 0.02f),
                Vec3(b.wx + 0.28f, 0f, z0 - 0.02f),
                Vec3(b.wx + 0.28f, wy * 0.56f, z0 - 0.02f),
                Vec3(b.wx - 0.28f, wy * 0.56f, z0 - 0.02f),
                Color(0xFF28180F)
            )
            camera.drawProjectedQuad(
                this,
                Vec3(x0 + 0.30f, wy * 0.45f, z0 - 0.02f),
                Vec3(x0 + 0.65f, wy * 0.45f, z0 - 0.02f),
                Vec3(x0 + 0.65f, wy * 0.78f, z0 - 0.02f),
                Vec3(x0 + 0.30f, wy * 0.78f, z0 - 0.02f),
                accent.copy(alpha = 0.85f)
            )
            camera.drawProjectedQuad(
                this,
                Vec3(x1 - 0.65f, wy * 0.45f, z0 - 0.02f),
                Vec3(x1 - 0.30f, wy * 0.45f, z0 - 0.02f),
                Vec3(x1 - 0.30f, wy * 0.78f, z0 - 0.02f),
                Vec3(x1 - 0.65f, wy * 0.78f, z0 - 0.02f),
                accent.copy(alpha = 0.85f)
            )
        })
    }
    // North wall (z1)
    if (camera.camZ > z1) {
        val d = (fl.depth + fr.depth + tfl.depth + tfr.depth) * 0.25f
        faces.add(Face3D(d) {
            val p = Path().apply {
                moveTo(fl.x, fl.y); lineTo(fr.x, fr.y); lineTo(tfr.x, tfr.y); lineTo(tfl.x, tfl.y); close()
            }
            drawPath(p, color = wallColor)
            drawPath(p, color = accent.copy(alpha = 0.35f), style = Stroke(width = 1.6f))
            camera.drawProjectedQuad(
                this,
                Vec3(b.wx - 0.28f, 0f, z1 + 0.02f),
                Vec3(b.wx + 0.28f, 0f, z1 + 0.02f),
                Vec3(b.wx + 0.28f, wy * 0.56f, z1 + 0.02f),
                Vec3(b.wx - 0.28f, wy * 0.56f, z1 + 0.02f),
                Color(0xFF28180F)
            )
        })
    }
    // West gable wall (x0)
    if (camera.camX < x0) {
        val d = (bl.depth + fl.depth + tbl.depth + tfl.depth) * 0.25f
        faces.add(Face3D(d) {
            val p = Path().apply {
                moveTo(bl.x, bl.y); lineTo(fl.x, fl.y); lineTo(tfl.x, tfl.y); lineTo(ridgeL.x, ridgeL.y); lineTo(tbl.x, tbl.y); close()
            }
            drawPath(p, color = wallShade)
            drawPath(p, color = accent.copy(alpha = 0.3f), style = Stroke(width = 1.5f))
        })
    }
    // East gable wall (x1)
    if (camera.camX > x1) {
        val d = (br.depth + fr.depth + tbr.depth + tfr.depth) * 0.25f
        faces.add(Face3D(d) {
            val p = Path().apply {
                moveTo(br.x, br.y); lineTo(fr.x, fr.y); lineTo(tfr.x, tfr.y); lineTo(ridgeR.x, ridgeR.y); lineTo(tbr.x, tbr.y); close()
            }
            drawPath(p, color = wallShade)
            drawPath(p, color = accent.copy(alpha = 0.3f), style = Stroke(width = 1.5f))
        })
    }

    // Sloped 3D roof faces
    val southRoofDepth = (tbl.depth + tbr.depth + ridgeL.depth + ridgeR.depth) * 0.25f - 0.05f
    faces.add(Face3D(southRoofDepth) {
        val p = Path().apply {
            moveTo(tbl.x, tbl.y); lineTo(tbr.x, tbr.y); lineTo(ridgeR.x, ridgeR.y); lineTo(ridgeL.x, ridgeL.y); close()
        }
        drawPath(p, color = roofColor)
        drawPath(p, color = accent.copy(alpha = 0.55f), style = Stroke(width = 1.8f))
    })
    val northRoofDepth = (tfl.depth + tfr.depth + ridgeL.depth + ridgeR.depth) * 0.25f - 0.05f
    faces.add(Face3D(northRoofDepth) {
        val p = Path().apply {
            moveTo(tfl.x, tfl.y); lineTo(tfr.x, tfr.y); lineTo(ridgeR.x, ridgeR.y); lineTo(ridgeL.x, ridgeL.y); close()
        }
        drawPath(p, color = roofColor.copy(alpha = 0.88f))
        drawPath(p, color = accent.copy(alpha = 0.50f), style = Stroke(width = 1.8f))
    })

    faces.sortByDescending { it.depth }
    faces.forEach { it.draw(this) }
}

private fun DrawScope.draw3DCenterMonument(
    camera: AdventureCamera3D,
    city: AdventureCitySpec,
    accent: Color,
    timeSec: Float
) {
    val w = size.width
    val h = size.height

    // 3D Stone Octagonal/Square Pedestal
    val base = 0.85f
    val pedH = 0.65f
    val b0 = camera.project(-base, 0f, -base, w, h) ?: return
    val b1 = camera.project(base, 0f, -base, w, h) ?: return
    val b2 = camera.project(base, 0f, base, w, h) ?: return
    val b3 = camera.project(-base, 0f, base, w, h) ?: return
    val t0 = camera.project(-base * 0.72f, pedH, -base * 0.72f, w, h) ?: return
    val t1 = camera.project(base * 0.72f, pedH, -base * 0.72f, w, h) ?: return
    val t2 = camera.project(base * 0.72f, pedH, base * 0.72f, w, h) ?: return
    val t3 = camera.project(-base * 0.72f, pedH, base * 0.72f, w, h) ?: return

    val stoneLight = Color(0xFF394156)
    val stoneDark = Color(0xFF232836)
    if (camera.camZ < 0f) {
        drawPath(Path().apply { moveTo(b0.x, b0.y); lineTo(b1.x, b1.y); lineTo(t1.x, t1.y); lineTo(t0.x, t0.y); close() }, stoneLight)
    } else {
        drawPath(Path().apply { moveTo(b3.x, b3.y); lineTo(b2.x, b2.y); lineTo(t2.x, t2.y); lineTo(t3.x, t3.y); close() }, stoneLight)
    }
    if (camera.camX < 0f) {
        drawPath(Path().apply { moveTo(b0.x, b0.y); lineTo(b3.x, b3.y); lineTo(t3.x, t3.y); lineTo(t0.x, t0.y); close() }, stoneDark)
    } else {
        drawPath(Path().apply { moveTo(b1.x, b1.y); lineTo(b2.x, b2.y); lineTo(t2.x, t2.y); lineTo(t1.x, t1.y); close() }, stoneDark)
    }
    drawPath(Path().apply { moveTo(t0.x, t0.y); lineTo(t1.x, t1.y); lineTo(t2.x, t2.y); lineTo(t3.x, t3.y); close() }, accent.copy(alpha = 0.42f))

    // Levitating 3D Rotating Crystal Spire
    val bob = sin((timeSec * 2.4f).toDouble()).toFloat() * 0.16f
    val rot = timeSec * 1.1f
    val cTop = camera.project(0f, 2.35f + bob, 0f, w, h) ?: return
    val cBot = camera.project(0f, 1.05f + bob, 0f, w, h) ?: return
    val r = 0.44f
    val ringPts = (0..3).mapNotNull { i ->
        val a = rot + i * (PI.toFloat() * 0.5f)
        camera.project(cos(a) * r, 1.70f + bob, sin(a) * r, w, h)
    }
    if (ringPts.size == 4) {
        for (i in 0..3) {
            val pA = ringPts[i]
            val pB = ringPts[(i + 1) % 4]
            val shade = if (i % 2 == 0) accent.copy(alpha = 0.90f) else accent.copy(alpha = 0.62f)
            drawPath(Path().apply { moveTo(cTop.x, cTop.y); lineTo(pA.x, pA.y); lineTo(pB.x, pB.y); close() }, shade)
            drawPath(Path().apply { moveTo(cBot.x, cBot.y); lineTo(pA.x, pA.y); lineTo(pB.x, pB.y); close() }, shade.copy(alpha = 0.72f))
        }
    }
    val glowRadius = (cTop.scale * 0.9f).coerceIn(18f, 68f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.75f), accent.copy(alpha = 0.30f), Color.Transparent),
            center = Offset(cTop.x, (cTop.y + cBot.y) * 0.5f),
            radius = glowRadius
        ),
        radius = glowRadius,
        center = Offset(cTop.x, (cTop.y + cBot.y) * 0.5f)
    )
}

private fun DrawScope.draw3DBiomeProp(
    camera: AdventureCamera3D,
    cityId: CityId,
    wx: Float,
    wz: Float,
    accent: Color,
    timeSec: Float,
    seed: Int
) {
    val w = size.width
    val h = size.height
    val base = camera.project(wx, 0f, wz, w, h) ?: return
    val top = camera.project(wx, 1.55f, wz, w, h) ?: return
    val r = (base.scale * 0.42f).coerceIn(8f, 34f)

    // Shadow on 3D floor
    drawOval(
        color = Color.Black.copy(alpha = 0.35f),
        topLeft = Offset(base.x - r, base.y - r * 0.42f),
        size = androidx.compose.ui.geometry.Size(r * 2f, r * 0.84f)
    )

    when (cityId) {
        CityId.SYLVALIS, CityId.SOLARA, CityId.VERDANCIA -> {
            // 3D Tree Trunk + Stacked Canopy
            drawLine(
                color = Color(0xFF5D3A22),
                start = Offset(base.x, base.y),
                end = Offset(top.x, top.y + r * 0.5f),
                strokeWidth = (r * 0.36f).coerceAtLeast(3f)
            )
            val leafMain = when (cityId) {
                CityId.VERDANCIA -> Color(0xFF1DB954)
                CityId.SYLVALIS -> Color(0xFF28965A)
                else -> Color(0xFF3E8E5A)
            }
            val leafLight = when (cityId) {
                CityId.VERDANCIA -> Color(0xFF70FF9C)
                CityId.SYLVALIS -> Color(0xFF52D17C)
                else -> Color(0xFF6BBF73)
            }
            drawCircle(color = leafMain, radius = r * 0.95f, center = Offset(top.x, top.y + r * 0.25f))
            drawCircle(color = leafLight, radius = r * 0.70f, center = Offset(top.x - r * 0.14f, top.y - r * 0.22f))
        }
        CityId.CRYOVALE, CityId.CORALLIA, CityId.ZEPHYRIA -> {
            // 3D Faceted Ice / Coral / Sky Crystal Spire
            val icePath = Path().apply {
                moveTo(top.x, top.y - r * 0.5f)
                lineTo(base.x + r * 0.62f, base.y)
                lineTo(base.x - r * 0.62f, base.y)
                close()
            }
            val spireColor = when (cityId) {
                CityId.CORALLIA -> Color(0xFF00F5D4).copy(alpha = 0.85f)
                CityId.ZEPHYRIA -> Color(0xFF9BE7FF).copy(alpha = 0.85f)
                else -> Color(0xFF6CE2FF).copy(alpha = 0.85f)
            }
            drawPath(icePath, color = spireColor)
            drawPath(icePath, color = Color.White.copy(alpha = 0.7f), style = Stroke(width = 1.6f))
        }
        CityId.PYROFORGE, CityId.FOUDREMONT, CityId.OBSIDIANA -> {
            // 3D Magma / Storm Brazier Pillar
            drawLine(color = Color(0xFF3C2020), start = Offset(base.x, base.y), end = Offset(top.x, top.y), strokeWidth = r * 0.45f)
            val pulse = 0.75f + 0.25f * sin((timeSec * 5f + seed).toDouble()).toFloat()
            val flameOuter = when (cityId) {
                CityId.FOUDREMONT -> Color(0xFFFFD93D)
                CityId.OBSIDIANA -> Color(0xFFFF5D8F)
                else -> Color(0xFFFF4500)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, accent, flameOuter, Color.Transparent),
                    center = Offset(top.x, top.y),
                    radius = r * 0.9f * pulse
                ),
                radius = r * 0.9f * pulse,
                center = Offset(top.x, top.y)
            )
        }
        CityId.AURELIA, CityId.ELYSIA -> {
            // 3D Golden Obelisk / Solar Pyramid Pillar
            val obeliskPath = Path().apply {
                moveTo(top.x, top.y - r * 0.6f)
                lineTo(base.x + r * 0.58f, base.y)
                lineTo(base.x - r * 0.58f, base.y)
                close()
            }
            drawPath(obeliskPath, color = accent.copy(alpha = 0.88f))
            drawPath(obeliskPath, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 1.8f))
        }
        else -> {
            // 3D Glowing Lantern / Arcane Monolith (Thalassia, Umbrahal, Apexia, Chronopolis)
            drawLine(color = Color(0xFF2D3548), start = Offset(base.x, base.y), end = Offset(top.x, top.y), strokeWidth = r * 0.30f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, accent.copy(alpha = 0.75f), Color.Transparent),
                    center = Offset(top.x, top.y),
                    radius = r * 0.78f
                ),
                radius = r * 0.78f,
                center = Offset(top.x, top.y)
            )
        }
    }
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
    val top = camera.project(wx, 0.62f, wz, w, h) ?: return
    val bladeH = kotlin.math.abs(base.y - top.y).coerceIn(8f, 36f)
    val spanW = (base.scale * 0.28f).coerceIn(6f, 24f)
    val sway = sin((timeSec * 3.1f + seed * 0.75f).toDouble()).toFloat() * (spanW * 0.35f)

    val darkBlade = blendColor3D(baseTint, Color(0xFF0E331A), 0.35f)
    val lightBlade = blendColor3D(baseTint, Color(0xFF8CFF7A), 0.38f)
    val tipBlade = blendColor3D(lightBlade, accent, 0.22f)

    listOf(
        Triple(-0.65f, 0.85f, darkBlade),
        Triple(0.0f, 1.08f, lightBlade),
        Triple(0.65f, 0.90f, tipBlade)
    ).forEach { (xOff, hMul, col) ->
        val bx = base.x + xOff * spanW * 0.48f
        val by = base.y
        val tipX = bx + xOff * spanW * 0.36f + sway
        val tipY = by - bladeH * hMul
        val bladePath = Path().apply {
            moveTo(bx - spanW * 0.14f, by)
            lineTo(tipX, tipY)
            lineTo(bx + spanW * 0.14f, by)
            close()
        }
        drawPath(bladePath, color = col.copy(alpha = 0.92f))
    }
}

private fun DrawScope.draw3DForestTree(
    camera: AdventureCamera3D,
    cityId: CityId,
    accent: Color,
    wx: Float,
    wz: Float,
    timeSec: Float,
    seed: Int
) {
    val w = size.width
    val h = size.height
    val base = camera.project(wx, 0f, wz, w, h) ?: return
    val top = camera.project(wx, 1.85f, wz, w, h) ?: return
    val r = (base.scale * 0.48f).coerceIn(10f, 38f)
    val sway = sin((timeSec * 2.1f + seed * 0.9f).toDouble()).toFloat() * (r * 0.10f)

    // Tree ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.34f),
        topLeft = Offset(base.x - r * 0.95f, base.y - r * 0.38f),
        size = androidx.compose.ui.geometry.Size(r * 1.9f, r * 0.76f)
    )

    // 3D Trunk
    val trunkColor = when (cityId) {
        CityId.CRYOVALE -> Color(0xFF4E5E73)
        CityId.PYROFORGE, CityId.OBSIDIANA -> Color(0xFF3E2420)
        CityId.UMBRAHAL, CityId.APEXIA, CityId.CHRONOPOLIS -> Color(0xFF342748)
        else -> Color(0xFF5D3A22)
    }
    drawLine(
        color = trunkColor,
        start = Offset(base.x, base.y),
        end = Offset(top.x + sway * 0.4f, top.y + r * 0.45f),
        strokeWidth = (r * 0.32f).coerceAtLeast(3.2f)
    )

    val (canopyDeep, canopyLight) = when (cityId) {
        CityId.CRYOVALE -> Color(0xFF1E7E8C) to Color(0xFF7BE8FF)
        CityId.PYROFORGE, CityId.OBSIDIANA -> Color(0xFF5C4E26) to Color(0xFFFF8E3C)
        CityId.UMBRAHAL, CityId.APEXIA, CityId.CHRONOPOLIS -> Color(0xFF285F6B) to accent
        CityId.THALASSIA, CityId.CORALLIA -> Color(0xFF117A65) to Color(0xFF48E5C2)
        CityId.AURELIA, CityId.SOLARA -> Color(0xFF2D7D3E) to Color(0xFF8BE053)
        else -> Color(0xFF1F7A3E) to Color(0xFF63E686)
    }

    drawCircle(color = canopyDeep, radius = r * 0.96f, center = Offset(top.x + sway, top.y + r * 0.20f))
    drawCircle(color = canopyLight, radius = r * 0.68f, center = Offset(top.x - r * 0.14f + sway, top.y - r * 0.24f))
}
