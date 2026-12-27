package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.product.model.ProductId
import org.flexstore.domain.sharedkernel.Identity
import org.flexstore.domain.wishlist.usecase.WishlistUseCases
import org.flexstore.infra.spring.adapter.mapping.languageAcceptedIn
import org.flexstore.infra.spring.adapter.mapping.toJsonProducts
import org.flexstore.infra.spring.adapter.rest.json.JsonProduct
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.ucop.domain.entity.Actor as DomainActor

// The wishlist of a signed-in customer: the products they saved, to buy them back later
@RestController
@RequestMapping("/api/wishlist")
class WishlistController(
    private val wishlistUseCases: WishlistUseCases
) {

    @GetMapping
    fun getWishlist(
        @Actor customer: DomainActor,
        @RequestHeader(HttpHeaders.ACCEPT_LANGUAGE, defaultValue = "en") acceptLanguage: String
    ): List<JsonProduct> {
        val wishlist = wishlistUseCases.getWishlist(customer)
        return wishlist.asList().toJsonProducts(languageAcceptedIn(acceptLanguage))
    }

    @PutMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun saveProduct(@Actor customer: DomainActor, @PathVariable productId: String) {
        wishlistUseCases.add(customer, ProductId(Identity(productId)))
    }

    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun removeProduct(@Actor customer: DomainActor, @PathVariable productId: String) {
        wishlistUseCases.remove(customer, ProductId(Identity(productId)))
    }
}
