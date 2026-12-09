package com.github.jactor.rises.persistence.address

import org.springframework.stereotype.Service
import java.util.UUID

interface AddressService {
    suspend fun create(address: Address): Address
    suspend fun update(addressId: UUID, address: Address): Address?
    suspend fun find(addressId: UUID): Address?
    suspend fun findByPostcode(postcode: String): List<Address>
    suspend fun cleanUnused(): Int
}

@Service
class AddressServiceBean(private val addressRepository: AddressRepository) : AddressService {
    override suspend fun create(address: Address): Address = address.toAddressDao()
        .let { addressRepository.save(it) }
        .toAddress()

    override suspend fun update(addressId: UUID, address: Address): Address? = addressRepository.findById(addressId)
        ?.let { existingAddressDao ->
            address.copy(persistent = existingAddressDao.toPersistent())
                .toAddressDao()
                .let { addressRepository.save(it) }
                .toAddress()
        }

    override suspend fun find(addressId: UUID): Address? = addressRepository.findById(addressId)?.toAddress()

    override suspend fun findByPostcode(postcode: String): List<Address> = addressRepository
        .findByZipCode(postcode)
        .map { it.toAddress() }

    override suspend fun cleanUnused(): Int = addressRepository.deleteUnused()
}
