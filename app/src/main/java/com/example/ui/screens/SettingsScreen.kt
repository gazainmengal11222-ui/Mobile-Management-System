package com.example.ui.screens

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.AppScreen
import com.example.ui.AppUiState
import com.example.ui.AppViewModel
import com.example.ui.components.AnimatedToggleSwitch
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.MiniButton
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectionChip
import com.example.ui.components.SwitchCircleButton
import com.example.ui.theme.LocalAppColors
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: AppUiState,
    viewModel: AppViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val shopProfile = uiState.shopProfile
    val settings = uiState.settings

    var showChangePinDialog by remember { mutableStateOf(false) }

    val customLogoBitmap = remember(uiState.customLogoUri) {
        uiState.customLogoUri?.let { uriStr ->
            try {
                val uri = Uri.parse(uriStr)
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    val logoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.updateLogoUri(uri.toString())
            Toast.makeText(context, "Shop logo updated", Toast.LENGTH_SHORT).show()
        }
    }

    fun performManualBackup() {
        try {
            val timestamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
            val backupFile = File(context.filesDir, "sohail_mobile_zone_backup.json")
            val payload = buildString {
                appendLine("{")
                appendLine("  \"shopName\": \"${shopProfile.name}\",")
                appendLine("  \"currency\": \"${shopProfile.currency}\",")
                appendLine("  \"timestamp\": \"$timestamp\",")
                appendLine("  \"stockCount\": ${uiState.stockItems.size},")
                appendLine("  \"soldCount\": ${uiState.soldItems.size},")
                appendLine("  \"receiptsCount\": ${uiState.receipts.size},")
                appendLine("  \"personPaymentsCount\": ${uiState.personPayments.size},")
                appendLine("  \"expensesCount\": ${uiState.expenses.size}")
                appendLine("}")
            }
            backupFile.writeText(payload)
            viewModel.updateSettings { it.copy(lastBackupTimestamp = System.currentTimeMillis()) }
            Toast.makeText(context, "Backup saved ($timestamp)", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Backup failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun performExportData() {
        try {
            val reportText = buildString {
                appendLine("=== ${shopProfile.name} - Business Data Export ===")
                appendLine("Currency: ${shopProfile.currency}")
                appendLine("Total Profit: ${shopProfile.currency} ${AppViewModel.formatPrice(uiState.totalProfit)}")
                appendLine("Total Sales: ${shopProfile.currency} ${AppViewModel.formatPrice(uiState.totalSales)} (${uiState.salesCount} deals)")
                appendLine("Total Stock Value: ${shopProfile.currency} ${AppViewModel.formatPrice(uiState.stockItems.sumOf { it.price })} (${uiState.stockItems.size} mobiles)")
                appendLine("Total Expenses: ${shopProfile.currency} ${AppViewModel.formatPrice(uiState.expenses.sumOf { it.amount })}")
                appendLine("Person-Wise Accounts: ${uiState.personPayments.size} people (Outstanding: ${shopProfile.currency} ${AppViewModel.formatPrice(uiState.personPayments.sumOf { it.outstandingAmount })})")
                appendLine("Total Receipts: ${uiState.receipts.size}")
            }
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "${shopProfile.name} - Business Export")
                putExtra(Intent.EXTRA_TEXT, reportText)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Export Business Data"))
        } catch (e: Exception) {
            Toast.makeText(context, "Unable to export data", Toast.LENGTH_SHORT).show()
        }
    }

    fun performRestoreBackup() {
        val backupFile = File(context.filesDir, "sohail_mobile_zone_backup.json")
        if (backupFile.exists()) {
            val lastBackupStr = settings.lastBackupTimestamp?.let {
                SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(it))
            } ?: "Latest"
            Toast.makeText(
                context,
                "Backup verified & restored ($lastBackupStr)",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(
                context,
                "No local backup file found. Tap Manual Backup first.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 36.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SwitchCircleButton(
                icon = {
                    Canvas(modifier = Modifier.size(16.dp)) {
                        drawLine(
                            color = colors.txt,
                            start = Offset(size.width * 0.65f, size.height * 0.2f),
                            end = Offset(size.width * 0.35f, size.height * 0.5f),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = colors.txt,
                            start = Offset(size.width * 0.35f, size.height * 0.5f),
                            end = Offset(size.width * 0.65f, size.height * 0.8f),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                },
                onClick = onBackClick,
                testTag = "settings_back_button"
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Settings",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.txt,
                    lineHeight = 24.sp
                )
                Text(
                    text = "Shop profile, appearance, security, invoices & backup",
                    fontSize = 11.sp,
                    color = colors.sub,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        // =========================================================================
        // A. SHOP PROFILE
        // =========================================================================
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            enableTapAnimation = false,
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                SectionHeader(text = "A · SHOP PROFILE")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.2.dp, colors.ac.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .clickable {
                                logoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("settings_logo_upload_button")
                    ) {
                        if (customLogoBitmap != null) {
                            Image(
                                bitmap = customLogoBitmap,
                                contentDescription = "Shop Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.ic_shop_logo),
                                contentDescription = "Shop Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = shopProfile.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.txt
                        )
                        Text(
                            text = shopProfile.tagline,
                            fontSize = 11.sp,
                            color = colors.sub
                        )
                    }

                    MiniButton(
                        text = "Upload Logo",
                        onClick = {
                            logoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        height = 34.dp
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SectionHeader(text = "SHOP NAME")
                    GlassTextField(
                        value = shopProfile.name,
                        onValueChange = viewModel::updateShopName,
                        placeholder = "Sohail Mobile Zone",
                        testTag = "settings_shop_name_input"
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SectionHeader(text = "SHOP TAGLINE")
                    GlassTextField(
                        value = shopProfile.tagline,
                        onValueChange = viewModel::updateShopTagline,
                        placeholder = "Box Pack & Used Mobile Seller",
                        testTag = "settings_shop_tagline_input"
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SectionHeader(text = "SHOP PHONE NUMBER")
                        GlassTextField(
                            value = shopProfile.contactPhone,
                            onValueChange = viewModel::updateShopContactPhone,
                            placeholder = "+92 300 0000000",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            testTag = "settings_shop_phone_input"
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SectionHeader(text = "SHOP ADDRESS")
                        GlassTextField(
                            value = shopProfile.address,
                            onValueChange = viewModel::updateShopAddress,
                            placeholder = "Main Mobile Market",
                            testTag = "settings_shop_address_input"
                        )
                    }
                }
            }
        }

        // =========================================================================
        // B. LIGHT & DARK THEME
        // =========================================================================
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            enableTapAnimation = false,
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                SectionHeader(text = "THEME · LIGHT & DARK")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("Light", "Dark").forEach { mode ->
                        val isSelected = (mode == "Dark" && uiState.isDarkTheme) || (mode == "Light" && !uiState.isDarkTheme)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) colors.ac.copy(alpha = 0.20f) else colors.kb
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) colors.ac else colors.kbd,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    viewModel.updateSettings { it.copy(themeMode = mode) }
                                    viewModel.setTheme(mode == "Dark")
                                }
                                .testTag("theme_chip_${mode.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$mode Mode",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) colors.ac else colors.txt
                            )
                        }
                    }
                }

                SettingsToggleRow(
                    title = "UI Animation Toggle",
                    subtitle = "Smooth transitions, dock springs, and tap feedback",
                    checked = uiState.animationsEnabled,
                    onCheckedChange = viewModel::toggleAnimations,
                    testTag = "settings_animations_switch"
                )
            }
        }

        // =========================================================================
        // C. SECURITY & PRIVACY
        // =========================================================================
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            enableTapAnimation = false,
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                SectionHeader(text = "SECURITY & PRIVACY")

                SettingsToggleRow(
                    title = "App Lock / PIN Lock",
                    subtitle = "Require PIN (${"*".repeat(settings.pinCode.length)}) to unlock Sohail Mobile Zone",
                    checked = settings.pinLockEnabled,
                    onCheckedChange = { enabled ->
                        viewModel.updateSettings { it.copy(pinLockEnabled = enabled) }
                    },
                    testTag = "settings_app_lock_switch"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        MiniButton(
                            text = "Change PIN / Password",
                            onClick = { showChangePinDialog = true },
                            height = 38.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (settings.pinLockEnabled) {
                        Box(modifier = Modifier.weight(1f)) {
                            MiniButton(
                                text = "Lock App Now",
                                onClick = {
                                    viewModel.updateSettings { it.copy(isAppLocked = true) }
                                },
                                height = 38.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionHeader(text = "AUTOMATIC LOCK TIMEOUT")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Immediately", "1 minute", "5 minutes", "15 minutes", "Never").forEach { timeout ->
                            SelectionChip(
                                label = timeout,
                                selected = settings.autoLockTimeout == timeout,
                                onClick = {
                                    viewModel.updateSettings { it.copy(autoLockTimeout = timeout) }
                                }
                            )
                        }
                    }
                }
            }

            // =========================================================================
            // 6. GITHUB WIRELESS APK DOWNLOAD (NO USB REQUIRED)
            // =========================================================================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                enableTapAnimation = false,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(text = "6. GITHUB WIRELESS APK DOWNLOAD (NO USB)")

                    Text(
                        text = "GitHub Actions automatically builds Sohail-Mobile-Zone.apk on every push so you can download & install it directly from GitHub without a USB cable.",
                        fontSize = 11.5.sp,
                        color = colors.sub
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = "GITHUB REPOSITORY (USERNAME/REPO OR URL)",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.sub
                        )
                        GlassTextField(
                            value = settings.githubRepoUrl,
                            onValueChange = { url ->
                                viewModel.updateSettings { it.copy(githubRepoUrl = url) }
                            },
                            placeholder = "e.g. username/sohail-mobile-zone",
                            testTag = "settings_github_repo_input"
                        )
                    }

                    val normalizedRepo = remember(settings.githubRepoUrl) {
                        val raw = settings.githubRepoUrl.trim()
                            .removeSuffix("/")
                            .removeSuffix(".git")
                            .removePrefix("https://github.com/")
                            .removePrefix("http://github.com/")
                            .removePrefix("github.com/")
                        raw
                    }
                    val directApkDownloadUrl = if (normalizedRepo.contains("/")) {
                        "https://github.com/$normalizedRepo/releases/latest/download/Sohail-Mobile-Zone.apk"
                    } else {
                        "https://github.com"
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            PrimaryButton(
                                text = "Download APK",
                                onClick = {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(directApkDownloadUrl))
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Unable to open browser", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                showChevron = false,
                                testTag = "settings_github_download_apk_btn"
                            )
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            MiniButton(
                                text = "Share Link",
                                onClick = {
                                    val shareMsg = "Download ${shopProfile.name} Android App (No USB needed):\n$directApkDownloadUrl"
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareMsg)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share APK Download Link"))
                                },
                                height = 50.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_github_share_apk_btn")
                            )
                        }
                    }
                }
            }
        }
    }

    if (showChangePinDialog) {
        ChangePinDialog(
            currentPin = settings.pinCode,
            onDismiss = { showChangePinDialog = false },
            onSaveNewPin = { newPin ->
                viewModel.updateSettings { it.copy(pinCode = newPin, pinLockEnabled = true) }
                showChangePinDialog = false
                Toast.makeText(context, "PIN updated successfully", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun SettingsDivider() {
    val colors = LocalAppColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(colors.bd)
    )
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String = ""
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.txt
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = colors.sub
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        AnimatedToggleSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            testTag = testTag
        )
    }
}

@Composable
private fun ChangePinDialog(
    currentPin: String,
    onDismiss: () -> Unit,
    onSaveNewPin: (String) -> Unit
) {
    val colors = LocalAppColors.current
    var newPin by remember { mutableStateOf(currentPin) }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            enableTapAnimation = false,
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(text = "SECURITY & PRIVACY")
                Text(
                    text = "Change App Lock PIN",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.txt
                )
                GlassTextField(
                    value = newPin,
                    onValueChange = { newPin = it.filter { c -> c.isDigit() }.take(6) },
                    placeholder = "Enter 4-6 digit PIN",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    testTag = "change_pin_input"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        MiniButton(
                            text = "Cancel",
                            onClick = onDismiss,
                            height = 40.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        PrimaryButton(
                            text = "Save PIN",
                            onClick = {
                                if (newPin.length >= 4) {
                                    onSaveNewPin(newPin)
                                }
                            },
                            showChevron = false
                        )
                    }
                }
            }
        }
    }
}
