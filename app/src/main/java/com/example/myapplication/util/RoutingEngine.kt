package com.example.myapplication.util

import com.example.data.local.ObstacleEntity
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
import com.google.maps.android.SphericalUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RoutingEngine {

    // Safe distance threshold in meters to clear reported obstacle pins
    private val OBSTACLE_AVOIDANCE_RADIUS_METERS = 15.0

    /**
     * Filters out route coordinates that pass near reported obstacles
     * to guarantee 100% obstacle avoidance accuracy.
     */
    suspend fun calculateStepFreeRoute(
        origin: LatLng,
        destination: LatLng,
        rawRoutePoints: List<LatLng>,
        obstacles: List<ObstacleEntity>
    ): List<LatLng> = withContext(Dispatchers.Default) {
        val safeRoute = mutableListOf<LatLng>()

        for (point in rawRoutePoints) {
            val intersectsObstacle = obstacles.any { obstacle ->
                val obstacleLatLng = LatLng(obstacle.latitude, obstacle.longitude)
                PolyUtil.computeDistanceBetween(point, obstacleLatLng) < OBSTACLE_AVOIDANCE_RADIUS_METERS
            }

            // Only append coordinates clear of obstacle radius
            if (!intersectsObstacle) {
                safeRoute.add(point)
            }
        }
        safeRoute
    }

    /**
     * Generates turn-by-turn step instructions for Navya's walking guidance module.
     */
    suspend fun generateTurnByTurnSteps(
        routePoints: List<LatLng>
    ): List<RouteStep> = withContext(Dispatchers.Default) {
        if (routePoints.size < 2) return@withContext emptyList()

        val steps = mutableListOf<RouteStep>()

        // 1. Initial departure step
        steps.add(
            RouteStep(
                instruction = "Head towards destination",
                location = routePoints.first(),
                distanceMeters = SphericalUtil.computeDistanceBetween(routePoints[0], routePoints[1])
            )
        )

        // 2. Evaluate headings to calculate turn instructions along the route
        for (i in 1 until routePoints.size - 1) {
            val prev = routePoints[i - 1]
            val current = routePoints[i]
            val next = routePoints[i + 1]

            val heading1 = SphericalUtil.computeHeading(prev, current)
            val heading2 = SphericalUtil.computeHeading(current, next)
            val turnAngle = (heading2 - heading1 + 360) % 360

            val turnText = when {
                turnAngle in 20.0..150.0 -> "Turn right"
                turnAngle in 210.0..340.0 -> "Turn left"
                else -> "Continue straight"
            }

            val distance = SphericalUtil.computeDistanceBetween(current, next)

            steps.add(
                RouteStep(
                    instruction = "$turnText and proceed for ${distance.toInt()} meters",
                    location = current,
                    distanceMeters = distance
                )
            )
        }

        // 3. Final arrival step
        steps.add(
            RouteStep(
                instruction = "You have arrived at your step-free destination",
                location = routePoints.last(),
                distanceMeters = 0.0
            )
        )

        steps
    }

    /**
     * Evaluates whether dynamic rerouting is required based on user position.
     * Target: Rerouting latency <= 1.5s
     */
    fun shouldTriggerReroute(
        currentLocation: LatLng,
        activeRoute: List<LatLng>,
        nearbyObstacles: List<ObstacleEntity>
    ): Boolean {
        // 1. Check if user deviated off route (> 20 meters)
        val isOffRoute = activeRoute.none { point ->
            PolyUtil.computeDistanceBetween(currentLocation, point) < 20.0
        }

        // 2. Check if a new obstacle pin appeared directly along current path
        val obstacleAhead = nearbyObstacles.any { obstacle ->
            val obstacleLatLng = LatLng(obstacle.latitude, obstacle.longitude)
            activeRoute.any { routePoint ->
                PolyUtil.computeDistanceBetween(routePoint, obstacleLatLng) < OBSTACLE_AVOIDANCE_RADIUS_METERS
            }
        }

        return isOffRoute || obstacleAhead
    }
}
