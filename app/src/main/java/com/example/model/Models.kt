package com.example.model

enum class AppScreen {
    HOME,
    SELL,
    BUY,
    STOCK,
    SEARCH,
    REPORTS,
    RECEIPTS,
    ANALYTICS,
    MORE,
    SETTINGS,
    CUSTOMERS,
    PAYMENT,
    EXPENSES
}

enum class ReceiptType(val label: String) {
    SALE("Sale"),
    PURCHASE("Purchase")
}

data class ReceiptRecord(
    val id: Long,
    val receiptNumber: String,
    val timestamp: Long,
    val type: ReceiptType,
    val partyName: String,
    val partyPhone: String = "",
    val partyCnic: String = "",
    val brand: String = "",
    val modelName: String = "",
    val fullModel: String,
    val imei: String,
    val imei2: String = "",
    val color: String = "Black",
    val storage: String = "256GB",
    val ram: String = "8GB",
    val condition: String = "Used",
    val bodyCondition: String = "Excellent",
    val screenCondition: String = "Excellent (Clean, No Scratches)",
    val batteryHealth: String = "100%",
    val ptaStatus: String = "PTA Approved",
    val boxStatus: String = "Box Pack",
    val quantity: Int = 1,
    val unitPrice: Long,
    val totalAmount: Long,
    val amountPaid: Long,
    val remainingBalance: Long,
    val paymentMethod: String = "Cash",
    val paymentStatus: String = "Paid", // "Paid", "Partial", "Unpaid"
    val accessories: List<String> = emptyList(),
    val notes: String = "",
    val sourceRecordId: Long = id
) {
    val totalAmountFormatted: String get() = java.text.DecimalFormat("#,###").format(totalAmount)
    val unitPriceFormatted: String get() = java.text.DecimalFormat("#,###").format(unitPrice)
    val amountPaidFormatted: String get() = java.text.DecimalFormat("#,###").format(amountPaid)
    val remainingBalanceFormatted: String get() = java.text.DecimalFormat("#,###").format(remainingBalance)
    val formattedDateTime: String
        get() = java.text.SimpleDateFormat("dd MMM yyyy · hh:mm a", java.util.Locale.US)
            .format(java.util.Date(timestamp))
    val formattedDateShort: String
        get() = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.US)
            .format(java.util.Date(timestamp))
}

data class ExpenseRecord(
    val id: Long,
    val timestamp: Long = id,
    val category: String,
    val amount: Long,
    val note: String = ""
)

data class PaymentRecord(
    val id: Long,
    val timestamp: Long = id,
    val type: String, // "Received" or "Paid"
    val person: String,
    val amount: Long,
    val method: String = "Cash",
    val note: String = ""
)

data class PersonPaymentTransaction(
    val id: Long,
    val timestamp: Long = id,
    val type: String, // "GIVEN" or "RECEIVED_BACK"
    val amount: Long,
    val note: String = ""
) {
    val formattedDate: String
        get() = java.text.SimpleDateFormat("dd MMM yyyy · hh:mm a", java.util.Locale.US)
            .format(java.util.Date(timestamp))
}

data class PersonPaymentRecord(
    val id: Long,
    val name: String,
    val fatherName: String = "",
    val whatsappNumber: String = "",
    val notes: String = "",
    val amountToReceive: Long = 0L, // How many rupees he will give me
    val amountGiven: Long = 0L,     // How many rupees I gave him
    val maxCreditLimit: Long = 0L,
    val amountICanGive: Long = 0L,
    val amountReceivedBack: Long = 0L,
    val transactions: List<PersonPaymentTransaction> = emptyList(),
    val updatedAt: Long = id
) {
    val outstandingAmount: Long
        get() = if (amountToReceive > 0L) {
            (amountToReceive - amountReceivedBack).coerceAtLeast(0L)
        } else {
            (amountGiven - amountReceivedBack).coerceAtLeast(0L)
        }
}

data class AppSettings(
    val currency: String = "PKR",
    val themeMode: String = "Light", // "Light", "Dark", "System"
    val accentColorName: String = "Blue", // "Blue", "Emerald", "Gold", "Purple", "Rose"
    val compactDashboard: Boolean = false,
    val pinLockEnabled: Boolean = false,
    val pinCode: String = "1234",
    val autoLockTimeout: String = "5 min", // "Immediate", "1 min", "5 min", "15 min", "Never"
    val isAppLocked: Boolean = false,
    val defaultInvoiceFormat: String = "Thermal 80mm", // "Thermal 80mm", "Standard A4", "Compact Mobile"
    val showLogoOnReceipt: Boolean = true,
    val showCustomerOnReceipt: Boolean = true,
    val receiptFooterNote: String = "Computer generated receipt · Valid with shop stamp",
    val autoBackupEnabled: Boolean = true,
    val lastBackupTimestamp: Long? = null,
    val defaultDashboardScreen: String = "Home",
    val dateFormatPattern: String = "dd MMM yyyy",
    val numberFormatStyle: String = "Compact", // "Compact" or "Full"
    val defaultCountryCode: String = "+92",
    val hapticFeedbackEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val githubRepoUrl: String = "",
    val themeScheduleEnabled: Boolean = false,
    val darkScheduleHour: Int = 18,
    val darkScheduleMinute: Int = 0,
    val lightScheduleHour: Int = 6,
    val lightScheduleMinute: Int = 0,
    val logoScale: Float = 1f,
    val logoOffsetX: Float = 0f,
    val logoOffsetY: Float = 0f,
    val logoFitToContainer: Boolean = false
)

data class CustomerRecord(
    val id: Long,
    val name: String,
    val phone: String = "",
    val cnic: String = "",
    val address: String = "",
    val toReceive: Long = 0L,
    val toPay: Long = 0L
)

data class StockItem(
    val id: Long,
    val model: String,
    val brand: String = "",
    val modelName: String = "",
    val imei: String,
    val imei2: String = "",
    val sub: String,
    val price: Long,
    val sim: String,
    val box: String = "Box Pack",
    val storage: String = "256GB",
    val ram: String = "8GB",
    val color: String = "Black",
    val bodyCondition: String = "Excellent",
    val screenCondition: String = "Excellent (Clean, No Scratches)",
    val batteryHealth: String = "100%",
    val accessories: List<String> = emptyList(),
    val warrantyTerms: List<String> = emptyList(),
    val warrantyNote: String = "",
    val purchaseRemarks: String = "",
    val sellerName: String = "",
    val sellerPhone: String = "",
    val sellerWa: String = "",
    val sellerCnic: String = "",
    val sellerFather: String = "",
    val sellerAddress: String = "",
    val sellerRemarks: String = "",
    val cnicFrontUri: String? = null,
    val cnicBackUri: String? = null,
    val phonePhotoUris: List<String> = emptyList(),
    val ramVerified: Boolean = false,
    val boxVerified: Boolean = false,
    val bodyVerified: Boolean = false,
    val batteryVerified: Boolean = false,
    val screenVerified: Boolean = false,
    val timestamp: Long = id,
    val paymentMethod: String = "Cash",
    val amountPaid: Long = price,
    val remainingBalance: Long = 0L
) {
    val specsSummary: String get() = sub
    val priceFormatted: String get() = java.text.DecimalFormat("#,###").format(price)
    val simStatus: String get() = sim
    val statusColorHex: Long get() = when {
        sim.contains("PTA", ignoreCase = true) && !sim.contains("Non", ignoreCase = true) -> 0xFF2EB872
        sim.contains("JV", ignoreCase = true) -> 0xFFFFA000
        else -> 0xFFE53935
    }
}

data class SoldMobileItem(
    val id: Long,
    val originalStockId: Long = 0L,
    val model: String,
    val brand: String = "",
    val modelName: String = "",
    val imei: String,
    val imei2: String = "",
    val sub: String = "",
    val sim: String = "PTA Approved",
    val box: String = "Box Pack",
    val storage: String = "256GB",
    val ram: String = "8GB",
    val color: String = "Black",
    val bodyCondition: String = "Excellent",
    val screenCondition: String = "Excellent (Clean, No Scratches)",
    val batteryHealth: String = "100%",
    val accessories: List<String> = emptyList(),
    val saleNote: String = "",
    val purchasePrice: Long = 0L,
    val salePrice: Long,
    val profit: Long,
    val paymentMethod: String = "Cash",
    val amountPaid: Long = salePrice,
    val remainingBalance: Long = 0L,
    val customerName: String,
    val customerPhone: String = "",
    val customerCnic: String = "",
    val customerAddress: String = "",
    val sellerName: String = "",
    val sellerFather: String = "",
    val sellerPhone: String = "",
    val sellerWa: String = "",
    val sellerCnic: String = "",
    val sellerAddress: String = "",
    val phonePhotoUris: List<String> = emptyList(),
    val saleDateFormatted: String = "",
    val timestamp: Long = id
) {
    val specsSummary: String get() = sub
    val salePriceFormatted: String get() = java.text.DecimalFormat("#,###").format(salePrice)
    val purchasePriceFormatted: String get() = java.text.DecimalFormat("#,###").format(purchasePrice)
    val statusColorHex: Long get() = when {
        sim.contains("PTA", ignoreCase = true) && !sim.contains("Non", ignoreCase = true) -> 0xFF2EB872
        sim.contains("JV", ignoreCase = true) -> 0xFFFFA000
        else -> 0xFFE53935
    }
}

data class ShopProfile(
    val name: String = "Sohail Mobile Zone",
    val tag: String = "Box Pack & Used Mobile Seller",
    val contactPhone: String = "+92 300 0000000",
    val ownerWhatsapp: String = "",
    val address: String = "Main Mobile Market",
    val currency: String = "PKR"
) {
    val tagline: String get() = tag
}

data class BuyFormState(
    val seller: String = "",
    val phone: String = "",
    val wa: String = "",
    val isWaSameAsPhone: Boolean = false,
    val cnic: String = "",
    val father: String = "",
    val addr: String = "",
    val srem: String = "",
    val brand: String = "",
    val model: String = "",
    val imei1: String = "",
    val imei2: String = "",
    val sim: String = "PTA Approved",
    val box: String = "Box Pack",
    val storage: String = "256GB",
    val ram: String = "8GB",
    val color: String = "Black",
    val body: String = "Excellent",
    val screen: String = "Excellent (Clean, No Scratches)",
    val battery: String = "100%",
    val price: String = "",
    val wnote: String = "",
    val prem: String = "",
    val newterm: String = "",
    val searchQuery: String = "",
    // CNIC Photo URIs (actual photo data)
    val cnicFrontUri: String? = null,
    val cnicBackUri: String? = null,
    // Unified Phone Photos (actual photo data)
    val phonePhotoUris: List<String> = emptyList(),
    // Physical check verification checkboxes
    val ramVerified: Boolean = false,
    val boxVerified: Boolean = false,
    val bodyVerified: Boolean = false,
    val batteryVerified: Boolean = false,
    val screenVerified: Boolean = false,
    // Dynamic custom options added by user during session
    val customBrands: List<String> = emptyList(),
    val customModels: Map<String, List<String>> = emptyMap(),
    val customSimStatuses: List<String> = emptyList(),
    val customPackaging: List<String> = emptyList(),
    val customStorages: List<String> = emptyList(),
    val customRams: List<String> = emptyList(),
    val customColors: List<String> = emptyList(),
    val customBodyConditions: List<String> = emptyList(),
    val customScreenConditions: List<String> = emptyList(),
    val customBatteryHealths: List<String> = emptyList(),
    val accessories: Map<String, Boolean> = mapOf(
        "Charger" to true,
        "Original Box" to true,
        "Data Cable" to false,
        "Handsfree" to false,
        "SIM Ejector" to false,
        "Case Cover" to false,
        "Warranty Card" to false
    ),
    val customTerms: List<String> = emptyList(),
    val checkedCustomTerms: Set<String> = emptySet(),
    val customTermsEnabled: Boolean = true,
    val isAddingCustomTerm: Boolean = false,
    val hasAttemptedSubmit: Boolean = false,
    val isSubmitting: Boolean = false,
    val toastMessage: String = ""
)

object PhoneCatalog {
    val BRAND_MODELS: Map<String, List<String>> = mapOf(
        "Apple" to listOf(
            "iPhone 16 Pro Max", "iPhone 16 Pro", "iPhone 16",
            "iPhone 15 Pro Max", "iPhone 15", "iPhone 14",
            "iPhone 13", "iPhone 12", "iPhone 11"
        ),
        "Samsung" to listOf(
            "Galaxy S24 Ultra", "Galaxy S24", "Galaxy S23 Ultra",
            "Galaxy A55", "Galaxy A35", "Galaxy Z Fold 5", "Galaxy Z Flip 5"
        ),
        "Xiaomi" to listOf(
            "Redmi Note 13 Pro", "Poco X6 Pro", "Xiaomi 14", "Redmi 13C"
        ),
        "Oppo" to listOf(
            "Reno 11", "Reno 10", "A78", "Find X7"
        ),
        "Vivo" to listOf(
            "V30", "V29", "Y36", "X100"
        ),
        "Infinix" to listOf(
            "Note 40", "Hot 40", "Zero 30"
        ),
        "Tecno" to listOf(
            "Camon 30", "Spark 20", "Phantom V Fold"
        ),
        "Realme" to listOf(
            "12 Pro", "C67", "GT 5"
        ),
        "Google" to listOf(
            "Pixel 8 Pro", "Pixel 8", "Pixel 7"
        ),
        "Other" to listOf(
            "Other model"
        )
    )

    val BRANDS = BRAND_MODELS.keys.toList()

    val SIM_STATUSES = listOf(
        "PTA Approved", "Non-PTA", "JV", "SIM Locked",
        "CPID", "Punch", "Active", "Non Active", "SIM Working"
    )

    val PACKAGING_OPTIONS = listOf("Box Pack", "With Box", "Box", "No Box")
    val STORAGE_OPTIONS = listOf("32GB", "64GB", "128GB", "256GB", "512GB", "1TB")
    val RAM_OPTIONS = listOf("3GB", "4GB", "6GB", "8GB", "12GB", "16GB")
    val COLOR_OPTIONS = listOf("Black", "White", "Silver", "Gold", "Blue", "Green", "Titanium", "Purple", "Red", "Other")
    val BODY_CONDITIONS = listOf("Excellent", "Good", "Average", "Poor")
    val SCREEN_CONDITIONS = listOf(
        "Excellent (Clean, No Scratches)",
        "Good (Light Scratches)",
        "Fair (Visible Scratches)",
        "Cracked / Replaced"
    )

    val BATTERY_HEALTH_OPTIONS = (100 downTo 1).map { "$it%" }

    val PAYMENT_METHODS_BUY = listOf("Cash", "Bank", "Easypaisa", "JazzCash", "Credit")
    val PAYMENT_METHODS_SELL = listOf("Cash", "Bank", "Easypaisa", "JazzCash", "Credit")
    val PAYMENT_TYPES = listOf("Received", "Paid")
    val EXPENSE_CATEGORIES = listOf("Rent", "Salary", "Bills", "Food", "Other")

    val ALL_ACCESSORIES = listOf(
        "Charger", "Data Cable", "Handsfree", "Original Box",
        "SIM Ejector", "Case Cover", "Warranty Card"
    )

    val FILTER_OPTIONS = listOf(
        "All", "PTA", "Non-PTA", "JV", "SIM Locked",
        "CPID", "Punch", "Active", "Non Active", "SIM Working"
    )
}
