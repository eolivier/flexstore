package org.flexstore.infra.spring.adapter.rest

import org.flexstore.domain.sharedkernel.PageNumber
import org.flexstore.domain.sharedkernel.PageRequest
import org.flexstore.domain.sharedkernel.PageSize
import org.flexstore.domain.user.model.UserId
import org.flexstore.domain.user.model.UserSearchText
import org.flexstore.domain.user.model.UsersSearch
import org.flexstore.domain.user.model.UserId.ValidUserId
import org.flexstore.domain.user.model.of
import org.flexstore.domain.user.administration.UserService
import org.flexstore.domain.user.administration.usecase.AccountStatusChange
import org.flexstore.domain.user.administration.usecase.CreateUserRequest
import org.flexstore.domain.user.administration.usecase.UpdateUserRequest
import org.flexstore.infra.spring.adapter.mapping.toJsonUser
import org.flexstore.infra.spring.adapter.mapping.toJsonUsers
import org.flexstore.infra.spring.adapter.rest.json.DefinedJsonUser
import org.flexstore.infra.spring.adapter.rest.json.DraftJsonUser
import org.flexstore.infra.spring.adapter.rest.json.EditedJsonUser
import org.flexstore.infra.spring.adapter.rest.json.JsonAccountStatus
import org.flexstore.infra.spring.adapter.rest.json.JsonUser
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.ucop.domain.entity.Actor as DomainActor

@RestController
@RequestMapping("/api/users")
class UserAdministrationController(
    private val userService: UserService
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createUser(@Actor creator: DomainActor, @RequestBody draftJsonUser: DraftJsonUser): JsonUser {
        val createUserRequest = CreateUserRequest(creator, draftJsonUser.toUser())
        return userService.createUser(createUserRequest).toJsonUser()
    }

    @GetMapping
    fun getAllUsers(
        @Actor reader: DomainActor,
        @RequestParam(defaultValue = "${PageNumber.FIRST}") page: Int,
        @RequestParam(defaultValue = "${PageSize.DEFAULT}") size: Int,
        @RequestParam(defaultValue = "") search: String
    ): ResponseEntity<List<JsonUser>> {
        val usersSearch = UsersSearch(UserSearchText(search), PageRequest.of(page, size))
        val users = userService.readAllUsers(reader, usersSearch)
        return pagedBody(users.content.asList().toJsonUsers(), users.total)
    }

    @GetMapping("/{id}")
    fun getUser(@Actor reader: DomainActor, @PathVariable id: String): JsonUser {
        return userService.readUser(reader, ValidUserId(id)).toJsonUser()
    }

    @PutMapping("/{id}")
    fun updateUser(
        @Actor editor: DomainActor,
        @PathVariable id: String,
        @RequestBody editedUser: EditedJsonUser
    ): JsonUser {
        userService.updateUser(UpdateUserRequest(editor, editedUser.toUser(id)))
        return userService.readUser(editor, UserId.of(id)).toJsonUser()
    }

    @PutMapping("/{id}/status")
    fun changeAccountStatus(
        @Actor editor: DomainActor,
        @PathVariable id: String,
        @RequestBody status: JsonAccountStatus
    ): JsonUser {
        val accountStatusChange = AccountStatusChange(editor, UserId.of(id), status.toAccountStatus())
        return userService.changeAccountStatus(accountStatusChange).toJsonUser()
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteUser(@Actor editor: DomainActor, @PathVariable id: String) {
        userService.deleteUser(editor, ValidUserId(id))
    }
}
