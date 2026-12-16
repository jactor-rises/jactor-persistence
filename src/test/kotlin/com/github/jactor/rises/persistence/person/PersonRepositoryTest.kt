package com.github.jactor.rises.persistence.person

import assertk.assertAll
import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import com.github.jactor.rises.persistence.address.AddressRepository
import com.github.jactor.rises.persistence.test.AbstractSpringBootNoDirtyContextTest
import com.github.jactor.rises.persistence.test.initAddress
import com.github.jactor.rises.persistence.test.initPersonDao
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.fail
import org.springframework.beans.factory.annotation.Autowired

internal class PersonRepositoryTest @Autowired constructor(
    private val addressRepository: AddressRepository,
    private val personRepository: PersonRepository,
) : AbstractSpringBootNoDirtyContextTest() {
    @Test
    suspend fun `should find default persons`() {
        val firstNames = PersonTestRepositoryObject
            .findBySurname("Jacobsen")
            .map { it.firstName }

        assertAll {
            assertThat(firstNames).contains("Tor Egil")
            assertThat(firstNames).contains("Suthatip")
        }
    }

    @Test
    suspend fun `should save then read a person dao`() {
        val addressId = save(
            address = initAddress(zipCode = "1001", addressLine1 = "Test Boulevar 1", city = "Testington"),
        ).persistent.id ?: fail { "not persisted?!!!" }

        val addressDao = addressRepository.findById(id = addressId) ?: fail { "Address (id=$addressId) not found???" }
        val allreadyPresentPeople = PersonTestRepositoryObject.findAll().count()
        val personToPersist = initPersonDao(
            addressId = addressDao.id,
            description = "Me, myself, and I",
            firstName = "Born",
            locale = "no_NO",
            surname = "Sometime",
        )

        personRepository.save(personToPersist)

        val people = PersonTestRepositoryObject.findAll()
        assertThat(people, "allready present people").hasSize(allreadyPresentPeople + 1)

        (val description, val firstName, val locale, val addressId1 = addressId) = personToPersist.surname.let {
            PersonTestRepositoryObject.findBySurname(surname = it).firstOrNull()
                ?: fail { "Person with surname $it not found" }
        }

        assertAll {
            assertThat(addressId1).isEqualTo(personToPersist.addressId)
            assertThat(description).isEqualTo("Me, myself, and I")
            assertThat(locale).isEqualTo("no_NO")
            assertThat(firstName).isEqualTo("Born")
        }
    }

    @Test
    suspend fun `should save then update and read a person dao`() {
        val addressId = save(
            address = initAddress(zipCode = "1001", addressLine1 = "Test Boulevar 1", city = "Testington"),
        ).persistent.id ?: fail { "not persisted?!!!" }

        val addressDao = addressRepository.findById(id = addressId) ?: fail { "Address (id=$addressId) not found???" }

        personRepository.save(
            personDao = initPersonDao(
                addressId = addressDao.id,
                firstName = "B",
                description = "Just me...",
                locale = "no_NO",
                surname = "Mine",
            ),
        )

        val personDao = ("Mine" to "Cula").let { (val first, val second) ->
            val mine = PersonTestRepositoryObject.findBySurname(surname = first)
            val person = mine.firstOrNull() ?: fail { "Person with surname $first not found" }

            person.description = "There is no try"
            person.locale = "dk_DK"
            person.firstName = "Dr. A."
            person.surname = second

            personRepository.save(personDao = person)
            PersonTestRepositoryObject.findBySurname(surname = second).firstOrNull()
        }

        assertAll {
            assertThat(personDao?.description).isEqualTo("There is no try")
            assertThat(personDao?.locale).isEqualTo("dk_DK")
            assertThat(personDao?.firstName).isEqualTo("Dr. A.")
        }
    }
}
