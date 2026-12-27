package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.sales.DayCount
import org.flexstore.domain.sales.SalesDashboardReading
import org.flexstore.domain.sales.SalesQuestion
import org.flexstore.domain.sales.usecase.ReadSalesDashboardUseCase
import org.flexstore.domain.sharedkernel.InstantProvider
import org.flexstore.infra.spring.adapter.rest.json.JsonSalesDashboard
import org.springframework.web.bind.annotation.*
import org.ucop.domain.entity.Actor as DomainActor

// The sales of the shop, for the administrators (ADMIN role, see SecurityConfig)
@RestController
@RequestMapping("/api/admin/sales-dashboard")
class AdminSalesController(
    private val readSalesDashboardUseCase: ReadSalesDashboardUseCase
) {

    @GetMapping
    fun getSalesDashboard(
        @Actor reader: DomainActor,
        @RequestParam(defaultValue = "30") days: Int
    ): JsonSalesDashboard {
        val question = SalesQuestion(DayCount(days), InstantProvider.now())
        val salesDashboardReading = SalesDashboardReading(reader, question)
        return JsonSalesDashboard(readSalesDashboardUseCase.unfold(salesDashboardReading))
    }
}
