package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.settings.*
import org.flexstore.infra.spring.adapter.rest.json.JsonAbandonedCartDelay
import org.flexstore.infra.spring.adapter.rest.json.JsonFreeShippingThreshold
import org.flexstore.infra.spring.adapter.rest.json.JsonPaymentDelay
import org.flexstore.infra.spring.adapter.rest.json.JsonShopSettings
import org.springframework.web.bind.annotation.*
import org.ucop.domain.entity.Actor as DomainActor

// The settings of the shop, for the administrators (ADMIN role, see SecurityConfig, checked again by the use
// cases)
@RestController
@RequestMapping("/api/admin/settings")
class ShopSettingsController(
    private val shopSettingsAdministrationService: ShopSettingsAdministrationService
) {

    @GetMapping
    fun getSettings(@Actor reader: DomainActor): JsonShopSettings {
        return JsonShopSettings(shopSettingsAdministrationService.getSettings(reader))
    }

    @PostMapping("/order-confirmation-email/enable")
    fun enableOrderConfirmationEmail(@Actor editor: DomainActor): JsonShopSettings {
        return JsonShopSettings(shopSettingsAdministrationService.enableOrderConfirmationEmail(editor))
    }

    @PostMapping("/order-confirmation-email/disable")
    fun disableOrderConfirmationEmail(@Actor editor: DomainActor): JsonShopSettings {
        return JsonShopSettings(shopSettingsAdministrationService.disableOrderConfirmationEmail(editor))
    }

    @PostMapping("/abandoned-cart-reminder/enable")
    fun enableAbandonedCartReminder(@Actor editor: DomainActor): JsonShopSettings {
        return JsonShopSettings(shopSettingsAdministrationService.enableAbandonedCartReminder(editor))
    }

    @PostMapping("/abandoned-cart-reminder/disable")
    fun disableAbandonedCartReminder(@Actor editor: DomainActor): JsonShopSettings {
        return JsonShopSettings(shopSettingsAdministrationService.disableAbandonedCartReminder(editor))
    }

    @PutMapping("/abandoned-cart-delay")
    fun changeAbandonedCartDelay(
        @Actor editor: DomainActor,
        @RequestBody abandonedCartDelay: JsonAbandonedCartDelay
    ): JsonShopSettings {
        val administration = shopSettingsAdministrationService
        val delay = abandonedCartDelay.toAbandonedCartDelay()
        val changedSettings = administration.changeAbandonedCartDelay(editor, delay)
        return JsonShopSettings(changedSettings)
    }

    @PutMapping("/payment-delay")
    fun changePaymentDelay(
        @Actor editor: DomainActor,
        @RequestBody paymentDelay: JsonPaymentDelay
    ): JsonShopSettings {
        val administration = shopSettingsAdministrationService
        val changedSettings = administration.changePaymentDelay(editor, paymentDelay.toPaymentDelay())
        return JsonShopSettings(changedSettings)
    }

    @PutMapping("/free-shipping-threshold")
    fun changeFreeShippingThreshold(
        @Actor editor: DomainActor,
        @RequestBody threshold: JsonFreeShippingThreshold
    ): JsonShopSettings {
        val freeShippingThreshold = threshold.toFreeShippingThreshold()
        val administration = shopSettingsAdministrationService
        val changedSettings = administration.changeFreeShippingThreshold(editor, freeShippingThreshold)
        return JsonShopSettings(changedSettings)
    }
}
