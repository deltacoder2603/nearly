package fyi.nearly.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import fyi.nearly.core.ble.RotationStats
import fyi.nearly.core.ble.ScanAvailability
import fyi.nearly.core.model.BleDevice
import fyi.nearly.core.platform.epochMillis
import fyi.nearly.AppSettings
import fyi.nearly.ScanMode
import fyi.nearly.resources.Res
import fyi.nearly.resources.app_tagline
import fyi.nearly.resources.action_cancel
import fyi.nearly.resources.action_clear
import fyi.nearly.resources.action_save
import fyi.nearly.resources.donate_dialog_action
import fyi.nearly.resources.donate_dialog_body
import fyi.nearly.resources.donate_dialog_title
import fyi.nearly.resources.avail_bluetooth_off
import fyi.nearly.resources.avail_location_off
import fyi.nearly.resources.avail_permission
import fyi.nearly.resources.avail_permission_blocked
import fyi.nearly.resources.avail_unsupported
import fyi.nearly.resources.dbm
import fyi.nearly.resources.device_left_behind_badge
import fyi.nearly.resources.action_ok
import fyi.nearly.resources.fg_status_title
import fyi.nearly.resources.fg_status_body
import fyi.nearly.resources.fg_status_watching
import fyi.nearly.resources.fg_status_disable
import fyi.nearly.resources.watch_status_title
import fyi.nearly.resources.watch_status_body
import fyi.nearly.resources.discovery_empty_title
import fyi.nearly.resources.discovery_hint
import fyi.nearly.resources.hide_unnamed
import fyi.nearly.resources.nearby_count
import fyi.nearly.resources.paired_button
import fyi.nearly.resources.paired_sheet_empty
import fyi.nearly.resources.paired_sheet_hint
import fyi.nearly.resources.paired_sheet_title
import fyi.nearly.resources.rename_label
import fyi.nearly.resources.rename_title
import fyi.nearly.resources.a11y_donate
import fyi.nearly.resources.a11y_details
import fyi.nearly.resources.a11y_favorite
import fyi.nearly.resources.safety_entry_subtitle
import fyi.nearly.resources.safety_entry_title
import fyi.nearly.resources.settings_title
import fyi.nearly.resources.section_frozen
import fyi.nearly.resources.section_frozen_new
import fyi.nearly.resources.section_nearby
import fyi.nearly.resources.suspect_button
import fyi.nearly.resources.show_unnamed_many
import fyi.nearly.resources.show_unnamed_one
import fyi.nearly.resources.status_connected
import fyi.nearly.resources.status_paired
import fyi.nearly.resources.status_no_signal
import fyi.nearly.resources.status_via_watch
import fyi.nearly.resources.status_lost
import fyi.nearly.resources.settings_scan_off
import fyi.nearly.resources.settings_scan_interval
import fyi.nearly.resources.settings_scan_continuous
import fyi.nearly.resources.settings_interval_min
import fyi.nearly.resources.settings_interval_h
import fyi.nearly.resources.settings_interval_hm
import fyi.nearly.ui.rememberAvailabilityAction
import fyi.nearly.ui.rememberBlePermissionRecovery
import fyi.nearly.ui.theme.NearlyColors
import fyi.nearly.ui.theme.nearlyScreenBackground
import fyi.nearly.ui.theme.ExitIcon
import fyi.nearly.ui.theme.GiftIcon
import fyi.nearly.ui.theme.PencilIcon
import fyi.nearly.ui.theme.StarFilledIcon
import fyi.nearly.ui.theme.StarOutlineIcon
import fyi.nearly.ui.theme.NearlyLogo
import fyi.nearly.ui.theme.HeartIcon
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DiscoveryScreen(
    devices: List<BleDevice>,
    pairedDevices: List<BleDevice>,
    nearbyCount: Int,
    unnamedCount: Int,
    availability: ScanAvailability,
    includeUnnamed: Boolean,
    onToggleUnnamed: () -> Unit,
    onSelect: (BleDevice) -> Unit,
    onDetails: (BleDevice) -> Unit,
    onToggleFavorite: (BleDevice) -> Unit,
    onSafetyScan: () -> Unit,
    onSettings: () -> Unit,
    onDonate: () -> Unit,
    watchConnected: Boolean = false,
    watchedCount: Int = 0,
    onDisableForeground: () -> Unit = {},
    scanMode: ScanMode = ScanMode.OFF,
    onSetScanMode: (ScanMode) -> Unit = {},
    intervalMinutes: Int = 30,
    onIntervalChange: (Int) -> Unit = {},
    suspectIds: Set<String> = emptySet(),
    modifier: Modifier = Modifier,
    rotationOf: (String) -> RotationStats? = { null },
    frozen: Boolean = false,
    newSinceFreeze: Int = 0,
    onFreeze: () -> Unit = {},
    onUnfreeze: () -> Unit = {},
) {
    var showPaired by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    var onlySuspects by remember { mutableStateOf(false) }
    var showDonate by remember { mutableStateOf(false) }
    var showFgInfo by remember { mutableStateOf(false) }
    var showWatchInfo by remember { mutableStateOf(false) }
    // A coarse clock (1 min) so a pinned device's "lost for >1h" state updates over time.
    val nowMs by produceState(epochMillis()) { while (true) { delay(60_000); value = epochMillis() } }

    // Counted off the visible list, not the raw id set, so the number always matches what
    // the filter would actually show.
    val suspectCount = devices.count { it.id in suspectIds }
    // The chip disappears once nothing is suspected, so drop the filter with it — otherwise
    // the user is left staring at an empty list with no control to undo it.
    if (suspectCount == 0 && onlySuspects) onlySuspects = false
    val shownDevices = if (onlySuspects) devices.filter { it.id in suspectIds } else devices

    Box(modifier.fillMaxSize().nearlyScreenBackground()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        Header(deviceCount = nearbyCount, watchConnected = watchConnected, onWatchClick = { showWatchInfo = true })
        Spacer(Modifier.height(16.dp))
        SafetyEntry(onSafetyScan)
        Spacer(Modifier.height(18.dp))

        AnimatedVisibility(availability != ScanAvailability.READY) {
            AvailabilityBanner(availability)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            // The label carries the pinned state: a list that has quietly stopped
            // updating is indistinguishable from a list with nothing to say, so it has to
            // announce itself — with the count of what's queued up behind the pin.
            if (frozen) {
                FrozenLabel(newCount = newSinceFreeze, modifier = Modifier.weight(1f))
            } else {
                SectionLabel(stringResource(Res.string.section_nearby), Modifier.weight(1f))
            }
            // Background-activity chip, coloured by what's running: continuous tracker scan
            // (blue), interval scan (amber), or only watching your things (gray).
            val bgChipColor = when {
                scanMode == ScanMode.CONTINUOUS -> NearlyColors.Blue
                scanMode == ScanMode.INTERVAL -> Color(0xFF6E6E6E)
                watchedCount > 0 -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                else -> null
            }
            if (bgChipColor != null) {
                BackgroundStatusChip(bgChipColor) { showFgInfo = true }
                Spacer(Modifier.width(8.dp))
            }
            // Suspects the safety layer is currently watching. Doubles as a filter: in a
            // busy street the one device that matters is otherwise buried in the churn.
            if (suspectCount > 0) {
                SuspectPill(
                    count = suspectCount,
                    active = onlySuspects,
                    onClick = { onlySuspects = !onlySuspects },
                )
                Spacer(Modifier.width(8.dp))
            }
            if (pairedDevices.isNotEmpty()) {
                PairedPill(count = pairedDevices.size, onClick = { showPaired = true })
                Spacer(Modifier.width(8.dp))
            }
            SettingsButton(onClick = onSettings)
        }
        Spacer(Modifier.height(10.dp))

        // Any scroll pins the list. Fires on the *gesture*, not on settled position, so
        // the order is already fixed by the time the finger has moved a few pixels.
        LaunchedEffect(listState.isScrollInProgress) {
            if (listState.isScrollInProgress) onFreeze()
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 72.dp)
                // A press pins it too, before any scroll starts — reaching for a row is
                // the moment it must stop moving, and a tap that lands on a row that
                // slid away is the exact failure this prevents. Initial pass and no
                // consumption, so the rows still get the tap.
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent(PointerEventPass.Initial)
                                .changes.firstOrNull { it.pressed }?.let { onFreeze() }
                        }
                    }
                },
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (shownDevices.isEmpty() && availability == ScanAvailability.READY) {
                item { EmptyState() }
            }
            items(shownDevices, key = { it.id }) { device ->
                DeviceCard(
                    device = device,
                    onClick = { onSelect(device) },
                    onDetails = { onDetails(device) },
                    onToggleFavorite = { onToggleFavorite(device) },
                    rotation = rotationOf(device.id),
                    nowMs = nowMs,
                    suspect = device.id in suspectIds,
                    modifier = Modifier.animateItem(),
                )
            }
            // Hidden while filtering — "show N unnamed" would widen a list the user just
            // narrowed on purpose.
            if (!onlySuspects && (unnamedCount > 0 || includeUnnamed)) {
                item(key = "show-more") {
                    ShowMoreRow(
                        unnamedCount = unnamedCount,
                        expanded = includeUnnamed,
                        onClick = onToggleUnnamed,
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }

        DonateHeart(
            onClick = { showDonate = true },
            frozen = frozen,
            onRefresh = onUnfreeze,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(20.dp),
        )
    }

    if (showPaired) {
        PairedSheet(
            devices = pairedDevices,
            onDismiss = { showPaired = false },
            onSelect = { showPaired = false; onSelect(it) },
            onToggleFavorite = onToggleFavorite,
        )
    }

    if (showDonate) {
        AlertDialog(
            onDismissRequest = { showDonate = false },
            icon = { Icon(rememberVectorPainter(GiftIcon), contentDescription = null, tint = NearlyColors.Blue, modifier = Modifier.size(28.dp)) },
            title = { Text(stringResource(Res.string.donate_dialog_title), color = MaterialTheme.colorScheme.onBackground) },
            text = {
                Text(
                    stringResource(Res.string.donate_dialog_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            },
            confirmButton = {
                TextButton(onClick = { showDonate = false; onDonate() }) {
                    Icon(rememberVectorPainter(HeartIcon), contentDescription = null, tint = NearlyColors.Pink, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(Res.string.donate_dialog_action), color = NearlyColors.Blue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDonate = false }) {
                    Text(stringResource(Res.string.action_cancel), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                }
            },
        )
    }

    if (showFgInfo) {
        AlertDialog(
            onDismissRequest = { showFgInfo = false },
            title = { Text(stringResource(Res.string.fg_status_title)) },
            text = {
                Column {
                    Text(stringResource(Res.string.fg_status_body))
                    Spacer(Modifier.height(12.dp))
                    // Switch the background tracker scan right here.
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f))
                            .padding(2.dp),
                    ) {
                        ModeChip(stringResource(Res.string.settings_scan_off), scanMode == ScanMode.OFF) { onSetScanMode(ScanMode.OFF) }
                        ModeChip(stringResource(Res.string.settings_scan_interval), scanMode == ScanMode.INTERVAL) { onSetScanMode(ScanMode.INTERVAL) }
                        ModeChip(stringResource(Res.string.settings_scan_continuous), scanMode == ScanMode.CONTINUOUS) { onSetScanMode(ScanMode.CONTINUOUS) }
                    }
                    if (scanMode == ScanMode.INTERVAL) {
                        val min = AppSettings.INTERVAL_MIN
                        val max = AppSettings.INTERVAL_MAX
                        Slider(
                            value = intervalMinutes.toFloat(),
                            onValueChange = { v -> onIntervalChange((v / 15f).roundToInt() * 15) },
                            valueRange = min.toFloat()..max.toFloat(),
                            steps = (max - min) / 15 - 1,
                            colors = SliderDefaults.colors(thumbColor = NearlyColors.Blue, activeTrackColor = NearlyColors.Blue),
                        )
                        Text(
                            intervalChipLabel(intervalMinutes),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        )
                    }
                    if (watchedCount > 0) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            stringResource(Res.string.fg_status_watching, watchedCount),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NearlyColors.Pink,
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showFgInfo = false }) { Text(stringResource(Res.string.action_ok)) } },
            // Only offer the destructive "stop watching all" when there's something to stop.
            dismissButton = if (watchedCount > 0) {
                { TextButton(onClick = { showFgInfo = false; onDisableForeground() }) { Text(stringResource(Res.string.fg_status_disable), color = NearlyColors.Pink) } }
            } else null,
        )
    }

    if (showWatchInfo) {
        AlertDialog(
            onDismissRequest = { showWatchInfo = false },
            title = { Text(stringResource(Res.string.watch_status_title)) },
            text = { Text(stringResource(Res.string.watch_status_body)) },
            confirmButton = { TextButton(onClick = { showWatchInfo = false }) { Text(stringResource(Res.string.action_ok)) } },
        )
    }
}

/** Small top-bar status chip: a tappable glyph, sized like the settings cog. */
@Composable
private fun StatusChipGlyph(glyph: String, color: Color, label: String, onClick: () -> Unit) {
    Text(
        glyph,
        style = MaterialTheme.typography.titleMedium,
        color = color,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(6.dp)
            .semantics { contentDescription = label },
    )
}

/** Background-activity indicator — colour says which mode (blue=continuous, amber=interval,
 *  gray=watch-only). */
@Composable
private fun BackgroundStatusChip(color: Color, onClick: () -> Unit) =
    StatusChipGlyph("◉", color, stringResource(Res.string.fg_status_title), onClick)

/** "Connected to your watch" indicator. */
@Composable
private fun WatchChip(onClick: () -> Unit) =
    StatusChipGlyph("⌚", NearlyColors.Blue, stringResource(Res.string.watch_status_title), onClick)

/** A segmented chip in the scan-mode switcher (mirrors Settings' ThemeChip). */
@Composable
internal fun ModeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (selected) NearlyColors.Blue else Color.Transparent,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) NearlyColors.Cream else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun intervalChipLabel(minutes: Int): String = when {
    minutes < 60 -> stringResource(Res.string.settings_interval_min, minutes)
    minutes % 60 == 0 -> stringResource(Res.string.settings_interval_h, minutes / 60)
    else -> stringResource(Res.string.settings_interval_hm, minutes / 60, minutes % 60)
}

/** Flat 2-D floating heart (no shadow/elevation) that invites a donation. */
/**
 * One button in the corner, doing whichever job the list currently needs.
 *
 * Live, it's the donate heart. Pinned, it becomes refresh — because that is the moment
 * the user needs a way back to a live list, and putting the release control anywhere
 * else would mean a second permanent affordance for a state that is usually off. The
 * heart returning is itself the signal that the list is live again.
 */
@Composable
private fun DonateHeart(
    onClick: () -> Unit,
    frozen: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = if (frozen) onRefresh else onClick,
        modifier = modifier.size(56.dp),
        shape = CircleShape,
        color = if (frozen) NearlyColors.Blue.copy(alpha = 0.16f)
        else MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        if (frozen) {
            RefreshGlyph(tint = NearlyColors.Blue, modifier = Modifier.size(24.dp))
        } else {
            Icon(
                painter = rememberVectorPainter(HeartIcon),
                contentDescription = stringResource(Res.string.a11y_donate),
                tint = NearlyColors.Pink, // mild pastel
                modifier = Modifier.size(26.dp),
            )
        }
    }
    }
}

/** A circular arrow — drawn rather than imported, matching the other hand-drawn glyphs
 *  here and avoiding an icon dependency for one shape. */
@Composable
private fun RefreshGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val stroke = size.minDimension * 0.13f
        val r = size.minDimension * 0.36f
        val c = Offset(size.width / 2f, size.height / 2f)
        // Open arc, so the arrowhead has somewhere to sit.
        drawArc(
            color = tint,
            startAngle = 55f, sweepAngle = 285f, useCenter = false,
            topLeft = Offset(c.x - r, c.y - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        val a = 55f * (PI.toFloat() / 180f)
        val tip = Offset(c.x + cos(a) * r, c.y + sin(a) * r)
        val h = size.minDimension * 0.17f
        drawPath(
            Path().apply {
                moveTo(tip.x + h * 0.9f, tip.y - h * 0.1f)
                lineTo(tip.x - h * 0.35f, tip.y - h * 0.75f)
                lineTo(tip.x - h * 0.2f, tip.y + h * 0.8f)
                close()
            },
            tint,
        )
    }
}

/** The NEARBY label while the list is pinned. Tinted rather than merely relabelled, so
 *  a glance is enough to explain why nothing is moving. */
@Composable
private fun FrozenLabel(newCount: Int, modifier: Modifier = Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier.padding(start = 4.dp)) {
        Text(
            stringResource(Res.string.section_frozen).uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = NearlyColors.Blue,
        )
        if (newCount > 0) {
            Spacer(Modifier.width(6.dp))
            Surface(shape = RoundedCornerShape(999.dp), color = NearlyColors.Blue.copy(alpha = 0.14f)) {
                Text(
                    stringResource(Res.string.section_frozen_new, newCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = NearlyColors.Blue,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
            }
        }
    }
}

/** The "all paired" manager: every bonded device, where favourites are curated.
 *  This is the only place silent (non-advertising) paired devices appear, so the
 *  main list can stay genuinely nearby. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PairedSheet(
    devices: List<BleDevice>,
    onDismiss: () -> Unit,
    onSelect: (BleDevice) -> Unit,
    onToggleFavorite: (BleDevice) -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
            Text(
                stringResource(Res.string.paired_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(Res.string.paired_sheet_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
            )
            Spacer(Modifier.height(14.dp))
            if (devices.isEmpty()) {
                Text(
                    stringResource(Res.string.paired_sheet_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(devices, key = { it.id }) { device ->
                        DeviceCard(
                            device = device,
                            onClick = { onSelect(device) },
                            onToggleFavorite = { onToggleFavorite(device) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(deviceCount: Int, watchConnected: Boolean, onWatchClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = NearlyColors.Blue.copy(alpha = 0.10f),
            modifier = Modifier.size(58.dp),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    painter = rememberVectorPainter(NearlyLogo),
                    contentDescription = "Nearly",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(46.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Nearly", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.onBackground)
            Text(
                stringResource(Res.string.app_tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
            )
        }
        if (deviceCount > 0) {
            Surface(
                color = NearlyColors.Blue.copy(alpha = 0.12f),
                shape = RoundedCornerShape(999.dp),
            ) {
                Text(
                    stringResource(Res.string.nearby_count, deviceCount),
                    style = MaterialTheme.typography.labelLarge,
                    color = NearlyColors.Blue,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
        // A persistent "connected to your watch" info indicator, top-right.
        if (watchConnected) {
            Spacer(Modifier.width(8.dp))
            WatchChip(onClick = onWatchClick)
        }
    }
}

/** Gear that opens Settings — sits in the section row, right of the Paired pill. */
@Composable
private fun SettingsButton(onClick: () -> Unit) {
    val label = stringResource(Res.string.settings_title)
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.size(36.dp).semantics { contentDescription = label },
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                "⚙",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.62f),
            )
        }
    }
}

@Composable
private fun SafetyEntry(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, NearlyColors.Blue.copy(alpha = 0.18f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(NearlyColors.Blue.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Text("🛡️", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(Res.string.safety_entry_title), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.SemiBold)
                Text(stringResource(Res.string.safety_entry_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f))
            }
            Text("›", style = MaterialTheme.typography.titleLarge, color = NearlyColors.Blue)
        }
    }
}

@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
        modifier = modifier.padding(start = 4.dp),
    )
}

/** Touchable pill beside the NEARBY label that opens the all-paired manager. */
@Composable
private fun PairedPill(count: Int, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = NearlyColors.Blue.copy(alpha = 0.10f),
    ) {
        Text(
            stringResource(Res.string.paired_button, count),
            style = MaterialTheme.typography.labelLarge,
            color = NearlyColors.Blue,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

/** Count of currently-suspected trackers, and a toggle that narrows the list to them.
 *  Carries the same pink tint the suspect cards use, deepened while the filter is on so
 *  it's obvious the list is filtered — an unexplained short list reads as a bug. */
@Composable
private fun SuspectPill(count: Int, active: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = NearlyColors.Pink.copy(alpha = if (active) 0.38f else 0.16f)
            .compositeOver(MaterialTheme.colorScheme.surface),
    ) {
        Text(
            stringResource(Res.string.suspect_button, count),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun DeviceCard(
    device: BleDevice,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    onDetails: (() -> Unit)? = null,
    rotation: RotationStats? = null,
    nowMs: Long = 0L,
    suspect: Boolean = false,
) {
    // A flagged device gone >1h with a rotating id has likely changed address — mark its
    // border dashed (vs a solid light-red border while it's still findable).
    val gone = device.probablyGone(nowMs)
    val flagBorder = NearlyColors.Pink.copy(alpha = 0.45f)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        // A suspected tracker (live safety alert / tapped alert notification) gets a
        // pink-washed background so it stands out in the list at a glance. Composited
        // opaque — a translucent surface lets the elevation shadow bleed through as mud.
        color = if (suspect) NearlyColors.Pink.copy(alpha = 0.16f).compositeOver(MaterialTheme.colorScheme.surface)
        else MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        // "Watch this device" (flag) marks the row with a light red border (solid while
        // findable; dashed once it's probably gone).
        border = if (device.isFlagged && !gone) BorderStroke(1.5.dp, flagBorder)
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
            .then(if (device.isFlagged && gone) Modifier.dashedBorder(flagBorder, 1.5.dp, 24.dp) else Modifier),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(device)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    device.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (device.isNamed) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                )
                Spacer(Modifier.height(2.dp))
                // Second (and last) text line: the live signal, then the rotation count and a
                // "watched" marker beside it — all on one row to keep the card two lines tall.
                // The status chip stands in only when a bonded device has no live signal.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    when {
                        // bestRssi, so a device only the watch can hear still shows a
                        // reading — and shows the watch's.
                        device.bestRssi != BleDevice.RSSI_UNKNOWN -> {
                            if (device.isConnected) {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(NearlyColors.Blue))
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(
                                stringResource(Res.string.dbm, device.bestRssi),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                            )
                            // Say whose reading it is when it isn't ours: the row is
                            // reporting something this phone cannot hear on its own.
                            if (device.heardBetterRemotely) {
                                Spacer(Modifier.width(6.dp))
                                StatusChip(stringResource(Res.string.status_via_watch), showDot = false)
                            }
                        }
                        device.isConnected -> StatusChip(stringResource(Res.string.status_connected), showDot = true)
                        device.isPaired -> StatusChip(stringResource(Res.string.status_paired), showDot = false)
                        // A watched (favourite/flag/left-behind) device that's pinned but has
                        // gone silent — it isn't paired, so say so rather than mislabel it.
                        else -> StatusChip(stringResource(if (gone) Res.string.status_lost else Res.string.status_no_signal), showDot = false)
                    }
                    if (rotation != null && rotation.rotations > 0) {
                        Spacer(Modifier.width(8.dp))
                        RotationBadge(rotation)
                    }
                    if (device.isTethered) {
                        Spacer(Modifier.width(8.dp))
                        LeftBehindBadge()
                    }
                }
            }
            if (device.bestRssi != BleDevice.RSSI_UNKNOWN) {
                SignalDots(rssi = device.bestRssi)
                Spacer(Modifier.width(10.dp))
            }
            FavoriteButton(isFavorite = device.isFavorite, onClick = onToggleFavorite)
            if (onDetails != null) DetailsButton(onDetails)
        }
    }
}

/** Compact "this device has changed its id N times" badge — pink when the match is
 *  still contested (an unresolved fork). Only shown once the correlator has evidence. */
@Composable
private fun RotationBadge(rotation: RotationStats) {
    Text(
        "↻ ${rotation.rotations}×",
        style = MaterialTheme.typography.labelMedium,
        color = if (rotation.contested) NearlyColors.Pink else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
    )
}

/** "Watched for left-behind" marker: a small eye-like ring in the alert pink. Shown on the
 *  signal line of a device that has a leave/return alert set on it. */
@Composable
private fun LeftBehindBadge() {
    val label = stringResource(Res.string.device_left_behind_badge)
    Icon(
        rememberVectorPainter(ExitIcon),
        contentDescription = label,
        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
        modifier = Modifier.size(15.dp).semantics { contentDescription = label },
    )
}

/** Star toggle: filled gold when starred, hollow otherwise. Starred devices pin to
 *  the top of the main list even when not advertising. */
@Composable
private fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit) {
    val label = stringResource(Res.string.a11y_favorite)
    Box(
        Modifier.size(30.dp).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            rememberVectorPainter(if (isFavorite) StarFilledIcon else StarOutlineIcon),
            contentDescription = label,
            tint = if (isFavorite) NearlyColors.Gold else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f),
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun Avatar(device: BleDevice) {
    val bg = when {
        device.isConnected -> NearlyColors.Blue
        device.isNamed -> NearlyColors.Blue.copy(alpha = 0.12f)
        else -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f)
    }
    val fg = if (device.isConnected) NearlyColors.Cream else NearlyColors.Blue
    val initial = if (device.isNamed) device.displayName.first().uppercaseChar().toString() else "?"
    Box(
        Modifier.size(48.dp).clip(CircleShape).background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            initial,
            style = MaterialTheme.typography.titleMedium,
            color = if (device.isNamed || device.isConnected) fg else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun StatusChip(label: String, showDot: Boolean) {
    Surface(color = NearlyColors.Blue.copy(alpha = 0.14f), shape = RoundedCornerShape(999.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
            if (showDot) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(NearlyColors.Blue))
                Spacer(Modifier.width(5.dp))
            }
            Text(label, style = MaterialTheme.typography.labelLarge, color = NearlyColors.Blue)
        }
    }
}

@Composable
private fun DetailsButton(onClick: () -> Unit) {
    val label = stringResource(Res.string.a11y_details)
    Box(
        Modifier.size(30.dp).clip(CircleShape).clickable(onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "›",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
        )
    }
}

/** Four bars that fill based on RSSI strength, coloured by proximity. */
@Composable
private fun SignalDots(rssi: Int) {
    val strength = when {
        rssi >= -55 -> 4
        rssi >= -67 -> 3
        rssi >= -80 -> 2
        rssi >= -92 -> 1
        else -> 0
    }
    // On the dark theme the bright pastels glare, so use the muted ramp.
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        for (i in 1..4) {
            Box(
                Modifier
                    .width(5.dp)
                    .height((6 + i * 3).dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        if (i <= strength) NearlyColors.proximity(strength / 4f, dark = dark)
                        else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.10f),
                    ),
            )
        }
    }
}

@Composable
private fun ShowMoreRow(
    unnamedCount: Int,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = if (expanded) {
        stringResource(Res.string.hide_unnamed)
    } else if (unnamedCount == 1) {
        stringResource(Res.string.show_unnamed_one, unnamedCount)
    } else {
        stringResource(Res.string.show_unnamed_many, unnamedCount)
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = NearlyColors.Blue.copy(alpha = 0.10f),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(if (expanded) "–" else "+", style = MaterialTheme.typography.titleMedium, color = NearlyColors.Blue)
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = NearlyColors.Blue)
        }
    }
}

@Composable
private fun EmptyState() {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().padding(top = 28.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(Res.string.discovery_empty_title), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(Res.string.discovery_hint),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
            )
        }
    }
}

@Composable
private fun AvailabilityBanner(availability: ScanAvailability) {
    // For the permission case, try the OS prompt first; only once it's permanently
    // denied does [blocked] flip and we point the user at app settings instead.
    val permission = rememberBlePermissionRecovery()
    val message = when (availability) {
        ScanAvailability.BLUETOOTH_OFF -> stringResource(Res.string.avail_bluetooth_off)
        ScanAvailability.PERMISSION_REQUIRED ->
            if (permission.blocked) stringResource(Res.string.avail_permission_blocked)
            else stringResource(Res.string.avail_permission)
        ScanAvailability.LOCATION_OFF -> stringResource(Res.string.avail_location_off)
        ScanAvailability.UNSUPPORTED -> stringResource(Res.string.avail_unsupported)
        ScanAvailability.READY -> return
    }
    // Tappable recovery: request the permission / turn on the adapter / open settings
    // (UNSUPPORTED has no fix, so it isn't actionable). The chevron signals tappable.
    val fix = rememberAvailabilityAction()
    val actionable = availability != ScanAvailability.UNSUPPORTED
    val onFix: () -> Unit = {
        if (availability == ScanAvailability.PERMISSION_REQUIRED) permission.request()
        else fix(availability)
    }
    Surface(
        color = NearlyColors.Pink.copy(alpha = 0.28f).compositeOver(MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, NearlyColors.Pink.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            .then(if (actionable) Modifier.clickable(onClick = onFix) else Modifier),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            if (actionable) {
                Text("›", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f))
            }
        }
    }
}

// (Rename moved to the device detail page — DeviceDetailScreen owns the dialog now.)
