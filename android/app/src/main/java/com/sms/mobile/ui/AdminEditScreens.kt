@file:OptIn(ExperimentalMaterial3Api::class)

package com.sms.mobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sms.mobile.data.AdminClassUpdate
import com.sms.mobile.data.AdminStudentUpdate
import com.sms.mobile.data.AdminSubjectUpdate
import com.sms.mobile.data.AdminTeacherUpdate
import com.sms.mobile.data.Ref
import com.sms.mobile.data.TeacherInfo

@Composable
fun AdminSubjectsScreen() {
    val shell = LocalShell.current
    val subjects = rememberLoad { shell.api.adminSubjects() }

    AppScaffold("Subjects", onRefresh = { subjects.reload() }) { padding ->
        LoadContent(subjects, Modifier.padding(padding)) { list ->
            ScreenList(padding) {
                if (list.isEmpty()) item { EmptyState("No subjects have been added yet.") }
                items(list, key = { it.id }) { subject ->
                    ListCard(
                        title = subject.name,
                        trailing = "Edit",
                        onClick = { shell.open("a/subject/${subject.id}/edit") },
                    )
                }
            }
        }
    }
}

@Composable
fun AdminStudentEditScreen(id: Long) {
    val shell = LocalShell.current
    val data = rememberLoad(id) { shell.api.adminStudent(id) to shell.api.adminClasses() }
    val actions = rememberActions()
    var error by remember { mutableStateOf<String?>(null) }

    AppScaffold("Edit student") { padding ->
        LoadContent(data, Modifier.padding(padding)) { (student, classes) ->
            var name by rememberSaveable(id) { mutableStateOf(student.name) }
            var email by rememberSaveable(id) { mutableStateOf(student.email) }
            var password by rememberSaveable(id) { mutableStateOf("") }
            var rollNo by rememberSaveable(id) { mutableStateOf(student.rollNo) }
            var classId by rememberSaveable(id) { mutableStateOf(student.schoolClass?.id ?: classes.firstOrNull()?.schoolClass?.id) }
            var dob by rememberSaveable(id) { mutableStateOf(student.dob.orEmpty()) }
            var address by rememberSaveable(id) { mutableStateOf(student.address.orEmpty()) }
            var parentContact by rememberSaveable(id) { mutableStateOf(student.parentContact.orEmpty()) }
            var enabled by rememberSaveable(id) { mutableStateOf(student.enabled) }

            EditFormColumn() {
                InfoCard("Account: ${student.username}") {
                    Text("Leave the password blank to keep the current one.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FormField("Full name", name, { name = it })
                FormField("Email", email, { email = it }, keyboardType = KeyboardType.Email)
                FormField("New password (optional)", password, { password = it }, password = true)
                FormField("Roll number", rollNo, { rollNo = it })
                if (classes.isEmpty()) {
                    Text("Create a class before editing this student.", color = MaterialTheme.colorScheme.error)
                } else {
                    Picker(
                        label = "Class",
                        options = classes.map { it.schoolClass },
                        selected = classes.map { it.schoolClass }.find { it.id == classId },
                        text = Ref::name,
                        onSelect = { classId = it.id },
                    )
                }
                FormField("Date of birth (YYYY-MM-DD)", dob, { dob = it }, hint = "Optional")
                FormField("Address", address, { address = it }, singleLine = false, minLines = 2)
                FormField("Parent contact", parentContact, { parentContact = it }, keyboardType = KeyboardType.Phone)
                EnabledSwitch(enabled, { enabled = it })
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Button(
                    onClick = {
                        error = null
                        actions.run(onError = { error = it.message }) {
                            shell.api.updateAdminStudent(
                                id,
                                AdminStudentUpdate(
                                    username = student.username,
                                    email = email.trim(),
                                    password = password.ifBlank { null },
                                    name = name.trim(),
                                    rollNo = rollNo.trim(),
                                    classId = requireNotNull(classId),
                                    dob = dob.trim().ifBlank { null },
                                    address = address.trim().ifBlank { null },
                                    parentContact = parentContact.trim().ifBlank { null },
                                    enabled = enabled,
                                ),
                            )
                            actions.toast("Student updated.")
                            shell.resetTo("a/students")
                        }
                    },
                    enabled = !actions.busy && classId != null,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) { Text(if (actions.busy) "Saving…" else "Save changes") }
            }
        }
    }
}

@Composable
fun AdminTeacherEditScreen(id: Long) {
    val shell = LocalShell.current
    val data = rememberLoad(id) { shell.api.adminTeacher(id) }
    val actions = rememberActions()
    var error by remember { mutableStateOf<String?>(null) }

    AppScaffold("Edit teacher") { padding ->
        LoadContent(data, Modifier.padding(padding)) { teacher ->
            var name by rememberSaveable(id) { mutableStateOf(teacher.name) }
            var email by rememberSaveable(id) { mutableStateOf(teacher.email) }
            var password by rememberSaveable(id) { mutableStateOf("") }
            var specialization by rememberSaveable(id) { mutableStateOf(teacher.subjectSpecialization.orEmpty()) }
            var contact by rememberSaveable(id) { mutableStateOf(teacher.contact.orEmpty()) }
            var enabled by rememberSaveable(id) { mutableStateOf(teacher.enabled) }

            EditFormColumn() {
                InfoCard("Account: ${teacher.username}") {
                    Text("Leave the password blank to keep the current one.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FormField("Full name", name, { name = it })
                FormField("Email", email, { email = it }, keyboardType = KeyboardType.Email)
                FormField("New password (optional)", password, { password = it }, password = true)
                FormField("Subject specialization", specialization, { specialization = it })
                FormField("Contact number", contact, { contact = it }, keyboardType = KeyboardType.Phone)
                EnabledSwitch(enabled, { enabled = it })
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Button(
                    onClick = {
                        error = null
                        actions.run(onError = { error = it.message }) {
                            shell.api.updateAdminTeacher(
                                id,
                                AdminTeacherUpdate(
                                    username = teacher.username,
                                    email = email.trim(),
                                    password = password.ifBlank { null },
                                    name = name.trim(),
                                    subjectSpecialization = specialization.trim().ifBlank { null },
                                    contact = contact.trim().ifBlank { null },
                                    enabled = enabled,
                                ),
                            )
                            actions.toast("Teacher updated.")
                            shell.resetTo("a/teachers")
                        }
                    },
                    enabled = !actions.busy,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) { Text(if (actions.busy) "Saving…" else "Save changes") }
            }
        }
    }
}

@Composable
fun AdminClassEditScreen(id: Long) {
    val shell = LocalShell.current
    val data = rememberLoad(id) {
        shell.api.adminClassEdit(id) to shell.api.adminTeachers()
    }
    val actions = rememberActions()
    var error by remember { mutableStateOf<String?>(null) }

    AppScaffold("Edit class") { padding ->
        LoadContent(data, Modifier.padding(padding)) { (schoolClass, teachers) ->
            var className by rememberSaveable(id) { mutableStateOf(schoolClass.className) }
            var section by rememberSaveable(id) { mutableStateOf(schoolClass.section) }
            var teacherId by rememberSaveable(id) { mutableStateOf(schoolClass.classTeacherId) }

            EditFormColumn() {
                FormField("Class name", className, { className = it })
                FormField("Section", section, { section = it })
                TeacherSelector(teachers, teacherId, { teacherId = it })
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Button(
                    onClick = {
                        error = null
                        actions.run(onError = { error = it.message }) {
                            shell.api.updateAdminClass(id, AdminClassUpdate(className.trim(), section.trim(), teacherId))
                            actions.toast("Class updated.")
                            shell.resetTo("a/classes")
                        }
                    },
                    enabled = !actions.busy,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) { Text(if (actions.busy) "Saving…" else "Save changes") }
            }
        }
    }
}

@Composable
fun AdminSubjectEditScreen(id: Long) {
    val shell = LocalShell.current
    val subject = rememberLoad(id) { shell.api.adminSubject(id) }
    val actions = rememberActions()
    var error by remember { mutableStateOf<String?>(null) }

    AppScaffold("Edit subject") { padding ->
        LoadContent(subject, Modifier.padding(padding)) { current ->
            var name by rememberSaveable(id) { mutableStateOf(current.name) }
            EditFormColumn() {
                FormField("Subject name", name, { name = it })
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Button(
                    onClick = {
                        error = null
                        actions.run(onError = { error = it.message }) {
                            shell.api.updateAdminSubject(id, AdminSubjectUpdate(name.trim()))
                            actions.toast("Subject updated.")
                            shell.resetTo("a/subjects")
                        }
                    },
                    enabled = !actions.busy,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) { Text(if (actions.busy) "Saving…" else "Save changes") }
            }
        }
    }
}

@Composable
private fun EditFormColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content,
    )
}

@Composable
private fun EnabledSwitch(enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Account enabled", modifier = Modifier.weight(1f))
        Switch(checked = enabled, onCheckedChange = onChange)
    }
}

@Composable
private fun TeacherSelector(teachers: List<TeacherInfo>, selectedId: Long?, onSelect: (Long?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text(teachers.find { it.id == selectedId }?.name ?: "No class teacher", modifier = Modifier.weight(1f))
            Icon(Icons.Default.ArrowDropDown, contentDescription = "Choose class teacher")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("No class teacher") },
                onClick = { onSelect(null); expanded = false },
            )
            teachers.forEach { teacher ->
                DropdownMenuItem(
                    text = { Text(teacher.name) },
                    onClick = { onSelect(teacher.id); expanded = false },
                )
            }
        }
    }
}
