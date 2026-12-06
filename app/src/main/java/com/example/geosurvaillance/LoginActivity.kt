package com.example.geosurvaillance

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.geosurvaillance.data.SessionManager
import com.example.geosurvaillance.ui.theme.*

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val targetTab = intent.getIntExtra("TARGET_TAB", 0)

        setContent {
            LoginScreenContent(
                defaultEmail = SessionManager.getEmail(this),
                onLoginSuccess = { emailInput ->
                    SessionManager.setLoggedIn(this, true)
                    if (emailInput.isNotBlank() && emailInput != SessionManager.getEmail(this)) {
                        SessionManager.saveProfile(
                            context = this,
                            username = SessionManager.getUsername(this),
                            email = emailInput.trim(),
                            phone = SessionManager.getPhone(this),
                            password = SessionManager.getPassword(this)
                        )
                    }
                    val intent = Intent(this, MainActivity::class.java).apply {
                        putExtra("INITIAL_TAB", targetTab)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                },
                onBackToLanding = {
                    finish()
                }
            )
        }
    }
}

@Composable
fun LoginScreenContent(
    defaultEmail: String,
    onLoginSuccess: (String) -> Unit,
    onBackToLanding: () -> Unit
) {
    var email by remember { mutableStateOf(defaultEmail) }
    var password by remember { mutableStateOf("12345678") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(GeoBgLight)
            .padding(24.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = GeoGreenSoft,
            modifier = Modifier.size(68.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = "Logo GeoSurveillance",
                    tint = GeoGreenPrimary,
                    modifier = Modifier.size(38.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text("Masuk ke GeoSurveillance", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = GeoTextDark)
        Text("Kelola proyek surveilans spasial wilayah", fontSize = 12.5.sp, color = GeoTextMuted)

        Spacer(modifier = Modifier.height(24.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, GeoBorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = null
                    },
                    label = { Text("Email") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Tampilkan Password",
                                tint = GeoTextMuted
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage ?: "",
                        color = Color(0xFFDC2626),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = {
                        when {
                            email.isBlank() || !email.contains("@") -> {
                                errorMessage = "Masukkan alamat email yang valid."
                            }
                            password.length < 6 -> {
                                errorMessage = "Password minimal 6 karakter."
                            }
                            else -> onLoginSuccess(email)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GeoGreenPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text("Masuk", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onBackToLanding,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Kembali ke Beranda Publik", color = GeoTextMuted, fontSize = 12.sp)
                }
            }
        }
    }
}
