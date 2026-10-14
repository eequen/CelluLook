package com.wifind.app.data.model

/** Academic purposes a spot is rated for (Spec §3, §5). */
enum class Purpose { VIDEO_CLASS, UPLOADING, DOWNLOADING, READING }

/** Campus carriers in scope. */
enum class Carrier { GLOBE, SMART, DITO, WIFI, UNKNOWN }

/** Network generation bucket (GSM-family + LTE/NR). */
enum class NetworkGen { G2, G3, G4, G5, WIFI, UNKNOWN }

/** Transport currently in use (Mobile Internet Protocol — observe transitions). */
enum class Transport { WIFI, CELLULAR, OFFLINE, UNKNOWN }
