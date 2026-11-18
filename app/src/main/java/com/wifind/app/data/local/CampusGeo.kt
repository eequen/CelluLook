package com.wifind.app.data.local

import com.wifind.app.data.model.GeoPos
import org.json.JSONObject

/**
 * Campus boundary shipped as an asset (the JSON under `assets/campus/`): the
 * polygon drawn under the Spots map pins and the bounds used to tell
 * on-campus from off-campus. Source is OpenStreetMap for now; the team's KML
 * replaces the polygon and adds any missing places (spot coordinates stay in
 * [com.wifind.app.data.local.SeedSpots]).
 */
data class CampusGeo(
    val id: String,
    val name: String,
    val center: GeoPos,
    /** Campus outline as [lat, lon] pairs in degrees. */
    val polygon: List<GeoPos>,
)

/** JSON → [CampusGeo]; kept separate from asset IO so the shape is documented in one place. */
object CampusGeoParser {

    /** `{"id":…, "name":…, "center":[lat,lon], "polygon":[[lat,lon],…]}` */
    fun parse(json: String): CampusGeo {
        val root = JSONObject(json)
        val center = root.getJSONArray("center")
        val polygonArray = root.getJSONArray("polygon")
        val polygon = (0 until polygonArray.length()).map { index ->
            val pair = polygonArray.getJSONArray(index)
            GeoPos(lat = pair.getDouble(0), lon = pair.getDouble(1))
        }
        return CampusGeo(
            id = root.getString("id"),
            name = root.getString("name"),
            center = GeoPos(lat = center.getDouble(0), lon = center.getDouble(1)),
            polygon = polygon,
        )
    }
}
