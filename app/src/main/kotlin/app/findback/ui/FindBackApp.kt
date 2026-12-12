package app.findback.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.findback.R
import app.findback.data.Images
import app.findback.domain.Memory
import app.findback.domain.Sighting
import java.io.File
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun FindBackApp(model: MemoryViewModel) {
    val gallery by model.gallery.collectAsStateWithLifecycle()
    val memory = gallery?.records?.find { it.id == model.selected }
    val screen = model.screen
    BackHandler(screen != Screen.HOME && screen != Screen.INTRO) { model.back() }

    MaterialExpressiveTheme(
        colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else expressiveLightColorScheme(),
        motionScheme = MotionScheme.expressive(),
    ) {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.safeDrawingPadding().imePadding().widthIn(max = 680.dp)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (screen != Screen.HOME && screen != Screen.INTRO) {
                        TextButton(shapes = ButtonDefaults.shapes(), onClick = model::back, enabled = !model.busy) { Text(stringResource(R.string.back)) }
                    }
                    Text(
                        stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                model.message?.let {
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.medium) {
                        Text(
                            stringResource(it),
                            Modifier.padding(12.dp).semantics { liveRegion = LiveRegionMode.Polite },
                        )
                    }
                }
                if (model.busy) LinearWavyProgressIndicator(Modifier.fillMaxWidth())
                when (screen) {
                    Screen.INTRO -> Intro(model::start)
                    Screen.HOME -> gallery?.let { Home(it, model) }
                        ?: if (model.message == null) CircularWavyProgressIndicator() else Unit
                    Screen.DETAIL -> if (memory == null) CircularWavyProgressIndicator() else Detail(memory, model)
                    Screen.CAMERA -> Camera(model)
                    else -> Editor(model)
                }
            }
        }
    }
}

@Composable
private fun Intro(start: () -> Unit) {
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(24.dp)) {
        BrandMark()
        Text(stringResource(R.string.intro), style = MaterialTheme.typography.displaySmallEmphasized)
        Text(stringResource(R.string.privacy))
        Text(stringResource(R.string.permission))
        PrimaryAction(R.string.start, start)
    }
}

@Composable
private fun Home(gallery: Gallery, model: MemoryViewModel) {
    val query by model.query.collectAsStateWithLifecycle()
    val matches = gallery.matches
    LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Text(stringResource(R.string.home), style = MaterialTheme.typography.headlineLargeEmphasized)
            PrimaryAction(R.string.create, { model.open(Screen.CREATE) }, Modifier.padding(vertical = 12.dp))
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { model.query.value = it.take(2048) },
                label = { Text(stringResource(R.string.ask)) },
                placeholder = { Text(stringResource(R.string.hint)) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                maxLines = 3,
                trailingIcon = {
                    if (query.isNotEmpty()) TextButton(shapes = ButtonDefaults.shapes(), onClick = { model.query.value = "" }) {
                        Text(stringResource(R.string.clear))
                    }
                },
            )
            Text(
                stringResource(R.string.fast),
                Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        item {
            when {
                gallery.records.isEmpty() -> Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.extraLarge,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        BrandMark(Modifier.size(72.dp))
                        Text(stringResource(R.string.empty), style = MaterialTheme.typography.titleMedium)
                    }
                }
                query.isBlank() -> Unit
                matches.isEmpty() -> Text(stringResource(R.string.none))
                matches.size == 1 -> Text(stringResource(R.string.one, matches.first().identity.name))
                else -> Text(pluralStringResource(R.plurals.many, matches.size, matches.size))
            }
        }
        itemsIndexed(matches, key = { _, item -> item.id }, contentType = { _, _ -> "memory" }) { index, memory ->
            ListItem(
                onClick = { model.open(Screen.DETAIL, memory) },
                modifier = Modifier.animateItem(),
                shapes = ListItemDefaults.segmentedShapes(index, matches.size),
                colors = ListItemDefaults.segmentedColors(),
                leadingContent = {
                    Photo(memory.latest.photo.file, Modifier.size(80.dp), ContentScale.Crop)
                },
                supportingContent = { Column { Stamp(memory.latest, true) } },
            ) {
                Text(memory.identity.name, style = MaterialTheme.typography.titleMediumEmphasized)
            }
        }
    }
}

@Composable
private fun Detail(memory: Memory, model: MemoryViewModel) {
    var confirm by rememberSaveable(memory.id) { mutableStateOf(false) }
    val identity = memory.identity
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Text(identity.name, style = MaterialTheme.typography.headlineLargeEmphasized)
            SuggestionChip(onClick = { model.open(Screen.EDIT, memory) }, label = {
                Text(stringResource(identity.priority.label))
            })
            listOf(identity.description, identity.keywords.aliases, identity.keywords.tags)
                .filter(String::isNotBlank).forEach { Text(it) }
        }
        item { SightingCard(memory.latest, true) }
        item {
            PrimaryAction(R.string.add, { model.open(Screen.ADD, memory) })
            OutlinedButton(onClick = { model.open(Screen.EDIT, memory) }, shapes = ButtonDefaults.shapes()) { Text(stringResource(R.string.edit)) }
            TextButton(shapes = ButtonDefaults.shapes(), onClick = { confirm = true }) {
                Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
            }
        }
        if (memory.history.size > 1) {
            item { Text(stringResource(R.string.history), style = MaterialTheme.typography.titleLargeEmphasized) }
            items(memory.history.drop(1), key = { it.id }, contentType = { "history" }) { SightingCard(it, false) }
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            text = { Text(stringResource(R.string.confirm, identity.name)) },
            confirmButton = {
                TextButton(shapes = ButtonDefaults.shapes(), onClick = { confirm = false; model.delete() }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = { TextButton(shapes = ButtonDefaults.shapes(), onClick = { confirm = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun SightingCard(sighting: Sighting, latest: Boolean) {
    Card(shape = MaterialTheme.shapes.extraLarge) {
        Photo(sighting.photo.file, Modifier.fillMaxWidth().height(240.dp))
        Column(Modifier.padding(16.dp)) {
            Stamp(sighting, latest)
            if (sighting.place.note.isNotBlank()) Text(sighting.place.note)
        }
    }
}

@Composable
private fun Stamp(sighting: Sighting, latest: Boolean) {
    Text(stringResource(if (latest) R.string.last else R.string.earlier, sighting.place.label))
    Text(DateFormat.getDateTimeInstance().format(Date(sighting.time)), style = MaterialTheme.typography.bodySmall)
}

@Composable
internal fun Photo(file: File, modifier: Modifier = Modifier, scale: ContentScale = ContentScale.Fit) {
    val edge = if (scale == ContentScale.Crop) 384 else 1280
    key(file) {
        val image by produceState<PhotoResult?>(null) {
            value = withContext(Dispatchers.IO) { PhotoResult(Images.decode(file, edge)) }
        }
        Box(modifier.clip(MaterialTheme.shapes.medium), contentAlignment = Alignment.Center) {
            if (image == null) {
                CircularWavyProgressIndicator()
            } else image?.bitmap?.let {
                Image(it.asImageBitmap(), stringResource(R.string.preview), Modifier.fillMaxSize(), contentScale = scale)
            } ?: Text(stringResource(R.string.missing))
        }
    }
}

private data class PhotoResult(val bitmap: android.graphics.Bitmap?)
