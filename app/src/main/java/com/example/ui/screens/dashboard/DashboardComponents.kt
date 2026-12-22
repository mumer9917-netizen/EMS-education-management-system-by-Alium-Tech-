package com.example.ui.screens.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalLibrary
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.rememberLocalPhotoBitmap
import com.example.R
import com.example.domain.model.EmsModule
import com.example.domain.model.EmsUser
import com.example.domain.model.Institution
import com.example.domain.model.NoticeItem
import com.example.ui.components.EmsBrandEmblem
import com.example.ui.components.EmsCampusIllustration
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassStatisticsCard
import com.example.ui.theme.EmsColors
import com.example.ui.theme.EmsScriptTextStyle
import com.example.ui.theme.EmsThemeTokens

data class DashboardKpi(
  val value: String,
  val label: String,
  val icon: ImageVector,
  val accentColor: Color,
)

@Composable
fun InstitutionLogoOrEmblem(
  institution: Institution?,
  modifier: Modifier = Modifier.size(54.dp),
) {
  val glass = EmsThemeTokens.glass
  if (institution == null) {
    EmsBrandEmblem(modifier = modifier)
    return
  }

  val logoBitmap = rememberLocalPhotoBitmap(institution.logoPath)
  val initials =
    remember(institution.name) {
      institution.name
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "IN" }
    }

  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(
          Brush.linearGradient(
            listOf(glass.cyanGlow.copy(alpha = 0.22f), glass.goldAccent.copy(alpha = 0.16f))
          )
        )
        .border(1.4.dp, glass.goldAccent.copy(alpha = 0.72f), RoundedCornerShape(16.dp)),
    contentAlignment = Alignment.Center,
  ) {
    if (logoBitmap != null) {
      Image(
        bitmap = logoBitmap,
        contentDescription = "${institution.name} logo",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      Text(
        text = initials,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
        color = glass.goldAccent,
      )
    }
  }
}

@Composable
fun EmsDashboardHeader(
  institution: Institution?,
  unreadCount: Int,
  onNotificationsClick: () -> Unit,
  onSettingsClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .statusBarsPadding()
        .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    InstitutionLogoOrEmblem(institution = institution, modifier = Modifier.size(54.dp))
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = institution?.name?.ifBlank { "Register Institution" } ?: "EMS",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
        color = glass.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text =
          institution?.let { "${it.type.displayName} • ${it.activeSessionName}" }
            ?: stringResource(R.string.ems_full_title),
        style = MaterialTheme.typography.bodyMedium,
        color = glass.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text =
          institution?.principalName?.takeIf { it.isNotBlank() }?.let { "Principal: $it" }
            ?: institution?.motto?.takeIf { it.isNotBlank() }
            ?: stringResource(R.string.ems_motto),
        style = EmsScriptTextStyle.copy(fontSize = 14.sp),
        color = glass.goldAccent,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Box(
      modifier =
        Modifier.size(48.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(glass.glassSurface)
          .border(
            1.dp,
            if (glass.isDark) glass.glassBorderTop.copy(alpha = 0.45f) else glass.glassBorderTop,
            RoundedCornerShape(14.dp),
          ),
      contentAlignment = Alignment.Center,
    ) {
      IconButton(onClick = onNotificationsClick) {
        Icon(
          imageVector = Icons.Rounded.Notifications,
          contentDescription = "Notifications",
          tint = glass.textPrimary,
          modifier = Modifier.size(22.dp),
        )
      }
      if (unreadCount > 0) {
        Box(
          modifier =
            Modifier.align(Alignment.TopEnd)
              .padding(6.dp)
              .size(16.dp)
              .clip(CircleShape)
              .background(EmsColors.CoralRed),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = unreadCount.coerceAtMost(9).toString(),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
          )
        }
      }
    }

    Spacer(modifier = Modifier.width(8.dp))

    Box(
      modifier =
        Modifier.size(48.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(glass.glassSurface)
          .border(
            1.dp,
            if (glass.isDark) glass.glassBorderTop.copy(alpha = 0.45f) else glass.glassBorderTop,
            RoundedCornerShape(14.dp),
          ),
      contentAlignment = Alignment.Center,
    ) {
      IconButton(onClick = onSettingsClick) {
        Icon(
          imageVector = Icons.Rounded.Settings,
          contentDescription = stringResource(R.string.settings_title),
          tint = glass.textPrimary,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
fun EmsHeroWelcomeCard(
  user: EmsUser?,
  institution: Institution?,
  onInstitutionBadgeClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  GlassCard(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    glowColor = glass.goldAccent.copy(alpha = 0.55f),
    contentPadding = PaddingValues(14.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(
        modifier = Modifier.weight(1.15f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = stringResource(R.string.welcome_back),
          style = MaterialTheme.typography.bodyMedium,
          color = glass.textSecondary,
        )
        Text(
          text =
            user?.fullName
              ?: institution?.principalName?.ifBlank { "Administrator" }
              ?: "Administrator",
          style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
          color = glass.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${user?.role?.title ?: "Admin"} • ${institution?.type?.displayName ?: "Institution"}",
          style = MaterialTheme.typography.bodyMedium,
          color = glass.cyanGlow,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(20.dp))
              .background(
                Brush.horizontalGradient(
                  listOf(glass.goldAccent.copy(alpha = if (glass.isDark) 0.90f else 0.96f), EmsColors.WarmGold)
                )
              )
              .clickable(onClick = onInstitutionBadgeClick)
              .padding(horizontal = 10.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.WorkspacePremium,
            contentDescription = null,
            tint = Color(0xFF1A1200),
            modifier = Modifier.size(16.dp),
          )
          Text(
            text =
              institution?.motto?.ifBlank { "Configure Campus Profile" }
                ?: "Register Your Institution",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFF1A1200),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      EmsCampusIllustration(
        modifier = Modifier.weight(0.85f).height(116.dp),
      )
    }
  }
}

@Composable
fun EmsFourStatStrip(
  kpis: List<DashboardKpi>,
  onStatClick: (DashboardKpi) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    kpis.take(4).forEach { kpi ->
      GlassStatisticsCard(
        value = kpi.value,
        label = kpi.label,
        icon = kpi.icon,
        accentColor = kpi.accentColor,
        modifier = Modifier.weight(1f).fillMaxHeight(),
        onClick = { onStatClick(kpi) },
      )
    }
  }
}

@Composable
fun EmsModuleActionGrid(
  modules: List<EmsModule>,
  onModuleClick: (EmsModule) -> Unit,
) {
  val glass = EmsThemeTokens.glass
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    modules.chunked(3).forEach { rowModules ->
      Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        rowModules.forEach { module ->
          val accent = accentForModule(module, glass.isDark)
          GlassCard(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            shape = RoundedCornerShape(18.dp),
            glowColor = accent.copy(alpha = 0.50f),
            contentPadding = PaddingValues(11.dp),
            onClick = { onModuleClick(module) },
          ) {
            Column(
              modifier = Modifier.fillMaxSize(),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier =
                    Modifier.size(38.dp)
                      .clip(RoundedCornerShape(11.dp))
                      .background(accent.copy(alpha = if (glass.isDark) 0.20f else 0.14f))
                      .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(11.dp)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = iconForModule(module),
                    contentDescription = module.title,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                  )
                }

                Box(
                  modifier =
                    Modifier.size(22.dp)
                      .clip(CircleShape)
                      .background(glass.glassSurfaceElevated)
                      .border(
                        1.dp,
                        if (glass.isDark) glass.glassBorderTop.copy(alpha = 0.35f) else glass.glassBorderTop,
                        CircleShape,
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = glass.textPrimary,
                    modifier = Modifier.size(13.dp),
                  )
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              Text(
                text = module.title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = glass.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        repeat(3 - rowModules.size) {
          Spacer(modifier = Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
fun EmsLatestUpdatesCard(
  notices: List<NoticeItem>,
  onViewAllClick: () -> Unit,
  onNoticeClick: (NoticeItem) -> Unit,
) {
  val glass = EmsThemeTokens.glass
  GlassCard(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    glowColor = glass.blueGlow.copy(alpha = 0.45f),
    contentPadding = PaddingValues(16.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Campaign,
            contentDescription = null,
            tint = glass.goldAccent,
            modifier = Modifier.size(22.dp),
          )
          Text(
            text = stringResource(R.string.latest_updates),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = glass.textPrimary,
          )
        }

        Row(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(16.dp))
              .background(glass.glassSurfaceElevated)
              .border(
                1.dp,
                if (glass.isDark) glass.glassBorderTop.copy(alpha = 0.4f) else glass.glassBorderTop,
                RoundedCornerShape(16.dp),
              )
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = glass.cyanGlow),
                onClick = onViewAllClick,
              )
              .padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = stringResource(R.string.view_all),
            style = MaterialTheme.typography.labelMedium,
            color = glass.textPrimary,
          )
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = glass.textPrimary,
            modifier = Modifier.size(14.dp),
          )
        }
      }

      if (notices.isEmpty()) {
        Text(
          text = "No updates posted for this institution yet.",
          style = MaterialTheme.typography.bodyMedium,
          color = glass.textSecondary,
        )
      } else {
        notices.take(3).forEach { notice ->
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onNoticeClick(notice) }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier =
                Modifier.size(9.dp)
                  .clip(CircleShape)
                  .background(Color(notice.accentHex)),
            )
            Text(
              text = notice.title,
              style = MaterialTheme.typography.bodyMedium,
              color = glass.textPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = notice.dateLabel,
              style = MaterialTheme.typography.labelSmall,
              color = glass.textSecondary,
            )
          }
        }
      }
    }
  }
}

fun iconForModule(module: EmsModule): ImageVector =
  when (module) {
    EmsModule.STUDENTS -> Icons.Rounded.Groups
    EmsModule.TEACHERS -> Icons.Rounded.Person
    EmsModule.ADMISSIONS -> Icons.Rounded.PersonAdd
    EmsModule.ATTENDANCE -> Icons.Rounded.EventAvailable
    EmsModule.FEES_ACCOUNTS -> Icons.Rounded.AccountBalanceWallet
    EmsModule.EXAMS_RESULTS -> Icons.Rounded.Assignment
    EmsModule.ACADEMICS -> Icons.Rounded.School
    EmsModule.TIMETABLE -> Icons.Rounded.CalendarMonth
    EmsModule.LIBRARY -> Icons.Rounded.LocalLibrary
    EmsModule.TRANSPORT -> Icons.Rounded.DirectionsBus
    EmsModule.HOSTEL -> Icons.Rounded.Apartment
    EmsModule.HR_PAYROLL -> Icons.Rounded.Badge
    EmsModule.COMMUNICATION -> Icons.Rounded.Mail
    EmsModule.REPORTS_ANALYTICS -> Icons.Rounded.Analytics
    EmsModule.CERTIFICATES -> Icons.Rounded.WorkspacePremium
    EmsModule.EVENTS -> Icons.Rounded.Event
    EmsModule.COMPLAINTS -> Icons.Rounded.Feedback
    EmsModule.NOTIFICATIONS -> Icons.Rounded.Notifications
    EmsModule.ACADEMIC_RESOURCES -> Icons.Rounded.MenuBook
  }

fun accentForModule(module: EmsModule, isDark: Boolean = true): Color =
  if (isDark) {
    when (module) {
      EmsModule.STUDENTS -> EmsColors.CyanGlow
      EmsModule.TEACHERS -> EmsColors.EmeraldGlow
      EmsModule.ADMISSIONS -> EmsColors.TealMint
      EmsModule.ATTENDANCE -> EmsColors.ElectricBlue
      EmsModule.FEES_ACCOUNTS -> EmsColors.GoldAccent
      EmsModule.EXAMS_RESULTS -> EmsColors.SoftPurple
      EmsModule.ACADEMICS -> EmsColors.VioletGlow
      EmsModule.TIMETABLE -> EmsColors.TealMint
      EmsModule.LIBRARY -> EmsColors.CyanGlow
      EmsModule.TRANSPORT -> EmsColors.GoldAccent
      EmsModule.HOSTEL -> EmsColors.VioletGlow
      EmsModule.HR_PAYROLL -> EmsColors.EmeraldGlow
      EmsModule.COMMUNICATION -> EmsColors.CyanGlow
      EmsModule.REPORTS_ANALYTICS -> EmsColors.ElectricBlue
      EmsModule.CERTIFICATES -> EmsColors.GoldAccent
      EmsModule.EVENTS -> EmsColors.EmeraldGlow
      EmsModule.COMPLAINTS -> EmsColors.CoralRed
      EmsModule.NOTIFICATIONS -> EmsColors.CoralRed
      EmsModule.ACADEMIC_RESOURCES -> EmsColors.GoldAccent
    }
  } else {
    when (module) {
      EmsModule.STUDENTS -> Color(0xFF00738A)
      EmsModule.TEACHERS -> Color(0xFF007B3C)
      EmsModule.ADMISSIONS -> Color(0xFF00796B)
      EmsModule.ATTENDANCE -> Color(0xFF1558B8)
      EmsModule.FEES_ACCOUNTS -> Color(0xFF9A610C)
      EmsModule.EXAMS_RESULTS -> Color(0xFF6A1B9A)
      EmsModule.ACADEMICS -> Color(0xFF7B1FA2)
      EmsModule.TIMETABLE -> Color(0xFF00796B)
      EmsModule.LIBRARY -> Color(0xFF00738A)
      EmsModule.TRANSPORT -> Color(0xFF9A610C)
      EmsModule.HOSTEL -> Color(0xFF7B1FA2)
      EmsModule.HR_PAYROLL -> Color(0xFF007B3C)
      EmsModule.COMMUNICATION -> Color(0xFF00738A)
      EmsModule.REPORTS_ANALYTICS -> Color(0xFF1558B8)
      EmsModule.CERTIFICATES -> Color(0xFF9A610C)
      EmsModule.EVENTS -> Color(0xFF007B3C)
      EmsModule.COMPLAINTS -> Color(0xFFC62828)
      EmsModule.NOTIFICATIONS -> Color(0xFFC62828)
      EmsModule.ACADEMIC_RESOURCES -> Color(0xFF9A610C)
    }
  }

fun kpiIconTrophy(): ImageVector = Icons.Rounded.EmojiEvents
fun kpiIconClasses(): ImageVector = Icons.Rounded.Class
