package com.example.spendwise.ui.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spendwise.AuthViewModel
import com.example.spendwise.R
import com.example.spendwise.ui.theme.*
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.GoogleAuthProvider

@Composable
fun AuthScreen(viewModel: AuthViewModel, onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    var phoneNumber by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var isOtpSent by remember { mutableStateOf(false) }
    val isLoading by viewModel.loading.collectAsState()

    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestEmail()
        .requestIdToken(context.getString(R.string.default_web_client_id)) // Requires google-services.json
        .build()

    val googleSignInClient = GoogleSignIn.getClient(context, gso)

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)!!
                val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                viewModel.signInWithCredential(credential, onAuthSuccess)
            } catch (e: ApiException) {
                e.printStackTrace()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Logo and Title
        Image(
            painter = painterResource(id = R.drawable.ic_spendwise_logo),
            contentDescription = "Logo",
            modifier = Modifier.size(100.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Welcome to SpendWise",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextColor
        )
        Text(
            text = "Manage your expenses smartly",
            fontSize = 14.sp,
            color = Text2Color
        )

        Spacer(modifier = Modifier.height(48.dp))

        if (!isOtpSent) {
            // Phone Number Input
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { if (it.all { char -> char.isDigit() } && it.length <= 10) phoneNumber = it },
                label = { Text("Phone Number", color = Text2Color) },
                placeholder = { Text("Enter 10 digit number", color = Text3Color) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = AccentColor) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentColor,
                    unfocusedBorderColor = Bg3Color,
                    focusedTextColor = TextColor,
                    unfocusedTextColor = TextColor,
                    cursorColor = AccentColor
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { 
                    if (phoneNumber.length == 10) {
                        isOtpSent = true 
                    }
                },
                enabled = phoneNumber.length == 10,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentColor)
            ) {
                Text("Send OTP", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            // OTP Input
            Text(
                text = "Enter OTP sent to +91 $phoneNumber",
                fontSize = 14.sp,
                color = Text2Color,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = otpCode,
                onValueChange = { if (it.all { char -> char.isDigit() } && it.length <= 6) otpCode = it },
                label = { Text("OTP Code", color = Text2Color) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentColor,
                    unfocusedBorderColor = Bg3Color,
                    focusedTextColor = TextColor,
                    unfocusedTextColor = TextColor
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { 
                    if (otpCode.length == 6) {
                        // For Phone Auth, you'd usually verify the OTP with Firebase Phone Auth
                        // For now, we'll just simulate success
                        onAuthSuccess() 
                    }
                },
                enabled = otpCode.length == 6,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentColor)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Verify & Continue", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            TextButton(onClick = { isOtpSent = false; otpCode = "" }) {
                Text("Change Phone Number", color = AccentColor)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = Bg3Color)
            Text("  OR  ", color = Text3Color, fontSize = 12.sp)
            HorizontalDivider(modifier = Modifier.weight(1f), color = Bg3Color)
        }
        Spacer(modifier = Modifier.height(24.dp))

        // Google Sign In Button
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clickable { launcher.launch(googleSignInClient.signInIntent) },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Bg2Color),
            border = androidx.compose.foundation.BorderStroke(1.dp, Bg3Color)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                   Text("G", color = Color.Black, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("Continue with Google", color = TextColor, fontWeight = FontWeight.Medium)
            }
        }
    }
}
