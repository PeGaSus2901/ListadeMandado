package com.example.a430e15listademandado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.a430e15listademandado.model.Category
import com.example.a430e15listademandado.model.ShoppingItem
import com.example.a430e15listademandado.viewmodel.ShoppingListViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: ShoppingListViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MainScreen(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: ShoppingListViewModel) {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = { BottomNavigationBar(navController) }
    ) {
        Box(modifier = Modifier.padding(it)){
            NavigationHost(navController, viewModel)
        }
    }
}

@Composable
fun NavigationHost(navController: NavHostController, viewModel: ShoppingListViewModel) {
    NavHost(navController = navController, startDestination = "shopping_list") {
        composable("shopping_list") {
            ShoppingListScreen(viewModel)
        }
        composable("current_list") {
            CurrentListScreen(viewModel)
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        NavigationItem("shopping_list", "Lista de Compras", Icons.Default.ShoppingCart),
        NavigationItem("current_list", "Lista Actual", Icons.Default.CheckCircle)
    )
    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { Text(text = item.title) },
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

data class NavigationItem(val route: String, val title: String, val icon: ImageVector)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(viewModel: ShoppingListViewModel) {
    val items by viewModel.items.collectAsState()
    val categories by viewModel.categories.collectAsState()
    var newItemName by remember { mutableStateOf("") }
    
    // Corregido: Inicializar correctamente cuando las categorías carguen
    var newItemCategory by remember { mutableStateOf<Category?>(null) }
    
    LaunchedEffect(categories) {
        if (newItemCategory == null && categories.isNotEmpty()) {
            newItemCategory = categories.first()
        }
    }

    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newItemName,
                onValueChange = { newItemName = it },
                label = { Text("Nuevo artículo") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                if (newItemName.isNotBlank() && newItemCategory != null) {
                    viewModel.addItem(newItemName, newItemCategory!!)
                    newItemName = ""
                }
            }) {
                Text("+")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        ExposedDropdownMenuBox(
            expanded = categoryDropdownExpanded,
            onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            TextField(
                value = newItemCategory?.name ?: "",
                onValueChange = {}, // readOnly
                readOnly = true,
                label = { Text("Categoría") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
                // Corregido: menuAnchor con parámetros requeridos
                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = categoryDropdownExpanded,
                onDismissRequest = { categoryDropdownExpanded = false },
            ) {
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(text = category.name) },
                        onClick = {
                            newItemCategory = category
                            categoryDropdownExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { showCategoryDialog = true }) {
            Text("Administrar Categorías")
        }
        Spacer(modifier = Modifier.height(16.dp))

        CategoryTabs(categories = categories, onCategorySelected = {
            viewModel.filterByCategory(it)
        })

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(items) { item ->
                ShoppingItemRow(item = item, onCheckedChange = { viewModel.toggleChecked(item) }, onDelete = { viewModel.deleteItem(item) })
            }
        }
    }

    if (showCategoryDialog) {
        CategoryManagementDialog(
            categories = categories,
            onAddCategory = { viewModel.addCategory(it) },
            onDeleteCategory = { viewModel.deleteCategory(it) },
            onDismiss = { showCategoryDialog = false }
        )
    }
}

@Composable
fun CurrentListScreen(viewModel: ShoppingListViewModel) {
    val checkedItems by viewModel.checkedItems.collectAsState()

    LazyColumn(modifier = Modifier.padding(16.dp)) {
        items(checkedItems) { item ->
            ShoppingItemRow(item = item, onCheckedChange = { viewModel.toggleChecked(item) }, onDelete = { viewModel.toggleChecked(item) })
        }
    }
}

@Composable
fun CategoryTabs(categories: List<Category>, onCategorySelected: (Category?) -> Unit) {
    // Corregido: Usar mutableIntStateOf
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    TabRow(selectedTabIndex = selectedTabIndex) {
        Tab(selected = selectedTabIndex == 0, onClick = {
            selectedTabIndex = 0
            onCategorySelected(null)
        }) {
            Text("Todos", modifier = Modifier.padding(16.dp))
        }
        categories.forEachIndexed { index, category ->
            Tab(selected = selectedTabIndex == index + 1, onClick = {
                selectedTabIndex = index + 1
                onCategorySelected(category)
            }) {
                Text(category.name, modifier = Modifier.padding(16.dp), maxLines = 1)
            }
        }
    }
}

@Composable
fun ShoppingItemRow(item: ShoppingItem, onCheckedChange: (Boolean) -> Unit, onDelete: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Checkbox(
            checked = item.isChecked,
            onCheckedChange = onCheckedChange
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.name, style = MaterialTheme.typography.bodyLarge)
            Text(text = item.category.name, style = MaterialTheme.typography.bodySmall)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Eliminar")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryManagementDialog(
    categories: List<Category>,
    onAddCategory: (String) -> Unit,
    onDeleteCategory: (Category) -> Unit,
    onDismiss: () -> Unit
) {
    var newCategoryName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Administrar Categorías") },
        text = {
            Column {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    label = { Text("Nueva categoría") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    if (newCategoryName.isNotBlank()) {
                        onAddCategory(newCategoryName)
                        newCategoryName = ""
                    }
                }) {
                    Text("Agregar")
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Categorías existentes:")
                LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                    items(categories) { category ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = category.name, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onDeleteCategory(category) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar categoría")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}


@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    MaterialTheme {
        // Corregido: No crear ViewModels reales en Previews
        Text("Vista previa: Abre la app en el emulador para ver el contenido")
    }
}
