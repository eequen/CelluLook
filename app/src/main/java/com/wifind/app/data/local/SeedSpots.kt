package com.wifind.app.data.local

import com.wifind.app.data.model.Spot

/**
 * Day 7: seed 10–15 spots before the demo (Spec §11 Risks).
 * Team edits names/buildings to match the real campus, then uploads to
 * Firestore collection "spots".
 */
object SeedSpots {
    val spots: List<Spot> = listOf(
        Spot(id = "lib-101", name = "Library Corner A", building = "Library", floor = "1F"),
        Spot(id = "lib-201", name = "Library Reading Hall", building = "Library", floor = "2F"),
        Spot(id = "sci-101", name = "Science Bldg Room 101", building = "Science", floor = "1F"),
        Spot(id = "sci-202", name = "Science Bldg Room 202", building = "Science", floor = "2F"),
        Spot(id = "eng-105", name = "Engineering Hall 105", building = "Engineering", floor = "1F"),
        Spot(id = "eng-can", name = "Engineering Canteen", building = "Engineering", floor = "GF"),
        Spot(id = "main-quad", name = "Main Quad Benches", building = "Outdoor", floor = "GF"),
        Spot(id = "dorm-lobby", name = "Dorm Lobby", building = "Dormitory", floor = "GF"),
        Spot(id = "gym-ent", name = "Gym Entrance", building = "Gymnasium", floor = "GF"),
        Spot(id = "cafe-01", name = "Campus Cafe", building = "Student Center", floor = "GF"),
        Spot(id = "cs-lab1", name = "CS Lab 1", building = "ICT", floor = "2F"),
        Spot(id = "cs-lab2", name = "CS Lab 2", building = "ICT", floor = "2F")
    )
}
