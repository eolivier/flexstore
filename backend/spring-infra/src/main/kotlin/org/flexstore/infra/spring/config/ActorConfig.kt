package org.flexstore.infra.spring.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import org.flexstore.domain.actor.ActorResolutionService
import org.flexstore.infra.spring.adapter.rest.ActorArgumentResolver

// The endpoints receive their actor through the parameters annotated with @Actor
@Configuration
open class ActorConfig {
    @Bean
    open fun actorArgumentConfigurer(actorResolutionService: ActorResolutionService): WebMvcConfigurer =
        object : WebMvcConfigurer {
            override fun addArgumentResolvers(resolvers: MutableList<HandlerMethodArgumentResolver>) {
                resolvers.add(ActorArgumentResolver(actorResolutionService))
            }
        }
}
