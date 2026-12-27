package org.flexstore.infra.spring.adapter.rest

// Marks the parameter of an endpoint that receives who runs the request: an admin, a customer, or a visitor when
// nobody is signed in. The parameter is typed with the Actor of the domain (org.ucop.domain.entity.Actor), imported
// as DomainActor so that its name does not hide this annotation
@Target(AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
annotation class Actor
