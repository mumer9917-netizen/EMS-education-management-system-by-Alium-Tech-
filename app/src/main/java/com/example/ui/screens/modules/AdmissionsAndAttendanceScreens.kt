package com.example.ui.screens.modules

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.AdmissionEntity
import com.example.domain.model.EmsModule
import com.example.ui.components.GlassBottomSheet
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTabBar
import com.example.ui.components.GlassTextField
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.screens.dashboard.InstitutionLogoOrEmblem
import com.example.ui.viewmodel.EmsModulesViewModel
import com.example.ui.viewmodel.EmsOperationsUiState
import com.example.ui.viewmodel.EmsWorkspaceUiState
import com.example.util.LocalPhotoHelper
import java.util.UUID

@Composable
fun AdmissionsModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  modulesViewModel: EmsModulesViewModel,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val inst = uiState.activeInstitution
  val instId = inst?.id ?: ""

  var query by remember { mutableStateOf("") }
  var filter by remember { mutableStateOf("All") }
  var sortNewest by remember { mutableStateOf(true) }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  var showAdmissionCardForm by remember { mutableStateOf(false) }
  var editing by remember { mutableStateOf<AdmissionEntity?>(null) }
  var deleteTarget by remember { mutableStateOf<AdmissionEntity?>(null) }

  val filtered =
    remember(opsState.admissions, query, filter, sortNewest) {
      opsState.admissions
        .filter { a ->
          (filter == "All" || a.status.equals(filter, true)) &&
            (query.isBlank() ||
              a.applicantName.contains(query, true) ||
              a.guardianName.contains(query, true) ||
              a.targetClass.contains(query, true))
        }
        .let { if (sortNewest) it.sortedByDescending { a -> a.createdAt } else it.sortedBy { a -> a.applicantName } }
    }

  ModuleGlassScaffold(
    module = EmsModule.ADMISSIONS,
    subtitle = "${opsState.admissions.size} Applications • Photo Admission Proforma",
    onBackClick = onBackClick,
    onAddClick = {
      editing = null
      showAdmissionCardForm = true
    },
    addButtonLabel = "New Admission Card",
    feedbackMessage = feedback,
    isErrorFeedback = isError,
    onDismissFeedback = { feedback = null },
  ) {
    // Quick hero callout card to open the Student Admission Card Form
    GlassCard(
      modifier = Modifier.fillMaxWidth().testTag("open_admission_card_banner"),
      glowColor = glass.cyanGlow.copy(alpha = 0.65f),
      elevated = true,
      contentPadding = PaddingValues(14.dp),
      onClick = {
        editing = null
        showAdmissionCardForm = true
      },
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        InstitutionLogoOrEmblem(institution = inst, modifier = Modifier.size(48.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "New Student Admission Card",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = glass.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "Add student photo, guardian details, class & monthly fee",
            style = MaterialTheme.typography.bodySmall,
            color = glass.cyanGlow,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        StatusPill("+ Form", glass.emeraldGlow)
      }
    }

    ModuleSearchFilterBar(
      query = query,
      onQueryChange = { query = it },
      placeholder = "Search applicant, guardian or class...",
      filters = listOf("All", "Pending", "Enrolled", "Rejected"),
      selectedFilter = filter,
      onFilterSelect = { filter = it },
      sortLabel = if (sortNewest) "Newest" else "Name",
      onToggleSort = { sortNewest = !sortNewest },
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      if (filtered.isEmpty()) {
        item {
          EmptyModuleStateCard(
            message = "No admission cards found for this filter.",
            actionLabel = "Create Admission Card",
            onActionClick = {
              editing = null
              showAdmissionCardForm = true
            },
          )
        }
      } else {
        items(filtered, key = { it.id }) { adm ->
          val tone =
            when (adm.status) {
              "Enrolled" -> glass.emeraldGlow
              "Rejected" -> glass.dangerGlow
              else -> glass.goldAccent
            }
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = tone.copy(alpha = 0.50f),
            contentPadding = PaddingValues(14.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                ModuleAvatarBadge(
                  name = adm.applicantName,
                  accent = tone,
                  photoPath = adm.photoPath,
                  size = 56.dp,
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                      adm.applicantName,
                      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                      color = glass.textPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f, fill = false),
                    )
                    StatusPill(adm.status, tone)
                  }
                  Text(
                    "${adm.targetClass} • ${adm.gender}${if (adm.dateOfBirth.isNotBlank()) " • DOB: ${adm.dateOfBirth}" else ""}",
                    color = glass.cyanGlow,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    "Guardian: ${adm.guardianName} (${adm.phone})",
                    color = glass.textSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    "Monthly Fee: ${formatRs(adm.monthlyFee)} • Prev: ${adm.previousSchool.ifBlank { "Fresh" }} • Docs: ${if (adm.documentsVerified) "Verified" else "Pending"}",
                    color = glass.goldAccent,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                RecordActionButtons(
                  onEdit = {
                    editing = adm
                    showAdmissionCardForm = true
                  },
                  onDelete = { deleteTarget = adm },
                )
              }

              if (adm.status == "Pending") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassOutlinedButton(
                      text = if (adm.documentsVerified) "Docs Verified" else "Verify Docs",
                      onClick = {
                        modulesViewModel.saveAdmission(adm.copy(documentsVerified = !adm.documentsVerified)) {
                          feedback = "Document verification updated for ${adm.applicantName}."
                        }
                      },
                      leadingIcon = Icons.Rounded.Verified,
                      accentColor = glass.cyanGlow,
                      modifier = Modifier.weight(1f),
                    )
                    GlassOutlinedButton(
                      text = "Reject",
                      onClick = {
                        modulesViewModel.rejectAdmission(adm)
                        feedback = "Application rejected."
                      },
                      leadingIcon = Icons.Rounded.Close,
                      accentColor = glass.dangerGlow,
                      modifier = Modifier.weight(1f),
                    )
                  }
                  GlassButton(
                    text = "Approve & Enroll Student",
                    onClick = {
                      modulesViewModel.approveAdmission(adm) { res ->
                        res.onSuccess {
                          isError = false
                          feedback = it
                        }
                      }
                    },
                    leadingIcon = Icons.Rounded.CheckCircle,
                    modifier = Modifier.fillMaxWidth(),
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  if (showAdmissionCardForm) {
    StudentAdmissionCardSheet(
      institutionName = inst?.name?.ifBlank { "Registered Institution" } ?: "Registered Institution",
      institutionId = instId,
      availableClasses = uiState.classes.map { it.name },
      existing = editing,
      onDismiss = { showAdmissionCardForm = false },
      onSave = { item ->
        modulesViewModel.saveAdmission(item) { res ->
          res
            .onSuccess {
              showAdmissionCardForm = false
              isError = false
              feedback = "Admission card saved for ${item.applicantName}."
            }
            .onFailure {
              isError = true
              feedback = it.message
            }
        }
      },
    )
  }

  deleteTarget?.let { target ->
    ConfirmDeleteDialog(
      title = "Delete Application?",
      message = "Remove application for ${target.applicantName}?",
      onConfirm = {
        modulesViewModel.deleteAdmission(target.id, instId)
        deleteTarget = null
        feedback = "Application deleted."
      },
      onDismiss = { deleteTarget = null },
    )
  }
}

@Composable
private fun StudentAdmissionCardSheet(
  institutionName: String,
  institutionId: String,
  availableClasses: List<String>,
  existing: AdmissionEntity?,
  onDismiss: () -> Unit,
  onSave: (AdmissionEntity) -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val context = LocalContext.current

  var name by remember { mutableStateOf(existing?.applicantName ?: "") }
  var gender by remember { mutableStateOf(existing?.gender ?: "Male") }
  var dob by remember { mutableStateOf(existing?.dateOfBirth ?: "") }
  var guardian by remember { mutableStateOf(existing?.guardianName ?: "") }
  var phone by remember { mutableStateOf(existing?.phone ?: "") }
  var address by remember { mutableStateOf(existing?.address ?: "") }
  var targetClass by remember { mutableStateOf(existing?.targetClass ?: availableClasses.firstOrNull() ?: "") }
  var previousSchool by remember { mutableStateOf(existing?.previousSchool ?: "") }
  var monthlyFee by remember { mutableStateOf((existing?.monthlyFee ?: 5000L).toString()) }
  var docsVerified by remember { mutableStateOf(existing?.documentsVerified ?: false) }
  var notes by remember { mutableStateOf(existing?.notes ?: "") }
  var photoPath by remember { mutableStateOf(existing?.photoPath ?: "") }
  var err by remember { mutableStateOf<String?>(null) }

  val photoPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        LocalPhotoHelper.savePickedPhotoToInternalStorage(context, uri, "adm")
          .onSuccess { photoPath = it }
          .onFailure { err = it.message }
      }
    }

  GlassBottomSheet(
    onDismissRequest = onDismiss,
    title = if (existing == null) "Student Admission Card" else "Edit Admission Card",
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Live Liquid Glass Admission Proforma Preview Card
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
              Brush.linearGradient(
                listOf(
                  glass.cyanGlow.copy(alpha = 0.22f),
                  glass.violetGlow.copy(alpha = 0.16f),
                  glass.goldAccent.copy(alpha = 0.14f),
                )
              )
            )
            .border(1.2.dp, glass.cyanGlow.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
            .padding(14.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text("ADMISSION PROFORMA", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = glass.goldAccent)
              Text(institutionName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
            }
            StatusPill(existing?.status ?: "New Card", glass.emeraldGlow)
          }
          HorizontalDivider(color = glass.glassBorderTop.copy(alpha = 0.25f))
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ModuleAvatarBadge(name = name.ifBlank { "Student" }, accent = glass.cyanGlow, photoPath = photoPath, size = 64.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = name.ifBlank { "Applicant Name" },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = glass.textPrimary,
              )
              Text(
                text = "$targetClass • $gender${if (dob.isNotBlank()) " • $dob" else ""}",
                style = MaterialTheme.typography.bodySmall,
                color = glass.cyanGlow,
              )
              Text(
                text = "Guardian: ${guardian.ifBlank { "—" }} • Fee: ${formatRs(monthlyFee.toLongOrNull() ?: 5000L)}/mo",
                style = MaterialTheme.typography.labelSmall,
                color = glass.goldAccent,
              )
            }
          }
        }
      }

      if (err != null) {
        Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
      }

      StudentPhotoPickerRow(
        name = name,
        photoPath = photoPath,
        accent = glass.cyanGlow,
        onPickPhoto = {
          photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onClearPhoto = { photoPath = "" },
      )

      Text("1. Student Identity", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = glass.cyanGlow)
      GlassTextField(value = name, onValueChange = { name = it }, label = "Student Full Name *", leadingIcon = Icons.Rounded.PersonAdd)
      GlassTabBar(items = listOf("Male", "Female", "Other"), selectedItem = gender, labelFor = { it }, onSelect = { gender = it })
      GlassTextField(value = dob, onValueChange = { dob = it }, label = "Date of Birth (e.g. 15 Aug 2011)", leadingIcon = Icons.Rounded.Cake)

      Text("2. Academic Placement & Monthly Fee", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = glass.goldAccent)
      if (availableClasses.isNotEmpty()) {
        GlassTabBar(
          items = availableClasses.distinct().take(5),
          selectedItem = availableClasses.firstOrNull { it == targetClass } ?: availableClasses.first(),
          labelFor = { it },
          onSelect = { targetClass = it },
          activeColor = glass.goldAccent,
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassTextField(value = targetClass, onValueChange = { targetClass = it }, label = "Target Class / Batch", leadingIcon = Icons.Rounded.Badge, modifier = Modifier.weight(1.1f))
        GlassTextField(
          value = monthlyFee,
          onValueChange = { monthlyFee = it.filter(Char::isDigit) },
          label = "Monthly Fee",
          leadingIcon = Icons.Rounded.Payments,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(0.9f),
        )
      }
      GlassTextField(value = previousSchool, onValueChange = { previousSchool = it }, label = "Previous School / Academy", leadingIcon = Icons.Rounded.School)

      Text("3. Guardian & Address", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = glass.emeraldGlow)
      GlassTextField(value = guardian, onValueChange = { guardian = it }, label = "Father / Guardian Name", leadingIcon = Icons.Rounded.Person)
      GlassTextField(value = phone, onValueChange = { phone = it }, label = "Contact Phone", leadingIcon = Icons.Rounded.Phone)
      GlassTextField(value = address, onValueChange = { address = it }, label = "Home Address", leadingIcon = Icons.Rounded.LocationOn)
      GlassTextField(value = notes, onValueChange = { notes = it }, label = "Admission Notes / Remarks")

      Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
          checked = docsVerified,
          onCheckedChange = { docsVerified = it },
          colors = CheckboxDefaults.colors(checkedColor = glass.emeraldGlow),
        )
        Text(
          "Birth Certificate / B-Form & Documents Verified",
          color = glass.textPrimary,
          style = MaterialTheme.typography.bodyMedium,
          modifier = Modifier.weight(1f),
        )
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassOutlinedButton(text = "Cancel", onClick = onDismiss, modifier = Modifier.weight(1f))
        GlassButton(
          text = if (existing == null) "Save Admission Card" else "Update Card",
          onClick = {
            if (name.trim().length < 2) {
              err = "Please enter the student's full name."
            } else {
              onSave(
                AdmissionEntity(
                  id = existing?.id ?: "adm_${UUID.randomUUID().toString().take(8)}",
                  institutionId = institutionId,
                  applicantName = name.trim(),
                  guardianName = guardian.trim().ifBlank { "Parent" },
                  phone = phone.trim(),
                  targetClass = targetClass.trim().ifBlank { "General" },
                  previousSchool = previousSchool.trim(),
                  documentsVerified = docsVerified,
                  status = existing?.status ?: "Pending",
                  appliedDate = existing?.appliedDate ?: "Dec 22, 2026",
                  notes = notes.trim(),
                  createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                  photoPath = photoPath,
                  gender = gender,
                  dateOfBirth = dob.trim(),
                  address = address.trim(),
                  monthlyFee = monthlyFee.toLongOrNull() ?: 5000L,
                )
              )
            }
          },
          modifier = Modifier.weight(1.3f).testTag("save_admission_card_button"),
        )
      }
    }
  }
}
