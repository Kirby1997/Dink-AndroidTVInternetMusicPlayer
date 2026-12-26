package com.example.dink_smb_player.ui.focus

import androidx.compose.ui.focus.FocusRequester

/**
 * Requests focus and reports whether it actually landed, for the "retry until the node is
 * attached" loops that follow a screen change or a dialog opening.
 *
 * Check the returned Boolean, not the absence of an exception: since Compose UI 1.9
 * requestFocus() returns false for a requester that isn't attached yet, where it used to
 * throw. `runCatching { requestFocus() }.isSuccess` is therefore always true and would end
 * the loop on its first pass with focus still wherever it was (usually the rail).
 *
 * Still guarded, because [FocusRequester.Default] and [FocusRequester.Cancel] do throw.
 */
fun FocusRequester.tryRequestFocus(): Boolean = runCatching { requestFocus() }.getOrDefault(false)

/**
 * The requester for one item of a list, created on first use. The map must be remembered by
 * the caller, so an item keeps the same requester across recompositions.
 */
fun <K> MutableMap<K, FocusRequester>.requesterFor(key: K): FocusRequester =
    getOrPut(key) { FocusRequester() }
