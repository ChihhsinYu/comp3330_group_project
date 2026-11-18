package com.example.myapplication.util

import android.content.Context
import com.example.myapplication.R
import com.example.myapplication.data.local.ObstacleEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// Your own lightweight lat/lng type — no external library
data class GeoPoint(val latitude: Double, val longitude: Double)

class RoutingEngine {

    private val OBSTACLE_AVOIDANCE_RADIUS_METERS = 15.0

    /**
     * Haversine distance between two lat/lng points, in meters.
     * Replaces osmdroid's GeoPoint.distanceToAsDouble and Google's SphericalUtil.
     */
    private fun distanceMeters(a: GeoPoint, b: GeoPoint): Double {
        val earthRadius = 6_371_000.0 // meters
        val lat1 = Math.toRadians(a.latitude)
        val lat2 = Math.toRadians(b.latitude)
        val dLat = Math.toRadians(b.latitude - a.latitude)
        val dLng = Math.toRadians(b.longitude - a.longitude)

        val h = sin(dLat / 2) * sin(dLat / 2) +
                cos(lat1) * cos(lat2) * sin(dLng / 2) * sin(dLng / 2)
        return 2 * earthRadius * atan2(sqrt(h), sqrt(1 - h))
    }

    /**
     * Filters a raw route to remove points within the obstacle avoidance radius.
     */
    suspend fun calculateStepFreeRoute(
        origin: GeoPoint,
        destination: GeoPoint,
        rawRoutePoints: List<GeoPoint>,
        obstacles: List<ObstacleEntity>
    ): List<GeoPoint> = withContext(Dispatchers.Default) {
        val safeRoute = mutableListOf<GeoPoint>()
        for (point in rawRoutePoints) {
            val intersectsObstacle = obstacles.any { obstacle ->
                val obstacleGeo = GeoPoint(obstacle.latitude, obstacle.longitude)
                distanceMeters(point, obstacleGeo) < OBSTACLE_AVOIDANCE_RADIUS_METERS
            }
            if (!intersectsObstacle) safeRoute.add(point)
        }
        if (safeRoute.isEmpty() && rawRoutePoints.isNotEmpty()) {
            safeRoute.addAll(rawRoutePoints)
        }
        safeRoute
    }

    /**
     * Generates turn-by-turn step instructions from a route polyline.
     */
    suspend fun generateTurnByTurnSteps(
        context: Context,
        routePoints: List<GeoPoint>
    ): List<RouteStep> = withContext(Dispatchers.Default) {
        if (routePoints.size < 2) return@withContext emptyList()

        val steps = mutableListOf<RouteStep>()

        val firstDistance = distanceMeters(routePoints[0], routePoints[1])
        steps.add(
            RouteStep(
                instruction = context.getString(R.string.nav_head_towards),
                location = routePoints.first(),
                distanceMeters = firstDistance
            )
        )

        for (i in 1 until routePoints.size - 1) {
            val current = routePoints[i]
            val next = routePoints[i + 1]
            val distance = distanceMeters(current, next)
            val proceedText = context.getString(R.string.nav_proceed_for, distance.toInt())
            val turnText = context.getString(R.string.nav_continue_straight)
            steps.add(
                RouteStep(
                    instruction = "$turnText $proceedText",
                    location = current,
                    distanceMeters = distance
                )
            )
        }

        steps.add(
            RouteStep(
                instruction = context.getString(R.string.nav_arrived),
                location = routePoints.last(),
                distanceMeters = 0.0
            )
        )
        steps
    }

    fun shouldTriggerReroute(
        currentLocation: GeoPoint,
        activeRoute: List<GeoPoint>,
        nearbyObstacles: List<ObstacleEntity>
    ): Boolean {
        val isOffRoute = activeRoute.none { point ->
            distanceMeters(currentLocation, point) < 20.0
        }
        val obstacleAhead = nearbyObstacles.any { obstacle ->
            val obstacleGeo = GeoPoint(obstacle.latitude, obstacle.longitude)
            activeRoute.any { routePoint ->
                distanceMeters(routePoint, obstacleGeo) < OBSTACLE_AVOIDANCE_RADIUS_METERS
            }
        }
        return isOffRoute || obstacleAhead
    }
}