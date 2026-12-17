package com.deventra.feature.participant.scan

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraSecondaryButton
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraTextField
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.core.qr.CameraXQrAnalyzer
import com.deventra.core.qr.EventQrScanResolution
import com.deventra.core.qr.EventRegistrationQrCodec
import com.deventra.data.remote.DeventraBackend
import com.deventra.data.repository.ParticipantEventRepository
import java.util.concurrent.Executors
import kotlinx.coroutines.launch

/**
 * Layar pemindai QR registrasi acara untuk Peserta: memindai QR acara UII (`DEVENTRA|EVENT|<id>`)
 * atau memasukkan kode acara secara manual untuk langsung membuka detail & pendaftaran.
 */
@Composable
fun PemindaiRegistrasiScreen(
    onEventResolved: (String) -> Unit,
    onOpenMyTicketsClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val spacing = DeventraThemeTokens.spacing

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var isTorchEnabled by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var scanErrorMessage by remember { mutableStateOf<String?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var showManualDialog by remember { mutableStateOf(false) }
    var manualCodeInput by remember { mutableStateOf("") }
    var hasDispatchedScan by remember { mutableStateOf(false) }

    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasDispatchedScan = false
                scanErrorMessage = null
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isTorchEnabled, boundCamera) {
        val cam = boundCamera
        if (cam != null && cam.cameraInfo.hasFlashUnit()) {
            runCatching { cam.cameraControl.enableTorch(isTorchEnabled) }
        }
    }

    fun handlePayload(rawPayload: String) {
        fun resolveNow(): EventQrScanResolution =
            EventRegistrationQrCodec.resolveEvent(rawPayload) { id ->
                ParticipantEventRepository.getEventById(id)
            }

        when (val firstCheck = resolveNow()) {
            is EventQrScanResolution.Found -> onEventResolved(firstCheck.event.id)
            is EventQrScanResolution.WrongQrType -> {
                scanErrorMessage = firstCheck.message
            }
            is EventQrScanResolution.NotFound -> {
                if (DeventraBackend.isOnline && EventRegistrationQrCodec.extractEventId(rawPayload) != null) {
                    coroutineScope.launch {
                        DeventraBackend.refreshNow()
                        when (val retryCheck = resolveNow()) {
                            is EventQrScanResolution.Found -> onEventResolved(retryCheck.event.id)
                            is EventQrScanResolution.WrongQrType -> scanErrorMessage = retryCheck.message
                            is EventQrScanResolution.NotFound -> scanErrorMessage = retryCheck.message
                        }
                    }
                } else {
                    scanErrorMessage = firstCheck.message
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF1F2733),
        topBar = {
            DeventraNavyTopBar(
                title = "Pindai QR Acara",
                onBackClick = onBackClick,
                trailingIcon = if (isTorchEnabled) {
                    Icons.Rounded.FlashOn
                } else {
                    Icons.Rounded.FlashOff
                },
                trailingContentDescription = "Lampu Kilat",
                onTrailingClick = { isTorchEnabled = !isTorchEnabled }
            )
        },
        bottomBar = {
            Surface(
                color = DeventraColors.SurfaceContainerLowest,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = spacing.margin, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daftar Cepat via Kode",
                            style = DeventraThemeTokens.typography.labelLg,
                            color = DeventraColors.NavyDeep
                        )
                        Text(
                            text = "Alternatif",
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.OnSurfaceVariant
                        )
                    }

                    DeventraSecondaryButton(
                        text = "Masukkan Kode Acara Manual",
                        leadingIcon = Icons.Rounded.Keyboard,
                        onClick = { showManualDialog = true }
                    )

                    TextButton(
                        onClick = onOpenMyTicketsClick,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ConfirmationNumber,
                            contentDescription = null,
                            tint = DeventraColors.NavyDeep,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "Ingin menunjukkan QR tiketmu? Buka Tiket Saya",
                            style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.SemiBold),
                            color = DeventraColors.NavyDeep
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission) {
                val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
                var activeProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }

                DisposableEffect(Unit) {
                    onDispose {
                        runCatching { activeProvider?.unbindAll() }
                        analysisExecutor.shutdown()
                    }
                }

                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        }
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener(
                            {
                                runCatching {
                                    val provider = cameraProviderFuture.get()
                                    activeProvider = provider
                                    val preview = Preview.Builder().build().apply {
                                        surfaceProvider = previewView.surfaceProvider
                                    }
                                    val analysis = ImageAnalysis.Builder()
                                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                        .build()
                                        .apply {
                                            setAnalyzer(
                                                analysisExecutor,
                                                CameraXQrAnalyzer { decodedPayload ->
                                                    if (!hasDispatchedScan) {
                                                        hasDispatchedScan = true
                                                        previewView.post {
                                                            handlePayload(decodedPayload)
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                    provider.unbindAll()
                                    boundCamera = provider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                        analysis
                                    )
                                }.onFailure { err ->
                                    cameraError = err.message ?: "Kamera tidak tersedia pada perangkat."
                                }
                            },
                            ContextCompat.getMainExecutor(ctx)
                        )
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.30f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    ) {
                        Box(
                            modifier = Modifier.size(230.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            RegistrationQrViewfinder(modifier = Modifier.fillMaxSize())
                            Icon(
                                imageVector = Icons.Rounded.QrCodeScanner,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.45f),
                                modifier = Modifier.size(44.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(DeventraColors.NavyDeep.copy(alpha = 0.84f))
                                .border(1.dp, DeventraColors.GoldMuted.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = cameraError
                                    ?: "Arahkan kamera ke QR registrasi acara UII untuk mendaftar cepat",
                                style = DeventraThemeTokens.typography.caption,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (!scanErrorMessage.isNullOrBlank()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(DeventraShapes.Card)
                                    .background(DeventraColors.SurfaceContainerLowest)
                                    .border(1.dp, DeventraColors.Error, DeventraShapes.Card)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = DeventraColors.Error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = scanErrorMessage.orEmpty(),
                                        style = DeventraThemeTokens.typography.caption,
                                        color = DeventraColors.OnSurface
                                    )
                                }
                                DeventraPrimaryButton(
                                    text = "Pindai Lagi",
                                    onClick = {
                                        scanErrorMessage = null
                                        hasDispatchedScan = false
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin)
                        .clip(DeventraShapes.Card)
                        .background(DeventraColors.SurfaceContainerLowest)
                        .border(
                            width = DeventraThemeTokens.dimensions.borderWidth,
                            color = DeventraColors.OutlineVariant,
                            shape = DeventraShapes.Card
                        )
                        .padding(spacing.spaceLg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(DeventraColors.GoldCream),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = DeventraColors.NavyDeep,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Text(
                        text = "Izin Kamera Diperlukan",
                        style = DeventraThemeTokens.typography.h3,
                        color = DeventraColors.NavyDeep,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Izinkan Deventra menggunakan kamera untuk memindai QR poster/banner acara UII secara langsung, atau masukkan kode acara di bawah.",
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = DeventraColors.OnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    DeventraPrimaryButton(
                        text = "Izinkan Kamera",
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }
                    )
                }
            }
        }
    }

    if (showManualDialog) {
        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = "Masukkan Kode Acara",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.DeepNavy
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Masukkan ID acara (mis. evt-popular-01) atau payload QR registrasi acara untuk langsung membuka detail acara.",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                    DeventraTextField(
                        value = manualCodeInput,
                        onValueChange = { manualCodeInput = it },
                        placeholder = "Contoh: evt-popular-01",
                        imeAction = ImeAction.Done
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) {
                    Text("Batal", color = DeventraColors.OnSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cleaned = manualCodeInput.trim()
                        if (cleaned.isNotEmpty()) {
                            showManualDialog = false
                            manualCodeInput = ""
                            handlePayload(cleaned)
                        }
                    }
                ) {
                    Text(
                        text = "Buka Acara",
                        color = DeventraColors.NavyDeep,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

@Composable
private fun RegistrationQrViewfinder(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 4.dp.toPx()
        val cornerLen = 34.dp.toPx()
        val gold = DeventraColors.GoldMuted
        val w = size.width
        val h = size.height

        drawLine(gold, Offset(0f, 0f), Offset(cornerLen, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(gold, Offset(0f, 0f), Offset(0f, cornerLen), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(gold, Offset(w - cornerLen, 0f), Offset(w, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(gold, Offset(w, 0f), Offset(w, cornerLen), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(gold, Offset(0f, h - cornerLen), Offset(0f, h), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(gold, Offset(0f, h), Offset(cornerLen, h), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(gold, Offset(w - cornerLen, h), Offset(w, h), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(gold, Offset(w, h - cornerLen), Offset(w, h), strokeWidth = stroke, cap = StrokeCap.Round)

        drawLine(
            color = gold.copy(alpha = 0.75f),
            start = Offset(10.dp.toPx(), h / 2f),
            end = Offset(w - 10.dp.toPx(), h / 2f),
            strokeWidth = 2.dp.toPx()
        )
    }
}
