package com.github.jactor.rises.persistence.admin

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(path = ["/admin"], produces = [MediaType.APPLICATION_JSON_VALUE])
class AdminController(private val adminService: AdminService) {
    @Administrator
    @PutMapping("/move/{username}")
    suspend fun moveInactiveUser(
        @PathVariable username: String,
    ): ResponseEntity<Void> = when (adminService.setUserInactive(username = username)) {
        true -> ResponseEntity.accepted().build()
        false -> ResponseEntity.noContent().build()
    }

    @Administrator
    @ApiResponses(ApiResponse(responseCode = "200", description = "Number of unused addresses deleted"))
    @DeleteMapping("/address/clean")
    @Operation(description = "Delete addresses not referenced by any person")
    suspend fun cleanAddresses(): ResponseEntity<Int> = ResponseEntity(
        adminService.cleanUnusedAddresses(),
        HttpStatus.OK,
    )
}
