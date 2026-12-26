package com.example.dink_smb_player.data.source.smb

import com.example.dink_smb_player.data.prefs.SmbCreds
import com.hierynomus.smbj.connection.Connection
import com.hierynomus.smbj.session.Session
import com.hierynomus.smbj.session.SessionContext
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import javax.crypto.spec.SecretKeySpec

/**
 * smbj signs SMB 2.x requests whenever the session has a key. A guest session's key is not one
 * the server shares, so guest requests must go out unsigned (as they did before smbj 0.14).
 */
class SmbGuestSigningTest {

    private fun keyAfterLogin(creds: SmbCreds?, signingRequired: Boolean) = SessionContext().also { ctx ->
        ctx.setSessionKey(SecretKeySpec(ByteArray(16) { 1 }, "HmacSHA256"))
        val session = mock<Session> {
            on { sessionContext } doReturn ctx
            on { isSigningRequired } doReturn signingRequired
        }
        val connection = mock<Connection> { on { authenticate(any()) } doReturn session }
        SmbClient.authenticate(connection, creds)
    }.sessionKey

    @Test
    fun `a guest session does not sign`() {
        assertNull(keyAfterLogin(creds = null, signingRequired = false))
    }

    @Test
    fun `a guest session keeps its key when the server requires signing`() {
        assertNotNull(keyAfterLogin(creds = null, signingRequired = true))
    }

    @Test
    fun `a real login keeps its key`() {
        assertNotNull(keyAfterLogin(SmbCreds(user = "u", password = "p", domain = null), signingRequired = false))
    }
}
