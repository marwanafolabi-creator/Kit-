package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.i18n.LocalAppStrings
import com.example.model.WaveCheckoutTarget
import com.example.model.WaveOrderInfo
import com.example.model.formatFcfa
import com.example.payments.PaymentMethod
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
    onSubmitOrangePayment: (String, String) -> Unit = onSubmitManualPayment,
    onSubmitCardPayment: (String, String) -> Unit = onSubmitManualPayment,
    onVerifyOrder: (WaveOrderInfo) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    var selectedMethod by remember { mutableStateOf(PaymentMethod.BANK_CARD) }

    // Wave Mobile state
    var senderNumber by remember { mutableStateOf("") }
    var txRef by remember { mutableStateOf("") }
    var copiedFeedback by remember { mutableStateOf(false) }

    // Orange Money state (07 12 60 70 92)
    var orangeSenderNumber by remember { mutableStateOf("") }
    var orangeTxRef by remember { mutableStateOf("") }
    var orangeCopiedFeedback by remember { mutableStateOf(false) }

    // Bank Card state (never persisted; PAN & CVV cleared after submit)
    var cardHolder by remember { mutableStateOf("") }
    var cardNumberRaw by remember { mutableStateOf("") }
    var cardExpiryRaw by remember { mutableStateOf("") }
    var cardCvv by remember { mutableStateOf("") }
    var cardAuthRef by remember { mutableStateOf("") }
    val orangeAccent = Color(0xFFFF7900)

    val formattedPrice = "${formatFcfa(target.amountFcfa)} FCFA"
    val eurEstimate = WavePaymentService.estimateEurLabel(target.amountFcfa)
    val matchingOrders = remember(orders, target.itemId) {
        orders.filter { it.itemId == target.itemId || !it.fulfilled }.take(3)
    }

    val cardDigits = WavePaymentService.digitsOnly(cardNumberRaw)
    val detectedBrand = WavePaymentService.detectCardBrand(cardDigits)
    val validHolder = WavePaymentService.isValidCardHolder(cardHolder)
    val validLuhn = WavePaymentService.isValidCardNumberLuhn(cardDigits)
    val validExpiry = WavePaymentService.isValidExpiryMmYy(cardExpiryRaw)
    val validCvv = WavePaymentService.isValidCvv(cardCvv)
    val canSubmitCard = !isBusy && validHolder && validLuhn && validExpiry && validCvv

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            val isWide = maxWidth >= 520.dp
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ObsidianCard,
                border = BorderStroke(1.5.dp, ArcaneCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .heightIn(max = (maxHeight - 8.dp).coerceAtLeast(240.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = when (selectedMethod) {
                                    PaymentMethod.BANK_CARD -> Icons.Rounded.CreditCard
                                    PaymentMethod.WAVE_MOBILE -> Icons.Rounded.AccountBalanceWallet
                                    PaymentMethod.ORANGE_MONEY -> Icons.Rounded.AccountBalanceWallet
                                },
                                contentDescription = null,
                                tint = if (selectedMethod == PaymentMethod.ORANGE_MONEY) orangeAccent else ArcaneCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Paiement · Carte, Wave & Orange",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selectedMethod == PaymentMethod.ORANGE_MONEY) orangeAccent else ArcaneCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SolarGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "$formattedPrice · ≈ $eurEstimate",
                                style = MaterialTheme.typography.labelSmall,
                                color = SolarGold,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Payment Method Toggle Tabs (Carte / Wave / Orange Money)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = { selectedMethod = PaymentMethod.BANK_CARD },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedMethod == PaymentMethod.BANK_CARD) ArcaneCyan else ObsidianElevated,
                            border = BorderStroke(1.2.dp, if (selectedMethod == PaymentMethod.BANK_CARD) ArcaneCyan else ObsidianBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("payment_tab_card")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CreditCard,
                                    contentDescription = "Carte Bancaire",
                                    tint = if (selectedMethod == PaymentMethod.BANK_CARD) ObsidianAbyss else FrostWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Carte",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selectedMethod == PaymentMethod.BANK_CARD) ObsidianAbyss else FrostWhite,
                                    maxLines = 1
                                )
                            }
                        }

                        Surface(
                            onClick = { selectedMethod = PaymentMethod.WAVE_MOBILE },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedMethod == PaymentMethod.WAVE_MOBILE) SolarGold else ObsidianElevated,
                            border = BorderStroke(1.2.dp, if (selectedMethod == PaymentMethod.WAVE_MOBILE) SolarGold else ObsidianBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("payment_tab_wave")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = "Wave Mobile",
                                    tint = if (selectedMethod == PaymentMethod.WAVE_MOBILE) ObsidianAbyss else FrostWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Wave",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selectedMethod == PaymentMethod.WAVE_MOBILE) ObsidianAbyss else FrostWhite,
                                    maxLines = 1
                                )
                            }
                        }

                        Surface(
                            onClick = { selectedMethod = PaymentMethod.ORANGE_MONEY },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedMethod == PaymentMethod.ORANGE_MONEY) orangeAccent else ObsidianElevated,
                            border = BorderStroke(1.2.dp, if (selectedMethod == PaymentMethod.ORANGE_MONEY) orangeAccent else ObsidianBorder),
                            modifier = Modifier
                                .weight(1.1f)
                                .height(48.dp)
                                .testTag("payment_tab_orange")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = "Orange Money",
                                    tint = if (selectedMethod == PaymentMethod.ORANGE_MONEY) ObsidianAbyss else orangeAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Orange",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selectedMethod == PaymentMethod.ORANGE_MONEY) ObsidianAbyss else FrostWhite,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Scrollable Body
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Item summary + security notice
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.dp, ObsidianBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
                                    Text(
                                        text = if (target.shardAmount > 0) "+${target.shardAmount} ✦ · 1 EUR = ${WavePaymentService.FCFA_PER_EUR} FCFA" else "1 EUR = ${WavePaymentService.FCFA_PER_EUR} FCFA",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ArcaneCyan
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EarthColor, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "Vérifié",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EarthColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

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
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Text(s.connectGoogleBtn, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        } else if (selectedMethod == PaymentMethod.BANK_CARD) {
                            // Bank Card Interactive Preview + Form
                            val maskedLast4 = if (cardDigits.length >= 4) cardDigits.takeLast(4) else "••••"
                            val displayHolder = cardHolder.trim().ifBlank { "TITULAIRE DE LA CARTE" }.uppercase()
                            val displayExpiry = WavePaymentService.formatExpiryInput(cardExpiryRaw).ifBlank { "MM/AA" }

                            if (isWide) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    VirtualBankCardPreview(
                                        brand = detectedBrand,
                                        maskedLast4 = maskedLast4,
                                        holder = displayHolder,
                                        expiry = displayExpiry,
                                        priceFcfa = formattedPrice,
                                        eurEstimate = eurEstimate,
                                        modifier = Modifier.weight(0.95f)
                                    )
                                    Column(
                                        modifier = Modifier.weight(1.25f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        BankCardFormFields(
                                            cardHolder = cardHolder,
                                            onCardHolderChange = { if (it.length <= 48) cardHolder = it },
                                            cardNumberGrouped = WavePaymentService.formatCardNumberGrouped(cardNumberRaw),
                                            onCardNumberChange = { cardNumberRaw = WavePaymentService.digitsOnly(it).take(19) },
                                            cardExpiry = WavePaymentService.formatExpiryInput(cardExpiryRaw),
                                            onCardExpiryChange = { cardExpiryRaw = WavePaymentService.digitsOnly(it).take(4) },
                                            cardCvv = cardCvv,
                                            onCardCvvChange = { cardCvv = WavePaymentService.digitsOnly(it).take(4) },
                                            cardAuthRef = cardAuthRef,
                                            onCardAuthRefChange = { if (it.length <= 48) cardAuthRef = it },
                                            cardDigitsLength = cardDigits.length,
                                            validLuhn = validLuhn,
                                            validExpiry = validExpiry,
                                            detectedBrand = detectedBrand
                                        )
                                    }
                                }
                            } else {
                                VirtualBankCardPreview(
                                    brand = detectedBrand,
                                    maskedLast4 = maskedLast4,
                                    holder = displayHolder,
                                    expiry = displayExpiry,
                                    priceFcfa = formattedPrice,
                                    eurEstimate = eurEstimate,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                BankCardFormFields(
                                    cardHolder = cardHolder,
                                    onCardHolderChange = { if (it.length <= 48) cardHolder = it },
                                    cardNumberGrouped = WavePaymentService.formatCardNumberGrouped(cardNumberRaw),
                                    onCardNumberChange = { cardNumberRaw = WavePaymentService.digitsOnly(it).take(19) },
                                    cardExpiry = WavePaymentService.formatExpiryInput(cardExpiryRaw),
                                    onCardExpiryChange = { cardExpiryRaw = WavePaymentService.digitsOnly(it).take(4) },
                                    cardCvv = cardCvv,
                                    onCardCvvChange = { cardCvv = WavePaymentService.digitsOnly(it).take(4) },
                                    cardAuthRef = cardAuthRef,
                                    onCardAuthRefChange = { if (it.length <= 48) cardAuthRef = it },
                                    cardDigitsLength = cardDigits.length,
                                    validLuhn = validLuhn,
                                    validExpiry = validExpiry,
                                    detectedBrand = detectedBrand
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = EarthColor, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Paiement sécurisé · Numéro complet et CVV jamais enregistrés.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistSlate
                                )
                            }

                            Button(
                                onClick = {
                                    val maskedSender = WavePaymentService.maskCardSender(detectedBrand, cardDigits)
                                    val ref = cardAuthRef.trim()
                                        .takeIf { WavePaymentService.isValidTransactionRef(it) }
                                        ?: WavePaymentService.generateCardOrderRef(detectedBrand)
                                    // Immediately scrub raw card & CVV from transient UI state
                                    cardNumberRaw = ""
                                    cardCvv = ""
                                    onSubmitCardPayment(maskedSender, ref)
                                },
                                enabled = canSubmitCard,
                                colors = ButtonDefaults.buttonColors(containerColor = ArcaneCyan, contentColor = ObsidianAbyss),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("card_submit_button")
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(color = ObsidianAbyss, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Text(
                                        text = "Payer par Carte ($formattedPrice)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        } else if (selectedMethod == PaymentMethod.ORANGE_MONEY) {
                            // Orange Money Transfer Flow (07 12 60 70 92)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = orangeAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.2.dp, orangeAccent.copy(alpha = 0.75f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Numéro Orange Money Bénéficiaire (Côte d'Ivoire)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = orangeAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = WavePaymentService.MERCHANT_ORANGE_DISPLAY,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = FrostWhite,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Text(
                                                text = WavePaymentService.MERCHANT_ORANGE_INTL,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MistSlate
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                WavePaymentService.copyOrangeNumber(context)
                                                orangeCopiedFeedback = true
                                            },
                                            border = BorderStroke(1.dp, orangeAccent),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("orange_copy_number_button")
                                        ) {
                                            Icon(
                                                imageVector = if (orangeCopiedFeedback) Icons.Rounded.CheckCircle else Icons.Rounded.ContentCopy,
                                                contentDescription = s.waveCopyNumberBtn,
                                                tint = if (orangeCopiedFeedback) EarthColor else orangeAccent,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = if (orangeCopiedFeedback) "OK" else s.waveCopyNumberBtn,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (orangeCopiedFeedback) EarthColor else orangeAccent
                                            )
                                        }
                                    }
                                    if (orangeCopiedFeedback) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Numéro Orange Money ${WavePaymentService.MERCHANT_ORANGE_DISPLAY} copié !",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EarthColor
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "Envoyez $formattedPrice via Orange Money (#144# ou Max it) au ${WavePaymentService.MERCHANT_ORANGE_DISPLAY}, puis saisissez votre numéro et l'ID de transaction.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistSlate
                            )

                            OutlinedButton(
                                onClick = {
                                    WavePaymentService.copyOrangeNumber(context)
                                    orangeCopiedFeedback = true
                                    WavePaymentService.openOrangeMoneyApp(context)
                                },
                                border = BorderStroke(1.dp, orangeAccent),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("orange_open_app_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = null,
                                    tint = orangeAccent,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Ouvrir Orange Money / Max it",
                                    color = orangeAccent,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            OutlinedTextField(
                                value = orangeSenderNumber,
                                onValueChange = { if (it.length <= 16) orangeSenderNumber = it },
                                label = { Text("Votre numéro Orange Money") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("orange_sender_input")
                            )
                            OutlinedTextField(
                                value = orangeTxRef,
                                onValueChange = { if (it.length <= 48) orangeTxRef = it },
                                label = { Text("ID / Référence transaction Orange Money") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("orange_tx_ref_input")
                            )
                            Button(
                                onClick = { onSubmitOrangePayment(orangeSenderNumber, orangeTxRef) },
                                enabled = !isBusy &&
                                    WavePaymentService.isValidWaveSenderNumber(orangeSenderNumber) &&
                                    WavePaymentService.isValidTransactionRef(orangeTxRef),
                                colors = ButtonDefaults.buttonColors(containerColor = orangeAccent, contentColor = ObsidianAbyss),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("orange_submit_button")
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(color = ObsidianAbyss, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Text(
                                        text = "Confirmer paiement Orange ($formattedPrice)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        } else {
                            // Wave Mobile Transfer Flow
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
                                                .height(44.dp)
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

                            Text(
                                text = s.waveInstructions(formattedPrice, WavePaymentService.MERCHANT_WAVE_NUMBER),
                                style = MaterialTheme.typography.bodySmall,
                                color = MistSlate
                            )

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
                            OutlinedTextField(
                                value = txRef,
                                onValueChange = { if (it.length <= 48) txRef = it },
                                label = { Text(s.waveTxRefLabel) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wave_tx_ref_input")
                            )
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
                        }

                        if (!isOfflineMode && matchingOrders.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Mes commandes récentes",
                                style = MaterialTheme.typography.labelMedium,
                                color = ArcaneCyan,
                                fontWeight = FontWeight.Bold
                            )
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
                                                    modifier = Modifier.height(40.dp)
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

                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("wave_dialog_close_button")
                    ) {
                        Text(s.close, color = MistSlate)
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualBankCardPreview(
    brand: String,
    maskedLast4: String,
    holder: String,
    expiry: String,
    priceFcfa: String,
    eurEstimate: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0288D1),
                        Color(0xFF19B5FE),
                        Color(0xFF0A3D62)
                    )
                )
            )
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CARTE BANCAIRE · WAVE VISA",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.88f),
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = brand,
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = holder,
                fontSize = 13.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = "••••  ••••  ••••  $maskedLast4",
                fontSize = 16.sp,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.4.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column {
                        Text("EXP", fontSize = 9.sp, color = Color.White.copy(alpha = 0.72f))
                        Text(expiry, fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text("CVV", fontSize = 9.sp, color = Color.White.copy(alpha = 0.72f))
                        Text("•••", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(priceFcfa, fontSize = 12.sp, color = SolarGold, fontWeight = FontWeight.ExtraBold)
                    Text("≈ $eurEstimate", fontSize = 10.sp, color = Color.White.copy(alpha = 0.88f))
                }
            }
        }
    }
}

@Composable
private fun BankCardFormFields(
    cardHolder: String,
    onCardHolderChange: (String) -> Unit,
    cardNumberGrouped: String,
    onCardNumberChange: (String) -> Unit,
    cardExpiry: String,
    onCardExpiryChange: (String) -> Unit,
    cardCvv: String,
    onCardCvvChange: (String) -> Unit,
    cardAuthRef: String,
    onCardAuthRefChange: (String) -> Unit,
    cardDigitsLength: Int,
    validLuhn: Boolean,
    validExpiry: Boolean,
    detectedBrand: String
) {
    OutlinedTextField(
        value = cardHolder,
        onValueChange = onCardHolderChange,
        label = { Text("Nom du titulaire") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_holder_input")
    )
    OutlinedTextField(
        value = cardNumberGrouped,
        onValueChange = onCardNumberChange,
        label = { Text("Numéro de carte ($detectedBrand)") },
        placeholder = { Text("4000 0000 0000 0000") },
        singleLine = true,
        isError = cardDigitsLength >= 13 && !validLuhn,
        supportingText = if (cardDigitsLength >= 13 && !validLuhn) {
            { Text("Numéro de carte invalide", color = CrimsonPyro) }
        } else null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_number_input")
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = cardExpiry,
            onValueChange = onCardExpiryChange,
            label = { Text("EXP (MM/AA)") },
            placeholder = { Text("05/29") },
            singleLine = true,
            isError = cardExpiry.length == 5 && !validExpiry,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .weight(1f)
                .testTag("card_expiry_input")
        )
        OutlinedTextField(
            value = cardCvv,
            onValueChange = onCardCvvChange,
            label = { Text("CVV") },
            placeholder = { Text("123") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier
                .weight(0.85f)
                .testTag("card_cvv_input")
        )
    }
    OutlinedTextField(
        value = cardAuthRef,
        onValueChange = onCardAuthRefChange,
        label = { Text("Réf. autorisation (optionnel)") },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_ref_input")
    )
}
