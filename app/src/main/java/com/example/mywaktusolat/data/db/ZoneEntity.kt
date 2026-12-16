package com.example.mywaktusolat.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room SQLite Entity representing a Malaysian prayer zone.
 */
@Entity(tableName = "zones")
data class ZoneEntity(
    @PrimaryKey val jakimCode: String, // Primary key (e.g. TRG01, WLY01)
    val negeri: String,                // State/Negeri name (e.g. Terengganu)
    val daerah: String                 // District/Areas name (e.g. Kuala Terengganu, Marang)
)
