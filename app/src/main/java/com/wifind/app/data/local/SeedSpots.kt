package com.wifind.app.data.local

import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.Spot

/**
 * Seed spot list (UI_SPEC §8) — the one file the team edits to match the
 * real campus before the list is uploaded to Firestore.
 *
 * The detail lines for RGR Building and Albert Einstein Building are TBD
 * (team to provide) and intentionally blank; the mockup's joke text must
 * never be used (§8).
 *
 * The aggregates below are fake local data for build-order step 3 (§10) so
 * the screens can be developed before Firestore lands in step 7. Their values
 * reproduce the mockup's sample cards (4.5 / 4.2 / 3.8 / 3.5 / 3.2).
 *
 * Coordinates (step 8, GPS matching): taken from OpenStreetMap building
 * footprints on the Alangilan campus. Library and Student Lounge have no
 * OSM tag yet, so they carry provisional positions near their real building
 * (`// TODO: replace with team KML coordinates`).
 */
object SeedSpots {
    const val LIBRARY = "library"
    const val CICS_LAB_2 = "cics-lab-2"
    const val STUDENT_LOUNGE = "student-lounge"
    const val RGR = "rgr"
    const val ALBERT_EINSTEIN = "albert-einstein"

    val spots: List<Spot> = listOf(
        Spot(
            id = LIBRARY,
            name = "Library",
            building = "AEB",
            floor = "Floor 2",
            // OSM: Albert Einstein Building footprint (the Library sits in AEB).
            // TODO: replace with team KML coordinates.
            lat = 13.7842262,
            lon = 121.0749079,
            reportCount = 12,
            // avgStreaming is the mean of the other four so the mockup's
            // overall sample card (4.5) is unchanged by the fifth task.
            avgStreaming = 4.5,
            avgOnlineClasses = 4.4,
            avgUpload = 4.4,
            avgDownload = 4.5,
            avgBrowsing = 4.7,
            bestCarrier = Carrier.GLOBE,
            lastTestedEpochMs = hoursAgo(2),
        ),
        Spot(
            id = CICS_LAB_2,
            name = "Computer Laboratory 2 (CICS)",
            building = "CICS",
            floor = "Floor 3",
            // OSM: College of Information and Computing Sciences footprint.
            lat = 13.7837176,
            lon = 121.0740795,
            reportCount = 8,
            avgStreaming = 4.2,
            avgOnlineClasses = 4.5,
            avgUpload = 4.1,
            avgDownload = 4.2,
            avgBrowsing = 4.0,
            bestCarrier = Carrier.SMART,
            lastTestedEpochMs = hoursAgo(26),
        ),
        Spot(
            id = STUDENT_LOUNGE,
            name = "Student Lounge",
            building = "In front of CICS",
            floor = "",
            // Provisional: ~25 m from the CICS footprint ("in front of CICS").
            // TODO: replace with team KML coordinates.
            lat = 13.7838676,
            lon = 121.0742795,
            reportCount = 5,
            avgStreaming = 3.8,
            avgOnlineClasses = 3.6,
            avgUpload = 3.7,
            avgDownload = 4.1,
            avgBrowsing = 3.8,
            bestCarrier = Carrier.DITO,
            lastTestedEpochMs = hoursAgo(1),
        ),
        Spot(
            id = RGR,
            name = "RGR Building",
            building = "",
            floor = "",
            // OSM: Ralph G. Recto Type Building footprint.
            lat = 13.7835105,
            lon = 121.0743318,
            reportCount = 6,
            avgStreaming = 3.5,
            avgOnlineClasses = 3.4,
            avgUpload = 3.3,
            avgDownload = 3.7,
            avgBrowsing = 3.6,
            bestCarrier = Carrier.GLOBE,
            lastTestedEpochMs = hoursAgo(50),
        ),
        Spot(
            id = ALBERT_EINSTEIN,
            name = "Albert Einstein Building",
            building = "",
            floor = "",
            // OSM: Albert Einstein Building footprint.
            lat = 13.7841062,
            lon = 121.0749079,
            reportCount = 4,
            avgStreaming = 3.2,
            avgOnlineClasses = 3.1,
            avgUpload = 3.0,
            avgDownload = 3.4,
            avgBrowsing = 3.3,
            bestCarrier = Carrier.SMART,
            lastTestedEpochMs = hoursAgo(75),
        ),
    )

    private fun hoursAgo(hours: Long): Long = System.currentTimeMillis() - hours * 3_600_000
}
