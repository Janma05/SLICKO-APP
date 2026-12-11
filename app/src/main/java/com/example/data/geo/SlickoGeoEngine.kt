package com.example.data.geo

import com.example.data.model.OrderStatus
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class GeoPoint(
    val lat: Double,
    val lng: Double
)

data class DarkStoreHub(
    val code: String,
    val name: String,
    val neighborhood: String,
    val pinCode: String,
    val coords: GeoPoint,
    val radiusKm: Double = 6.5,
    val basePrepMinutes: Int = 18,
    val isActive: Boolean = true
)

data class PinGeoLookup(
    val pinCode: String,
    val area: String,
    val city: String,
    val coords: GeoPoint,
    val codAvailable: Boolean = true
)

data class DeliveryPromiseResult(
    val pinCode: String,
    val areaName: String,
    val customerCoords: GeoPoint,
    val nearestHub: DarkStoreHub,
    val distanceKm: Double,
    val isExpress60MinEligible: Boolean,
    val etaMinutes: Int,
    val isCodAvailable: Boolean,
    val deliveryFeeInr: Int,
    val isServiceableBengaluru: Boolean = true
) {
    val shortExpressBadge: String
        get() = when {
            !isServiceableBengaluru -> "Standard Courier • 3–5 Days"
            isExpress60MinEligible -> "⚡ ~$etaMinutes mins • ${nearestHub.neighborhood} Hub"
            else -> "Standard Delivery • ${nearestHub.neighborhood} Hub"
        }

    val fullExpressPromise: String
        get() = when {
            !isServiceableBengaluru -> "Outside Bengaluru 60-Min zone • Insured Standard Courier (3–5 Days)"
            isExpress60MinEligible -> "⚡ Delivered in ~$etaMinutes mins from ${nearestHub.name}"
            else -> "Arrives Tomorrow • Fulfilled via ${nearestHub.name}"
        }
}

data class PinDemandCluster(
    val pinCode: String,
    val neighborhood: String,
    val coords: GeoPoint,
    val activeOrders: Int,
    val expressPercent: Int,
    val revenueInr: Int,
    val primaryHubCode: String
)

data class HyperlocalSquadInfo(
    val leaderName: String,
    val neighborhood: String,
    val distanceKm: Double,
    val slotsRemaining: Int
)

object SlickoGeoEngine {

    // Bengaluru map viewport bounds for normalized vector projection
    const val MIN_LAT = 12.8600
    const val MAX_LAT = 13.0250
    const val MIN_LNG = 77.4850
    const val MAX_LNG = 77.7850

    val darkStoreHubs: List<DarkStoreHub> = listOf(
        DarkStoreHub(
            code = "BLR-JYN",
            name = "Jayanagar Hub",
            neighborhood = "Jayanagar",
            pinCode = "560041",
            coords = GeoPoint(12.9279, 77.5821),
            radiusKm = 6.5,
            basePrepMinutes = 16
        ),
        DarkStoreHub(
            code = "BLR-KRM",
            name = "Koramangala Hub",
            neighborhood = "Koramangala",
            pinCode = "560095",
            coords = GeoPoint(12.9352, 77.6245),
            radiusKm = 6.5,
            basePrepMinutes = 17
        ),
        DarkStoreHub(
            code = "BLR-IND",
            name = "Indiranagar Hub",
            neighborhood = "Indiranagar",
            pinCode = "560038",
            coords = GeoPoint(12.9784, 77.6408),
            radiusKm = 6.5,
            basePrepMinutes = 18
        ),
        DarkStoreHub(
            code = "BLR-WFD",
            name = "Whitefield Hub",
            neighborhood = "Whitefield",
            pinCode = "560066",
            coords = GeoPoint(12.9698, 77.7499),
            radiusKm = 6.5,
            basePrepMinutes = 20
        )
    )

    val pinLookups: Map<String, PinGeoLookup> = listOf(
        PinGeoLookup("560041", "Jayanagar 4th Block", "Bengaluru", GeoPoint(12.9296, 77.5844)),
        PinGeoLookup("560095", "Koramangala 5th Block", "Bengaluru", GeoPoint(12.9345, 77.6192)),
        PinGeoLookup("560034", "Koramangala 1st Block", "Bengaluru", GeoPoint(12.9271, 77.6329)),
        PinGeoLookup("560038", "Indiranagar 100ft Rd", "Bengaluru", GeoPoint(12.9718, 77.6412)),
        PinGeoLookup("560066", "Whitefield ITPL", "Bengaluru", GeoPoint(12.9735, 77.7422)),
        PinGeoLookup("560056", "Gnana Bharathi / Kengeri", "Bengaluru", GeoPoint(12.9395, 77.5060)),
        PinGeoLookup("560001", "MG Road / Central", "Bengaluru", GeoPoint(12.9757, 77.6066)),
        PinGeoLookup("560011", "Jayanagar East", "Bengaluru", GeoPoint(12.9360, 77.5905)),
        PinGeoLookup("560102", "HSR Layout Sector 2", "Bengaluru", GeoPoint(12.9121, 77.6446)),
        PinGeoLookup("560076", "BTM / Bannerghatta Rd", "Bengaluru", GeoPoint(12.8996, 77.6030))
    ).associateBy { it.pinCode }

    val adminDemandClusters: List<PinDemandCluster> = listOf(
        PinDemandCluster("560041", "Jayanagar", GeoPoint(12.9296, 77.5844), 148, 96, 482900, "BLR-JYN"),
        PinDemandCluster("560095", "Koramangala", GeoPoint(12.9352, 77.6245), 186, 94, 624500, "BLR-KRM"),
        PinDemandCluster("560038", "Indiranagar", GeoPoint(12.9784, 77.6408), 162, 92, 591200, "BLR-IND"),
        PinDemandCluster("560066", "Whitefield", GeoPoint(12.9698, 77.7499), 134, 88, 439800, "BLR-WFD"),
        PinDemandCluster("560102", "HSR Layout", GeoPoint(12.9121, 77.6446), 112, 91, 356000, "BLR-KRM"),
        PinDemandCluster("560056", "Gnana Bharathi / Kengeri", GeoPoint(12.9395, 77.5060), 64, 42, 198400, "BLR-JYN")
    )

    fun calculateHaversineKm(a: GeoPoint, b: GeoPoint): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLng = Math.toRadians(b.lng - a.lng)
        val sinLat = sin(dLat / 2.0)
        val sinLng = sin(dLng / 2.0)
        val h = sinLat.pow(2.0) +
            cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) * sinLng.pow(2.0)
        val c = 2.0 * atan2(sqrt(h), sqrt((1.0 - h).coerceAtLeast(0.0)))
        return (earthRadiusKm * c * 10.0).roundToInt() / 10.0
    }

    fun resolveNearestPinForCoords(coords: GeoPoint): PinGeoLookup {
        return pinLookups.values.minByOrNull { calculateHaversineKm(coords, it.coords) }
            ?: pinLookups.getValue("560041")
    }

    fun isServiceableBengaluruPin(pinCode: String): Boolean {
        val cleaned = pinCode.trim()
        if (cleaned.length != 6 || !cleaned.all { it.isDigit() }) return false
        return pinLookups.containsKey(cleaned) || cleaned.startsWith("560") || cleaned.startsWith("562")
    }

    fun resolveDeliveryPromise(
        pinCode: String,
        customCoords: GeoPoint? = null
    ): DeliveryPromiseResult {
        val cleanedPin = pinCode.trim()
        val lookup = pinLookups[cleanedPin]
        val isServiceable = cleanedPin.isBlank() || isServiceableBengaluruPin(cleanedPin)
        val customerCoords = customCoords ?: lookup?.coords ?: GeoPoint(12.9296, 77.5844)
        val areaName = when {
            !isServiceable -> "Outside Bengaluru"
            lookup != null -> lookup.area
            else -> resolveNearestPinForCoords(customerCoords).area
        }

        val activeHubs = darkStoreHubs.filter { it.isActive }
        val nearestHub = activeHubs.minByOrNull { calculateHaversineKm(customerCoords, it.coords) }
            ?: darkStoreHubs.first()
        val distanceKm = calculateHaversineKm(customerCoords, nearestHub.coords).coerceAtLeast(0.4)
        val isExpressEligible = isServiceable && distanceKm <= nearestHub.radiusKm
        val etaMinutes = if (isServiceable) {
            (nearestHub.basePrepMinutes + distanceKm * 4.5).roundToInt().coerceIn(20, 95)
        } else {
            4320
        }

        return DeliveryPromiseResult(
            pinCode = cleanedPin.ifBlank { nearestHub.pinCode },
            areaName = areaName,
            customerCoords = customerCoords,
            nearestHub = nearestHub,
            distanceKm = distanceKm,
            isExpress60MinEligible = isExpressEligible,
            etaMinutes = etaMinutes,
            isCodAvailable = isServiceable && (lookup?.codAvailable ?: true),
            deliveryFeeInr = 0,
            isServiceableBengaluru = isServiceable
        )
    }

    fun interpolateRiderCoords(
        hub: GeoPoint,
        doorstep: GeoPoint,
        status: OrderStatus
    ): GeoPoint {
        val fraction = when (status) {
            OrderStatus.PROCESSING -> 0.14
            OrderStatus.SHIPPED -> 0.52
            OrderStatus.OUT_FOR_DELIVERY -> 0.80
            OrderStatus.DELIVERED -> 1.0
            OrderStatus.CANCELLED -> 0.0
        }
        return GeoPoint(
            lat = hub.lat + (doorstep.lat - hub.lat) * fraction,
            lng = hub.lng + (doorstep.lng - hub.lng) * fraction
        )
    }

    fun stopsAwayForStatus(status: OrderStatus, distanceKm: Double): Int = when (status) {
        OrderStatus.PROCESSING -> 4
        OrderStatus.SHIPPED -> 3
        OrderStatus.OUT_FOR_DELIVERY -> if (distanceKm <= 2.5) 1 else 2
        OrderStatus.DELIVERED -> 0
        OrderStatus.CANCELLED -> 0
    }

    fun computeHyperlocalSquad(userCoords: GeoPoint, currentMemberCount: Int): HyperlocalSquadInfo {
        val candidateSquads = listOf(
            Triple("Rohan", "Jayanagar", GeoPoint(12.9310, 77.5890)),
            Triple("Ananya", "Koramangala", GeoPoint(12.9368, 77.6215)),
            Triple("Karthik", "Indiranagar", GeoPoint(12.9740, 77.6380)),
            Triple("Divya", "Whitefield", GeoPoint(12.9715, 77.7440)),
            Triple("Pranav", "Gnana Bharathi", GeoPoint(12.9420, 77.5105))
        )
        val nearest = candidateSquads.minByOrNull { calculateHaversineKm(userCoords, it.third) }
            ?: candidateSquads.first()
        val dist = calculateHaversineKm(userCoords, nearest.third).coerceAtLeast(0.6)
        return HyperlocalSquadInfo(
            leaderName = nearest.first,
            neighborhood = nearest.second,
            distanceKm = dist,
            slotsRemaining = (3 - currentMemberCount).coerceAtLeast(0)
        )
    }

    fun normalizeToCanvas(point: GeoPoint): Pair<Float, Float> {
        val nx = ((point.lng - MIN_LNG) / (MAX_LNG - MIN_LNG)).toFloat().coerceIn(0.06f, 0.94f)
        val ny = (1.0 - (point.lat - MIN_LAT) / (MAX_LAT - MIN_LAT)).toFloat().coerceIn(0.08f, 0.92f)
        return nx to ny
    }

    fun canvasFractionToCoords(nx: Float, ny: Float): GeoPoint {
        val clampedX = nx.coerceIn(0.04f, 0.96f)
        val clampedY = ny.coerceIn(0.04f, 0.96f)
        val lng = MIN_LNG + clampedX * (MAX_LNG - MIN_LNG)
        val lat = MIN_LAT + (1.0 - clampedY) * (MAX_LAT - MIN_LAT)
        return GeoPoint(
            lat = (lat * 10000.0).roundToInt() / 10000.0,
            lng = (lng * 10000.0).roundToInt() / 10000.0
        )
    }
}
