package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.sharedkernel.Identity
import org.flexstore.domain.cart.*
import org.flexstore.domain.order.*
import org.flexstore.domain.order.model.*
import org.flexstore.domain.order.service.*
import org.flexstore.domain.order.usecase.*
import org.flexstore.domain.user.model.*
import org.flexstore.infra.spring.adapter.rest.json.JsonOrder
import org.flexstore.domain.discount.PromoCode
import org.flexstore.infra.spring.adapter.rest.json.JsonDiscountPreview
import org.flexstore.infra.spring.adapter.rest.json.JsonOrderAddresses
import org.flexstore.infra.spring.adapter.rest.json.JsonShippingOptions
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.transaction.annotation.Transactional
import org.flexstore.domain.sharedkernel.PageNumber
import org.flexstore.domain.sharedkernel.PageRequest
import org.flexstore.domain.sharedkernel.PageSize
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.ucop.domain.entity.Actor as DomainActor

// The orders of the signed-in customer (the token gives the customer)
@RestController
@RequestMapping("/api/orders")
class OrderController(
    private val orderUseCases: OrderUseCases,
    private val orderCheckoutService: OrderCheckoutService,
    private val shippingMethodUseCases: ShippingMethodUseCases
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    // The order is stored and its units reserved together, or not at all. The business exceptions (an order
    // refused because another one took the units meanwhile) are checked exceptions: Spring would commit on them
    // by default
    @Transactional(rollbackFor = [Exception::class])
    fun placeOrder(
        @AuthenticationPrincipal jwt: Jwt,
        @Actor actor: DomainActor,
        @RequestBody addresses: JsonOrderAddresses
    ): JsonOrder {
        val shippingMethod = shippingMethodUseCases.getEnabled(actor, addresses.toShippingMethodId())
        val delivery = addresses.toOrderDelivery(shippingMethod)
        val checkout = Checkout(CartOwner.Customer(customer(jwt)), delivery, addresses.toTermsOfSaleAcceptance())
        val discountCode = addresses.toEnteredDiscountCode()
        val placedOrder = orderCheckoutService.placeOrder(actor, checkout, discountCode)
        return JsonOrder(placedOrder, orderUseCases.paymentDelay(actor))
    }

    @GetMapping("/shipping-options")
    fun getShippingOptions(@Actor customer: DomainActor): JsonShippingOptions {
        val shippingOptions = orderUseCases.shippingOptionsFor(customer)
        return JsonShippingOptions(shippingOptions)
    }

    @GetMapping("/discount-preview")
    fun previewDiscount(@Actor customer: DomainActor, @RequestParam code: String): JsonDiscountPreview {
        val discountPreview = orderCheckoutService.previewDiscount(customer, PromoCode.from(code))
        return JsonDiscountPreview(discountPreview)
    }

    @GetMapping
    fun getOrders(
        @Actor customer: DomainActor,
        @RequestParam(defaultValue = "${PageNumber.FIRST}") page: Int,
        @RequestParam(defaultValue = "${PageSize.DEFAULT}") size: Int
    ): ResponseEntity<List<JsonOrder>> {
        val paymentDelay = orderUseCases.paymentDelay(customer)
        val orders = orderUseCases.getOrders(customer, PageRequest.of(page, size))
        return pagedBody(orders.content.asList().map { JsonOrder(it, paymentDelay) }, orders.total)
    }

    @GetMapping("/{id}")
    fun getOrder(@Actor customer: DomainActor, @PathVariable id: String): JsonOrder {
        val order = orderUseCases.getOrder(customer, OrderId(Identity(id)))
        return JsonOrder(order, orderUseCases.paymentDelay(customer))
    }

    private fun customer(jwt: Jwt) = UserId.ValidUserId(jwt.subject)
}
