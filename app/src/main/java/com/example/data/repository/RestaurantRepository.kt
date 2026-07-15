package com.example.data.repository

import com.example.data.local.RestaurantDao
import com.example.data.model.Restaurant
import com.example.data.model.SurpriseBag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlin.math.*

class RestaurantRepository(private val restaurantDao: RestaurantDao) {

    // Pre-populate seed data mimicking real-world local restaurants with coordinates in Novi Sad
    private val initialRestaurants = listOf(
        Restaurant(
            id = 1L,
            name = "Pekara Evropa",
            description = "Najstarija pekara u gradu sa čuvenim burekom i vrućim pecivom.",
            address = "Dunavska 10, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=400",
            latitude = 45.2570,
            longitude = 19.8475,
            rating = 4.8,
            category = "BAKERY"
        ),
        Restaurant(
            id = 2L,
            name = "Bio Špajz Limanac",
            description = "Organsko voće, veganski namazi i zdrava hrana za bolji dan.",
            address = "Bulevar Cara Lazara 50, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1542838132-92c53300491e?w=400",
            latitude = 45.2425,
            longitude = 19.8385,
            rating = 4.6,
            category = "VEGAN"
        ),
        Restaurant(
            id = 3L,
            name = "Restoran Fontana",
            description = "Domaća kuvana jela, pasulj sa rebrima, ćufte u sosu i sveže salate.",
            address = "Nikole Pašića 27, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=400",
            latitude = 45.2585,
            longitude = 19.8460,
            rating = 4.5,
            category = "MEALS"
        ),
        Restaurant(
            id = 4L,
            name = "Univerexport Liman",
            description = "Veliki izbor namirnica pred istekom roka po super cenama.",
            address = "Narodnog Fronta 21, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1578916171728-46686eac8d58?w=400",
            latitude = 45.2405,
            longitude = 19.8360,
            rating = 4.1,
            category = "GROCERIES"
        ),
        Restaurant(
            id = 5L,
            name = "Poslastičarnica Vremeplov",
            description = "Tradicionalni vojvođanski kolači, krempite, reforma i šampite.",
            address = "Bulevar Oslobođenja 64, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1587314168485-3236d6710814?w=400",
            latitude = 45.2490,
            longitude = 19.8320,
            rating = 4.9,
            category = "BAKERY"
        ),
        Restaurant(
            id = 6L,
            name = "Pekara Violeta",
            description = "Ukusne pite pod sačem, sarajevski ćevapi u somunu i lisnato pecivo.",
            address = "Kornelija Stankovića 15, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=400",
            latitude = 45.2650,
            longitude = 19.8130,
            rating = 4.4,
            category = "BAKERY"
        ),
        Restaurant(
            id = 7L,
            name = "Zdrava Hrana Zeleni Kutak",
            description = "Bezglutenski proizvodi, orašasti plodovi na meru i biljna mleka.",
            address = "Hadži Ruvimova 12, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1542838132-92c53300491e?w=400",
            latitude = 45.2638,
            longitude = 19.8155,
            rating = 4.7,
            category = "VEGAN"
        ),
        Restaurant(
            id = 8L,
            name = "Gostiona Veliki",
            description = "Vojvođanska kuhinja, gulas sa domaćim testom, štrudle i rinflajš.",
            address = "Njegoševa 6, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=400",
            latitude = 45.2575,
            longitude = 19.8425,
            rating = 4.6,
            category = "MEALS"
        ),
        Restaurant(
            id = 9L,
            name = "Pekara Sloboda",
            description = "Uvek svež hleb, kifle, perece i vrhunski sendviči.",
            address = "Sutjeska 2, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=400",
            latitude = 45.2465,
            longitude = 19.8435,
            rating = 4.3,
            category = "BAKERY"
        ),
        Restaurant(
            id = 10L,
            name = "Organico",
            description = "Sveži organski sokovi, kombuha, organske jabuke i zdravi deserti.",
            address = "Laze Telečkog 5, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1542838132-92c53300491e?w=400",
            latitude = 45.2562,
            longitude = 19.8442,
            rating = 4.8,
            category = "VEGAN"
        ),
        Restaurant(
            id = 11L,
            name = "Restoran Sokače",
            description = "Najbolji vojvođanski roštilj, punjena vešalica, ćevapi i lepinje.",
            address = "Radnička 16, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=400",
            latitude = 45.2485,
            longitude = 19.8480,
            rating = 4.5,
            category = "MEALS"
        ),
        Restaurant(
            id = 12L,
            name = "Idea Detelinara",
            description = "Dnevni višak mlečnih proizvoda, voća i povrća po akcijskim cenama.",
            address = "Janka Čmelika 28, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1578916171728-46686eac8d58?w=400",
            latitude = 45.2660,
            longitude = 19.8115,
            rating = 4.0,
            category = "GROCERIES"
        ),
        Restaurant(
            id = 13L,
            name = "Pekara Kao Nekad",
            description = "Starinske domaće vanilice, breskvice i slane pogačice sa čvarcima.",
            address = "Bulevar Cara Lazara 92, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=400",
            latitude = 45.2410,
            longitude = 19.8290,
            rating = 4.9,
            category = "BAKERY"
        ),
        Restaurant(
            id = 14L,
            name = "Bistro La Force",
            description = "Moderna evropska kuhinja, obrok salate, paste i rižoto.",
            address = "Trg Slobode 4, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=400",
            latitude = 45.2550,
            longitude = 19.8435,
            rating = 4.7,
            category = "MEALS"
        ),
        Restaurant(
            id = 15L,
            name = "Maslina Zdrava Hrana",
            description = "Maslinovo ulje, urme, suvo voće i razne vrste integralnih brašna.",
            address = "Futoška 20, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1542838132-92c53300491e?w=400",
            latitude = 45.2515,
            longitude = 19.8310,
            rating = 4.6,
            category = "VEGAN"
        ),
        Restaurant(
            id = 16L,
            name = "Limanac Kuvana Jela",
            description = "Brza i kvalitetna kuvana jela, čorbe, sarme, punjene paprike.",
            address = "Narodnog Fronta 55, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=400",
            latitude = 45.2385,
            longitude = 19.8330,
            rating = 4.3,
            category = "MEALS"
        ),
        Restaurant(
            id = 17L,
            name = "Maxi Detelinara",
            description = "Sveže upakovani hlebovi, gotova jela i voćni paketi pred zatvaranje.",
            address = "Ilije Birčanina 31, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1578916171728-46686eac8d58?w=400",
            latitude = 45.2625,
            longitude = 19.8170,
            rating = 4.2,
            category = "GROCERIES"
        ),
        Restaurant(
            id = 18L,
            name = "Pekara Jo",
            description = "Moderni kroasani sa nutelom i pistaćima, sendviči i kafa.",
            address = "Zmaj Jovina 22, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=400",
            latitude = 45.2568,
            longitude = 19.8465,
            rating = 4.7,
            category = "BAKERY"
        ),
        Restaurant(
            id = 19L,
            name = "Vege Restoran Ananda",
            description = "Potpuno veganska jela, sejtan, tofu, čapati hleb i veganski čizkejk.",
            address = "Petra Drapšina 43, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1542838132-92c53300491e?w=400",
            latitude = 45.2505,
            longitude = 19.8410,
            rating = 4.8,
            category = "VEGAN"
        ),
        Restaurant(
            id = 20L,
            name = "Dva Štapića",
            description = "Kineska hrana, piletina sa kikirikijem, prolećne rolnice, rezanci.",
            address = "Bulevar Oslobođenja 121, Novi Sad",
            imageUrl = "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=400",
            latitude = 45.2445,
            longitude = 19.8355,
            rating = 4.4,
            category = "MEALS"
        )
    )

    private val initialBags = listOf(
        SurpriseBag(
            id = 101L,
            restaurantId = 1L,
            restaurantName = "Pekara Evropa",
            name = "Porodični Pekarski Paket",
            description = "Sadrži burek sa sirom, slana lisnata peciva i slatke pogačice.",
            originalPrice = 1000.0,
            discountedPrice = 330.0,
            quantityAvailable = 4,
            pickupStartTime = "19:30",
            pickupEndTime = "20:30",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 102L,
            restaurantId = 2L,
            restaurantName = "Bio Špajz Limanac",
            name = "Zeleni Organski Paket",
            description = "Sveže sezonsko voće, organski sok i veganski orašasti namaz.",
            originalPrice = 1500.0,
            discountedPrice = 490.0,
            quantityAvailable = 3,
            pickupStartTime = "18:00",
            pickupEndTime = "19:00",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 103L,
            restaurantId = 3L,
            restaurantName = "Restoran Fontana",
            name = "Kuvani Domaći Obrok",
            description = "Glavno kuvano jelo sa prilogom, hlebom i svežom salatom.",
            originalPrice = 1200.0,
            discountedPrice = 390.0,
            quantityAvailable = 5,
            pickupStartTime = "16:00",
            pickupEndTime = "17:30",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 104L,
            restaurantId = 4L,
            restaurantName = "Univerexport Liman",
            name = "Delikates i Mlečni Paket",
            description = "Kvalitetni sirevi, namazi, jogurti i suvomesnati delikatesi pred istekom roka.",
            originalPrice = 1800.0,
            discountedPrice = 590.0,
            quantityAvailable = 6,
            pickupStartTime = "21:00",
            pickupEndTime = "22:00",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 105L,
            restaurantId = 5L,
            restaurantName = "Poslastičarnica Vremeplov",
            name = "Tradicionalni Slatki Paket",
            description = "Izbor domaćih vojvođanskih kolača (reforma, šampite, vanilice).",
            originalPrice = 2000.0,
            discountedPrice = 690.0,
            quantityAvailable = 2,
            pickupStartTime = "20:00",
            pickupEndTime = "21:00",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 106L,
            restaurantId = 6L,
            restaurantName = "Pekara Violeta",
            name = "Burek & Pite Paket",
            description = "Ukusne pite i mantije punjene sirom ili mesom.",
            originalPrice = 900.0,
            discountedPrice = 290.0,
            quantityAvailable = 4,
            pickupStartTime = "15:00",
            pickupEndTime = "16:30",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 107L,
            restaurantId = 7L,
            restaurantName = "Zdrava Hrana Zeleni Kutak",
            name = "Zdravi Detox Paket",
            description = "Kombuha, integralni krekeri i organski miks orašastih plodova.",
            originalPrice = 1400.0,
            discountedPrice = 450.0,
            quantityAvailable = 3,
            pickupStartTime = "17:30",
            pickupEndTime = "18:45",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 108L,
            restaurantId = 8L,
            restaurantName = "Gostiona Veliki",
            name = "Tradicionalni Ručak",
            description = "Autentični gulaš sa domaćim rezancima ili rinflajš.",
            originalPrice = 1600.0,
            discountedPrice = 530.0,
            quantityAvailable = 3,
            pickupStartTime = "16:30",
            pickupEndTime = "18:00",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 109L,
            restaurantId = 9L,
            restaurantName = "Pekara Sloboda",
            name = "Miks Peciva i Sendviča",
            description = "Sveži sendviči sa suvim vratom, kifle i đevreci.",
            originalPrice = 800.0,
            discountedPrice = 270.0,
            quantityAvailable = 5,
            pickupStartTime = "14:00",
            pickupEndTime = "15:30",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 110L,
            restaurantId = 10L,
            restaurantName = "Organico",
            name = "Sveži Voćni Sokovi",
            description = "Hladno ceđeni detox sokovi od organskog đumbira, limuna i jabuke.",
            originalPrice = 1200.0,
            discountedPrice = 390.0,
            quantityAvailable = 4,
            pickupStartTime = "18:30",
            pickupEndTime = "19:30",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 111L,
            restaurantId = 11L,
            restaurantName = "Restoran Sokače",
            name = "Gourmet Leskovački Roštilj",
            description = "Mesni ćevapi, pljeskavice i sveže lepinje sa roštilja.",
            originalPrice = 1700.0,
            discountedPrice = 550.0,
            quantityAvailable = 4,
            pickupStartTime = "19:00",
            pickupEndTime = "20:30",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 112L,
            restaurantId = 12L,
            restaurantName = "Idea Detelinara",
            name = "Idea Zdravi Paket",
            description = "Sveže voće, grčki jogurti i integralni hleb pred zatvaranje.",
            originalPrice = 1100.0,
            discountedPrice = 360.0,
            quantityAvailable = 7,
            pickupStartTime = "20:30",
            pickupEndTime = "21:30",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 113L,
            restaurantId = 13L,
            restaurantName = "Pekara Kao Nekad",
            name = "Vanilice & Pogačice Paket",
            description = "Starinske domaće vanilice i slane pogačice sa čvarcima.",
            originalPrice = 1300.0,
            discountedPrice = 430.0,
            quantityAvailable = 3,
            pickupStartTime = "18:30",
            pickupEndTime = "19:30",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 114L,
            restaurantId = 14L,
            restaurantName = "Bistro La Force",
            name = "Bistro Italijanski Obrok",
            description = "Izbor paste sa sosom od tartufa ili svežeg rižota.",
            originalPrice = 2200.0,
            discountedPrice = 730.0,
            quantityAvailable = 3,
            pickupStartTime = "17:00",
            pickupEndTime = "18:30",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 115L,
            restaurantId = 15L,
            restaurantName = "Maslina Zdrava Hrana",
            name = "Masline i Grickalice Paket",
            description = "Grčke kalamata masline, bademi i organsko bundevino seme.",
            originalPrice = 1600.0,
            discountedPrice = 520.0,
            quantityAvailable = 5,
            pickupStartTime = "17:00",
            pickupEndTime = "18:30",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 116L,
            restaurantId = 16L,
            restaurantName = "Limanac Kuvana Jela",
            name = "Ekspres Ručak Dana",
            description = "Domaći pasulj sa kobasicom ili punjene paprike sa salatom.",
            originalPrice = 1000.0,
            discountedPrice = 330.0,
            quantityAvailable = 6,
            pickupStartTime = "15:30",
            pickupEndTime = "17:00",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 117L,
            restaurantId = 17L,
            restaurantName = "Maxi Detelinara",
            name = "Maxi Večernja Korpa",
            description = "Sveži hlebovi, gotova jela i fini namazi pred zatvaranje.",
            originalPrice = 1400.0,
            discountedPrice = 460.0,
            quantityAvailable = 5,
            pickupStartTime = "21:00",
            pickupEndTime = "21:50",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 118L,
            restaurantId = 18L,
            restaurantName = "Pekara Jo",
            name = "Kroasan Gourmet Paket",
            description = "Premium lisnati francuski kroasani sa punjenjem od pistaća i lešnika.",
            originalPrice = 1500.0,
            discountedPrice = 490.0,
            quantityAvailable = 3,
            pickupStartTime = "19:00",
            pickupEndTime = "20:00",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 119L,
            restaurantId = 19L,
            restaurantName = "Vege Restoran Ananda",
            name = "Ananda Vege Paket",
            description = "Sejtan burger sa slatkim krompirom i čapati hleb sa humusom.",
            originalPrice = 1500.0,
            discountedPrice = 490.0,
            quantityAvailable = 4,
            pickupStartTime = "16:00",
            pickupEndTime = "17:30",
            status = "AVAILABLE"
        ),
        SurpriseBag(
            id = 120L,
            restaurantId = 20L,
            restaurantName = "Dva Štapića",
            name = "Azijski Wok Paket",
            description = "Rezanci sa piletinom u slatko-kiselom sosu i prolećne rolnice.",
            originalPrice = 1800.0,
            discountedPrice = 590.0,
            quantityAvailable = 4,
            pickupStartTime = "18:00",
            pickupEndTime = "19:30",
            status = "AVAILABLE"
        )
    )

    suspend fun sync() {
        withContext(Dispatchers.IO) {
            // Seed only if we don't already have restaurants to avoid overwriting updated quantities
            val existing = restaurantDao.getRestaurantById(1L)
            if (existing == null) {
                restaurantDao.insertRestaurants(initialRestaurants)
                restaurantDao.insertBags(initialBags)
            }
        }
    }

    /**
     * ADVANCED SEARCH WITH HAVERSINE GEOLOCATION METRIC
     * Performs dynamic distance calculation and filters based on user coordinates.
     */
    fun searchRestaurants(
        userLat: Double,
        userLng: Double,
        radiusKm: Double,
        category: String? = null,
        query: String = ""
    ): Flow<List<Restaurant>> = flow {
        // Trigger sync
        sync()

        // Fetch from local Room DB
        restaurantDao.getAllRestaurants().collect { localList ->
            val processed = localList.map { r ->
                val dist = calculateDistance(userLat, userLng, r.latitude, r.longitude)
                r.copy(distance = dist)
            }.filter { r ->
                val distanceOk = r.distance != null && r.distance <= radiusKm
                val categoryOk = category == null || category == "SVE" || r.category.equals(category, ignoreCase = true)
                val queryOk = query.isEmpty() || r.name.contains(query, ignoreCase = true) || r.address.contains(query, ignoreCase = true)
                distanceOk && categoryOk && queryOk
            }.sortedBy { it.distance }

            emit(processed)
        }
    }.flowOn(Dispatchers.IO)

    fun getBagsByRestaurant(restaurantId: Long): Flow<List<SurpriseBag>> {
        return restaurantDao.getBagsByRestaurant(restaurantId).flowOn(Dispatchers.IO)
    }

    suspend fun getBagById(bagId: Long): SurpriseBag? {
        return withContext(Dispatchers.IO) {
            restaurantDao.getBagById(bagId)
        }
    }

    suspend fun updateBagQuantity(bagId: Long, newQuantity: Int) {
        withContext(Dispatchers.IO) {
            val existing = restaurantDao.getBagById(bagId)
            if (existing != null) {
                val updated = existing.copy(
                    quantityAvailable = newQuantity,
                    status = if (newQuantity <= 0) "SOLD_OUT" else "AVAILABLE"
                )
                restaurantDao.insertBags(listOf(updated))
            }
        }
    }

    /**
     * Highly accurate Haversine Formula for Client-Side spatial projection
     */
    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Earth's radius in KM
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c // returns distance in kilometers
    }
}
