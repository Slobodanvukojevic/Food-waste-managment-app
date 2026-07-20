package com.savemeal

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.savemeal.theme.SaveMealTheme

// Data Models
data class MobileUser(val id: Int, val email: String, val name: String, val role: String, val points: Int = 120, val savedBags: Int = 5, val co2Saved: Float = 12.5f)
data class MobileRestaurant(val id: Int, val name: String, val category: String, val address: String, val distanceKm: Float, val rating: Float)
data class MobileSurpriseBag(val id: Int, val restaurantId: Int, val name: String, val description: String, val originalPrice: Int, val discountedPrice: Int, val quantity: Int, val pickupStart: String, val pickupEnd: String)
data class MobileOrder(val id: Int, val surpriseBagName: String, val restaurantName: String, val quantity: Int, val totalPrice: Int, val status: String, val pickupCode: String, val time: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SaveMealTheme {
                MainAppContainer()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer() {
    // Navigation / State State-Machine
    var currentScreen by remember { mutableStateOf("login") }
    var currentUser by remember { mutableStateOf<MobileUser?>(null) }
    
    // In-memory local databases representing standard SaveMeal data
    var restaurants by remember {
        mutableStateOf(
            listOf(
                MobileRestaurant(1, "Pekara Klas", "BAKERY", "Kralja Milana 12, Beograd", 0.4f, 4.8f),
                MobileRestaurant(2, "Green Salad Oasis", "VEGAN", "Njegoševa 45, Beograd", 1.2f, 4.6f),
                MobileRestaurant(3, "Domaća Kuvanja", "MEALS", "Bulevar Kralja Aleksandra 88", 2.1f, 4.5f),
                MobileRestaurant(4, "Maxi Fresh Market", "MARKET", "Terazije 5, Beograd", 0.8f, 4.2f)
            )
        )
    }

    var surpriseBags by remember {
        mutableStateOf(
            listOf(
                MobileSurpriseBag(101, 1, "Mix Slatkih i Slanih Peciva", "Ukusne kifle, lisnato testo sa sirom i džemom preostalo na kraju smene.", 900, 300, 5, "19:00", "20:30"),
                MobileSurpriseBag(102, 1, "Burek i Krofna Paket", "Svež burek sa mesom i domaće krofne sa čokoladnim prelivom.", 750, 250, 2, "20:00", "21:00"),
                MobileSurpriseBag(103, 2, "Raw-Vegan Energetski Paket", "Sveže ceđeni sokovi, avokado salata i sirovi energetski barovi.", 3000, 1000, 3, "17:30", "19:00"),
                MobileSurpriseBag(104, 3, "Dnevni Kuvan Obrok", "Porcija pasulja sa kobasicom i domaći hleb.", 1200, 400, 4, "16:00", "18:00")
            )
        )
    }

    var orders by remember {
        mutableStateOf(
            mutableListOf(
                MobileOrder(501, "Mix Slatkih i Slanih Peciva", "Pekara Klas", 1, 300, "PENDING", "XJ92FA", "Pre 2 sata"),
                MobileOrder(502, "Raw-Vegan Energetski Paket", "Green Salad Oasis", 2, 2000, "COMPLETED", "CO782A", "Juče")
            )
        )
    }

    Scaffold(
        bottomBar = {
            if (currentUser != null) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentScreen == "explore",
                        onClick = { currentScreen = "explore" },
                        icon = { Icon(Icons.Default.Search, contentDescription = "Istraži") },
                        label = { Text("Istraži") }
                    )
                    NavigationBarItem(
                        selected = currentScreen == "orders",
                        onClick = { currentScreen = "orders" },
                        icon = { Icon(Icons.Default.List, contentDescription = "Rezervacije") },
                        label = { Text("Rezervacije") }
                    )
                    NavigationBarItem(
                        selected = currentScreen == "stats",
                        onClick = { currentScreen = "stats" },
                        icon = { Icon(Icons.Default.Share, contentDescription = "Eko Učinak") },
                        label = { Text("Eko") }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background.copy(alpha = 0.95f)
                        )
                    )
                )
        ) {
            when (currentScreen) {
                "login" -> LoginScreen(
                    onLoginSuccess = { user ->
                        currentUser = user
                        currentScreen = "explore"
                    }
                )
                "explore" -> ExploreScreen(
                    restaurants = restaurants,
                    surpriseBags = surpriseBags,
                    onReserve = { bag, qty ->
                        val finalPrice = bag.discountedPrice * qty
                        val newOrder = MobileOrder(
                            id = (1000..9999).random(),
                            surpriseBagName = bag.name,
                            restaurantName = restaurants.find { r -> r.id == bag.restaurantId }?.name ?: "Partner",
                            quantity = qty,
                            totalPrice = finalPrice,
                            status = "PENDING",
                            pickupCode = (100000..999999).random().toString(),
                            time = "Upravo sada"
                        )
                        orders.add(0, newOrder)
                        
                        // Deduct local quantity
                        surpriseBags = surpriseBags.map { b ->
                            if (b.id == bag.id) b.copy(quantity = maxOf(0, b.quantity - qty)) else b
                        }
                    }
                )
                "orders" -> OrdersScreen(
                    orders = orders,
                    onCancel = { orderId ->
                        orders.removeIf { o -> o.id == orderId }
                    }
                )
                "stats" -> StatsScreen(
                    user = currentUser ?: MobileUser(1, "guest@savemeal.com", "Gost", "CUSTOMER")
                )
            }
        }
    }
}

@Composable
fun LoginScreen(onLoginSuccess: (MobileUser) -> Unit) {
    var email by remember { mutableStateOf("customer@savemeal.com") }
    var password by remember { mutableStateOf("password123") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Identity & Hero Banner
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFE8F5E9), Color(0xFFC8E6C9))
                    ),
                    shape = RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = "App Logo",
                tint = Color(0xFF2E7D32),
                modifier = Modifier.size(48.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Spasi Obrok 🌿",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Text(
            text = "Smanji bacanje hrane i uštedi novac",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(40.dp))
        
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("E-mail adresa") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Lozinka") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = {
                onLoginSuccess(MobileUser(1, email, "Slobodan Vasić", "CUSTOMER"))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Prijavi se na SaveMeal", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Ili se registruj kao partner restoran",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.clickable { }
        )
    }
}

@Composable
fun ExploreScreen(
    restaurants: List<MobileRestaurant>,
    surpriseBags: List<MobileSurpriseBag>,
    onReserve: (MobileSurpriseBag, Int) -> Unit
) {
    var searchRadius by remember { mutableStateOf(5.0f) }
    var selectedRestaurantId by remember { mutableStateOf<Int?>(null) }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Istraži Pakete Hrane 🥐",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Pronađi višak hrane u restoranima u blizini",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Radius slider for Haversine Search
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Maksimalna udaljenost", fontWeight = FontWeight.SemiBold)
                            Text("${searchRadius.toInt()} km", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = searchRadius,
                            onValueChange = { searchRadius = it },
                            valueRange = 1f..15f,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        
        item {
            Text("Najbliži lokali u tvom opsegu:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        
        val filteredRestaurants = restaurants.filter { r -> r.distanceKm <= searchRadius }
        
        if (filteredRestaurants.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("Nema slobodnih ponuda u odabranom radijusu.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            }
        } else {
            items(filteredRestaurants) { rest ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rest.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(rest.address, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                                    Text(" ${rest.distanceKm} km udaljenost", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFFFF9C4), shape = RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFBC02D), modifier = Modifier.size(16.dp))
                                    Text(" ${rest.rating}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.DarkGray)
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Expandable active bags
                        val bagsForRest = surpriseBags.filter { b -> b.restaurantId == rest.id }
                        Button(
                            onClick = {
                                selectedRestaurantId = if (selectedRestaurantId == rest.id) null else rest.id
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), contentColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (selectedRestaurantId == rest.id) "Sakrij Ponude" else "Pogledaj Ponude (${bagsForRest.size})")
                        }
                        
                        AnimatedVisibility(
                            visible = selectedRestaurantId == rest.id,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Column(modifier = Modifier.padding(top = 12.dp)) {
                                if (bagsForRest.isEmpty()) {
                                    Text("Trenutno nema aktivnih paketa.", color = Color.Gray, fontSize = 13.sp)
                                } else {
                                    bagsForRest.forEach { bag ->
                                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(bag.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                                Text(bag.description, style = MaterialTheme.typography.bodySmall, color = Color.Gray, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("🕒 Preuzimanje: ${bag.pickupStart} - ${bag.pickupEnd}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                            }
                                            
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("${bag.discountedPrice} RSD", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                                Text("${bag.originalPrice} RSD", style = MaterialTheme.typography.bodySmall.copy(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough), color = Color.Gray)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                
                                                if (bag.quantity > 0) {
                                                    Button(
                                                        onClick = { onReserve(bag, 1) },
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                        modifier = Modifier.height(32.dp),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text("Spasi obrok", fontSize = 11.sp)
                                                    }
                                                } else {
                                                    Text("Rasprodato 🌿", color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrdersScreen(orders: List<MobileOrder>, onCancel: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Moje Rezervacije 🌿",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Pokaži kod prilikom preuzimanja hrane u restoranu",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
        
        if (orders.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(64.dp), contentAlignment = Alignment.Center) {
                    Text("Nema aktivnih rezervacija.", color = Color.Gray)
                }
            }
        } else {
            items(orders) { order ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(order.restaurantName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(order.surpriseBagName, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                            }
                            
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (order.status == "PENDING") Color(0xFFFFF3E0) else Color(0xFFE8F5E9),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = order.status,
                                    color = if (order.status == "PENDING") Color(0xFFE65100) else Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        
                        Divider(modifier = Modifier.padding(vertical = 12.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Kod za preuzimanje:", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                Text(
                                    text = order.pickupCode,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 2.sp
                                )
                            }
                            
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Količina: ${order.quantity}x", style = MaterialTheme.typography.bodySmall)
                                Text("Cena: ${order.totalPrice} RSD", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        
                        if (order.status == "PENDING") {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Otkaži rezervaciju",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Red,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { onCancel(order.id) }
                                    .padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatsScreen(user: MobileUser) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Tvoj Ekološki Doprinos 🍃",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )
        Text(
            text = "Hvala ti što pomažeš u spašavanju planete!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Large Eco Badge Circle
        Box(
            modifier = Modifier
                .size(160.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFE8F5E9), Color(0xFFA5D6A7))
                    ),
                    shape = RoundedCornerShape(80.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${user.savedBags}",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF2E7D32)
                )
                Text("Spasenih obroka", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1B5E20))
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Stats Cards Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Ušteda CO₂", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${user.co2Saved} kg", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("SaveMeal Bodovi", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${user.points} pts", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Jedan spašeni paket prosečno smanjuje emisiju stakleničkih gasova za 2.5 kg CO₂, što je ekvivalentno punjenju pametnog telefona 300 puta!",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                )
            }
        }
    }
}
