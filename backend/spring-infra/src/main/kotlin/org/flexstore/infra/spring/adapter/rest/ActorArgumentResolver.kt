package org.flexstore.infra.spring.adapter.rest

import org.springframework.core.MethodParameter
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.support.WebDataBinderFactory
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.method.support.ModelAndViewContainer
import org.flexstore.domain.actor.ActorResolutionService
import org.flexstore.domain.user.model.UserId
import org.flexstore.domain.user.model.of
import org.ucop.domain.entity.Actor as DomainActor

// Gives an endpoint the actor behind the token of the request, a visitor when there is no token, to the parameters
// annotated with @Actor: the controllers no longer resolve it themselves
class ActorArgumentResolver(private val actorResolutionService: ActorResolutionService) :
    HandlerMethodArgumentResolver {

    override fun supportsParameter(parameter: MethodParameter) =
        parameter.hasParameterAnnotation(Actor::class.java) && parameter.parameterType == DomainActor::class.java

    override fun resolveArgument(
        parameter: MethodParameter,
        mavContainer: ModelAndViewContainer?,
        webRequest: NativeWebRequest,
        binderFactory: WebDataBinderFactory?
    ): DomainActor {
        val jwt = SecurityContextHolder.getContext().authentication?.principal as? Jwt
        return jwt?.let { actorResolutionService.actorOf(UserId.of(it.subject)) } ?: actorResolutionService.visitor()
    }
}
