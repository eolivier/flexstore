package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.order.model.ShippingMethodId
import org.flexstore.domain.order.usecase.ShippingMethodUseCases
import org.flexstore.domain.sharedkernel.Identity
import org.flexstore.infra.spring.adapter.rest.json.JsonNewShippingMethod
import org.flexstore.infra.spring.adapter.rest.json.JsonShippingMethod
import org.flexstore.infra.spring.adapter.rest.json.JsonShippingMethodChange
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.ucop.domain.entity.Actor as DomainActor

// The shipping methods, managed by the administrators (ADMIN role, see the security configuration, checked again by
// the use cases)
@RestController
@RequestMapping("/api/admin/shipping-methods")
class AdminShippingMethodController(
    private val shippingMethodUseCases: ShippingMethodUseCases
) {

    @GetMapping
    fun getShippingMethods(@Actor reader: DomainActor): List<JsonShippingMethod> {
        return shippingMethodUseCases.getAll(reader).asList().map { JsonShippingMethod(it) }
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createShippingMethod(
        @Actor creator: DomainActor,
        @RequestBody newShippingMethod: JsonNewShippingMethod
    ): JsonShippingMethod {
        val shippingMethod = newShippingMethod.toShippingMethod()
        shippingMethodUseCases.create(creator, shippingMethod)
        return JsonShippingMethod(shippingMethod)
    }

    @PutMapping("/{id}")
    fun updateShippingMethod(
        @Actor editor: DomainActor,
        @PathVariable id: String,
        @RequestBody shippingMethodChange: JsonShippingMethodChange
    ): JsonShippingMethod {
        val shippingMethod = shippingMethodChange.toShippingMethod(ShippingMethodId(Identity(id)))
        shippingMethodUseCases.update(editor, shippingMethod)
        return JsonShippingMethod(shippingMethod)
    }
}
