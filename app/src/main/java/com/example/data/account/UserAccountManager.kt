package com.example.data.account

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.StudentProfile
import org.json.JSONArray
import org.json.JSONObject

data class StudentAccount(
    val fullName: String,
    val email: String,
    val collegeName: String,
    val branch: String,
    val branchCode: String,
    val semester: Int,
    val rollNumber: String,
    val passwordHash: String,
    val registeredTimestamp: Long = System.currentTimeMillis()
) {
    fun toStudentProfile(isLoggedIn: Boolean = true): StudentProfile {
        return StudentProfile(
            id = 1,
            fullName = fullName,
            email = email,
            collegeName = collegeName,
            branch = branch,
            branchCode = branchCode,
            semester = semester,
            academicSession = "2026–2027",
            rollNumber = rollNumber,
            dailyStudyHours = 3.5f,
            preferredStudyTime = "Evening (6:00 PM - 10:30 PM)",
            targetCgpa = 8.5f,
            placementGoal = "Software Development Engineer",
            currentStreak = 1,
            lastStudyDate = "2026-10-10",
            isLoggedIn = isLoggedIn,
            isAdmin = false
        )
    }

    fun toJson(): JSONObject {
        val obj = JSONObject()
        obj.put("fullName", fullName)
        obj.put("email", email)
        obj.put("collegeName", collegeName)
        obj.put("branch", branch)
        obj.put("branchCode", branchCode)
        obj.put("semester", semester)
        obj.put("rollNumber", rollNumber)
        obj.put("passwordHash", passwordHash)
        obj.put("registeredTimestamp", registeredTimestamp)
        return obj
    }

    companion object {
        fun fromJson(obj: JSONObject): StudentAccount {
            return StudentAccount(
                fullName = obj.optString("fullName"),
                email = obj.optString("email"),
                collegeName = obj.optString("collegeName"),
                branch = obj.optString("branch"),
                branchCode = obj.optString("branchCode", "CSE"),
                semester = obj.optInt("semester", 5),
                rollNumber = obj.optString("rollNumber"),
                passwordHash = obj.optString("passwordHash"),
                registeredTimestamp = obj.optLong("registeredTimestamp", System.currentTimeMillis())
            )
        }
    }
}

class UserAccountManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("aktu_user_accounts_store", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_ACCOUNTS = "registered_student_accounts"
    }

    fun getRegisteredAccounts(): List<StudentAccount> {
        val raw = prefs.getString(KEY_ACCOUNTS, null) ?: return emptyList()
        val list = mutableListOf<StudentAccount>()
        try {
            val jsonArray = JSONArray(raw)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(StudentAccount.fromJson(obj))
            }
        } catch (_: Exception) { }
        return list
    }

    fun hasAnyAccount(): Boolean {
        return getRegisteredAccounts().isNotEmpty()
    }

    sealed class RegisterResult {
        data class Success(val account: StudentAccount) : RegisterResult()
        data class Error(val message: String) : RegisterResult()
    }

    fun registerAccount(account: StudentAccount): RegisterResult {
        val existing = getRegisteredAccounts().toMutableList()

        if (existing.any { it.email.trim().equals(account.email.trim(), ignoreCase = true) }) {
            return RegisterResult.Error("An account with email '${account.email}' already exists. Please log in.")
        }

        if (account.rollNumber.isNotBlank() && existing.any { it.rollNumber.trim().equals(account.rollNumber.trim(), ignoreCase = true) }) {
            return RegisterResult.Error("An account with roll number '${account.rollNumber}' already exists. Please log in.")
        }

        existing.add(account)
        saveAccounts(existing)
        return RegisterResult.Success(account)
    }

    sealed class LoginResult {
        data class Success(val account: StudentAccount) : LoginResult()
        data class AccountNotFound(val message: String) : LoginResult()
        data class WrongPassword(val message: String) : LoginResult()
    }

    fun loginStudent(emailOrRoll: String, password: String): LoginResult {
        val accounts = getRegisteredAccounts()
        val trimmed = emailOrRoll.trim()

        val matching = accounts.find {
            it.email.trim().equals(trimmed, ignoreCase = true) ||
            (it.rollNumber.isNotBlank() && it.rollNumber.trim().equals(trimmed, ignoreCase = true))
        }

        if (matching == null) {
            return LoginResult.AccountNotFound(
                "No registered account found for '$trimmed'. Everyone has to create an account first to log in to the app."
            )
        }

        if (matching.passwordHash != password) {
            return LoginResult.WrongPassword(
                "Incorrect password for registered account '${matching.fullName}'. Please enter the password you created during registration."
            )
        }

        return LoginResult.Success(matching)
    }

    private fun saveAccounts(accounts: List<StudentAccount>) {
        val jsonArray = JSONArray()
        for (acc in accounts) {
            jsonArray.put(acc.toJson())
        }
        prefs.edit().putString(KEY_ACCOUNTS, jsonArray.toString()).apply()
    }
}
