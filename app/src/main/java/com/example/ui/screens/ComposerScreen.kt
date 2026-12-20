package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CoverImageUtils
import com.example.data.Genre
import com.example.data.PromptItem
import com.example.data.WriteLanguage
import com.example.data.WritingPieceUi
import com.example.data.countLines
import com.example.data.countWords
import com.example.data.rememberDecodedCoverImage
import com.example.ui.components.GenrePill
import com.example.ui.components.WriterChip
import com.example.ui.theme.englishProseStyle
import com.example.ui.theme.urduBodyStyle
import com.example.ui.theme.urduLabelStyle
import com.example.ui.theme.urduTitleStyle
import kotlinx.coroutines.launch

private val UrduQuickSymbols = listOf(
    "۔", "،", "؟", "—", "…", "«»", "؎", "؀", "\n\n"
)

@Composable
fun ComposerScreen(
    existingPiece: WritingPieceUi?,
    attachedPrompt: PromptItem?,
    initialLanguage: WriteLanguage?,
    initialGenre: Genre?,
    onClose: () -> Unit,
    onSave: (
        editingId: String?,
        title: String,
        body: String,
        language: WriteLanguage,
        genre: Genre,
        moodTag: String,
        promptId: String?,
        coverImageData: String,
        isDraft: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedLanguage by remember(existingPiece, initialLanguage, attachedPrompt) {
        mutableStateOf(
            existingPiece?.language
                ?: initialLanguage
                ?: attachedPrompt?.language
                ?: WriteLanguage.ENGLISH
        )
    }
    var selectedGenre by remember(existingPiece, initialGenre, attachedPrompt) {
        mutableStateOf(
            existingPiece?.genre
                ?: initialGenre
                ?: attachedPrompt?.genre
                ?: Genre.POETRY
        )
    }
    var title by remember(existingPiece) { mutableStateOf(existingPiece?.title.orEmpty()) }
    var body by remember(existingPiece) { mutableStateOf(existingPiece?.body.orEmpty()) }
    var moodTag by remember(existingPiece) { mutableStateOf(existingPiece?.moodTag.orEmpty()) }
    var coverImageData by remember(existingPiece) { mutableStateOf(existingPiece?.coverImageData.orEmpty()) }
    var isProcessingCover by remember { mutableStateOf(false) }
    var coverError by remember { mutableStateOf<String?>(null) }
    var isPreviewMode by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val coverPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessingCover = true
            coverError = null
            scope.launch {
                CoverImageUtils.encodeUriToCompactDataUrl(context, uri)
                    .onSuccess { encoded ->
                        coverImageData = encoded
                    }
                    .onFailure { err ->
                        coverError = err.localizedMessage ?: "Could not load selected image."
                    }
                isProcessingCover = false
            }
        }
    }

    val coverBitmap = rememberDecodedCoverImage(coverImageData)
    val isUrdu = selectedLanguage == WriteLanguage.URDU
    val wordCount = remember(body) { countWords(body) }
    val lineCount = remember(body) { countLines(body) }
    val scrollState = rememberScrollState()
    val emptyErrorText = stringResource(R.string.composer_validation_empty)

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
        ) {
            // Top Studio Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("composer_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_back),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Text(
                        text = if (existingPiece == null) {
                            stringResource(R.string.composer_new_title)
                        } else {
                            stringResource(R.string.composer_edit_title)
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                OutlinedButton(
                    onClick = { isPreviewMode = !isPreviewMode },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .testTag("composer_preview_toggle")
                ) {
                    Icon(
                        imageVector = if (isPreviewMode) Icons.Rounded.Edit else Icons.Rounded.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPreviewMode) {
                            stringResource(R.string.action_edit_mode)
                        } else {
                            stringResource(R.string.action_preview)
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            // Scrollable Studio Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 700.dp)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    if (attachedPrompt != null) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = stringResource(R.string.composer_prompt_attached, attachedPrompt.titleEn),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = attachedPrompt.targetGuide,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    if (isPreviewMode) {
                        // Literary Preview Card
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            CompositionLocalProvider(
                                LocalLayoutDirection provides if (isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = if (isUrdu && selectedGenre.isPoetryGroup) {
                                        Alignment.CenterHorizontally
                                    } else {
                                        Alignment.Start
                                    }
                                ) {
                                    if (coverBitmap != null) {
                                        Image(
                                            bitmap = coverBitmap,
                                            contentDescription = "Story cover preview",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(190.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                    }
                                    GenrePill(genre = selectedGenre, language = selectedLanguage)
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = title.ifBlank { if (isUrdu) "بے عنوان تحریر" else "Untitled Piece" },
                                        style = if (isUrdu) urduTitleStyle(24f) else MaterialTheme.typography.displaySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = if (isUrdu && selectedGenre.isPoetryGroup) TextAlign.Center else TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(48.dp)
                                            .height(2.dp)
                                            .background(MaterialTheme.colorScheme.tertiary)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = body.ifBlank { if (isUrdu) "یہاں آپ کی تحریر نظر آئے گی…" else "Your writing preview will appear here…" },
                                        style = if (isUrdu) urduBodyStyle(18f) else englishProseStyle(17f),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = if (isUrdu && selectedGenre.isPoetryGroup) TextAlign.Center else TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    } else {
                        // Language Switcher (English LTR <-> Urdu RTL)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(modifier = Modifier.padding(3.dp)) {
                                    WriteLanguage.entries.forEach { lang ->
                                        val selected = lang == selectedLanguage
                                        val bg by animateColorAsState(
                                            targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            label = "composerLangBg"
                                        )
                                        val fg by animateColorAsState(
                                            targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            label = "composerLangFg"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(bg)
                                                .clickable { selectedLanguage = lang }
                                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                                .testTag("composer_lang_${lang.code.lowercase()}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = lang.labelNative,
                                                color = fg,
                                                style = if (lang == WriteLanguage.URDU) {
                                                    urduLabelStyle(12f)
                                                } else {
                                                    MaterialTheme.typography.labelLarge
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "${stringResource(R.string.composer_words_count, wordCount)} • ${stringResource(R.string.composer_lines_count, lineCount)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Genre Selector Row
                        Text(
                            text = stringResource(R.string.composer_genre_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(Genre.entries, key = { it.id }) { genre ->
                                WriterChip(
                                    label = genre.displayLabel(selectedLanguage),
                                    selected = selectedGenre == genre,
                                    onClick = { selectedGenre = genre },
                                    isUrdu = isUrdu,
                                    testTag = "composer_genre_${genre.id.lowercase()}"
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Story Cover Photo Picker (zero-permission Android Photo Picker)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.PhotoLibrary,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (isUrdu) "تحریر کی کور تصویر" else "Story Cover Photo",
                                            style = if (isUrdu) urduLabelStyle(12f) else MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = if (coverBitmap != null) "Attached" else "Optional",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (coverBitmap != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (isProcessingCover) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 18.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Preparing cover photo…",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else if (coverBitmap != null) {
                                    Image(
                                        bitmap = coverBitmap,
                                        contentDescription = "Selected story cover photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(172.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                coverPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("composer_change_cover_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.AddPhotoAlternate,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Change Photo",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                coverImageData = ""
                                                coverError = null
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("composer_remove_cover_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Remove",
                                                color = MaterialTheme.colorScheme.error,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                } else {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable {
                                                coverPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            }
                                            .testTag("composer_pick_cover_btn"),
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.AddPhotoAlternate,
                                                contentDescription = "Add cover photo",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = if (isUrdu) "گیلری سے تصویر شامل کریں" else "Add Cover Photo",
                                                    style = if (isUrdu) urduLabelStyle(12f) else MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "Synced live across devices with your writing",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                if (coverError != null) {
                                    Text(
                                        text = coverError.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Writing Canvas
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            CompositionLocalProvider(
                                LocalLayoutDirection provides if (isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    BasicTextField(
                                        value = title,
                                        onValueChange = {
                                            title = it
                                            validationError = null
                                        },
                                        textStyle = (if (isUrdu) urduTitleStyle(21f) else MaterialTheme.typography.headlineMedium).copy(
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                        decorationBox = { innerTextField ->
                                            Box(modifier = Modifier.fillMaxWidth()) {
                                                if (title.isEmpty()) {
                                                    Text(
                                                        text = if (isUrdu) {
                                                            stringResource(R.string.composer_title_hint_ur)
                                                        } else {
                                                            stringResource(R.string.composer_title_hint_en)
                                                        },
                                                        style = if (isUrdu) urduTitleStyle(20f) else MaterialTheme.typography.headlineMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                                    )
                                                }
                                                innerTextField()
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("composer_title_input")
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    BasicTextField(
                                        value = body,
                                        onValueChange = {
                                            body = it
                                            validationError = null
                                        },
                                        textStyle = (if (isUrdu) urduBodyStyle(18f) else englishProseStyle(16.5f)).copy(
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                        decorationBox = { innerTextField ->
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(260.dp)
                                            ) {
                                                if (body.isEmpty()) {
                                                    Text(
                                                        text = if (isUrdu) {
                                                            stringResource(R.string.composer_body_hint_ur)
                                                        } else {
                                                            stringResource(R.string.composer_body_hint_en)
                                                        },
                                                        style = if (isUrdu) urduBodyStyle(16.5f) else englishProseStyle(16f),
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                                    )
                                                }
                                                innerTextField()
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("composer_body_input")
                                    )
                                }
                            }
                        }

                        if (validationError != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = validationError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Mood / Tag Optional Field
                        OutlinedTextField(
                            value = moodTag,
                            onValueChange = { moodTag = it },
                            label = {
                                Text(
                                    text = if (isUrdu) {
                                        stringResource(R.string.composer_mood_hint_ur)
                                    } else {
                                        stringResource(R.string.composer_mood_hint)
                                    },
                                    style = if (isUrdu) urduLabelStyle(11.5f) else MaterialTheme.typography.bodySmall
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("composer_mood_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            // Quick Urdu Punctuation & Couplet Helper Toolbar
            if (isUrdu && !isPreviewMode) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item(key = "urdu_helper_label") {
                            Text(
                                text = "رموز",
                                style = urduLabelStyle(11f),
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                        }
                        items(UrduQuickSymbols) { symbol ->
                            val label = if (symbol == "\n\n") "بند ↵" else symbol
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { body += symbol },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = label,
                                    style = urduLabelStyle(13f),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Action Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (title.isBlank() && body.isBlank()) {
                                validationError = emptyErrorText
                            } else {
                                onSave(
                                    existingPiece?.id,
                                    title.ifBlank { if (isUrdu) "مسودہ" else "Untitled Draft" },
                                    body,
                                    selectedLanguage,
                                    selectedGenre,
                                    moodTag,
                                    attachedPrompt?.id ?: existingPiece?.promptId,
                                    coverImageData,
                                    true
                                )
                            }
                        },
                        enabled = !isProcessingCover,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("composer_save_draft_btn")
                    ) {
                        Text(
                            text = stringResource(R.string.action_save_draft),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Button(
                        onClick = {
                            if (title.isBlank() && body.isBlank()) {
                                validationError = emptyErrorText
                            } else {
                                onSave(
                                    existingPiece?.id,
                                    title.ifBlank { if (isUrdu) "بے عنوان تحریر" else "Untitled Piece" },
                                    body,
                                    selectedLanguage,
                                    selectedGenre,
                                    moodTag,
                                    attachedPrompt?.id ?: existingPiece?.promptId,
                                    coverImageData,
                                    false
                                )
                            }
                        },
                        enabled = !isProcessingCover,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("composer_publish_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (existingPiece != null && !existingPiece.isDraft) {
                                stringResource(R.string.action_update)
                            } else {
                                stringResource(R.string.action_publish)
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }
    }
}
