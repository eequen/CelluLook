package com.wifind.app.data.model

/**
 * The five tasks a student can rate a spot for. The labels and descriptions
 * match the Rate Connection Quality screen in WiFind_UI.pdf.
 */
enum class Purpose(val label: String, val description: String) {
    STREAMING("Streaming Media", "Watching videos or listening to music online."),
    ONLINE_CLASS("Online Classes & Calls", "Attending online classes or video calls."),
    UPLOADING("Uploading", "Sending files or submitting assignments online."),
    DOWNLOADING("Downloading", "Downloading files, documents, or learning materials."),
    BROWSING("Light Browsing", "Reading websites and viewing text-based content."),
}

/** Campus carriers in scope. WIFI marks a test that ran over Wi-Fi. */
enum class Carrier(val label: String) {
    GLOBE("Globe"),
    SMART("Smart"),
    DITO("DITO"),
    WIFI("Wi-Fi"),
    UNKNOWN("Unknown");

    companion object {
        /** The three mobile carriers shown in the Compare table, in column order. */
        val MOBILE = listOf(GLOBE, SMART, DITO)
    }
}

/** Network generation bucket (GSM-family + LTE/NR). */
enum class NetworkGen(val label: String) {
    G2("2G"), G3("3G"), G4("4G"), G5("5G"), WIFI("Wi-Fi"), UNKNOWN("")
}

/** Transport currently in use. */
enum class Transport { WIFI, CELLULAR, OFFLINE, UNKNOWN }