package com.vyro.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LoginBackground = Color(0xFF080A09)
private val LoginSurface = Color(0xFF14251E)
private val LoginGreen = Color(0xFF36745C)
private val LoginText = Color.White
private val LoginMuted = Color(0xFFA5AEA9)
private val LoginError = Color(0xFFFF7777)
private val LoginUsernameRegex = Regex("^[A-Za-z][A-Za-z0-9_]{4,31}\$")

@Composable
fun LoginScreen(
    onLoginSuccess: (ApiClient.LoginResult) -> Unit
) {
    var isRegisterMode by remember { mutableStateOf(false) }

    var phone by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    fun login() {
        val cleanPhone = phone.trim()

        if (cleanPhone.isBlank() || password.isBlank()) {
            error = "شماره تلفن و رمز عبور را وارد کن"
            return
        }

        loading = true
        error = ""

        ApiClient.login(
            cleanPhone,
            password
        ) { result ->
            loading = false

            result.onSuccess { account ->
                onLoginSuccess(account)
            }

            result.onFailure {
                error = it.message ?: "ورود ناموفق بود"
            }
        }
    }

    fun register() {
        val cleanPhone = phone.trim()
        val cleanDisplayName = displayName.trim()

        if (
            cleanDisplayName.isBlank() ||
            cleanPhone.isBlank() ||
            password.isBlank()
        ) {
            error = "تمام فیلدها را تکمیل کن"
            return
        }

        if (password.length < 8) {
            error = "رمز عبور باید حداقل ۸ کاراکتر باشد"
            return
        }

        // نام کاربری اختیاری است؛ اگر نوشته شده باید معتبر باشد
        val cleanUsername = username.trim().removePrefix("@")

        if (cleanUsername.isNotEmpty() && !LoginUsernameRegex.matches(cleanUsername)) {
            error = "نام کاربری باید ۵ تا ۳۲ نویسه، انگلیسی و بدون فاصله باشد و با حرف شروع شود."
            return
        }

        loading = true
        error = ""

        ApiClient.register(
            cleanPhone,
            cleanDisplayName,
            password,
            cleanUsername
        ) { result ->

            result.onSuccess {
                // پس از ثبت‌نام، ورود خودکار انجام می‌شود
                ApiClient.login(
                    cleanPhone,
                    password
                ) { loginResult ->

                    loading = false

                    loginResult.onSuccess { account ->
                        onLoginSuccess(account)
                    }

                    loginResult.onFailure {
                        error = "حساب ساخته شد؛ لطفاً دوباره وارد شو"
                        isRegisterMode = false
                    }
                }
            }

            result.onFailure {
                loading = false
                error = it.message ?: "ثبت‌نام ناموفق بود"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(Color(0xFF0E1A15), LoginBackground)
                )
            )
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 26.dp)
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "VYRO",
            color = LoginText,
            fontSize = 43.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 3.sp
        )

        Text(
            text = "CHAT",
            color = LoginGreen,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 7.sp
        )

        Spacer(modifier = Modifier.height(42.dp))

        Text(
            text = localizedText(if (isRegisterMode) {
                "ساخت حساب کاربری"
            } else {
                "ورود به حساب کاربری"
            }),
            color = LoginText,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(9.dp))

        Text(
            text = localizedText(if (isRegisterMode) {
                "به دنیای VYRO خوش اومدی"
            } else {
                "برای ادامه وارد حساب خودت شو"
            }),
            color = LoginMuted,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        if (isRegisterMode) {
            LoginInput(
                value = displayName,
                onValueChange = {
                    displayName = it
                    error = ""
                },
                placeholder = "نام نمایشی",
                keyboardType = KeyboardType.Text
            )

            Spacer(modifier = Modifier.height(13.dp))

            LoginInput(
                value = username,
                onValueChange = {
                    username = it.replace(" ", "")
                    error = ""
                },
                placeholder = "نام کاربری (اختیاری)",
                keyboardType = KeyboardType.Text
            )

            Spacer(modifier = Modifier.height(13.dp))
        }

        LoginInput(
            value = phone,
            onValueChange = {
                phone = it
                error = ""
            },
            placeholder = "شماره تلفن همراه",
            keyboardType = KeyboardType.Phone
        )

        Spacer(modifier = Modifier.height(13.dp))

        LoginInput(
            value = password,
            onValueChange = {
                password = it
                error = ""
            },
            placeholder = "رمز عبور",
            keyboardType = KeyboardType.Password,
            password = true
        )

        Spacer(modifier = Modifier.height(18.dp))

        if (error.isNotBlank()) {
            Text(
                text = localizedText(error),
                color = LoginError,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        listOf(Color(0xFF3F8A6D), Color(0xFF2D6451))
                    )
                )
                .clickable(
                    enabled = !loading
                ) {
                    if (isRegisterMode) {
                        register()
                    } else {
                        login()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (loading) {
                CircularProgressIndicator(
                    color = LoginText,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(23.dp)
                )
            } else {
                Text(
                    text = localizedText(if (isRegisterMode) {
                        "ساخت حساب و ورود"
                    } else {
                        "ورود"
                    }),
                    color = LoginText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(21.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = localizedText(if (isRegisterMode) {
                    "قبلاً حساب ساختی؟ "
                } else {
                    "حساب کاربری نداری؟ "
                }),
                color = LoginMuted,
                fontSize = 13.sp
            )

            Text(
                text = localizedText(if (isRegisterMode) {
                    "وارد شو"
                } else {
                    "ثبت‌نام کن"
                }),
                color = LoginGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(
                    enabled = !loading
                ) {
                    isRegisterMode = !isRegisterMode
                    error = ""
                }
            )
        }

        Spacer(modifier = Modifier.height(35.dp))
    }
}

@Composable
private fun LoginInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    password: Boolean = false
) {
    BasicTextField(
        cursorBrush = SolidColor(Color.White),
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(
                LoginSurface,
                RoundedCornerShape(18.dp)
            )
            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(18.dp))
            .padding(horizontal = 17.dp),
        singleLine = true,
        textStyle = TextStyle(
                            textDirection = androidx.compose.ui.text.style.TextDirection.ContentOrRtl,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Start,
            color = LoginText,
            fontSize = 14.sp,
        ),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        visualTransformation = if (password) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = fieldAlign(value)
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = localizedText(placeholder),
                        color = LoginMuted,
                        fontSize = 13.sp
                    )
                }

                innerTextField()
            }
        }
    )
}
