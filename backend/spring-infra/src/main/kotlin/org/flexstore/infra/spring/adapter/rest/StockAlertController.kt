package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.product.model.ProductId
import org.flexstore.domain.sharedkernel.Identity
import org.flexstore.domain.stock.*
import org.flexstore.domain.stock.usecase.StockAlertUseCases
import org.flexstore.infra.spring.adapter.rest.json.JsonAlertThreshold
import org.flexstore.infra.spring.adapter.rest.json.JsonLowStock
import org.flexstore.infra.spring.adapter.rest.json.JsonStockAlert
import org.springframework.web.bind.annotation.*
import org.ucop.domain.entity.Actor as DomainActor

// The alerts on the stocks, for the administrators (ADMIN role, see SecurityConfig, checked again by the use
// cases): the threshold of each product, and the stocks that reached it
@RestController
class StockAlertController(
    private val stockAlertUseCases: StockAlertUseCases
) {

    @GetMapping("/api/admin/stocks/low")
    fun getLowStocks(@Actor reader: DomainActor): List<JsonLowStock> {
        return stockAlertUseCases.lowStocks(reader).asList().map { JsonLowStock.of(it) }
    }

    @GetMapping("/api/admin/stocks/{productId}/alert")
    fun getStockAlert(@Actor reader: DomainActor, @PathVariable productId: String): JsonStockAlert {
        return JsonStockAlert.of(stockAlertUseCases.alertOf(reader, ProductId(Identity(productId))))
    }

    @PutMapping("/api/admin/stocks/{productId}/alert")
    fun changeStockAlert(
        @Actor editor: DomainActor,
        @PathVariable productId: String,
        @RequestBody alertThreshold: JsonAlertThreshold
    ): JsonStockAlert {
        val stockAlert = StockAlert(ProductId(Identity(productId)), AlertThreshold(alertThreshold.threshold))
        return JsonStockAlert.of(stockAlertUseCases.change(editor, stockAlert))
    }
}
