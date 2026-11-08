package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.model.AppScreen
import com.example.model.PhoneCatalog
import com.example.ui.AppUiState
import com.example.ui.AppViewModel
import com.example.ui.components.ChevronLeftIcon
import com.example.ui.components.CustomInputDialog
import com.example.ui.components.ExpandMoreArrowButton
import com.example.ui.components.FormCaption
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassDropdown
import com.example.ui.components.GlassTextField
import com.example.ui.components.MiniButton
import com.example.ui.components.PhotoSourceDialog
import com.example.ui.components.PrimaryButton
import com.example.ui.components.RealPhotoTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectionChip
import com.example.ui.components.SwitchCircleButton
import com.example.ui.components.VerificationCheckbox
import com.example.ui.components.drawDashedBorder
import com.example.ui.theme.SohailTheme
import java.io.File
import java.io.FileOutputStream

private enum class PhotoActionTarget {
    CNIC_FRONT,
    CNIC_BACK,
    PHONE_PHOTOS
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuyScreen(
    uiState: AppUiState,
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = SohailTheme.colors
    val scrollState = rememberScrollState()
    val f = uiState.buyForm

    val missingFields = if (f.hasAttemptedSubmit) viewModel.getMissingRequiredFields() else emptyList()
    val (okCount, totalRequired) = viewModel.getRequiredCount()
    val progressFraction = okCount.toFloat() / totalRequired.toFloat()

    // Dialog and photo state
    var photoTarget by remember { mutableStateOf<PhotoActionTarget?>(null) }
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var photoDialogSubtitle by remember { mutableStateOf<String?>(null) }
    var previewPhotoUri by remember { mutableStateOf<String?>(null) }
    var previewPhotoReplaceAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var previewPhotoDeleteAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    // Custom dropdown dialog state
    var customCategoryTarget by remember { mutableStateOf<String?>(null) }
    var customCategoryTitle by remember { mutableStateOf("") }
    var customCategoryPlaceholder by remember { mutableStateOf("") }

    BackHandler {
        viewModel.cancelBuyForm()
    }

    // Animated spin for theme toggle
    val animatedSpin by animateFloatAsState(
        targetValue = uiState.spinDegrees,
        animationSpec = if (uiState.animationsEnabled) tween(700) else tween(0),
        label = "themeSpinBuy"
    )

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            try {
                val photoFile = File(context.cacheDir, "camera_${System.currentTimeMillis()}.jpg")
                FileOutputStream(photoFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                }
                val uriStr = Uri.fromFile(photoFile).toString()
                when (photoTarget) {
                    PhotoActionTarget.CNIC_FRONT -> viewModel.setCnicFrontUri(uriStr)
                    PhotoActionTarget.CNIC_BACK -> viewModel.setCnicBackUri(uriStr)
                    PhotoActionTarget.PHONE_PHOTOS -> {
                        viewModel.addPhonePhotoUri(uriStr)
                        photoDialogSubtitle = "Photo saved! Take another photo or tap Done."
                        showPhotoSourceDialog = true
                    }
                    null -> {}
                }
            } catch (_: Exception) {}
        }
    }

    // Runtime Camera Permission Launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            cameraLauncher.launch(null)
        }
    }

    val launchCameraWithPermission: () -> Unit = {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            cameraLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Single Gallery launcher (for CNIC Front/Back)
    val singleGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val uriStr = com.example.data.LocalPersistenceManager.persistPhotoUri(context, uri.toString()) ?: uri.toString()
            when (photoTarget) {
                PhotoActionTarget.CNIC_FRONT -> viewModel.setCnicFrontUri(uriStr)
                PhotoActionTarget.CNIC_BACK -> viewModel.setCnicBackUri(uriStr)
                PhotoActionTarget.PHONE_PHOTOS -> viewModel.addPhonePhotoUri(uriStr)
                null -> {}
            }
        }
    }

    // Multiple Gallery launcher (for Phone Photos)
    val multipleGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.addPhonePhotoUris(
                uris.map { com.example.data.LocalPersistenceManager.persistPhotoUri(context, it.toString()) ?: it.toString() }
            )
        }
    }

    // Memoized dynamic dropdown lists for instant, lag-free typing
    val brandOptions = remember(f.customBrands) { (PhoneCatalog.BRANDS + f.customBrands).distinct() }
    val modelOptions = remember(f.brand, f.customModels) {
        if (f.brand.isBlank()) {
            (PhoneCatalog.BRAND_MODELS.values.flatten() + f.customModels.values.flatten()).distinct()
        } else {
            ((PhoneCatalog.BRAND_MODELS[f.brand] ?: emptyList()) + (f.customModels[f.brand] ?: emptyList())).distinct()
        }
    }
    val simOptions = remember(f.customSimStatuses) { (PhoneCatalog.SIM_STATUSES + f.customSimStatuses).distinct() }
    val boxOptions = remember(f.customPackaging) { (PhoneCatalog.PACKAGING_OPTIONS + f.customPackaging).distinct() }
    val storageOptions = remember(f.customStorages) { (PhoneCatalog.STORAGE_OPTIONS + f.customStorages).distinct() }
    val ramOptions = remember(f.customRams) { (PhoneCatalog.RAM_OPTIONS + f.customRams).distinct() }
    val colorOptions = remember(f.customColors) { (PhoneCatalog.COLOR_OPTIONS + f.customColors).distinct() }
    val bodyOptions = remember(f.customBodyConditions) { (PhoneCatalog.BODY_CONDITIONS + f.customBodyConditions).distinct() }
    val screenOptions = remember(f.customScreenConditions) { (PhoneCatalog.SCREEN_CONDITIONS + f.customScreenConditions).distinct() }
    val batteryOptions = remember(f.customBatteryHealths) { (PhoneCatalog.BATTERY_HEALTH_OPTIONS + f.customBatteryHealths).distinct() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Header (scrolls naturally with the page above the stationary dock)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SwitchCircleButton(
                    onClick = { viewModel.navigateTo(AppScreen.HOME) },
                    modifier = Modifier.testTag("buy_back_button")
                ) {
                    ChevronLeftIcon(color = colors.txt)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Buy Mobile",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 20.sp,
                        color = colors.txt,
                        fontFamily = FontFamily.SansSerif
                    )
                    Text(
                        text = uiState.shopProfile.name.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.16.sp,
                        color = colors.ac,
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                SwitchCircleButton(
                    onClick = { viewModel.toggleTheme() },
                    rotation = animatedSpin
                ) {
                    if (uiState.isDarkTheme) {
                        Canvas(modifier = Modifier.size(17.dp)) {
                            val strokeColor = Color(0xFFF59E0B)
                            val s = size.width / 24f
                            drawCircle(color = strokeColor, radius = 4f * s, center = Offset(12f * s, 12f * s), style = Stroke(2.dp.toPx()))
                            val rays = listOf(
                                Offset(12f * s, 3f * s) to Offset(12f * s, 5f * s),
                                Offset(12f * s, 19f * s) to Offset(12f * s, 21f * s),
                                Offset(3f * s, 12f * s) to Offset(5f * s, 12f * s),
                                Offset(19f * s, 12f * s) to Offset(21f * s, 12f * s),
                                Offset(5.6f * s, 5.6f * s) to Offset(7f * s, 7f * s),
                                Offset(17f * s, 17f * s) to Offset(18.4f * s, 18.4f * s),
                                Offset(5.6f * s, 18.4f * s) to Offset(7f * s, 17f * s),
                                Offset(17f * s, 7f * s) to Offset(18.4f * s, 5.6f * s)
                            )
                            rays.forEach { (p1, p2) ->
                                drawLine(strokeColor, p1, p2, 2.dp.toPx(), cap = StrokeCap.Round)
                            }
                        }
                    } else {
                        Canvas(modifier = Modifier.size(17.dp)) {
                            val strokeColor = colors.ac
                            val s = size.width / 24f
                            val path = Path().apply {
                                moveTo(21f * s, 12.79f * s)
                                cubicTo(20.84f * s, 17.58f * s, 16.94f * s, 21.48f * s, 12.15f * s, 21.64f * s)
                                cubicTo(7.13f * s, 21.81f * s, 3f * s, 17.76f * s, 3f * s, 12.75f * s)
                                cubicTo(3f * s, 8.24f * s, 6.36f * s, 4.49f * s, 10.82f * s, 4f * s)
                                cubicTo(11.37f * s, 3.94f * s, 11.75f * s, 4.54f * s, 11.47f * s, 5.01f * s)
                                cubicTo(9.88f * s, 7.73f * s, 10.23f * s, 11.26f * s, 12.35f * s, 13.38f * s)
                                cubicTo(14.47f * s, 15.5f * s, 18f * s, 15.85f * s, 20.72f * s, 14.26f * s)
                                cubicTo(21.19f * s, 13.98f * s, 21.79f * s, 14.36f * s, 21.73f * s, 14.91f * s)
                            }
                            drawPath(path = path, color = strokeColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                        }
                    }
                }
            }

            // Progress bar row matching original layout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(colors.trk)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = progressFraction.coerceIn(0f, 1f))
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Brush.horizontalGradient(listOf(colors.prStart, colors.prEnd)))
                    )
                }
                FormCaption(text = "$okCount/$totalRequired required")
            }
        }

            // Toast Banner
            if (f.toastMessage.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(colors.gA, colors.gB)))
                        .border(1.dp, Color(0xFF34D399), RoundedCornerShape(18.dp))
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                ) {
                    Text(
                        text = f.toastMessage,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.txt
                    )
                }
            }

            // Missing fields warning
            if (missingFields.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(colors.gA, colors.gB)))
                        .border(1.dp, Color(0xFFFB5F7E), RoundedCornerShape(18.dp))
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                ) {
                    Text(
                        text = "Complete required fields: ${missingFields.joinToString(", ")}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.txt
                    )
                }
            }

            // -------------------------------------------------------------
            // SECTION 1: SELLER DETAILS
            // -------------------------------------------------------------
            GlassCard(cornerRadius = 26.dp) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    SectionHeader(
                        number = "1",
                        title = "SELLER DETAILS",
                        subtitle = "Seller identity & contact",
                        icon = {
                            Canvas(modifier = Modifier.size(18.dp)) {
                                val s = size.width / 24f
                                drawCircle(
                                    color = colors.ac,
                                    radius = 4f * s,
                                    center = Offset(12f * s, 8f * s),
                                    style = Stroke(width = 2.dp.toPx())
                                )
                                val path = Path().apply {
                                    moveTo(4f * s, 21f * s)
                                    cubicTo(4f * s, 17f * s, 8f * s, 15f * s, 12f * s, 15f * s)
                                    cubicTo(16f * s, 15f * s, 20f * s, 17f * s, 20f * s, 21f * s)
                                }
                                drawPath(path, color = colors.ac, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                            }
                        }
                    )

                    // Seller Name * & Father's Name
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            FormCaption(text = "SELLER NAME *")
                            GlassTextField(
                                value = f.seller,
                                onValueChange = { viewModel.updateBuySeller(it) },
                                placeholder = "",
                                isError = f.hasAttemptedSubmit && f.seller.trim().isEmpty(),
                                testTag = "input_seller_name"
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            FormCaption(text = "FATHER'S NAME")
                            GlassTextField(
                                value = f.father,
                                onValueChange = { viewModel.updateBuyFather(it) },
                                placeholder = "",
                                testTag = "input_father_name"
                            )
                        }
                    }

                    // CNIC Number * (Strict 13 digits: 35202-1234567-1)
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        FormCaption(text = "CNIC NUMBER *")
                        GlassTextField(
                            value = f.cnic,
                            onValueChange = { viewModel.updateBuyCnic(it) },
                            placeholder = "",
                            keyboardType = KeyboardType.Number,
                            isError = f.hasAttemptedSubmit && f.cnic.filter { it.isDigit() }.length != 13,
                            testTag = "input_cnic"
                        )
                    }

                    // Seller CNIC Photo Proof (Front & Back)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SELLER CNIC PHOTO PROOF",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = colors.ac
                        )
                        FormCaption(text = "Front & Back")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RealPhotoTile(
                            label = "CNIC FRONT",
                            photoUri = f.cnicFrontUri,
                            onClick = {
                                if (f.cnicFrontUri != null) {
                                    previewPhotoUri = f.cnicFrontUri
                                    previewPhotoReplaceAction = {
                                        photoTarget = PhotoActionTarget.CNIC_FRONT
                                        photoDialogSubtitle = null
                                        showPhotoSourceDialog = true
                                    }
                                    previewPhotoDeleteAction = { viewModel.setCnicFrontUri(null) }
                                } else {
                                    photoTarget = PhotoActionTarget.CNIC_FRONT
                                    photoDialogSubtitle = null
                                    showPhotoSourceDialog = true
                                }
                            },
                            onRemove = if (f.cnicFrontUri != null) {
                                { viewModel.setCnicFrontUri(null) }
                            } else null,
                            modifier = Modifier.weight(1f)
                        )

                        RealPhotoTile(
                            label = "CNIC BACK",
                            photoUri = f.cnicBackUri,
                            onClick = {
                                if (f.cnicBackUri != null) {
                                    previewPhotoUri = f.cnicBackUri
                                    previewPhotoReplaceAction = {
                                        photoTarget = PhotoActionTarget.CNIC_BACK
                                        photoDialogSubtitle = null
                                        showPhotoSourceDialog = true
                                    }
                                    previewPhotoDeleteAction = { viewModel.setCnicBackUri(null) }
                                } else {
                                    photoTarget = PhotoActionTarget.CNIC_BACK
                                    photoDialogSubtitle = null
                                    showPhotoSourceDialog = true
                                }
                            },
                            onRemove = if (f.cnicBackUri != null) {
                                { viewModel.setCnicBackUri(null) }
                            } else null,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Phone Number * (+92 prefix & 3XX XXXXXXX)
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        FormCaption(text = "PHONE NUMBER *")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.kb)
                                    .border(1.dp, colors.kbd, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "+92",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.ac,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }
                            GlassTextField(
                                value = f.phone,
                                onValueChange = { viewModel.updateBuyPhone(it) },
                                placeholder = "",
                                keyboardType = KeyboardType.Phone,
                                isError = f.hasAttemptedSubmit && f.phone.filter { it.isDigit() }.length < 10,
                                modifier = Modifier.weight(1f),
                                testTag = "input_phone_number"
                            )
                        }
                    }

                    // WhatsApp Number with "Same as Phone Number" Checkbox
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            FormCaption(text = "WHATSAPP NUMBER")
                            VerificationCheckbox(
                                checked = f.isWaSameAsPhone,
                                onCheckedChange = { viewModel.toggleWaSameAsPhone(!f.isWaSameAsPhone) },
                                label = "Same as Phone Number"
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.kb)
                                    .border(1.dp, colors.kbd, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "+92",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.ac,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                GlassTextField(
                                    value = if (f.isWaSameAsPhone) f.phone else f.wa,
                                    onValueChange = { if (!f.isWaSameAsPhone) viewModel.updateBuyWa(it) },
                                    placeholder = "",
                                    keyboardType = KeyboardType.Phone,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "input_wa_number"
                                )
                                if (f.isWaSameAsPhone) {
                                    // Disabled & uneditable overlay when checked
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.Black.copy(alpha = 0.22f))
                                            .clickable(enabled = true, onClick = {})
                                    )
                                }
                            }
                        }
                    }

                    // Address & Seller Remarks
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            FormCaption(text = "ADDRESS")
                            GlassTextField(
                                value = f.addr,
                                onValueChange = { viewModel.updateBuyAddr(it) },
                                placeholder = "",
                                testTag = "input_seller_address"
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            FormCaption(text = "SELLER REMARKS")
                            GlassTextField(
                                value = f.srem,
                                onValueChange = { viewModel.updateBuySrem(it) },
                                placeholder = "",
                                testTag = "input_seller_remarks"
                            )
                        }
                    }
                }
            }

            // -------------------------------------------------------------
            // SECTION 2: MOBILE DETAILS & PHONE PHOTOS
            // -------------------------------------------------------------
            GlassCard(cornerRadius = 26.dp) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    SectionHeader(
                        number = "2",
                        title = "MOBILE SPECIFICATIONS",
                        subtitle = "Brand, model, IMEI & photos",
                        icon = {
                            Canvas(modifier = Modifier.size(18.dp)) {
                                val s = size.width / 24f
                                drawRoundRect(
                                    color = colors.ac,
                                    topLeft = Offset(7f * s, 2.5f * s),
                                    size = Size(10f * s, 19f * s),
                                    cornerRadius = CornerRadius(2.5f * s, 2.5f * s),
                                    style = Stroke(width = 2.dp.toPx())
                                )
                                drawLine(
                                    color = colors.ac,
                                    start = Offset(11f * s, 18.5f * s),
                                    end = Offset(13f * s, 18.5f * s),
                                    strokeWidth = 2.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    )

                    // Mobile Brand * & Mobile Model * (2-column row)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            FormCaption(text = "MOBILE BRAND *")
                            GlassDropdown(
                                options = brandOptions,
                                selectedOption = f.brand,
                                onOptionSelected = { viewModel.updateBuyBrand(it) },
                                placeholder = "",
                                isError = f.hasAttemptedSubmit && f.brand.trim().isEmpty(),
                                showCustomOption = true,
                                onCustomSelected = {
                                    customCategoryTarget = "brand"
                                    customCategoryTitle = "Custom Mobile Brand"
                                    customCategoryPlaceholder = ""
                                }
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            FormCaption(text = "MOBILE MODEL *")
                            GlassDropdown(
                                options = modelOptions.ifEmpty { listOf("Other model") },
                                selectedOption = f.model,
                                onOptionSelected = { viewModel.updateBuyModel(it) },
                                placeholder = "",
                                isError = f.hasAttemptedSubmit && f.model.trim().isEmpty(),
                                showCustomOption = true,
                                onCustomSelected = {
                                    customCategoryTarget = "model"
                                    customCategoryTitle = "Custom Model (${f.brand.ifBlank { "Mobile" }})"
                                    customCategoryPlaceholder = ""
                                }
                            )
                        }
                    }

                    // IMEI 1 * & IMEI 2 (Optional) (2-column row)
                    val imei1Digits = f.imei1.filter { it.isDigit() }
                    val isImei1TypingInvalid = imei1Digits.isNotEmpty() && imei1Digits.length !in 4..15
                    val isImei1SubmitInvalid = f.hasAttemptedSubmit && imei1Digits.length !in 4..15
                    val isImei1Error = isImei1TypingInvalid || isImei1SubmitInvalid

                    val imei2Digits = f.imei2.filter { it.isDigit() }
                    val isImei2Error = f.imei2.isNotBlank() && imei2Digits.length !in 4..15

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            FormCaption(text = "IMEI 1 *")
                            GlassTextField(
                                value = f.imei1,
                                onValueChange = { viewModel.updateBuyImei1(it) },
                                placeholder = "",
                                keyboardType = KeyboardType.Number,
                                isError = isImei1Error,
                                testTag = "input_imei1"
                            )
                            if (isImei1Error) {
                                Text(
                                    text = if (imei1Digits.isEmpty()) "Required (4–15 digits)" else "Must be 4–15 digits (${imei1Digits.length}/15)",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFFB5F7E)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            FormCaption(text = "IMEI 2 (OPTIONAL)")
                            GlassTextField(
                                value = f.imei2,
                                onValueChange = { viewModel.updateBuyImei2(it) },
                                placeholder = "",
                                keyboardType = KeyboardType.Number,
                                isError = isImei2Error,
                                testTag = "input_imei2"
                            )
                            if (isImei2Error) {
                                Text(
                                    text = "Must be 4–15 digits (${imei2Digits.length}/15)",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFFB5F7E)
                                )
                            }
                        }
                    }

                    // Network / SIM Status & Packaging / Box (with verification checkbox)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            FormCaption(text = "NETWORK / SIM STATUS")
                            GlassDropdown(
                                options = simOptions,
                                selectedOption = f.sim,
                                onOptionSelected = { viewModel.updateBuySim(it) },
                                showCustomOption = true,
                                onCustomSelected = {
                                    customCategoryTarget = "sim"
                                    customCategoryTitle = "Custom Network / SIM Status"
                                    customCategoryPlaceholder = ""
                                }
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                FormCaption(text = "PACKAGING / BOX")
                                VerificationCheckbox(
                                    checked = f.boxVerified,
                                    onCheckedChange = { viewModel.toggleBoxVerified() }
                                )
                            }
                            GlassDropdown(
                                options = boxOptions,
                                selectedOption = f.box,
                                onOptionSelected = { viewModel.updateBuyBox(it) },
                                showCustomOption = true,
                                onCustomSelected = {
                                    customCategoryTarget = "box"
                                    customCategoryTitle = "Custom Packaging / Box"
                                    customCategoryPlaceholder = ""
                                }
                            )
                        }
                    }

                    // Storage & RAM (with verification checkbox)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            FormCaption(text = "STORAGE")
                            GlassDropdown(
                                options = storageOptions,
                                selectedOption = f.storage,
                                onOptionSelected = { viewModel.updateBuyStorage(it) },
                                showCustomOption = true,
                                onCustomSelected = {
                                    customCategoryTarget = "storage"
                                    customCategoryTitle = "Custom Storage"
                                    customCategoryPlaceholder = ""
                                }
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                FormCaption(text = "RAM")
                                VerificationCheckbox(
                                    checked = f.ramVerified,
                                    onCheckedChange = { viewModel.toggleRamVerified() }
                                )
                            }
                            GlassDropdown(
                                options = ramOptions,
                                selectedOption = f.ram,
                                onOptionSelected = { viewModel.updateBuyRam(it) },
                                showCustomOption = true,
                                onCustomSelected = {
                                    customCategoryTarget = "ram"
                                    customCategoryTitle = "Custom RAM"
                                    customCategoryPlaceholder = ""
                                }
                            )
                        }
                    }

                    // Color & Body Condition
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            FormCaption(text = "COLOR")
                            GlassDropdown(
                                options = colorOptions,
                                selectedOption = f.color,
                                onOptionSelected = { viewModel.updateBuyColor(it) },
                                showCustomOption = true,
                                onCustomSelected = {
                                    customCategoryTarget = "color"
                                    customCategoryTitle = "Custom Color"
                                    customCategoryPlaceholder = ""
                                }
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                FormCaption(text = "BODY CONDITION")
                                VerificationCheckbox(
                                    checked = f.bodyVerified,
                                    onCheckedChange = { viewModel.toggleBodyVerified() }
                                )
                            }
                            GlassDropdown(
                                options = bodyOptions,
                                selectedOption = f.body,
                                onOptionSelected = { viewModel.updateBuyBody(it) },
                                showCustomOption = true,
                                onCustomSelected = {
                                    customCategoryTarget = "body"
                                    customCategoryTitle = "Custom Body Condition"
                                    customCategoryPlaceholder = ""
                                }
                            )
                        }
                    }

                    // Hardware Inspection Subheading
                    Text(
                        text = "HARDWARE INSPECTION",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = colors.ac,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    // Screen Condition * & Battery Health * (with verification checkboxes)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                FormCaption(text = "SCREEN CONDITION")
                                VerificationCheckbox(
                                    checked = f.screenVerified,
                                    onCheckedChange = { viewModel.toggleScreenVerified() }
                                )
                            }
                            GlassDropdown(
                                options = screenOptions,
                                selectedOption = f.screen,
                                onOptionSelected = { viewModel.updateBuyScreen(it) },
                                showCustomOption = true,
                                onCustomSelected = {
                                    customCategoryTarget = "screen"
                                    customCategoryTitle = "Custom Screen Condition"
                                    customCategoryPlaceholder = ""
                                }
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                FormCaption(text = "BATTERY HEALTH")
                                VerificationCheckbox(
                                    checked = f.batteryVerified,
                                    onCheckedChange = { viewModel.toggleBatteryVerified() }
                                )
                            }
                            GlassDropdown(
                                options = batteryOptions,
                                selectedOption = f.battery,
                                onOptionSelected = { viewModel.updateBuyBattery(it) },
                                showCustomOption = true,
                                onCustomSelected = {
                                    customCategoryTarget = "battery"
                                    customCategoryTitle = "Custom Battery Health"
                                    customCategoryPlaceholder = ""
                                }
                            )
                        }
                    }

                    // Phone Photos (Right inside Mobile Details)
                    Text(
                        text = "PHONE PHOTOS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = colors.ac,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    // Single large upload area: + Add Phone Photos
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.kb)
                            .drawDashedBorder(1.5.dp, colors.kbd, 18.dp)
                            .clickable {
                                photoTarget = PhotoActionTarget.PHONE_PHOTOS
                                photoDialogSubtitle = null
                                showPhotoSourceDialog = true
                            }
                            .testTag("add_phone_photos_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Canvas(modifier = Modifier.size(24.dp)) {
                                val s = size.width / 24f
                                val path = Path().apply {
                                    moveTo(4f * s, 8f * s)
                                    lineTo(7f * s, 8f * s)
                                    lineTo(9f * s, 5f * s)
                                    lineTo(15f * s, 5f * s)
                                    lineTo(17f * s, 8f * s)
                                    lineTo(20f * s, 8f * s)
                                    lineTo(20f * s, 19f * s)
                                    lineTo(4f * s, 19f * s)
                                    close()
                                }
                                drawPath(path, color = colors.ac, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
                                drawCircle(color = colors.ac, radius = 3.5f * s, center = Offset(12f * s, 13f * s), style = Stroke(width = 1.8.dp.toPx()))
                            }
                            Text(
                                text = "Add Photos",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.txt
                            )
                        }
                    }

                    // Thumbnail gallery of selected/captured photos
                    if (f.phonePhotoUris.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            f.phonePhotoUris.forEachIndexed { index, uriStr ->
                                Box(
                                    modifier = Modifier
                                        .size(width = 92.dp, height = 92.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(colors.kb)
                                        .border(1.5.dp, Color(0xFF34D399), RoundedCornerShape(16.dp))
                                        .clickable {
                                            previewPhotoUri = uriStr
                                            previewPhotoReplaceAction = null
                                            previewPhotoDeleteAction = { viewModel.removePhonePhotoUri(index) }
                                        }
                                ) {
                                    AsyncImage(
                                        model = uriStr,
                                        contentDescription = "Phone Photo ${index + 1}",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )

                                    // Individual Delete (X) button
                                    Box(
                                        modifier = Modifier
                                            .padding(4.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.75f))
                                            .clickable { viewModel.removePhonePhotoUri(index) }
                                            .align(Alignment.TopEnd),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Delete Photo",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // -------------------------------------------------------------
            // SECTION 3: ACCESSORIES & WARRANTY
            // -------------------------------------------------------------
            GlassCard(cornerRadius = 26.dp) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    SectionHeader(
                        number = "3",
                        title = "ACCESSORIES & WARRANTY",
                        subtitle = "Accessories & warranty terms",
                        icon = {
                            Canvas(modifier = Modifier.size(18.dp)) {
                                val s = size.width / 24f
                                val path = Path().apply {
                                    moveTo(12f * s, 3f * s)
                                    lineTo(20f * s, 6f * s)
                                    lineTo(20f * s, 12f * s)
                                    cubicTo(20f * s, 17f * s, 16.5f * s, 20f * s, 12f * s, 21f * s)
                                    cubicTo(7.5f * s, 20f * s, 4f * s, 17f * s, 4f * s, 12f * s)
                                    lineTo(4f * s, 6f * s)
                                    close()
                                }
                                drawPath(path, color = colors.ac, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                            }
                        }
                    )

                    Text(
                        text = "Included accessories",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.txt
                    )

                    var isAccessoriesExpanded by remember { mutableStateOf(false) }
                    val firstAccessory = PhoneCatalog.ALL_ACCESSORIES.firstOrNull()
                    val visibleAccessories = if (isAccessoriesExpanded) {
                        PhoneCatalog.ALL_ACCESSORIES
                    } else {
                        listOfNotNull(firstAccessory)
                    }
                    val accessoriesExpandProgress by animateFloatAsState(
                        targetValue = if (isAccessoriesExpanded) 1f else 0f,
                        animationSpec = if (uiState.animationsEnabled) {
                            tween(durationMillis = 220, easing = FastOutSlowInEasing)
                        } else {
                            tween(0)
                        },
                        label = "accessoriesExpandProgress"
                    )

                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(
                                animationSpec = if (uiState.animationsEnabled) {
                                    tween(durationMillis = 220, easing = FastOutSlowInEasing)
                                } else {
                                    tween(0)
                                }
                            ),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        visibleAccessories.forEach { acc ->
                            val isSelected = f.accessories[acc] == true
                            val isExtraAcc = acc != firstAccessory
                            SelectionChip(
                                label = acc,
                                selected = isSelected,
                                onClick = { viewModel.toggleAccessory(acc) },
                                showCheckmark = true,
                                modifier = if (isExtraAcc) {
                                    Modifier.graphicsLayer {
                                        val p = accessoriesExpandProgress.coerceIn(0f, 1f)
                                        alpha = p
                                        val s = 0.90f + (0.10f * p)
                                        scaleX = s
                                        scaleY = s
                                    }
                                } else {
                                    Modifier
                                }
                            )
                        }
                        Box(
                            modifier = Modifier.height(34.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ExpandMoreArrowButton(
                                expanded = isAccessoriesExpanded,
                                onClick = { isAccessoriesExpanded = !isAccessoriesExpanded },
                                testTag = "toggle_accessories_arrow"
                            )
                        }
                    }

                    // Shop / Brand warranty terms
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.bd)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            VerificationCheckbox(
                                checked = f.customTermsEnabled,
                                onCheckedChange = { viewModel.toggleBuyCustomTermsEnabled() }
                            )
                            Text(
                                text = "Shop / Brand warranty terms",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.2.sp,
                                color = colors.ac
                            )
                        }
                        MiniButton(
                            text = "+ Custom Terms",
                            onClick = { viewModel.toggleAddingCustomTerm() },
                            height = 28.dp,
                            horizontalPadding = 9.dp,
                            fontSize = 10.5.sp,
                            cornerRadius = 10.dp
                        )
                    }

                    if (f.isAddingCustomTerm) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassTextField(
                                value = f.newterm,
                                onValueChange = { viewModel.updateNewTermText(it) },
                                placeholder = "",
                                modifier = Modifier.weight(1f)
                            )
                            MiniButton(
                                text = "Add",
                                onClick = { viewModel.addCustomTerm() },
                                height = 44.dp
                            )
                        }
                    }

                    if (f.customTerms.isNotEmpty()) {
                        f.customTerms.forEachIndexed { idx, term ->
                            val isChecked = f.checkedCustomTerms.contains(term)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.kb)
                                    .border(1.dp, colors.kbd, RoundedCornerShape(14.dp))
                                    .clickable { viewModel.toggleBuyCustomTermChecked(term) }
                                    .padding(start = 10.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    VerificationCheckbox(
                                        checked = isChecked,
                                        onCheckedChange = { viewModel.toggleBuyCustomTermChecked(term) }
                                    )
                                    Text(
                                        text = term,
                                        fontSize = 12.5.sp,
                                        color = colors.txt,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                MiniButton(
                                    text = "Remove",
                                    onClick = { viewModel.removeCustomTerm(idx) },
                                    height = 30.dp
                                )
                            }
                        }
                    }

                    // Unified Notes Field
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        FormCaption(text = "NOTES")
                        GlassTextField(
                            value = f.prem,
                            onValueChange = { viewModel.updateBuyPrem(it) },
                            placeholder = "",
                            testTag = "input_purchase_remarks"
                        )
                    }
                }
            }

            // -------------------------------------------------------------
            // SECTION 4: PRICING (AT THE LAST)
            // -------------------------------------------------------------
            GlassCard(cornerRadius = 22.dp) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    SectionHeader(
                        number = "4",
                        title = "PRICING *",
                        subtitle = "",
                        icon = {
                            Canvas(modifier = Modifier.size(16.dp)) {
                                val s = size.width / 24f
                                drawRoundRect(
                                    color = colors.ac,
                                    topLeft = Offset(3f * s, 6f * s),
                                    size = Size(18f * s, 12f * s),
                                    cornerRadius = CornerRadius(2f * s, 2f * s),
                                    style = Stroke(width = 2.dp.toPx())
                                )
                                drawCircle(
                                    color = colors.ac,
                                    radius = 2.5f * s,
                                    center = Offset(12f * s, 12f * s),
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }
                        }
                    )

                    GlassTextField(
                        value = f.price,
                        onValueChange = { viewModel.updateBuyPrice(it) },
                        placeholder = "",
                        height = 38.dp,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardType = KeyboardType.Number,
                        isError = f.hasAttemptedSubmit && (f.price.filter { it.isDigit() }.toLongOrNull() ?: 0L) <= 0L,
                        testTag = "input_purchase_price"
                    )
                }
            }

            // Bottom Action Card (scrolls cleanly above the FloatingBottomDock without overlap)
            GlassCard(cornerRadius = 26.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    if (missingFields.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFFB5F7E).copy(alpha = 0.14f))
                                .border(1.dp, Color(0xFFFB5F7E), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Required before saving: ${missingFields.joinToString(", ")}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFFB5F7E)
                            )
                        }
                    }

                    PrimaryButton(
                        text = if (f.isSubmitting) "Saving..." else "Save Purchase & View Stock",
                        onClick = {
                            if (!f.isSubmitting) {
                                viewModel.savePurchase(andViewStock = true)
                            }
                        },
                        height = 52.dp,
                        showChevron = false,
                        testTag = "save_purchase_button"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassActionButton(
                            text = "Save & Add Another",
                            onClick = {
                                if (!f.isSubmitting) {
                                    viewModel.savePurchase(andViewStock = false)
                                }
                            },
                            height = 46.dp,
                            fontSize = 12.sp,
                            horizontalPadding = 10.dp,
                            showChevron = false,
                            modifier = Modifier.weight(1f),
                            testTag = "save_and_add_another_button"
                        )

                        GlassActionButton(
                            text = "Cancel",
                            onClick = { viewModel.cancelBuyForm() },
                            height = 46.dp,
                            fontSize = 12.5.sp,
                            horizontalPadding = 12.dp,
                            showChevron = false,
                            modifier = Modifier.weight(1f),
                            testTag = "cancel_buy_button"
                        )
                    }
                }
            }
    }

    // -------------------------------------------------------------
    // DIALOGS & OVERLAYS
    // -------------------------------------------------------------

    // 1. Photo Source Picker Dialog (Take Photo vs Choose from Gallery)
    if (showPhotoSourceDialog) {
        PhotoSourceDialog(
            title = when (photoTarget) {
                PhotoActionTarget.CNIC_FRONT -> "CNIC Front Photo"
                PhotoActionTarget.CNIC_BACK -> "CNIC Back Photo"
                PhotoActionTarget.PHONE_PHOTOS -> "Phone Photos"
                null -> "Add Photo"
            },
            subtitle = photoDialogSubtitle,
            dismissText = if (photoDialogSubtitle != null) "Done" else "Cancel",
            onDismiss = {
                showPhotoSourceDialog = false
                photoDialogSubtitle = null
            },
            onCameraSelected = {
                launchCameraWithPermission()
            },
            onGallerySelected = {
                photoDialogSubtitle = null
                if (photoTarget == PhotoActionTarget.PHONE_PHOTOS) {
                    multipleGalleryLauncher.launch(
                        androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                } else {
                    singleGalleryLauncher.launch(
                        androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            }
        )
    }

    // 2. Full-screen Photo Preview Dialog
    if (previewPhotoUri != null) {
        FullScreenPhotoDialog(
            photoUri = previewPhotoUri!!,
            onDismiss = {
                previewPhotoUri = null
                previewPhotoReplaceAction = null
                previewPhotoDeleteAction = null
            },
            onReplace = previewPhotoReplaceAction,
            onDelete = previewPhotoDeleteAction
        )
    }

    // 3. Custom Dropdown Option Dialog
    if (customCategoryTarget != null) {
        CustomInputDialog(
            title = customCategoryTitle,
            placeholder = customCategoryPlaceholder,
            onDismiss = { customCategoryTarget = null },
            onConfirm = { customValue ->
                viewModel.addCustomDropdownOption(customCategoryTarget!!, customValue)
                customCategoryTarget = null
            }
        )
    }
}
