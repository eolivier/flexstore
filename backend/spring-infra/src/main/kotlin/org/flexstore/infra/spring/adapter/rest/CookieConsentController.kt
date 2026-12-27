package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.cookie.usecase.CookieConsentUseCases
import org.flexstore.infra.spring.adapter.rest.json.JsonCookieChoice
import org.flexstore.infra.spring.adapter.rest.json.JsonCookieConsent
import org.springframework.web.bind.annotation.*
import org.ucop.domain.entity.Actor as DomainActor

// The cookie consent of the signed-in customer, kept for 6 months (the visitors keep theirs in their browser)
@RestController
class CookieConsentController(
    private val cookieConsentUseCases: CookieConsentUseCases
) {

    @GetMapping("/api/cookie-consent")
    fun getCookieConsent(@Actor customer: DomainActor): JsonCookieConsent =
        JsonCookieConsent.of(cookieConsentUseCases.consentOf(customer))

    @PutMapping("/api/cookie-consent")
    fun recordCookieConsent(
        @Actor customer: DomainActor,
        @RequestBody cookieChoice: JsonCookieChoice
    ): JsonCookieConsent {
        return JsonCookieConsent.of(cookieConsentUseCases.record(customer, cookieChoice.choice))
    }
}
