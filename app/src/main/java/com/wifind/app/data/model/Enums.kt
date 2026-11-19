package com.wifind.app.data.model

/**
 * The five tasks a spot is rated for (AGENTS_REDESIGN §4.8), in the
 * mockup's order. Labels and descriptions live verbatim in strings.xml.
 */
enum class Purpose { STREAMING_MEDIA, ONLINE_CLASSES, UPLOADING, DOWNLOADING, LIGHT_BROWSING }

/** Campus carriers in scope. */
enum class Carrier { GLOBE, SMART, DITO, WIFI, UNKNOWN }

/** Network generation bucket (GSM-family + LTE/NR). */
enum class NetworkGen { G2, G3, G4, G5, WIFI, UNKNOWN }

/** Transport currently in use (Mobile Internet Protocol — observe transitions). */
enum class Transport { WIFI, CELLULAR, OFFLINE, UNKNOWN }
