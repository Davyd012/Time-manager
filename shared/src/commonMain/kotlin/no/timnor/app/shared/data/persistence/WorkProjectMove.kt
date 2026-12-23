package no.timnor.app.shared.data.persistence

/** Consent for an existing row's change of project/storage scope. */
enum class WorkProjectMove { NONE, TO_CLOUD, TO_LOCAL, BETWEEN_CLOUD }

fun workProjectMove(projectChanged: Boolean, tracked: Boolean, targetLinked: Boolean): WorkProjectMove =
    when {
        !projectChanged -> WorkProjectMove.NONE
        tracked && targetLinked -> WorkProjectMove.BETWEEN_CLOUD
        tracked -> WorkProjectMove.TO_LOCAL
        targetLinked -> WorkProjectMove.TO_CLOUD
        else -> WorkProjectMove.NONE
    }
