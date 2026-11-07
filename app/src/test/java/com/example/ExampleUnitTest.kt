package com.example

import com.example.ui.AppViewModel
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testFormatCompactPrice() {
    assertEquals("0", AppViewModel.formatCompactPrice(0L))
    assertEquals("150k", AppViewModel.formatCompactPrice(150_000L))
    assertEquals("150.5k", AppViewModel.formatCompactPrice(150_500L))
    assertEquals("1M", AppViewModel.formatCompactPrice(1_000_000L))
    assertEquals("1.5M", AppViewModel.formatCompactPrice(1_500_000L))
    assertEquals("500", AppViewModel.formatCompactPrice(500L))
  }

  @Test
  fun testCnicStrictFormatting() {
    val vm = AppViewModel()
    vm.updateBuyCnic("3520212345671999abc")
    assertEquals("35202-1234567-1", vm.uiState.value.buyForm.cnic)

    vm.updateBuyCnic("3520212")
    assertEquals("35202-12", vm.uiState.value.buyForm.cnic)
  }

  @Test
  fun testWhatsAppSameAsPhoneSync() {
    val vm = AppViewModel()
    vm.updateBuyPhone("03001234567")
    vm.toggleWaSameAsPhone(true)
    assertTrue(vm.uiState.value.buyForm.isWaSameAsPhone)
    assertEquals("03001234567", vm.uiState.value.buyForm.wa)

    // Updating phone while checked updates WhatsApp automatically
    vm.updateBuyPhone("03217654321")
    assertEquals("03217654321", vm.uiState.value.buyForm.wa)

    // Unchecking preserves the WhatsApp number and allows independent editing
    vm.toggleWaSameAsPhone(false)
    assertFalse(vm.uiState.value.buyForm.isWaSameAsPhone)
    assertEquals("03217654321", vm.uiState.value.buyForm.wa)
    vm.updateBuyWa("03339998887")
    assertEquals("03339998887", vm.uiState.value.buyForm.wa)
  }

  @Test
  fun testCustomDropdownAndVerificationPersistence() {
    val vm = AppViewModel()
    vm.addCustomDropdownOption("brand", "OnePlus")
    assertEquals("OnePlus", vm.uiState.value.buyForm.brand)
    assertTrue(vm.uiState.value.buyForm.customBrands.contains("OnePlus"))

    vm.addCustomDropdownOption("model", "OnePlus 13")
    assertEquals("OnePlus 13", vm.uiState.value.buyForm.model)

    vm.toggleRamVerified()
    vm.toggleBoxVerified()
    vm.toggleBatteryVerified()
    vm.toggleScreenVerified()
    assertTrue(vm.uiState.value.buyForm.ramVerified)
    assertTrue(vm.uiState.value.buyForm.boxVerified)
    assertTrue(vm.uiState.value.buyForm.batteryVerified)
    assertTrue(vm.uiState.value.buyForm.screenVerified)

    // Complete required fields and save with Save & Add Another
    vm.updateBuySeller("Ali Khan")
    vm.updateBuyPhone("03001234567")
    vm.updateBuyCnic("3520212345671")
    vm.updateBuyImei1("359876543210123")
    vm.updateBuyPrice("150000")
    vm.setCnicFrontUri("file:///cache/cnic_front.jpg")
    vm.addPhonePhotoUri("file:///cache/phone_1.jpg")
    vm.addPhonePhotoUri("file:///cache/phone_2.jpg")

    vm.savePurchase(andViewStock = false)
    assertEquals(1, vm.uiState.value.stockItems.size)
    val saved = vm.uiState.value.stockItems.first()
    assertEquals("OnePlus OnePlus 13", saved.model)
    assertEquals(150000L, saved.price)
    assertTrue(saved.ramVerified)
    assertEquals(2, saved.phonePhotoUris.size)
    // Custom brand remains available for future purchases
    assertTrue(vm.uiState.value.buyForm.customBrands.contains("OnePlus"))
    // Form is cleared for next purchase
    assertEquals("", vm.uiState.value.buyForm.seller)
  }

  @Test
  fun testBuyMandatoryFieldsValidation() {
    val vm = AppViewModel()
    vm.navigateTo(com.example.model.AppScreen.BUY)

    // Attempt to save immediately without filling mandatory fields
    vm.savePurchase(andViewStock = true)
    assertEquals(0, vm.uiState.value.stockItems.size)
    assertEquals(com.example.model.AppScreen.BUY, vm.uiState.value.currentScreen)
    assertTrue(vm.uiState.value.buyForm.hasAttemptedSubmit)
    assertEquals(7, vm.getMissingRequiredFields().size)

    // Fill only partial mandatory fields -> still should not save
    vm.updateBuySeller("Hassan")
    vm.updateBuyCnic("3520212345671")
    vm.updateBuyPhone("03001234567")
    vm.savePurchase(andViewStock = true)
    assertEquals(0, vm.uiState.value.stockItems.size)
    assertEquals(com.example.model.AppScreen.BUY, vm.uiState.value.currentScreen)

    // Fill remaining mandatory fields but with < 4 digit IMEI 1 -> still should not save
    vm.updateBuyBrand("Apple")
    vm.updateBuyModel("iPhone 16 Pro Max")
    vm.updateBuyImei1("123")
    vm.updateBuyPrice("280000")
    vm.savePurchase(andViewStock = true)
    assertEquals(0, vm.uiState.value.stockItems.size)

    // Valid IMEI 1 (4-15 digits, capped at 15) and invalid non-empty IMEI 2 (< 4 digits) -> still should not save
    vm.updateBuyImei1("351234567890123999abc")
    assertEquals("351234567890123", vm.uiState.value.buyForm.imei1)
    vm.updateBuyImei2("99")
    vm.savePurchase(andViewStock = true)
    assertEquals(0, vm.uiState.value.stockItems.size)

    // Clear optional IMEI 2 -> saves and navigates to STOCK
    vm.updateBuyImei2("")
    vm.savePurchase(andViewStock = true)
    assertEquals(1, vm.uiState.value.stockItems.size)
    assertEquals(com.example.model.AppScreen.STOCK, vm.uiState.value.currentScreen)
  }
}
