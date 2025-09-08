package com.example.userservice.service.crypto

import org.jasypt.encryption.StringEncryptor
import org.springframework.stereotype.Service

@Service
class EncryptionService(var encryptor: StringEncryptor) {

    
    fun encrypt(data: String?): String {
        if (data.isNullOrBlank()) return ""
        return encryptor.encrypt(data)
    }
    
    fun decrypt(encryptedData: String?): String {
        if (encryptedData.isNullOrBlank()) return ""
        return encryptor.decrypt(encryptedData)
    }
    
    // Метод для маскировки данных при отображении
    fun maskSensitiveData(data: String): String {
        if (data.length <= 4) return "****"
        return data.take(2) + "****" + data.takeLast(2)
    }
}