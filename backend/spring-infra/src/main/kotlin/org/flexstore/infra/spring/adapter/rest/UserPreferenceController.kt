package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.preference.UserPreference
import org.flexstore.domain.preference.UserPreferences
import org.flexstore.domain.preference.usecase.UserPreferenceUseCases
import org.flexstore.infra.spring.adapter.rest.json.JsonColorModeChoice
import org.flexstore.infra.spring.adapter.rest.json.JsonColorModePreference
import org.flexstore.infra.spring.adapter.rest.json.JsonGuidedTourChoice
import org.flexstore.infra.spring.adapter.rest.json.JsonGuidedTourPreference
import org.flexstore.infra.spring.adapter.rest.json.JsonLanguageChoice
import org.flexstore.infra.spring.adapter.rest.json.JsonLanguagePreference
import org.springframework.web.bind.annotation.*
import org.ucop.domain.entity.Actor as DomainActor

// The preferences of the signed-in customer, kept in their account (the visitors keep their display mode in
// their browser): display mode, guided tour and preferred language
@RestController
class UserPreferenceController(
    private val userPreferenceUseCases: UserPreferenceUseCases
) {

    @GetMapping("/api/color-mode")
    fun getColorModePreference(@Actor customer: DomainActor): JsonColorModePreference =
        JsonColorModePreference.of(preferencesOf(customer).colorMode)

    @PutMapping("/api/color-mode")
    fun recordColorModePreference(
        @Actor customer: DomainActor,
        @RequestBody colorModeChoice: JsonColorModeChoice
    ): JsonColorModePreference {
        val displayMode = UserPreference.DisplayMode(colorModeChoice.colorMode)
        return JsonColorModePreference.of(record(customer, displayMode).colorMode)
    }

    @GetMapping("/api/guided-tour")
    fun getGuidedTourPreference(@Actor customer: DomainActor): JsonGuidedTourPreference =
        JsonGuidedTourPreference.of(preferencesOf(customer).guidedTour)

    @PutMapping("/api/guided-tour")
    fun recordGuidedTourPreference(
        @Actor customer: DomainActor,
        @RequestBody guidedTourChoice: JsonGuidedTourChoice
    ): JsonGuidedTourPreference {
        val guidedTour = UserPreference.GuidedTour(guidedTourChoice.guidedTour)
        return JsonGuidedTourPreference.of(record(customer, guidedTour).guidedTour)
    }

    @GetMapping("/api/language")
    fun getLanguagePreference(@Actor customer: DomainActor): JsonLanguagePreference =
        JsonLanguagePreference.of(preferencesOf(customer).language)

    @PutMapping("/api/language")
    fun recordLanguagePreference(
        @Actor customer: DomainActor,
        @RequestBody languageChoice: JsonLanguageChoice
    ): JsonLanguagePreference {
        val preferredLanguage = UserPreference.PreferredLanguage(languageChoice.language)
        return JsonLanguagePreference.of(record(customer, preferredLanguage).language)
    }

    private fun preferencesOf(customer: DomainActor): UserPreferences =
        userPreferenceUseCases.preferencesOf(customer)

    private fun record(customer: DomainActor, userPreference: UserPreference): UserPreferences =
        userPreferenceUseCases.record(customer, userPreference)
}
