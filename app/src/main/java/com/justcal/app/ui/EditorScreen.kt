package com.justcal.app.ui

import androidx.compose.animation.animateContentSize
import com.justcal.app.ui.theme.CalMotion
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import com.justcal.app.ui.CalButton as Button
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.justcal.app.ocr.LabelBasis
import com.justcal.app.ocr.PackageScanPrefill
import com.justcal.app.ocr.matchEvidence
import com.justcal.app.domain.Retention
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.justcal.app.R
import com.justcal.app.domain.*
import com.justcal.app.ui.theme.CalSpacing
import com.justcal.app.ui.theme.CalLayout

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun CheckFoodScreen(
    state: EditorState, editing: Boolean, onChange: (FoodField, String) -> Unit,
    onSave: () -> Unit, onDelete: () -> Unit, onBack: () -> Unit, onRetry: () -> Unit,
    scan: PackageScanPrefill? = null, claimInitialFocus: () -> Boolean = { false },
    onChangeDate: (Long) -> Unit = {}, onDuplicate: (Long) -> Unit = {},
    onMatchAction: (String) -> Unit = {}, onInspectMatch: (String) -> Unit = {},
    onSelectMatch: (String) -> Unit = {},
    onRetention: (Retention) -> Unit = {}, onProductDetails: (ProductDetails) -> Unit = {},
) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var actions by rememberSaveable { mutableStateOf(false) }
    var dateAction by rememberSaveable { mutableStateOf<String?>(null) }
    val focus = LocalFocusManager.current
    val fieldFocus = remember { FoodField.entries.associateWith { FocusRequester() } }
    val keyboard = LocalSoftwareKeyboardController.current
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    var firstFocusHandled by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(lifecycle, state.loading) {
        if (!firstFocusHandled && !state.loading && lifecycle.isAtLeast(Lifecycle.State.RESUMED)) {
            firstFocusHandled = true
            if (!editing && state.draft.name.isEmpty() && claimInitialFocus()) {
                withFrameNanos { }
                fieldFocus.getValue(FoodField.NAME).requestFocus()
                keyboard?.show()
            }
        }
    }
    var validateFocus by remember { mutableStateOf(false) }
    LaunchedEffect(validateFocus, state.errors) {
        if (validateFocus) {
            FoodField.entries.firstOrNull { it in state.errors }?.let { fieldFocus.getValue(it).requestFocus() }
            validateFocus = false
        }
    }
    val direction = LocalLayoutDirection.current
    val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    BoxWithConstraints {
        // Short windows cannot fit the app bar, enlarged field and pinned action above the IME.
        // IME Done / Back restores the chrome; keep the editing viewport unobstructed meanwhile.
        val compactIme = imeBottom > 0.dp && (maxHeight - imeBottom < 280.dp)
        Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (!compactIme) TopAppBar(
                    title = {
                        Column {
                            Text(stringResource(if (editing) R.string.edit_food else R.string.add_food), style = MaterialTheme.typography.titleLarge)
                            state.dayEpoch?.let {
                                val locale = LocalConfiguration.current.locales[0]
                                Text(java.time.LocalDate.ofEpochDay(it).format(
                                    java.time.format.DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.MEDIUM).withLocale(locale)),
                                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    },
                    navigationIcon = { IconButton(onClick = onBack) { CalIcon(R.drawable.ic_back, stringResource(R.string.close)) } },
                    actions = {
                        if (editing && !state.missing) Box {
                            IconButton(onClick = { actions = true }, enabled = !state.busy && !state.loading && !state.completed) {
                                CalIcon(R.drawable.ic_more, stringResource(R.string.entry_actions))
                            }
                            EntryActionsMenu(expanded = actions, onDismiss = { actions = false }) { action ->
                                focus.clearFocus()
                                keyboard?.hide()
                                when (action) {
                                    EntryAction.DUPLICATE -> dateAction = "duplicate"
                                    EntryAction.CHANGE_DATE -> dateAction = "move"
                                    EntryAction.DELETE -> confirmDelete = true
                                }
                            }
                        }
                    },
                )
            },
            bottomBar = {
                if (!compactIme) Box(
                    Modifier.fillMaxWidth()
                        .windowInsetsPadding(
                            WindowInsets.navigationBars.union(WindowInsets.ime)
                                .union(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
                        )
                        .wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = CalLayout.readingWidth).fillMaxWidth()
                        .padding(horizontal = CalSpacing.page, vertical = CalSpacing.related),
                ) {
                    Button(
                        onClick = { focus.clearFocus(); validateFocus = true; onSave() },
                        enabled = !state.busy && !state.loading && !state.missing,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
                    ) {
                        Text(stringResource(if (state.busy) R.string.saving else if (editing) R.string.save_changes else R.string.save_food))
                    }
                }
            },
        ) { padding ->
            val buttonSpace = (padding.calculateBottomPadding() - imeBottom).coerceAtLeast(0.dp) + 16.dp
            val buttonSpacePx = with(LocalDensity.current) { buttonSpace.toPx() }
            val defaultBringIntoView = LocalBringIntoViewSpec.current
            val bringIntoView = remember(defaultBringIntoView, buttonSpacePx) {
                object : BringIntoViewSpec {
                    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
                        defaultBringIntoView.calculateScrollDistance(
                            offset, size, (containerSize - buttonSpacePx).coerceAtLeast(0f),
                        )
                }
            }
            // Focus scrolling clears the action overlay without clipping content behind it.
            CompositionLocalProvider(LocalBringIntoViewSpec provides bringIntoView) {
                Column(
                    // Keep the viewport behind the floating button; reserve its height at the scroll end.
                    Modifier.fillMaxSize().padding(
                        start = padding.calculateStartPadding(direction), end = padding.calculateEndPadding(direction),
                        top = padding.calculateTopPadding(), bottom = imeBottom,
                    ).consumeWindowInsets(padding).calContent(CalLayout.readingWidth)
                        .verticalScroll(rememberScrollState()).testTag("food_editor_scroll").padding(horizontal = CalSpacing.page)
                        .padding(top = 16.dp, bottom = buttonSpace),
                    verticalArrangement = Arrangement.spacedBy(CalSpacing.section),
                ) {
                    if (state.loading) CalLoadingRow()
                    if (state.missing) Text(stringResource(R.string.missing_entry), color = MaterialTheme.colorScheme.error)
                    if (state.storageError) {
                        Text(stringResource(R.string.storage_error), color = MaterialTheme.colorScheme.error)
                        if (editing) TextButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
                    }
                    val input: @Composable (FoodField, Modifier) -> Unit = { field, modifier ->
                        FoodInputField(field, state, onChange, modifier.focusRequester(fieldFocus.getValue(field)),
                            done = field == FoodField.AMOUNT,
                            onNext = { FoodField.entries.getOrNull(field.ordinal + 1)?.let { fieldFocus.getValue(it).requestFocus() } })
                    }
                    if (scan != null && scan.label.basis != LabelBasis.PER_100_G) {
                        Text(stringResource(R.string.ocr_basis_unknown),
                            color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                    FoodMatchSuggestions(
                        state = state,
                        baseline = scan?.matchEvidence(state.recognition),
                        onAction = onMatchAction,
                        onInspect = onInspectMatch,
                        onSelect = onSelectMatch,
                    )
                    state.recognition?.let { result ->
                        Text(stringResource(if (result.source == com.justcal.app.ai.PackageMacroAssistance.SOURCE)
                            R.string.ai_package_macro_suggestions else R.string.ai_suggestions),
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (result.conflicts.isNotEmpty()) Text(stringResource(R.string.ai_conflicts),
                            color = MaterialTheme.colorScheme.error)
                        if (scan == null) {
                            var evidence by rememberSaveable { mutableStateOf(false) }
                            TextButton(onClick = { evidence = !evidence }) { Text(stringResource(R.string.lab_raw_response)) }
                            if (evidence) androidx.compose.foundation.text.selection.SelectionContainer {
                                Text(result.evidence, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    input(FoodField.NAME, Modifier.fillMaxWidth())
                    Column(verticalArrangement = Arrangement.spacedBy(CalSpacing.related)) {
                        SectionTitle(stringResource(R.string.per_100g))
                        BoxWithConstraints {
                            val twoColumns = maxWidth >= (320.dp * LocalConfiguration.current.fontScale + CalSpacing.related)
                            Column(verticalArrangement = Arrangement.spacedBy(CalSpacing.related)) {
                                listOf(FoodField.ENERGY to FoodField.PROTEIN, FoodField.FAT to FoodField.CARBS).forEach { (first, second) ->
                                    if (twoColumns) Row(horizontalArrangement = Arrangement.spacedBy(CalSpacing.related)) {
                                        input(first, Modifier.weight(1f))
                                        input(second, Modifier.weight(1f))
                                    } else {
                                        input(first, Modifier.fillMaxWidth())
                                        input(second, Modifier.fillMaxWidth())
                                    }
                                }
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(CalSpacing.related)) {
                        if (scan?.label?.netGrams != null) Text(
                            stringResource(R.string.ocr_net_weight, nutritionText(scan.label.netGrams.value.toBigDecimal(), 2)),
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        input(FoodField.AMOUNT, Modifier.fillMaxWidth())
                        FoodProductDetails(state, scan != null && !editing, onRetention, onProductDetails)
                        Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.large) {
                            Column(Modifier.fillMaxWidth().padding(CalSpacing.dense).animateContentSize(CalMotion.size()), verticalArrangement = Arrangement.spacedBy(CalSpacing.related)) {
                                Text(stringResource(R.string.portion_preview), style = MaterialTheme.typography.labelLarge)
                                state.preview?.let { nutrition ->
                                    AnimatedNutrition(stringResource(R.string.nutrition_with_unit, nutritionText(nutrition.energyKcal, 0), stringResource(R.string.kcal)),
                                        style = MaterialTheme.typography.headlineLarge.copy(fontFeatureSettings = "tnum", color = MaterialTheme.colorScheme.primary))
                                    MacroDetail(nutrition)
                                } ?: Text(stringResource(R.string.preview_hint), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
    dateAction?.let { action ->
        EntryDateDialog(
            initialDay = if (action == "duplicate") java.time.LocalDate.now().toEpochDay() else state.dayEpoch ?: java.time.LocalDate.now().toEpochDay(),
            duplicate = action == "duplicate",
            onDismiss = { dateAction = null },
            onConfirm = { day ->
                dateAction = null
                if (action == "duplicate") onDuplicate(day) else onChangeDate(day)
            },
        )
    }
    if (confirmDelete) EntryDeleteDialog(
        onDismiss = { confirmDelete = false },
        onConfirm = { confirmDelete = false; onDelete() },
    )
    if (state.matching.pending != null && !state.matching.comparisonOpen) ReplacementDialog(
        onDismiss = { onMatchAction("cancel") },
        onConfirm = { onMatchAction("confirm") },
    )
}

@Composable
internal fun FoodInputField(
    field: FoodField, state: EditorState, onChange: (FoodField, String) -> Unit,
    modifier: Modifier = Modifier, done: Boolean = false, onNext: () -> Unit,
) {
    val focus = LocalFocusManager.current
    val label = when (field) {
        FoodField.NAME -> R.string.food_name; FoodField.ENERGY -> R.string.energy
        FoodField.PROTEIN -> R.string.protein; FoodField.FAT -> R.string.fat
        FoodField.CARBS -> R.string.carbs; FoodField.AMOUNT -> R.string.amount
    }
    val error = state.errors[field]
    val errorString = when (error) {
        InputError.REQUIRED -> R.string.error_required; InputError.NUMBER -> R.string.error_number
        InputError.PRECISION -> R.string.error_precision; InputError.NON_NEGATIVE -> R.string.error_non_negative
        InputError.POSITIVE -> R.string.error_positive; InputError.TOO_LARGE -> R.string.error_large
        null -> null
    }
    val errorMessage = errorString?.let { stringResource(it) }
    OutlinedTextField(
        value = state.draft.value(field), onValueChange = { onChange(field, it) },
        modifier = modifier.semantics { errorMessage?.let { error(it) } }, enabled = !state.busy && !state.loading && !state.missing,
        label = { Text(stringResource(label)) }, singleLine = true, isError = error != null,
        shape = MaterialTheme.shapes.medium,
        placeholder = if (field == FoodField.NAME) ({ Text(stringResource(R.string.food_hint)) }) else null,
        suffix = if (field == FoodField.NAME) null else ({
            Text(stringResource(if (field == FoodField.ENERGY) R.string.kcal else R.string.grams))
        }),
        supportingText = if (errorMessage != null) ({ Text(errorMessage, Modifier.semantics { liveRegion = LiveRegionMode.Polite }) })
            else if (field == FoodField.AMOUNT) ({ Text(stringResource(R.string.amount_helper)) }) else null,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (field == FoodField.NAME) KeyboardType.Text else KeyboardType.Decimal,
            capitalization = if (field == FoodField.NAME) KeyboardCapitalization.Sentences else KeyboardCapitalization.None,
            imeAction = if (done) ImeAction.Done else ImeAction.Next,
        ),
        keyboardActions = KeyboardActions(
            onNext = { onNext() },
            onDone = { focus.clearFocus() },
        ),
    )
}
