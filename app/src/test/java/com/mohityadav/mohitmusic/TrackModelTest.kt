package com.mohityadav.mohitmusic

import com.mohityadav.mohitmusic.core.Track
import com.mohityadav.mohitmusic.core.TrackSource
import org.junit.Assert.assertEquals
import org.junit.Test

class TrackModelTest {
    @Test fun trackDefaultsToLocalSource() {
        val track = Track("1", "Test", sourceUri = "content://audio/1")
        assertEquals(TrackSource.LOCAL, track.source)
        assertEquals("Unknown artist", track.artist)
    }
}
