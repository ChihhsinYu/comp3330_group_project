package com.example.myapplication.util

import org.osmdroid.util.GeoPoint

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
        )
    )

    fun searchPlaces(query: String): List<HkPlace> {
        if (query.isBlank()) return hkPlaces
        val q = query.trim().lowercase()
        return hkPlaces.filter { place ->
            place.nameEn.lowercase().contains(q) ||
            place.nameZh.contains(q) ||
            place.accessibilityNoteEn.lowercase().contains(q)
        }
    }
}
