package com.example.composetutorial.ui.screens.user

import android.app.DatePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.composetutorial.data.model.Gender
import com.example.composetutorial.data.model.User
import com.example.composetutorial.ui.viewmodel.UserViewModel
import com.example.composetutorial.ui.viewmodel.UserViewModelFactory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ============================================================
// AddUserScreen.kt — Demonstrates form input + validation
// ============================================================
// KEY CONCEPTS SHOWN HERE:
//   • remember { mutableStateOf() } — local mutable state
//   • Controlled inputs (value + onValueChange pattern)
//   • isError + supportingText — inline field validation
//   • hasAttemptedSubmit pattern — don't show errors until submit
//   • verticalScroll — scrollable form layout
//   • RadioButton + selectable — grouped single-choice selection
// ============================================================
@Composable
fun AddUserScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val viewModel: UserViewModel = viewModel(
        factory = UserViewModelFactory(context.applicationContext as android.app.Application)
    )
    val calendar = Calendar.getInstance()

    // -------------------------------------------------------
    // remember { mutableStateOf("") }:
    //   'remember' keeps this value alive across recompositions.
    //   'mutableStateOf' makes it observable — when it changes,
    //   any composable that reads it is automatically recomposed.
    //
    //   'by' delegate: shorthand so you write 'firstName' instead
    //   of 'firstName.value' everywhere.
    //
    //   These are LOCAL UI states (no need for ViewModel).
    //   Only put state in ViewModel if it needs to survive
    //   screen navigation or be shared with other screens.
    // -------------------------------------------------------
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf(Gender.MALE.name) }

    // hasAttemptedSubmit: prevents showing error messages before the
    // user has even tried to submit. Better UX than showing errors immediately
    // when the form first opens (all fields would be red right away).
    var hasAttemptedSubmit by remember { mutableStateOf(false) }

    // Validation states: derived from hasAttemptedSubmit + field values.
    // These are plain Boolean values (not State objects) because they're
    // computed directly from State values — Compose will recompute them
    // automatically when firstName, hasAttemptedSubmit, etc. change.
    val firstNameError = hasAttemptedSubmit && firstName.isBlank()
    val lastNameError = hasAttemptedSubmit && lastName.isBlank()
    val dobError = hasAttemptedSubmit && dateOfBirth.isBlank()
    val addressError = hasAttemptedSubmit && address.isBlank()

    // rememberScrollState(): enables vertical scrolling for the Column.
    // The form may be taller than the screen (especially on small phones),
    // so we wrap it in verticalScroll to make it scrollable.
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Add New User",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // -------------------------------------------------------
        // OutlinedTextField with validation:
        //   value: the current text (state-driven, controlled input).
        //   onValueChange: called every keystroke — update state here.
        //   isError = true: turns the border and label red.
        //   supportingText: small text shown below the field.
        //                   Used here to show the error message.
        //                   Pass null when there's no message.
        //
        //   CONTROLLED INPUT pattern (same as React):
        //   State → UI (value), UI → State (onValueChange).
        //   The TextField NEVER manages its own text internally.
        // -------------------------------------------------------
        OutlinedTextField(
            value = firstName,
            onValueChange = { firstName = it },
            label = { Text("First Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = firstNameError,
            supportingText = if (firstNameError) {
                { Text("First name is required", color = MaterialTheme.colorScheme.error) }
            } else null
        )

        OutlinedTextField(
            value = lastName,
            onValueChange = { lastName = it },
            label = { Text("Last Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = lastNameError,
            supportingText = if (lastNameError) {
                { Text("Last name is required", color = MaterialTheme.colorScheme.error) }
            } else null
        )

        // readOnly = true: user can't type in this field directly.
        // enabled = false: grays out the field (just a display).
        // The actual value is set by the DatePickerDialog button below.
        OutlinedTextField(
            value = dateOfBirth,
            onValueChange = { },
            label = { Text("Date of Birth") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            readOnly = true,
            enabled = false,
            isError = dobError,
            supportingText = if (dobError) {
                { Text("Please pick a date of birth", color = MaterialTheme.colorScheme.error) }
            } else null
        )

        // DatePickerDialog is from the Android View system (not Compose).
        // We use interop here — LocalContext gives us the Activity context
        // needed to show View-based dialogs from Compose.
        Button(
            onClick = {
                DatePickerDialog(
                    context,
                    { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
                        val selectedDate = Calendar.getInstance().apply {
                            set(year, month, dayOfMonth)
                        }
                        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        dateOfBirth = dateFormat.format(selectedDate.time) // update state
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (dateOfBirth.isEmpty()) "Pick Date of Birth" else "Change Date: $dateOfBirth")
        }

        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Address") },
            modifier = Modifier.fillMaxWidth().height(100.dp),
            singleLine = false,
            maxLines = 4,
            isError = addressError,
            supportingText = if (addressError) {
                { Text("Address is required", color = MaterialTheme.colorScheme.error) }
            } else null
        )

        Text(
            text = "Gender",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.align(Alignment.Start)
        )

        // RadioButton group: iterate over Gender enum entries.
        // .selectable(): makes the entire Row tappable (not just the RadioButton).
        // This is the correct accessibility pattern for radio buttons.
        Column(modifier = Modifier.fillMaxWidth()) {
            Gender.entries.forEach { gender ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = selectedGender == gender.name,
                            onClick = { selectedGender = gender.name }
                        )
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedGender == gender.name,
                        onClick = { selectedGender = gender.name }
                    )
                    Text(text = gender.name, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                // Set flag so validation errors become visible
                hasAttemptedSubmit = true
                // Only proceed if all required fields are filled
                if (firstName.isNotBlank() && lastName.isNotBlank() &&
                    dateOfBirth.isNotBlank() && address.isNotBlank()
                ) {
                    viewModel.addUser(
                        User(
                            firstName = firstName,
                            lastName = lastName,
                            dateOfBirth = dateOfBirth,
                            address = address,
                            gender = selectedGender
                        )
                    )
                    // popBackStack(): go back to the previous screen (UserList/Home).
                    // This is the Compose Navigation equivalent of finish() / onBackPressed().
                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Add User", style = MaterialTheme.typography.labelLarge)
        }

        // OutlinedButton: same as Button but with outlined style (no fill).
        // Used for secondary/cancel actions.
        OutlinedButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Cancel", style = MaterialTheme.typography.labelLarge)
        }
    }
}
