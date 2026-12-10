package com.ivcare.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivcare.app.data.model.AlertItem
import com.ivcare.app.data.model.AlertType
import com.ivcare.app.data.model.NotificationFilterTab
import com.ivcare.app.ui.components.DemoDataBanner
import com.ivcare.app.ui.theme.HospitalBlue
import com.ivcare.app.ui.theme.SoftBlueBackground
import com.ivcare.app.ui.theme.SoftBlueContainer
import com.ivcare.app.ui.theme.StatusCriticalRed
import com.ivcare.app.ui.theme.StatusNormalGreen
import com.ivcare.app.ui.theme.TextPrimary
import com.ivcare.app.ui.theme.TextSecondary

@Composable
fun NotificationsScreen(
    alerts: List<AlertItem>,
    selectedTab: NotificationFilterTab,
    isDemoMode: Boolean,
    onTabSelected: (NotificationFilterTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredAlerts = alerts.filter { alert ->
        when (selectedTab) {
            NotificationFilterTab.ALL -> true
            NotificationFilterTab.ALERTS -> alert.type == AlertType.ALERT
            NotificationFilterTab.UPDATES -> alert.type == AlertType.UPDATE || alert.type == AlertType.INFO
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SoftBlueBackground)
    ) {
        if (isDemoMode) {
            DemoDataBanner()
        }

        Surface(
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Notifications",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = TextPrimary,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Tabs Header Pill
                Surface(
                    color = SoftBlueContainer,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        NotificationFilterTab.values().forEach { tab ->
                            val isSelected = selectedTab == tab
                            val label = when (tab) {
                                NotificationFilterTab.ALL -> "All"
                                NotificationFilterTab.ALERTS -> "Alerts"
                                NotificationFilterTab.UPDATES -> "Updates"
                            }
                            Surface(
                                color = if (isSelected) HospitalBlue else Color.Transparent,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onTabSelected(tab) }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (isSelected) Color.White else TextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredAlerts, key = { it.id }) { item ->
                NotificationItemCard(alert = item)
            }
        }
    }
}

@Composable
fun NotificationItemCard(alert: AlertItem) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val (bgColor, iconColor, icon) = when (alert.type) {
                AlertType.ALERT -> Triple(Color(0xFFFEE2E2), StatusCriticalRed, Icons.Default.PriorityHigh)
                AlertType.INFO -> Triple(SoftBlueContainer, HospitalBlue, Icons.Default.Info)
                AlertType.UPDATE -> Triple(Color(0xFFDCFCE7), StatusNormalGreen, Icons.Default.Check)
            }

            Surface(
                color = bgColor,
                shape = CircleShape,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alert.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = alert.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Text(
                text = alert.timestamp,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}
