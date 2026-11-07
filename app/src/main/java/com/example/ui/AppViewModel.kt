package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LocalPersistenceManager
import com.example.model.AppScreen
import com.example.model.AppSettings
import com.example.model.BuyFormState
import com.example.model.CustomerRecord
import com.example.model.ExpenseRecord
import com.example.model.PaymentRecord
import com.example.model.PersonPaymentRecord
import com.example.model.PersonPaymentTransaction
import com.example.model.PhoneCatalog
import com.example.model.ReceiptRecord
import com.example.model.ReceiptType
import com.example.model.ShopProfile
import com.example.model.SoldMobileItem
import com.example.model.StockItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class AppUiState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val isDarkTheme: Boolean = false,
    val spinDegrees: Float = 0f,
    val animationsEnabled: Boolean = true,
    val shopProfile: ShopProfile = ShopProfile(),
    val customLogoUri: String? = null,
    val stockItems: List<StockItem> = emptyList(),
    val soldItems: List<SoldMobileItem> = emptyList(),
    val totalSales: Long = 0L,
    val salesCount: Int = 0,
    val totalProfit: Long = 0L,
    val totalSoldCost: Long = 0L,
    val buyForm: BuyFormState = BuyFormState(),
    val stockSearchQuery: String = "",
    val stockSelectedFilter: String = "All",
    // Global mobile search (IMEI, Name, Number across Sold & Purchased)
    val globalSearchQuery: String = "",
    val globalSearchStatusFilter: String = "All",
    val globalSearchFieldFilter: String = "All",
    // Selling form state (full mobile details + mobile photos, NO seller details)
    val selectedStockItemId: Long? = null,
    val sellSearchQuery: String = "",
    val sellBrand: String = "Apple",
    val sellModelName: String = "iPhone 16 Pro Max",
    val sellModel: String = "Apple iPhone 16 Pro Max",
    val sellImei: String = "",
    val sellImei2: String = "",
    val sellSim: String = "PTA Approved",
    val sellBox: String = "Box Pack",
    val sellStorage: String = "256GB",
    val sellRam: String = "8GB",
    val sellColor: String = "Black",
    val sellBody: String = "Excellent",
    val sellScreen: String = "Excellent (Clean, No Scratches)",
    val sellBattery: String = "100%",
    val sellAccessories: Map<String, Boolean> = mapOf(
        "Charger" to true,
        "Original Box" to true,
        "Data Cable" to false,
        "Handsfree" to false,
        "SIM Ejector" to false,
        "Case Cover" to false,
        "Warranty Card" to false
    ),
    val sellPhonePhotoUris: List<String> = emptyList(),
    val sellPurchasePrice: Long = 0L,
    val sellCustomer: String = "",
    val sellCustomerPhone: String = "",
    val sellCustomerCnic: String = "",
    val sellCustomerAddress: String = "",
    val sellPrice: String = "",
    val sellPaymentMethod: String = "Cash",
    val sellAmountPaid: String = "",
    val sellDateFormatted: String = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date()),
    val sellNote: String = "",
    val sellCustomTerms: List<String> = emptyList(),
    val sellCheckedCustomTerms: Set<String> = emptySet(),
    val sellCustomTermsEnabled: Boolean = true,
    val sellNewTerm: String = "",
    val isAddingSellCustomTerm: Boolean = false,
    val sellToastMessage: String = "",
    val lastCreatedSaleReceipt: ReceiptRecord? = null,
    // Buy payment state
    val buyPaymentMethod: String = "Cash",
    val buyAmountPaid: String = "",
    // Receipts, Expenses, Payments, Person Payments, Customers, and Settings
    val receipts: List<ReceiptRecord> = emptyList(),
    val expenses: List<ExpenseRecord> = emptyList(),
    val payments: List<PaymentRecord> = emptyList(),
    val personPayments: List<PersonPaymentRecord> = emptyList(),
    val customers: List<CustomerRecord> = emptyList(),
    val settings: AppSettings = AppSettings(),
    // Receipts filter states
    val receiptSearchQuery: String = "",
    val receiptTypeFilter: String = "All",
    val receiptDateFilter: String = "All Time",
    val receiptStatusFilter: String = "All",
    // Analytics filter states
    val analyticsDateFilter: String = "This Month",
    val analyticsCustomStartMillis: Long? = null,
    val analyticsCustomEndMillis: Long? = null,
    // Customers search
    val customerQuery: String = "",
    // Payment form
    val paymentType: String = "Received",
    val paymentPerson: String = "",
    val paymentAmount: String = "",
    val paymentMethod: String = "Cash",
    val paymentNote: String = "",
    // Expenses form
    val expenseCategory: String = "Rent",
    val expenseAmount: String = "",
    val expenseNote: String = "",
    // Celebratory checkmark burst banner message
    val successBurstMessage: String? = null
) {
    val totalBought: Long get() = stockItems.sumOf { it.price } + totalSoldCost
    val totalExpenses: Long get() = expenses.sumOf { it.amount }
    val selectedStockFilter: String get() = stockSelectedFilter
    val filteredStockItems: List<StockItem>
        get() {
            val flt = stockSelectedFilter
            val q = stockSearchQuery.trim().lowercase()
            val targetSim = if (flt == "PTA") "PTA Approved" else flt
            return stockItems.filter { r ->
                (flt == "All" || r.sim.contains(targetSim, ignoreCase = true)) &&
                        (q.isEmpty() || (r.model + r.imei).lowercase().contains(q))
            }
        }

    val allReceipts: List<ReceiptRecord>
        get() {
            val existingSourceIds = receipts.map { it.sourceRecordId }.toSet()
            val synthesizedFromPurchases = stockItems
                .filter { it.id !in existingSourceIds }
                .mapIndexed { idx, item ->
                    val paid = item.amountPaid
                    val rem = (item.price - paid).coerceAtLeast(0L)
                    val status = when {
                        rem <= 0L -> "Paid"
                        paid <= 0L -> "Unpaid"
                        else -> "Partial"
                    }
                    ReceiptRecord(
                        id = item.id,
                        receiptNumber = "SMZ-PUR-${1001 + idx}",
                        timestamp = item.timestamp,
                        type = ReceiptType.PURCHASE,
                        partyName = item.sellerName.ifBlank { "Supplier" },
                        partyPhone = item.sellerPhone,
                        partyCnic = item.sellerCnic,
                        brand = item.brand,
                        modelName = item.modelName,
                        fullModel = item.model,
                        imei = item.imei,
                        imei2 = item.imei2,
                        color = item.color,
                        storage = item.storage,
                        ram = item.ram,
                        condition = if (item.box.equals("Box Pack", ignoreCase = true)) "New" else "Used",
                        bodyCondition = item.bodyCondition,
                        screenCondition = item.screenCondition,
                        batteryHealth = item.batteryHealth,
                        ptaStatus = item.sim,
                        boxStatus = item.box,
                        quantity = 1,
                        unitPrice = item.price,
                        totalAmount = item.price,
                        amountPaid = paid,
                        remainingBalance = rem,
                        paymentMethod = item.paymentMethod,
                        paymentStatus = status,
                        accessories = item.accessories,
                        notes = item.purchaseRemarks,
                        sourceRecordId = item.id
                    )
                }
            val synthesizedFromSales = soldItems
                .filter { it.id !in existingSourceIds }
                .mapIndexed { idx, item ->
                    val paid = item.amountPaid
                    val rem = (item.salePrice - paid).coerceAtLeast(0L)
                    val status = when {
                        rem <= 0L -> "Paid"
                        paid <= 0L -> "Unpaid"
                        else -> "Partial"
                    }
                    ReceiptRecord(
                        id = item.id + 1L,
                        receiptNumber = "SMZ-SAL-${1001 + idx}",
                        timestamp = item.timestamp,
                        type = ReceiptType.SALE,
                        partyName = item.customerName.ifBlank { "Walk-in Customer" },
                        partyPhone = item.customerPhone,
                        partyCnic = item.customerCnic,
                        brand = item.brand,
                        modelName = item.modelName,
                        fullModel = item.model,
                        imei = item.imei,
                        imei2 = item.imei2,
                        color = item.color,
                        storage = item.storage,
                        ram = item.ram,
                        condition = if (item.box.equals("Box Pack", ignoreCase = true)) "New" else "Used",
                        bodyCondition = item.bodyCondition,
                        screenCondition = item.screenCondition,
                        batteryHealth = item.batteryHealth,
                        ptaStatus = item.sim,
                        boxStatus = item.box,
                        quantity = 1,
                        unitPrice = item.salePrice,
                        totalAmount = item.salePrice,
                        amountPaid = paid,
                        remainingBalance = rem,
                        paymentMethod = item.paymentMethod,
                        paymentStatus = status,
                        accessories = item.accessories,
                        notes = item.saleNote,
                        sourceRecordId = item.id
                    )
                }
            return (receipts + synthesizedFromPurchases + synthesizedFromSales)
                .sortedByDescending { it.timestamp }
        }
}

class AppViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private var appContext: Context? = null
    private var persistenceInitialized = false
    private var lastScheduledWindowIsDark: Boolean? = null

    fun initPersistence(context: Context) {
        if (persistenceInitialized) return
        persistenceInitialized = true
        val appCtx = context.applicationContext
        appContext = appCtx
        val loaded = LocalPersistenceManager.loadState(appCtx, _uiState.value)
        _uiState.value = loaded
        if (loaded.settings.themeScheduleEnabled) {
            evaluateThemeSchedule(forceApply = true)
        }
        viewModelScope.launch {
            while (true) {
                delay(15_000L)
                evaluateThemeSchedule(forceApply = false)
            }
        }
    }

    fun evaluateThemeSchedule(forceApply: Boolean = false) {
        val s = _uiState.value.settings
        if (!s.themeScheduleEnabled) {
            lastScheduledWindowIsDark = null
            return
        }
        val cal = Calendar.getInstance()
        val currentMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val darkStart = s.darkScheduleHour * 60 + s.darkScheduleMinute
        val lightStart = s.lightScheduleHour * 60 + s.lightScheduleMinute

        val shouldBeDark = when {
            darkStart == lightStart -> true
            darkStart < lightStart -> currentMinutes in darkStart until lightStart
            else -> currentMinutes >= darkStart || currentMinutes < lightStart
        }

        if (forceApply || lastScheduledWindowIsDark == null || lastScheduledWindowIsDark != shouldBeDark) {
            lastScheduledWindowIsDark = shouldBeDark
            val modeLabel = if (shouldBeDark) "Dark" else "Light"
            if (_uiState.value.isDarkTheme != shouldBeDark || _uiState.value.settings.themeMode != modeLabel) {
                _uiState.update {
                    it.copy(
                        isDarkTheme = shouldBeDark,
                        spinDegrees = if (it.isDarkTheme != shouldBeDark) it.spinDegrees + 360f else it.spinDegrees,
                        settings = it.settings.copy(themeMode = modeLabel)
                    )
                }
                saveCurrentState()
            }
        }
    }

    private fun saveCurrentState() {
        val ctx = appContext ?: return
        LocalPersistenceManager.saveState(ctx, _uiState.value)
    }

    fun dismissSuccessBurst() {
        _uiState.update { it.copy(successBurstMessage = null) }
    }

    private fun triggerSuccessBurst(message: String) {
        if (!_uiState.value.animationsEnabled) return
        _uiState.update { it.copy(successBurstMessage = message) }
        viewModelScope.launch {
            delay(1450)
            _uiState.update { state ->
                if (state.successBurstMessage == message) {
                    state.copy(successBurstMessage = null)
                } else state
            }
        }
    }

    private fun sanitizePhoneDigits(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return if (digits.startsWith("0")) {
            digits.take(11)
        } else {
            digits.take(10)
        }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun navigate(screen: AppScreen) = navigateTo(screen)
    fun updateShopTagline(tag: String) = updateShopTag(tag)
    fun toggleAnimations(enabled: Boolean) = setAnimationsEnabled(enabled)
    fun updateStockSearch(query: String) = updateStockSearchQuery(query)

    fun toggleTheme() {
        _uiState.update {
            it.copy(
                isDarkTheme = !it.isDarkTheme,
                spinDegrees = it.spinDegrees + 360f
            )
        }
        saveCurrentState()
    }

    fun setTheme(dark: Boolean) {
        if (_uiState.value.isDarkTheme != dark) {
            _uiState.update {
                it.copy(
                    isDarkTheme = dark,
                    spinDegrees = it.spinDegrees + 360f
                )
            }
            saveCurrentState()
        }
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(animationsEnabled = enabled) }
        saveCurrentState()
    }

    fun updateShopName(name: String) {
        _uiState.update { it.copy(shopProfile = it.shopProfile.copy(name = name)) }
        saveCurrentState()
    }

    fun updateShopTag(tag: String) {
        _uiState.update { it.copy(shopProfile = it.shopProfile.copy(tag = tag)) }
        saveCurrentState()
    }

    fun updateShopContactPhone(phone: String) {
        _uiState.update { it.copy(shopProfile = it.shopProfile.copy(contactPhone = phone)) }
        saveCurrentState()
    }

    fun updateShopOwnerWhatsapp(whatsapp: String) {
        _uiState.update { it.copy(shopProfile = it.shopProfile.copy(ownerWhatsapp = whatsapp)) }
        saveCurrentState()
    }

    fun updateShopAddress(address: String) {
        _uiState.update { it.copy(shopProfile = it.shopProfile.copy(address = address)) }
        saveCurrentState()
    }

    // Buy Form Updates
    fun updateBuySeller(v: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(seller = v)) }
    fun updateBuyPhone(v: String) {
        val limited = sanitizePhoneDigits(v)
        _uiState.update {
            val newWa = if (it.buyForm.isWaSameAsPhone) limited else it.buyForm.wa
            it.copy(buyForm = it.buyForm.copy(phone = limited, wa = newWa))
        }
    }
    fun updateBuyWa(v: String) {
        val limited = sanitizePhoneDigits(v)
        _uiState.update { it.copy(buyForm = it.buyForm.copy(wa = limited)) }
    }
    fun toggleWaSameAsPhone(checked: Boolean) {
        _uiState.update {
            val newWa = if (checked) it.buyForm.phone else it.buyForm.wa
            it.copy(buyForm = it.buyForm.copy(isWaSameAsPhone = checked, wa = newWa))
        }
    }
    fun updateBuyCnic(rawInput: String) {
        val digits = rawInput.filter { it.isDigit() }.take(13)
        val formatted = when {
            digits.length <= 5 -> digits
            digits.length <= 12 -> "${digits.substring(0, 5)}-${digits.substring(5)}"
            else -> "${digits.substring(0, 5)}-${digits.substring(5, 12)}-${digits.substring(12)}"
        }
        _uiState.update { it.copy(buyForm = it.buyForm.copy(cnic = formatted)) }
    }
    fun updateBuyFather(v: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(father = v)) }
    fun updateBuyAddr(v: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(addr = v)) }
    fun updateBuySrem(v: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(srem = v)) }

    fun updateBuyBrand(brand: String) {
        val allModels = (PhoneCatalog.BRAND_MODELS[brand] ?: emptyList()) +
                (_uiState.value.buyForm.customModels[brand] ?: emptyList())
        _uiState.update {
            val currentModel = it.buyForm.model
            val nextModel = if (currentModel.isNotEmpty() && allModels.contains(currentModel)) currentModel else ""
            it.copy(buyForm = it.buyForm.copy(brand = brand, model = nextModel))
        }
    }

    fun updateBuyModel(model: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(model = model)) }
    fun updateBuyImei1(v: String) {
        val clean = v.filter { it.isDigit() }.take(15)
        _uiState.update { it.copy(buyForm = it.buyForm.copy(imei1 = clean)) }
    }
    fun updateBuyImei2(v: String) {
        val clean = v.filter { it.isDigit() }.take(15)
        _uiState.update { it.copy(buyForm = it.buyForm.copy(imei2 = clean)) }
    }
    fun updateBuySim(v: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(sim = v)) }
    fun updateBuyBox(v: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(box = v)) }
    fun updateBuyStorage(v: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(storage = v)) }
    fun updateBuyRam(v: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(ram = v)) }
    fun updateBuyColor(v: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(color = v)) }
    fun updateBuyBody(v: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(body = v)) }
    fun updateBuyScreen(v: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(screen = v)) }
    fun updateBuyBattery(v: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(battery = v)) }

    fun updateBuyPrice(v: String) {
        val cleanDigits = v.filter { it.isDigit() }
        _uiState.update { it.copy(buyForm = it.buyForm.copy(price = cleanDigits)) }
    }
    fun updateBuyWnote(v: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(wnote = v)) }
    fun updateBuyPrem(v: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(prem = v)) }

    // CNIC Photos
    fun setCnicFrontUri(uri: String?) = _uiState.update { it.copy(buyForm = it.buyForm.copy(cnicFrontUri = uri)) }
    fun setCnicBackUri(uri: String?) = _uiState.update { it.copy(buyForm = it.buyForm.copy(cnicBackUri = uri)) }

    // Unified Phone Photos
    fun addPhonePhotoUri(uri: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(phonePhotoUris = it.buyForm.phonePhotoUris + uri)) }
    fun addPhonePhotoUris(uris: List<String>) = _uiState.update { it.copy(buyForm = it.buyForm.copy(phonePhotoUris = it.buyForm.phonePhotoUris + uris)) }
    fun removePhonePhotoUri(index: Int) {
        val current = _uiState.value.buyForm.phonePhotoUris
        if (index in current.indices) {
            _uiState.update { it.copy(buyForm = it.buyForm.copy(phonePhotoUris = current.filterIndexed { i, _ -> i != index })) }
        }
    }

    // Physical verification toggles
    fun toggleRamVerified() = _uiState.update { it.copy(buyForm = it.buyForm.copy(ramVerified = !it.buyForm.ramVerified)) }
    fun toggleBoxVerified() = _uiState.update { it.copy(buyForm = it.buyForm.copy(boxVerified = !it.buyForm.boxVerified)) }
    fun toggleBodyVerified() = _uiState.update { it.copy(buyForm = it.buyForm.copy(bodyVerified = !it.buyForm.bodyVerified)) }
    fun toggleBatteryVerified() = _uiState.update { it.copy(buyForm = it.buyForm.copy(batteryVerified = !it.buyForm.batteryVerified)) }
    fun toggleScreenVerified() = _uiState.update { it.copy(buyForm = it.buyForm.copy(screenVerified = !it.buyForm.screenVerified)) }

    // Dynamic "+ Custom" option for any dropdown
    fun addCustomDropdownOption(category: String, rawValue: String) {
        val value = rawValue.trim()
        if (value.isEmpty()) return
        _uiState.update { state ->
            val f = state.buyForm
            val updatedForm = when (category.lowercase()) {
                "brand" -> {
                    val newBrands = if (f.customBrands.contains(value)) f.customBrands else f.customBrands + value
                    val existingModels = (PhoneCatalog.BRAND_MODELS[value] ?: emptyList()) + (f.customModels[value] ?: emptyList())
                    f.copy(
                        customBrands = newBrands,
                        brand = value,
                        model = existingModels.firstOrNull() ?: ""
                    )
                }
                "model" -> {
                    val currentList = f.customModels[f.brand] ?: emptyList()
                    val updatedList = if (currentList.contains(value)) currentList else currentList + value
                    val updatedMap = f.customModels + (f.brand to updatedList)
                    f.copy(customModels = updatedMap, model = value)
                }
                "sim" -> {
                    val newItems = if (f.customSimStatuses.contains(value)) f.customSimStatuses else f.customSimStatuses + value
                    f.copy(customSimStatuses = newItems, sim = value)
                }
                "box" -> {
                    val newItems = if (f.customPackaging.contains(value)) f.customPackaging else f.customPackaging + value
                    f.copy(customPackaging = newItems, box = value)
                }
                "storage" -> {
                    val newItems = if (f.customStorages.contains(value)) f.customStorages else f.customStorages + value
                    f.copy(customStorages = newItems, storage = value)
                }
                "ram" -> {
                    val newItems = if (f.customRams.contains(value)) f.customRams else f.customRams + value
                    f.copy(customRams = newItems, ram = value)
                }
                "color" -> {
                    val newItems = if (f.customColors.contains(value)) f.customColors else f.customColors + value
                    f.copy(customColors = newItems, color = value)
                }
                "body" -> {
                    val newItems = if (f.customBodyConditions.contains(value)) f.customBodyConditions else f.customBodyConditions + value
                    f.copy(customBodyConditions = newItems, body = value)
                }
                "screen" -> {
                    val newItems = if (f.customScreenConditions.contains(value)) f.customScreenConditions else f.customScreenConditions + value
                    f.copy(customScreenConditions = newItems, screen = value)
                }
                "battery" -> {
                    val formattedVal = if (!value.endsWith("%")) "$value%" else value
                    val newItems = if (f.customBatteryHealths.contains(formattedVal)) f.customBatteryHealths else f.customBatteryHealths + formattedVal
                    f.copy(customBatteryHealths = newItems, battery = formattedVal)
                }
                else -> f
            }
            state.copy(buyForm = updatedForm)
        }
    }

    fun toggleAccessory(acc: String) {
        val current = _uiState.value.buyForm.accessories
        val updated = current.toMutableMap()
        updated[acc] = !(current[acc] ?: false)
        _uiState.update { it.copy(buyForm = it.buyForm.copy(accessories = updated)) }
    }

    fun toggleAddingCustomTerm() {
        _uiState.update { it.copy(buyForm = it.buyForm.copy(isAddingCustomTerm = !it.buyForm.isAddingCustomTerm)) }
    }

    fun toggleBuyCustomTermsEnabled() {
        _uiState.update {
            it.copy(buyForm = it.buyForm.copy(customTermsEnabled = !it.buyForm.customTermsEnabled))
        }
        saveCurrentState()
    }

    fun toggleBuyCustomTermChecked(term: String) {
        _uiState.update { state ->
            val current = state.buyForm.checkedCustomTerms
            val updated = if (current.contains(term)) current - term else current + term
            state.copy(buyForm = state.buyForm.copy(checkedCustomTerms = updated))
        }
        saveCurrentState()
    }

    fun updateNewTermText(v: String) = _uiState.update { it.copy(buyForm = it.buyForm.copy(newterm = v)) }

    fun addCustomTerm() {
        val term = _uiState.value.buyForm.newterm.trim()
        if (term.isNotEmpty()) {
            _uiState.update {
                val updatedTerms = (it.buyForm.customTerms + term).distinct()
                val updatedChecked = it.buyForm.checkedCustomTerms + term
                it.copy(
                    buyForm = it.buyForm.copy(
                        customTerms = updatedTerms,
                        checkedCustomTerms = updatedChecked,
                        newterm = "",
                        isAddingCustomTerm = false
                    )
                )
            }
            saveCurrentState()
        }
    }

    fun removeCustomTerm(index: Int) {
        val current = _uiState.value.buyForm.customTerms
        if (index in current.indices) {
            val removedTerm = current[index]
            _uiState.update {
                it.copy(
                    buyForm = it.buyForm.copy(
                        customTerms = current.filterIndexed { i, _ -> i != index },
                        checkedCustomTerms = it.buyForm.checkedCustomTerms - removedTerm
                    )
                )
            }
            saveCurrentState()
        }
    }

    // Required fields validation
    fun getMissingRequiredFields(): List<String> {
        val f = _uiState.value.buyForm
        val missing = mutableListOf<String>()
        val digitsOnly: (String) -> String = { it.filter { c -> c.isDigit() } }

        if (f.seller.trim().isEmpty()) missing.add("Seller Name")
        if (digitsOnly(f.cnic).length != 13) missing.add("CNIC (13 digits)")
        if (digitsOnly(f.phone).length < 10) missing.add("Phone Number")
        if (f.brand.trim().isEmpty()) missing.add("Mobile Brand")
        if (f.model.trim().isEmpty()) missing.add("Mobile Model")
        val imei1Digits = digitsOnly(f.imei1)
        if (imei1Digits.length !in 4..15) missing.add("IMEI 1 (4–15 digits)")
        val imei2Digits = digitsOnly(f.imei2)
        if (f.imei2.isNotBlank() && imei2Digits.length !in 4..15) missing.add("IMEI 2 (4–15 digits)")
        val priceNum = digitsOnly(f.price).toLongOrNull() ?: 0L
        if (priceNum <= 0L) missing.add("Pricing")

        return missing
    }

    fun getRequiredCount(): Pair<Int, Int> {
        val f = _uiState.value.buyForm
        val digitsOnly: (String) -> String = { it.filter { c -> c.isDigit() } }
        var ok = 0
        if (f.seller.trim().isNotEmpty()) ok++
        if (digitsOnly(f.cnic).length == 13) ok++
        if (digitsOnly(f.phone).length >= 10) ok++
        if (f.brand.trim().isNotEmpty()) ok++
        if (f.model.trim().isNotEmpty()) ok++
        if (digitsOnly(f.imei1).length in 4..15) ok++
        if ((digitsOnly(f.price).toLongOrNull() ?: 0L) > 0L) ok++
        return Pair(ok, 7)
    }

    fun savePurchase(andViewStock: Boolean) {
        if (_uiState.value.buyForm.isSubmitting) return

        val missing = getMissingRequiredFields()
        if (missing.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    buyForm = it.buyForm.copy(
                        hasAttemptedSubmit = true,
                        toastMessage = ""
                    )
                )
            }
            return
        }

        val f = _uiState.value.buyForm
        val digitsOnly: (String) -> String = { it.filter { c -> c.isDigit() } }
        val priceLong = digitsOnly(f.price).toLongOrNull() ?: 0L
        val cleanImei1 = digitsOnly(f.imei1).ifBlank { f.imei1.trim().ifBlank { "N/A" } }
        val cleanImei2 = digitsOnly(f.imei2).ifBlank { f.imei2.trim() }
        val fullModelTitle = "${f.brand} ${f.model}".trim().ifBlank { "Bought Mobile" }
        val selectedAccessories = f.accessories.filterValues { it }.keys.toList()

        val now = System.currentTimeMillis()
        val stateSnap = _uiState.value
        val rawPaid = digitsOnly(stateSnap.buyAmountPaid).toLongOrNull()
        val effectivePaid = when {
            stateSnap.buyPaymentMethod.equals("Credit", ignoreCase = true) && rawPaid == null -> 0L
            rawPaid != null -> rawPaid.coerceAtMost(priceLong)
            else -> priceLong
        }
        val remainingBal = (priceLong - effectivePaid).coerceAtLeast(0L)
        val payStatus = when {
            remainingBal <= 0L -> "Paid"
            effectivePaid <= 0L -> "Unpaid"
            else -> "Partial"
        }

        val activeBuyWarrantyTerms = if (f.customTermsEnabled) {
            f.customTerms.filter { f.checkedCustomTerms.contains(it) }
        } else {
            emptyList()
        }

        val newRecord = StockItem(
            id = now,
            model = fullModelTitle,
            brand = f.brand,
            modelName = f.model,
            imei = cleanImei1,
            imei2 = cleanImei2,
            sub = "${f.storage} · ${f.ram} · ${f.color} · ${f.box}",
            price = priceLong,
            sim = f.sim,
            box = f.box,
            storage = f.storage,
            ram = f.ram,
            color = f.color,
            bodyCondition = f.body,
            screenCondition = f.screen,
            batteryHealth = f.battery,
            accessories = selectedAccessories,
            warrantyTerms = activeBuyWarrantyTerms,
            warrantyNote = f.wnote,
            purchaseRemarks = f.prem,
            sellerName = f.seller.trim(),
            sellerPhone = f.phone.trim(),
            sellerWa = f.wa.trim(),
            sellerCnic = f.cnic.trim(),
            sellerFather = f.father.trim(),
            sellerAddress = f.addr.trim(),
            sellerRemarks = f.srem.trim(),
            cnicFrontUri = f.cnicFrontUri,
            cnicBackUri = f.cnicBackUri,
            phonePhotoUris = f.phonePhotoUris,
            ramVerified = f.ramVerified,
            boxVerified = f.boxVerified,
            bodyVerified = f.bodyVerified,
            batteryVerified = f.batteryVerified,
            screenVerified = f.screenVerified,
            timestamp = now,
            paymentMethod = stateSnap.buyPaymentMethod,
            amountPaid = effectivePaid,
            remainingBalance = remainingBal
        )

        val purchaseIndex = stateSnap.receipts.count { it.type == ReceiptType.PURCHASE } + 1001
        val purchaseReceipt = ReceiptRecord(
            id = now,
            receiptNumber = "SMZ-PUR-$purchaseIndex",
            timestamp = now,
            type = ReceiptType.PURCHASE,
            partyName = f.seller.trim().ifBlank { "Supplier" },
            partyPhone = f.phone.trim(),
            partyCnic = f.cnic.trim(),
            brand = f.brand,
            modelName = f.model,
            fullModel = fullModelTitle,
            imei = cleanImei1,
            imei2 = cleanImei2,
            color = f.color,
            storage = f.storage,
            ram = f.ram,
            condition = if (f.box.equals("Box Pack", ignoreCase = true)) "New" else "Used",
            bodyCondition = f.body,
            screenCondition = f.screen,
            batteryHealth = f.battery,
            ptaStatus = f.sim,
            boxStatus = f.box,
            quantity = 1,
            unitPrice = priceLong,
            totalAmount = priceLong,
            amountPaid = effectivePaid,
            remainingBalance = remainingBal,
            paymentMethod = stateSnap.buyPaymentMethod,
            paymentStatus = payStatus,
            accessories = selectedAccessories,
            notes = f.prem.trim(),
            sourceRecordId = now
        )

        val savedCustomBrands = f.customBrands
        val savedCustomModels = f.customModels
        val savedCustomSim = f.customSimStatuses
        val savedCustomPkg = f.customPackaging
        val savedCustomStorage = f.customStorages
        val savedCustomRam = f.customRams
        val savedCustomColor = f.customColors
        val savedCustomBody = f.customBodyConditions
        val savedCustomScreen = f.customScreenConditions
        val savedCustomBattery = f.customBatteryHealths
        val savedCustomTerms = f.customTerms
        val savedCheckedCustomTerms = f.checkedCustomTerms
        val savedCustomTermsEnabled = f.customTermsEnabled

        _uiState.update {
            it.copy(
                stockItems = listOf(newRecord) + it.stockItems,
                receipts = listOf(purchaseReceipt) + it.receipts,
                buyAmountPaid = "",
                stockSelectedFilter = if (andViewStock) "All" else it.stockSelectedFilter,
                stockSearchQuery = if (andViewStock) "" else it.stockSearchQuery,
                buyForm = BuyFormState(
                    customBrands = savedCustomBrands,
                    customModels = savedCustomModels,
                    customSimStatuses = savedCustomSim,
                    customPackaging = savedCustomPkg,
                    customStorages = savedCustomStorage,
                    customRams = savedCustomRam,
                    customColors = savedCustomColor,
                    customBodyConditions = savedCustomBody,
                    customScreenConditions = savedCustomScreen,
                    customBatteryHealths = savedCustomBattery,
                    customTerms = savedCustomTerms,
                    checkedCustomTerms = savedCheckedCustomTerms,
                    customTermsEnabled = savedCustomTermsEnabled,
                    toastMessage = if (andViewStock) "" else "Purchase saved & receipt generated!"
                ),
                currentScreen = if (andViewStock) AppScreen.STOCK else it.currentScreen
            )
        }
        saveCurrentState()
        triggerSuccessBurst("Purchase Saved & Receipt Ready!")

        if (!andViewStock) {
            viewModelScope.launch {
                delay(2600)
                _uiState.update { it.copy(buyForm = it.buyForm.copy(toastMessage = "")) }
            }
        }
    }

    fun deleteStockItem(itemId: Long) {
        _uiState.update { state ->
            state.copy(
                stockItems = state.stockItems.filter { it.id != itemId },
                receipts = state.receipts.filter { it.sourceRecordId != itemId && it.id != itemId },
                selectedStockItemId = if (state.selectedStockItemId == itemId) null else state.selectedStockItemId
            )
        }
        saveCurrentState()
    }

    fun deleteSoldItem(soldId: Long) {
        _uiState.update { state ->
            val updatedSold = state.soldItems.filter { it.id != soldId }
            val updatedReceipts = state.receipts.filter {
                it.sourceRecordId != soldId && it.id != soldId && it.id != soldId + 1L
            }
            state.copy(
                soldItems = updatedSold,
                receipts = updatedReceipts,
                totalSales = updatedSold.sumOf { it.salePrice },
                salesCount = updatedSold.size,
                totalProfit = updatedSold.sumOf { it.profit },
                totalSoldCost = updatedSold.sumOf { it.purchasePrice }
            )
        }
        saveCurrentState()
    }

    fun deleteSellerEntry(entryId: String) {
        when {
            entryId.startsWith("stock_") -> {
                val id = entryId.removePrefix("stock_").toLongOrNull() ?: return
                deleteStockItem(id)
            }
            entryId.startsWith("sold_seller_") -> {
                val id = entryId.removePrefix("sold_seller_").toLongOrNull() ?: return
                deleteSoldItem(id)
            }
        }
    }

    fun deleteCustomerRecord(customerId: Long) {
        _uiState.update { state ->
            state.copy(customers = state.customers.filter { it.id != customerId })
        }
        saveCurrentState()
    }

    fun deleteExpense(expenseId: Long) {
        _uiState.update { state ->
            state.copy(expenses = state.expenses.filter { it.id != expenseId })
        }
        saveCurrentState()
    }

    fun deletePaymentRecord(paymentId: Long) {
        _uiState.update { state ->
            state.copy(payments = state.payments.filter { it.id != paymentId })
        }
        saveCurrentState()
    }

    fun deletePersonPaymentTransaction(personId: Long, transactionId: Long) {
        _uiState.update { state ->
            val updatedPeople = state.personPayments.map { person ->
                if (person.id == personId) {
                    val removedTx = person.transactions.find { it.id == transactionId }
                    val remainingTx = person.transactions.filter { it.id != transactionId }
                    if (removedTx != null) {
                        val newGiven = if (removedTx.type == "GIVEN") {
                            (person.amountGiven - removedTx.amount).coerceAtLeast(0L)
                        } else person.amountGiven
                        val newReceived = if (removedTx.type != "GIVEN") {
                            (person.amountReceivedBack - removedTx.amount).coerceAtLeast(0L)
                        } else person.amountReceivedBack
                        person.copy(
                            amountGiven = newGiven,
                            amountReceivedBack = newReceived,
                            transactions = remainingTx
                        )
                    } else person
                } else person
            }
            state.copy(personPayments = updatedPeople)
        }
        saveCurrentState()
    }

    fun deleteReceipt(receiptId: Long) {
        _uiState.update { state ->
            val target = state.allReceipts.find { it.id == receiptId }
            val sourceId = target?.sourceRecordId ?: receiptId
            val updatedStock = state.stockItems.filter { it.id != sourceId && it.id != receiptId }
            val updatedSold = state.soldItems.filter { it.id != sourceId && it.id != receiptId && it.id != receiptId - 1L }
            val updatedReceipts = state.receipts.filter {
                it.id != receiptId && it.sourceRecordId != sourceId && it.id != sourceId + 1L
            }
            state.copy(
                stockItems = updatedStock,
                soldItems = updatedSold,
                receipts = updatedReceipts,
                totalSales = updatedSold.sumOf { it.salePrice },
                salesCount = updatedSold.size,
                totalProfit = updatedSold.sumOf { it.profit },
                totalSoldCost = updatedSold.sumOf { it.purchasePrice },
                selectedStockItemId = if (state.selectedStockItemId == sourceId) null else state.selectedStockItemId
            )
        }
        saveCurrentState()
    }

    fun cancelBuyForm() {
        _uiState.update { it.copy(currentScreen = AppScreen.HOME) }
    }

    // Stock Filter & Search
    fun updateStockSearchQuery(q: String) = _uiState.update { it.copy(stockSearchQuery = q) }
    fun updateStockFilter(filter: String) = _uiState.update { it.copy(stockSelectedFilter = filter) }

    // Global Mobile Search (IMEI, Name, Number)
    fun updateGlobalSearchQuery(q: String) = _uiState.update { it.copy(globalSearchQuery = q) }
    fun updateGlobalSearchStatusFilter(filter: String) = _uiState.update { it.copy(globalSearchStatusFilter = filter) }
    fun updateGlobalSearchFieldFilter(filter: String) = _uiState.update { it.copy(globalSearchFieldFilter = filter) }

    fun getFilteredStock(): List<StockItem> {
        val st = _uiState.value
        val flt = st.stockSelectedFilter
        val q = st.stockSearchQuery.trim().lowercase()

        val filterMap = mapOf("PTA" to "PTA Approved")
        val targetSim = filterMap[flt] ?: flt

        return st.stockItems.filter { r ->
            (flt == "All" || r.sim == targetSim) &&
                    (q.isEmpty() || (r.model + r.imei).lowercase().contains(q))
        }
    }

    // Selling form updates (Full Mobile Details + Photos, NO seller details)
    fun updateSellSearchQuery(v: String) = _uiState.update { it.copy(sellSearchQuery = v) }

    fun updateSellBrand(brand: String) {
        val allModels = (PhoneCatalog.BRAND_MODELS[brand] ?: emptyList()) +
                (_uiState.value.buyForm.customModels[brand] ?: emptyList())
        val firstModel = allModels.firstOrNull() ?: ""
        _uiState.update {
            it.copy(
                sellBrand = brand,
                sellModelName = firstModel,
                sellModel = "$brand $firstModel".trim()
            )
        }
    }

    fun updateSellModelName(modelName: String) {
        _uiState.update {
            it.copy(
                sellModelName = modelName,
                sellModel = "${it.sellBrand} $modelName".trim()
            )
        }
    }

    fun updateSellModel(v: String) = _uiState.update { it.copy(sellModel = v, sellModelName = v) }
    fun updateSellImei(v: String) = _uiState.update { it.copy(sellImei = v) }
    fun updateSellImei2(v: String) = _uiState.update { it.copy(sellImei2 = v) }
    fun updateSellSim(v: String) = _uiState.update { it.copy(sellSim = v) }
    fun updateSellBox(v: String) = _uiState.update { it.copy(sellBox = v) }
    fun updateSellStorage(v: String) = _uiState.update { it.copy(sellStorage = v) }
    fun updateSellRam(v: String) = _uiState.update { it.copy(sellRam = v) }
    fun updateSellColor(v: String) = _uiState.update { it.copy(sellColor = v) }
    fun updateSellBody(v: String) = _uiState.update { it.copy(sellBody = v) }
    fun updateSellScreen(v: String) = _uiState.update { it.copy(sellScreen = v) }
    fun updateSellBattery(v: String) = _uiState.update { it.copy(sellBattery = v) }

    fun toggleSellAccessory(acc: String) {
        val current = _uiState.value.sellAccessories
        val updated = current.toMutableMap()
        updated[acc] = !(current[acc] ?: false)
        _uiState.update { it.copy(sellAccessories = updated) }
    }

    fun addSellPhonePhotoUri(uri: String) {
        _uiState.update { it.copy(sellPhonePhotoUris = (it.sellPhonePhotoUris + uri).distinct()) }
    }

    fun addSellPhonePhotoUris(uris: List<String>) {
        _uiState.update { it.copy(sellPhonePhotoUris = (it.sellPhonePhotoUris + uris).distinct()) }
    }

    fun removeSellPhonePhotoUri(index: Int) {
        val current = _uiState.value.sellPhonePhotoUris
        if (index in current.indices) {
            _uiState.update {
                it.copy(sellPhonePhotoUris = current.filterIndexed { i, _ -> i != index })
            }
        }
    }

    fun updateSellCustomer(v: String) = _uiState.update { it.copy(sellCustomer = v) }
    fun updateSellCustomerPhone(v: String) {
        val limited = v.filter { it.isDigit() }.take(11)
        _uiState.update { it.copy(sellCustomerPhone = limited) }
    }
    fun updateSellCustomerCnic(rawInput: String) {
        val digits = rawInput.filter { it.isDigit() }.take(13)
        val formatted = when {
            digits.length <= 5 -> digits
            digits.length <= 12 -> "${digits.substring(0, 5)}-${digits.substring(5)}"
            else -> "${digits.substring(0, 5)}-${digits.substring(5, 12)}-${digits.substring(12)}"
        }
        _uiState.update { it.copy(sellCustomerCnic = formatted) }
    }
    fun updateSellCustomerAddress(v: String) = _uiState.update { it.copy(sellCustomerAddress = v) }
    fun updateSellDateFormatted(v: String) = _uiState.update { it.copy(sellDateFormatted = v) }
    fun updateSellPrice(v: String) {
        val clean = v.filter { c -> c.isDigit() }
        _uiState.update { state ->
            state.copy(sellPrice = clean, sellAmountPaid = clean)
        }
    }
    fun updateSellPaymentMethod(v: String) = _uiState.update { it.copy(sellPaymentMethod = v) }
    fun updateSellNote(v: String) = _uiState.update { it.copy(sellNote = v) }

    fun toggleAddingSellCustomTerm() {
        _uiState.update { it.copy(isAddingSellCustomTerm = !it.isAddingSellCustomTerm) }
    }

    fun toggleSellCustomTermsEnabled() {
        _uiState.update { it.copy(sellCustomTermsEnabled = !it.sellCustomTermsEnabled) }
        saveCurrentState()
    }

    fun toggleSellCustomTermChecked(term: String) {
        _uiState.update { state ->
            val current = state.sellCheckedCustomTerms
            val updated = if (current.contains(term)) current - term else current + term
            state.copy(sellCheckedCustomTerms = updated)
        }
        saveCurrentState()
    }

    fun updateSellNewTermText(v: String) = _uiState.update { it.copy(sellNewTerm = v) }

    fun addSellCustomTerm() {
        val term = _uiState.value.sellNewTerm.trim()
        if (term.isNotEmpty()) {
            _uiState.update {
                val updatedTerms = (it.sellCustomTerms + term).distinct()
                val updatedChecked = it.sellCheckedCustomTerms + term
                it.copy(
                    sellCustomTerms = updatedTerms,
                    sellCheckedCustomTerms = updatedChecked,
                    sellNewTerm = "",
                    isAddingSellCustomTerm = false
                )
            }
            saveCurrentState()
        }
    }

    fun removeSellCustomTerm(index: Int) {
        val current = _uiState.value.sellCustomTerms
        if (index in current.indices) {
            val removed = current[index]
            _uiState.update {
                it.copy(
                    sellCustomTerms = current.filterIndexed { i, _ -> i != index },
                    sellCheckedCustomTerms = it.sellCheckedCustomTerms - removed
                )
            }
            saveCurrentState()
        }
    }

    fun selectStockItemForSale(item: StockItem, navigateToSell: Boolean = false) {
        val inferredBrand = item.brand.ifBlank {
            PhoneCatalog.BRANDS.firstOrNull { item.model.startsWith(it, ignoreCase = true) } ?: "Apple"
        }
        val inferredModelName = item.modelName.ifBlank {
            item.model.removePrefix(inferredBrand).trim().ifBlank { item.model }
        }
        val accMap = PhoneCatalog.ALL_ACCESSORIES.associateWith { acc ->
            item.accessories.contains(acc)
        }
        // Only link mobile photos (NEVER seller CNIC photos)
        val mobileOnlyPhotos = item.phonePhotoUris.filter { uri ->
            uri != item.cnicFrontUri && uri != item.cnicBackUri
        }
        _uiState.update {
            it.copy(
                selectedStockItemId = item.id,
                sellBrand = inferredBrand,
                sellModelName = inferredModelName,
                sellModel = item.model,
                sellImei = if (item.imei == "N/A") "" else item.imei,
                sellImei2 = item.imei2,
                sellSim = item.sim,
                sellBox = item.box,
                sellStorage = item.storage,
                sellRam = item.ram,
                sellColor = item.color,
                sellBody = item.bodyCondition,
                sellScreen = item.screenCondition,
                sellBattery = item.batteryHealth,
                sellAccessories = if (item.accessories.isNotEmpty()) accMap else it.sellAccessories,
                sellPhonePhotoUris = mobileOnlyPhotos,
                sellPurchasePrice = item.price,
                sellToastMessage = "",
                currentScreen = if (navigateToSell) AppScreen.SELL else it.currentScreen
            )
        }
    }

    fun clearSelectedStockForSale() {
        _uiState.update {
            it.copy(
                selectedStockItemId = null,
                sellBrand = "Apple",
                sellModelName = "iPhone 16 Pro Max",
                sellModel = "Apple iPhone 16 Pro Max",
                sellImei = "",
                sellImei2 = "",
                sellSim = "PTA Approved",
                sellBox = "Box Pack",
                sellStorage = "256GB",
                sellRam = "8GB",
                sellColor = "Black",
                sellBody = "Excellent",
                sellScreen = "Excellent (Clean, No Scratches)",
                sellBattery = "100%",
                sellPhonePhotoUris = emptyList(),
                sellPurchasePrice = 0L
            )
        }
    }

    fun prefillSellFromStock(item: StockItem) {
        selectStockItemForSale(item = item, navigateToSell = true)
    }

    fun updateLogoUri(uri: String?) {
        _uiState.update {
            it.copy(
                customLogoUri = uri,
                settings = if (uri == null) {
                    it.settings.copy(
                        logoScale = 1f,
                        logoOffsetX = 0f,
                        logoOffsetY = 0f,
                        logoFitToContainer = false
                    )
                } else {
                    it.settings
                }
            )
        }
        saveCurrentState()
    }

    fun updateLogoTransform(
        scale: Float = _uiState.value.settings.logoScale,
        offsetX: Float = _uiState.value.settings.logoOffsetX,
        offsetY: Float = _uiState.value.settings.logoOffsetY,
        fitToContainer: Boolean = _uiState.value.settings.logoFitToContainer
    ) {
        _uiState.update {
            it.copy(
                settings = it.settings.copy(
                    logoScale = scale.coerceIn(0.5f, 3.0f),
                    logoOffsetX = offsetX.coerceIn(-120f, 120f),
                    logoOffsetY = offsetY.coerceIn(-120f, 120f),
                    logoFitToContainer = fitToContainer
                )
            )
        }
        saveCurrentState()
    }

    fun dismissLastCreatedSaleReceipt() {
        _uiState.update {
            it.copy(
                lastCreatedSaleReceipt = null,
                currentScreen = AppScreen.HOME
            )
        }
    }

    fun recordSale() {
        val state = _uiState.value
        val digitsOnly: (String) -> String = { it.filter { c -> c.isDigit() } }
        val salePriceLong = digitsOnly(state.sellPrice).toLongOrNull() ?: 0L

        val cleanImei = digitsOnly(state.sellImei)
        val matchedItem = state.stockItems.find { it.id == state.selectedStockItemId }
            ?: state.stockItems.find { item ->
                (cleanImei.isNotBlank() && (item.imei == cleanImei || item.imei2 == cleanImei))
            }

        if (matchedItem == null) {
            _uiState.update {
                it.copy(sellToastMessage = "Please select an available mobile from your purchased inventory first.")
            }
            return
        }

        if (salePriceLong <= 0L) {
            _uiState.update {
                it.copy(sellToastMessage = "Please enter a valid selling price.")
            }
            return
        }

        // Prevent selling the exact same stock item twice
        if (state.soldItems.any { it.originalStockId == matchedItem.id }) {
            _uiState.update {
                it.copy(sellToastMessage = "This mobile has already been sold.")
            }
            return
        }

        val cost = matchedItem.price
        val profit = salePriceLong - cost
        val fullModel = matchedItem.model
        val selectedAcc = matchedItem.accessories
        val combinedPhotos = (state.sellPhonePhotoUris + matchedItem.phonePhotoUris)
            .filter { it != matchedItem.cnicFrontUri && it != matchedItem.cnicBackUri }
            .distinct()

        val now = System.currentTimeMillis()
        val effectivePaid = salePriceLong
        val remainingBal = 0L
        val payStatus = "Paid"

        val custName = state.sellCustomer.trim().ifBlank { "Walk-in Customer" }
        val custPhone = state.sellCustomerPhone.trim()
        val custCnic = state.sellCustomerCnic.trim()
        val custAddr = state.sellCustomerAddress.trim()

        val activeSellTerms = if (state.sellCustomTermsEnabled) {
            state.sellCustomTerms.filter { state.sellCheckedCustomTerms.contains(it) }
        } else {
            emptyList()
        }
        val combinedSaleNote = listOfNotNull(
            activeSellTerms.takeIf { it.isNotEmpty() }?.joinToString(", "),
            state.sellNote.trim().takeIf { it.isNotEmpty() }
        ).joinToString(" · ")

        val soldRecord = SoldMobileItem(
            id = now,
            originalStockId = matchedItem.id,
            model = fullModel,
            brand = matchedItem.brand,
            modelName = matchedItem.modelName,
            imei = matchedItem.imei,
            imei2 = matchedItem.imei2,
            sub = matchedItem.sub,
            sim = matchedItem.sim,
            box = matchedItem.box,
            storage = matchedItem.storage,
            ram = matchedItem.ram,
            color = matchedItem.color,
            bodyCondition = matchedItem.bodyCondition,
            screenCondition = matchedItem.screenCondition,
            batteryHealth = matchedItem.batteryHealth,
            accessories = selectedAcc,
            saleNote = combinedSaleNote,
            purchasePrice = cost,
            salePrice = salePriceLong,
            profit = profit,
            paymentMethod = state.sellPaymentMethod,
            amountPaid = effectivePaid,
            remainingBalance = remainingBal,
            customerName = custName,
            customerPhone = custPhone,
            customerCnic = custCnic,
            customerAddress = custAddr,
            sellerName = matchedItem.sellerName,
            sellerFather = matchedItem.sellerFather,
            sellerPhone = matchedItem.sellerPhone,
            sellerWa = matchedItem.sellerWa,
            sellerCnic = matchedItem.sellerCnic,
            sellerAddress = matchedItem.sellerAddress,
            phonePhotoUris = combinedPhotos,
            saleDateFormatted = state.sellDateFormatted,
            timestamp = now
        )

        val saleIndex = state.receipts.count { it.type == ReceiptType.SALE } + 1001
        val saleReceipt = ReceiptRecord(
            id = now + 1L,
            receiptNumber = "SMZ-SAL-$saleIndex",
            timestamp = now,
            type = ReceiptType.SALE,
            partyName = custName,
            partyPhone = custPhone,
            partyCnic = custCnic,
            brand = matchedItem.brand,
            modelName = matchedItem.modelName,
            fullModel = fullModel,
            imei = matchedItem.imei,
            imei2 = matchedItem.imei2,
            color = matchedItem.color,
            storage = matchedItem.storage,
            ram = matchedItem.ram,
            condition = if (matchedItem.box.equals("Box Pack", ignoreCase = true)) "New" else "Used",
            bodyCondition = matchedItem.bodyCondition,
            screenCondition = matchedItem.screenCondition,
            batteryHealth = matchedItem.batteryHealth,
            ptaStatus = matchedItem.sim,
            boxStatus = matchedItem.box,
            quantity = 1,
            unitPrice = salePriceLong,
            totalAmount = salePriceLong,
            amountPaid = effectivePaid,
            remainingBalance = remainingBal,
            paymentMethod = state.sellPaymentMethod,
            paymentStatus = payStatus,
            accessories = selectedAcc,
            notes = combinedSaleNote,
            sourceRecordId = now
        )

        // Save or update Customer Record with this sale transaction
        val existingCustomer = state.customers.find {
            (custPhone.isNotBlank() && it.phone == custPhone) ||
                    it.name.equals(custName, ignoreCase = true)
        }
        val updatedCustomers = if (existingCustomer != null) {
            state.customers.map { c ->
                if (c.id == existingCustomer.id) {
                    c.copy(
                        phone = custPhone.ifBlank { c.phone },
                        cnic = custCnic.ifBlank { c.cnic },
                        address = custAddr.ifBlank { c.address }
                    )
                } else c
            }
        } else if (state.sellCustomer.trim().isNotEmpty() || custPhone.isNotEmpty()) {
            listOf(
                CustomerRecord(
                    id = now + 2L,
                    name = custName,
                    phone = custPhone,
                    cnic = custCnic,
                    address = custAddr,
                    toReceive = 0L,
                    toPay = 0L
                )
            ) + state.customers
        } else {
            state.customers
        }

        val updatedStock = state.stockItems.filter { it.id != matchedItem.id }

        _uiState.update {
            it.copy(
                stockItems = updatedStock,
                soldItems = listOf(soldRecord) + it.soldItems,
                receipts = listOf(saleReceipt) + it.receipts,
                customers = updatedCustomers,
                totalSales = it.totalSales + salePriceLong,
                salesCount = it.salesCount + 1,
                totalProfit = it.totalProfit + profit,
                totalSoldCost = it.totalSoldCost + cost,
                selectedStockItemId = null,
                sellModel = "Apple iPhone 16 Pro Max",
                sellBrand = "Apple",
                sellModelName = "iPhone 16 Pro Max",
                sellImei = "",
                sellImei2 = "",
                sellCustomer = "",
                sellCustomerPhone = "",
                sellCustomerCnic = "",
                sellCustomerAddress = "",
                sellPrice = "",
                sellAmountPaid = "",
                sellNote = "",
                sellToastMessage = "",
                sellPhonePhotoUris = emptyList(),
                sellPurchasePrice = 0L,
                lastCreatedSaleReceipt = saleReceipt
            )
        }
        saveCurrentState()
        triggerSuccessBurst("Sale Completed! +${state.shopProfile.currency} ${formatCompactPrice(salePriceLong)}")
    }

    // Buy & Sell payment amount helpers
    fun updateBuyPaymentMethod(v: String) = _uiState.update { it.copy(buyPaymentMethod = v) }
    fun updateBuyAmountPaid(v: String) = _uiState.update { it.copy(buyAmountPaid = v.filter { c -> c.isDigit() }) }
    fun updateSellAmountPaid(v: String) = _uiState.update { it.copy(sellAmountPaid = v.filter { c -> c.isDigit() }) }

    // Receipts Filters & Actions
    fun updateReceiptSearchQuery(q: String) = _uiState.update { it.copy(receiptSearchQuery = q) }
    fun updateReceiptTypeFilter(f: String) = _uiState.update { it.copy(receiptTypeFilter = f) }
    fun updateReceiptDateFilter(f: String) = _uiState.update { it.copy(receiptDateFilter = f) }
    fun updateReceiptStatusFilter(f: String) = _uiState.update { it.copy(receiptStatusFilter = f) }

    fun updateReceiptPayment(receiptId: Long, newAmountPaid: Long, newPaymentMethod: String) {
        _uiState.update { state ->
            val updatedReceipts = state.allReceipts.map { r ->
                if (r.id == receiptId) {
                    val clampedPaid = newAmountPaid.coerceIn(0L, r.totalAmount)
                    val rem = (r.totalAmount - clampedPaid).coerceAtLeast(0L)
                    val status = when {
                        rem <= 0L -> "Paid"
                        clampedPaid <= 0L -> "Unpaid"
                        else -> "Partial"
                    }
                    r.copy(
                        amountPaid = clampedPaid,
                        remainingBalance = rem,
                        paymentMethod = newPaymentMethod,
                        paymentStatus = status
                    )
                } else r
            }
            state.copy(receipts = updatedReceipts)
        }
        saveCurrentState()
    }

    // Analytics Filters
    fun updateAnalyticsDateFilter(f: String) = _uiState.update { it.copy(analyticsDateFilter = f) }
    fun updateAnalyticsCustomDateRange(startMillis: Long?, endMillis: Long?) {
        _uiState.update {
            it.copy(
                analyticsDateFilter = "Custom Date Range",
                analyticsCustomStartMillis = startMillis,
                analyticsCustomEndMillis = endMillis
            )
        }
    }

    // Customers
    fun updateCustomerQuery(v: String) = _uiState.update { it.copy(customerQuery = v) }

    fun addCustomer(name: String, phone: String, toReceive: Long, toPay: Long) {
        if (name.trim().isEmpty()) return
        val record = CustomerRecord(
            id = System.currentTimeMillis(),
            name = name.trim(),
            phone = phone.trim(),
            toReceive = toReceive.coerceAtLeast(0L),
            toPay = toPay.coerceAtLeast(0L)
        )
        _uiState.update { it.copy(customers = listOf(record) + it.customers) }
        saveCurrentState()
    }

    // Payment
    fun updatePaymentType(v: String) = _uiState.update { it.copy(paymentType = v) }
    fun updatePaymentPerson(v: String) = _uiState.update { it.copy(paymentPerson = v) }
    fun updatePaymentAmount(v: String) = _uiState.update { it.copy(paymentAmount = v.filter { c -> c.isDigit() }) }
    fun updatePaymentMethod(v: String) = _uiState.update { it.copy(paymentMethod = v) }
    fun updatePaymentNote(v: String) = _uiState.update { it.copy(paymentNote = v) }

    fun recordPayment(type: String, person: String, amount: Long, method: String, note: String) {
        if (amount <= 0L) return
        val record = PaymentRecord(
            id = System.currentTimeMillis(),
            timestamp = System.currentTimeMillis(),
            type = type,
            person = person.trim().ifBlank { if (type == "Received") "Customer" else "Supplier" },
            amount = amount,
            method = method,
            note = note.trim()
        )
        _uiState.update {
            it.copy(
                payments = listOf(record) + it.payments,
                paymentPerson = "",
                paymentAmount = "",
                paymentNote = ""
            )
        }
        saveCurrentState()
        triggerSuccessBurst("Payment Recorded!")
    }

    // Expenses
    fun updateExpenseCategory(v: String) = _uiState.update { it.copy(expenseCategory = v) }
    fun updateExpenseAmount(v: String) = _uiState.update { it.copy(expenseAmount = v.filter { c -> c.isDigit() }) }
    fun updateExpenseNote(v: String) = _uiState.update { it.copy(expenseNote = v) }

    fun recordExpense(category: String, amount: Long, note: String) {
        if (amount <= 0L) return
        val record = ExpenseRecord(
            id = System.currentTimeMillis(),
            timestamp = System.currentTimeMillis(),
            category = category,
            amount = amount,
            note = note.trim()
        )
        _uiState.update {
            it.copy(
                expenses = listOf(record) + it.expenses,
                expenseAmount = "",
                expenseNote = ""
            )
        }
        saveCurrentState()
        triggerSuccessBurst("Expense Added!")
    }

    // Person-Wise Money Management (Strictly separate from mobile purchasing/selling & business profit)
    fun addPersonPaymentRecord(
        name: String,
        fatherName: String = "",
        whatsappNumber: String = "",
        notes: String = "",
        amountToReceive: Long = 0L,
        initialAmountGiven: Long = 0L,
        amountICanGive: Long = 0L
    ) {
        if (name.trim().isEmpty()) return
        val now = System.currentTimeMillis()
        val initialTxList = mutableListOf<PersonPaymentTransaction>()
        if (initialAmountGiven > 0L) {
            initialTxList.add(
                PersonPaymentTransaction(
                    id = now,
                    timestamp = now,
                    type = "GIVEN",
                    amount = initialAmountGiven,
                    note = notes.trim().ifBlank { "Amount given" }
                )
            )
        }
        val newPerson = PersonPaymentRecord(
            id = now,
            name = name.trim(),
            fatherName = fatherName.trim(),
            whatsappNumber = whatsappNumber.trim(),
            notes = notes.trim(),
            amountToReceive = amountToReceive.coerceAtLeast(0L),
            amountGiven = initialAmountGiven.coerceAtLeast(0L),
            maxCreditLimit = (initialAmountGiven + amountICanGive).coerceAtLeast(0L),
            amountICanGive = amountICanGive.coerceAtLeast(0L),
            amountReceivedBack = 0L,
            transactions = initialTxList,
            updatedAt = now
        )
        _uiState.update { it.copy(personPayments = listOf(newPerson) + it.personPayments) }
        saveCurrentState()
        triggerSuccessBurst("Person Ledger Created!")
    }

    fun editPersonPaymentRecord(
        personId: Long,
        name: String,
        fatherName: String = "",
        whatsappNumber: String = "",
        notes: String = "",
        amountToReceive: Long = 0L,
        amountICanGive: Long = 0L,
        amountGiven: Long? = null
    ) {
        val now = System.currentTimeMillis()
        _uiState.update { state ->
            val updated = state.personPayments.map { p ->
                if (p.id == personId) {
                    val newGiven = amountGiven?.coerceAtLeast(0L) ?: p.amountGiven
                    p.copy(
                        name = name.trim().ifBlank { p.name },
                        fatherName = fatherName.trim(),
                        whatsappNumber = whatsappNumber.trim(),
                        notes = notes.trim(),
                        amountToReceive = amountToReceive.coerceAtLeast(0L),
                        amountGiven = newGiven,
                        amountICanGive = amountICanGive.coerceAtLeast(0L),
                        maxCreditLimit = ((newGiven - p.amountReceivedBack).coerceAtLeast(0L) + amountICanGive).coerceAtLeast(p.maxCreditLimit),
                        updatedAt = now
                    )
                } else p
            }
            state.copy(personPayments = updated)
        }
        saveCurrentState()
    }

    fun deletePersonPaymentRecord(personId: Long) {
        _uiState.update { state ->
            state.copy(personPayments = state.personPayments.filter { it.id != personId })
        }
        saveCurrentState()
    }

    fun clearSellToastMessage() {
        _uiState.update { it.copy(sellToastMessage = "") }
    }

    fun updateShopCurrency(currency: String) {
        _uiState.update { state ->
            state.copy(
                shopProfile = state.shopProfile.copy(currency = currency),
                settings = state.settings.copy(currency = currency)
            )
        }
        saveCurrentState()
    }

    fun recordMoneyGivenToPerson(personId: Long, amount: Long, note: String) {
        if (amount <= 0L) return
        val now = System.currentTimeMillis()
        _uiState.update { state ->
            val updated = state.personPayments.map { p ->
                if (p.id == personId) {
                    val tx = PersonPaymentTransaction(
                        id = now,
                        timestamp = now,
                        type = "GIVEN",
                        amount = amount,
                        note = note.trim().ifBlank { "Additional money given" }
                    )
                    p.copy(
                        amountGiven = p.amountGiven + amount,
                        amountICanGive = (p.amountICanGive - amount).coerceAtLeast(0L),
                        transactions = listOf(tx) + p.transactions,
                        updatedAt = now
                    )
                } else p
            }
            state.copy(personPayments = updated)
        }
        saveCurrentState()
        triggerSuccessBurst("Money Given Recorded!")
    }

    fun recordMoneyReceivedBackFromPerson(personId: Long, amount: Long, note: String) {
        if (amount <= 0L) return
        val now = System.currentTimeMillis()
        _uiState.update { state ->
            val updated = state.personPayments.map { p ->
                if (p.id == personId) {
                    val tx = PersonPaymentTransaction(
                        id = now,
                        timestamp = now,
                        type = "RECEIVED_BACK",
                        amount = amount,
                        note = note.trim().ifBlank { "Money received" }
                    )
                    p.copy(
                        amountReceivedBack = p.amountReceivedBack + amount,
                        amountICanGive = p.amountICanGive + amount,
                        transactions = listOf(tx) + p.transactions,
                        updatedAt = now
                    )
                } else p
            }
            state.copy(personPayments = updated)
        }
        saveCurrentState()
        triggerSuccessBurst("Payment Received Back!")
    }

    // Settings updates
    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        _uiState.update { state ->
            val newSettings = transform(state.settings)
            val newProfile = if (newSettings.currency != state.shopProfile.currency) {
                state.shopProfile.copy(currency = newSettings.currency)
            } else {
                state.shopProfile
            }
            state.copy(settings = newSettings, shopProfile = newProfile)
        }
        saveCurrentState()
    }

    companion object {
        fun formatPrice(amount: Long): String {
            val formatter = DecimalFormat("#,###")
            return formatter.format(amount)
        }

        /**
         * Formats amounts into compact representations, e.g. 150,000 -> "150k",
         * 1,500,000 -> "1.5M", 0 -> "0", keeping figures short and readable.
         */
        fun formatCompactPrice(amount: Long): String {
            if (amount == 0L) return "0"
            val abs = kotlin.math.abs(amount)
            val sign = if (amount < 0) "-" else ""
            return when {
                abs >= 1_000_000_000L -> {
                    val b = abs / 1_000_000_000.0
                    val s = if (abs % 1_000_000_000L == 0L) {
                        "${abs / 1_000_000_000L}"
                    } else {
                        String.format(java.util.Locale.US, "%.1f", b).trimEnd('0').trimEnd('.')
                    }
                    "${sign}${s}B"
                }
                abs >= 1_000_000L -> {
                    val m = abs / 1_000_000.0
                    val s = if (abs % 1_000_000L == 0L) {
                        "${abs / 1_000_000L}"
                    } else {
                        String.format(java.util.Locale.US, "%.1f", m).trimEnd('0').trimEnd('.')
                    }
                    "${sign}${s}M"
                }
                abs >= 1_000L -> {
                    val k = abs / 1_000.0
                    val s = if (abs % 1_000L == 0L) {
                        "${abs / 1_000L}"
                    } else {
                        String.format(java.util.Locale.US, "%.1f", k).trimEnd('0').trimEnd('.')
                    }
                    "${sign}${s}k"
                }
                else -> "${sign}${abs}"
            }
        }
    }
}
