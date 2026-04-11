package com.nitesh.healthmate.sosalert.model

/**
 * Represents each discrete step in the full SOS flow.
 * The Fragment maps each step to a dedicated ProgressDialog.
 */
sealed class SosStep {
    data object Idle : SosStep()
    data object FetchingLocation : SosStep()
    data object ResolvingAddress : SosStep()
    data object SendingSms : SosStep()
}

