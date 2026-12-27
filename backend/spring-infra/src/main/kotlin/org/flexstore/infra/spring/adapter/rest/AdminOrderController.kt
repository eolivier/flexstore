package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.sharedkernel.Identity
import org.flexstore.domain.invoice.OrderRefundService
import org.flexstore.domain.order.*
import org.flexstore.domain.order.model.*
import org.flexstore.domain.order.service.*
import org.flexstore.domain.order.usecase.*
import org.flexstore.infra.spring.adapter.rest.json.JsonAdminOrder
import org.flexstore.infra.spring.adapter.rest.json.JsonOrderRefund
import org.flexstore.infra.spring.adapter.rest.json.JsonOrderStatusAdvance
import org.flexstore.infra.spring.adapter.rest.json.JsonOrderTrackingCorrection
import org.springframework.transaction.annotation.Transactional
import org.flexstore.domain.sharedkernel.PageNumber
import org.flexstore.domain.sharedkernel.PageRequest
import org.flexstore.domain.sharedkernel.PageSize
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.ucop.domain.entity.Actor as DomainActor

// The orders of all the customers, with the customer of each one, for the administrators (ADMIN role, see
// SecurityConfig)
@RestController
@RequestMapping("/api/admin/orders")
class AdminOrderController(
    private val orderAdministrationService: OrderAdministrationService,
    private val orderRefundService: OrderRefundService
) {

    @GetMapping
    fun getAllOrders(
        @Actor reader: DomainActor,
        @RequestParam(defaultValue = "${PageNumber.FIRST}") page: Int,
        @RequestParam(defaultValue = "${PageSize.DEFAULT}") size: Int
    ): ResponseEntity<List<JsonAdminOrder>> {
        val pageRequest = PageRequest.of(page, size)
        val orders = orderAdministrationService.getAllOrders(reader, pageRequest)
        return pagedBody(orders.content.asList().map { JsonAdminOrder(it) }, orders.total)
    }

    @GetMapping("/{orderId}")
    fun getOrder(@Actor reader: DomainActor, @PathVariable orderId: String): JsonAdminOrder {
        return JsonAdminOrder(orderAdministrationService.getOrder(reader, OrderId(Identity(orderId))))
    }

    @PostMapping("/{orderId}/status/advance")
    fun advanceStatus(
        @Actor editor: DomainActor,
        @PathVariable orderId: String,
        @RequestBody statusAdvance: JsonOrderStatusAdvance
    ): JsonAdminOrder {
        val orderStatusAdvance = statusAdvance.toOrderStatusAdvance(editor, OrderId(Identity(orderId)))
        val advancedOrder = orderAdministrationService.advance(orderStatusAdvance)
        return JsonAdminOrder(advancedOrder)
    }

    @PutMapping("/{orderId}/tracking")
    fun correctTracking(
        @Actor editor: DomainActor,
        @PathVariable orderId: String,
        @RequestBody trackingCorrection: JsonOrderTrackingCorrection
    ): JsonAdminOrder {
        val correction = trackingCorrection.toOrderTrackingCorrection(editor, OrderId(Identity(orderId)))
        val correctedOrder = orderAdministrationService.correctTracking(correction)
        return JsonAdminOrder(correctedOrder)
    }

    @PostMapping("/{orderId}/refund")
    // The refund, the status, the stock and the credit note are stored together, or not at all (the business
    // exceptions are checked exceptions, on which Spring would commit by default)
    @Transactional(rollbackFor = [Exception::class])
    fun refund(
        @Actor editor: DomainActor,
        @PathVariable orderId: String,
        @RequestBody orderRefund: JsonOrderRefund
    ): JsonAdminOrder {
        val refund = orderRefund.toOrderRefund(editor, OrderId(Identity(orderId)))
        val refundedOrder = orderRefundService.refund(refund)
        return JsonAdminOrder(refundedOrder)
    }
}
