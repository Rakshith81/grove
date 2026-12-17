package com.rakshith.mypersonalos.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rakshith.mypersonalos.ui.theme.Forest
import com.rakshith.mypersonalos.ui.theme.ForestDeep
import com.rakshith.mypersonalos.ui.theme.HeroLine
import com.rakshith.mypersonalos.ui.theme.HeroText
import com.rakshith.mypersonalos.ui.theme.HeroTextMuted
import com.rakshith.mypersonalos.ui.theme.LocalAppDarkTheme
import com.rakshith.mypersonalos.ui.theme.Moss

data class GroveDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val groveMainDestinations = listOf(
    GroveDestination("home", "Home", Icons.Default.Home),
    GroveDestination("readlisten", "Read & Listen", Icons.Default.AutoStories),
    GroveDestination("money", "Money", Icons.Default.AccountBalanceWallet),
    GroveDestination("tasks", "Tasks", Icons.Default.Checklist),
    GroveDestination("fitness", "Fitness", Icons.Default.FitnessCenter),
    GroveDestination("assistant", "Assistant", Icons.Default.AutoAwesome)
)

@Composable
fun GroveDrawer(
    currentRoute: String?,
    displayName: String,
    versionName: String,
    onNavigate: (String) -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(304.dp),
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
        ) {
            DrawerHeader(displayName = displayName)

            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                groveMainDestinations.forEach { destination ->
                    DrawerItem(
                        destination = destination,
                        selected = currentRoute == destination.route,
                        onClick = { onNavigate(destination.route) }
                    )
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(10.dp))

                DrawerItem(
                    destination = GroveDestination("settings", "Settings", Icons.Default.Settings),
                    selected = currentRoute == "settings",
                    onClick = { onNavigate("settings") }
                )
            }

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Private by design · v$versionName",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DrawerHeader(displayName: String) {
    val dark = LocalAppDarkTheme.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    if (dark) listOf(Color(0xFF172112), Color(0xFF31412A))
                    else listOf(ForestDeep, Forest, Moss)
                )
            )
            .padding(start = 22.dp, top = 30.dp, end = 22.dp, bottom = 24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = CircleShape, color = HeroLine) {
                    Icon(
                        Icons.Default.Spa,
                        contentDescription = null,
                        modifier = Modifier.padding(9.dp).size(22.dp),
                        tint = HeroText
                    )
                }
                Text(
                    "ARANYA",
                    style = MaterialTheme.typography.labelMedium,
                    color = HeroTextMuted,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    "Your personal OS",
                    style = MaterialTheme.typography.headlineSmall,
                    color = HeroText,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    displayName.removeSuffix(".").ifBlank { "there" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = HeroTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DrawerItem(
    destination: GroveDestination,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = {
            Text(
                destination.label,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            )
        },
        icon = { Icon(destination.icon, contentDescription = null) },
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier.padding(horizontal = 2.dp)
    )
}
