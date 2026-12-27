package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.actor.ActorResolutionService
import org.flexstore.domain.seller.SellerSetupService
import org.flexstore.domain.seller.usecase.SellerUseCases
import org.flexstore.infra.spring.adapter.rest.json.JsonSeller
import org.flexstore.infra.spring.adapter.rest.json.JsonSocialNetworks
import org.springframework.web.bind.annotation.*
import org.ucop.domain.entity.Actor as DomainActor

// The accounts of the shop on the social networks, read by everyone (its footer shows them)
@RestController
@RequestMapping("/api/social-networks")
class SocialNetworksController(
    private val sellerUseCases: SellerUseCases,
    private val actorResolutionService: ActorResolutionService
) {

    @GetMapping
    fun getSocialNetworks() = JsonSocialNetworks(sellerUseCases.socialNetworks(actorResolutionService.visitor()))
}

// The seller written on the invoices, for the administrators (ADMIN role, see SecurityConfig, checked again by
// the use cases)
@RestController
@RequestMapping("/api/admin/seller")
class SellerController(
    private val sellerUseCases: SellerUseCases,
    private val sellerSetupService: SellerSetupService,
    private val actorResolutionService: ActorResolutionService
) {

    @PutMapping("/setup")
    fun completeSetup(@Actor editor: DomainActor, @RequestBody seller: JsonSeller): JsonSeller {
        val completedSeller = sellerSetupService.complete(editor, seller.toSellerDetail())
        return JsonSeller(completedSeller)
    }

    @GetMapping
    fun getSeller(@Actor reader: DomainActor): JsonSeller {
        return JsonSeller(sellerUseCases.currentSeller(reader))
    }

    @PutMapping
    fun updateSeller(@Actor editor: DomainActor, @RequestBody seller: JsonSeller): JsonSeller {
        val updatedSeller = sellerUseCases.update(editor, seller.toSellerDetail())
        return JsonSeller(updatedSeller)
    }
}
