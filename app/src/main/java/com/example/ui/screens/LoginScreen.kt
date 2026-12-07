package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.account.StudentAccount
import com.example.data.account.UserAccountManager
import com.example.data.model.StudentProfile
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SuccessGreen

const val OFFICIAL_ADMIN_EMAIL = "bhavyabhati0001@gmail.com"
const val OFFICIAL_ADMIN_PASSWORD = "Bhavya2001"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    currentProfile: StudentProfile?,
    initialRoleTab: Int = 0,
    onLoginSuccess: (StudentProfile, Boolean) -> Unit
) {
    val context = LocalContext.current
    val accountManager = remember { UserAccountManager(context) }
    val hasRegisteredAccounts = remember { derivedStateOf { accountManager.hasAnyAccount() } }

    var selectedRoleTab by remember { mutableStateOf(initialRoleTab.coerceIn(0, 1)) } // 0 = Student, 1 = Admin

    // Everyone has to create an account first: if no accounts exist, default to Sign Up (Create Account)
    var isSignUpMode by remember { mutableStateOf(!accountManager.hasAnyAccount()) }

    // Student Login fields (empty by default)
    var studentEmailOrRoll by remember { mutableStateOf("") }
    var studentPassword by remember { mutableStateOf("") }
    var studentPasswordVisible by remember { mutableStateOf(false) }

    // Student Registration fields (empty by default)
    var regFullName by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regCollegeName by remember { mutableStateOf("") }
    var regBranchCode by remember { mutableStateOf("CSE") }
    var regSemester by remember { mutableStateOf(5) }
    var regRollNumber by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regConfirmPassword by remember { mutableStateOf("") }
    var regPasswordVisible by remember { mutableStateOf(false) }

    // Admin fields (empty by default - must be entered manually)
    var adminEmail by remember { mutableStateOf("") }
    var adminPassword by remember { mutableStateOf("") }
    var adminPasswordVisible by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("login_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App Branding Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(IndigoPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "Logo",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Text(
                    text = "AKTU StudyAI",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Unified Portal • Session 2026–2027",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            // Role Selector Tab (Student vs Admin)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    TabRow(
                        selectedTabIndex = selectedRoleTab,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        indicator = {},
                        divider = {},
                        modifier = Modifier.clip(RoundedCornerShape(10.dp))
                    ) {
                        Tab(
                            selected = selectedRoleTab == 0,
                            onClick = {
                                selectedRoleTab = 0
                                errorMessage = null
                                successMessage = null
                            },
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.School, null, modifier = Modifier.size(16.dp))
                                    Text("Student Portal", fontWeight = FontWeight.Bold)
                                }
                            },
                            modifier = Modifier.testTag("tab_student_login")
                        )

                        Tab(
                            selected = selectedRoleTab == 1,
                            onClick = {
                                selectedRoleTab = 1
                                errorMessage = null
                                successMessage = null
                            },
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.AdminPanelSettings, null, modifier = Modifier.size(16.dp))
                                    Text("Admin Portal", fontWeight = FontWeight.Bold)
                                }
                            },
                            modifier = Modifier.testTag("tab_admin_login")
                        )
                    }

                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "⚠️ $errorMessage",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    if (successMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SuccessGreen.copy(alpha = 0.15f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "✓ $successMessage",
                                color = SuccessGreen,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // TAB 0: STUDENT PORTAL (CREATE ACCOUNT OR SIGN IN)
                    if (selectedRoleTab == 0) {
                        // Segmented control between "Create Account" and "Sign In"
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Button(
                                    onClick = {
                                        isSignUpMode = true
                                        errorMessage = null
                                        successMessage = null
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSignUpMode) IndigoPrimary else Color.Transparent,
                                        contentColor = if (isSignUpMode) Color.White else MaterialTheme.colorScheme.onSurface
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Create Account", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        isSignUpMode = false
                                        errorMessage = null
                                        successMessage = null
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (!isSignUpMode) IndigoPrimary else Color.Transparent,
                                        contentColor = if (!isSignUpMode) Color.White else MaterialTheme.colorScheme.onSurface
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Login, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Sign In", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (isSignUpMode) {
                            // STUDENT ACCOUNT CREATION (REGISTRATION)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Info, null, tint = IndigoPrimary, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "Everyone has to create an account first to access notes, syllabus, and study progress.",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }

                            Text(
                                "Create New Student Account",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )

                            OutlinedTextField(
                                value = regFullName,
                                onValueChange = {
                                    regFullName = it
                                    errorMessage = null
                                },
                                label = { Text("Full Name *") },
                                placeholder = { Text("e.g. Rahul Sharma") },
                                leadingIcon = { Icon(Icons.Default.Person, null) },
                                modifier = Modifier.fillMaxWidth().testTag("reg_name_input"),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = regEmail,
                                onValueChange = {
                                    regEmail = it
                                    errorMessage = null
                                },
                                label = { Text("Email Address *") },
                                placeholder = { Text("e.g. rahul@aktu.ac.in") },
                                leadingIcon = { Icon(Icons.Default.Email, null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                modifier = Modifier.fillMaxWidth().testTag("reg_email_input"),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = regCollegeName,
                                onValueChange = {
                                    regCollegeName = it
                                    errorMessage = null
                                },
                                label = { Text("AKTU College / Institute Name *") },
                                placeholder = { Text("e.g. Galgotias / AKGEC / JSS Noida") },
                                leadingIcon = { Icon(Icons.Default.AccountBalance, null) },
                                modifier = Modifier.fillMaxWidth().testTag("reg_college_input"),
                                singleLine = true
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = regBranchCode,
                                    onValueChange = {
                                        regBranchCode = it
                                        errorMessage = null
                                    },
                                    label = { Text("Branch Code *") },
                                    placeholder = { Text("CSE / IT / ECE") },
                                    modifier = Modifier.weight(1f).testTag("reg_branch_input"),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = regSemester.toString(),
                                    onValueChange = {
                                        regSemester = it.toIntOrNull()?.coerceIn(1, 8) ?: 5
                                        errorMessage = null
                                    },
                                    label = { Text("Semester (1-8)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f).testTag("reg_semester_input"),
                                    singleLine = true
                                )
                            }

                            OutlinedTextField(
                                value = regRollNumber,
                                onValueChange = {
                                    regRollNumber = it
                                    errorMessage = null
                                },
                                label = { Text("University Roll Number *") },
                                placeholder = { Text("e.g. 2300970100085") },
                                leadingIcon = { Icon(Icons.Default.Badge, null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth().testTag("reg_roll_input"),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = regPassword,
                                onValueChange = {
                                    regPassword = it
                                    errorMessage = null
                                },
                                label = { Text("Create Password *") },
                                leadingIcon = { Icon(Icons.Default.Lock, null) },
                                visualTransformation = if (regPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { regPasswordVisible = !regPasswordVisible }) {
                                        Icon(if (regPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("reg_password_input"),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = regConfirmPassword,
                                onValueChange = {
                                    regConfirmPassword = it
                                    errorMessage = null
                                },
                                label = { Text("Confirm Password *") },
                                leadingIcon = { Icon(Icons.Default.LockReset, null) },
                                visualTransformation = if (regPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth().testTag("reg_confirm_password_input"),
                                singleLine = true
                            )

                            Button(
                                onClick = {
                                    if (regFullName.isBlank()) {
                                        errorMessage = "Please enter your full name."
                                        return@Button
                                    }
                                    if (regEmail.isBlank() || !regEmail.contains("@")) {
                                        errorMessage = "Please enter a valid email address."
                                        return@Button
                                    }
                                    if (regCollegeName.isBlank()) {
                                        errorMessage = "Please enter your AKTU college name."
                                        return@Button
                                    }
                                    if (regRollNumber.isBlank()) {
                                        errorMessage = "Please enter your university roll number."
                                        return@Button
                                    }
                                    if (regPassword.length < 4) {
                                        errorMessage = "Password must be at least 4 characters long."
                                        return@Button
                                    }
                                    if (regPassword != regConfirmPassword) {
                                        errorMessage = "Passwords do not match. Please re-enter."
                                        return@Button
                                    }

                                    val newAccount = StudentAccount(
                                        fullName = regFullName.trim(),
                                        email = regEmail.trim(),
                                        collegeName = regCollegeName.trim(),
                                        branch = if (regBranchCode.trim().uppercase() == "CSE") "Computer Science & Engineering" else "Engineering (${regBranchCode.trim().uppercase()})",
                                        branchCode = regBranchCode.trim().uppercase().ifBlank { "CSE" },
                                        semester = regSemester,
                                        rollNumber = regRollNumber.trim(),
                                        passwordHash = regPassword
                                    )

                                    when (val result = accountManager.registerAccount(newAccount)) {
                                        is UserAccountManager.RegisterResult.Error -> {
                                            errorMessage = result.message
                                        }
                                        is UserAccountManager.RegisterResult.Success -> {
                                            val profile = result.account.toStudentProfile(isLoggedIn = true)
                                            onLoginSuccess(profile, false)
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("student_register_btn")
                            ) {
                                Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Create Account & Enter Dashboard", fontWeight = FontWeight.Bold)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                TextButton(onClick = {
                                    isSignUpMode = false
                                    errorMessage = null
                                    successMessage = null
                                }) {
                                    Text("Already created an account? Sign In")
                                }
                            }
                        } else {
                            // STUDENT LOGIN FORM (SIGN IN)
                            Text(
                                "Sign In to Your Account",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )

                            if (!hasRegisteredAccounts.value) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            "No student accounts found on this device.",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            "Everyone has to create an account first to log in.",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        TextButton(
                                            onClick = { isSignUpMode = true },
                                            modifier = Modifier.align(Alignment.End)
                                        ) {
                                            Text("Create Account Now →", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = studentEmailOrRoll,
                                onValueChange = {
                                    studentEmailOrRoll = it
                                    errorMessage = null
                                },
                                label = { Text("Registered Email or Roll Number") },
                                placeholder = { Text("Enter your registered email or roll no.") },
                                leadingIcon = { Icon(Icons.Default.Email, null) },
                                modifier = Modifier.fillMaxWidth().testTag("student_email_input"),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = studentPassword,
                                onValueChange = {
                                    studentPassword = it
                                    errorMessage = null
                                },
                                label = { Text("Password") },
                                placeholder = { Text("Enter your account password") },
                                leadingIcon = { Icon(Icons.Default.Lock, null) },
                                visualTransformation = if (studentPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { studentPasswordVisible = !studentPasswordVisible }) {
                                        Icon(if (studentPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("student_password_input"),
                                singleLine = true
                            )

                            Button(
                                onClick = {
                                    if (studentEmailOrRoll.isBlank() || studentPassword.isBlank()) {
                                        errorMessage = "Please enter your registered email/roll number and password."
                                        return@Button
                                    }

                                    when (val loginResult = accountManager.loginStudent(studentEmailOrRoll, studentPassword)) {
                                        is UserAccountManager.LoginResult.AccountNotFound -> {
                                            errorMessage = loginResult.message
                                        }
                                        is UserAccountManager.LoginResult.WrongPassword -> {
                                            errorMessage = loginResult.message
                                        }
                                        is UserAccountManager.LoginResult.Success -> {
                                            val profile = loginResult.account.toStudentProfile(isLoggedIn = true)
                                            onLoginSuccess(profile, false)
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("student_login_btn")
                            ) {
                                Icon(Icons.Default.Login, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Sign In to Student Dashboard", fontWeight = FontWeight.Bold)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                TextButton(onClick = {
                                    isSignUpMode = true
                                    errorMessage = null
                                    successMessage = null
                                }) {
                                    Text("Don't have an account yet? Create Account")
                                }
                            }
                        }
                    } else {
                        // TAB 1: ADMIN LOGIN
                        // Security Warning Banner
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFEF3C7),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Security,
                                        contentDescription = "Security",
                                        tint = Color(0xFFD97706),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Official Administrator Portal",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF92400E)
                                        )
                                    )
                                }
                                Text(
                                    text = "Restricted University Administrator Portal. Only authorized personnel who know the official administrator credentials may enter to modify curriculum, syllabus, and study notes.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color(0xFF92400E),
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }

                        Text(
                            text = "Enter Administrator Credentials Manually",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )

                        OutlinedTextField(
                            value = adminEmail,
                            onValueChange = {
                                adminEmail = it
                                errorMessage = null
                            },
                            label = { Text("Administrator Email") },
                            placeholder = { Text("Enter official administrator email") },
                            leadingIcon = { Icon(Icons.Default.AccountBalance, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth().testTag("admin_email_input"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = adminPassword,
                            onValueChange = {
                                adminPassword = it
                                errorMessage = null
                            },
                            label = { Text("Administrator Password") },
                            placeholder = { Text("Enter administrator password") },
                            leadingIcon = { Icon(Icons.Default.Key, null) },
                            visualTransformation = if (adminPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { adminPasswordVisible = !adminPasswordVisible }) {
                                    Icon(if (adminPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("admin_password_input"),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                val enteredEmail = adminEmail.trim()
                                if (enteredEmail.isBlank() || adminPassword.isBlank()) {
                                    errorMessage = "Please manually enter both your administrator email and password."
                                    return@Button
                                }

                                val isEmailAuthorized = enteredEmail.equals(OFFICIAL_ADMIN_EMAIL, ignoreCase = true)
                                val isPasswordCorrect = adminPassword == OFFICIAL_ADMIN_PASSWORD

                                if (!isEmailAuthorized) {
                                    errorMessage = "Access Denied: The entered email does not have administrator privileges. Please sign in with your student account."
                                } else if (!isPasswordCorrect) {
                                    errorMessage = "Access Denied: Incorrect administrator password. Please check your credentials."
                                } else {
                                    // SUCCESSFUL ADMIN LOGIN
                                    val adminProfile = (currentProfile ?: StudentProfile()).copy(
                                        fullName = "Bhavya Bhati (Admin)",
                                        email = OFFICIAL_ADMIN_EMAIL,
                                        isLoggedIn = true,
                                        isAdmin = true
                                    )
                                    onLoginSuccess(adminProfile, true)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_login_btn")
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Login to Admin Dashboard", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
