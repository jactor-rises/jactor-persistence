package com.github.jactor.rises.persistence.admin

import com.github.jactor.rises.persistence.address.AddressRepository
import org.springframework.stereotype.Service

interface AdminService {
    suspend fun setUserInactive(username: String): Boolean

    suspend fun cleanUnusedAddresses(): Int
}

@Service
class AdminServiceBean(
    private val adminRepository: AdminRepository,
    private val addressRepository: AddressRepository,
) : AdminService {
    @Administrator
    override suspend fun setUserInactive(username: String): Boolean = adminRepository.setUserInactive(
        username = username,
    )

    @Administrator
    override suspend fun cleanUnusedAddresses(): Int = addressRepository.deleteUnused()
}
