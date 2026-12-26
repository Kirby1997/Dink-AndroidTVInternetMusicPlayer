package com.example.dink_smb_player.data.source.smb

import com.hierynomus.msfscc.fileinformation.FileIdBothDirectoryInformation
import com.hierynomus.mssmb2.SMB2GlobalCapability
import com.hierynomus.smbj.share.Directory
import com.hierynomus.smbj.share.DiskShare
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions

/**
 * smbj 0.15's directory-lease cache is keyed without the share name, so it can answer one
 * share's listing with another's, and the walk would prune tracks against it. Listings must
 * stay on the lease-free path.
 */
class SmbUnleasedListingTest {

    private fun shareReturning(dir: Directory): DiskShare = mock {
        on { open(any(), any(), anyOrNull(), any(), any(), anyOrNull()) } doReturn dir
    }

    @Test
    fun `the client does not advertise leasing`() {
        val caps = SmbClient.newConfig().clientCapabilities
        assertFalse(SMB2GlobalCapability.SMB2_GLOBAL_CAP_LEASING in caps)
        assertFalse(SMB2GlobalCapability.SMB2_GLOBAL_CAP_DIRECTORY_LEASING in caps)
    }

    @Test
    fun `a listing opens the folder without a lease and closes it`() {
        val rows = listOf<FileIdBothDirectoryInformation>(mock())
        val dir = mock<Directory> {
            on { list(FileIdBothDirectoryInformation::class.java) } doReturn rows
        }
        val share = shareReturning(dir)

        assertSame(rows, share.listUnleased("Music"))

        verify(share).open(eq("Music"), any(), anyOrNull(), any(), any(), anyOrNull())
        verifyNoMoreInteractions(share) // not list() / openDirectory(), which may take a lease
        verify(dir).closeSilently()
    }

    @Test
    fun `a listing that fails part-way throws and still closes the folder`() {
        val dir = mock<Directory> {
            on { list(FileIdBothDirectoryInformation::class.java) } doThrow RuntimeException("Query failed")
        }

        assertThrows(RuntimeException::class.java) { shareReturning(dir).listUnleased("Music") }

        verify(dir).closeSilently()
    }
}
