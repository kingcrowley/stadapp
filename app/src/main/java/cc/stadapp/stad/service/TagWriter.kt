package cc.stadapp.stad.service

import android.nfc.FormatException
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import cc.stadapp.stad.core.PairingFlow.WriteOutcome
import cc.stadapp.stad.core.StadTagLink
import cc.stadapp.stad.core.StadTagMime
import java.io.IOException

/**
 * Writes and checks Stad's records on a tag, in this order:
 * 1. a Stad MIME record (Android dispatches on the first record, see [StadTagMime]),
 * 2. an Android Application Record, so a tap starts Stad, or opens its Play listing if Stad
 *    isn't installed,
 * 3. a link to [StadTagLink.URL] for phones that ignore AARs (iPhones). Last, so Android never
 *    dispatches it; Stad never reads it.
 *
 * Blocking I/O: call it from the NFC reader thread, never the main thread.
 */
object TagWriter {

    private const val PACKAGE = "cc.stadapp.stad"
    private const val FORMAT_VERSION: Byte = 1

    val message: NdefMessage
        get() = NdefMessage(
            // One version byte, so a later format can be told apart.
            NdefRecord.createMime(StadTagMime.TYPE, byteArrayOf(FORMAT_VERSION)),
            NdefRecord.createApplicationRecord(PACKAGE),
            NdefRecord.createUri(StadTagLink.URL),
        )

    fun write(tag: Tag): WriteOutcome {
        val msg = message
        Ndef.get(tag)?.let { ndef ->
            return try {
                ndef.connect()
                when {
                    !ndef.isWritable -> WriteOutcome.CantWrite
                    ndef.maxSize < msg.byteArrayLength -> WriteOutcome.CantWrite
                    else -> {
                        ndef.writeNdefMessage(msg)
                        WriteOutcome.Written
                    }
                }
            } catch (_: IOException) {
                WriteOutcome.Failed
            } catch (_: FormatException) {
                WriteOutcome.Failed
            } catch (_: SecurityException) {
                // Tag out of date (moved away and back).
                WriteOutcome.Failed
            } finally {
                closeQuietly { ndef.close() }
            }
        }
        NdefFormatable.get(tag)?.let { formatable ->
            return try {
                formatable.connect()
                formatable.format(msg)
                WriteOutcome.Written
            } catch (_: IOException) {
                WriteOutcome.Failed
            } catch (_: FormatException) {
                WriteOutcome.CantWrite
            } catch (_: SecurityException) {
                WriteOutcome.Failed
            } finally {
                closeQuietly { formatable.close() }
            }
        }
        return WriteOutcome.CantWrite
    }

    /**
     * True if the tag holds exactly the current message. If not (a partial write, or a tag
     * written by an older Stad without the link), rewrites it once and reads it back again, so a
     * rewrite cut short by the tag moving can't be reported as success.
     */
    fun verifyOrRewrite(tag: Tag): Boolean =
        hasCurrentMessage(tag) || (write(tag) == WriteOutcome.Written && hasCurrentMessage(tag))

    private fun hasCurrentMessage(tag: Tag): Boolean {
        val ndef = Ndef.get(tag) ?: return false
        return try {
            ndef.connect()
            // NdefMessage.equals compares record by record (TNF, type, id, payload). Never
            // compare the records arrays with ==: in Kotlin that's reference equality.
            ndef.ndefMessage == message
        } catch (_: IOException) {
            false
        } catch (_: FormatException) {
            false
        } catch (_: SecurityException) {
            false
        } finally {
            closeQuietly { ndef.close() }
        }
    }

    private inline fun closeQuietly(block: () -> Unit) {
        try {
            block()
        } catch (_: IOException) {
            // Already gone.
        } catch (_: SecurityException) {
            // Already gone.
        }
    }
}
