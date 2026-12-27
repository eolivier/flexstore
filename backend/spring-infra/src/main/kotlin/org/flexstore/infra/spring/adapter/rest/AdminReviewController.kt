package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.sharedkernel.Identity
import org.flexstore.domain.review.ReviewId
import org.flexstore.domain.review.usecase.ReviewUseCases
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.ucop.domain.entity.Actor as DomainActor

// The moderation of the reviews by the administrators (ADMIN role, see SecurityConfig)
@RestController
@RequestMapping("/api/admin/reviews")
class AdminReviewController(
    private val reviewUseCases: ReviewUseCases
) {

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteReview(@Actor editor: DomainActor, @PathVariable id: String) {
        reviewUseCases.delete(editor, ReviewId(Identity(id)))
    }
}
