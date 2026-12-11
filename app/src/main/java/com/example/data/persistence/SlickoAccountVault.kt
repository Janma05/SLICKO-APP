package com.example.data.persistence

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.slickoAccountVaultDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "slicko_account_vault"
)

data class RegisteredAccount(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val passwordSaltBase64: String,
    val passwordHashBase64: String,
    val createdAtEpochMs: Long
)

sealed class AccountAuthResult {
    data class Success(val account: RegisteredAccount) : AccountAuthResult()
    data class Error(
        val message: String,
        val suggestCreateAccount: Boolean = false,
        val suggestSignIn: Boolean = false
    ) : AccountAuthResult()
}

/**
 * Persistent local account registry backed by Jetpack DataStore with PBKDF2-HMAC-SHA256
 * salted password hashing and constant-time digest verification.
 * Plaintext passwords are never stored.
 */
class SlickoAccountVault(private val context: Context) {

    private object Keys {
        val ACCOUNTS_JSON = stringPreferencesKey("registered_accounts_v1")
    }

    private val emailRegex = Regex("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$")

    suspend fun hasAnyRegisteredAccounts(): Boolean = withContext(Dispatchers.IO) {
        readAccounts().isNotEmpty()
    }

    suspend fun registerAccount(
        rawFullName: String,
        rawEmail: String,
        rawPhone: String,
        rawPassword: String,
        rawConfirmPassword: String
    ): AccountAuthResult = withContext(Dispatchers.IO) {
        val fullName = rawFullName.trim().replace(Regex("\\s+"), " ")
        val email = rawEmail.trim().lowercase()
        val digitsOnly = rawPhone.filter { it.isDigit() }
        val tenDigits = when {
            digitsOnly.length == 12 && digitsOnly.startsWith("91") -> digitsOnly.drop(2)
            digitsOnly.length == 11 && digitsOnly.startsWith("0") -> digitsOnly.drop(1)
            else -> digitsOnly
        }

        if (fullName.length < 2) {
            return@withContext AccountAuthResult.Error("Please enter your full name (at least 2 characters).")
        }
        if (fullName.length > 80) {
            return@withContext AccountAuthResult.Error("Full name must be 80 characters or fewer.")
        }
        if (!emailRegex.matches(email)) {
            return@withContext AccountAuthResult.Error("Please enter a valid email address.")
        }
        if (tenDigits.length != 10) {
            return@withContext AccountAuthResult.Error("Please enter a valid 10-digit Indian mobile number.")
        }
        if (rawPassword.length < 6) {
            return@withContext AccountAuthResult.Error("Password must be at least 6 characters long.")
        }
        if (rawPassword != rawConfirmPassword) {
            return@withContext AccountAuthResult.Error("Passwords do not match. Please re-enter.")
        }

        val existing = readAccounts()
        if (existing.any { it.email.equals(email, ignoreCase = true) }) {
            return@withContext AccountAuthResult.Error(
                message = "An account with this email already exists. Please sign in.",
                suggestSignIn = true
            )
        }

        val formattedPhone = "+91 ${tenDigits.substring(0, 5)} ${tenDigits.substring(5)}"
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = deriveHash(rawPassword, salt)

        val account = RegisteredAccount(
            id = "usr_${UUID.randomUUID().toString().replace("-", "").take(12)}",
            fullName = fullName,
            email = email,
            phone = formattedPhone,
            passwordSaltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP),
            passwordHashBase64 = Base64.encodeToString(hash, Base64.NO_WRAP),
            createdAtEpochMs = System.currentTimeMillis()
        )

        writeAccounts(existing + account)
        AccountAuthResult.Success(account)
    }

    suspend fun authenticate(
        rawEmail: String,
        rawPassword: String
    ): AccountAuthResult = withContext(Dispatchers.IO) {
        val email = rawEmail.trim().lowercase()
        if (!emailRegex.matches(email)) {
            return@withContext AccountAuthResult.Error("Please enter a valid email address.")
        }
        if (rawPassword.isEmpty()) {
            return@withContext AccountAuthResult.Error("Please enter your password.")
        }

        val existing = readAccounts()
        val match = existing.firstOrNull { it.email.equals(email, ignoreCase = true) }
            ?: return@withContext AccountAuthResult.Error(
                message = "No Slicko account found for this email. Create an account to get started.",
                suggestCreateAccount = true
            )

        val saltBytes = try {
            Base64.decode(match.passwordSaltBase64, Base64.NO_WRAP)
        } catch (_: Exception) {
            return@withContext AccountAuthResult.Error("Account credentials could not be verified. Please create a new account.")
        }
        val expectedHash = try {
            Base64.decode(match.passwordHashBase64, Base64.NO_WRAP)
        } catch (_: Exception) {
            return@withContext AccountAuthResult.Error("Account credentials could not be verified. Please create a new account.")
        }

        val candidateHash = deriveHash(rawPassword, saltBytes)
        if (!MessageDigest.isEqual(candidateHash, expectedHash)) {
            return@withContext AccountAuthResult.Error("Incorrect password. Please check your password and try again.")
        }

        AccountAuthResult.Success(match)
    }

    suspend fun updateAccountProfile(email: String, newName: String, newPhone: String) = withContext(Dispatchers.IO) {
        val normalized = email.trim().lowercase()
        if (normalized.isBlank()) return@withContext
        val existing = readAccounts()
        val updated = existing.map { acc ->
            if (acc.email.equals(normalized, ignoreCase = true)) {
                acc.copy(
                    fullName = newName.trim().ifBlank { acc.fullName },
                    phone = newPhone.trim().ifBlank { acc.phone }
                )
            } else acc
        }
        writeAccounts(updated)
    }

    private fun deriveHash(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private suspend fun readAccounts(): List<RegisteredAccount> {
        val prefs = context.slickoAccountVaultDataStore.data.first()
        val jsonStr = prefs[Keys.ACCOUNTS_JSON].orEmpty()
        if (jsonStr.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(jsonStr)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val fullName = obj.optString("fullName")
                    val email = obj.optString("email")
                    val phone = obj.optString("phone")
                    val salt = obj.optString("salt")
                    val hash = obj.optString("hash")
                    val createdAt = obj.optLong("createdAt", 0L)
                    if (id.isNotBlank() && fullName.isNotBlank() && email.isNotBlank() && salt.isNotBlank() && hash.isNotBlank()) {
                        add(RegisteredAccount(id, fullName, email, phone, salt, hash, createdAt))
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun writeAccounts(accounts: List<RegisteredAccount>) {
        val arr = JSONArray()
        accounts.forEach { acc ->
            arr.put(
                JSONObject().apply {
                    put("id", acc.id)
                    put("fullName", acc.fullName)
                    put("email", acc.email)
                    put("phone", acc.phone)
                    put("salt", acc.passwordSaltBase64)
                    put("hash", acc.passwordHashBase64)
                    put("createdAt", acc.createdAtEpochMs)
                }
            )
        }
        context.slickoAccountVaultDataStore.edit { prefs ->
            prefs[Keys.ACCOUNTS_JSON] = arr.toString()
        }
    }

    companion object {
        private const val PBKDF2_ITERATIONS = 120_000
        private const val PBKDF2_KEY_LENGTH_BITS = 256
    }
}
