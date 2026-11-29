package com.justcal.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.justcal.app.R
import com.justcal.app.domain.*
import com.justcal.app.domain.Retention
import com.justcal.app.ui.theme.CalMotion
import com.justcal.app.ui.theme.CalSpacing

@Composable
fun FoodMatchSuggestions(
    state: EditorState,
    baseline: FoodMatchEvidence?,
    onAction: (String) -> Unit,
    onInspect: (String) -> Unit,
    onSelect: (String) -> Unit,
) {
    val matching = state.matching
    val memory = matching.memory
    val enabled = !state.busy && !state.loading
    val applied = memory.undo != null && memory.origin.endsWith("SUBSTITUTION")
    var showAlternatives by rememberSaveable { mutableStateOf(false) }
    val revisions = matching.candidates.filter { it.historyEntryUuid == null }.associateBy { it.revision.id }
    val candidates = matching.candidates.filterNot { candidate ->
        revisions[candidate.sharedRevisionId]?.revision?.draft() == candidate.revision.draft()
    }
    val hasUsefulContent = applied || candidates.isNotEmpty() || matching.error || matching.unavailable
    if (!hasUsefulContent) return

    Column(verticalArrangement = Arrangement.spacedBy(CalSpacing.related)) {
        if (applied && !showAlternatives) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = MaterialTheme.shapes.large,
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(CalSpacing.medium),
                    verticalArrangement = Arrangement.spacedBy(CalSpacing.small),
                ) {
                    Text(stringResource(R.string.match_values_applied), style = MaterialTheme.typography.labelLarge)
                    Text(memory.association?.name.orEmpty(), style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(CalSpacing.small)) {
                        TextButton(onClick = { onAction("undo") }, enabled = enabled) {
                            Text(stringResource(R.string.match_undo))
                        }
                        TextButton(onClick = { showAlternatives = true }, enabled = enabled) {
                            Text(stringResource(R.string.match_other_matches))
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(CalSpacing.micro)) {
                Text(stringResource(R.string.match_suggestions), style = MaterialTheme.typography.titleLarge)
                if (candidates.isNotEmpty()) Text(
                    stringResource(R.string.match_per_100g),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            when {
                matching.error -> {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            stringResource(R.string.match_error_short),
                            Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        TextButton(onClick = { onAction("refresh") }, enabled = enabled) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }
                matching.unavailable -> Text(
                    stringResource(R.string.match_unavailable),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            val visible = candidates.take(if (matching.showAll) 5 else 2)
            if (visible.isNotEmpty()) {
                Column {
                    visible.forEachIndexed { index, candidate ->
                        MatchCandidateRow(candidate, index, visible.size, enabled,
                            onInspect = { onInspect(candidate.key) },
                            onSelect = { onSelect(candidate.key) })
                    }
                }
            }
            if (!matching.showAll && candidates.size > 2) {
                TextButton(onClick = { onAction("more") }, enabled = enabled) {
                    Text(stringResource(R.string.match_more))
                }
            }
            if (matching.stale) {
                TextButton(onClick = { onAction("refresh") }, enabled = enabled) {
                    Text(stringResource(R.string.match_update_suggestions))
                }
            }
            if (matching.truncated) {
                Text(
                    stringResource(R.string.match_bounded_short),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (matching.comparisonOpen && matching.inspected != null) {
        FoodMatchComparisonSheet(
            state = state,
            baseline = baseline,
            onDismiss = { onAction("collapse") },
            onAction = onAction,
            onInspect = onInspect,
        )
    }
}

@Composable
private fun MatchCandidateRow(
    candidate: FoodCandidate,
    index: Int,
    count: Int,
    enabled: Boolean,
    onInspect: () -> Unit,
    onSelect: () -> Unit,
) {
    BoxWithConstraints(
        Modifier.fillMaxWidth().calGroupedRow(index, count)
            .clickable(enabled = enabled, role = Role.Button,
                onClickLabel = stringResource(R.string.match_compare), onClick = onInspect)
            .padding(CalSpacing.medium),
    ) {
        val stackAction = maxWidth < 234.dp * LocalConfiguration.current.fontScale
        Column(verticalArrangement = Arrangement.spacedBy(CalSpacing.related)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CalSpacing.small),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(CalSpacing.micro)) {
                    Text(candidate.revision.name, style = MaterialTheme.typography.titleMedium)
                    Text(candidateProvenance(candidate), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                CalIcon(R.drawable.ic_chevron)
            }

            val use: @Composable (Modifier) -> Unit = { modifier ->
                FilledTonalButton(
                    onClick = onSelect,
                    enabled = enabled,
                    modifier = modifier.heightIn(min = 48.dp),
                ) { Text(stringResource(R.string.match_use)) }
            }
            if (stackAction) {
                CandidateNutrition(candidate.revision)
                use(Modifier.align(Alignment.End))
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(CalSpacing.small),
                ) {
                    CandidateNutrition(candidate.revision, Modifier.weight(1f))
                    use(Modifier)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FoodMatchComparisonSheet(
    state: EditorState,
    baseline: FoodMatchEvidence?,
    onDismiss: () -> Unit,
    onAction: (String) -> Unit,
    onInspect: (String) -> Unit,
) {
    val matching = state.matching
    val candidate = matching.inspected ?: return
    var menu by rememberSaveable { mutableStateOf(false) }
    var forgetConfirmation by rememberSaveable { mutableStateOf(false) }

    val configuration = LocalConfiguration.current
    val resources = LocalResources.current
    val density = LocalDensity.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        CompositionLocalProvider(
            LocalConfiguration provides configuration,
            LocalResources provides resources,
            LocalDensity provides density,
        ) {
            Column(
                Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = CalSpacing.page)
                    .padding(bottom = CalSpacing.section),
                verticalArrangement = Arrangement.spacedBy(CalSpacing.related),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(CalSpacing.small)) {
                    Column(Modifier.weight(1f)) {
                        Text(candidate.revision.name, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            candidateProvenance(candidate),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (candidate.historyEntryUuid == null) {
                        Box {
                            IconButton(onClick = { menu = true }) {
                                CalIcon(R.drawable.ic_more, stringResource(R.string.entry_actions))
                            }
                            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.match_versions)) },
                                    onClick = { menu = false; onAction("versions") },
                                    enabled = matching.moreVersions,
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.match_archive)) },
                                    onClick = { menu = false; onAction("archive") },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.match_forget)) },
                                    onClick = { menu = false; forgetConfirmation = true },
                                )
                            }
                        }
                    }
                }

                when {
                    forgetConfirmation -> {
                        Text(stringResource(R.string.match_forget_warning), style = MaterialTheme.typography.bodyLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(CalSpacing.small)) {
                            TextButton(onClick = { forgetConfirmation = false }) {
                                Text(stringResource(R.string.backup_cancel))
                            }
                            TextButton(onClick = {
                                forgetConfirmation = false
                                onAction("forget")
                            }) {
                                Text(stringResource(R.string.match_forget), color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    matching.pending != null -> ReplacementPrompt(
                        onCancel = { onAction("cancel") },
                        onConfirm = { onAction("confirm") },
                    )
                    else -> {
                        FoodComparison(state.draft, baseline, candidate.revision)
                        CalButton(
                            onClick = { onAction("apply") },
                            enabled = !state.busy && !state.loading,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        ) {
                            Text(stringResource(R.string.match_use_saved))
                        }
                        if (candidate.historyEntryUuid != null) {
                            Text(
                                stringResource(R.string.match_history_selected),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        matching.alternateVersions.forEach { version ->
                            TextButton(
                                onClick = { onInspect(version.key) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    version.revision.name + " · " +
                                        nutritionText(version.revision.energy),
                                )
                            }
                        }
                        if (candidate.historyEntryUuid == null && matching.moreVersions) {
                            TextButton(onClick = { onAction("versions") }) {
                                Text(stringResource(R.string.match_versions))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CandidateNutrition(revision: ProductRevision, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    val numberStyle = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum")
    Column(modifier, verticalArrangement = Arrangement.spacedBy(CalSpacing.micro)) {
        Text(
            stringResource(R.string.nutrition_with_unit, nutritionText(revision.energy), stringResource(R.string.kcal)),
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
        )
        Text(
            stringResource(R.string.match_macros_compact, nutritionText(revision.protein),
                nutritionText(revision.fat), nutritionText(revision.carbs)),
            style = numberStyle,
            color = color,
        )
    }
}

@Composable
private fun candidateProvenance(candidate: FoodCandidate): String {
    val revision = candidate.revision
    val source = stringResource(if (candidate.historyEntryUuid == null) R.string.match_catalog else R.string.match_history_short)
    val mass = revision.packageMassHundredths?.let {
        stringResource(R.string.ocr_net_weight, nutritionText(it))
    }
    val warning = when (candidate.match?.category) {
        FoodMatchCategory.CONFLICTING -> stringResource(R.string.match_conflicting)
        FoodMatchCategory.INSUFFICIENT -> stringResource(R.string.match_insufficient)
        else -> null
    }
    return listOfNotNull(source, revision.brand, revision.manufacturer, revision.deliveryService, mass, warning)
        .joinToString(" · ")
}

@Composable
fun FoodProductDetails(
    state: EditorState,
    packageScan: Boolean,
    onRetention: (Retention) -> Unit,
    onDetails: (ProductDetails) -> Unit,
) {
    val memory = state.matching.memory
    val effective = memory.effectiveRetention(state.draft, state.matching.unavailable, packageScan)
    val enabled = !state.busy && !state.loading
    val selectedProduct = memory.association != null && !memory.fromHistory && !state.matching.unavailable
    val exactReuse = selectedProduct && effective == Retention.REUSE
    if (exactReuse || (effective == Retention.DIARY_ONLY && !selectedProduct)) return
    var retentionOptions by rememberSaveable { mutableStateOf(false) }
    var detailsExpanded by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(CalSpacing.related)) {
        if (selectedProduct) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.large,
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(CalSpacing.medium),
                    verticalArrangement = Arrangement.spacedBy(CalSpacing.small),
                ) {
                    Text(
                        stringResource(R.string.match_changes_diary_only),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    TextButton(onClick = { retentionOptions = !retentionOptions }, enabled = enabled) {
                        Text(stringResource(R.string.match_reuse_options))
                    }
                    AnimatedVisibility(
                        retentionOptions,
                        enter = CalMotion.enter(),
                        exit = CalMotion.exit(),
                    ) {
                        Column {
                            RetentionOption(
                                selected = effective == Retention.NEW_REVISION,
                                label = stringResource(R.string.match_new_version),
                                enabled = enabled,
                            ) { onRetention(Retention.NEW_REVISION) }
                            RetentionOption(
                                selected = effective == Retention.NEW_PRODUCT,
                                label = stringResource(R.string.match_different_product),
                                enabled = enabled,
                            ) { onRetention(Retention.NEW_PRODUCT) }
                            RetentionOption(
                                selected = effective == Retention.DIARY_ONLY,
                                label = stringResource(R.string.match_diary_only),
                                enabled = enabled,
                            ) { onRetention(Retention.DIARY_ONLY) }
                        }
                    }
                }
            }
        }

        if (effective in setOf(Retention.AUTO_PACKAGE, Retention.NEW_PRODUCT, Retention.NEW_REVISION)) {
            TextButton(onClick = { detailsExpanded = !detailsExpanded }, enabled = enabled) {
                Text(stringResource(R.string.match_details))
            }
            AnimatedVisibility(detailsExpanded, enter = CalMotion.enter(), exit = CalMotion.exit()) {
                CalGroup {
                    val details = memory.details
                    listOf(
                        Triple(R.string.match_brand, details.brand, { value: String -> details.copy(brand = value) }),
                        Triple(R.string.match_manufacturer, details.manufacturer, { value: String -> details.copy(manufacturer = value) }),
                        Triple(R.string.match_retailer, details.retailer, { value: String -> details.copy(retailer = value) }),
                        Triple(R.string.match_delivery, details.deliveryService, { value: String -> details.copy(deliveryService = value) }),
                        Triple(R.string.match_package_mass, details.packageGrams, { value: String -> details.copy(packageGrams = value) }),
                    ).forEach { (label, value, update) ->
                        OutlinedTextField(
                            value = value,
                            onValueChange = { onDetails(update(it.take(200))) },
                            label = { Text(stringResource(label)) },
                            enabled = enabled,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Text(
                        stringResource(R.string.match_package_hint),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun RetentionOption(
    selected: Boolean,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = onClick,
        ),
    ) {
        RadioButton(selected = selected, onClick = null, enabled = enabled)
        Text(label, Modifier.weight(1f))
    }
}

@Composable
fun ReplacementDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.match_replace_title)) },
        text = { Text(stringResource(R.string.match_replace_question)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.match_replace))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.backup_cancel))
            }
        },
    )
}

@Composable
private fun ReplacementPrompt(onCancel: () -> Unit, onConfirm: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(CalSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(CalSpacing.small),
        ) {
            Text(stringResource(R.string.match_replace_question))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(CalSpacing.small)) {
                TextButton(onClick = onCancel) {
                    Text(stringResource(R.string.backup_cancel))
                }
                TextButton(onClick = onConfirm) {
                    Text(stringResource(R.string.match_replace))
                }
            }
        }
    }
}
