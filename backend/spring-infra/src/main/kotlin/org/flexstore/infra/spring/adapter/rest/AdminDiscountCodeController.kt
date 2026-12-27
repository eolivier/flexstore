package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.discount.PromoCode
import org.flexstore.domain.discount.usecase.DiscountCodeUseCases
import org.flexstore.infra.spring.adapter.rest.json.JsonDiscountCode
import org.flexstore.infra.spring.adapter.rest.json.JsonNewDiscountCode
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.ucop.domain.entity.Actor as DomainActor

// The discount codes, given and deleted by the administrators (ADMIN role, see SecurityConfig, checked again by
// the use cases)
@RestController
@RequestMapping("/api/admin/discount-codes")
class AdminDiscountCodeController(
    private val discountCodeUseCases: DiscountCodeUseCases
) {

    @GetMapping
    fun getDiscountCodes(@Actor reader: DomainActor): List<JsonDiscountCode> {
        return discountCodeUseCases.getAll(reader).asList().map { JsonDiscountCode(it) }
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createDiscountCode(
        @Actor creator: DomainActor,
        @RequestBody newDiscountCode: JsonNewDiscountCode
    ): JsonDiscountCode {
        val discountCode = newDiscountCode.toDiscountCode()
        discountCodeUseCases.create(creator, discountCode)
        return JsonDiscountCode(discountCode)
    }

    @DeleteMapping("/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteDiscountCode(@Actor editor: DomainActor, @PathVariable code: String) {
        discountCodeUseCases.delete(editor, PromoCode.from(code))
    }
}
