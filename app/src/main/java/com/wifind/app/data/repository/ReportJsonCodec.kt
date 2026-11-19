package com.wifind.app.data.repository

import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.NetworkGen
import com.wifind.app.data.model.Transport
import org.json.JSONObject

/** JSON encoding for the Room-backed offline report queue. */
internal object ReportJsonCodec {
    fun encode(report: ConnectivityReport): String = JSONObject().apply {
        put("id", report.id)
        put("spotId", report.spotId)
        put("uid", report.uid)
        putNullable("wifiSsid", report.wifiSsid)
        putNullable("wifiBssid", report.wifiBssid)
        putNullable("wifiRssiDbm", report.wifiRssiDbm)
        put("carrier", report.carrier.name)
        put("networkGen", report.networkGen.name)
        putNullable("cellDbm", report.cellDbm)
        put("transport", report.transport.name)
        putNullable("downloadMbps", report.downloadMbps)
        putNullable("latencyMs", report.latencyMs)
        put("ratingStreaming", report.ratingStreaming)
        put("ratingOnlineClasses", report.ratingOnlineClasses)
        put("ratingUpload", report.ratingUpload)
        put("ratingDownload", report.ratingDownload)
        put("ratingBrowsing", report.ratingBrowsing)
        put("comment", report.comment)
        put("createdEpochMs", report.createdEpochMs)
    }.toString()

    fun decode(json: String): ConnectivityReport {
        val value = JSONObject(json)
        return ConnectivityReport(
            id = value.optString("id"),
            spotId = value.getString("spotId"),
            uid = value.optString("uid"),
            wifiSsid = value.optNullableString("wifiSsid"),
            wifiBssid = value.optNullableString("wifiBssid"),
            wifiRssiDbm = value.optNullableInt("wifiRssiDbm"),
            carrier = value.optEnum("carrier", Carrier.UNKNOWN),
            networkGen = value.optEnum("networkGen", NetworkGen.UNKNOWN),
            cellDbm = value.optNullableInt("cellDbm"),
            transport = value.optEnum("transport", Transport.UNKNOWN),
            downloadMbps = value.optNullableDouble("downloadMbps"),
            latencyMs = value.optNullableLong("latencyMs"),
            ratingStreaming = value.optInt("ratingStreaming"),
            ratingOnlineClasses = value.optInt("ratingOnlineClasses"),
            ratingUpload = value.optInt("ratingUpload"),
            ratingDownload = value.optInt("ratingDownload"),
            ratingBrowsing = value.optInt("ratingBrowsing"),
            comment = value.optString("comment"),
            createdEpochMs = value.getLong("createdEpochMs"),
        )
    }

    private fun JSONObject.putNullable(name: String, value: Any?) {
        put(name, value ?: JSONObject.NULL)
    }

    private fun JSONObject.optNullableString(name: String): String? =
        if (isNull(name)) null else getString(name)

    private fun JSONObject.optNullableInt(name: String): Int? =
        if (isNull(name)) null else getInt(name)

    private fun JSONObject.optNullableLong(name: String): Long? =
        if (isNull(name)) null else getLong(name)

    private fun JSONObject.optNullableDouble(name: String): Double? =
        if (isNull(name)) null else getDouble(name)

    private inline fun <reified T : Enum<T>> JSONObject.optEnum(name: String, default: T): T =
        runCatching { enumValueOf<T>(getString(name)) }.getOrDefault(default)
}
