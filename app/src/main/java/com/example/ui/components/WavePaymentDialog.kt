package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.i18n.LocalAppStrings
import com.example.model.WaveCheckoutTarget
import com.example.model.WaveOrderInfo
import com.example.model.formatFcfa
import com.example.payments.WavePaymentService
import com.example.ui.theme.ArcaneCyan
import com.example.ui.theme.CrimsonPyro
import com.example.ui.theme.EarthColor
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.MistSlate
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SolarGold

@Composable
fun WavePaymentDialog(
    target: WaveCheckoutTarget,
    isOfflineMode: Boolean,
    isBusy: Boolean,
    orders: List<WaveOrderInfo>,
    onConnectGoogle: () -> Unit,
    onSubmitManualPayment: (String, String) -> Unit,
    onVerifyOrder: (WaveOrderInfo) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    var senderNumber by remember { mutableStateOf("") }
    var txRef by remember { mutableStateOf("") }
    var copiedFeedback by remember { mutableStateOf(false) }

    val formattedPrice = "${formatFcfa(target.amountFcfa)} FCFA"
    val matchingOrders = remember(orders, target.itemId) {
        orders.filter { it.itemId == target.itemId || !it.fulfilled }.take(3)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, ArcaneCyan),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        tint = ArcaneCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = s.wavePayTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = ArcaneCyan,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EarthColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, EarthColor.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = EarthColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = s.waveProtectedBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = EarthColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = target.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = FrostWhite,
                                fontWeight = FontWeight.Bold
                            )
                            if (target.shardAmount > 0) {
                                Text(
                                    text = "+${target.shardAmount} ✦",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArcaneCyan
                                )
                            }
                        }
                        Text(
                            text = formattedPrice,
                            style = MaterialTheme.typography.titleMedium,
                            color = SolarGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ArcaneCyan.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, ArcaneCyan.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = s.waveMerchantLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = ArcaneCyan
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = WavePaymentService.MERCHANT_WAVE_NUMBER,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = FrostWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = WavePaymentService.MERCHANT_WAVE_INTL,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistSlate
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    WavePaymentService.copyMerchantNumber(context)
                                    copiedFeedback = true
                                },
                                border = BorderStroke(1.dp, ArcaneCyan),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("wave_copy_number_button")
                            ) {
                                Icon(
                                    imageVector = if (copiedFeedback) Icons.Rounded.CheckCircle else Icons.Rounded.ContentCopy,
                                    contentDescription = s.waveCopyNumberBtn,
                                    tint = if (copiedFeedback) EarthColor else ArcaneCyan,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (copiedFeedback) "OK" else s.waveCopyNumberBtn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (copiedFeedback) EarthColor else ArcaneCyan
                                )
                            }
                        }
                        if (copiedFeedback) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = s.waveCopiedMsg,
                                style = MaterialTheme.typography.labelSmall,
                                color = EarthColor
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                if (isOfflineMode) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CrimsonPyro.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, CrimsonPyro.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = CrimsonPyro, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = s.waveOfflineNotice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = FrostWhite
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    onDismiss()
                                    onConnectGoogle()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = ObsidianAbyss),
                                modifier = Modifier.fillMaxWidth().height(46.dp)
                            ) {
                                Text(s.connectGoogleBtn, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                } else {
                    Text(
                        text = s.waveInstructions(formattedPrice, WavePaymentService.MERCHANT_WAVE_NUMBER),
                        style = MaterialTheme.typography.bodySmall,
                        color = MistSlate
                    )
                    Spacer(Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            WavePaymentService.copyMerchantNumber(context)
                            copiedFeedback = true
                            WavePaymentService.openWaveApp(context)
                        },
                        border = BorderStroke(1.dp, SolarGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("wave_open_app_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = SolarGold,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(s.waveOpenAppBtn, color = SolarGold, style = MaterialTheme.typography.labelLarge)
                    }

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = senderNumber,
                        onValueChange = { if (it.length <= 16) senderNumber = it },
                        label = { Text(s.waveSenderLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wave_sender_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = txRef,
                        onValueChange = { if (it.length <= 48) txRef = it },
                        label = { Text(s.waveTxRefLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wave_tx_ref_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onSubmitManualPayment(senderNumber, txRef) },
                        enabled = !isBusy &&
                            WavePaymentService.isValidWaveSenderNumber(senderNumber) &&
                            WavePaymentService.isValidTransactionRef(txRef),
                        colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = ObsidianAbyss),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("wave_submit_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(color = ObsidianAbyss, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Text(s.waveSubmitConfirmBtn, style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (matchingOrders.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = s.waveOrdersTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = ArcaneCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            matchingOrders.forEach { order ->
                                val isVerified = order.status == "verified"
                                val isRejected = order.status == "rejected"
                                val statusColor = when {
                                    isVerified -> EarthColor
                                    isRejected -> CrimsonPyro
                                    else -> SolarGold
                                }
                                val statusText = when {
                                    isVerified -> s.waveVerifiedBadge
                                    isRejected -> s.waveRejectedBadge
                                    else -> "${s.wavePendingBadge} (${order.waveTransactionRef})"
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ObsidianElevated,
                                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.65f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${order.itemTitle} · ${formatFcfa(order.amountFcfa)} FCFA",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = FrostWhite,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = statusText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = statusColor
                                            )
                                        }
                                        if (!order.fulfilled && !isRejected) {
                                            OutlinedButton(
                                                onClick = { onVerifyOrder(order) },
                                                enabled = !isBusy,
                                                border = BorderStroke(1.dp, ArcaneCyan),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.height(38.dp)
                                            ) {
                                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = ArcaneCyan, modifier = Modifier.size(14.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(s.waveVerifyNowBtn, style = MaterialTheme.typography.labelSmall, color = ArcaneCyan)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(s.close, color = MistSlate)
                }
            }
        }
    }
}
