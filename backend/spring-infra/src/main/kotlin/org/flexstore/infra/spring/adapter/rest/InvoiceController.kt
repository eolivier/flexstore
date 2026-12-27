package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.sharedkernel.Identity
import org.flexstore.domain.invoice.model.InvoicePdf
import org.flexstore.domain.invoice.InvoiceService
import org.flexstore.domain.order.model.OrderId
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import org.ucop.domain.entity.Actor as DomainActor

// The invoices of the paid orders, and the credit notes of the refunded ones, as PDF documents: for their
// customer, or for the administrators (ADMIN role, see SecurityConfig)
@RestController
class InvoiceController(
    private val invoiceService: InvoiceService
) {

    @GetMapping("/api/orders/{id}/invoice", produces = [MediaType.APPLICATION_PDF_VALUE])
    fun getInvoice(@Actor customer: DomainActor, @PathVariable id: String): ResponseEntity<ByteArray> {
        val invoicePdf = invoiceService.invoice(customer, OrderId(Identity(id)))
        return pdfResponse(invoicePdf, "facture", id)
    }

    @GetMapping("/api/admin/orders/{id}/invoice", produces = [MediaType.APPLICATION_PDF_VALUE])
    fun getAnyInvoice(
        @Actor reader: DomainActor,
        @PathVariable id: String
    ): ResponseEntity<ByteArray> {
        val invoicePdf = invoiceService.invoice(reader, OrderId(Identity(id)))
        return pdfResponse(invoicePdf, "facture", id)
    }

    @GetMapping("/api/orders/{id}/credit-note", produces = [MediaType.APPLICATION_PDF_VALUE])
    fun getCreditNote(@Actor customer: DomainActor, @PathVariable id: String): ResponseEntity<ByteArray> {
        val creditNotePdf = invoiceService.creditNote(customer, OrderId(Identity(id)))
        return pdfResponse(creditNotePdf, "avoir", id)
    }

    @GetMapping("/api/admin/orders/{id}/credit-note", produces = [MediaType.APPLICATION_PDF_VALUE])
    fun getAnyCreditNote(
        @Actor reader: DomainActor,
        @PathVariable id: String
    ): ResponseEntity<ByteArray> {
        val creditNotePdf = invoiceService.creditNote(reader, OrderId(Identity(id)))
        return pdfResponse(creditNotePdf, "avoir", id)
    }

    // Saved by the browser as facture-<number of the order>.pdf, or avoir-<number of the order>.pdf
    private fun pdfResponse(pdf: InvoicePdf, documentName: String, orderId: String): ResponseEntity<ByteArray> {
        val fileName = "$documentName-${orderId.take(ORDER_NUMBER_LENGTH).uppercase()}.pdf"
        val contentDisposition = ContentDisposition.attachment().filename(fileName).build()
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
            .body(pdf.content)
    }
}

private const val ORDER_NUMBER_LENGTH = 8
