package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WritingPieceUi
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PieceCard

@Composable
fun LibraryScreen(
    selectedTabIndex: Int,
    savedPieces: List<WritingPieceUi>,
    myWorks: List<WritingPieceUi>,
    drafts: List<WritingPieceUi>,
    onTabSelect: (Int) -> Unit,
    onPieceClick: (WritingPieceUi) -> Unit,
    onBookmarkClick: (WritingPieceUi) -> Unit,
    onApplaudClick: (WritingPieceUi) -> Unit,
    onStartWriting: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tabTitles = listOf(
        stringResource(R.string.library_tab_saved) to savedPieces.size,
        stringResource(R.string.library_tab_my_works) to myWorks.size,
        stringResource(R.string.library_tab_drafts) to drafts.size
    )
    val currentList = when (selectedTabIndex) {
        0 -> savedPieces
        1 -> myWorks
        else -> drafts
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    text = stringResource(R.string.library_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        tabTitles.forEachIndexed { index, (label, count) ->
                            val active = index == selectedTabIndex
                            val bg by animateColorAsState(
                                targetValue = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                                label = "libTabBg"
                            )
                            val fg by animateColorAsState(
                                targetValue = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                label = "libTabFg"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(bg)
                                    .clickable { onTabSelect(index) }
                                    .padding(vertical = 10.dp)
                                    .testTag("library_tab_$index"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$label ($count)",
                                    color = fg,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (currentList.isEmpty()) {
                    item(key = "empty_lib") {
                        when (selectedTabIndex) {
                            0 -> EmptyStateView(
                                icon = Icons.Rounded.BookmarkBorder,
                                title = stringResource(R.string.empty_saved_title),
                                subtitle = stringResource(R.string.empty_saved_subtitle)
                            )
                            1 -> EmptyStateView(
                                icon = Icons.Rounded.EditNote,
                                title = stringResource(R.string.empty_my_works_title),
                                subtitle = stringResource(R.string.empty_my_works_subtitle),
                                actionLabel = stringResource(R.string.action_start_writing),
                                onAction = onStartWriting
                            )
                            else -> EmptyStateView(
                                icon = Icons.Rounded.Description,
                                title = stringResource(R.string.empty_drafts_title),
                                subtitle = stringResource(R.string.empty_drafts_subtitle),
                                actionLabel = stringResource(R.string.action_start_writing),
                                onAction = onStartWriting
                            )
                        }
                    }
                } else {
                    items(currentList, key = { it.id }) { piece ->
                        PieceCard(
                            piece = piece,
                            onClick = { onPieceClick(piece) },
                            onBookmarkClick = { onBookmarkClick(piece) },
                            onApplaudClick = { onApplaudClick(piece) }
                        )
                    }
                }
            }
        }
    }
}
