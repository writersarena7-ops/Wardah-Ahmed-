package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Genre
import com.example.data.LanguageFilter
import com.example.data.PromptItem
import com.example.data.WritingPieceUi
import com.example.ui.ArenaFilterState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LanguageSegmentedToggle
import com.example.ui.components.PieceCard
import com.example.ui.components.WriterChip
import com.example.ui.theme.urduLabelStyle
import com.example.ui.theme.urduTitleStyle

@Composable
fun ArenaFeedScreen(
    pieces: List<WritingPieceUi>,
    featuredPrompt: PromptItem?,
    filterState: ArenaFilterState,
    onLanguageFilterChange: (LanguageFilter) -> Unit,
    onGenreFilterChange: (Genre?) -> Unit,
    onSearchToggle: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onPieceClick: (String) -> Unit,
    onBookmarkClick: (WritingPieceUi) -> Unit,
    onApplaudClick: (WritingPieceUi) -> Unit,
    onWriteForPrompt: (PromptItem) -> Unit,
    onStartWriting: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(bottom = 104.dp)
        ) {
            item(key = "header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_writer_arena_logo),
                                contentDescription = stringResource(R.string.app_name),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "English",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                    Text(
                                        text = "اردو ادب",
                                        style = urduLabelStyle(11.5f),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            IconButton(
                                onClick = { onSearchToggle(!filterState.isSearchActive) },
                                modifier = Modifier.testTag("arena_search_toggle")
                            ) {
                                Icon(
                                    imageVector = if (filterState.isSearchActive) Icons.Rounded.Close else Icons.Rounded.Search,
                                    contentDescription = stringResource(R.string.action_search),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = filterState.isSearchActive,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        OutlinedTextField(
                            value = filterState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.search_hint),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (filterState.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_clear))
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .testTag("arena_search_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LanguageSegmentedToggle(
                        selected = filterState.languageFilter,
                        onSelect = onLanguageFilterChange
                    )
                }
            }

            if (featuredPrompt != null && !filterState.isSearchActive && filterState.searchQuery.isBlank()) {
                item(key = "hero_prompt") {
                    FeaturedPromptHeroCard(
                        prompt = featuredPrompt,
                        onWriteClick = { onWriteForPrompt(featuredPrompt) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )
                }
            }

            item(key = "genre_chips") {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp, bottom = 6.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "genre_all") {
                        WriterChip(
                            label = stringResource(R.string.lang_all),
                            selected = filterState.selectedGenre == null,
                            onClick = { onGenreFilterChange(null) },
                            testTag = "genre_chip_all"
                        )
                    }
                    items(Genre.entries, key = { it.id }) { genre ->
                        val useUrduLabel = filterState.languageFilter == LanguageFilter.URDU
                        WriterChip(
                            label = if (useUrduLabel) genre.labelUr else genre.labelEn,
                            selected = filterState.selectedGenre == genre,
                            onClick = {
                                onGenreFilterChange(if (filterState.selectedGenre == genre) null else genre)
                            },
                            isUrdu = useUrduLabel,
                            testTag = "genre_chip_${genre.id.lowercase()}"
                        )
                    }
                }
            }

            item(key = "section_heading") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (filterState.selectedGenre != null) {
                            "${filterState.selectedGenre.labelEn} • ${filterState.selectedGenre.labelUr}"
                        } else {
                            stringResource(R.string.section_latest_works)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${pieces.size} works",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (pieces.isEmpty()) {
                item(key = "empty_feed") {
                    EmptyStateView(
                        icon = Icons.Rounded.AutoStories,
                        title = stringResource(R.string.empty_feed_title),
                        subtitle = stringResource(R.string.empty_feed_subtitle),
                        actionLabel = stringResource(R.string.action_start_writing),
                        onAction = onStartWriting
                    )
                }
            } else {
                items(pieces, key = { it.id }) { piece ->
                    PieceCard(
                        piece = piece,
                        onClick = { onPieceClick(piece.id) },
                        onBookmarkClick = { onBookmarkClick(piece) },
                        onApplaudClick = { onApplaudClick(piece) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedPromptHeroCard(
    prompt: PromptItem,
    onWriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onWriteClick)
            .testTag("featured_prompt_card"),
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 3.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_arena_hero),
                contentDescription = "Weekly literary writing prompt banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xBB121212),
                                Color(0x9E1A1113),
                                Color(0xE8121212)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF26C6D).copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, Color(0xFFFFB5BC).copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = stringResource(R.string.featured_prompt_label),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFFE6E8),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = prompt.targetGuide,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF5E6E8)
                    )
                }

                Column {
                    Text(
                        text = prompt.titleEn,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFFFFFFF),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = prompt.titleUr,
                            style = urduTitleStyle(15.5f),
                            color = Color(0xFFFFC2C7),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = prompt.descriptionEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFF7ECEE).copy(alpha = 0.92f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp)
                        )
                        Button(
                            onClick = onWriteClick,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFF26C6D),
                                contentColor = Color(0xFFFFFFFF)
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("hero_write_entry_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_join_prompt),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
