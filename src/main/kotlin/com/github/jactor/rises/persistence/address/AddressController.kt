package com.github.jactor.rises.persistence.address

import com.github.jactor.rises.persistence.util.toAddress
import com.github.jactor.rises.shared.api.AddressDto
import com.github.jactor.rises.shared.api.ChangeAddressCommand
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType.APPLICATION_JSON_VALUE
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping(path = ["/address"], produces = [APPLICATION_JSON_VALUE])
class AddressController(private val addressService: AddressService) {
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "Address created"),
        ],
    )
    @PostMapping(consumes = [APPLICATION_JSON_VALUE])
    @Operation(description = "Create an address")
    suspend fun post(@RequestBody addressDto: AddressDto): ResponseEntity<AddressDto> = ResponseEntity(
        addressService.create(addressDto.toAddress()).toAddressDto(),
        HttpStatus.CREATED,
    )

    @ApiResponses(
        value = [
            ApiResponse(responseCode = "202", description = "Address updated"),
            ApiResponse(responseCode = "404", description = "Address not found"),
        ],
    )
    @PutMapping(consumes = [APPLICATION_JSON_VALUE])
    @Operation(description = "Update an address with ChangeAddressCommand")
    suspend fun put(
        @RequestBody changeAddressCommand: ChangeAddressCommand,
    ): ResponseEntity<AddressDto> = changeAddressCommand.toAddress()
        .let { address -> addressService.update(changeAddressCommand.addressId, address) }
        ?.let { ResponseEntity(it.toAddressDto(), HttpStatus.ACCEPTED) }
        ?: ResponseEntity(HttpStatus.NOT_FOUND)

    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Address found"),
            ApiResponse(responseCode = "404", description = "Address not found"),
        ],
    )
    @GetMapping("/{id}")
    @Operation(description = "Get an address by its id")
    suspend fun get(@PathVariable("id") id: UUID): ResponseEntity<AddressDto> = addressService.find(id)
        ?.let { ResponseEntity(it.toAddressDto(), HttpStatus.OK) }
        ?: ResponseEntity(HttpStatus.NOT_FOUND)

    @ApiResponses(ApiResponse(responseCode = "200", description = "Addresses found by zip code"))
    @GetMapping("/zipCode/{zipCode}")
    @Operation(description = "Find addresses by zip code")
    suspend fun findByZipCode(@PathVariable("zipCode") zipCode: String): ResponseEntity<List<AddressDto>> =
        addressService.findByZipCode(zipCode)
            .map { it.toAddressDto() }
            .let { ResponseEntity(it, HttpStatus.OK) }

    @ApiResponses(ApiResponse(responseCode = "200", description = "Number of unused addresses deleted"))
    @DeleteMapping("/clean")
    @Operation(description = "Delete addresses not referenced by any person")
    suspend fun clean(): ResponseEntity<Int> = ResponseEntity(addressService.cleanUnused(), HttpStatus.OK)
}
