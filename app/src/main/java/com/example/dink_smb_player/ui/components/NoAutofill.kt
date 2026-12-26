package com.example.dink_smb_player.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentDataType
import androidx.compose.ui.semantics.contentDataType
import androidx.compose.ui.semantics.semantics

/**
 * Keeps a text field away from the TV's autofill service. Since Compose 1.8 every text field
 * is announced to it on focus, which would hand it NAS logins and can put its suggestion or
 * "save password?" window in front of the D-pad.
 */
fun Modifier.noAutofill(): Modifier = semantics { contentDataType = ContentDataType.None }
