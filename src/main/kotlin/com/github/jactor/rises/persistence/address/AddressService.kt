package com.github.jactor.rises.persistence.address

import org.springframework.stereotype.Service
import java.util.UUID

interface AddressService {
    suspend fun create(address: Address): Address
    suspend fun update(addressId: UUID, address: Address): Address?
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
}
