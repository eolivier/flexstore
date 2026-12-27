package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.loyalty.usecase.LoyaltyUseCases
import org.flexstore.infra.spring.adapter.rest.json.JsonLoyaltyStatement
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.ucop.domain.entity.Actor as DomainActor

// The loyalty programme of a signed-in customer: a line of points for each of their paid orders
@RestController
@RequestMapping("/api/loyalty")
class LoyaltyController(
    private val loyaltyUseCases: LoyaltyUseCases
) {

    @GetMapping
    fun getPoints(@Actor customer: DomainActor): JsonLoyaltyStatement {
        return JsonLoyaltyStatement.of(loyaltyUseCases.getStatement(customer))
    }
}
