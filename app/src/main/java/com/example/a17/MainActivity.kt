package com.example.a17

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.a17.data.Order
import com.example.a17.data.Product
import com.example.a17.data.SupplyLog
import com.example.a17.data.User
import com.example.a17.ui.theme.BudakattuSanteTheme
import com.example.a17.viewmodel.MarketplaceViewModel
import com.example.a17.viewmodel.MarketplaceViewModelFactory

// Earthy Tones from PRD
val ForestGreen = Color(0xFF3A6B1A)
val EarthBrown = Color(0xFF6B3A1A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: MarketplaceViewModel = viewModel(
                factory = MarketplaceViewModelFactory(application)
            )
            BudakattuSanteTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainNavigation(viewModel)
                }
            }
        }
    }
}

@Composable
fun ConnectivityStatus() {
    val context = LocalContext.current
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    var isOnline by remember { mutableStateOf(checkInitialConnection(connectivityManager)) }

    DisposableEffect(connectivityManager) {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { isOnline = true }
            override fun onLost(network: Network) { isOnline = false }
        }
        connectivityManager.registerNetworkCallback(NetworkRequest.Builder().build(), callback)
        onDispose { connectivityManager.unregisterNetworkCallback(callback) }
    }

    Row(
        modifier = Modifier.fillMaxWidth().background(if (isOnline) ForestGreen else Color.Gray).padding(4.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (isOnline) "Online - Sync Active" else "Offline Mode",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

fun checkInitialConnection(connectivityManager: ConnectivityManager): Boolean {
    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

@Composable
fun MainNavigation(viewModel: MarketplaceViewModel) {
    val navController = rememberNavController()
    val currentUser by viewModel.currentUser.observeAsState()

    Column {
        ConnectivityStatus()
        NavHost(navController = navController, startDestination = "login") {
            composable("login") { LoginScreen(navController, viewModel) }
            composable("register/{role}") { backStackEntry -> 
                val role = backStackEntry.arguments?.getString("role") ?: "BUYER"
                RegisterScreen(navController, viewModel, role) 
            }
            composable("role_selection") { RoleSelectionScreen(navController) }
            composable("leader_dashboard") { LeaderDashboard(navController, viewModel) }
            composable("buyer_dashboard") { BuyerDashboard(navController, viewModel) }
            composable("add_product") { AddProductScreen(navController, viewModel) }
            composable("supply_log") { SupplyLogScreen(navController, viewModel) }
            composable("record_supply") { RecordSupplyScreen(navController, viewModel) }
        }

        // Redirect if user logs in/out
        LaunchedEffect(currentUser) {
            currentUser?.let {
                if (it.role == "LEADER") {
                    navController.navigate("leader_dashboard") { popUpTo("login") { inclusive = true } }
                } else {
                    navController.navigate("buyer_dashboard") { popUpTo("login") { inclusive = true } }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(navController: NavHostController, viewModel: MarketplaceViewModel) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Eco, contentDescription = null, modifier = Modifier.size(80.dp), tint = ForestGreen)
        Text("Budakattu-Sante", style = MaterialTheme.typography.headlineLarge, color = ForestGreen)
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = username, onValueChange = { username = it },
            label = { Text("Mobile or Email") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ForestGreen, focusedLabelColor = ForestGreen)
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ForestGreen, focusedLabelColor = ForestGreen)
        )
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = { 
                viewModel.login(username, password) { success ->
                    if (!success) Toast.makeText(context, "Invalid Credentials", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
        ) {
            Text("Login")
        }
        
        TextButton(onClick = { navController.navigate("role_selection") }) {
            Text("Don't have an account? Register", color = EarthBrown)
        }
    }
}

@Composable
fun RoleSelectionScreen(navController: NavHostController) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Join Budakattu-Sante", style = MaterialTheme.typography.headlineMedium, color = EarthBrown)
        Text("Select your role to register", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = { navController.navigate("register/LEADER") },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
        ) {
            Text("Cooperative Leader (Seller)")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { navController.navigate("register/BUYER") },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EarthBrown)
        ) {
            Text("Urban Buyer")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavHostController, viewModel: MarketplaceViewModel, role: String) {
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var coopId by remember { mutableStateOf("") }

    Scaffold(topBar = { TopAppBar(title = { Text("Register as ${if (role == "LEADER") "Leader" else "Buyer"}") }) }) { padding ->
        Column(modifier = Modifier.padding(padding).padding(24.dp).verticalScroll(rememberScrollState())) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Mobile or Email") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            
            if (role == "LEADER") {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text("Village Details") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = coopId, onValueChange = { coopId = it }, label = { Text("Cooperative ID") }, modifier = Modifier.fillMaxWidth())
            }

            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    viewModel.registerUser(User(
                        username = username,
                        passwordHash = password, // Simplified for internship project
                        role = role,
                        fullName = name,
                        village = village,
                        cooperativeId = coopId
                    ))
                    navController.navigate("login") { popUpTo("role_selection") { inclusive = true } }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) {
                Text("Complete Registration")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderDashboard(navController: NavHostController, viewModel: MarketplaceViewModel) {
    val user by viewModel.currentUser.observeAsState()
    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("Leader: ${user?.fullName ?: "Dashboard"}") },
                actions = {
                    IconButton(onClick = { viewModel.logout(); navController.navigate("login") }) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout")
                    }
                }
            ) 
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("add_product") }, containerColor = ForestGreen, contentColor = Color.White) {
                Icon(Icons.Default.Add, contentDescription = "Add Product")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { navController.navigate("supply_log") }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = EarthBrown)) {
                    Text("Supply Log")
                }
                Button(onClick = { navController.navigate("record_supply") }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = EarthBrown)) {
                    Text("Record Supply")
                }
            }
            ProductList(viewModel, isLeader = true)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyerDashboard(navController: NavHostController, viewModel: MarketplaceViewModel) {
    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("Tribal Products") },
                actions = {
                    IconButton(onClick = { viewModel.logout(); navController.navigate("login") }) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout")
                    }
                }
            ) 
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            ProductList(viewModel, isLeader = false)
        }
    }
}

@Composable
fun ProductList(viewModel: MarketplaceViewModel, isLeader: Boolean) {
    val products by viewModel.allProducts.collectAsState(initial = emptyList())
    if (products.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No products available.")
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(products) { product ->
                ProductItem(product, viewModel, isLeader)
            }
        }
    }
}

@Composable
fun ProductItem(product: Product, viewModel: MarketplaceViewModel, isLeader: Boolean) {
    var showOrderDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    if (showOrderDialog) {
        OrderDialog(product, onDismiss = { showOrderDialog = false }) { qty ->
            viewModel.placeOrder(Order(productId = product.id, buyerName = "Urban Buyer", quantity = qty))
            Toast.makeText(context, "Order Placed Successfully", Toast.LENGTH_SHORT).show()
            showOrderDialog = false
        }
    }

    Card(modifier = Modifier.padding(8.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(modifier = Modifier.padding(16.dp)) {
            AsyncImage(
                model = "https://images.unsplash.com/photo-1590005354167-6da97870c91d?auto=format&fit=crop&w=100&h=100", // Placeholder
                contentDescription = null,
                modifier = Modifier.size(80.dp).clip(CircleShape).background(Color.LightGray),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ForestGreen)
                Text("Season: ${product.harvestSeason}", style = MaterialTheme.typography.bodySmall)
                Text("Price: ₹${product.listingPrice}", color = ForestGreen, fontWeight = FontWeight.Bold)
                Text("Govt MSP: ₹${product.mspPrice}", style = MaterialTheme.typography.bodySmall, color = EarthBrown)
                Text("Available Stock: ${product.quantity}", style = MaterialTheme.typography.bodySmall)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = { viewModel.speak("${product.name}. Price is ${product.listingPrice} rupees. Available quantity is ${product.quantity}") }) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Listen", tint = ForestGreen)
                    }
                    if (!isLeader) {
                        Button(
                            onClick = { showOrderDialog = true }, 
                            enabled = product.quantity > 0,
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                        ) {
                            Text(if (product.quantity > 0) "Pre-order" else "Out of Stock")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderDialog(product: Product, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    var qty by remember { mutableStateOf("1") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pre-order ${product.name}") },
        text = {
            Column {
                Text("Enter quantity (Max ${product.quantity})")
                OutlinedTextField(
                    value = qty,
                    onValueChange = { qty = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val q = qty.toIntOrNull() ?: 0
                if (q > 0 && q <= product.quantity) onConfirm(q)
            }, colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)) { Text("Confirm") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(navController: NavHostController, viewModel: MarketplaceViewModel) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("") }
    var msp by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }

    Scaffold(topBar = { TopAppBar(title = { Text("Add Forest Product") }) }) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState())) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name (e.g. Wild Honey)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Quantity (Kg/Ltr)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = msp, onValueChange = { msp = it }, label = { Text("Government MSP Price") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Your Listing Price") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    viewModel.addProduct(Product(
                        name = name,
                        description = desc,
                        quantity = qty.toIntOrNull() ?: 0,
                        mspPrice = msp.toDoubleOrNull() ?: 0.0,
                        listingPrice = price.toDoubleOrNull() ?: 0.0,
                        harvestSeason = "Summer 2026",
                        imageUrl = ""
                    ))
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) {
                Text("List Product")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordSupplyScreen(navController: NavHostController, viewModel: MarketplaceViewModel) {
    var familyName by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("") }
    val products by viewModel.allProducts.collectAsState(initial = emptyList())
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var expanded by remember { mutableStateOf(false) }

    Scaffold(topBar = { TopAppBar(title = { Text("Record Tribal Supply") }) }) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(value = familyName, onValueChange = { familyName = it }, label = { Text("Tribal Family Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text("Village") }, modifier = Modifier.fillMaxWidth())
            
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(selectedProduct?.name ?: "Select Product")
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    products.forEach { product ->
                        DropdownMenuItem(text = { Text(product.name) }, onClick = {
                            selectedProduct = product
                            expanded = false
                        })
                    }
                }
            }
            
            OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Quantity Supplied") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    val pId = selectedProduct?.id ?: return@Button
                    viewModel.addSupplyLog(SupplyLog(
                        familyName = familyName,
                        productId = pId,
                        quantity = qty.toIntOrNull() ?: 0,
                        village = village
                    ))
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) {
                Text("Save Supply Record")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupplyLogScreen(navController: NavHostController, viewModel: MarketplaceViewModel) {
    val logs by viewModel.allLogs.collectAsState(initial = emptyList())
    Scaffold(topBar = { TopAppBar(title = { Text("Supply History & Traceability") }) }) { padding ->
        if (logs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No supply records yet.")
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
                items(logs) { log ->
                    Card(modifier = Modifier.padding(8.dp).fillMaxWidth()) {
                        ListItem(
                            headlineContent = { Text("Family: ${log.familyName}", fontWeight = FontWeight.Bold, color = EarthBrown) },
                            supportingContent = { Text("Village: ${log.village} | Quantity: ${log.quantity} units") },
                            trailingContent = { Text(java.text.SimpleDateFormat("dd/MM/yy").format(log.supplyDate)) }
                        )
                    }
                }
            }
        }
    }
}
