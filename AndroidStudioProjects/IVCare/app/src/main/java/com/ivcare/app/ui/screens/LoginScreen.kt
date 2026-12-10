package com.ivcare.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivcare.app.data.model.UserRole
import com.ivcare.app.ui.theme.HospitalBlue
import com.ivcare.app.ui.theme.HospitalBlueDark
import com.ivcare.app.ui.theme.HospitalBlueLight
import com.ivcare.app.ui.theme.SoftBlueBackground
import com.ivcare.app.ui.theme.SoftBlueContainer
import com.ivcare.app.ui.theme.TextPrimary
import com.ivcare.app.ui.theme.TextSecondary

@Composable
fun LoginScreen(
    selectedRole: UserRole,
    onRoleSelected: (UserRole) -> Unit,
    onLoginSubmitted: (email: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SoftBlueBackground)
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        // IV Care Heart + Droplet Logo
        IVCareLogoIcon(modifier = Modifier.size(100.dp))

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "IV Care",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp
            ),
            color = HospitalBlueDark
        )

        Text(
            text = "Smart IV Monitoring System",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Care. Monitor. Be Alert.",
            style = MaterialTheme.typography.bodyMedium,
            color = HospitalBlue
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Nurse / Family Role Pill Selector
        Surface(
            color = SoftBlueContainer,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val isNurse = selectedRole == UserRole.NURSE
                Surface(
                    color = if (isNurse) HospitalBlue else Color.Transparent,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onRoleSelected(UserRole.NURSE) }
                ) {
                    Text(
                        text = "Nurse",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (isNurse) Color.White else TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }

                val isFamily = selectedRole == UserRole.FAMILY
                Surface(
                    color = if (isFamily) HospitalBlue else Color.Transparent,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onRoleSelected(UserRole.FAMILY) }
                ) {
                    Text(
                        text = "Family",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (isFamily) Color.White else TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Email Input Field
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = { Text("Email / Username", color = TextSecondary) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = HospitalBlue
                )
            },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = HospitalBlue,
                unfocusedBorderColor = Color.White
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Password Input Field
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = { Text("Password", color = TextSecondary) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = HospitalBlue
                )
            },
            trailingIcon = {
                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                    Icon(
                        imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Toggle Password",
                        tint = TextSecondary
                    )
                }
            },
            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = HospitalBlue,
                unfocusedBorderColor = Color.White
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Login Button
        Button(
            onClick = { onLoginSubmitted(email) },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HospitalBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = "Login",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = { }) {
            Text(
                text = "Forgot Password?",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = HospitalBlue
            )
        }

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(24.dp))

        // Hospital Skyline Illustration at bottom
        HospitalSkylineVector(modifier = Modifier.fillMaxWidth().height(80.dp))
    }
}

@Composable
fun IVCareLogoIcon(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Soft outer shadow/glow
            drawCircle(
                color = SoftBlueContainer,
                radius = width / 2f
            )

            // Heart Path
            val path = Path().apply {
                moveTo(width * 0.5f, height * 0.75f)
                cubicTo(
                    width * 0.15f, height * 0.55f,
                    width * 0.05f, height * 0.3f,
                    width * 0.25f, height * 0.15f
                )
                cubicTo(
                    width * 0.4f, height * 0.05f,
                    width * 0.5f, height * 0.25f,
                    width * 0.5f, height * 0.25f
                )
                cubicTo(
                    width * 0.5f, height * 0.25f,
                    width * 0.6f, height * 0.05f,
                    width * 0.75f, height * 0.15f
                )
                cubicTo(
                    width * 0.95f, height * 0.3f,
                    width * 0.85f, height * 0.55f,
                    width * 0.5f, height * 0.75f
                )
                close()
            }
            drawPath(path = path, color = HospitalBlue)

            // ECG Line across heart
            val ecgPath = Path().apply {
                moveTo(width * 0.2f, height * 0.45f)
                lineTo(width * 0.38f, height * 0.45f)
                lineTo(width * 0.44f, height * 0.25f)
                lineTo(width * 0.52f, height * 0.65f)
                lineTo(width * 0.58f, height * 0.38f)
                lineTo(width * 0.64f, height * 0.45f)
                lineTo(width * 0.8f, height * 0.45f)
            }
            drawPath(
                path = ecgPath,
                color = Color.White,
                style = Stroke(width = 3.dp.toPx())
            )
        }
    }
}

@Composable
fun HospitalSkylineVector(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft hospital building silhouettes
        drawRect(
            color = SoftBlueContainer,
            topLeft = Offset(w * 0.2f, h * 0.2f),
            size = androidx.compose.ui.geometry.Size(w * 0.6f, h * 0.8f)
        )
        drawRect(
            color = HospitalBlueLight.copy(alpha = 0.2f),
            topLeft = Offset(w * 0.35f, h * 0.1f),
            size = androidx.compose.ui.geometry.Size(w * 0.3f, h * 0.9f)
        )
    }
}
