package com.dev.timeflow.View.Screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Code
import com.composables.icons.lucide.Contrast
import com.composables.icons.lucide.DatabaseBackup
import com.composables.icons.lucide.Dock
import com.composables.icons.lucide.Github
import com.composables.icons.lucide.Info
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Palette
import com.composables.icons.lucide.Paintbrush
import com.composables.icons.lucide.Settings
import com.composables.icons.lucide.SlidersHorizontal
import com.composables.icons.lucide.Star
import com.composables.icons.lucide.Sun
import com.composables.icons.lucide.Twitter
import com.composables.icons.lucide.Type
import com.composables.icons.lucide.User
import com.dev.timeflow.BuildConfig
import com.dev.timeflow.Data.Model.BodyFont
import com.dev.timeflow.Data.Model.ColorSpecVersion
import com.dev.timeflow.Data.Model.ContrastLevel
import com.dev.timeflow.Data.Model.ThemePreferences
import com.dev.timeflow.Data.Model.ThemeType
import com.dev.timeflow.R
import com.dev.timeflow.View.utils.joinedBlockShape
import com.dev.timeflow.Viewmodel.TaskAndEventViewModel
import com.dev.timeflow.Viewmodel.ThemeViewModel
import com.materialkolor.PaletteStyle
import kotlinx.coroutines.launch

private const val PRIVACY_POLICY = "https://timeflow.framer.website/privacypolicy"
private const val GITHUB_REPO = "https://github.com/dev778g-me/TimeFlow"
private const val DEVELOPER_PROFILE = "https://github.com/dev778g-me/"
private const val DEVELOPER_TWITTER = "https://x.com/Dev778g"
private const val PLAY_STORE =
    "https://play.google.com/store/apps/details?id=com.dev.timeflow"

private data class SeedSwatch(val label: String, val argb: Long?)

private val seedSwatches = listOf(
    SeedSwatch("Default", null),
    SeedSwatch("Red", 0xFFD7263D),
    SeedSwatch("Orange", 0xFFF4511E),
    SeedSwatch("Amber", 0xFFF9A825),
    SeedSwatch("Green", 0xFF43A047),
    SeedSwatch("Teal", 0xFF00897B),
    SeedSwatch("Cyan", 0xFF00ACC1),
    SeedSwatch("Blue", 0xFF1E88E5),
    SeedSwatch("Indigo", 0xFF3949AB),
    SeedSwatch("Purple", 0xFF8E24AA),
    SeedSwatch("Pink", 0xFFD81B60),
    SeedSwatch("Brown", 0xFF6D4C41),
    SeedSwatch("Slate", 0xFF546E7A),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onNavigateToBackup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val themeViewModel: ThemeViewModel = hiltViewModel()
    val preferences by themeViewModel.themePreferences.collectAsState()
    val taskAndEventViewModel: TaskAndEventViewModel = hiltViewModel()
    val name by taskAndEventViewModel.readName().collectAsStateWithLifecycle("")
    var showNameChange by rememberSaveable { mutableStateOf(false) }
    var userName by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current

    fun openUrl(url: String) {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    }

    val themeTypeInteraction = List(ThemeType.entries.size){
        remember { MutableInteractionSource() }
    }
    if (showNameChange) {
        NameChangeSheet(
            savedName = name,
            userName = userName,
            onUserNameChange = { userName = it },
            onDismiss = {
                userName = ""
                showNameChange = false
            },
            onSave = { newName ->
                taskAndEventViewModel.saveName(name = newName)
                userName = ""
                showNameChange = false
            }
        )
    }

    Scaffold(
        topBar = {
            LargeTopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Navigate back"
                        )
                    }
                },
                title = { Text(text = "Settings") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding()
                )
                .padding(bottom = 24.dp)
        ) {
            GeneralSection(
                name = name,
                onChangeName = { showNameChange = true },
                onBackup = onNavigateToBackup
            )
            AppearanceSection(preferences, themeViewModel = themeViewModel, themeInteraction = themeTypeInteraction)
            AnimatedVisibility(
                visible = !preferences.isDynamicTheme,
                enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
                exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
            ) {
                ColorsSection(preferences, themeViewModel)
            }
            FontSection(preferences, themeViewModel)
            AboutSection(::openUrl)
        }
    }
}
@Composable
private fun IconContainer(
    imageVector: ImageVector
){
    Box(modifier = Modifier
        .clip(CircleShape)
        .size(48.dp)
        .background(color = MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center){
        Icon(imageVector = imageVector, contentDescription = imageVector.name, tint = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}
@Composable
private fun GeneralSection(
    name: String,
    onChangeName: () -> Unit,
    onBackup: () -> Unit,
) {
    SettingsSection(title = "General", icon = { Icon(Lucide.Settings, null, tint = MaterialTheme.colorScheme.primary) }) {
        SettingsGroup {
            ListItem(
                modifier = Modifier.padding(bottom = 1.dp),
                onClick = onChangeName,
                shapes = ListItemDefaults.shapes(
                    shape = joinedBlockShape(isFirst = true, isLast = false),
                    pressedShape = CircleShape,
                    hoveredShape = CircleShape
                ),
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                leadingContent = {
                  IconContainer(imageVector = Lucide.User)
                },
                verticalAlignment = Alignment.CenterVertically,
                supportingContent = {
                    Text(name.ifEmpty { "Add a name to personalize your profile" })
                },
                trailingContent = {
                    Icon(
                        imageVector = Lucide.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            ) {
                Text(if (name.isEmpty()) "Set your name" else "Your name")
            }
            ListItem(
                modifier = Modifier.padding(vertical = 1.dp),
                onClick = onBackup,
                shapes = ListItemDefaults.shapes(
                    shape = joinedBlockShape(isFirst = false, isLast = true),
                    pressedShape = CircleShape,
                    hoveredShape = CircleShape
                ),
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                leadingContent = {
                    IconContainer(imageVector = Lucide.DatabaseBackup)
                },
                verticalAlignment = Alignment.CenterVertically,
                supportingContent = {
                    Text("Export your data or restore from a backup")
                },
                trailingContent = {
                    Icon(
                        imageVector = Lucide.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            ) {
                Text("Backup & restore")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NameChangeSheet(
    savedName: String,
    userName: String,
    onUserNameChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()

                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                value = userName,
                onValueChange = onUserNameChange,
                placeholder = { Text("What should we call you?") },
                label = { Text("Your name") }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                enabled = userName.isNotEmpty(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                onClick = { onSave(userName) }
            ) {
                Text(
                    modifier = Modifier.padding(vertical = 8.dp),
                    text = if (savedName.isEmpty()) "Save" else "Update"
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> ChoicePickerSheet(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    icon: ImageVector? = null,
    onDismiss: () -> Unit,
    onSelect: (T) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                options.forEachIndexed { index, option ->
                    val isFirst = index == 0
                    val isLast = index == options.lastIndex
                    val isSelected = option == selected
                    ListItem(
                        selected = isSelected,
                        onClick = {
                            scope.launch { sheetState.hide() }.invokeOnCompletion { onSelect(option) }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(joinedBlockShape(isFirst = isFirst, isLast = isLast))
                            .padding(vertical = 1.dp),
                        colors = ListItemDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedContentColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTrailingContentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shapes = ListItemDefaults.shapes(
                            pressedShape = CircleShape
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        trailingContent = {
                            if (isSelected) {
                                Icon(imageVector = Lucide.Check, "Checked")
                            }
                        }
                    ) {
                        Text(label(option))
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun AppearanceSection(
    preferences: ThemePreferences,
    themeInteraction : List<MutableInteractionSource> ,
    themeViewModel: ThemeViewModel,
) {
    SettingsSection(title = "Appearance", icon = { Icon(Lucide.Sun, null, tint = MaterialTheme.colorScheme.primary) }) {
        SettingsGroup {
            Column(
                modifier = Modifier
                    .padding(bottom = 1.dp)
                    .clip(joinedBlockShape(isFirst = true, isLast = false))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Text(
                    text = "Theme",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp)
                )

                ButtonGroup(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    overflowIndicator = {} ,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    ThemeType.entries.forEachIndexed { index, type ->
                        val interaction = themeInteraction[index]
                        customItem(buttonGroupContent = {
                            ToggleButton(
                                shapes = when(index){
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    1 -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                    2 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                },
                                interactionSource = interaction,
                                colors = ToggleButtonDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                modifier = Modifier
                                    .weight(1f)
                                    .animateWidth(interaction),
                                checked = preferences.themeType == type,
                                onCheckedChange = { themeViewModel.setThemeType(type)}
                            ) {
                                Text(type.name)
                            }
                        } , menuContent = {})
                    }
                }

            }
            ListItem(
                modifier = Modifier.padding(vertical = 1.dp),
                onClick = {},
                shapes = ListItemDefaults.shapes(
                    shape = joinedBlockShape(isFirst = false, isLast = false),
                    pressedShape = CircleShape,
                    hoveredShape = CircleShape
                ),
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                verticalAlignment = Alignment.CenterVertically,
                supportingContent = {
                    Text("Take colors from your wallpaper. Turn off to customize below.")
                },
                trailingContent = {
                    Switch(
                        checked = preferences.isDynamicTheme,
                        onCheckedChange = { themeViewModel.setDynamicTheme(it) }
                    )
                }
            ) {
                Text("Dynamic colors")
            }
            ListItem(
                modifier = Modifier.padding(vertical = 1.dp),
                onClick = {},
                shapes = ListItemDefaults.shapes(
                    shape = joinedBlockShape(isFirst = false, isLast = true),
                    pressedShape = CircleShape,
                    hoveredShape = CircleShape
                ),
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                verticalAlignment = Alignment.CenterVertically,
                supportingContent = {
                    Text("Use pure black backgrounds for a darker, battery-friendly experience.")
                },
                trailingContent = {
                    Switch(
                        checked = preferences.isAmoled,
                        onCheckedChange = { themeViewModel.setAmoledMode(it) }
                    )
                }
            ) {
                Text("AMOLED Mode")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorsSection(
    preferences: ThemePreferences,
    themeViewModel: ThemeViewModel,
) {
    SettingsSection(title = "Colors", icon = { Icon(Lucide.Palette, null, tint = MaterialTheme.colorScheme.primary) }) {
        SettingsGroup {
           Column(
              modifier = Modifier
                  .padding(bottom = 1.dp)
                  .clip(joinedBlockShape(isFirst = true, isLast = false))
                  .background(color = MaterialTheme.colorScheme.surfaceContainer)
           ){
               SectionLabel("Seed color")
               FlowRow(
                   modifier = Modifier
                       .fillMaxWidth()
                       .padding(horizontal = 16.dp, vertical = 12.dp),
                   horizontalArrangement = Arrangement.spacedBy(8.dp),
                   verticalArrangement = Arrangement.spacedBy(2.dp)
               ) {
                   seedSwatches.forEach { swatch ->
                       Swatch(
                           swatch = swatch,
                           selected = swatch.argb == preferences.seedColor,
                           onClick = { themeViewModel.setSeedColor(swatch.argb) }
                       )
                   }
               }
           }

            ChipRow(
                title = "Palette style",
                icon = { Icon(Lucide.Paintbrush, contentDescription = null) },
                options = PaletteStyle.entries.map { it.name to it.name },
                selected = preferences.paletteStyle,
                shape = joinedBlockShape(isFirst = false, isLast = false),
                onSelect = { themeViewModel.setPaletteStyle(it) }
            )

            ChipRow(
                title = "Color spec",
                icon = { Icon(Lucide.SlidersHorizontal, contentDescription = null) },
                options = ColorSpecVersion.entries.map { it.name to it.code.toString() },
                selected = preferences.colorSpecVersion.name,
                shape = joinedBlockShape(isFirst = false, isLast = false),
                onSelect = { name ->
                    themeViewModel.setColorSpecVersion(
                        ColorSpecVersion.entries.first { it.name == name }
                    )
                }
            )

            ChipRow(
                title = "Contrast",
                icon = { Icon(Lucide.Contrast, contentDescription = null) },
                options = ContrastLevel.entries.map { it.name to it.name },
                selected = preferences.contrastLevel.name,
                shape = joinedBlockShape(isFirst = false, isLast = true),
                onSelect = { name ->
                    themeViewModel.setContrastLevel(
                        ContrastLevel.entries.first { it.name == name }
                    )
                }
            )
        }
    }
}

@Composable
private fun FontSection(
    preferences: ThemePreferences,
    themeViewModel: ThemeViewModel,
) {
    var showFontSheet by rememberSaveable { mutableStateOf(false) }

    SettingsSection(title = "Font", icon = { Icon(Lucide.Type, null, tint = MaterialTheme.colorScheme.primary) }) {
        SettingsGroup {
            ListItem(
                modifier = Modifier.padding(bottom = 1.dp),
                onClick = { showFontSheet = true },
                shapes = ListItemDefaults.shapes(
                    shape = joinedBlockShape(isFirst = true, isLast = true),
                    pressedShape = CircleShape,
                    hoveredShape = CircleShape
                ),
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                verticalAlignment = Alignment.CenterVertically,
                supportingContent = { Text(preferences.bodyFont.label) },
                trailingContent = {
                    Icon(
                        imageVector = Lucide.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            ) {
                Text("Font style")
            }
        }
    }

    if (showFontSheet) {
        ChoicePickerSheet(
            title = "Font style",
            options = BodyFont.entries,
            selected = preferences.bodyFont,
            label = { it.label },
            onDismiss = { showFontSheet = false },
            onSelect = { themeViewModel.setBodyFont(it) },
        )
    }
}

@Composable
private fun AboutSection(onOpenUrl: (String) -> Unit) {
    SettingsSection(title = "About", icon = { Icon(Lucide.Info, null, tint = MaterialTheme.colorScheme.primary) }) {
        SettingsGroup {
            ListItem(
                modifier = Modifier.padding(bottom = 1.dp),
                onClick = {},
                shapes = ListItemDefaults.shapes(
                    shape = joinedBlockShape(isFirst = true, isLast = false),
                    pressedShape = CircleShape,
                    hoveredShape = CircleShape
                ),
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                leadingContent = {
                    Image(
                        modifier = Modifier.size(48.dp),
                        painter = painterResource(id = R.drawable.timeflow_mono_logo),
                        contentDescription = null
                    )
                },
                verticalAlignment = Alignment.CenterVertically,
                supportingContent = { Text("Version ${BuildConfig.VERSION_NAME}") },
                trailingContent = {
                    FilledTonalIconButton(onClick = { onOpenUrl(GITHUB_REPO) }, shapes = IconButtonDefaults.shapes()) {
                        Icon(
                            imageVector = Lucide.Github,
                            contentDescription = "Source code",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            ) {
                Text("Timeflow")
            }
            ListItem(
                modifier = Modifier.padding(vertical = 1.dp),
                onClick = {},
                shapes = ListItemDefaults.shapes(
                    shape = joinedBlockShape(isFirst = false, isLast = false),
                    pressedShape = CircleShape,
                    hoveredShape = CircleShape
                ),
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                leadingContent = {
                    IconContainer(imageVector = Lucide.Code)
                },
                verticalAlignment = Alignment.CenterVertically,
                supportingContent = { Text("Developer") },
                trailingContent = {
                    ButtonGroup(overflowIndicator = {}, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        customItem(

                            menuContent = {},
                            buttonGroupContent = {
                                val interaction = remember { MutableInteractionSource() }

                                FilledTonalIconButton(
                                    interactionSource = interaction,
                                    shapes = IconButtonDefaults.shapes(
                                        shape = ButtonGroupDefaults.connectedLeadingButtonShapes().shape
                                    ),

                                    modifier = Modifier
                                        .width(56.dp)

                                        .animateWidth(interactionSource = interaction ),
                                    onClick = { onOpenUrl(DEVELOPER_TWITTER) }
                                ){
                                    Icon(

                                        imageVector = Lucide.Twitter,
                                        contentDescription = "Twitter",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }}

                        )
                        customItem(menuContent = {}, buttonGroupContent = {
                            val interaction = remember { MutableInteractionSource() }
                            FilledTonalIconButton(
                                interactionSource =interaction ,
                                shapes = IconButtonDefaults.shapes(
                                    shape = ButtonGroupDefaults.connectedTrailingButtonShapes().shape

                                ),
                                onClick = { onOpenUrl(DEVELOPER_PROFILE) },
                                modifier = Modifier
                                    .width(56.dp)
                                    .animateWidth(interactionSource = interaction) ,
                            ) {

                                  Icon(
                                      imageVector = Lucide.Github,
                                      contentDescription = "GitHub",
                                      tint = MaterialTheme.colorScheme.onPrimaryContainer
                                  )


                            }
                        })
                    }

                }
            ) {
                Text("Debansh Sahu")
            }
            ListItem(
                modifier = Modifier
                    .padding(vertical = 1.dp),
                onClick = { onOpenUrl(PLAY_STORE)},
                shapes = ListItemDefaults.shapes(
                    shape = joinedBlockShape(isFirst = false, isLast = false),
                    pressedShape = CircleShape,
                    hoveredShape = CircleShape
                ),
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                leadingContent = {
                    IconContainer( Lucide.Star,)

                },
                verticalAlignment = Alignment.CenterVertically,
                supportingContent = { Text("Liked the app? Write a review") }
            ) {
                Text("Rate on Google Play")
            }
            ListItem(
                modifier = Modifier
                    .padding(vertical = 1.dp) ,
                onClick = {onOpenUrl(PRIVACY_POLICY)},
                shapes = ListItemDefaults.shapes(
                    shape = joinedBlockShape(isFirst = false, isLast = true),
                    pressedShape = CircleShape,
                    hoveredShape = CircleShape
                ),
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                leadingContent = {
                    IconContainer(Lucide.Dock)

                },
                verticalAlignment = Alignment.CenterVertically,
                supportingContent = { Text("Read how Timeflow handles your data") },
                trailingContent = {
                    Icon(
                        imageVector = Lucide.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            ) {
                Text("Privacy Policy")
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    icon: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(
        // Section spacing lives here rather than on the parent so it collapses
        // along with the Colors section when it animates out.
        modifier = Modifier.padding(top = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = 4.dp)
        ) {
            icon()
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        content()
    }
}

@Composable
private fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface),
        content = content
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipRow(
    title: String,
    icon: @Composable () -> Unit,
    options: List<Pair<String, String>>,
    selected: String,
    shape: CornerBasedShape = joinedBlockShape(isFirst = true, isLast = true),
    onSelect: (String) -> Unit,
) {
    Column(modifier = Modifier
        .padding(vertical = 1.dp)
        .clip(shape)
        .background(color = MaterialTheme.colorScheme.surfaceContainer)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = 16.dp, bottom = 4.dp, top = 16.dp)
        ) {
            icon()
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            options.forEach { (value, label) ->

                ToggleButton(
                    colors = ToggleButtonDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    checked = value == selected,
                    onCheckedChange = {onSelect(value)}
                ) {
                    Text(label)
                }

            }
        }
    }
}

@Composable
private fun Swatch(
    swatch: SeedSwatch,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val fill = swatch.argb?.let { Color(it.toInt()) }
        ?: MaterialTheme.colorScheme.surfaceBright

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .then(
                if (selected) {
                    Modifier.border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    )
                } else Modifier
            )
            .padding(5.dp)
            .background(fill, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = selected,
            enter = scaleIn(
                initialScale = 0.3f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeIn(),
            exit = scaleOut(
                targetScale = 0.3f,
                animationSpec = tween(150)
            ) + fadeOut(),
        ) {
            Icon(
                imageVector = Lucide.Check,
                contentDescription = "Selected",
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
