package com.justcal.app.ui

import com.justcal.app.domain.*
import com.justcal.app.domain.Retention
import kotlinx.serialization.Serializable

@Serializable
data class MatchUndo(
    val fields: List<String>, val dirty: Set<FoodField>, val association: ProductRevision?,
    val history: Boolean, val revisionChoice: Retention? = null, val details: ProductDetails, val origin: String,
)
@Serializable
data class MatchMemory(
    val dirty: Set<FoodField> = emptySet(), val association: ProductRevision? = null,
    val fromHistory: Boolean = false, val revisionChoice: Retention? = null,
    val undo: MatchUndo? = null, val inspectedKey: String? = null,
    val details: ProductDetails = ProductDetails(),
    val origin: String = "SCAN_OR_MANUAL", val searchName: String? = null, val detailsDirty: Boolean = false,
)
fun MatchMemory.effectiveRetention(draft: FoodDraft, unavailable: Boolean, packageScan: Boolean): Retention {
    if (unavailable) return Retention.DIARY_ONLY
    if (fromHistory) return Retention.DIARY_ONLY
    val r = association ?: return if (packageScan) Retention.AUTO_PACKAGE else Retention.DIARY_ONLY
    val exact = FoodValidator::nutritionHundredths
    val sameFields = draft.name.trim() == r.name &&
        listOf(draft.energy, draft.protein, draft.fat, draft.carbs).map(exact) == listOf(r.energy, r.protein, r.fat, r.carbs)
    fun optional(text: String) = text.trim().ifBlank { null }
    val sameDetails = optional(details.brand) == r.brand && optional(details.manufacturer) == r.manufacturer &&
        optional(details.retailer) == r.retailer && optional(details.deliveryService) == r.deliveryService &&
        (if (details.packageGrams.isBlank()) null else exact(details.packageGrams)) == r.packageMassHundredths
    if (sameFields && sameDetails) return Retention.REUSE
    return revisionChoice ?: Retention.DIARY_ONLY
}
data class FoodMatchingState(
    val memory: MatchMemory = MatchMemory(), val candidates: List<FoodCandidate> = emptyList(),
    val inspected: FoodCandidate? = null, val searching: Boolean = false, val indexing: Boolean = false,
    val error: Boolean = false, val stale: Boolean = false, val truncated: Boolean = false,
    val unavailable: Boolean = false, val pending: String? = null,
    val showAll: Boolean = false,
    val alternateOffset: Int = 0, val moreVersions: Boolean = true,
    val alternateVersions: List<FoodCandidate> = emptyList(), val comparisonOpen: Boolean = false,
)
