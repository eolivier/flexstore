package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.environment.EnvironmentReading
import org.flexstore.domain.environment.ReadEnvironmentUseCase
import org.flexstore.infra.spring.adapter.rest.json.JsonEnvironmentVariable
import org.springframework.web.bind.annotation.*
import org.ucop.domain.entity.Actor as DomainActor

// The environment variables of the back end, for the administrators (ADMIN role, see SecurityConfig, checked
// again by the use case): the secrets are never given, only whether they are defined
@RestController
@RequestMapping("/api/admin/environment")
class AdminEnvironmentController(
    private val readEnvironmentUseCase: ReadEnvironmentUseCase
) {

    @GetMapping
    fun getEnvironment(@Actor reader: DomainActor): List<JsonEnvironmentVariable> {
        val environmentReading = EnvironmentReading(reader)
        return JsonEnvironmentVariable.listOf(readEnvironmentUseCase.unfold(environmentReading))
    }
}
