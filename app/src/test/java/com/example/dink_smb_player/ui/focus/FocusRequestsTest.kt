package com.example.dink_smb_player.ui.focus

import androidx.compose.ui.focus.FocusRequester
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * The focus retry loops stop as soon as tryRequestFocus() returns true, so a requester that
 * isn't attached to anything must report false, whether Compose signals that by returning
 * false (1.9+) or by throwing (before that).
 */
class FocusRequestsTest {
    @Test fun `unattached requester is not a successful focus request`() {
        assertFalse(FocusRequester().tryRequestFocus())
    }

    @Test fun `Default and Cancel are not focusable targets and don't throw`() {
        assertFalse(FocusRequester.Default.tryRequestFocus())
        assertFalse(FocusRequester.Cancel.tryRequestFocus())
    }
}
