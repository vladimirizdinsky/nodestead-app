@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package io.github.vladimirizdinsky.nodestead.core.session

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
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
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataUsingEncoding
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
import platform.darwin.OSStatus

private const val SERVICE = "io.github.vladimirizdinsky.nodestead"
private const val ACCOUNT = "session"

/**
 * [SecureStorage] in the iOS Keychain: one generic password item, readable after the first unlock and never
 * migrated to another device.
 */
internal class KeychainSecureStorage : SecureStorage {
    override fun read(): String? = withQuery(kSecReturnData to kCFBooleanTrue, kSecMatchLimit to kSecMatchLimitOne) {
        memScoped {
            val result = alloc<CFTypeRefVar>()
            when (val status = SecItemCopyMatching(it, result.ptr)) {
                errSecSuccess -> (CFBridgingRelease(result.value) as? NSData)
                    ?.let { data -> NSString.create(data = data, encoding = NSUTF8StringEncoding)?.toString() }

                errSecItemNotFound -> null
                else -> error("Keychain read failed: $status")
            }
        }
    }

    /**
     * Updates the stored item in place and adds it only when there is none (`errSecItemNotFound`), so a failing
     * write keeps the current session.
     */
    override fun write(value: String) {
        val data = CFBridgingRetain(NSString.create(string = value).dataUsingEncoding(NSUTF8StringEncoding))
        try {
            val status = updateOrAdd(
                notFound = errSecItemNotFound,
                update = { withQuery { query -> withAttributes(kSecValueData to data) { SecItemUpdate(query, it) } } },
                add = {
                    withQuery(
                        kSecValueData to data,
                        kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly,
                    ) { SecItemAdd(it, null) }
                },
            )
            check(status == errSecSuccess) { "Keychain write failed: $status" }
        } finally {
            CFRelease(data)
        }
    }

    override fun delete() {
        val status: OSStatus = withQuery { SecItemDelete(it) }
        check(status == errSecSuccess || status == errSecItemNotFound) { "Keychain delete failed: $status" }
    }

    /** Runs [block] with a query for this item plus [attributes]; releases everything afterwards. */
    private inline fun <T> withQuery(
        vararg attributes: Pair<CFTypeRef?, CFTypeRef?>,
        block: (CFMutableDictionaryRef?) -> T,
    ): T {
        val service = CFBridgingRetain(SERVICE)
        val account = CFBridgingRetain(ACCOUNT)
        try {
            return withAttributes(
                kSecClass to kSecClassGenericPassword,
                kSecAttrService to service,
                kSecAttrAccount to account,
                *attributes,
                block = block,
            )
        } finally {
            CFRelease(service)
            CFRelease(account)
        }
    }

    /** Runs [block] with a new dictionary of [attributes]; releases it afterwards. */
    private inline fun <T> withAttributes(
        vararg attributes: Pair<CFTypeRef?, CFTypeRef?>,
        block: (CFMutableDictionaryRef?) -> T,
    ): T {
        val dictionary = CFDictionaryCreateMutable(
            null,
            0,
            kCFTypeDictionaryKeyCallBacks.ptr,
            kCFTypeDictionaryValueCallBacks.ptr,
        )
        try {
            attributes.forEach { (key, value) -> CFDictionaryAddValue(dictionary, key, value) }
            return block(dictionary)
        } finally {
            CFRelease(dictionary)
        }
    }
}
