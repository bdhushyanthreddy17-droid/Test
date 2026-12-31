package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CropCategory
import com.example.data.model.MarketProduct
import com.example.ui.components.Button3D
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.HarvestGoldBright
import com.example.ui.theme.LeafMintContainer
import com.example.ui.theme.OnLeafMint
import com.example.ui.theme.PaddyGreen
import com.example.ui.theme.PaddyGreenDark
import com.example.ui.theme.PaddyGreenLight
import com.example.ui.theme.TeluguFontFamily
import com.example.ui.theme.WarningCrimson
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductEditorDialog(
    initialProduct: MarketProduct? = null,
    defaultVillage: String,
    onDismiss: () -> Unit,
    onSave: (
        category: CropCategory,
        title: String,
        titleTe: String,
        pricePerKg: Double,
        quantityKg: Long,
        village: String,
        description: String
    ) -> Unit
) {
    var category by remember { mutableStateOf(initialProduct?.categoryEnum ?: CropCategory.PADDY) }
    var title by remember { mutableStateOf(initialProduct?.title ?: "") }
    var titleTe by remember { mutableStateOf(initialProduct?.titleTe ?: "") }
    var priceText by remember {
        mutableStateOf(
            initialProduct?.pricePerKg?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var qtyText by remember { mutableStateOf(initialProduct?.quantityKg?.toString() ?: "") }
    var village by remember { mutableStateOf(initialProduct?.village ?: defaultVillage) }
    var description by remember { mutableStateOf(initialProduct?.description ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialProduct == null) {
                    "Add Farm Produce • పంట చేర్చండి"
                } else {
                    "Edit Listing • మార్పు చేయండి"
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = TeluguFontFamily,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Crop Category • పంట రకం",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CropCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                category = cat
                                if (initialProduct == null && title.isBlank()) {
                                    when (cat) {
                                        CropCategory.PADDY -> {
                                            title = "BPT Sona Masoori Paddy"
                                            titleTe = "సోనా మసూరి వరి"
                                        }
                                        CropCategory.MIRCHI -> {
                                            title = "AP Teja Red Mirchi"
                                            titleTe = "తేజ ఎండు మిర్చి"
                                        }
                                        CropCategory.MANGO -> {
                                            title = "Banganapalli Mango"
                                            titleTe = "బంగినపల్లి మామిడి"
                                        }
                                        CropCategory.OTHER -> Unit
                                    }
                                }
                            },
                            label = {
                                Text(
                                    text = "${cat.labelEn} • ${cat.labelTe}",
                                    fontFamily = TeluguFontFamily
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PaddyGreen,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("editor_crop_${cat.key.lowercase()}")
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text("Product Name (English)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_title_input")
                )
                OutlinedTextField(
                    value = titleTe,
                    onValueChange = { titleTe = it },
                    label = { Text("Product Name (Telugu, optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() || ch == '.' }; errorMsg = null },
                        label = { Text("₹ / kg") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("product_price_input")
                    )
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter(Char::isDigit); errorMsg = null },
                        label = { Text("Stock (kg)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("product_qty_input")
                    )
                }
                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it; errorMsg = null },
                    label = { Text("Village • గ్రామం") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Notes / Quality (optional)") },
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = WarningCrimson
                    )
                }
            }
        },
        confirmButton = {
            Button3D(
                onClick = {
                    val price = priceText.toDoubleOrNull()
                    val qty = qtyText.toLongOrNull()
                    when {
                        title.trim().isEmpty() -> errorMsg = "Enter product name."
                        price == null || price <= 0.0 -> errorMsg = "Enter valid price per kg (> 0)."
                        qty == null || qty < 0L -> errorMsg = "Enter valid stock quantity (>= 0)."
                        village.trim().isEmpty() -> errorMsg = "Enter village name."
                        else -> onSave(category, title, titleTe, price, qty, village, description)
                    }
                },
                topColor = PaddyGreenLight,
                gradientEndColor = PaddyGreen,
                lipColor = PaddyGreenDark,
                height = 48.dp,
                testTag = "product_save_button"
            ) {
                Text("Save • సేవ్", color = Color.White, fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun PlaceOrderDialog(
    product: MarketProduct,
    defaultVillage: String,
    onDismiss: () -> Unit,
    onConfirm: (quantityKg: Long, deliveryVillage: String) -> Unit
) {
    var qtyText by remember { mutableStateOf(minOf(50L, product.quantityKg.coerceAtLeast(1L)).toString()) }
    var village by remember { mutableStateOf(defaultVillage) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val parsedQty = qtyText.toLongOrNull() ?: 0L
    val totalEstimate = parsedQty * product.pricePerKg

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Place Order • ఆర్డర్ చేయండి",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = TeluguFontFamily,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = LeafMintContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "${product.title} (${product.categoryEnum.labelEn})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = OnLeafMint
                        )
                        Text(
                            text = "Farmer: ${product.farmerName} • ${product.village}",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnLeafMint.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "₹${formatMoney(product.pricePerKg)}/kg • ${product.quantityKg} kg available",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = PaddyGreenDark
                        )
                    }
                }
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter(Char::isDigit); errorMsg = null },
                    label = { Text("Quantity (kg) • పరిమాణం") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("order_qty_input")
                )
                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it; errorMsg = null },
                    label = { Text("Delivery Village • డెలివరీ గ్రామం") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("order_village_input")
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = "Total Amount • మొత్తం:",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = TeluguFontFamily)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "₹${formatMoney(totalEstimate)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = PaddyGreenDark
                    )
                }
                if (errorMsg != null) {
                    Text(text = errorMsg!!, color = WarningCrimson, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button3D(
                onClick = {
                    val qty = qtyText.toLongOrNull() ?: 0L
                    when {
                        qty <= 0L -> errorMsg = "Enter quantity greater than 0 kg."
                        qty > product.quantityKg -> errorMsg = "Only ${product.quantityKg} kg available."
                        village.trim().isEmpty() -> errorMsg = "Enter delivery village."
                        else -> onConfirm(qty, village.trim())
                    }
                },
                topColor = HarvestGoldBright,
                gradientEndColor = CoralAccent,
                lipColor = Color(0xFF9A3412),
                height = 48.dp,
                testTag = "confirm_place_order_button"
            ) {
                Text("Confirm Order", color = Color.White, fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}

internal fun formatMoney(amount: Double): String =
    if (amount % 1.0 == 0.0) amount.toLong().toString()
    else String.format(Locale.US, "%.2f", amount)
