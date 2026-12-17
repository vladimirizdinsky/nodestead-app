package io.github.vladimirizdinsky.nodestead.core.session

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.CoreFoundation.CFDictionaryAddValue
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFMutableDictionaryRef
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.CFTypeRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFBooleanTrue
import platform.CoreFoundation.kCFTypeDictionaryKeyCallBacks
import platform.CoreFoundation.kCFTypeDictionaryValueCallBacks
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.create
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.SecItemUpdate
import platform.Security.errSecItemNotFound
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecValueData

private const val KEYCHAIN_SERVICE = "io.github.vladimirizdinsky.nodestead"

internal actual val secureStorageModule: Module = module {
    single<SecureStorage> { KeychainSecureStorage() }
}

/**
 * [SecureStorage] in the iOS Keychain: one generic password item per key, readable after the first unlock and
 * never migrated to another device (the device token is bound to this device).
 */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal class KeychainSecureStorage : SecureStorage {
    override fun read(key: String): String? = memScoped {
        val result = alloc<CFTypeRefVar>()
        val status = withQuery(key, kSecReturnData to kCFBooleanTrue, kSecMatchLimit to kSecMatchLimitOne) {
            SecItemCopyMatching(it, result.ptr)
        }
        if (status != errSecSuccess) return null
        val data = CFBridgingRelease(result.value) as? NSData ?: return null
        data.bytes?.readBytes(data.length.toInt())?.decodeToString() ?: ""
    }

    /** Updates the item or adds it when there is none; throws when the Keychain refuses it. */
    override fun write(key: String, value: String) {
        val bytes = value.encodeToByteArray()
        val data = if (bytes.isEmpty()) {
            NSData()
        } else {
            bytes.usePinned { NSData.create(bytes = it.addressOf(0), length = bytes.size.toULong()) }
        }
        val cfData = CFBridgingRetain(data)
        try {
            var status = withQuery(key) { query ->
                withDictionary(listOf(kSecValueData to cfData)) { attributes -> SecItemUpdate(query, attributes) }
            }
            if (status == errSecItemNotFound) {
                val accessible = kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
                status = withQuery(key, kSecValueData to cfData, accessible) { SecItemAdd(it, null) }
            }
            check(status == errSecSuccess) { "Keychain write failed with status $status" }
        } finally {
            CFRelease(cfData)
        }
    }

    override fun delete(key: String) {
        withQuery(key) { SecItemDelete(it) }
    }

    /** Runs [block] with the query of the item [key] plus [extra] attributes; releases the query afterwards. */
    private fun <T> withQuery(
        key: String,
        vararg extra: Pair<CFTypeRef?, CFTypeRef?>,
        block: (CFMutableDictionaryRef?) -> T,
    ): T {
        val service = CFBridgingRetain(KEYCHAIN_SERVICE)
        val account = CFBridgingRetain(key)
        try {
            val attributes = listOf(
                kSecClass to kSecClassGenericPassword,
                kSecAttrService to service,
                kSecAttrAccount to account,
            )
            return withDictionary(attributes + extra, block)
        } finally {
            CFRelease(account)
            CFRelease(service)
        }
    }

    /** Runs [block] with a CF dictionary of [entries] (retained by the dictionary); releases it afterwards. */
    private fun <T> withDictionary(
        entries: List<Pair<CFTypeRef?, CFTypeRef?>>,
        block: (CFMutableDictionaryRef?) -> T,
    ): T {
        val dictionary = CFDictionaryCreateMutable(
            null,
            0,
            kCFTypeDictionaryKeyCallBacks.ptr,
            kCFTypeDictionaryValueCallBacks.ptr,
        ) ?: error("CFDictionaryCreateMutable failed")
        try {
            entries.forEach { (name, value) -> CFDictionaryAddValue(dictionary, name, value) }
            return block(dictionary)
        } finally {
            CFRelease(dictionary)
        }
    }
}
