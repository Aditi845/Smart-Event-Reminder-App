//package com.android.eventeaseproject.ui.screens
//
//// CO1: LazyColumn, LazyGrid, Nested Scroll, TabRow, Search
//// CO4: Material composables, NavigationDrawer
//// CO6: TabRow + ModalNavigationDrawer
//
//import androidx.compose.animation.*
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.*
//import androidx.compose.foundation.lazy.grid.*
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.runtime.collectAsState
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.unit.dp
//import androidx.navigation.NavController
//import com.android.eventeaseproject.data.model.EventCategory
//import com.android.eventeaseproject.navigation.Routes
//import com.android.eventeaseproject.ui.components.EventCard
//import com.android.eventeaseproject.ui.components.EventCardCompact
//import com.android.eventeaseproject.utils.showEventSavedNotification
//import com.android.eventeaseproject.viewmodel.EventViewModel
//import kotlinx.coroutines.launch
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun HomeScreen(navController: NavController, vm: EventViewModel) {
//    val context = LocalContext.current
//    val scope = rememberCoroutineScope()
//    // CO6: ModalNavigationDrawer
//    val drawerState = rememberDrawerState(DrawerValue.Closed)
//    var selectedTab by remember { mutableStateOf(0) }
//    var showBookmarks by remember { mutableStateOf(false) }
//    val userName by vm.userName.collectAsState()
//
//    val displayEvents = if (showBookmarks) vm.bookmarkedEvents else vm.filteredEvents
//
//    ModalNavigationDrawer(
//        drawerState = drawerState,
//        drawerContent = {
//            // CO6: ModalDrawerSheet
//            ModalDrawerSheet(modifier = Modifier.width(280.dp)) {
//                Spacer(Modifier.height(16.dp))
//                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
//                    Icon(Icons.Default.CalendarMonth, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
//                    Column {
//                        Text("EventEase", style = MaterialTheme.typography.titleLarge)
//                        Text("Welcome, $userName", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
//                    }
//                }
//                HorizontalDivider()
//                Spacer(Modifier.height(8.dp))
//
//                NavigationDrawerItem(
//                    icon = { Icon(Icons.Default.Home, null) },
//                    label = { Text("Home") },
//                    selected = true,
//                    onClick = { scope.launch { drawerState.close() } }
//                )
//                NavigationDrawerItem(
//                    icon = { Icon(Icons.Default.Person, null) },
//                    label = { Text("Profile") },
//                    selected = false,
//                    onClick = { scope.launch { drawerState.close() }; navController.navigate(Routes.PROFILE) }
//                )
//                NavigationDrawerItem(
//                    icon = { Icon(Icons.Default.Settings, null) },
//                    label = { Text("Settings") },
//                    selected = false,
//                    onClick = { scope.launch { drawerState.close() }; navController.navigate(Routes.SETTINGS) }
//                )
//                NavigationDrawerItem(
//                    icon = { Icon(Icons.Default.Bookmark, null) },
//                    label = { Text("Bookmarks") },
//                    selected = showBookmarks,
//                    onClick = { showBookmarks = !showBookmarks; scope.launch { drawerState.close() } }
//                )
//            }
//        }
//    ) {
//        Scaffold(
//            topBar = {
//                TopAppBar(
//                    title = { Text(if (showBookmarks) "Bookmarks ⭐" else "EventEase 🎉") },
//                    navigationIcon = {
//                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
//                            Icon(Icons.Default.Menu, "Menu")
//                        }
//                    },
//                    actions = {
//                        IconButton(onClick = { showBookmarks = !showBookmarks }) {
//                            Icon(if (showBookmarks) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, "Bookmarks")
//                        }
//                        IconButton(onClick = { navController.navigate(Routes.PROFILE) }) {
//                            Icon(Icons.Default.Person, "Profile")
//                        }
//                    },
//                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
//                )
//            },
//            floatingActionButton = {
//                FloatingActionButton(
//                    onClick = { navController.navigate(Routes.ADD) },
//                    containerColor = MaterialTheme.colorScheme.primary
//                ) {
//                    Icon(Icons.Default.Add, "Add Event", tint = MaterialTheme.colorScheme.onPrimary)
//                }
//            }
//        ) { padding ->
//            Column(modifier = Modifier.padding(padding)) {
//                // Search bar
//                OutlinedTextField(
//                    value = vm.searchQuery,
//                    onValueChange = { vm.searchQuery = it },
//                    placeholder = { Text("Search events...") },
//                    leadingIcon = { Icon(Icons.Default.Search, null) },
//                    trailingIcon = {
//                        if (vm.searchQuery.isNotEmpty()) {
//                            IconButton(onClick = { vm.searchQuery = "" }) {
//                                Icon(Icons.Default.Clear, null)
//                            }
//                        }
//                    },
//                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
//                    singleLine = true,
//                    shape = MaterialTheme.shapes.medium
//                )
//
//                // Category filter chips
//                LazyRow(
//                    contentPadding = PaddingValues(horizontal = 16.dp),
//                    horizontalArrangement = Arrangement.spacedBy(8.dp)
//                ) {
//                    item {
//                        FilterChip(
//                            selected = vm.selectedCategory == null,
//                            onClick = { vm.selectedCategory = null },
//                            label = { Text("All") },
//                            leadingIcon = if (vm.selectedCategory == null) {{ Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }} else null
//                        )
//                    }
//                    items(EventCategory.values()) { cat ->
//                        FilterChip(
//                            selected = vm.selectedCategory == cat,
//                            onClick = { vm.selectedCategory = if (vm.selectedCategory == cat) null else cat },
//                            label = { Text("${cat.emoji} ${cat.label}") },
//                            leadingIcon = if (vm.selectedCategory == cat) {{ Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }} else null
//                        )
//                    }
//                }
//
//                Spacer(Modifier.height(4.dp))
//
//                // CO6: TabRow for List/Grid toggle
//                TabRow(selectedTabIndex = selectedTab, modifier = Modifier.padding(horizontal = 16.dp)) {
//                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("List") }, icon = { Icon(Icons.Default.ViewList, null, Modifier.size(18.dp)) })
//                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Grid") }, icon = { Icon(Icons.Default.GridView, null, Modifier.size(18.dp)) })
//                }
//
//                Spacer(Modifier.height(4.dp))
//
//                if (displayEvents.isEmpty()) {
//                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
//                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                            Icon(Icons.Default.EventBusy, null, Modifier.size(72.dp), tint = MaterialTheme.colorScheme.outline)
//                            Spacer(Modifier.height(16.dp))
//                            Text("No events found", style = MaterialTheme.typography.titleMedium)
//                            Text("Tap + to add your first event", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
//                        }
//                    }
//                } else {
//                    AnimatedContent(targetState = selectedTab, label = "tab") { tab ->
//                        if (tab == 0) {
//                            // CO1: LazyColumn
//                            LazyColumn {
//                                items(displayEvents, key = { it.id }) { event ->
//                                    EventCard(
//                                        event = event,
//                                        onEditClick = { navController.navigate(Routes.editRoute(event.id)) },
//                                        onDeleteClick = { vm.deleteEvent(event.id) },
//                                        onBookmarkClick = { vm.toggleBookmark(event.id) }
//                                    )
//                                }
//                                item { Spacer(Modifier.height(80.dp)) }
//                            }
//                        } else {
//                            // CO1: LazyVerticalGrid
//                            LazyVerticalGrid(columns = GridCells.Fixed(2), contentPadding = PaddingValues(8.dp)) {
//                                items(displayEvents, key = { it.id }) { event ->
//                                    EventCardCompact(
//                                        event = event,
//                                        onEditClick = { navController.navigate(Routes.editRoute(event.id)) },
//                                        onBookmarkClick = { vm.toggleBookmark(event.id) }
//                                    )
//                                }
//                                item(span = { GridItemSpan(2) }) { Spacer(Modifier.height(80.dp)) }
//                            }
//                        }
//                    }
//                }
//            }
//        }
//    }
//}
package com.android.eventeaseproject.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.android.eventeaseproject.data.model.EventCategory
import com.android.eventeaseproject.navigation.Routes
import com.android.eventeaseproject.ui.components.EventCard
import com.android.eventeaseproject.ui.components.EventCardCompact
import com.android.eventeaseproject.viewmodel.EventViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    vm: EventViewModel
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val drawerState = rememberDrawerState(DrawerValue.Closed)

    var selectedTab by remember { mutableStateOf(0) }
    var showBookmarks by remember { mutableStateOf(false) }

    val userName by vm.userName.collectAsState()

    val displayEvents =
        if (showBookmarks) vm.bookmarkedEvents
        else vm.filteredEvents

    ModalNavigationDrawer(
        drawerState = drawerState,

        drawerContent = {

            ModalDrawerSheet(
                modifier = Modifier.width(280.dp)
            ) {

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )

                    Column {

                        Text(
                            text = "EventEase",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            text = "Welcome, $userName",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider()

                Spacer(modifier = Modifier.height(8.dp))

                NavigationDrawerItem(
                    icon = {
                        Icon(Icons.Default.Home, null)
                    },
                    label = {
                        Text("Home")
                    },
                    selected = true,
                    onClick = {
                        scope.launch {
                            drawerState.close()
                        }
                    }
                )

                NavigationDrawerItem(
                    icon = {
                        Icon(Icons.Default.Person, null)
                    },
                    label = {
                        Text("Profile")
                    },
                    selected = false,
                    onClick = {
                        scope.launch {
                            drawerState.close()
                        }
                        navController.navigate(Routes.PROFILE)
                    }
                )

                NavigationDrawerItem(
                    icon = {
                        Icon(Icons.Default.Settings, null)
                    },
                    label = {
                        Text("Settings")
                    },
                    selected = false,
                    onClick = {
                        scope.launch {
                            drawerState.close()
                        }
                        navController.navigate(Routes.SETTINGS)
                    }
                )

                NavigationDrawerItem(
                    icon = {
                        Icon(Icons.Default.Bookmark, null)
                    },
                    label = {
                        Text("Bookmarks")
                    },
                    selected = showBookmarks,
                    onClick = {
                        showBookmarks = !showBookmarks

                        scope.launch {
                            drawerState.close()
                        }
                    }
                )
            }
        }
    ) {

        Scaffold(

            topBar = {

                TopAppBar(

                    title = {
                        Text(
                            if (showBookmarks)
                                "Bookmarks ⭐"
                            else
                                "EventEase 🎉"
                        )
                    },

                    navigationIcon = {

                        IconButton(
                            onClick = {
                                scope.launch {
                                    drawerState.open()
                                }
                            }
                        ) {
                            Icon(Icons.Default.Menu, "Menu")
                        }
                    },

                    actions = {

                        IconButton(
                            onClick = {
                                showBookmarks = !showBookmarks
                            }
                        ) {

                            Icon(
                                if (showBookmarks)
                                    Icons.Default.Bookmark
                                else
                                    Icons.Default.BookmarkBorder,
                                "Bookmarks"
                            )
                        }

                        IconButton(
                            onClick = {
                                navController.navigate(Routes.PROFILE)
                            }
                        ) {
                            Icon(Icons.Default.Person, "Profile")
                        }
                    },

                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            },

            floatingActionButton = {

                FloatingActionButton(
                    onClick = {
                        navController.navigate(Routes.ADD)
                    },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {

                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Event",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {

                OutlinedTextField(
                    value = vm.searchQuery,
                    onValueChange = {
                        vm.searchQuery = it
                    },

                    placeholder = {
                        Text("Search events...")
                    },

                    leadingIcon = {
                        Icon(Icons.Default.Search, null)
                    },

                    trailingIcon = {

                        if (vm.searchQuery.isNotEmpty()) {

                            IconButton(
                                onClick = {
                                    vm.searchQuery = ""
                                }
                            ) {
                                Icon(Icons.Default.Clear, null)
                            }
                        }
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),

                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    item {

                        FilterChip(
                            selected = vm.selectedCategory == null,

                            onClick = {
                                vm.selectedCategory = null
                            },

                            label = {
                                Text("All")
                            },

                            leadingIcon =
                                if (vm.selectedCategory == null) {
                                    {
                                        Icon(
                                            Icons.Default.Check,
                                            null,
                                            Modifier.size(16.dp)
                                        )
                                    }
                                } else null
                        )
                    }

                    items(EventCategory.values()) { cat ->

                        FilterChip(

                            selected = vm.selectedCategory == cat,

                            onClick = {
                                vm.selectedCategory =
                                    if (vm.selectedCategory == cat)
                                        null
                                    else
                                        cat
                            },

                            label = {
                                Text("${cat.emoji} ${cat.label}")
                            },

                            leadingIcon =
                                if (vm.selectedCategory == cat) {
                                    {
                                        Icon(
                                            Icons.Default.Check,
                                            null,
                                            Modifier.size(16.dp)
                                        )
                                    }
                                } else null
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                TabRow(
                    selectedTabIndex = selectedTab,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {

                    Tab(
                        selected = selectedTab == 0,
                        onClick = {
                            selectedTab = 0
                        },

                        text = {
                            Text("List")
                        },

                        icon = {
                            Icon(
                                Icons.Default.ViewList,
                                null,
                                Modifier.size(18.dp)
                            )
                        }
                    )

                    Tab(
                        selected = selectedTab == 1,
                        onClick = {
                            selectedTab = 1
                        },

                        text = {
                            Text("Grid")
                        },

                        icon = {
                            Icon(
                                Icons.Default.GridView,
                                null,
                                Modifier.size(18.dp)
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (displayEvents.isEmpty()) {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Icon(
                                Icons.Default.EventBusy,
                                null,
                                Modifier.size(72.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "No events found",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "Tap + to add your first event",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                } else {

                    AnimatedContent(
                        targetState = selectedTab,
                        label = "tab"
                    ) { tab ->

                        if (tab == 0) {

                            LazyColumn {

                                items(
                                    items = displayEvents,
                                    key = { it.id }
                                ) { event ->

                                    EventCard(
                                        event = event,

                                        onEditClick = {
                                            navController.navigate(
                                                Routes.editRoute(event.id)
                                            )
                                        },

                                        onDeleteClick = {
                                            vm.deleteEvent(event.id)
                                        },

                                        onBookmarkClick = {
                                            vm.toggleBookmark(event.id)
                                        }
                                    )
                                }

                                item {
                                    Spacer(modifier = Modifier.height(80.dp))
                                }
                            }

                        } else {

                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                contentPadding = PaddingValues(8.dp)
                            ) {

                                items(
                                    items = displayEvents,
                                    key = { it.id }
                                ) { event ->

                                    EventCardCompact(
                                        event = event,

                                        onEditClick = {
                                            navController.navigate(
                                                Routes.editRoute(event.id)
                                            )
                                        },

                                        onBookmarkClick = {
                                            vm.toggleBookmark(event.id)
                                        }
                                    )
                                }

                                item(
                                    span = {
                                        GridItemSpan(2)
                                    }
                                ) {
                                    Spacer(modifier = Modifier.height(80.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}