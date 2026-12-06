package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.AppLanguage
import com.example.model.SavedProject
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppStrings
import java.io.File

@Composable
fun ProjectsLibrarySection(
    projects: List<SavedProject>,
    lang: AppLanguage,
    onOpenProject: (SavedProject) -> Unit,
    onRenameProject: (String, String) -> Unit,
    onDuplicateProject: (String) -> Unit,
    onDeleteProject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var renamingProject by remember { mutableStateOf<SavedProject?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("projects_library_section")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = AppStrings.projectsLibraryTitle(lang),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = AppStrings.projectsLibrarySubtitle(lang),
                    fontSize = 10.sp,
                    color = TextSecondary.copy(alpha = 0.8f)
                )
            }
            if (projects.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AccentCyan.copy(alpha = 0.14f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${projects.size}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentCyan
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (projects.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(StudioCard)
                    .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp)
                    .testTag("projects_empty_card"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentCyan.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = null,
                        tint = AccentCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = AppStrings.projectsEmptyTitle(lang),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = AppStrings.projectsEmptyDesc(lang),
                        fontSize = 11.sp,
                        color = TextSecondary,
                        lineHeight = 15.sp
                    )
                }
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(projects, key = { it.id }) { project ->
                    SavedProjectCard(
                        project = project,
                        lang = lang,
                        onOpen = { onOpenProject(project) },
                        onRequestRename = { renamingProject = project },
                        onDuplicate = { onDuplicateProject(project.id) },
                        onDelete = { onDeleteProject(project.id) }
                    )
                }
            }
        }
    }

    renamingProject?.let { target ->
        SaveProjectDialog(
            dialogTitle = AppStrings.renameProjectDialogTitle(lang),
            initialTitle = target.title,
            confirmLabel = AppStrings.done(lang),
            lang = lang,
            onConfirm = { newTitle ->
                onRenameProject(target.id, newTitle)
                renamingProject = null
            },
            onDismiss = { renamingProject = null }
        )
    }
}

@Composable
private fun SavedProjectCard(
    project: SavedProject,
    lang: AppLanguage,
    onOpen: () -> Unit,
    onRequestRename: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val relTime = remember(project.updatedAtMillis, lang) {
        AppStrings.formatRelativeSessionTime(
            editedAtMillis = project.updatedAtMillis,
            nowMillis = System.currentTimeMillis(),
            lang = lang
        )
    }

    Column(
        modifier = Modifier
            .width(188.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(StudioCard)
            .border(
                width = 1.dp,
                color = if (project.isAutoDraft) AccentAmber.copy(alpha = 0.45f) else StudioBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .bounceClickable(pressedScale = 0.96f, onClick = onOpen)
            .padding(10.dp)
            .testTag("project_card_${project.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(StudioBackground)
        ) {
            AsyncImage(
                model = File(project.thumbnailPath),
                contentDescription = project.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.72f))
                    .border(
                        0.75.dp,
                        if (project.isAutoDraft) AccentAmber.copy(alpha = 0.65f) else AccentCyan.copy(alpha = 0.55f),
                        RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (project.isAutoDraft) AppStrings.autoDraftBadge(lang) else AppStrings.savedProjectBadge(lang),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (project.isAutoDraft) AccentAmber else AccentCyan
                )
            }

            Box(modifier = Modifier.align(Alignment.TopEnd)) {
                IconButton(
                    onClick = { showMenu = true },
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("project_menu_${project.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = AppStrings.moreOptions(lang),
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier
                        .background(StudioCard)
                        .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                ) {
                    DropdownMenuItem(
                        text = { Text(AppStrings.projectRenameLabel(lang), color = TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onRequestRename()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(17.dp))
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(AppStrings.projectDuplicateLabel(lang), color = TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onDuplicate()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(17.dp))
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(AppStrings.deleteItemLabel(lang), color = ErrorRed, fontSize = 13.sp) },
                        onClick = {
                            showMenu = false
                            onDelete()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(17.dp))
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = project.title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = buildString {
                append(project.activeLookLabel)
                if (relTime.isNotEmpty()) {
                    append(" • ")
                    append(relTime)
                }
            },
            fontSize = 10.sp,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SaveProjectDialog(
    dialogTitle: String,
    initialTitle: String,
    confirmLabel: String,
    lang: AppLanguage,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        title = {
            Text(
                text = dialogTitle,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(48) },
                singleLine = true,
                placeholder = {
                    Text(
                        text = AppStrings.saveProjectPlaceholder(lang),
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentCyan,
                    unfocusedBorderColor = StudioBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = StudioCard,
                    unfocusedContainerColor = StudioCard
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_project_title_input")
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val clean = title.trim()
                    if (clean.isNotEmpty()) {
                        onConfirm(clean)
                    }
                },
                modifier = Modifier.testTag("save_project_confirm_button")
            ) {
                Text(confirmLabel, color = AccentCyan, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.cancel(lang), color = TextSecondary)
            }
        }
    )
}
