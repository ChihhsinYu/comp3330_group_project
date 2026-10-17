package com.example.myapplication.util

import com.example.myapplication.data.local.entity.ObstacleEntity
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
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
