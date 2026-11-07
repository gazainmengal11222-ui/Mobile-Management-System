package com.example.data

import android.content.Context
import android.net.Uri
import com.example.model.AppSettings
import com.example.model.CustomerRecord
import com.example.model.ExpenseRecord
import com.example.model.PaymentRecord
import com.example.model.PersonPaymentRecord
import com.example.model.PersonPaymentTransaction
import com.example.model.ReceiptRecord
import com.example.model.ReceiptType
import com.example.model.ShopProfile
import com.example.model.SoldMobileItem
import com.example.model.StockItem
import com.example.ui.AppUiState
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

object LocalPersistenceManager {
    private const val STATE_FILE_NAME = "sohail_mobile_zone_persistent_state.json"

    /**
     * Copies a `content://` photo URI into app-private permanent storage (`filesDir/saved_photos`)
     * so that photos picked from the gallery remain accessible after exiting and restarting the app.
     */
    fun persistPhotoUri(context: Context, rawUri: String?): String? {
        if (rawUri.isNullOrBlank()) return null
        if (rawUri.startsWith("file://") && rawUri.contains("/saved_photos/")) {
            return rawUri
        }
        return try {
            val parsed = Uri.parse(rawUri)
            val savedDir = File(context.filesDir, "saved_photos").apply { mkdirs() }
            if (rawUri.startsWith("content://")) {
                val destFile = File(savedDir, "img_${System.currentTimeMillis()}_${rawUri.hashCode().toUInt()}.jpg")
                context.contentResolver.openInputStream(parsed)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }
                if (destFile.exists() && destFile.length() > 0L) {
                    Uri.fromFile(destFile).toString()
                } else {
                    rawUri
                }
            } else if (rawUri.startsWith("file://")) {
                val srcFile = File(parsed.path ?: return rawUri)
                if (srcFile.exists() && !srcFile.absolutePath.contains(savedDir.absolutePath)) {
                    val destFile = File(savedDir, srcFile.name)
                    srcFile.copyTo(destFile, overwrite = true)
                    Uri.fromFile(destFile).toString()
                } else {
                    rawUri
                }
            } else {
                rawUri
            }
        } catch (_: Exception) {
            rawUri
        }
    }

    fun persistPhotoUris(context: Context, uris: List<String>): List<String> {
        return uris.mapNotNull { persistPhotoUri(context, it) }
    }

    fun saveState(context: Context, state: AppUiState) {
        try {
            val root = JSONObject()
            root.put("isDarkTheme", state.isDarkTheme)
            root.put("animationsEnabled", state.animationsEnabled)
            root.put("customLogoUri", persistPhotoUri(context, state.customLogoUri) ?: JSONObject.NULL)
            root.put("totalSales", state.totalSales)
            root.put("salesCount", state.salesCount)
            root.put("totalProfit", state.totalProfit)
            root.put("totalSoldCost", state.totalSoldCost)

            // Shop Profile
            val sp = JSONObject().apply {
                put("name", state.shopProfile.name)
                put("tag", state.shopProfile.tag)
                put("contactPhone", state.shopProfile.contactPhone)
                put("ownerWhatsapp", state.shopProfile.ownerWhatsapp)
                put("address", state.shopProfile.address)
                put("currency", state.shopProfile.currency)
            }
            root.put("shopProfile", sp)

            // Settings
            val st = JSONObject().apply {
                put("currency", state.settings.currency)
                put("themeMode", state.settings.themeMode)
                put("accentColorName", state.settings.accentColorName)
                put("compactDashboard", state.settings.compactDashboard)
                put("pinLockEnabled", state.settings.pinLockEnabled)
                put("pinCode", state.settings.pinCode)
                put("autoLockTimeout", state.settings.autoLockTimeout)
                put("defaultCountryCode", state.settings.defaultCountryCode)
                put("hapticFeedbackEnabled", state.settings.hapticFeedbackEnabled)
                put("notificationsEnabled", state.settings.notificationsEnabled)
                put("githubRepoUrl", state.settings.githubRepoUrl)
                put("themeScheduleEnabled", state.settings.themeScheduleEnabled)
                put("darkScheduleHour", state.settings.darkScheduleHour)
                put("darkScheduleMinute", state.settings.darkScheduleMinute)
                put("lightScheduleHour", state.settings.lightScheduleHour)
                put("lightScheduleMinute", state.settings.lightScheduleMinute)
                put("logoScale", state.settings.logoScale.toDouble())
                put("logoOffsetX", state.settings.logoOffsetX.toDouble())
                put("logoOffsetY", state.settings.logoOffsetY.toDouble())
                put("logoFitToContainer", state.settings.logoFitToContainer)
            }
            root.put("settings", st)

            // Custom dropdown options from BuyForm
            val customOpts = JSONObject().apply {
                put("customBrands", JSONArray(state.buyForm.customBrands))
                put("customSimStatuses", JSONArray(state.buyForm.customSimStatuses))
                put("customPackaging", JSONArray(state.buyForm.customPackaging))
                put("customStorages", JSONArray(state.buyForm.customStorages))
                put("customRams", JSONArray(state.buyForm.customRams))
                put("customColors", JSONArray(state.buyForm.customColors))
                put("customBodyConditions", JSONArray(state.buyForm.customBodyConditions))
                put("customScreenConditions", JSONArray(state.buyForm.customScreenConditions))
                put("customBatteryHealths", JSONArray(state.buyForm.customBatteryHealths))
                put("customTerms", JSONArray(state.buyForm.customTerms))
                put("checkedCustomTerms", JSONArray(state.buyForm.checkedCustomTerms.toList()))
                put("customTermsEnabled", state.buyForm.customTermsEnabled)
                put("sellCustomTerms", JSONArray(state.sellCustomTerms))
                put("sellCheckedCustomTerms", JSONArray(state.sellCheckedCustomTerms.toList()))
                put("sellCustomTermsEnabled", state.sellCustomTermsEnabled)
                val modelsObj = JSONObject()
                state.buyForm.customModels.forEach { (brand, models) ->
                    modelsObj.put(brand, JSONArray(models))
                }
                put("customModels", modelsObj)
            }
            root.put("customDropdowns", customOpts)

            // Stock Items
            val stockArr = JSONArray()
            state.stockItems.forEach { item ->
                val obj = JSONObject().apply {
                    put("id", item.id)
                    put("model", item.model)
                    put("brand", item.brand)
                    put("modelName", item.modelName)
                    put("imei", item.imei)
                    put("imei2", item.imei2)
                    put("sub", item.sub)
                    put("price", item.price)
                    put("sim", item.sim)
                    put("box", item.box)
                    put("storage", item.storage)
                    put("ram", item.ram)
                    put("color", item.color)
                    put("bodyCondition", item.bodyCondition)
                    put("screenCondition", item.screenCondition)
                    put("batteryHealth", item.batteryHealth)
                    put("accessories", JSONArray(item.accessories))
                    put("warrantyTerms", JSONArray(item.warrantyTerms))
                    put("warrantyNote", item.warrantyNote)
                    put("purchaseRemarks", item.purchaseRemarks)
                    put("sellerName", item.sellerName)
                    put("sellerPhone", item.sellerPhone)
                    put("sellerWa", item.sellerWa)
                    put("sellerCnic", item.sellerCnic)
                    put("sellerFather", item.sellerFather)
                    put("sellerAddress", item.sellerAddress)
                    put("sellerRemarks", item.sellerRemarks)
                    put("cnicFrontUri", persistPhotoUri(context, item.cnicFrontUri) ?: JSONObject.NULL)
                    put("cnicBackUri", persistPhotoUri(context, item.cnicBackUri) ?: JSONObject.NULL)
                    put("phonePhotoUris", JSONArray(persistPhotoUris(context, item.phonePhotoUris)))
                    put("ramVerified", item.ramVerified)
                    put("boxVerified", item.boxVerified)
                    put("bodyVerified", item.bodyVerified)
                    put("batteryVerified", item.batteryVerified)
                    put("screenVerified", item.screenVerified)
                    put("timestamp", item.timestamp)
                    put("paymentMethod", item.paymentMethod)
                    put("amountPaid", item.amountPaid)
                    put("remainingBalance", item.remainingBalance)
                }
                stockArr.put(obj)
            }
            root.put("stockItems", stockArr)

            // Sold Items
            val soldArr = JSONArray()
            state.soldItems.forEach { item ->
                val obj = JSONObject().apply {
                    put("id", item.id)
                    put("originalStockId", item.originalStockId)
                    put("model", item.model)
                    put("brand", item.brand)
                    put("modelName", item.modelName)
                    put("imei", item.imei)
                    put("imei2", item.imei2)
                    put("sub", item.sub)
                    put("sim", item.sim)
                    put("box", item.box)
                    put("storage", item.storage)
                    put("ram", item.ram)
                    put("color", item.color)
                    put("bodyCondition", item.bodyCondition)
                    put("screenCondition", item.screenCondition)
                    put("batteryHealth", item.batteryHealth)
                    put("accessories", JSONArray(item.accessories))
                    put("saleNote", item.saleNote)
                    put("purchasePrice", item.purchasePrice)
                    put("salePrice", item.salePrice)
                    put("profit", item.profit)
                    put("paymentMethod", item.paymentMethod)
                    put("amountPaid", item.amountPaid)
                    put("remainingBalance", item.remainingBalance)
                    put("customerName", item.customerName)
                    put("customerPhone", item.customerPhone)
                    put("customerCnic", item.customerCnic)
                    put("customerAddress", item.customerAddress)
                    put("sellerName", item.sellerName)
                    put("sellerFather", item.sellerFather)
                    put("sellerPhone", item.sellerPhone)
                    put("sellerWa", item.sellerWa)
                    put("sellerCnic", item.sellerCnic)
                    put("sellerAddress", item.sellerAddress)
                    put("phonePhotoUris", JSONArray(persistPhotoUris(context, item.phonePhotoUris)))
                    put("saleDateFormatted", item.saleDateFormatted)
                    put("timestamp", item.timestamp)
                }
                soldArr.put(obj)
            }
            root.put("soldItems", soldArr)

            // Receipts
            val recArr = JSONArray()
            state.receipts.forEach { r ->
                val obj = JSONObject().apply {
                    put("id", r.id)
                    put("receiptNumber", r.receiptNumber)
                    put("timestamp", r.timestamp)
                    put("type", r.type.name)
                    put("partyName", r.partyName)
                    put("partyPhone", r.partyPhone)
                    put("partyCnic", r.partyCnic)
                    put("brand", r.brand)
                    put("modelName", r.modelName)
                    put("fullModel", r.fullModel)
                    put("imei", r.imei)
                    put("imei2", r.imei2)
                    put("color", r.color)
                    put("storage", r.storage)
                    put("ram", r.ram)
                    put("condition", r.condition)
                    put("bodyCondition", r.bodyCondition)
                    put("screenCondition", r.screenCondition)
                    put("batteryHealth", r.batteryHealth)
                    put("ptaStatus", r.ptaStatus)
                    put("boxStatus", r.boxStatus)
                    put("quantity", r.quantity)
                    put("unitPrice", r.unitPrice)
                    put("totalAmount", r.totalAmount)
                    put("amountPaid", r.amountPaid)
                    put("remainingBalance", r.remainingBalance)
                    put("paymentMethod", r.paymentMethod)
                    put("paymentStatus", r.paymentStatus)
                    put("accessories", JSONArray(r.accessories))
                    put("notes", r.notes)
                    put("sourceRecordId", r.sourceRecordId)
                }
                recArr.put(obj)
            }
            root.put("receipts", recArr)

            // Person Payments
            val ppArr = JSONArray()
            state.personPayments.forEach { p ->
                val txArr = JSONArray()
                p.transactions.forEach { tx ->
                    txArr.put(
                        JSONObject().apply {
                            put("id", tx.id)
                            put("timestamp", tx.timestamp)
                            put("type", tx.type)
                            put("amount", tx.amount)
                            put("note", tx.note)
                        }
                    )
                }
                val obj = JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("fatherName", p.fatherName)
                    put("whatsappNumber", p.whatsappNumber)
                    put("notes", p.notes)
                    put("amountToReceive", p.amountToReceive)
                    put("amountGiven", p.amountGiven)
                    put("maxCreditLimit", p.maxCreditLimit)
                    put("amountICanGive", p.amountICanGive)
                    put("amountReceivedBack", p.amountReceivedBack)
                    put("transactions", txArr)
                    put("updatedAt", p.updatedAt)
                }
                ppArr.put(obj)
            }
            root.put("personPayments", ppArr)

            // General Payments
            val payArr = JSONArray()
            state.payments.forEach { pay ->
                payArr.put(
                    JSONObject().apply {
                        put("id", pay.id)
                        put("timestamp", pay.timestamp)
                        put("type", pay.type)
                        put("person", pay.person)
                        put("amount", pay.amount)
                        put("method", pay.method)
                        put("note", pay.note)
                    }
                )
            }
            root.put("payments", payArr)

            // Expenses
            val expArr = JSONArray()
            state.expenses.forEach { exp ->
                expArr.put(
                    JSONObject().apply {
                        put("id", exp.id)
                        put("timestamp", exp.timestamp)
                        put("category", exp.category)
                        put("amount", exp.amount)
                        put("note", exp.note)
                    }
                )
            }
            root.put("expenses", expArr)

            // Customers
            val custArr = JSONArray()
            state.customers.forEach { c ->
                custArr.put(
                    JSONObject().apply {
                        put("id", c.id)
                        put("name", c.name)
                        put("phone", c.phone)
                        put("cnic", c.cnic)
                        put("address", c.address)
                        put("toReceive", c.toReceive)
                        put("toPay", c.toPay)
                    }
                )
            }
            root.put("customers", custArr)

            val file = File(context.filesDir, STATE_FILE_NAME)
            file.writeText(root.toString())
        } catch (_: Exception) {
            // Ignore write errors to avoid crashing UI
        }
    }

    fun loadState(context: Context, baseState: AppUiState = AppUiState()): AppUiState {
        val file = File(context.filesDir, STATE_FILE_NAME)
        if (!file.exists()) return baseState
        return try {
            val root = JSONObject(file.readText())
            val isDark = root.optBoolean("isDarkTheme", baseState.isDarkTheme)
            val anims = root.optBoolean("animationsEnabled", baseState.animationsEnabled)
            val logoUri = if (root.isNull("customLogoUri")) null else root.optString("customLogoUri").takeIf { it.isNotBlank() }

            val spObj = root.optJSONObject("shopProfile")
            val shopProfile = if (spObj != null) {
                ShopProfile(
                    name = spObj.optString("name", "Sohail Mobile Zone"),
                    tag = spObj.optString("tag", "Box Pack & Used Mobile Seller"),
                    contactPhone = spObj.optString("contactPhone", "+92 300 0000000"),
                    ownerWhatsapp = spObj.optString("ownerWhatsapp", ""),
                    address = spObj.optString("address", "Main Mobile Market"),
                    currency = spObj.optString("currency", "PKR")
                )
            } else baseState.shopProfile

            val stObj = root.optJSONObject("settings")
            val pinEnabled = stObj?.optBoolean("pinLockEnabled", false) ?: false
            val settings = if (stObj != null) {
                baseState.settings.copy(
                    currency = stObj.optString("currency", "PKR"),
                    themeMode = stObj.optString("themeMode", if (isDark) "Dark" else "Light"),
                    accentColorName = stObj.optString("accentColorName", "Blue"),
                    compactDashboard = stObj.optBoolean("compactDashboard", false),
                    pinLockEnabled = pinEnabled,
                    pinCode = stObj.optString("pinCode", "1234"),
                    autoLockTimeout = stObj.optString("autoLockTimeout", "5 min"),
                    isAppLocked = pinEnabled,
                    defaultCountryCode = stObj.optString("defaultCountryCode", "+92"),
                    hapticFeedbackEnabled = stObj.optBoolean("hapticFeedbackEnabled", true),
                    notificationsEnabled = stObj.optBoolean("notificationsEnabled", true),
                    githubRepoUrl = stObj.optString("githubRepoUrl", ""),
                    themeScheduleEnabled = stObj.optBoolean("themeScheduleEnabled", false),
                    darkScheduleHour = stObj.optInt("darkScheduleHour", 18),
                    darkScheduleMinute = stObj.optInt("darkScheduleMinute", 0),
                    lightScheduleHour = stObj.optInt("lightScheduleHour", 6),
                    lightScheduleMinute = stObj.optInt("lightScheduleMinute", 0),
                    logoScale = stObj.optDouble("logoScale", 1.0).toFloat(),
                    logoOffsetX = stObj.optDouble("logoOffsetX", 0.0).toFloat(),
                    logoOffsetY = stObj.optDouble("logoOffsetY", 0.0).toFloat(),
                    logoFitToContainer = stObj.optBoolean("logoFitToContainer", false)
                )
            } else baseState.settings

            // Custom dropdowns
            val cdObj = root.optJSONObject("customDropdowns")
            val updatedBuyForm = if (cdObj != null) {
                val modelsMap = mutableMapOf<String, List<String>>()
                val modelsJson = cdObj.optJSONObject("customModels")
                if (modelsJson != null) {
                    val keys = modelsJson.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        modelsMap[k] = jsonArrayToStringList(modelsJson.optJSONArray(k))
                    }
                }
                baseState.buyForm.copy(
                    customBrands = jsonArrayToStringList(cdObj.optJSONArray("customBrands")),
                    customModels = modelsMap,
                    customSimStatuses = jsonArrayToStringList(cdObj.optJSONArray("customSimStatuses")),
                    customPackaging = jsonArrayToStringList(cdObj.optJSONArray("customPackaging")),
                    customStorages = jsonArrayToStringList(cdObj.optJSONArray("customStorages")),
                    customRams = jsonArrayToStringList(cdObj.optJSONArray("customRams")),
                    customColors = jsonArrayToStringList(cdObj.optJSONArray("customColors")),
                    customBodyConditions = jsonArrayToStringList(cdObj.optJSONArray("customBodyConditions")),
                    customScreenConditions = jsonArrayToStringList(cdObj.optJSONArray("customScreenConditions")),
                    customBatteryHealths = jsonArrayToStringList(cdObj.optJSONArray("customBatteryHealths")),
                    customTerms = jsonArrayToStringList(cdObj.optJSONArray("customTerms")),
                    checkedCustomTerms = jsonArrayToStringList(cdObj.optJSONArray("checkedCustomTerms")).toSet(),
                    customTermsEnabled = cdObj.optBoolean("customTermsEnabled", true)
                )
            } else baseState.buyForm
            val loadedSellCustomTerms = cdObj?.let { jsonArrayToStringList(it.optJSONArray("sellCustomTerms")) } ?: emptyList()
            val loadedSellCheckedTerms = cdObj?.let { jsonArrayToStringList(it.optJSONArray("sellCheckedCustomTerms")).toSet() } ?: emptySet()
            val loadedSellTermsEnabled = cdObj?.optBoolean("sellCustomTermsEnabled", true) ?: true

            // Stock Items
            val stockList = mutableListOf<StockItem>()
            val stockArr = root.optJSONArray("stockItems")
            if (stockArr != null) {
                for (i in 0 until stockArr.length()) {
                    val o = stockArr.optJSONObject(i) ?: continue
                    stockList.add(
                        StockItem(
                            id = o.optLong("id"),
                            model = o.optString("model"),
                            brand = o.optString("brand"),
                            modelName = o.optString("modelName"),
                            imei = o.optString("imei"),
                            imei2 = o.optString("imei2"),
                            sub = o.optString("sub"),
                            price = o.optLong("price"),
                            sim = o.optString("sim", "PTA Approved"),
                            box = o.optString("box", "Box Pack"),
                            storage = o.optString("storage", "256GB"),
                            ram = o.optString("ram", "8GB"),
                            color = o.optString("color", "Black"),
                            bodyCondition = o.optString("bodyCondition", "Excellent"),
                            screenCondition = o.optString("screenCondition", "Excellent (Clean, No Scratches)"),
                            batteryHealth = o.optString("batteryHealth", "100%"),
                            accessories = jsonArrayToStringList(o.optJSONArray("accessories")),
                            warrantyTerms = jsonArrayToStringList(o.optJSONArray("warrantyTerms")),
                            warrantyNote = o.optString("warrantyNote"),
                            purchaseRemarks = o.optString("purchaseRemarks"),
                            sellerName = o.optString("sellerName"),
                            sellerPhone = o.optString("sellerPhone"),
                            sellerWa = o.optString("sellerWa"),
                            sellerCnic = o.optString("sellerCnic"),
                            sellerFather = o.optString("sellerFather"),
                            sellerAddress = o.optString("sellerAddress"),
                            sellerRemarks = o.optString("sellerRemarks"),
                            cnicFrontUri = if (o.isNull("cnicFrontUri")) null else o.optString("cnicFrontUri").takeIf { it.isNotBlank() },
                            cnicBackUri = if (o.isNull("cnicBackUri")) null else o.optString("cnicBackUri").takeIf { it.isNotBlank() },
                            phonePhotoUris = jsonArrayToStringList(o.optJSONArray("phonePhotoUris")),
                            ramVerified = o.optBoolean("ramVerified", false),
                            boxVerified = o.optBoolean("boxVerified", false),
                            bodyVerified = o.optBoolean("bodyVerified", false),
                            batteryVerified = o.optBoolean("batteryVerified", false),
                            screenVerified = o.optBoolean("screenVerified", false),
                            timestamp = o.optLong("timestamp", o.optLong("id")),
                            paymentMethod = o.optString("paymentMethod", "Cash"),
                            amountPaid = o.optLong("amountPaid", o.optLong("price")),
                            remainingBalance = o.optLong("remainingBalance", 0L)
                        )
                    )
                }
            }

            // Sold Items
            val soldList = mutableListOf<SoldMobileItem>()
            val soldArr = root.optJSONArray("soldItems")
            if (soldArr != null) {
                for (i in 0 until soldArr.length()) {
                    val o = soldArr.optJSONObject(i) ?: continue
                    soldList.add(
                        SoldMobileItem(
                            id = o.optLong("id"),
                            originalStockId = o.optLong("originalStockId", 0L),
                            model = o.optString("model"),
                            brand = o.optString("brand"),
                            modelName = o.optString("modelName"),
                            imei = o.optString("imei"),
                            imei2 = o.optString("imei2"),
                            sub = o.optString("sub"),
                            sim = o.optString("sim", "PTA Approved"),
                            box = o.optString("box", "Box Pack"),
                            storage = o.optString("storage", "256GB"),
                            ram = o.optString("ram", "8GB"),
                            color = o.optString("color", "Black"),
                            bodyCondition = o.optString("bodyCondition", "Excellent"),
                            screenCondition = o.optString("screenCondition", "Excellent (Clean, No Scratches)"),
                            batteryHealth = o.optString("batteryHealth", "100%"),
                            accessories = jsonArrayToStringList(o.optJSONArray("accessories")),
                            saleNote = o.optString("saleNote"),
                            purchasePrice = o.optLong("purchasePrice"),
                            salePrice = o.optLong("salePrice"),
                            profit = o.optLong("profit"),
                            paymentMethod = o.optString("paymentMethod", "Cash"),
                            amountPaid = o.optLong("amountPaid", o.optLong("salePrice")),
                            remainingBalance = o.optLong("remainingBalance", 0L),
                            customerName = o.optString("customerName"),
                            customerPhone = o.optString("customerPhone"),
                            customerCnic = o.optString("customerCnic"),
                            customerAddress = o.optString("customerAddress"),
                            sellerName = o.optString("sellerName"),
                            sellerFather = o.optString("sellerFather"),
                            sellerPhone = o.optString("sellerPhone"),
                            sellerWa = o.optString("sellerWa"),
                            sellerCnic = o.optString("sellerCnic"),
                            sellerAddress = o.optString("sellerAddress"),
                            phonePhotoUris = jsonArrayToStringList(o.optJSONArray("phonePhotoUris")),
                            saleDateFormatted = o.optString("saleDateFormatted"),
                            timestamp = o.optLong("timestamp", o.optLong("id"))
                        )
                    )
                }
            }

            // Receipts
            val recList = mutableListOf<ReceiptRecord>()
            val recArr = root.optJSONArray("receipts")
            if (recArr != null) {
                for (i in 0 until recArr.length()) {
                    val o = recArr.optJSONObject(i) ?: continue
                    val typeStr = o.optString("type", "SALE")
                    val type = if (typeStr == "PURCHASE") ReceiptType.PURCHASE else ReceiptType.SALE
                    recList.add(
                        ReceiptRecord(
                            id = o.optLong("id"),
                            receiptNumber = o.optString("receiptNumber"),
                            timestamp = o.optLong("timestamp"),
                            type = type,
                            partyName = o.optString("partyName"),
                            partyPhone = o.optString("partyPhone"),
                            partyCnic = o.optString("partyCnic"),
                            brand = o.optString("brand"),
                            modelName = o.optString("modelName"),
                            fullModel = o.optString("fullModel"),
                            imei = o.optString("imei"),
                            imei2 = o.optString("imei2"),
                            color = o.optString("color", "Black"),
                            storage = o.optString("storage", "256GB"),
                            ram = o.optString("ram", "8GB"),
                            condition = o.optString("condition", "Used"),
                            bodyCondition = o.optString("bodyCondition", "Excellent"),
                            screenCondition = o.optString("screenCondition", "Excellent"),
                            batteryHealth = o.optString("batteryHealth", "100%"),
                            ptaStatus = o.optString("ptaStatus", "PTA Approved"),
                            boxStatus = o.optString("boxStatus", "Box Pack"),
                            quantity = o.optInt("quantity", 1),
                            unitPrice = o.optLong("unitPrice"),
                            totalAmount = o.optLong("totalAmount"),
                            amountPaid = o.optLong("amountPaid"),
                            remainingBalance = o.optLong("remainingBalance"),
                            paymentMethod = o.optString("paymentMethod", "Cash"),
                            paymentStatus = o.optString("paymentStatus", "Paid"),
                            accessories = jsonArrayToStringList(o.optJSONArray("accessories")),
                            notes = o.optString("notes"),
                            sourceRecordId = o.optLong("sourceRecordId", o.optLong("id"))
                        )
                    )
                }
            }

            // Person Payments
            val ppList = mutableListOf<PersonPaymentRecord>()
            val ppArr = root.optJSONArray("personPayments")
            if (ppArr != null) {
                for (i in 0 until ppArr.length()) {
                    val o = ppArr.optJSONObject(i) ?: continue
                    val txList = mutableListOf<PersonPaymentTransaction>()
                    val txArr = o.optJSONArray("transactions")
                    if (txArr != null) {
                        for (j in 0 until txArr.length()) {
                            val txObj = txArr.optJSONObject(j) ?: continue
                            txList.add(
                                PersonPaymentTransaction(
                                    id = txObj.optLong("id"),
                                    timestamp = txObj.optLong("timestamp"),
                                    type = txObj.optString("type"),
                                    amount = txObj.optLong("amount"),
                                    note = txObj.optString("note")
                                )
                            )
                        }
                    }
                    ppList.add(
                        PersonPaymentRecord(
                            id = o.optLong("id"),
                            name = o.optString("name"),
                            fatherName = o.optString("fatherName"),
                            whatsappNumber = o.optString("whatsappNumber"),
                            notes = o.optString("notes"),
                            amountToReceive = o.optLong("amountToReceive", 0L),
                            amountGiven = o.optLong("amountGiven", 0L),
                            maxCreditLimit = o.optLong("maxCreditLimit", 0L),
                            amountICanGive = o.optLong("amountICanGive", 0L),
                            amountReceivedBack = o.optLong("amountReceivedBack", 0L),
                            transactions = txList,
                            updatedAt = o.optLong("updatedAt", o.optLong("id"))
                        )
                    )
                }
            }

            // Payments
            val payList = mutableListOf<PaymentRecord>()
            val payArr = root.optJSONArray("payments")
            if (payArr != null) {
                for (i in 0 until payArr.length()) {
                    val o = payArr.optJSONObject(i) ?: continue
                    payList.add(
                        PaymentRecord(
                            id = o.optLong("id"),
                            timestamp = o.optLong("timestamp", o.optLong("id")),
                            type = o.optString("type", "Received"),
                            person = o.optString("person"),
                            amount = o.optLong("amount"),
                            method = o.optString("method", "Cash"),
                            note = o.optString("note")
                        )
                    )
                }
            }

            // Expenses
            val expList = mutableListOf<ExpenseRecord>()
            val expArr = root.optJSONArray("expenses")
            if (expArr != null) {
                for (i in 0 until expArr.length()) {
                    val o = expArr.optJSONObject(i) ?: continue
                    expList.add(
                        ExpenseRecord(
                            id = o.optLong("id"),
                            timestamp = o.optLong("timestamp", o.optLong("id")),
                            category = o.optString("category", "Rent"),
                            amount = o.optLong("amount"),
                            note = o.optString("note")
                        )
                    )
                }
            }

            // Customers
            val custList = mutableListOf<CustomerRecord>()
            val custArr = root.optJSONArray("customers")
            if (custArr != null) {
                for (i in 0 until custArr.length()) {
                    val o = custArr.optJSONObject(i) ?: continue
                    custList.add(
                        CustomerRecord(
                            id = o.optLong("id"),
                            name = o.optString("name"),
                            phone = o.optString("phone"),
                            cnic = o.optString("cnic"),
                            address = o.optString("address"),
                            toReceive = o.optLong("toReceive", 0L),
                            toPay = o.optLong("toPay", 0L)
                        )
                    )
                }
            }

            val calcTotalSales = soldList.sumOf { it.salePrice }
            val calcSalesCount = soldList.size
            val calcTotalProfit = soldList.sumOf { it.profit }
            val calcTotalSoldCost = soldList.sumOf { it.purchasePrice }

            baseState.copy(
                isDarkTheme = isDark,
                animationsEnabled = anims,
                customLogoUri = logoUri,
                shopProfile = shopProfile,
                settings = settings,
                buyForm = updatedBuyForm,
                sellCustomTerms = loadedSellCustomTerms,
                sellCheckedCustomTerms = loadedSellCheckedTerms,
                sellCustomTermsEnabled = loadedSellTermsEnabled,
                stockItems = stockList,
                soldItems = soldList,
                receipts = recList,
                personPayments = ppList,
                payments = payList,
                expenses = expList,
                customers = custList,
                totalSales = if (soldList.isNotEmpty()) calcTotalSales else root.optLong("totalSales", 0L),
                salesCount = if (soldList.isNotEmpty()) calcSalesCount else root.optInt("salesCount", 0),
                totalProfit = if (soldList.isNotEmpty()) calcTotalProfit else root.optLong("totalProfit", 0L),
                totalSoldCost = if (soldList.isNotEmpty()) calcTotalSoldCost else root.optLong("totalSoldCost", 0L)
            )
        } catch (_: Exception) {
            baseState
        }
    }

    private fun jsonArrayToStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val list = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val s = arr.optString(i)
            if (s.isNotEmpty()) list.add(s)
        }
        return list
    }
}
