package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.product.model.ProductId
import org.flexstore.domain.restock.usecase.RestockUseCases
import org.flexstore.domain.sharedkernel.Identity
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.ucop.domain.entity.Actor as DomainActor

// The products a signed-in customer waits for: they are notified by email as soon as one is back in stock
@RestController
@RequestMapping("/api/restock-subscriptions")
class RestockSubscriptionController(
    private val restockUseCases: RestockUseCases
) {

    @GetMapping
    fun getSubscribedProductIds(@Actor customer: DomainActor): List<String> {
        val restockSubscriptions = restockUseCases.getSubscriptions(customer)
        return restockSubscriptions.asList().map { it.productId.id.value }
    }

    @PutMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun subscribe(@Actor customer: DomainActor, @PathVariable productId: String) {
        restockUseCases.subscribe(customer, ProductId(Identity(productId)))
    }

    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun unsubscribe(@Actor customer: DomainActor, @PathVariable productId: String) {
        restockUseCases.unsubscribe(customer, ProductId(Identity(productId)))
    }
}
