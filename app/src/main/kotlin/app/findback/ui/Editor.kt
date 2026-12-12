package app.findback.ui

import android.Manifest
import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.findback.R
import app.findback.data.Transform
import app.findback.domain.Priority

internal val Priority.label
    get() = when (this) {
        Priority.LOW -> R.string.low
        Priority.MEDIUM -> R.string.medium
        Priority.HIGH -> R.string.high
    }

@Composable
internal fun Editor(model: MemoryViewModel) {
    val editing = model.screen == Screen.EDIT
    val adding = model.screen == Screen.ADD
    val identity = model.identity
    val place = model.place
    val valid = identity.name.isNotBlank() && (editing || (model.photo != null && place.label.isNotBlank()))

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val title = when {
            editing -> R.string.edit
            adding -> R.string.add
            else -> R.string.create
        }
        Text(stringResource(title), style = MaterialTheme.typography.headlineMediumEmphasized)
        if (adding) Text(identity.name)
        if (!editing) {
            Text(stringResource(R.string.required))
            PhotoControls(model)
        }
        if (!adding) {
            Field(R.string.name, identity.name) { model.identity = identity.copy(name = it) }
        }
        if (!editing) {
            Field(R.string.place, place.label) { model.place = place.copy(label = it) }
            Field(R.string.note, place.note) { model.place = place.copy(note = it) }
        }
        if (!adding) {
            Field(R.string.description, identity.description) { model.identity = identity.copy(description = it) }
            val keywords = identity.keywords
            Field(R.string.aliases, keywords.aliases) {
                model.identity = identity.copy(keywords = keywords.copy(aliases = it))
            }
            Field(R.string.tags, keywords.tags) {
                model.identity = identity.copy(keywords = keywords.copy(tags = it))
            }
            Text(stringResource(R.string.priority))
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
            ) {
                Priority.entries.forEach { option ->
                    ToggleButton(
                        checked = identity.priority == option,
                        onCheckedChange = { model.identity = identity.copy(priority = option) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentPadding = ButtonDefaults.ExtraSmallContentPadding,
                        shapes = when (option) {
                            Priority.LOW -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            Priority.MEDIUM -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            Priority.HIGH -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        },
                    ) { Text(stringResource(option.label)) }
                }
            }
        }
        PrimaryAction(R.string.save, model::save, enabled = valid && !model.busy)
    }
}

@Composable
private fun Field(label: Int, value: String, change: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { change(it.take(1024)) },
        label = { Text(stringResource(label)) },
        modifier = Modifier.fillMaxWidth(),
        maxLines = 4,
    )
}

@Composable
private fun PhotoControls(model: MemoryViewModel) {
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) model.pick(uri)
    }
    val permission = rememberLauncherForActivityResult(RequestPermission()) { granted ->
        if (granted) model.camera() else model.message = R.string.denied
    }
    model.photo?.let {
        Photo(it.file, Modifier.fillMaxWidth().height(200.dp))
        Row {
            TextButton(shapes = ButtonDefaults.shapes(), onClick = { model.transform(Transform.ROTATE) }, enabled = !model.busy) {
                Text(stringResource(R.string.rotate))
            }
            TextButton(shapes = ButtonDefaults.shapes(), onClick = { model.transform(Transform.CROP) }, enabled = !model.busy) {
                Text(stringResource(R.string.crop))
            }
        }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(shapes = ButtonDefaults.shapes(), onClick = { permission.launch(Manifest.permission.CAMERA) }, enabled = !model.busy) {
            Text(stringResource(R.string.camera))
        }
        OutlinedButton(
            shapes = ButtonDefaults.shapes(),
            enabled = !model.busy,
            onClick = {
                try {
                    picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                } catch (failure: ActivityNotFoundException) {
                    model.message = R.string.photo_error
                }
            },
        ) { Text(stringResource(R.string.pick)) }
    }
}
