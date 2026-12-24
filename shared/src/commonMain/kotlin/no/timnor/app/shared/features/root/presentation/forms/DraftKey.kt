package no.timnor.app.shared.features.root.presentation.forms

// Length prefixes keep different field combinations distinct and are saveable across rotation.
internal fun draftKey(vararg values: Any?): String = values.joinToString("") { value ->
    value?.toString()?.let { "${it.length}:$it" } ?: "-:"
}
