package com.example.ui.screens.modules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.HostelResidentEntity
import com.example.data.local.entity.HostelRoomEntity
import com.example.data.local.entity.LibraryBookEntity
import com.example.data.local.entity.LibraryIssueEntity
import com.example.data.local.entity.TransportRouteEntity
import com.example.domain.model.EmsModule
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTabBar
import com.example.ui.components.GlassTextField
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.viewmodel.EmsModulesViewModel
import com.example.ui.viewmodel.EmsOperationsUiState
import com.example.ui.viewmodel.EmsWorkspaceUiState
import java.util.UUID

@Composable
fun LibraryModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  modulesViewModel: EmsModulesViewModel,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val instId = uiState.activeInstitution?.id ?: ""

  var tab by remember { mutableStateOf("Catalog") }
  var query by remember { mutableStateOf("") }
  var issueFilter by remember { mutableStateOf("All") }
  var sortByTitle by remember { mutableStateOf(true) }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  var showBookDialog by remember { mutableStateOf(false) }
  var editingBook by remember { mutableStateOf<LibraryBookEntity?>(null) }
  var deleteBookTarget by remember { mutableStateOf<LibraryBookEntity?>(null) }
  var issueBookTarget by remember { mutableStateOf<LibraryBookEntity?>(null) }
  var returnTarget by remember { mutableStateOf<LibraryIssueEntity?>(null) }

  val books =
    remember(opsState.libraryBooks, query, sortByTitle) {
      opsState.libraryBooks
        .filter {
          query.isBlank() ||
            it.title.contains(query, true) ||
            it.author.contains(query, true) ||
            it.isbn.contains(query, true) ||
            it.category.contains(query, true)
        }
        .let { if (sortByTitle) it.sortedBy { b -> b.title } else it.sortedByDescending { b -> b.availableCopies } }
    }

  val issues =
    remember(opsState.libraryIssues, query, issueFilter) {
      opsState.libraryIssues.filter {
        (issueFilter == "All" || it.status.equals(issueFilter, true)) &&
          (query.isBlank() || it.bookTitle.contains(query, true) || it.borrowerName.contains(query, true))
      }
    }

  ModuleGlassScaffold(
    module = EmsModule.LIBRARY,
    subtitle = "${opsState.libraryBooks.size} Titles • ${opsState.libraryIssues.count { it.status != "Returned" }} Active Issues",
    onBackClick = onBackClick,
    onAddClick = {
      editingBook = null
      showBookDialog = true
    },
    addButtonLabel = "Add Book",
    feedbackMessage = feedback,
    isErrorFeedback = isError,
    onDismissFeedback = { feedback = null },
  ) {
    GlassTabBar(
      items = listOf("Catalog", "Circulation"),
      selectedItem = tab,
      labelFor = { it },
      onSelect = { tab = it },
      activeColor = glass.cyanGlow,
    )

    ModuleSearchFilterBar(
      query = query,
      onQueryChange = { query = it },
      placeholder = "Search book, author, ISBN or borrower...",
      filters = if (tab == "Circulation") listOf("All", "Issued", "Overdue", "Returned") else emptyList(),
      selectedFilter = issueFilter,
      onFilterSelect = { issueFilter = it },
      sortLabel = if (tab == "Catalog") (if (sortByTitle) "Title" else "Available") else null,
      onToggleSort = if (tab == "Catalog") ({ sortByTitle = !sortByTitle }) else null,
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      if (tab == "Catalog") {
        if (books.isEmpty()) {
          item { EmptyModuleStateCard("No library books match this search.", onActionClick = { showBookDialog = true }, actionLabel = "Add Library Book") }
        } else {
          items(books, key = { it.id }) { book ->
            val availColor = if (book.availableCopies > 0) glass.emeraldGlow else glass.dangerGlow
            GlassCard(
              modifier = Modifier.fillMaxWidth(),
              glowColor = glass.cyanGlow.copy(alpha = 0.45f),
              contentPadding = PaddingValues(14.dp),
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                  Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                    Text(book.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${book.author} • ${book.category}", color = glass.cyanGlow, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("ISBN: ${book.isbn} • Shelf: ${book.shelfCode}", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  }
                  StatusPill("${book.availableCopies}/${book.totalCopies} Free", availColor)
                  RecordActionButtons(
                    onEdit = {
                      editingBook = book
                      showBookDialog = true
                    },
                    onDelete = { deleteBookTarget = book },
                  )
                }
                if (book.availableCopies > 0) {
                  GlassOutlinedButton(
                    text = "Issue Book",
                    onClick = { issueBookTarget = book },
                    leadingIcon = Icons.Rounded.MenuBook,
                    accentColor = glass.goldAccent,
                    modifier = Modifier.fillMaxWidth(),
                  )
                }
              }
            }
          }
        }
      } else {
        if (issues.isEmpty()) {
          item { EmptyModuleStateCard("No library circulation records found.") }
        } else {
          items(issues, key = { it.id }) { iss ->
            val tone =
              when (iss.status) {
                "Returned" -> glass.emeraldGlow
                "Overdue" -> glass.dangerGlow
                else -> glass.goldAccent
              }
            GlassCard(
              modifier = Modifier.fillMaxWidth(),
              glowColor = tone.copy(alpha = 0.45f),
              contentPadding = PaddingValues(14.dp),
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                  Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text(
                        iss.bookTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = glass.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                      )
                      StatusPill(iss.status, tone)
                    }
                    Text("Borrower: ${iss.borrowerName}", color = glass.cyanGlow, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                      "Issued: ${iss.issueDate} • Due: ${iss.dueDate}" +
                        if (iss.fineAmount > 0L) " • Fine: ${formatRs(iss.fineAmount)}" else "",
                      color = glass.textSecondary,
                      style = MaterialTheme.typography.bodySmall,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  RecordActionButtons(onDelete = { modulesViewModel.deleteLibraryIssue(iss.id, instId) })
                }
                if (iss.status != "Returned") {
                  GlassOutlinedButton(
                    text = "Return Book & Settle Fine",
                    onClick = { returnTarget = iss },
                    accentColor = glass.emeraldGlow,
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

  if (showBookDialog) {
    var isbn by remember { mutableStateOf(editingBook?.isbn ?: "978-0-${(100..999).random()}-1") }
    var title by remember { mutableStateOf(editingBook?.title ?: "") }
    var author by remember { mutableStateOf(editingBook?.author ?: "") }
    var category by remember { mutableStateOf(editingBook?.category ?: "Science") }
    var copies by remember { mutableStateOf((editingBook?.totalCopies ?: 5).toString()) }
    var shelf by remember { mutableStateOf(editingBook?.shelfCode ?: "S-01") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(
      onDismissRequest = { showBookDialog = false },
      title = if (editingBook == null) "Add Library Book" else "Edit Library Book",
    ) {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = title, onValueChange = { title = it }, label = "Book Title", leadingIcon = Icons.Rounded.Book)
        GlassTextField(value = author, onValueChange = { author = it }, label = "Author", leadingIcon = Icons.Rounded.Person)
        GlassTextField(value = isbn, onValueChange = { isbn = it }, label = "ISBN")
        GlassTextField(value = category, onValueChange = { category = it }, label = "Category")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassTextField(value = copies, onValueChange = { copies = it.filter(Char::isDigit) }, label = "Total Copies", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
          GlassTextField(value = shelf, onValueChange = { shelf = it }, label = "Shelf Code", modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showBookDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              val total = copies.toIntOrNull() ?: 0
              val existing = editingBook
              val avail =
                if (existing == null) total
                else (existing.availableCopies + (total - existing.totalCopies)).coerceIn(0, total.coerceAtLeast(1))
              modulesViewModel.saveLibraryBook(
                LibraryBookEntity(
                  id = existing?.id ?: "bk_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  isbn = isbn.trim(),
                  title = title.trim(),
                  author = author.trim().ifBlank { "EMS Press" },
                  category = category.trim().ifBlank { "General" },
                  totalCopies = total,
                  availableCopies = avail,
                  shelfCode = shelf.trim().ifBlank { "A-1" },
                  createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                )
              ) { res ->
                res.onSuccess {
                  showBookDialog = false
                  isError = false
                  feedback = "Book catalog updated."
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  issueBookTarget?.let { book ->
    var borrower by remember { mutableStateOf(uiState.students.firstOrNull()?.fullName ?: "") }
    var issueDate by remember { mutableStateOf("Dec 21, 2026") }
    var dueDate by remember { mutableStateOf("Jan 04, 2027") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(onDismissRequest = { issueBookTarget = null }, title = "Issue \"${book.title}\"") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = borrower, onValueChange = { borrower = it }, label = "Borrower Name", leadingIcon = Icons.Rounded.Person)
        GlassTextField(value = issueDate, onValueChange = { issueDate = it }, label = "Issue Date")
        GlassTextField(value = dueDate, onValueChange = { dueDate = it }, label = "Due Date")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { issueBookTarget = null }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Issue",
            onClick = {
              modulesViewModel.issueBook(instId, book, borrower, issueDate, dueDate) { res ->
                res.onSuccess {
                  issueBookTarget = null
                  isError = false
                  feedback = "Issued ${book.title} to $borrower."
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  returnTarget?.let { iss ->
    var returnDate by remember { mutableStateOf("Dec 21, 2026") }
    var fine by remember { mutableStateOf(if (iss.status == "Overdue") "150" else "0") }

    GlassDialog(onDismissRequest = { returnTarget = null }, title = "Return \"${iss.bookTitle}\"") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Borrower: ${iss.borrowerName}", color = glass.textSecondary)
        GlassTextField(value = returnDate, onValueChange = { returnDate = it }, label = "Return Date")
        GlassTextField(value = fine, onValueChange = { fine = it.filter(Char::isDigit) }, label = "Overdue Fine (Rs.)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { returnTarget = null }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Confirm Return",
            onClick = {
              modulesViewModel.returnBook(iss, returnDate, fine.toLongOrNull() ?: 0L) { res ->
                res.onSuccess {
                  returnTarget = null
                  isError = false
                  feedback = "Book returned and shelf inventory updated."
                }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  deleteBookTarget?.let { target ->
    ConfirmDeleteDialog(
      title = "Delete Book?",
      message = "Remove \"${target.title}\" from library catalog?",
      onConfirm = {
        modulesViewModel.deleteLibraryBook(target.id, instId)
        deleteBookTarget = null
        feedback = "Deleted ${target.title}."
      },
      onDismiss = { deleteBookTarget = null },
    )
  }
}

@Composable
fun TransportModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  modulesViewModel: EmsModulesViewModel,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val instId = uiState.activeInstitution?.id ?: ""

  var query by remember { mutableStateOf("") }
  var statusFilter by remember { mutableStateOf("All") }
  var sortByStudents by remember { mutableStateOf(false) }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  var showDialog by remember { mutableStateOf(false) }
  var editing by remember { mutableStateOf<TransportRouteEntity?>(null) }
  var deleteTarget by remember { mutableStateOf<TransportRouteEntity?>(null) }

  val routes =
    remember(opsState.transportRoutes, query, statusFilter, sortByStudents) {
      opsState.transportRoutes
        .filter { r ->
          (statusFilter == "All" || r.maintenanceStatus.equals(statusFilter, true)) &&
            (query.isBlank() ||
              r.routeName.contains(query, true) ||
              r.vehicleNumber.contains(query, true) ||
              r.driverName.contains(query, true))
        }
        .let { if (sortByStudents) it.sortedByDescending { r -> r.assignedStudents } else it.sortedBy { r -> r.routeName } }
    }

  ModuleGlassScaffold(
    module = EmsModule.TRANSPORT,
    subtitle = "${routes.size} Fleet Routes • ${routes.sumOf { it.assignedStudents }} Assigned Students",
    onBackClick = onBackClick,
    onAddClick = {
      editing = null
      showDialog = true
    },
    addButtonLabel = "Add Route",
    feedbackMessage = feedback,
    isErrorFeedback = isError,
    onDismissFeedback = { feedback = null },
  ) {
    ModuleSearchFilterBar(
      query = query,
      onQueryChange = { query = it },
      placeholder = "Search route, vehicle # or driver...",
      filters = listOf("All", "Active", "Service Due", "In Maintenance"),
      selectedFilter = statusFilter,
      onFilterSelect = { statusFilter = it },
      sortLabel = if (sortByStudents) "Riders" else "Route",
      onToggleSort = { sortByStudents = !sortByStudents },
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      if (routes.isEmpty()) {
        item { EmptyModuleStateCard("No transport routes configured.", onActionClick = { showDialog = true }, actionLabel = "Add Transport Route") }
      } else {
        items(routes, key = { it.id }) { route ->
          val tone =
            when (route.maintenanceStatus) {
              "Active" -> glass.emeraldGlow
              "Service Due" -> glass.goldAccent
              else -> glass.dangerGlow
            }
          GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = tone.copy(alpha = 0.45f), contentPadding = PaddingValues(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              Column(modifier = Modifier.weight(1f).padding(end = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text(
                    route.routeName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = glass.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  StatusPill(route.maintenanceStatus, tone)
                }
                Text("Vehicle: ${route.vehicleNumber} • Driver: ${route.driverName} (${route.driverPhone})", color = glass.cyanGlow, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${route.assignedStudents} Students • Monthly Fee: ${formatRs(route.monthlyFee)}", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              RecordActionButtons(
                onEdit = {
                  editing = route
                  showDialog = true
                },
                onDelete = { deleteTarget = route },
              )
            }
          }
        }
      }
    }
  }

  if (showDialog) {
    var routeName by remember { mutableStateOf(editing?.routeName ?: "") }
    var vehicle by remember { mutableStateOf(editing?.vehicleNumber ?: "EMS-BUS-${(10..99).random()}") }
    var driver by remember { mutableStateOf(editing?.driverName ?: "") }
    var phone by remember { mutableStateOf(editing?.driverPhone ?: "") }
    var riders by remember { mutableStateOf((editing?.assignedStudents ?: 25).toString()) }
    var fee by remember { mutableStateOf((editing?.monthlyFee ?: 3500L).toString()) }
    var maint by remember { mutableStateOf(editing?.maintenanceStatus ?: "Active") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(
      onDismissRequest = { showDialog = false },
      title = if (editing == null) "Add Transport Route" else "Edit Transport Route",
    ) {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = routeName, onValueChange = { routeName = it }, label = "Route Name (e.g. Route 1 - Sector G)", leadingIcon = Icons.Rounded.DirectionsBus)
        GlassTextField(value = vehicle, onValueChange = { vehicle = it }, label = "Vehicle Registration #")
        GlassTextField(value = driver, onValueChange = { driver = it }, label = "Driver Name", leadingIcon = Icons.Rounded.Person)
        GlassTextField(value = phone, onValueChange = { phone = it }, label = "Driver Phone", leadingIcon = Icons.Rounded.Phone)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassTextField(value = riders, onValueChange = { riders = it.filter(Char::isDigit) }, label = "Students", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
          GlassTextField(value = fee, onValueChange = { fee = it.filter(Char::isDigit) }, label = "Fee (Rs.)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        }
        GlassTabBar(items = listOf("Active", "Service Due", "In Maintenance"), selectedItem = maint, labelFor = { it }, onSelect = { maint = it })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              modulesViewModel.saveTransportRoute(
                TransportRouteEntity(
                  id = editing?.id ?: "tr_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  routeName = routeName.trim(),
                  vehicleNumber = vehicle.trim(),
                  driverName = driver.trim().ifBlank { "Assigned Driver" },
                  driverPhone = phone.trim(),
                  assignedStudents = riders.toIntOrNull() ?: 0,
                  maintenanceStatus = maint,
                  monthlyFee = fee.toLongOrNull() ?: 3000L,
                  createdAt = editing?.createdAt ?: System.currentTimeMillis(),
                )
              ) { res ->
                res.onSuccess {
                  showDialog = false
                  isError = false
                  feedback = "Transport route saved."
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  deleteTarget?.let { t ->
    ConfirmDeleteDialog(
      title = "Delete Route?",
      message = "Remove ${t.routeName} (${t.vehicleNumber})?",
      onConfirm = {
        modulesViewModel.deleteTransportRoute(t.id, instId)
        deleteTarget = null
        feedback = "Removed route ${t.routeName}."
      },
      onDismiss = { deleteTarget = null },
    )
  }
}

@Composable
fun HostelModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  modulesViewModel: EmsModulesViewModel,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val instId = uiState.activeInstitution?.id ?: ""

  var tab by remember { mutableStateOf("Rooms") }
  var query by remember { mutableStateOf("") }
  var filter by remember { mutableStateOf("All") }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  var showRoomDialog by remember { mutableStateOf(false) }
  var editingRoom by remember { mutableStateOf<HostelRoomEntity?>(null) }
  var showResidentDialog by remember { mutableStateOf(false) }
  var editingResident by remember { mutableStateOf<HostelResidentEntity?>(null) }

  ModuleGlassScaffold(
    module = EmsModule.HOSTEL,
    subtitle = "${opsState.hostelRooms.size} Rooms • ${opsState.hostelResidents.size} Residents",
    onBackClick = onBackClick,
    onAddClick = {
      if (tab == "Rooms") {
        editingRoom = null
        showRoomDialog = true
      } else {
        editingResident = null
        showResidentDialog = true
      }
    },
    feedbackMessage = feedback,
    isErrorFeedback = isError,
    onDismissFeedback = { feedback = null },
  ) {
    GlassTabBar(
      items = listOf("Rooms", "Residents"),
      selectedItem = tab,
      labelFor = { it },
      onSelect = {
        tab = it
        filter = "All"
      },
      activeColor = glass.violetGlow,
    )

    ModuleSearchFilterBar(
      query = query,
      onQueryChange = { query = it },
      placeholder = "Search block, room # or resident...",
      filters = if (tab == "Rooms") listOf("All", "Available", "Full", "Maintenance") else listOf("All", "Paid", "Due"),
      selectedFilter = filter,
      onFilterSelect = { filter = it },
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      if (tab == "Rooms") {
        val list = opsState.hostelRooms.filter {
          (filter == "All" || it.status.equals(filter, true)) &&
            (query.isBlank() || it.roomNumber.contains(query, true) || it.blockName.contains(query, true))
        }
        if (list.isEmpty()) {
          item { EmptyModuleStateCard("No hostel rooms found.", onActionClick = { showRoomDialog = true }, actionLabel = "Add Hostel Room") }
        } else {
          items(list, key = { it.id }) { room ->
            val tone =
              when (room.status) {
                "Available" -> glass.emeraldGlow
                "Full" -> glass.goldAccent
                else -> glass.dangerGlow
              }
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = tone.copy(alpha = 0.45f), contentPadding = PaddingValues(14.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                      "${room.blockName} • Room ${room.roomNumber}",
                      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                      color = glass.textPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f, fill = false),
                    )
                    StatusPill(room.status, tone)
                  }
                  Text("Occupancy: ${room.occupiedCount}/${room.capacity} beds • Fee: ${formatRs(room.monthlyFee)}/mo", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                RecordActionButtons(
                  onEdit = {
                    editingRoom = room
                    showRoomDialog = true
                  },
                  onDelete = { modulesViewModel.deleteHostelRoom(room.id, instId) },
                )
              }
            }
          }
        }
      } else {
        val list = opsState.hostelResidents.filter {
          (filter == "All" || it.feeStatus.equals(filter, true)) &&
            (query.isBlank() || it.studentName.contains(query, true) || it.roomNumber.contains(query, true))
        }
        if (list.isEmpty()) {
          item { EmptyModuleStateCard("No hostel residents allocated.", onActionClick = { showResidentDialog = true }, actionLabel = "Allocate Resident") }
        } else {
          items(list, key = { it.id }) { res ->
            val feeTone = if (res.feeStatus == "Paid") glass.emeraldGlow else glass.dangerGlow
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = feeTone.copy(alpha = 0.4f), contentPadding = PaddingValues(14.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                      res.studentName,
                      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                      color = glass.textPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f, fill = false),
                    )
                    StatusPill("Fee ${res.feeStatus}", feeTone)
                  }
                  Text("Room ${res.roomNumber} • Roll: ${res.rollNumber} • Attendance: ${res.attendanceStatus}", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                RecordActionButtons(
                  onEdit = {
                    editingResident = res
                    showResidentDialog = true
                  },
                  onDelete = { modulesViewModel.deleteHostelResident(res.id, instId) },
                )
              }
            }
          }
        }
      }
    }
  }

  if (showRoomDialog) {
    var block by remember { mutableStateOf(editingRoom?.blockName ?: "Block A") }
    var roomNo by remember { mutableStateOf(editingRoom?.roomNumber ?: "") }
    var cap by remember { mutableStateOf((editingRoom?.capacity ?: 4).toString()) }
    var occupied by remember { mutableStateOf((editingRoom?.occupiedCount ?: 0).toString()) }
    var fee by remember { mutableStateOf((editingRoom?.monthlyFee ?: 12000L).toString()) }
    var status by remember { mutableStateOf(editingRoom?.status ?: "Available") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(onDismissRequest = { showRoomDialog = false }, title = if (editingRoom == null) "Add Hostel Room" else "Edit Hostel Room") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = block, onValueChange = { block = it }, label = "Hostel Block", leadingIcon = Icons.Rounded.Apartment)
        GlassTextField(value = roomNo, onValueChange = { roomNo = it }, label = "Room Number")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassTextField(value = cap, onValueChange = { cap = it.filter(Char::isDigit) }, label = "Capacity", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
          GlassTextField(value = occupied, onValueChange = { occupied = it.filter(Char::isDigit) }, label = "Occupied", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        }
        GlassTextField(value = fee, onValueChange = { fee = it.filter(Char::isDigit) }, label = "Monthly Fee (Rs.)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        GlassTabBar(items = listOf("Available", "Full", "Maintenance"), selectedItem = status, labelFor = { it }, onSelect = { status = it })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showRoomDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              modulesViewModel.saveHostelRoom(
                HostelRoomEntity(
                  id = editingRoom?.id ?: "hr_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  blockName = block.trim(),
                  roomNumber = roomNo.trim(),
                  capacity = cap.toIntOrNull() ?: 4,
                  occupiedCount = occupied.toIntOrNull() ?: 0,
                  monthlyFee = fee.toLongOrNull() ?: 10000L,
                  status = status,
                  createdAt = editingRoom?.createdAt ?: System.currentTimeMillis(),
                )
              ) { res ->
                res.onSuccess {
                  showRoomDialog = false
                  isError = false
                  feedback = "Hostel room saved."
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  if (showResidentDialog) {
    val firstRoom = opsState.hostelRooms.firstOrNull()
    var studentName by remember { mutableStateOf(editingResident?.studentName ?: uiState.students.firstOrNull()?.fullName ?: "") }
    var roll by remember { mutableStateOf(editingResident?.rollNumber ?: uiState.students.firstOrNull()?.rollNumber ?: "STU-101") }
    var roomNo by remember { mutableStateOf(editingResident?.roomNumber ?: firstRoom?.roomNumber ?: "A-101") }
    var feeStatus by remember { mutableStateOf(editingResident?.feeStatus ?: "Paid") }
    var attStatus by remember { mutableStateOf(editingResident?.attendanceStatus ?: "Present") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(onDismissRequest = { showResidentDialog = false }, title = "Allocate Hostel Resident") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = studentName, onValueChange = { studentName = it }, label = "Student Name", leadingIcon = Icons.Rounded.Person)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassTextField(value = roll, onValueChange = { roll = it }, label = "Roll #", modifier = Modifier.weight(1f))
          GlassTextField(value = roomNo, onValueChange = { roomNo = it }, label = "Room #", modifier = Modifier.weight(1f))
        }
        GlassTabBar(items = listOf("Paid", "Due"), selectedItem = feeStatus, labelFor = { "Fee $it" }, onSelect = { feeStatus = it })
        GlassTabBar(items = listOf("Present", "On Leave"), selectedItem = attStatus, labelFor = { it }, onSelect = { attStatus = it })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showResidentDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              modulesViewModel.saveHostelResident(
                HostelResidentEntity(
                  id = editingResident?.id ?: "hres_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  roomId = editingResident?.roomId ?: firstRoom?.id ?: "hr_default",
                  roomNumber = roomNo.trim(),
                  studentName = studentName.trim(),
                  rollNumber = roll.trim(),
                  feeStatus = feeStatus,
                  attendanceStatus = attStatus,
                  createdAt = editingResident?.createdAt ?: System.currentTimeMillis(),
                )
              ) { res ->
                res.onSuccess {
                  showResidentDialog = false
                  isError = false
                  feedback = "Resident allocation saved."
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}
