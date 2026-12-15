package com.sesame.app.data

internal fun isDirtyfragPatchBlocked(patch: String?): Boolean {
    val parts = patch.orEmpty().trim().split('-')
    val year = parts.getOrNull(0)?.toIntOrNull() ?: return false
    val month = parts.getOrNull(1)?.toIntOrNull() ?: return false
    return year > 2026 || (year == 2026 && month >= 8)
}
