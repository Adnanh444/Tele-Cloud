package com.adnan.memoracloud.core.files

/** What a delete actually did, so the UI can say it plainly instead of guessing. */
data class DeleteOutcome(
    val trashed: Int = 0,
    val phoneDeleted: Int = 0,
    val keptUnbacked: Int = 0,
    val consentRequest: DeleteConsentRequest? = null
)
