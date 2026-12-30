package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TaskUtils
import com.example.ui.theme.LocalSnapColors

private const val SUPPORT_PHONE = "07807898421"

@Composable
fun AuthPortalScreen(
    isDark: Boolean,
    authError: String?,
    savedCompaniesCount: Int,
    onToggleTheme: () -> Unit,
    onLogin: (username: String, password: String) -> Unit,
    onRegisterTrial: (companyName: String, adminName: String, username: String, password: String, phone: String) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    val context = LocalContext.current
    var isTrialMode by remember { mutableStateOf(false) }

    // Login state
    var loginUser by remember { mutableStateOf("") }
    var loginPass by remember { mutableStateOf("") }
    var showLoginPass by remember { mutableStateOf(false) }

    // Trial register state
    var companyName by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var regUser by remember { mutableStateOf("") }
    var regPass by remember { mutableStateOf("") }
    var showRegPass by remember { mutableStateOf(false) }
    var regPhone by remember { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(c.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar matching both screenshots ("الوضع النهاري" & DB status badge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onToggleTheme,
                    shape = RoundedCornerShape(10.dp),
                    color = c.surface,
                    border = BorderStroke(1.dp, c.border),
                    modifier = Modifier.testTag("auth_theme_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = null,
                            tint = c.yellow,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isDark) "الوضع النهاري" else "الوضع الليلي",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = c.yellow
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = c.surface,
                    border = BorderStroke(1.dp, c.border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = c.cyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "داتا بيس ($savedCompaniesCount)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = c.cyan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Brand Logo + Title + Subtitle (matching both screenshots)
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(c.blue, c.indigo))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Wifi,
                    contentDescription = "SnapTask",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "SnapTask",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = c.textPrimary
                )
                Text(
                    text = "بوابة تسجيل الدخول الموحدة لإدارة الشركات، المهام الميدانية، المتابعة والمخزن",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 320.dp)
                )
            }

            // Animated Switch between Login & Trial Registration
            AnimatedContent(
                targetState = isTrialMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "auth_mode_switch",
                modifier = Modifier.widthIn(max = 440.dp)
            ) { trial ->
                if (!trial) {
                    // Login Card (Screenshot dc36ee40)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = c.surface,
                        border = BorderStroke(1.dp, c.border)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AuthInputField(
                                value = loginUser,
                                onValueChange = { loginUser = it; onClearError() },
                                label = "اسم المستخدم",
                                placeholder = "أدخل اسم المستخدم",
                                leadingIcon = Icons.Default.Person,
                                modifier = Modifier.testTag("login_username_input")
                            )

                            AuthInputField(
                                value = loginPass,
                                onValueChange = { loginPass = it; onClearError() },
                                label = "كلمة المرور",
                                placeholder = "••••••••",
                                leadingIcon = Icons.Default.Lock,
                                isPassword = true,
                                showPassword = showLoginPass,
                                onTogglePassword = { showLoginPass = !showLoginPass },
                                modifier = Modifier.testTag("login_password_input")
                            )

                            if (authError != null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = c.rose.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, c.rose.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = authError,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = c.rose,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            // Blue-Indigo Gradient Login CTA
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.horizontalGradient(listOf(c.blue, c.indigo)))
                                    .clickable { onLogin(loginUser, loginPass) }
                                    .testTag("login_submit_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "تسجيل الدخول",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            // Outlined Emerald Trial Button
                            Surface(
                                onClick = {
                                    onClearError()
                                    isTrialMode = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = c.emerald.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, c.emerald.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("go_to_trial_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = c.emerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = "إنشاء حساب تجريبي لمدة أسبوع",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = c.emerald
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Trial Registration Card (Screenshot 9ba6f5ac)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = c.surface,
                        border = BorderStroke(1.dp, c.emerald.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Header row with sparkle badge & back link
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(c.emerald.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = c.emerald,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "حساب تجريبي مجاني (لمدة أسبوع)",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = c.textPrimary
                                        )
                                        Text(
                                            text = "جرّب SnapTask لمدة 7 أيام فوراً (حتى 3 موظفين من غير حساب المدير)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.textSecondary
                                        )
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        onClearError()
                                        isTrialMode = false
                                    },
                                    modifier = Modifier.testTag("trial_back_button")
                                ) {
                                    Text("رجوع", color = c.textSecondary, style = MaterialTheme.typography.labelMedium)
                                }
                            }

                            AuthInputField(
                                value = companyName,
                                onValueChange = { companyName = it; onClearError() },
                                label = "اسم الشركة",
                                requiredMark = true,
                                placeholder = "مثال: شركة النخبة للإنترنت",
                                leadingIcon = Icons.Default.Business,
                                modifier = Modifier.testTag("trial_company_input")
                            )

                            AuthInputField(
                                value = fullName,
                                onValueChange = { fullName = it; onClearError() },
                                label = "الاسم الكامل",
                                requiredMark = true,
                                placeholder = "اسم مدير الحساب",
                                leadingIcon = Icons.Default.Person,
                                modifier = Modifier.testTag("trial_fullname_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AuthInputField(
                                    value = regUser,
                                    onValueChange = { regUser = it; onClearError() },
                                    label = "اسم المستخدم",
                                    requiredMark = true,
                                    placeholder = "company_admin",
                                    modifier = Modifier.weight(1f).testTag("trial_username_input")
                                )
                                AuthInputField(
                                    value = regPass,
                                    onValueChange = { regPass = it; onClearError() },
                                    label = "كلمة المرور",
                                    requiredMark = true,
                                    placeholder = "••••••••",
                                    isPassword = true,
                                    showPassword = showRegPass,
                                    onTogglePassword = { showRegPass = !showRegPass },
                                    modifier = Modifier.weight(1f).testTag("trial_password_input")
                                )
                            }

                            AuthInputField(
                                value = regPhone,
                                onValueChange = { regPhone = it; onClearError() },
                                label = "رقم الهاتف",
                                requiredMark = true,
                                placeholder = "07701234567",
                                leadingIcon = Icons.Default.Phone,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.testTag("trial_phone_input")
                            )

                            if (authError != null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = c.rose.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, c.rose.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = authError,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = c.rose,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            // Emerald Create Trial Button
                            Surface(
                                onClick = {
                                    onRegisterTrial(companyName, fullName, regUser, regPass, regPhone)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = c.emerald,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("trial_submit_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF052E16), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = "إنشاء الحساب التجريبي",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF052E16)
                                    )
                                }
                            }

                            TextButton(
                                onClick = {
                                    onClearError()
                                    isTrialMode = false
                                },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    text = "لدي حساب بالفعل — العودة لتسجيل الدخول",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            // 3 Feature Highlights Row (matching both screenshots)
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 440.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FeatureHighlightTile(
                    icon = Icons.Default.Schedule,
                    tint = c.blue,
                    text = "توثيق وقت الإرسال والقبول والإنجاز",
                    modifier = Modifier.weight(1f)
                )
                FeatureHighlightTile(
                    icon = Icons.Default.Call,
                    tint = c.emerald,
                    text = "اتصال ورسائل واتساب مسبقة الصياغة",
                    modifier = Modifier.weight(1f)
                )
                FeatureHighlightTile(
                    icon = Icons.Default.CalendarMonth,
                    tint = c.purple,
                    text = "حفظ السجلات لأسبوع وحذف تلقائي",
                    modifier = Modifier.weight(1f)
                )
            }

            // Subscription Pricing Card (matching both screenshots)
            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 440.dp),
                shape = RoundedCornerShape(18.dp),
                color = c.surface,
                border = BorderStroke(1.dp, c.border)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.emerald.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.CreditCard, contentDescription = null, tint = c.emerald, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = "أسعار الاشتراكات",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = c.textPrimary
                            )
                        }
                        Text(
                            text = "باقات SnapTask",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.textMuted
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PricingTile("شهر واحد", "20,000 د.ع", Modifier.weight(1f))
                        PricingTile("ستة أشهر", "50,000 د.ع", Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PricingTile("سنة واحدة", "100,000 د.ع", Modifier.weight(1f))
                        PricingTile("ثلاث سنوات", "250,000 د.ع", Modifier.weight(1f))
                    }

                    // Contact & Subscribe Footer
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = c.background.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, c.border.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(c.blue.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Phone, contentDescription = null, tint = c.blue, modifier = Modifier.size(16.dp))
                                }
                                Column {
                                    Text(
                                        text = "للاشتراك والتواصل",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = c.textSecondary
                                    )
                                    Text(
                                        text = SUPPORT_PHONE,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = c.textPrimary
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    onClick = { TaskUtils.openDialer(context, SUPPORT_PHONE) },
                                    shape = RoundedCornerShape(9.dp),
                                    color = c.blue,
                                    modifier = Modifier.testTag("support_call_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Call, contentDescription = "اتصال", tint = Color.White, modifier = Modifier.size(14.dp))
                                        Text("اتصال", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                    }
                                }

                                Surface(
                                    onClick = {
                                        TaskUtils.openWhatsApp(context, SUPPORT_PHONE, "مرحباً، أرغب بالاشتراك في باقات تطبيق SnapTask.")
                                    },
                                    shape = RoundedCornerShape(9.dp),
                                    color = c.emerald,
                                    modifier = Modifier.testTag("support_whatsapp_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Message, contentDescription = "واتساب", tint = Color.White, modifier = Modifier.size(14.dp))
                                        Text("واتساب", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AuthInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    requiredMark: Boolean = false,
    isPassword: Boolean = false,
    showPassword: Boolean = false,
    onTogglePassword: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val c = LocalSnapColors.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = c.textPrimary
            )
            if (requiredMark) {
                Text("*", color = c.rose, style = MaterialTheme.typography.labelMedium)
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted
                )
            },
            leadingIcon = if (leadingIcon != null) {
                {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = c.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else null,
            trailingIcon = if (isPassword && onTogglePassword != null) {
                {
                    IconButton(onClick = onTogglePassword) {
                        Icon(
                            imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (showPassword) "إخفاء كلمة المرور" else "إظهار كلمة المرور",
                            tint = c.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !showPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = if (isPassword) KeyboardOptions(keyboardType = KeyboardType.Password) else keyboardOptions,
            singleLine = true,
            shape = RoundedCornerShape(11.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = c.background.copy(alpha = 0.72f),
                unfocusedContainerColor = c.background.copy(alpha = 0.6f),
                focusedBorderColor = c.blue,
                unfocusedBorderColor = c.border,
                focusedTextColor = c.textPrimary,
                unfocusedTextColor = c.textPrimary,
                cursorColor = c.blue
            ),
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun FeatureHighlightTile(
    icon: ImageVector,
    tint: Color,
    text: String,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = c.surface,
        border = BorderStroke(1.dp, c.border)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = c.textSecondary,
                textAlign = TextAlign.Center,
                minLines = 2
            )
        }
    }
}

@Composable
private fun PricingTile(
    duration: String,
    price: String,
    modifier: Modifier = Modifier
) {
    val c = LocalSnapColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(11.dp),
        color = c.background.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, c.border.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = duration,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = c.textPrimary
            )
            Text(
                text = price,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = c.emerald
            )
        }
    }
}
