package com.example.myapplication

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.myapplication.data.local.ObstacleEntity
import com.example.myapplication.util.RoutingEngine
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RoutingEngineTest {

    private val routingEngine = RoutingEngine()
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun calculateStepFreeRoute_filtersOutPointsNearObstacles() = runBlocking {
        val origin = LatLng(22.2819, 114.1581)
        val pointNearObstacle = LatLng(22.2820, 114.1582) // ~15m away
        val safePoint = LatLng(22.2850, 114.1600)
        val destination = LatLng(22.2900, 114.1650)

        val rawRoute = listOf(origin, pointNearObstacle, safePoint, destination)
        val obstacles = listOf(
            ObstacleEntity(
                id = "obs1",
                type = "Stairs",
                description = "Stairs without ramp",
                latitude = 22.2820,
                longitude = 114.1582,
                floor = 0,
                imageUrl = null,
                timestamp = System.currentTimeMillis(),
                isUploaded = true
            )
        )

        val result = routingEngine.calculateStepFreeRoute(
            origin = origin,
            destination = destination,
            rawRoutePoints = rawRoute,
            obstacles = obstacles
        )

        assertFalse("Point near obstacle must be filtered out", result.contains(pointNearObstacle))
        assertTrue("Safe point must remain in route", result.contains(safePoint))
    }

    @Test
    fun generateTurnByTurnSteps_returnsExpectedSteps() = runBlocking {
        val points = listOf(
            LatLng(22.2819, 114.1581),
            LatLng(22.2825, 114.1585),
            LatLng(22.2830, 114.1590)
        )

        val steps = routingEngine.generateTurnByTurnSteps(context, points)
        assertTrue("Steps list must not be empty", steps.isNotEmpty())
        assertEquals("Head towards destination", steps.first().instruction)
        assertTrue("Final step must indicate arrival", steps.last().instruction.contains("arrived"))
    }

    @Test
    fun shouldTriggerReroute_detectsDeviatedUserLocation() {
        val currentLocation = LatLng(22.3000, 114.2000) // Far off route
        val route = listOf(LatLng(22.2819, 114.1581), LatLng(22.2825, 114.1585))

        val shouldReroute = routingEngine.shouldTriggerReroute(
            currentLocation = currentLocation,
            activeRoute = route,
            nearbyObstacles = emptyList()
        )

        assertTrue("Should trigger reroute when user is off-route", shouldReroute)
    }
}
