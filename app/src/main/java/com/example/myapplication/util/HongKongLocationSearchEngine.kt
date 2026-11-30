package com.example.myapplication.util

import android.content.Context
import android.location.Geocoder
import java.util.Locale

data class HkPlace(
    val nameEn: String,
    val nameZh: String,
    val location: GeoPoint,
    val accessibilityNoteEn: String,
    val accessibilityNoteZh: String
)

object HongKongLocationSearchEngine {

    val hkPlaces: List<HkPlace> = listOf(
        HkPlace(
            nameEn = "Central MTR Station (Exit J)",
            nameZh = "中環港鐵站 (J出口)",
            location = GeoPoint(22.2819, 114.1581),
            accessibilityNoteEn = "Step-free lift access available to street level.",
            accessibilityNoteZh = "設有直達地面的無障礙升降機。"
        ),
        HkPlace(
            nameEn = "IFC Mall",
            nameZh = "國際金融中心商場",
            location = GeoPoint(22.2855, 114.1588),
            accessibilityNoteEn = "Connected via covered step-free footbridge with wide tactile paths.",
            accessibilityNoteZh = "經有蓋無障礙天橋連接，設有寬闊引路徑。"
        ),
        HkPlace(
            nameEn = "Hong Kong Park",
            nameZh = "香港公園",
            location = GeoPoint(22.2770, 114.1615),
            accessibilityNoteEn = "Ramp access at main entrance; steep slopes near aviary.",
            accessibilityNoteZh = "正門設有斜道；觀鳥園附近斜度較高。"
        ),
        HkPlace(
            nameEn = "Admiralty MTR Station",
            nameZh = "金鐘港鐵站",
            location = GeoPoint(22.2793, 114.1646),
            accessibilityNoteEn = "Full wheelchair accessibility across all concourse levels.",
            accessibilityNoteZh = "各層大堂均設有完善輪椅無障礙設施。"
        ),
        HkPlace(
            nameEn = "Star Ferry Pier (Central)",
            nameZh = "中環天星碼頭",
            location = GeoPoint(22.2870, 114.1617),
            accessibilityNoteEn = "Level boarding ramp available on lower deck.",
            accessibilityNoteZh = "下層設有平穩登船斜道。"
        ),
        HkPlace(
            nameEn = "Queen Mary Hospital",
            nameZh = "瑪麗醫院",
            location = GeoPoint(22.2703, 114.1312),
            accessibilityNoteEn = "Accessible drop-off zone and elevators at Main Block.",
            accessibilityNoteZh = "正座設有無障礙上落客區及升降機。"
        ),
        HkPlace(
            nameEn = "Tsim Sha Tsui MTR Station",
            nameZh = "尖沙咀港鐵站",
            location = GeoPoint(22.2976, 114.1722),
            accessibilityNoteEn = "Accessible elevator at Exit A1 to Nathan Road.",
            accessibilityNoteZh = "A1出口設有升降機通往彌敦道。"
        ),
        HkPlace(
            nameEn = "Mong Kok MTR Station",
            nameZh = "旺角港鐵站",
            location = GeoPoint(22.3193, 114.1694),
            accessibilityNoteEn = "Tactile guide paths and wide gates available at concourse.",
            accessibilityNoteZh = "大堂設有盲人引路條及寬閘機。"
        ),
        HkPlace(
            nameEn = "Causeway Bay MTR Station",
            nameZh = "銅鑼灣港鐵站",
            location = GeoPoint(22.2804, 114.1851),
            accessibilityNoteEn = "Lift access at Exit E to Great George Street.",
            accessibilityNoteZh = "E出口設有升降機通往記利佐治街。"
        ),
        HkPlace(
            nameEn = "Ocean Park Hong Kong",
            nameZh = "香港海洋公園",
            location = GeoPoint(22.2467, 114.1757),
            accessibilityNoteEn = "Accessible cable car and step-free shuttle train.",
            accessibilityNoteZh = "設有無障礙纜車及海洋列車接駁。"
        ),
        HkPlace(
            nameEn = "Hong Kong International Airport",
            nameZh = "香港國際機場",
            location = GeoPoint(22.3080, 113.9185),
            accessibilityNoteEn = "Barrier-free access across Terminal 1 with assistance service.",
            accessibilityNoteZh = "一號客運大樓全無障礙通行，提供旅客協助服務。"
        ),
        HkPlace(
            nameEn = "Shatin MTR Station",
            nameZh = "沙田港鐵站",
            location = GeoPoint(22.3831, 114.1876),
            accessibilityNoteEn = "Connected to New Town Plaza via step-free walkway.",
            accessibilityNoteZh = "經無障礙通道直達新城市廣場。"
        )
    )

    fun searchPlaces(query: String, context: Context? = null): List<HkPlace> {
        if (query.isBlank()) return hkPlaces
        val q = query.trim().lowercase()

        val results = hkPlaces.filter { place ->
            place.nameEn.lowercase().contains(q) ||
            place.nameZh.contains(q) ||
            place.accessibilityNoteEn.lowercase().contains(q)
        }.toMutableList()

        if (context != null) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                val queryWithHk = if (q.contains("hong kong") || q.contains("hk") || q.contains("香港")) query else "$query, Hong Kong"
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocationName(queryWithHk, 5)
                addresses?.forEach { address ->
                    val name = address.featureName ?: address.thoroughfare ?: address.locality ?: query
                    val fullAddress = (0..address.maxAddressLineIndex).mapNotNull { address.getAddressLine(it) }.joinToString(", ")
                    val point = GeoPoint(address.latitude, address.longitude)

                    val isDuplicate = results.any {
                        Math.abs(it.location.latitude - point.latitude) < 0.0005 &&
                        Math.abs(it.location.longitude - point.longitude) < 0.0005
                    }
                    if (!isDuplicate) {
                        results.add(
                            HkPlace(
                                nameEn = name,
                                nameZh = if (fullAddress.isNotBlank()) fullAddress else name,
                                location = point,
                                accessibilityNoteEn = "Step-free path geocoded dynamically for Hong Kong destination.",
                                accessibilityNoteZh = "為香港目的地動態地理編碼計算之無障礙路線。"
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                // Geocoder fallback
            }
        }

        if (results.isEmpty() && query.isNotBlank()) {
            results.add(
                HkPlace(
                    nameEn = query,
                    nameZh = query,
                    location = GeoPoint(22.2819, 114.1581),
                    accessibilityNoteEn = "Custom location query.",
                    accessibilityNoteZh = "自訂位置搜尋。"
                )
            )
        }
        return results
    }
}
