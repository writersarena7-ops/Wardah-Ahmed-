package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CommentUi
import com.example.data.PaperMode
import com.example.data.PromptItem
import com.example.data.WriteLanguage
import com.example.data.WritingPieceUi
import com.example.data.rememberDecodedCoverImage
import com.example.ui.components.GenrePill
import com.example.ui.components.formatRelativeDate
import com.example.ui.components.shareWritingPiece
import com.example.ui.theme.ReaderIvoryBg
import com.example.ui.theme.ReaderIvoryInk
import com.example.ui.theme.ReaderNightBg
import com.example.ui.theme.ReaderNightInk
import com.example.ui.theme.ReaderNightMuted
import com.example.ui.theme.ReaderParchmentBg
import com.example.ui.theme.ReaderParchmentInk
import com.example.ui.theme.englishProseStyle
import com.example.ui.theme.urduBodyStyle
import com.example.ui.theme.urduLabelStyle
import com.example.ui.theme.urduTitleStyle

@Composable
fun ReaderScreen(
    piece: WritingPieceUi?,
    prompt: PromptItem?,
    comments: List<CommentUi>,
    paperMode: PaperMode,
    fontScale: Float,
    onBack: () -> Unit,
    onPaperModeChange: (PaperMode) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onToggleBookmark: (WritingPieceUi) -> Unit,
    onToggleApplause: (WritingPieceUi) -> Unit,
    onEdit: (WritingPieceUi) -> Unit,
    onDelete: (String) -> Unit,
    onAddComment: (WritingPieceUi, String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var showDeleteDialog by remember { mutableStateOf(false) }
    var commentDraft by remember { mutableStateOf("") }

    val paperBg by animateColorAsState(
        targetValue = when (paperMode) {
            PaperMode.PARCHMENT -> ReaderParchmentBg
            PaperMode.IVORY -> ReaderIvoryBg
            PaperMode.NIGHT -> ReaderNightBg
        },
        label = "paperBg"
    )
    val paperInk by animateColorAsState(
        targetValue = when (paperMode) {
            PaperMode.PARCHMENT -> ReaderParchmentInk
            PaperMode.IVORY -> ReaderIvoryInk
            PaperMode.NIGHT -> ReaderNightInk
        },
        label = "paperInk"
    )
    val mutedInk = if (paperMode == PaperMode.NIGHT) ReaderNightMuted else paperInk.copy(alpha = 0.62f)
    val dividerColor = if (paperMode == PaperMode.NIGHT) Color(0xFF2D2722) else paperInk.copy(alpha = 0.12f)
    val cardColor = if (paperMode == PaperMode.NIGHT) Color(0xFF1D1916) else Color.White.copy(alpha = 0.7f)

    Surface(
        modifier = modifier.fillMaxSize(),
        color = paperBg
    ) {
        if (piece == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Piece unavailable",
                        style = MaterialTheme.typography.titleMedium,
                        color = paperInk
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onBack) {
                        Text(stringResource(R.string.action_back))
                    }
                }
            }
            return@Surface
        }

        val isUrdu = piece.language == WriteLanguage.URDU
        val isCenteredPoetry = isUrdu && piece.genre.isPoetryGroup
        val applauseScale by animateFloatAsState(
            targetValue = if (piece.isApplauded) 1.22f else 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            label = "readerApplauseScale"
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
        ) {
            // Top Reader Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("reader_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = paperInk
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (piece.isOwnedByCurrentUser) {
                        IconButton(
                            onClick = { onEdit(piece) },
                            modifier = Modifier.testTag("reader_edit_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.action_edit),
                                tint = paperInk
                            )
                        }
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.testTag("reader_delete_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = paperInk.copy(alpha = 0.85f)
                            )
                        }
                    }
                    IconButton(
                        onClick = { shareWritingPiece(context, piece) },
                        modifier = Modifier.testTag("reader_share_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.action_share),
                            tint = paperInk
                        )
                    }
                    IconButton(
                        onClick = { onToggleBookmark(piece) },
                        modifier = Modifier.testTag("reader_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (piece.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.action_bookmark),
                            tint = if (piece.isBookmarked) MaterialTheme.colorScheme.tertiary else paperInk
                        )
                    }
                }
            }

            // Reading Controls Strip (Paper Mode + Font Size)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PaperMode.entries.forEach { mode ->
                        val active = mode == paperMode
                        val chipBg = when (mode) {
                            PaperMode.PARCHMENT -> ReaderParchmentBg
                            PaperMode.IVORY -> ReaderIvoryBg
                            PaperMode.NIGHT -> ReaderNightBg
                        }
                        val chipFg = if (mode == PaperMode.NIGHT) ReaderNightInk else ReaderParchmentInk
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onPaperModeChange(mode) }
                                .testTag("paper_mode_${mode.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = chipBg,
                            border = BorderStroke(
                                width = if (active) 2.dp else 1.dp,
                                color = if (active) MaterialTheme.colorScheme.primary else dividerColor
                            )
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = chipFg,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = { onFontScaleChange(-0.1f) },
                        modifier = Modifier.testTag("reader_font_minus")
                    ) {
                        Text("A-", color = paperInk, style = MaterialTheme.typography.titleSmall)
                    }
                    TextButton(
                        onClick = { onFontScaleChange(0.1f) },
                        modifier = Modifier.testTag("reader_font_plus")
                    ) {
                        Text("A+", color = paperInk, style = MaterialTheme.typography.titleSmall)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(dividerColor)
            )

            // Main Reading Scroll
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 22.dp)
                ) {
                    // Metadata header
                    item(key = "meta") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GenrePill(genre = piece.genre, language = piece.language)
                            if (piece.moodTag.isNotBlank()) {
                                Text(
                                    text = piece.moodTag,
                                    style = if (isUrdu) urduLabelStyle(11f) else MaterialTheme.typography.labelSmall,
                                    color = mutedInk
                                )
                            }
                            Text(
                                text = "• ${stringResource(R.string.reader_min_read, piece.readTimeMinutes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = mutedInk
                            )
                        }
                        if (prompt != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(
                                    alpha = if (paperMode == PaperMode.NIGHT) 0.25f else 0.65f
                                )
                            ) {
                                Text(
                                    text = "Arena Prompt: ${prompt.titleEn}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (paperMode == PaperMode.NIGHT) Color(0xFFFFDADE) else MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    // Optional Story Cover Photo Header
                    item(key = "cover_image") {
                        val coverBitmap = rememberDecodedCoverImage(piece.coverImageData)
                        if (coverBitmap != null) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, dividerColor)
                            ) {
                                Image(
                                    bitmap = coverBitmap,
                                    contentDescription = "Cover photo for ${piece.title}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                )
                            }
                        }
                    }

                    // Literary Title & Body
                    item(key = "content") {
                        Spacer(modifier = Modifier.height(16.dp))
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = if (isCenteredPoetry) Alignment.CenterHorizontally else Alignment.Start
                            ) {
                                Text(
                                    text = piece.title.ifBlank { if (isUrdu) "بے عنوان تحریر" else "Untitled Piece" },
                                    style = if (isUrdu) {
                                        urduTitleStyle(26f * fontScale)
                                    } else {
                                        MaterialTheme.typography.displaySmall.copy(
                                            fontSize = (28f * fontScale).sp,
                                            lineHeight = (36f * fontScale).sp
                                        )
                                    },
                                    color = paperInk,
                                    textAlign = if (isCenteredPoetry) TextAlign.Center else TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Author byline
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = piece.authorName.take(1).uppercase(),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (paperMode == PaperMode.NIGHT) Color(0xFFF26C6D) else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = piece.authorName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = paperInk
                                    )
                                    if (piece.authorPenName.isNotBlank()) {
                                        Text(
                                            text = "«${piece.authorPenName}»",
                                            style = if (piece.authorPenName.any { it in '\u0600'..'\u06FF' }) {
                                                urduLabelStyle(11.5f)
                                            } else {
                                                MaterialTheme.typography.labelMedium
                                            },
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = formatRelativeDate(piece.createdAtMillis),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = mutedInk
                                    )
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                // Ornamental rule
                                Box(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .height(2.dp)
                                        .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f))
                                )

                                Spacer(modifier = Modifier.height(22.dp))

                                Text(
                                    text = piece.body,
                                    style = if (isUrdu) {
                                        urduBodyStyle(19f * fontScale)
                                    } else {
                                        englishProseStyle(17.5f * fontScale)
                                    },
                                    color = paperInk,
                                    textAlign = if (isCenteredPoetry) TextAlign.Center else TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Applause & Share Action Bar
                    item(key = "actions") {
                        Spacer(modifier = Modifier.height(30.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onToggleApplause(piece)
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (piece.isApplauded) MaterialTheme.colorScheme.primary else cardColor,
                                    contentColor = if (piece.isApplauded) MaterialTheme.colorScheme.onPrimary else paperInk
                                ),
                                border = if (piece.isApplauded) null else BorderStroke(1.dp, dividerColor),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reader_applaud_btn")
                            ) {
                                Icon(
                                    imageVector = if (piece.isApplauded) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(19.dp)
                                        .scale(applauseScale)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isUrdu) {
                                        "داد (${piece.applauseCount})"
                                    } else {
                                        "Applaud (${piece.applauseCount})"
                                    },
                                    style = if (isUrdu) urduLabelStyle(12.5f) else MaterialTheme.typography.labelLarge
                                )
                            }

                            OutlinedButton(
                                onClick = { shareWritingPiece(context, piece) },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, dividerColor),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = paperInk),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.action_share),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    // Comments / Reflections Section
                    item(key = "comments_header") {
                        Spacer(modifier = Modifier.height(28.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(dividerColor)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.reader_comments_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = paperInk
                            )
                            Text(
                                text = "${comments.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = mutedInk
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        if (piece.isClassicShowcase) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = cardColor,
                                border = BorderStroke(1.dp, dividerColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Comments are live on community writings. Publish your own story or poem to invite reader reflections.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = mutedInk,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = commentDraft,
                                    onValueChange = { commentDraft = it },
                                    placeholder = {
                                        Text(
                                            text = if (isUrdu) {
                                                stringResource(R.string.reader_comments_hint_urdu)
                                            } else {
                                                stringResource(R.string.reader_comments_hint)
                                            },
                                            style = if (isUrdu) urduLabelStyle(11.5f) else MaterialTheme.typography.bodySmall,
                                            color = mutedInk
                                        )
                                    },
                                    maxLines = 3,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = cardColor,
                                        unfocusedContainerColor = cardColor,
                                        focusedTextColor = paperInk,
                                        unfocusedTextColor = paperInk,
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = dividerColor
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("reader_comment_input")
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (commentDraft.isNotBlank()) {
                                                onAddComment(piece, commentDraft)
                                                commentDraft = ""
                                            }
                                        },
                                        modifier = Modifier.testTag("reader_comment_send")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Send,
                                            contentDescription = stringResource(R.string.reader_send_comment),
                                            tint = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    if (comments.isEmpty()) {
                        item(key = "no_comments") {
                            Text(
                                text = stringResource(R.string.reader_no_comments),
                                style = MaterialTheme.typography.bodySmall,
                                color = mutedInk,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    } else {
                        items(comments, key = { it.id }) { comment ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = cardColor,
                                border = BorderStroke(1.dp, dividerColor)
                            ) {
                                CompositionLocalProvider(
                                    LocalLayoutDirection provides if (comment.scriptUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = comment.authorName,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = paperInk
                                            )
                                            Text(
                                                text = formatRelativeDate(comment.createdAtMillis),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = mutedInk
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = comment.content,
                                            style = if (comment.scriptUrdu) urduBodyStyle(14f) else MaterialTheme.typography.bodyMedium,
                                            color = paperInk.copy(alpha = 0.88f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "reader_bottom_spacer") {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.reader_delete_title)) },
            text = { Text(stringResource(R.string.reader_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        piece?.id?.let(onDelete)
                    }
                ) {
                    Text(
                        stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}
