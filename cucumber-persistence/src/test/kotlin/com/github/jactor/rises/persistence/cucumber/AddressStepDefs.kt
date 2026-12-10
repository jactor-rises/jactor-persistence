package com.github.jactor.rises.persistence.cucumber

import assertk.assertThat
import assertk.assertions.isGreaterThanOrEqualTo
import assertk.assertions.isNotNull
import com.github.jactor.rises.shared.api.AddressDto
import com.github.jactor.rises.shared.api.ChangeAddressCommand
import com.github.jactor.rises.shared.serialization.JsonMapper
import io.cucumber.java.no.Gitt
import io.cucumber.java.no.Når
import io.cucumber.java.no.Og
import io.cucumber.java.no.Så
import org.springframework.beans.factory.annotation.Autowired
import java.util.UUID

class AddressStepDefs @Autowired constructor(
    private val scenarioContext: ScenarioContext,
    private val scenarioRestClient: ScenarioRestClient,
) {
    private var addressId: UUID? = null
    private var addressDto: AddressDto? = null

    @Gitt("gitt at man legger til id på endepunkt fra respons")
    fun `gitt at man legger til id på endepunkt fra respons`() {
        val addressId = requireNotNull(
            this.addressId ?: scenarioContext.mapResponse<AddressDto>().persistentDto.id
        ) {
            "AddressId not found on respons or ${AddressStepDefs::class.simpleName} "
        }
        scenarioRestClient.endpoint = "${scenarioRestClient.endpoint}/$addressId"
    }

    @Når("man utfører en http put for adressen fra respons med body:")
    fun `man utfører en http put for adressen fra respons med body {string}`(body: String) {
        addressId = requireNotNull(scenarioContext.mapResponse<AddressDto>().persistentDto.id) {
            "Address response did not contain an id"
        }

        val modifiedAddressDto = JsonMapper.objectMapper.readValue(body, AddressDto::class.java)
        val changeAddressCommand = ChangeAddressCommand(
            addressId = addressId ?: error("AddressId not found on respons or ${AddressStepDefs::class.simpleName}"),
            addressLine1 = modifiedAddressDto.addressLine1,
            addressLine2 = modifiedAddressDto.addressLine2,
            addressLine3 = modifiedAddressDto.addressLine3,
            city = modifiedAddressDto.city,
            country = modifiedAddressDto.country,
            zipCode = modifiedAddressDto.zipCode,
        )

        scenarioRestClient.performPut(body = JsonMapper.objectMapper.writeValueAsString(changeAddressCommand))
    }

    @Så("kan responsen mappes til AddressDto")
    fun `kan responsen mappes til AddressDto`() {
        assertThat(scenarioContext.mapResponse<AddressDto>()).isNotNull()
    }

    @Og("respnsen skal være en liste av minst {int} adresser")
    fun `respnsen skal være en liste av minst {int} adresser`(count: Int) {
        val addressList = scenarioContext.mapResponse<List<AddressDto>>()
        assertThat(addressList.size).isGreaterThanOrEqualTo(count)
    }

    @Så("så skal minst {int} adresser være slettet")
    fun `så skal minst {int} adresser være slettet`(count: Int) {
        val deletedAddressCount = scenarioContext.mapResponse<Int>()
        assertThat(deletedAddressCount).isGreaterThanOrEqualTo(count)
    }
}
