package com.wooya.mobile.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.wooya.mobile.R
import com.wooya.mobile.data.LigoSeedData
import com.wooya.mobile.data.model.CountryOption
import com.wooya.mobile.ui.components.LigoAvatar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onVerifyPasswordLogin: suspend (phoneOrId: String, password: String) -> Boolean,
    onResetPassword: suspend (newPassword: String) -> Unit,
    onSignInSuccess: (countryCode: String, phone: String, isNewUser: Boolean) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = OTP, 1 = Password
    var selectedCountry by remember { mutableStateOf(LigoSeedData.countries.first()) }
    var phoneOrId by remember { mutableStateOf("501234567") }
    var generatedOtp by remember { mutableStateOf("123456") }
    var otpCode by remember { mutableStateOf("123456") }
    var otpCooldownSec by remember { mutableIntStateOf(0) }
    var password by remember { mutableStateOf("ligo2026") }
    var authError by remember { mutableStateOf<String?>(null) }
    var showCountrySheet by remember { mutableStateOf(false) }
    var showForgotDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resetSuccessMsg = stringResource(R.string.login_reset_success)

    LaunchedEffect(otpCooldownSec) {
        if (otpCooldownSec > 0) {
            delay(1000L)
            otpCooldownSec -= 1
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.surface)))
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(172.dp).clip(RoundedCornerShape(24.dp))) {
                    Image(painter = painterResource(R.drawable.hero_ligo_banner), contentDescription = stringResource(R.string.app_name), contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.background.copy(alpha = 0.15f), MaterialTheme.colorScheme.background.copy(alpha = 0.85f)))))
                    Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                        Text(stringResource(R.string.login_welcome), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.login_subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(Modifier.height(20.dp))

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf(stringResource(R.string.login_tab_otp), stringResource(R.string.login_tab_password)).forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx; authError = null },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
                            modifier = Modifier.testTag("login_tab_$idx")
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(onClick = { showCountrySheet = true }, modifier = Modifier.height(56.dp).testTag("country_picker_button")) {
                                Text("${selectedCountry.flag} ${selectedCountry.dialCode}")
                                Icon(Icons.Default.ArrowDropDown, contentDescription = stringResource(R.string.login_country_code))
                            }
                            OutlinedTextField(
                                value = phoneOrId,
                                onValueChange = { phoneOrId = it; authError = null },
                                label = { Text(stringResource(R.string.login_phone_hint)) },
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.weight(1f).testTag("login_phone_input")
                            )
                        }

                        if (selectedTab == 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = otpCode,
                                    onValueChange = { otpCode = it.take(6); authError = null },
                                    label = { Text(stringResource(R.string.login_otp_hint)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f).testTag("login_otp_input")
                                )
                                OutlinedButton(
                                    onClick = {
                                        val code = Random.nextInt(100000, 999999).toString()
                                        generatedOtp = code
                                        otpCooldownSec = 60
                                        scope.launch { snackbarHostState.showSnackbar("SMS Code: $code") }
                                    },
                                    enabled = otpCooldownSec == 0,
                                    modifier = Modifier.height(56.dp).testTag("send_otp_button")
                                ) {
                                    Text(if (otpCooldownSec > 0) "${otpCooldownSec}s" else stringResource(R.string.login_send_code))
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it; authError = null },
                                label = { Text(stringResource(R.string.login_password_hint)) },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("login_password_input")
                            )
                            TextButton(onClick = { showForgotDialog = true }, modifier = Modifier.align(Alignment.End).testTag("forgot_password_button")) {
                                Text(stringResource(R.string.login_forgot_password))
                            }
                        }

                        authError?.let { err ->
                            Text(err, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                        }

                        Button(
                            onClick = {
                                if (phoneOrId.trim().length < 5) {
                                    authError = "Please enter a valid phone number or Ligo ID."
                                    return@Button
                                }
                                if (selectedTab == 0) {
                                    if (otpCode.trim() == generatedOtp) {
                                        onSignInSuccess(selectedCountry.dialCode, "${selectedCountry.dialCode} $phoneOrId", true)
                                    } else {
                                        authError = "Incorrect OTP verification code."
                                    }
                                } else {
                                    scope.launch {
                                        val ok = onVerifyPasswordLogin(phoneOrId, password)
                                        if (ok) {
                                            onSignInSuccess(selectedCountry.dialCode, "${selectedCountry.dialCode} $phoneOrId", false)
                                        } else {
                                            authError = "Incorrect password (default: ligo2026)."
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("login_submit_button")
                        ) {
                            Text(stringResource(R.string.login_sign_in), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                OutlinedButton(
                    onClick = { onSignInSuccess(selectedCountry.dialCode, "${selectedCountry.dialCode} $phoneOrId", false) },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("login_guest_button")
                ) {
                    Text(stringResource(R.string.login_quick_guest))
                }
            }
        }
    }

    if (showCountrySheet) {
        ModalBottomSheet(onDismissRequest = { showCountrySheet = false }) {
            LazyColumn(modifier = Modifier.padding(bottom = 24.dp)) {
                items(LigoSeedData.countries) { option: CountryOption ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { selectedCountry = option; showCountrySheet = false }.padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(option.flag, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.width(12.dp))
                        Text(option.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        Text(option.dialCode, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }

    if (showForgotDialog) {
        var resetPhone by remember { mutableStateOf(phoneOrId) }
        var newPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            title = { Text(stringResource(R.string.login_forgot_password)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = resetPhone, onValueChange = { resetPhone = it }, label = { Text(stringResource(R.string.login_phone_hint)) }, singleLine = true)
                    OutlinedTextField(value = newPass, onValueChange = { newPass = it }, label = { Text("New Password (min 6 chars)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPass.length >= 6) {
                            scope.launch {
                                onResetPassword(newPass)
                                password = newPass
                                showForgotDialog = false
                                snackbarHostState.showSnackbar(resetSuccessMsg)
                            }
                        }
                    }
                ) { Text(stringResource(R.string.common_save)) }
            },
            dismissButton = { TextButton(onClick = { showForgotDialog = false }) { Text(stringResource(R.string.common_cancel)) } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserCompleteScreen(
    initialNickname: String,
    initialBio: String,
    onSaveAndContinue: (nickname: String, bio: String, avatarUri: String?, gender: String, birthday: String, interests: List<String>) -> Unit
) {
    var nickname by remember { mutableStateOf(initialNickname) }
    var bio by remember { mutableStateOf(initialBio) }
    var gender by remember { mutableStateOf("Male") }
    var birthday by remember { mutableStateOf("1999-05-14") }
    val selectedInterests = remember { mutableStateListOf("Music", "Party") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) pickedUri = uri
    }

    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 500.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.complete_profile_title), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)

            Box(
                modifier = Modifier.size(92.dp).clip(CircleShape).clickable {
                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }.testTag("onboarding_avatar_picker"),
                contentAlignment = Alignment.Center
            ) {
                LigoAvatar(name = nickname, imageUri = pickedUri?.toString(), size = 92.dp, vipTier = 3)
                Box(modifier = Modifier.align(Alignment.BottomEnd).size(28.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = stringResource(R.string.moments_pick_photo), tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                }
            }

            OutlinedTextField(value = nickname, onValueChange = { nickname = it }, label = { Text(stringResource(R.string.complete_profile_nickname)) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("onboarding_nickname_input"))
            OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text(stringResource(R.string.complete_profile_bio)) }, maxLines = 2, modifier = Modifier.fillMaxWidth().testTag("onboarding_bio_input"))
            OutlinedTextField(value = birthday, onValueChange = { birthday = it }, label = { Text("Birthdate (YYYY-MM-DD • 18+)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Male", "Female", "Other").forEach { g ->
                    FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g) })
                }
            }

            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Select Interests", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LigoSeedData.interestsList.forEach { tag ->
                            val picked = tag in selectedInterests
                            FilterChip(selected = picked, onClick = { if (picked) selectedInterests.remove(tag) else selectedInterests.add(tag) }, label = { Text(tag) })
                        }
                    }
                }
            }

            Button(
                onClick = { onSaveAndContinue(nickname, bio, pickedUri?.toString(), gender, birthday, selectedInterests.toList()) },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("onboarding_save_button")
            ) {
                Text(stringResource(R.string.complete_profile_save))
            }
        }
    }
}
