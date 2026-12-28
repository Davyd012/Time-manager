package no.timnor.app.shared.platform.documents

import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.backup_download
import org.jetbrains.compose.resources.DrawableResource

// Android exports via the system document picker, so use the existing download glyph.
internal actual val excelExportIcon: DrawableResource
    get() = Res.drawable.backup_download
