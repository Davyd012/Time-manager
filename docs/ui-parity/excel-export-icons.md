# Platform Excel export icons

- iOS uses an app-owned, 24dp outlined square-and-up-arrow vector, matching the familiar share/export silhouette without adding an SF Symbols or UIKit dependency.
- Android uses the existing Material download-to-storage glyph, appropriate for the existing CreateDocument XLSX flow. The legacy Android export helper uses the same vector.
- The shared Home toolbar and month export dialog resolve the resource through a small platform-specific expect/actual property. Settings backup/restore, import/export and share icons are unaffected. Theme tint, touch target, accessible export name, selected project/month and the file-export callback are preserved.

Verification: both selector actuals compiled and returned their expected drawable keys with resource substitutes; XML, existing Android path equality and shared call sites checked. Exact vector paths were rendered into four responsive light/dark HTML previews. Existing spreadsheet dialog regression still asserts the selected year, month and projects forwarded to export. Native Gradle build remains blocked by the pinned Gradle distribution download; Android/iOS device appearance and document picker flow not reverified.
