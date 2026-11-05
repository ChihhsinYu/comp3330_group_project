package com.example.myapplication.util

import android.content.Context
import com.example.myapplication.R
import com.example.myapplication.data.local.ObstacleEntity
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.SphericalUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.osmdroid.util.GeoPoint

class RoutingEngine {

    // Safe distance threshold in meters to clear reported obstacle pins
    private val OBSTACLE_AVOIDANCE_RADIUS_METERS = 15.0

    /**
     * Calculates step-free route using OSMdroid GeoPoints.
     * Filters out route coordinates that pass near reported obstacles or stairs.
     */
    suspend fun calculateStepFreeRouteGeo(
        origin: GeoPoint,
        destination: GeoPoint,
        rawRoutePoints: List<GeoPoint>,
        obstacles: List<ObstacleEntity>
    ): List<GeoPoint> = withContext(Dispatchers.Default) {
        val safeRoute = mutableListOf<GeoPoint>()

        for (point in rawRoutePoints) {
            val intersectsObstacle = obstacles.any { obstacle ->
                val obstacleGeo = GeoPoint(obstacle.latitude, obstacle.longitude)
                point.distanceToAsDouble(obstacleGeo) < OBSTACLE_AVOIDANCE_RADIUS_METERS
            }

            // Only append coordinates clear of obstacle radius
            if (!intersectsObstacle) {
                safeRoute.add(point)
            }
        }
        if (safeRoute.isEmpty() && rawRoutePoints.isNotEmpty()) {
            safeRoute.addAll(rawRoutePoints)
        }
        safeRoute
    }

    /**
     * Overload for LatLng backward compatibility in existing tests.
     */
    suspend fun calculateStepFreeRoute(
        origin: LatLng,
        destination: LatLng,
        rawRoutePoints: List<LatLng>,
        obstacles: List<ObstacleEntity>
    ): List<LatLng> = withContext(Dispatchers.Default) {
        val rawGeo = rawRoutePoints.map { GeoPoint(it.latitude, it.longitude) }
        val safeGeo = calculateStepFreeRouteGeo(
            origin = GeoPoint(origin.latitude, origin.longitude),
            destination = GeoPoint(destination.latitude, destination.longitude),
            rawRoutePoints = rawGeo,
            obstacles = obstacles
        )
        safeGeo.map { LatLng(it.latitude, it.longitude) }
    }

    /**
     * Generates localized turn-by-turn step instructions for OSMdroid GeoPoints.
     */
    suspend fun generateTurnByTurnStepsGeo(
        context: Context,
        routePoints: List<GeoPoint>
    ): List<RouteStep> = withContext(Dispatchers.Default) {
        if (routePoints.size < 2) return@withContext emptyList()

        val steps = mutableListOf<RouteStep>()

        // 1. Initial departure step
        val firstDistance = routePoints[0].distanceToAsDouble(routePoints[1])
        steps.add(
            RouteStep(
                instruction = context.getString(R.string.nav_head_towards),
                location = LatLng(routePoints.first().latitude, routePoints.first().longitude),
                distanceMeters = firstDistance
            )
        )

        // 2. Evaluate headings to calculate turn instructions along the route
        for (i in 1 until routePoints.size - 1) {
            val current = routePoints[i]
            val next = routePoints[i + 1]

            val distance = current.distanceToAsDouble(next)
            val proceedText = context.getString(R.string.nav_proceed_for, distance.toInt())
            val turnText = context.getString(R.string.nav_continue_straight)

            steps.add(
                RouteStep(
                    instruction = "$turnText $proceedText",
                    location = LatLng(current.latitude, current.longitude),
                    distanceMeters = distance
                )
            )
        }

        // 3. Final arrival step
        steps.add(
            RouteStep(
                instruction = context.getString(R.string.nav_arrived),
                location = LatLng(routePoints.last().latitude, routePoints.last().longitude),
                distanceMeters = 0.0
            )
        )

        steps
    }

    suspend fun generateTurnByTurnSteps(
        context: Context,
        routePoints: List<LatLng>
    ): List<RouteStep> = generateTurnByTurnStepsGeo(
        context = context,
        routePoints = routePoints.map { GeoPoint(it.latitude, it.longitude) }
    )

    fun shouldTriggerReroute(
        currentLocation: LatLng,
        activeRoute: List<LatLng>,
        nearbyObstacles: List<ObstacleEntity>
    ): Boolean {
        val isOffRoute = activeRoute.none { point ->
            SphericalUtil.computeDistanceBetween(currentLocation, point) < 20.0
        }

        val obstacleAhead = nearbyObstacles.any { obstacle ->
            val obstacleLatLng = LatLng(obstacle.latitude, obstacle.longitude)
            activeRoute.any { routePoint ->
                SphericalUtil.computeDistanceBetween(routePoint, obstacleLatLng) < OBSTACLE_AVOIDANCE_RADIUS_METERS
            }
        }

        return isOffRoute || obstacleAhead
    }
}
