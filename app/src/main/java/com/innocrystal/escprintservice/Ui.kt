package com.innocrystal.escprintservice

import android.content.Intent
import android.net.Uri
import android.provider.Settings.ACTION_BLUETOOTH_SETTINGS
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.innocrystal.escprintservice.ui.theme.OpenESCPOSPrintServiceTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpandableCard(
    header: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (open) 180f else 0f,
    )

    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(10.dp)
                .animateContentSize(
                    animationSpec =
                        tween(
                            durationMillis = 300,
                            easing = LinearOutSlowInEasing,
                        ),
                ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = {
            open = !open
        },
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                header()
                IconButton(
                    modifier = Modifier.rotate(rotation),
                    onClick = {
                        open = !open
                    },
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.arrow_drop_down_24px),
                        contentDescription = "drop down arrow",
                    )
                }
            }
            if (open) {
                content()
            }
        }
    }
}

data class Option(
    val value: Int,
    val label: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuSelect(
    options: Array<Option>,
    selectedValue: Int,
    onSelect: (value: Int) -> Unit,
    label: String = "Driver",
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedOption = options.find { it.value == selectedValue }

    return Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label)
        Box {
            TextField(
                value = selectedOption?.label ?: "",
                onValueChange = {
                    // noop
                },
                readOnly = true,
                trailingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.arrow_drop_down_24px),
                        contentDescription = "expand driver select menu",
                    )
                },
            )
            // This box is rendered on top of the TextField above and catches the clicks as we
            // cannot have clickable TextFields that are not disabled
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .clickable(
                            onClick = {
                                expanded = true
                            },
                        ),
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                },
            ) {
                options.forEach {
                    DropdownMenuItem(
                        text = {
                            Text(it.label)
                        },
                        onClick = {
                            onSelect(it.value)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun LabelledSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> LabelledTextField(
    label: String,
    value: String,
    onValueChange: (T) -> Unit,
    transform: (String) -> T?,
    keyboardType: KeyboardType = KeyboardType.Number,
) {
    var valueState by remember { mutableStateOf(value) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label)
        TextField(
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            value = valueState,
            onValueChange = {
                valueState = it
                val transformed = transform(it)
                if (transformed != null) {
                    onValueChange(transformed)
                }
            },
            isError = transform(valueState) == null,
        )
    }
}

@Composable
fun PrinterCard(
    context: PrintActivity,
    uuid: String,
    settings: PrinterSettings,
    defaultPrinterAddress: String,
) {
    ExpandableCard(
        header = {
            Column {
                Text(
                    text = settings.name,
                )
                Text(
                    text = settings.address,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        },
        content = {
            Column {
                LabelledSwitch(
                    label = "Enabled",
                    checked = settings.enabled,
                    onCheckedChange = { enabled ->
                        context.updatePrinterSetting(uuid = uuid) {
                            it.setEnabled(enabled)
                        }
                        if (!enabled && uuid == defaultPrinterAddress) {
                            // disabled printer can't be set as default
                            context.updateDefaultPrinter("")
                        }
                    },
                )
                LabelledSwitch(
                    label = "Default printer",
                    checked = uuid == defaultPrinterAddress,
                    onCheckedChange = { isDefault ->
                        if (isDefault) {
                            // disabled printer can't be set as default
                            context.updatePrinterSetting(uuid = uuid) {
                                it.setEnabled(true)
                            }
                        }
                        context.updateDefaultPrinter(address = if (isDefault) uuid else "")
                    },
                )
                LabelledSwitch(
                    label = "Keep connection alive",
                    checked = settings.keepAlive,
                    onCheckedChange = { keepAlive ->
                        context.updatePrinterSetting(uuid = uuid) {
                            it.setKeepAlive(keepAlive)
                        }
                    },
                )
                if (settings.`interface` == Interface.TCP_IP) {
                    LabelledTextField(
                        label = "Name",
                        value = settings.name,
                        transform = { name ->
                            name
                        },
                        onValueChange = { name ->
                            context.updatePrinterSetting(uuid = uuid) {
                                it.setName(name)
                            }
                        },
                        keyboardType = KeyboardType.Text,
                    )
                    LabelledTextField(
                        label = "Address and port",
                        value = settings.address,
                        transform = { address ->
                            address
                        },
                        onValueChange = { address ->
                            context.updatePrinterSetting(uuid = uuid) {
                                it.setAddress(address)
                            }
                        },
                        keyboardType = KeyboardType.Text,
                    )
                }
                Button(
                    onClick = {
                        context.deletePrinterSetting(uuid)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.elevatedButtonColors(),
                ) {
                    Text(text = "Delete this printer")
                }
                MenuSelect(
                    options =
                        arrayOf(
                            Option(value = Driver.ESC_POS_VALUE, label = "ESC / POS"),
                            Option(value = Driver.CPCL_VALUE, label = "Citizen CPCL"),
                        ),
                    selectedValue = settings.driverValue,
                    onSelect = { value ->
                        context.updatePrinterSetting(uuid = uuid) {
                            it.setDriverValue(value)
                        }
                    },
                )
                MenuSelect(
                    options = PRINTER_PROFILE_OPTIONS,
                    selectedValue = printerProfileValue(settings),
                    onSelect = { value ->
                        context.updatePrinterSetting(uuid = uuid) {
                            it.applyPrinterProfile(value)
                        }
                    },
                    label = "Paper profile",
                )
                LabelledTextField(
                    label = "DPI",
                    value = settings.dpi.toString(),
                    transform = { dpi ->
                        dpi.toIntOrNull()
                    },
                    onValueChange = { dpi ->
                        context.updatePrinterSetting(uuid = uuid) {
                            it.setDpi(dpi)
                        }
                    },
                )
                LabelledTextField(
                    label = "Printable width (dots)",
                    value = effectivePrintWidthDots(settings).toString(),
                    transform = { dots ->
                        dots.toIntOrNull()
                    },
                    onValueChange = { dots ->
                        context.updatePrinterSetting(uuid = uuid) {
                            it.setPrintWidthDots(dots)
                        }
                    },
                )
                LabelledTextField(
                    label = "Paper width (cm)",
                    value = settings.width.toString(),
                    transform = { value ->
                        value.toFloatOrNull()
                    },
                    onValueChange = { width ->
                        context.updatePrinterSetting(uuid = uuid) {
                            it.setWidth(width)
                        }
                    },
                )
                LabelledTextField(
                    label = "Paper height (cm)",
                    value = settings.height.toString(),
                    transform = { value ->
                        value.toFloatOrNull()
                    },
                    onValueChange = { height ->
                        context.updatePrinterSetting(uuid = uuid) {
                            it.setHeight(height)
                        }
                    },
                )
                LabelledTextField(
                    label = "Left margin (cm)",
                    value = settings.marginLeft.toString(),
                    transform = { cm ->
                        cm.toFloatOrNull()
                    },
                    onValueChange = { cm ->
                        context.updatePrinterSetting(uuid = uuid) {
                            it.setMarginLeft(cm)
                        }
                    },
                )
                LabelledTextField(
                    label = "Top margin (cm)",
                    value = settings.marginTop.toString(),
                    transform = { cm ->
                        cm.toFloatOrNull()
                    },
                    onValueChange = { cm ->
                        context.updatePrinterSetting(uuid = uuid) {
                            it.setMarginTop(cm)
                        }
                    },
                )
                LabelledTextField(
                    label = "Right margin (cm)",
                    value = settings.marginRight.toString(),
                    transform = { cm ->
                        cm.toFloatOrNull()
                    },
                    onValueChange = { cm ->
                        context.updatePrinterSetting(uuid = uuid) {
                            it.setMarginRight(cm)
                        }
                    },
                )
                LabelledTextField(
                    label = "Bottom margin (cm)",
                    value = settings.marginBottom.toString(),
                    transform = { cm ->
                        cm.toFloatOrNull()
                    },
                    onValueChange = { cm ->
                        context.updatePrinterSetting(uuid = uuid) {
                            it.setMarginBottom(cm)
                        }
                    },
                )
                LabelledTextField(
                    label = "Speed limit (cm/s)",
                    value = settings.speedLimit.toString(),
                    transform = { speedLimit ->
                        speedLimit.toFloatOrNull()
                    },
                    onValueChange = { speedLimit ->
                        context.updatePrinterSetting(uuid = uuid) {
                            it.setSpeedLimit(speedLimit)
                        }
                    },
                )
                LabelledTextField(
                    label = "Cut delay (s)",
                    value = settings.cutDelay.toString(),
                    transform = { cutDelay ->
                        cutDelay.toFloatOrNull()
                    },
                    onValueChange = { cutDelay ->
                        context.updatePrinterSetting(uuid = uuid) {
                            it.setCutDelay(cutDelay)
                        }
                    },
                )
                LabelledSwitch(
                    label = "Cut after each page",
                    checked = settings.cut,
                    onCheckedChange = { cut ->
                        context.updatePrinterSetting(uuid = uuid) {
                            it.setCut(cut)
                        }
                    },
                )
                LabelledSwitch(
                    label = "Skip white space at page end",
                    checked = settings.skipWhiteLinesAtPageEnd,
                    onCheckedChange = { skipWhiteLinesAtPageEnd ->
                        context.updatePrinterSetting(uuid = uuid) {
                            it.setSkipWhiteLinesAtPageEnd(skipWhiteLinesAtPageEnd)
                        }
                    },
                )
                Button(
                    onClick = {
                        context.printTestPage(uuid)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.elevatedButtonColors(),
                ) {
                    Text(text = "Print test page")
                }
            }
        },
    )
}

private enum class AppTab { HOME, PRINTERS, PROFILES, ABOUT }

@Composable
private fun SectionTitle(
    title: String,
    subtitle: String? = null,
) {
    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        if (subtitle != null) {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun profileName(
    settings: Settings,
    printer: PrinterSettings,
): String {
    val id = printer.profileId
    if (id.isNotEmpty()) {
        val custom = settings.customProfilesMap[id]
        if (custom != null) return custom.name
        PRINTER_PROFILES.firstOrNull { "preset_${it.value}" == id }?.let { return it.label }
    }
    return PRINTER_PROFILES.firstOrNull {
        it.dpi == printer.dpi && it.printWidthDots == effectivePrintWidthDots(printer)
    }?.label ?: "Custom profile"
}

@Composable
private fun CompactPrinterCard(
    context: PrintActivity,
    uuid: String,
    settings: Settings,
    printer: PrinterSettings,
    onConfigure: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(printer.name.ifEmpty { "Unnamed printer" }, style = MaterialTheme.typography.titleMedium)
                    Text(printer.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    if (uuid == settings.defaultPrinter) "DEFAULT" else if (printer.enabled) "READY" else "OFFLINE",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (uuid == settings.defaultPrinter) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Profile", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(profileName(settings, printer), style = MaterialTheme.typography.bodyMedium)
                }
                OutlinedButton(onClick = onConfigure) { Text("Change") }
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Use as default", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                Switch(
                    checked = uuid == settings.defaultPrinter,
                    onCheckedChange = { isDefault ->
                        if (isDefault) {
                            context.updatePrinterSetting(uuid) { it.setEnabled(true) }
                        }
                        context.updateDefaultPrinter(if (isDefault) uuid else "")
                    },
                )
            }
        }
    }
}

fun printProfiles(settings: Settings): List<Pair<String, PrintProfile>> =
    PRINTER_PROFILES.map { profile ->
        "preset_${profile.value}" to PrintProfile.newBuilder()
            .setName(profile.label)
            .setDpi(profile.dpi)
            .setWidth(profile.paperWidthCm)
            .setHeight(8.0F)
            .setPrintWidthDots(profile.printWidthDots)
            .setCut(true)
            .setSkipWhiteLinesAtPageEnd(true)
            .setSpeedLimit(2.0F)
            .setDriver(Driver.ESC_POS)
            .build()
    } + settings.customProfilesMap.entries.map { it.key to it.value }

@Composable
private fun ProfilesScreen(
    context: PrintActivity,
    settings: Settings,
) {
    var showCreate by remember { mutableStateOf(false) }
    var editingProfileId by remember { mutableStateOf<String?>(null) }
    var profileName by remember { mutableStateOf("") }
    var profileDpi by remember { mutableStateOf("203") }
    var profileWidth by remember { mutableStateOf("8.0") }
    var profileDots by remember { mutableStateOf("576") }
    var profileMarginLeft by remember { mutableStateOf("0.0") }
    var profileMarginTop by remember { mutableStateOf("0.0") }
    var profileMarginRight by remember { mutableStateOf("0.0") }
    var profileMarginBottom by remember { mutableStateOf("0.0") }
    val printers = settings.printersMap.entries.toList()
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 8.dp, bottom = 16.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Profiles", style = MaterialTheme.typography.titleLarge)
                Text("Choose a printer width or create your own.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(onClick = { showCreate = true }) { Text("New profile") }
        }
        SectionTitle("Built-in profiles")
        printProfiles(settings).forEach { (id, profile) ->
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.name, style = MaterialTheme.typography.titleMedium)
                            Text("${profile.printWidthDots} dots at ${profile.dpi} DPI", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "Margins: L ${profile.marginLeft} / T ${profile.marginTop} / R ${profile.marginRight} / B ${profile.marginBottom} cm",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (id.startsWith("preset_")) Text("PRESET", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    printers.forEach { (printerId, printer) ->
                        OutlinedButton(onClick = { context.applyPrintProfile(printerId, id) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                            Text("Apply to ${printer.name.ifEmpty { "printer" }}")
                        }
                    }
                    if (id !in PRINTER_PROFILES.map { "preset_${it.value}" }) {
                        OutlinedButton(
                            onClick = {
                                editingProfileId = id
                                profileName = profile.name
                                profileDpi = profile.dpi.toString()
                                profileWidth = profile.width.toString()
                                profileDots = profile.printWidthDots.toString()
                                profileMarginLeft = profile.marginLeft.toString()
                                profileMarginTop = profile.marginTop.toString()
                                profileMarginRight = profile.marginRight.toString()
                                profileMarginBottom = profile.marginBottom.toString()
                                showCreate = true
                            },
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        ) { Text("Edit profile") }
                        OutlinedButton(onClick = { context.deleteCustomPrintProfile(id) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Delete profile") }
                    }
                }
            }
        }
    }
    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text(if (editingProfileId == null) "New custom profile" else "Edit custom profile") },
            text = {
                Column {
                    TextField(value = profileName, onValueChange = { profileName = it }, label = { Text("Profile name") })
                    TextField(value = profileDpi, onValueChange = { profileDpi = it }, label = { Text("DPI") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    TextField(value = profileWidth, onValueChange = { profileWidth = it }, label = { Text("Paper width (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    TextField(value = profileDots, onValueChange = { profileDots = it }, label = { Text("Printable width (dots)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Text("Margins (cm)", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
                    TextField(value = profileMarginLeft, onValueChange = { profileMarginLeft = it }, label = { Text("Left") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    TextField(value = profileMarginTop, onValueChange = { profileMarginTop = it }, label = { Text("Top") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    TextField(value = profileMarginRight, onValueChange = { profileMarginRight = it }, label = { Text("Right") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    TextField(value = profileMarginBottom, onValueChange = { profileMarginBottom = it }, label = { Text("Bottom") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }
            },
            confirmButton = {
                Button(
                    enabled = profileName.isNotBlank() && profileDpi.toIntOrNull() != null && profileWidth.toFloatOrNull() != null && profileDots.toIntOrNull() != null && profileMarginLeft.toFloatOrNull() != null && profileMarginTop.toFloatOrNull() != null && profileMarginRight.toFloatOrNull() != null && profileMarginBottom.toFloatOrNull() != null,
                    onClick = {
                        val id = editingProfileId ?: "custom_${System.currentTimeMillis()}"
                        context.addCustomPrintProfile(id, PrintProfile.newBuilder().setName(profileName.trim()).setDpi(profileDpi.toInt()).setWidth(profileWidth.toFloat()).setHeight(8.0F).setPrintWidthDots(profileDots.toInt()).setMarginLeft(profileMarginLeft.toFloat()).setMarginTop(profileMarginTop.toFloat()).setMarginRight(profileMarginRight.toFloat()).setMarginBottom(profileMarginBottom.toFloat()).setCut(true).setSkipWhiteLinesAtPageEnd(true).setSpeedLimit(2.0F).setDriver(Driver.ESC_POS).build())
                        profileName = ""
                        profileDpi = "203"
                        profileWidth = "8.0"
                        profileDots = "576"
                        profileMarginLeft = "0.0"
                        profileMarginTop = "0.0"
                        profileMarginRight = "0.0"
                        profileMarginBottom = "0.0"
                        editingProfileId = null
                        showCreate = false
                    },
                ) { Text("Create") }
            },
            dismissButton = {
                OutlinedButton(onClick = { editingProfileId = null; showCreate = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun StatusCard(
    title: String,
    detail: String,
    connected: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                if (connected) "READY" else "OFFLINE",
                style = MaterialTheme.typography.labelMedium,
                color = if (connected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun HomeScreen(
    context: PrintActivity,
    settings: Settings,
    bluetoothAllowed: Boolean,
    bluetoothEnabled: Boolean,
) {
    val defaultPrinter = settings.printersMap[settings.defaultPrinter]
    val hasPrinter = defaultPrinter != null
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 18.dp, bottom = 16.dp),
    ) {
        Text(
            "Inno Thermal Print",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 18.dp),
        )
        Text(
            "A quiet control center for your receipt printers.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
        )
        SectionTitle("Printer status")
        StatusCard(
            title = defaultPrinter?.name ?: "No default printer",
            detail = when {
                !bluetoothAllowed -> "Bluetooth permission is needed"
                !bluetoothEnabled -> "Bluetooth is turned off"
                else -> defaultPrinter?.address ?: "Choose a printer to get started"
            },
            connected = bluetoothAllowed && bluetoothEnabled && hasPrinter,
        )
        SectionTitle("Quick actions")
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            OutlinedButton(
                onClick = { context.startActivity(Intent(ACTION_BLUETOOTH_SETTINGS), null) },
                modifier = Modifier.weight(1f),
            ) { Text("Bluetooth") }
            Button(
                onClick = { defaultPrinter?.let { context.printTestPage(settings.defaultPrinter) } },
                enabled = hasPrinter,
                modifier = Modifier.weight(1f).padding(start = 8.dp),
            ) { Text("Test print") }
        }
        if (!bluetoothAllowed || !bluetoothEnabled) {
            SectionTitle("Finish setup", "Enable Bluetooth and pair a printer to begin printing.")
            Button(
                onClick = {
                    if (!bluetoothAllowed) context.requestBluetoothPermissions() else context.enableBluetooth()
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            ) { Text(if (!bluetoothAllowed) "Allow Bluetooth" else "Enable Bluetooth") }
        }
    }
}

@Composable
private fun PrintersScreen(
    context: PrintActivity,
    settings: Settings,
    bluetoothAllowed: Boolean,
    bluetoothEnabled: Boolean,
    onConfigure: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 8.dp, bottom = 16.dp),
    ) {
        SectionTitle("Printers", "Pair, configure, and choose your default printer.")
        if (!bluetoothAllowed) {
            Button(onClick = { context.requestBluetoothPermissions() }, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text("Allow Bluetooth")
            }
        } else if (!bluetoothEnabled) {
            Button(onClick = { context.enableBluetooth() }, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text("Enable Bluetooth")
            }
        } else if (settings.printersMap.values.none { it.`interface` == Interface.BLUETOOTH }) {
            StatusCard("No paired Bluetooth printers", "Pair a printer in Android Bluetooth settings", false)
            OutlinedButton(
                onClick = { context.startActivity(Intent(ACTION_BLUETOOTH_SETTINGS), null) },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            ) { Text("Open Bluetooth settings") }
        } else {
            SectionTitle("Paired hardware")
            settings.printersMap.filter { it.value.`interface` == Interface.BLUETOOTH }.forEach { (uuid, printerSettings) ->
                CompactPrinterCard(context, uuid, settings, printerSettings, onConfigure)
            }
        }
        SectionTitle("USB printers")
        settings.printersMap.filter { it.value.`interface` == Interface.USB }.forEach { (uuid, printerSettings) ->
            CompactPrinterCard(context, uuid, settings, printerSettings, onConfigure)
        }
        SectionTitle("Network printers")
        settings.printersMap.filter { it.value.`interface` == Interface.TCP_IP }.forEach { (uuid, printerSettings) ->
            CompactPrinterCard(context, uuid, settings, printerSettings, onConfigure)
        }
        OutlinedButton(onClick = { context.addPrinterSetting() }, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text("Add network printer")
        }
    }
}

@Composable
private fun AppSettingsScreen() {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 8.dp, bottom = 16.dp)) {
        SectionTitle("About", "Printing behavior and app information.")
        Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Receipt rendering", style = MaterialTheme.typography.titleMedium)
                Text("Receipts are rendered at the selected printer profile and sent as sharp monochrome raster data.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
                HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))
                Text("Direct printing", style = MaterialTheme.typography.titleMedium)
                Text("PDF, HTML, and image documents can be sent directly from Android’s share menu.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
                HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))
                Text("Open-source foundation", style = MaterialTheme.typography.titleMedium)
                Text("Inno Thermal Print is built on the open-source work from the farminos open-escpos-print-service project. This app would not exist without their contribution.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
                Text(
                    "View the original project on GitHub",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(top = 12.dp).clickable {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/farminos/open-escpos-print-service")))
                    },
                )
            }
        }
    }
}

@Composable
fun SettingsScreen(context: PrintActivity) {
    val settings: Settings by context.settingsDataStore.data.collectAsState(Settings.getDefaultInstance())
    val bluetoothAllowed by context.bluetoothAllowed.collectAsState()
    val bluetoothEnabled by context.bluetoothEnabled.collectAsState()
    var selectedTab by remember { mutableStateOf(AppTab.HOME) }

    OpenESCPOSPrintServiceTheme {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                ) {
                    listOf(AppTab.HOME to "Home", AppTab.PRINTERS to "Printers", AppTab.PROFILES to "Profiles", AppTab.ABOUT to "About").forEach { (tab, label) ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = { Text(label.take(1)) },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                    }
                }
            },
        ) { paddingValues ->
            Surface(modifier = Modifier.fillMaxSize().padding(paddingValues), color = MaterialTheme.colorScheme.background) {
                when (selectedTab) {
                    AppTab.HOME -> HomeScreen(context, settings, bluetoothAllowed, bluetoothEnabled)
                    AppTab.PRINTERS -> PrintersScreen(context, settings, bluetoothAllowed, bluetoothEnabled) { selectedTab = AppTab.PROFILES }
                    AppTab.PROFILES -> ProfilesScreen(context, settings)
                    AppTab.ABOUT -> AppSettingsScreen()
                }
            }
        }
    }
}

val DEFAULT_PRINTER_SETTINGS: PrinterSettings =
    PrinterSettings
        .newBuilder()
        .setEnabled(false)
        .setDriver(Driver.ESC_POS)
        .setDpi(203)
        .setWidth(8.0F)
        .setPrintWidthDots(576)
        .setHeight(8.0F)
        .setMarginLeft(0.0F)
        .setMarginTop(0.0F)
        .setMarginRight(0.0F)
        .setMarginBottom(0.0F)
        .setCut(true)
        .setSkipWhiteLinesAtPageEnd(true)
        .setSpeedLimit(2.0F)
        .setCutDelay(0.0F)
        .build()

data class PrinterProfile(
    val value: Int,
    val label: String,
    val dpi: Int,
    val paperWidthCm: Float,
    val printWidthDots: Int,
)

val PRINTER_PROFILES =
    arrayOf(
        PrinterProfile(58, "58 mm / 203 DPI", 203, 5.8F, 384),
        PrinterProfile(80, "80 mm / 203 DPI", 203, 8.0F, 576),
        PrinterProfile(104, "104 mm / 203 DPI", 203, 10.4F, 832),
    )

val PRINTER_PROFILE_OPTIONS =
    PRINTER_PROFILES.map { Option(it.value, it.label) }.toTypedArray() +
        Option(0, "Custom")

fun effectivePrintWidthDots(settings: PrinterSettings): Int =
    settings.printWidthDots.takeIf { it > 0 } ?: cmToDots(settings.width, settings.dpi)

fun printerProfileValue(settings: PrinterSettings): Int =
    PRINTER_PROFILES.firstOrNull {
        it.dpi == settings.dpi &&
            it.printWidthDots == effectivePrintWidthDots(settings) &&
            kotlin.math.abs(it.paperWidthCm - settings.width) < 0.01F
    }?.value ?: 0

fun PrinterSettings.Builder.applyPrinterProfile(value: Int): PrinterSettings.Builder {
    val profile = PRINTER_PROFILES.firstOrNull { it.value == value } ?: return this
    return setDpi(profile.dpi)
        .setWidth(profile.paperWidthCm)
        .setPrintWidthDots(profile.printWidthDots)
}
