package cc.stadapp.stad.core

import java.net.URI
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StadTagLinkTest {

    private val uri = URI(StadTagLink.URL)

    @Test
    fun isHttpsOnStadsOwnDomain() {
        assertEquals("https", uri.scheme)
        assertEquals("stadapp.cc", uri.host)
    }

    @Test
    fun hasNoPortQueryOrFragment() {
        // Nothing that could carry data about the tag or its owner.
        assertEquals(-1, uri.port)
        assertEquals(null, uri.rawQuery)
        assertEquals(null, uri.rawFragment)
        assertFalse(StadTagLink.URL.endsWith("/"))
    }

    @Test
    fun fitsTheSmallestSupportedTag() {
        assertTrue(StadTagLink.URL.length <= StadTagLink.MAX_LENGTH)
    }

    @Test
    fun isNotStadsMimeType() {
        assertFalse(StadTagMime.matches(StadTagLink.URL))
    }
}
