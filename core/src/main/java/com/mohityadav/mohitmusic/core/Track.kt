package com.mohityadav.mohitmusic.core

/** Provider-neutral playable item. A source URI must be legally accessible to the user. */
data class Track(
    val id: String,
    val title: String,
    val artist: String = "Unknown artist",
    val album: String = "",
    val artworkUri: String? = null,
    val sourceUri: String,
    val durationMs: Long = 0L,
    val source: TrackSource = TrackSource.LOCAL
)

enum class TrackSource { LOCAL, DIRECT_URL }
