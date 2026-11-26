package com.example.homezyapp

data class Property(
    val id: String,
    val price: String,
    val title: String,
    val address: String,
    val beds: Int,
    val baths: Int,
    val area: String,
    val description: String,
    val amenities: List<String>,
    val imageRes: Int
)

// Sample data. It is copied into the database the first time the app runs.
object PropertyCatalog {

    val all = listOf(
        Property(
            id = "p1",
            price = "₹85,00,000",
            title = "3 BHK Apartment",
            address = "Flat 402, Sunrise Heights, Baner Road, Pune 411045",
            beds = 3,
            baths = 2,
            area = "1,250",
            description = "Bright corner flat with a balcony, modular kitchen and covered parking. Close to schools and the main road.",
            amenities = listOf("Parking", "Lift", "Gym", "Security"),
            imageRes = R.drawable.property_1
        ),
        Property(
            id = "p2",
            price = "₹62,50,000",
            title = "2 BHK Flat",
            address = "Flat 210, Green Park Society, Wakad, Pune 411057",
            beds = 2,
            baths = 2,
            area = "1,050",
            description = "Well-ventilated flat near the main road with covered parking and power backup.",
            amenities = listOf("Parking", "Gym"),
            imageRes = R.drawable.property_3
        ),
        Property(
            id = "p3",
            price = "₹1,20,00,000",
            title = "4 BHK Villa",
            address = "Villa 12, Lake View Colony, Wakad, Pune 411057",
            beds = 4,
            baths = 3,
            area = "2,000",
            description = "Spacious villa with a private garden, three car parking spaces and a quiet neighbourhood.",
            amenities = listOf("Garden", "Parking", "Security"),
            imageRes = R.drawable.property_2
        ),
        Property(
            id = "p4",
            price = "₹68,00,000",
            title = "2 BHK Flat",
            address = "Flat 5B, Shivaji Nagar, Kothrud, Pune 411038",
            beds = 2,
            baths = 2,
            area = "1,000",
            description = "Compact flat close to schools, markets and the bus stop, with lift access and parking.",
            amenities = listOf("Lift", "Parking"),
            imageRes = R.drawable.property_4
        ),
        Property(
            id = "p5",
            price = "₹42,000/mo",
            title = "2 BHK Flat",
            address = "Flat 301, Phase 2, Hinjewadi, Pune 411057",
            beds = 2,
            baths = 2,
            area = "950",
            description = "Rental flat in Hinjewadi Phase 2, close to IT parks. Available from next month.",
            amenities = listOf("Parking", "Lift"),
            imageRes = R.drawable.property_3
        )
    )

    fun findById(id: String?): Property? = all.firstOrNull { it.id == id }
}