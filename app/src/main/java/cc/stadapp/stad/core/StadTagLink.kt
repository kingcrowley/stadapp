package cc.stadapp.stad.core

/**
 * The web link Stad writes as the **last** record on a paired tag (slice 2.4). It's for phones
 * without Stad that ignore Android Application Records, mainly iPhones: they open this page,
 * which explains Stad and where to get it.
 *
 * Never first: from Android 16 a tag whose first record is an http(s) link dispatches
 * ACTION_VIEW instead of NDEF_DISCOVERED, so a tap would no longer reach Stad (see [StadTagMime]).
 * Android acts only on the first record and the AAR, so it never opens this link from a tap.
 * Stad never reads it either: only the tag's UID changes the lock.
 */
object StadTagLink {
    const val URL = "https://stadapp.cc/tag"

    /**
     * Upper bound on the link's length. The whole message is 87 bytes with the current link;
     * NTAG213 offers 137, so this keeps a longer link from silently breaking the smallest tag.
     * The write still checks the tag's real size.
     */
    const val MAX_LENGTH = 40
}
