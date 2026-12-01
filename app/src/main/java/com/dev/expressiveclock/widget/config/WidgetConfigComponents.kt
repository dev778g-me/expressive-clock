package com.dev.expressiveclock.widget.config
import com.dev.expressiveclock.widget.render.DialGeometry
import com.dev.expressiveclock.widget.render.FaceRenderer
import com.dev.expressiveclock.widget.render.HandRenderer
import com.dev.expressiveclock.widget.OptionCarousel
import com.dev.expressiveclock.widget.ThumbnailImage
import com.dev.expressiveclock.widget.WidgetColours

import android.annotation.SuppressLint
import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.dev.expressiveclock.R
import com.dev.expressiveclock.data.ClockSettings
import com.dev.expressiveclock.data.ColourSource
import com.dev.expressiveclock.data.DateMode
import com.dev.expressiveclock.data.DigitalBackground
import com.dev.expressiveclock.data.DigitalLayout
import com.dev.expressiveclock.data.DigitalTypefaceWeight
import com.dev.expressiveclock.data.FaceFill
import com.dev.expressiveclock.data.FaceShape
import com.dev.expressiveclock.data.HandStyle
import com.dev.expressiveclock.data.IndexSet
import com.dev.expressiveclock.data.MinorIndex
import com.dev.expressiveclock.data.NumeralLayout
import com.dev.expressiveclock.data.NumeralSize
import com.dev.expressiveclock.data.NumeralSystem
import com.dev.expressiveclock.data.NumeralWidth
import com.dev.expressiveclock.data.OutlineStyle
import com.dev.expressiveclock.data.WidgetColorSwatch
import com.dev.expressiveclock.data.WidgetConfig
import com.dev.expressiveclock.data.WidgetFontFamily
import com.dev.expressiveclock.data.WidgetType
import java.util.Locale
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

internal val CURATED_SHAPES = listOf(
    FaceShape.CIRCLE,
    FaceShape.ROUNDED_SQUARE,
)

internal val CURATED_HANDS = listOf(
    HandStyle.BATON,
    HandStyle.NEEDLE,
    HandStyle.LEAF,
    HandStyle.TAPER,
    HandStyle.ARROW,
)

internal enum class DigitalLabelState {
    NONE,
    DAY_ONLY,
    DATE_ONLY,
    BOTH,
}

@Composable
fun WidgetFontFamily.toComposeFontFamily(weight: Int = 400): FontFamily = when (this) {
    WidgetFontFamily.GOOGLE_SANS -> FontFamily(
        Font(
            resId = R.font.google_sans_flex,
            weight = FontWeight(weight.coerceIn(1, 1000)),
            variationSettings = FontVariation.Settings(
                FontVariation.Setting("opsz", 144f),
                FontVariation.Setting("wdth", 25f),
                FontVariation.Setting("wght", weight.coerceIn(1, 1000).toFloat()),
            ),
        )
    )
    WidgetFontFamily.GOOGLE_SANS_NORMAL -> FontFamily(
        Font(
            resId = R.font.google_sans_flex,
            weight = FontWeight(weight.coerceIn(1, 1000)),
            variationSettings = FontVariation.Settings(
                FontVariation.Setting("opsz", 144f),
                FontVariation.Setting("wdth", 100f),
                FontVariation.Setting("wght", weight.coerceIn(1, 1000).toFloat()),
            ),
        )
    )
    WidgetFontFamily.SERIF -> FontFamily.Serif
    WidgetFontFamily.MONOSPACE -> FontFamily.Monospace
    WidgetFontFamily.CURSIVE -> FontFamily.Cursive
}

/**
 * The refined Widget Customisation Screen matching the visual mockups.
 */
@Composable
internal fun TypefaceChooserCardRow(
    value: WidgetFontFamily,
    onSelect: (WidgetFontFamily) -> Unit,
) {
    val listState = rememberLazyListState()
    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 0.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
    ) {
        items(WidgetFontFamily.entries, key = { it.name }) { fontOption ->
            val selected = fontOption == value
            val fontFam = fontOption.toComposeFontFamily()

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier
                    .width(108.dp)
                    .height(68.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelect(fontOption) },
            ) {
                Column(
                    modifier = Modifier.padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "12:45",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = fontFam,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    Text(
                        text = fontOption.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
internal fun DigitalControls(
    config: WidgetConfig,
    onUpdate: (WidgetConfig) -> Unit,
) {
    val availableWeights = remember(config.digitalFont) {
        when (config.digitalFont) {
            WidgetFontFamily.GOOGLE_SANS, WidgetFontFamily.GOOGLE_SANS_NORMAL -> listOf(
                DigitalTypefaceWeight.THIN,
                DigitalTypefaceWeight.REGULAR,
                DigitalTypefaceWeight.MEDIUM,
                DigitalTypefaceWeight.BOLD,
            )
            WidgetFontFamily.SERIF, WidgetFontFamily.MONOSPACE -> listOf(
                DigitalTypefaceWeight.REGULAR,
                DigitalTypefaceWeight.BOLD,
            )
            WidgetFontFamily.CURSIVE -> listOf(
                DigitalTypefaceWeight.REGULAR,
            )
        }
    }

    val currentWeight = if (config.digitalWeight in availableWeights) config.digitalWeight else availableWeights.first()
    val selectableLayouts = remember {
        listOf(DigitalLayout.STACKED, DigitalLayout.HORIZONTAL, DigitalLayout.COMPACT)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionHeader("Layout")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            selectableLayouts.forEach { layout ->
                val selected = config.digitalLayout == layout
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .height(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onUpdate(config.copy(digitalLayout = layout)) },
                ) {
                    Column(
                        modifier = Modifier.padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = when (layout) {
                                DigitalLayout.STACKED -> "08 30"
                                DigitalLayout.HORIZONTAL -> "08:30"
                                DigitalLayout.COMPACT -> "08:30"
                                else -> "08:30"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = layout.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        SectionHeader("Typeface")
        TypefaceChooserCardRow(
            value = config.digitalFont,
            onSelect = { newFont ->
                val newWeights = when (newFont) {
                    WidgetFontFamily.GOOGLE_SANS, WidgetFontFamily.GOOGLE_SANS_NORMAL -> listOf(
                        DigitalTypefaceWeight.THIN,
                        DigitalTypefaceWeight.REGULAR,
                        DigitalTypefaceWeight.MEDIUM,
                        DigitalTypefaceWeight.BOLD,
                    )
                    WidgetFontFamily.SERIF, WidgetFontFamily.MONOSPACE -> listOf(
                        DigitalTypefaceWeight.REGULAR,
                        DigitalTypefaceWeight.BOLD,
                    )
                    WidgetFontFamily.CURSIVE -> listOf(
                        DigitalTypefaceWeight.REGULAR,
                    )
                }
                val safeWeight = if (config.digitalWeight in newWeights) config.digitalWeight else newWeights.first()
                onUpdate(config.copy(digitalFont = newFont, digitalWeight = safeWeight))
            },
        )

        SectionHeader("Weight")
        Box(modifier = Modifier.animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))) {
            OptionGroupSimple(
                value = currentWeight,
                options = availableWeights,
                optionLabel = { it.label },
                onSelect = { onUpdate(config.copy(digitalWeight = it)) },
            )
        }

        SectionHeader("Background")
        OptionGroupSimple(
            value = config.digitalBackground,
            options = listOf(DigitalBackground.NONE, DigitalBackground.FILLED),
            optionLabel = {
                when (it) {
                    DigitalBackground.NONE -> "None"
                    else -> "Filled"
                }
            },
            onSelect = { onUpdate(config.copy(digitalBackground = it)) },
        )

        ControlSwitchRow(
            title = "Date",
            checked = config.showDate,
            onChange = { onUpdate(config.copy(showDate = it)) },
        )

        ControlSwitchRow(
            title = "Day",
            checked = config.showDayOfWeek,
            onChange = { onUpdate(config.copy(showDayOfWeek = it)) },
        )

    }
}
@Composable
internal fun AnalogControls(
    config: WidgetConfig,
    settings: ClockSettings,
    onUpdate: (WidgetConfig) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionHeader("Shape")
        OptionGroupSimple(
            value = config.shape,
            options = CURATED_SHAPES,
            optionLabel = {
                when (it) {
                    FaceShape.CIRCLE -> "Circle"
                    FaceShape.ROUNDED_SQUARE -> "Rounded"
                    else -> it.label
                }
            },
            onSelect = { onUpdate(config.copy(shape = it)) },
        )

        val paddingSteps = listOf(2, 4, 8, 12, 16, 24)
        val paddingIndex = paddingSteps.indexOf(config.clockPadding).coerceAtLeast(0).toFloat()
        Column(modifier = Modifier.padding(vertical = 6.dp)) {
            Text(text = "Padding: ${config.clockPadding}dp", style = MaterialTheme.typography.labelLarge)
            Slider(
                value = paddingIndex,
                onValueChange = { idx ->
                    val i = idx.roundToInt().coerceIn(0, paddingSteps.lastIndex)
                    onUpdate(config.copy(clockPadding = paddingSteps[i]))
                },
                valueRange = 0f..(paddingSteps.size - 1).toFloat(),
                steps = paddingSteps.size - 2,
            )
        }

        SectionHeader("Background")
        OptionGroupSimple(
            value = config.faceFill,
            options = FaceFill.entries,
            optionLabel = { it.label },
            onSelect = { onUpdate(config.copy(faceFill = it)) },
        )

        IndexCarousel(
            label = "Clock face",
            value = config.minorIndices,
            settings = settings,
            config = config,
            onSelect = { onUpdate(config.copy(minorIndices = it)) },
        )

        HandCarousel(
            label = "Hands",
            value = config.hourHand,
            settings = settings,
            config = config,
            lengthR = DialGeometry.MINUTE_LENGTH,
            widthR = DialGeometry.MINUTE_WIDTH,
            tailR = DialGeometry.MINUTE_TAIL,
            colour = { it.hourHand },
        ) { style ->
            onUpdate(config.copy(hourHand = style, minuteHand = style))
        }

        ControlSwitchRow(
            title = "Second hand",
            checked = config.secondHand != HandStyle.OFF,
            onChange = { enabled ->
                onUpdate(config.copy(secondHand = if (enabled) HandStyle.BATON else HandStyle.OFF))
            },
        )

        ControlSwitchRow(
            title = "Numerals",
            checked = config.numerals != NumeralSystem.NONE,
            onChange = { enabled ->
                onUpdate(config.copy(numerals = if (enabled) NumeralSystem.ARABIC else NumeralSystem.NONE))
            },
        )

        AnimatedVisibility(
            visible = config.numerals != NumeralSystem.NONE,
            enter = fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                    expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
            exit = fadeOut(tween(220, easing = FastOutSlowInEasing)) +
                   shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SectionHeader("Typeface")
                TypefaceChooserCardRow(
                    value = config.analogFont,
                    onSelect = { newFont ->
                        val newWeights = when (newFont) {
                            WidgetFontFamily.GOOGLE_SANS, WidgetFontFamily.GOOGLE_SANS_NORMAL -> listOf(
                                DigitalTypefaceWeight.THIN,
                                DigitalTypefaceWeight.REGULAR,
                                DigitalTypefaceWeight.MEDIUM,
                                DigitalTypefaceWeight.BOLD,
                            )
                            WidgetFontFamily.SERIF, WidgetFontFamily.MONOSPACE -> listOf(
                                DigitalTypefaceWeight.REGULAR,
                                DigitalTypefaceWeight.BOLD,
                            )
                            WidgetFontFamily.CURSIVE -> listOf(
                                DigitalTypefaceWeight.REGULAR,
                            )
                        }
                        val safeWeight = if (config.analogWeight in newWeights) config.analogWeight else newWeights.first()
                        onUpdate(config.copy(analogFont = newFont, analogWeight = safeWeight))
                    },
                )

                val availableAnalogWeights = remember(config.analogFont) {
                    when (config.analogFont) {
                        WidgetFontFamily.GOOGLE_SANS, WidgetFontFamily.GOOGLE_SANS_NORMAL -> listOf(
                            DigitalTypefaceWeight.THIN,
                            DigitalTypefaceWeight.REGULAR,
                            DigitalTypefaceWeight.MEDIUM,
                            DigitalTypefaceWeight.BOLD,
                        )
                        WidgetFontFamily.SERIF, WidgetFontFamily.MONOSPACE -> listOf(
                            DigitalTypefaceWeight.REGULAR,
                            DigitalTypefaceWeight.BOLD,
                        )
                        WidgetFontFamily.CURSIVE -> listOf(
                            DigitalTypefaceWeight.REGULAR,
                        )
                    }
                }

                val currentAnalogWeight = if (config.analogWeight in availableAnalogWeights) config.analogWeight else availableAnalogWeights.first()

                SectionHeader("Weight")
                Box(modifier = Modifier.animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))) {
                    OptionGroupSimple(
                        value = currentAnalogWeight,
                        options = availableAnalogWeights,
                        optionLabel = { it.label },
                        onSelect = { onUpdate(config.copy(analogWeight = it)) },
                    )
                }

                SectionHeader("Numeral placement")
                OptionGroupSimple(
                    value = config.numeralLayout,
                    options = NumeralLayout.entries,
                    optionLabel = {
                        when (it) {
                            NumeralLayout.CIRCLE_UPRIGHT -> "Circle"
                            NumeralLayout.SHAPE_UPRIGHT -> "Shape"
                            NumeralLayout.SHAPE_ROTATED -> "Turned"
                        }
                    },
                    onSelect = { onUpdate(config.copy(numeralLayout = it)) },
                )

                SectionHeader("Numeral size")
                OptionGroupSimple(
                    value = config.numeralSize,
                    options = NumeralSize.entries,
                    optionLabel = { it.label },
                    onSelect = { onUpdate(config.copy(numeralSize = it)) },
                )
            }
        }
    }



}
@Composable
internal fun DigitalPreview(
    config: WidgetConfig,
    settings: ClockSettings,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val wallpaper = rememberWallpaperBitmap()
    val isDark = isSystemInDarkTheme()

    val colours = remember(settings, config.colour, config.palette, config.swatch) {
        WidgetColours.resolve(context, config, settings)
    }

    val faceColor = Color(colours.face)
    val outlineColor = Color(colours.outline)

    val targetHourColor = config.digitalHourColor?.let { Color(it) } ?: Color(colours.hourHand)
    val targetColonColor = config.digitalColonColor?.let { Color(it) } ?: Color(colours.onFace)
    val targetMinuteColor = config.digitalMinuteColor?.let { Color(it) } ?: Color(colours.minuteHand)
    val targetDayColor = config.digitalDayColor?.let { Color(it) } ?: Color(colours.minor)
    val targetDateColor = config.digitalDateColor?.let { Color(it) } ?: Color(colours.minor)

    val hourColor by animateColorAsState(targetHourColor, tween(220), label = "hourColorAnim")
    val colonColor by animateColorAsState(targetColonColor, tween(220), label = "colonColorAnim")
    val minuteColor by animateColorAsState(targetMinuteColor, tween(220), label = "minuteColorAnim")
    val dayColor by animateColorAsState(targetDayColor, tween(220), label = "dayColorAnim")
    val dateColor by animateColorAsState(targetDateColor, tween(220), label = "dateColorAnim")

    val isStacked = config.digitalLayout == DigitalLayout.STACKED
    val isCompact = config.digitalLayout == DigitalLayout.COMPACT
    val isCursive = config.digitalFont == WidgetFontFamily.CURSIVE

    val previewCardHeight by animateDpAsState(
        targetValue = if (isStacked) 310.dp else 250.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "previewCardHeightAnim",
    )

    Box(
        modifier
            .fillMaxWidth()
            .height(previewCardHeight)
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (wallpaper != null) {
            Image(
                bitmap = wallpaper,
                contentDescription = "Wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
            )
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = when (config.digitalBackground) {
                DigitalBackground.FILLED -> faceColor
                else -> Color.Transparent
            },
            border = if (config.digitalBackground == DigitalBackground.OUTLINED) {
                BorderStroke(3.dp, outlineColor)
            } else null,
            modifier = Modifier
                .padding(6.dp)
                .fillMaxSize(),
        ) {
            val fontFam = config.digitalFont.toComposeFontFamily(config.digitalWeight.weightInt)
            val targetWeight = FontWeight(config.digitalWeight.weightInt)

            val timeFontSize by animateFloatAsState(
                targetValue = when {
                    isStacked -> 68f
                    isCompact -> 38f
                    else -> 72f
                },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
                label = "fontSizeAnim",
            )

            val stackedLineHeightMultiplier = if (isCursive) 0.88f else 0.78f
            val timeBoxHeight = if (isStacked) {
                if (isCursive) 140.dp else 120.dp
            } else if (isCompact) 52.dp else 78.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val targetStatePair = Pair(isStacked, config.digitalFont)

                AnimatedContent(
                    targetState = targetStatePair,
                    transitionSpec = {
                        if (initialState.first != targetState.first) {
                            (fadeIn(tween(220)) + scaleIn(spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy), initialScale = 0.94f))
                                .togetherWith(fadeOut(tween(180)) + scaleOut(spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy), targetScale = 0.94f))
                        } else {
                            fadeIn(tween(260, easing = FastOutSlowInEasing))
                                .togetherWith(fadeOut(tween(220, easing = FastOutSlowInEasing)))
                        }
                    },
                    label = "stackedLayoutTransition",
                    modifier = Modifier.fillMaxWidth(),
                ) { (isStackedLayout, _) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(timeBoxHeight),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isStackedLayout) {
                                val stackedAnnotatedText = remember(hourColor, minuteColor) {
                                    buildAnnotatedString {
                                        withStyle(SpanStyle(color = hourColor)) {
                                            append("08")
                                        }
                                        append("\n")
                                        withStyle(SpanStyle(color = minuteColor)) {
                                            append("30")
                                        }
                                    }
                                }
                                Text(
                                    text = stackedAnnotatedText,
                                    style = MaterialTheme.typography.displayLargeEmphasized.copy(
                                        fontFamily = fontFam,
                                        fontWeight = targetWeight,
                                        fontSize = timeFontSize.sp,
                                        lineHeight = (timeFontSize * stackedLineHeightMultiplier).sp,
                                        textAlign = TextAlign.Center,
                                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                                    ),
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = "08",
                                        style = MaterialTheme.typography.displayLargeEmphasized.copy(
                                            fontFamily = fontFam,
                                            fontWeight = targetWeight,
                                            fontSize = timeFontSize.sp,
                                        ),
                                        color = hourColor,
                                    )
                                    Text(
                                        text = ":",
                                        style = MaterialTheme.typography.displayLargeEmphasized.copy(
                                            fontFamily = fontFam,
                                            fontWeight = targetWeight,
                                            fontSize = timeFontSize.sp,
                                        ),
                                        color = colonColor,
                                    )
                                    Text(
                                        text = if (config.showSeconds && !isCompact) "30:45" else "30",
                                        style = MaterialTheme.typography.displayLargeEmphasized.copy(
                                            fontFamily = fontFam,
                                            fontWeight = targetWeight,
                                            fontSize = timeFontSize.sp,
                                        ),
                                        color = minuteColor,
                                    )
                                }
                            }
                        }

                        val labelState = when {
                            config.showDayOfWeek && config.showDate -> DigitalLabelState.BOTH
                            config.showDayOfWeek -> DigitalLabelState.DAY_ONLY
                            config.showDate -> DigitalLabelState.DATE_ONLY
                            else -> DigitalLabelState.NONE
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimatedContent(
                                targetState = labelState,
                                transitionSpec = {
                                    fadeIn(tween(240, easing = FastOutSlowInEasing))
                                        .togetherWith(fadeOut(tween(180, easing = FastOutSlowInEasing)))
                                },
                                label = "labelStateCrossfade",
                            ) { targetLabelState ->
                                when (targetLabelState) {
                                    DigitalLabelState.NONE -> {
                                        Spacer(Modifier.height(0.dp))
                                    }
                                    DigitalLabelState.DAY_ONLY -> {
                                        Text(
                                            text = "MON",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = fontFam,
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                            color = dayColor,
                                        )
                                    }
                                    DigitalLabelState.DATE_ONLY -> {
                                        Text(
                                            text = "OCT 27",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = fontFam,
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                            color = dateColor,
                                        )
                                    }
                                    DigitalLabelState.BOTH -> {
                                        Row(
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "MON",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = fontFam,
                                                    fontWeight = FontWeight.SemiBold,
                                                ),
                                                color = dayColor,
                                            )
                                            Text(
                                                text = ", ",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = fontFam,
                                                    fontWeight = FontWeight.SemiBold,
                                                ),
                                                color = dateColor,
                                            )
                                            Text(
                                                text = "OCT 27",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = fontFam,
                                                    fontWeight = FontWeight.SemiBold,
                                                ),
                                                color = dateColor,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AnalogPreview(
    config: WidgetConfig,
    settings: ClockSettings,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val wallpaper = rememberWallpaperBitmap()
    val isDark = isSystemInDarkTheme()

    Box(
        modifier
            .fillMaxWidth()
            .height(250.dp)
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (wallpaper != null) {
            Image(
                bitmap = wallpaper,
                contentDescription = "Wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
            )
        }

        val bitmap: Bitmap = remember(config, settings, density) {
            val px = with(density) { 360.dp.toPx() }.toInt()
            renderStill(context, config, settings, px, px)
        }

        Box(
            modifier = Modifier
                .size(220.dp)
                .aspectRatio(1f),
            contentAlignment = Alignment.Center,
        ) {
            Crossfade(
                targetState = bitmap,
                animationSpec = tween(durationMillis = 200),
                label = "analogBitmapCrossfade",
            ) { currentBitmap ->
                Image(
                    bitmap = currentBitmap.asImageBitmap(),
                    contentDescription = "Analog Preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
internal fun HandCarousel(
    label: String,
    value: HandStyle,
    settings: ClockSettings,
    config: WidgetConfig,
    lengthR: Float,
    widthR: Float,
    tailR: Float,
    colour: (FaceRenderer.Colours) -> Int,
    onSelect: (HandStyle) -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    OptionCarousel(
        label = label,
        value = value,
        options = CURATED_HANDS,
        optionLabel = { it.label },
        onSelect = onSelect,
    ) { style, selected ->
        val colours = remember(settings, config.colour, config.palette, config.swatch) {
            WidgetColours.resolve(context, config, settings)
        }
        val ink = if (selected) MaterialTheme.colorScheme.onPrimary.toArgb() else colour(colours)
        val pin = if (selected) ink else colours.pin
        val bitmap = remember(style, ink, pin, density) {
            val px = with(density) { 62.dp.toPx() }
            HandRenderer.render(
                style, ink, px / 2f, lengthR, widthR, tailR, DialGeometry.PIN_DIAMETER, pin,
            )
        }
        ThumbnailImage(bitmap, style.label)
    }
}

@Composable
internal fun IndexCarousel(
    label: String,
    value: MinorIndex,
    settings: ClockSettings,
    config: WidgetConfig,
    onSelect: (MinorIndex) -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    OptionCarousel(
        label = label,
        value = value,
        options = MinorIndex.entries,
        optionLabel = { it.label },
        onSelect = onSelect,
    ) { option, selected ->
        val onCell = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
        if (option == MinorIndex.NONE) {
            Text("None", style = MaterialTheme.typography.labelLarge, color = onCell)
        } else {
            val ink = onCell.toArgb()
            val bitmap = remember(option, settings, config.colour, config.palette, config.swatch, ink, density) {
                val px = with(density) { 62.dp.toPx() }.toInt()
                val probe = config.copy(
                    shape = FaceShape.CIRCLE,
                    faceFill = FaceFill.NONE,
                    outline = OutlineStyle.NONE,
                    numerals = NumeralSystem.NONE,
                    indexSet = IndexSet.NONE,
                    minorIndices = option,
                    date = DateMode.NONE,
                )
                val base = WidgetColours.resolve(context, probe, settings)
                FaceRenderer.render(
                    context, probe,
                    FaceRenderer.Colours(
                        face = base.face, onFace = ink, minor = ink, outline = ink, accent = ink,
                        hourHand = ink, minuteHand = ink, secondHand = ink, pin = ink,
                    ),
                    px, px,
                ).bitmap
            }
            ThumbnailImage(bitmap, option.label)
        }
    }
}

internal fun renderStill(
    context: Context,
    config: WidgetConfig,
    settings: ClockSettings,
    w: Int,
    h: Int,
): Bitmap {
    val colours = WidgetColours.resolve(context, config, settings)
    val face = FaceRenderer.render(context, config, colours, w, h)
    val canvas = Canvas(face.bitmap)

    fun hand(style: HandStyle, colour: Int, lengthR: Float, widthR: Float, tailR: Float, minutes: Float) {
        if (style == HandStyle.OFF) return
        val bmp = HandRenderer.render(style, colour, face.rMin, lengthR, widthR, tailR, 0f, colours.pin)
        canvas.save()
        canvas.rotate(minutes * 6f, face.cx, face.cy)
        canvas.drawBitmap(bmp, face.cx - bmp.width / 2f, face.cy - bmp.height / 2f, null)
        canvas.restore()
    }
    hand(config.hourHand, colours.hourHand, DialGeometry.HOUR_LENGTH, DialGeometry.HOUR_WIDTH, DialGeometry.HOUR_TAIL, 50.75f)
    hand(config.minuteHand, colours.minuteHand, DialGeometry.MINUTE_LENGTH, DialGeometry.MINUTE_WIDTH, DialGeometry.MINUTE_TAIL, 9f)
    hand(config.secondHand, colours.secondHand, DialGeometry.SECOND_LENGTH, DialGeometry.SECOND_WIDTH, DialGeometry.SECOND_TAIL, 35f)
    if (config.centrePin) {
        canvas.drawCircle(
            face.cx, face.cy, DialGeometry.PIN_DIAMETER * face.rMin / 2f,
            Paint(Paint.ANTI_ALIAS_FLAG).also { it.color = colours.pin },
        )
    }
    return face.bitmap
}

@Composable
internal fun <T> OptionGroupSimple(
    value: T,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val selected = option == value
            ToggleButton(checked = selected, onCheckedChange = { onSelect(option) }) {
                Text(optionLabel(option))
            }
        }
    }
}

@Composable
internal fun ControlSwitchRow(
    title: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    ListItem(
        modifier = Modifier.fillMaxWidth(),
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = onChange,
            )
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
internal fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 14.dp, bottom = 4.dp),
    )
}

@SuppressLint("MissingPermission")
@Composable
internal fun rememberWallpaperBitmap(): ImageBitmap? {
    val context = LocalContext.current
    return remember {
        try {
            val wallpaperManager = WallpaperManager.getInstance(context)
            @Suppress("MissingPermission")
            val drawable = wallpaperManager.drawable
            drawable?.toBitmap()?.asImageBitmap()
        } catch (e: Exception) {
            null
        }
    }
}
