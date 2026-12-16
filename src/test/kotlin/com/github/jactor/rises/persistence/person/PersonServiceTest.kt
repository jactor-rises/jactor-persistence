package com.github.jactor.rises.persistence.person

import assertk.assertThat
import assertk.assertions.isNotNull
import com.github.jactor.rises.persistence.Persistent
import com.github.jactor.rises.persistence.test.AbstractSpringBootNoDirtyContextTest
import com.github.jactor.rises.persistence.test.extensions.all
import com.github.jactor.rises.persistence.test.extensions.equals
import com.github.jactor.rises.persistence.test.extensions.named
import com.github.jactor.rises.persistence.test.initPerson
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.LocalDateTime

internal class PersonServiceTest @Autowired constructor(
    private val personService: PersonService,
    private val personRepository: PersonRepository,
) : AbstractSpringBootNoDirtyContextTest() {
    @Test
    fun `should create a new Person`() = runTest {
        val dao = personService.createWhenNotExists(initPerson())

        assertThat(dao).isNotNull()
    }

    @Test
    fun `should find Person by id`() = runTest {
        (val id, val description, val firstName, val surname) = personRepository.save(initPerson().toPersonDao())

        // when
        val person = personService.createWhenNotExists(
            person = initPerson(
                persistent = Persistent(
                    createdBy = "creator",
                    id = id,
                    modifiedBy = "modifier",
                    timeOfCreation = LocalDateTime.now(),
                    timeOfModification = LocalDateTime.now(),
                ),
            ),
        )

        // then
        assertThat(person).all {
            this.id named "id" equals id
            this.surname named "surname" equals surname
            this.firstName named "firstName" equals firstName
            this.description named "description" equals description
        }
    }
}
