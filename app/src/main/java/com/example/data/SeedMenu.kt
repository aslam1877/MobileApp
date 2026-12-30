package com.example.data

import com.example.data.model.MenuItemEntity

/**
 * Complete Veg Menu for Chowpati's Family Restaurant (Since 1997),
 * transcribed directly from the restaurant's menu card with exact Half, Full, and Full/2 prices.
 */
object SeedMenu {
    const val CATEGORY_ALL = "All"
    const val CATEGORY_PAV_BHAJI = "Pav Bhaji Special"
    const val CATEGORY_DABELI = "Dabeli Snacks"
    const val CATEGORY_GRAVY_DRY = "Gravy & Dry Specials"
    const val CATEGORY_SOUPS = "Veg Soups"
    const val CATEGORY_BHEL = "Chinese Bhel Special"
    const val CATEGORY_RICE = "Veg. Chinese Rice"
    const val CATEGORY_NOODLES = "Veg Noodles"

    val categories: List<String> = listOf(
        CATEGORY_ALL,
        CATEGORY_PAV_BHAJI,
        CATEGORY_DABELI,
        CATEGORY_GRAVY_DRY,
        CATEGORY_SOUPS,
        CATEGORY_BHEL,
        CATEGORY_RICE,
        CATEGORY_NOODLES
    )

    val initialItems: List<MenuItemEntity> = listOf(
        // ── Pav Bhaji Special ──────────────────────────────────────────
        MenuItemEntity(
            id = 1,
            name = "Pav Bhaji",
            category = CATEGORY_PAV_BHAJI,
            price = 65.0,
            description = "Classic Mumbai-style spiced vegetable bhaji topped with butter, served hot with soft toasted pav.",
            imageResName = "img_wok_kungpao",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 10,
            isPopular = true
        ),
        MenuItemEntity(
            id = 2,
            name = "Spl. Cheese Pav Bhaji",
            category = CATEGORY_PAV_BHAJI,
            price = 90.0,
            description = "Rich buttered pav bhaji generously loaded with melted grated cheese and served with warm pav.",
            imageResName = "img_wok_kungpao",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 12,
            isPopular = true
        ),
        MenuItemEntity(
            id = 3,
            name = "Kolhapuri Pav Bhaji",
            category = CATEGORY_PAV_BHAJI,
            price = 80.0,
            description = "Fiery Kolhapuri-spiced vegetable mash cooked with garlic-chili masala and served with butter pav.",
            imageResName = "img_wok_kungpao",
            spiceLevel = 3,
            isVegetarian = true,
            prepMinutes = 12
        ),
        MenuItemEntity(
            id = 4,
            name = "Mix Pav Bhaji",
            category = CATEGORY_PAV_BHAJI,
            price = 90.0,
            description = "Hearty house mix pav bhaji tossed with extra veggies, spices, and a rich dollop of butter.",
            imageResName = "img_wok_kungpao",
            spiceLevel = 2,
            isVegetarian = true,
            prepMinutes = 12
        ),
        MenuItemEntity(
            id = 5,
            name = "Only Bhaji",
            category = CATEGORY_PAV_BHAJI,
            price = 50.0,
            description = "Single serving of freshly mashed spiced pav bhaji gravy topped with butter and lemon.",
            imageResName = "img_wok_kungpao",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 8
        ),
        MenuItemEntity(
            id = 6,
            name = "Extra Pav Pair",
            category = CATEGORY_PAV_BHAJI,
            price = 20.0,
            description = "Pair of soft bakery pav toasted lightly on the tawa with butter.",
            imageResName = "img_dumplings",
            spiceLevel = 0,
            isVegetarian = true,
            prepMinutes = 4
        ),

        // ── Dabeli Snacks ──────────────────────────────────────────────
        MenuItemEntity(
            id = 7,
            name = "Kachchi Dabeli",
            category = CATEGORY_DABELI,
            price = 30.0,
            description = "Sweet-and-spicy Kutchi potato masala stuffed in buttered pav with masala peanuts, sev, and chutney.",
            imageResName = "img_dumplings",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 6,
            isPopular = true
        ),

        // ── Gravy & Dry Specials (Half / Full / Full/2) ────────────────
        MenuItemEntity(
            id = 8,
            name = "Veg Manchurian",
            category = CATEGORY_GRAVY_DRY,
            price = 130.0,
            halfPrice = 80.0,
            fullByTwoPrice = 140.0,
            description = "Crispy vegetable balls tossed in savory garlic-soy Manchurian sauce with chopped scallions.",
            imageResName = "img_dumplings",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 12,
            isPopular = true
        ),
        MenuItemEntity(
            id = 9,
            name = "Veg Manchurian (Gravy)",
            category = CATEGORY_GRAVY_DRY,
            price = 140.0,
            halfPrice = 90.0,
            fullByTwoPrice = 150.0,
            description = "Golden veg dumplings simmered in thick, glossy garlic-ginger Manchurian gravy.",
            imageResName = "img_wok_kungpao",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 14
        ),
        MenuItemEntity(
            id = 10,
            name = "Veg 65",
            category = CATEGORY_GRAVY_DRY,
            price = 130.0,
            halfPrice = 80.0,
            fullByTwoPrice = 140.0,
            description = "Crunchy spiced vegetable bites tempered with curry leaves, green chilies, and tangy seasoning.",
            imageResName = "img_dumplings",
            spiceLevel = 2,
            isVegetarian = true,
            prepMinutes = 12
        ),
        MenuItemEntity(
            id = 11,
            name = "Veg Chilly",
            category = CATEGORY_GRAVY_DRY,
            price = 130.0,
            halfPrice = 80.0,
            fullByTwoPrice = 140.0,
            description = "Crisp tossed veggies glazed in fiery green-chili soy sauce with onions and capsicum.",
            imageResName = "img_wok_kungpao",
            spiceLevel = 2,
            isVegetarian = true,
            prepMinutes = 12
        ),
        MenuItemEntity(
            id = 12,
            name = "Veg Crispy",
            category = CATEGORY_GRAVY_DRY,
            price = 130.0,
            halfPrice = 80.0,
            fullByTwoPrice = 140.0,
            description = "Batter-fried mixed vegetables tossed over high flame in sweet-spicy Schezwan chili glaze.",
            imageResName = "img_dumplings",
            spiceLevel = 2,
            isVegetarian = true,
            prepMinutes = 14,
            isPopular = true
        ),
        MenuItemEntity(
            id = 13,
            name = "Veg Tadka",
            category = CATEGORY_GRAVY_DRY,
            price = 130.0,
            halfPrice = 80.0,
            fullByTwoPrice = 140.0,
            description = "Wok-tossed veg starter finished with aromatic smoky garlic-chili tadka.",
            imageResName = "img_wok_kungpao",
            spiceLevel = 2,
            isVegetarian = true,
            prepMinutes = 13
        ),

        // ── Veg Soups (Half / Full / Full/2) ───────────────────────────
        MenuItemEntity(
            id = 14,
            name = "Veg Manchow Soup",
            category = CATEGORY_SOUPS,
            price = 90.0,
            halfPrice = 50.0,
            fullByTwoPrice = 100.0,
            description = "Hot spiced Indo-Chinese vegetable soup topped with crispy fried noodles and coriander.",
            imageResName = "img_noodles",
            spiceLevel = 2,
            isVegetarian = true,
            prepMinutes = 8,
            isPopular = true
        ),
        MenuItemEntity(
            id = 15,
            name = "Veg Tomato Soup (Plain)",
            category = CATEGORY_SOUPS,
            price = 90.0,
            halfPrice = 50.0,
            fullByTwoPrice = 100.0,
            description = "Smooth, comforting slow-simmered tomato soup lightly seasoned with black pepper.",
            imageResName = "img_wok_kungpao",
            spiceLevel = 0,
            isVegetarian = true,
            prepMinutes = 8
        ),
        MenuItemEntity(
            id = 16,
            name = "Veg Hot & Sour Soup",
            category = CATEGORY_SOUPS,
            price = 90.0,
            halfPrice = 50.0,
            fullByTwoPrice = 100.0,
            description = "Bold and tangy vegetable broth balanced with chili heat, vinegar, and shredded veggies.",
            imageResName = "img_noodles",
            spiceLevel = 2,
            isVegetarian = true,
            prepMinutes = 8
        ),
        MenuItemEntity(
            id = 17,
            name = "Veg Noodles Soup",
            category = CATEGORY_SOUPS,
            price = 100.0,
            halfPrice = 60.0,
            fullByTwoPrice = 100.0,
            description = "Steaming savory clear broth filled with tender noodles and finely sliced garden vegetables.",
            imageResName = "img_noodles",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 9
        ),
        MenuItemEntity(
            id = 18,
            name = "Veg Ginger Soup",
            category = CATEGORY_SOUPS,
            price = 100.0,
            halfPrice = 60.0,
            fullByTwoPrice = 100.0,
            description = "Warming clear vegetable soup infused with fresh crushed ginger and green onion.",
            imageResName = "img_noodles",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 8
        ),
        MenuItemEntity(
            id = 19,
            name = "Veg Garlic Soup",
            category = CATEGORY_SOUPS,
            price = 100.0,
            halfPrice = 60.0,
            fullByTwoPrice = 100.0,
            description = "Fragrant roasted-garlic vegetable broth finished with pepper and spring onion.",
            imageResName = "img_noodles",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 8
        ),

        // ── Chinese Bhel Special ───────────────────────────────────────
        MenuItemEntity(
            id = 20,
            name = "Veg Chinese Bhel",
            category = CATEGORY_BHEL,
            price = 200.0,
            halfPrice = 100.0,
            description = "Crunchy fried noodles tossed with tangy Schezwan chutney, cabbage, onions, and crisp Manchurian bits.",
            imageResName = "img_hero_wok",
            spiceLevel = 2,
            isVegetarian = true,
            prepMinutes = 8,
            isPopular = true
        ),
        MenuItemEntity(
            id = 21,
            name = "Veg Cheese Chinese Bhel",
            category = CATEGORY_BHEL,
            price = 240.0,
            halfPrice = 120.0,
            description = "House-favorite crispy Chinese bhel topped generously with shredded melted cheese.",
            imageResName = "img_hero_wok",
            spiceLevel = 2,
            isVegetarian = true,
            prepMinutes = 9
        ),
        MenuItemEntity(
            id = 22,
            name = "American Choupsey",
            category = CATEGORY_BHEL,
            price = 200.0,
            description = "Crispy noodle nest layered with sweet-and-tangy vegetable gravy sauce.",
            imageResName = "img_hero_wok",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 14
        ),

        // ── Veg. Chinese Rice (Half / Full / Full/2) ───────────────────
        MenuItemEntity(
            id = 23,
            name = "Veg Fried Rice",
            category = CATEGORY_RICE,
            price = 130.0,
            halfPrice = 80.0,
            fullByTwoPrice = 140.0,
            description = "Fluffy wok-tossed rice with crisp cabbage, carrot, beans, soy sauce, and spring onion.",
            imageResName = "img_hero_wok",
            spiceLevel = 0,
            isVegetarian = true,
            prepMinutes = 10,
            isPopular = true
        ),
        MenuItemEntity(
            id = 24,
            name = "Veg Schezwan Rice",
            category = CATEGORY_RICE,
            price = 130.0,
            halfPrice = 80.0,
            fullByTwoPrice = 140.0,
            description = "Aromatic fried rice tossed in fiery house Schezwan red-chili garlic sauce.",
            imageResName = "img_hero_wok",
            spiceLevel = 2,
            isVegetarian = true,
            prepMinutes = 11,
            isPopular = true
        ),
        MenuItemEntity(
            id = 25,
            name = "Veg Singapore Rice",
            category = CATEGORY_RICE,
            price = 140.0,
            halfPrice = 90.0,
            fullByTwoPrice = 150.0,
            description = "Zesty golden wok rice spiced lightly with ginger, peppers, and aromatic seasoning.",
            imageResName = "img_hero_wok",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 12
        ),
        MenuItemEntity(
            id = 26,
            name = "Veg Combination Rice",
            category = CATEGORY_RICE,
            price = 140.0,
            halfPrice = 90.0,
            fullByTwoPrice = 150.0,
            description = "Popular street-style mix of wok-fried rice and Hakka noodles tossed together.",
            imageResName = "img_hero_wok",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 12
        ),
        MenuItemEntity(
            id = 27,
            name = "Veg Hong Kong Rice",
            category = CATEGORY_RICE,
            price = 140.0,
            halfPrice = 90.0,
            fullByTwoPrice = 150.0,
            description = "Sweet-savory wok rice with roasted red chilies, crisp veggies, and green onion.",
            imageResName = "img_hero_wok",
            spiceLevel = 2,
            isVegetarian = true,
            prepMinutes = 12
        ),
        MenuItemEntity(
            id = 28,
            name = "Veg Manchurian Rice",
            category = CATEGORY_RICE,
            price = 140.0,
            halfPrice = 90.0,
            fullByTwoPrice = 150.0,
            description = "Flavorful fried rice loaded with crispy veg Manchurian balls and tangy garlic sauce.",
            imageResName = "img_wok_kungpao",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 13
        ),
        MenuItemEntity(
            id = 29,
            name = "Veg Chilly Fried Rice",
            category = CATEGORY_RICE,
            price = 140.0,
            halfPrice = 90.0,
            fullByTwoPrice = 150.0,
            description = "Spicy green-chili and garlic fried rice tossed briskly with crisp capsicum.",
            imageResName = "img_hero_wok",
            spiceLevel = 3,
            isVegetarian = true,
            prepMinutes = 12
        ),
        MenuItemEntity(
            id = 30,
            name = "Veg Triple Schezwan Rice",
            category = CATEGORY_RICE,
            price = 200.0,
            halfPrice = 120.0,
            fullByTwoPrice = 210.0,
            description = "Signature combo of Schezwan fried rice, noodles, crispy noodles, and rich Manchurian gravy.",
            imageResName = "img_wok_kungpao",
            spiceLevel = 2,
            isVegetarian = true,
            prepMinutes = 15,
            isPopular = true
        ),
        MenuItemEntity(
            id = 31,
            name = "Veg Shanghai Rice",
            category = CATEGORY_RICE,
            price = 140.0,
            halfPrice = 90.0,
            fullByTwoPrice = 150.0,
            description = "Smoky soy-glazed rice tossed with crunchy vegetables and Shanghai-style spice mix.",
            imageResName = "img_hero_wok",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 12
        ),
        MenuItemEntity(
            id = 32,
            name = "Veg Kolhapuri Rice",
            category = CATEGORY_RICE,
            price = 140.0,
            halfPrice = 90.0,
            fullByTwoPrice = 150.0,
            description = "Fiery Desi-Chinese rice seasoned with bold Kolhapuri chili masala and garlic.",
            imageResName = "img_hero_wok",
            spiceLevel = 3,
            isVegetarian = true,
            prepMinutes = 12
        ),

        // ── Veg Noodles (Half / Full / Full/2) ─────────────────────────
        MenuItemEntity(
            id = 33,
            name = "Veg Hakka Noodles",
            category = CATEGORY_NOODLES,
            price = 130.0,
            halfPrice = 80.0,
            fullByTwoPrice = 140.0,
            description = "Classic smoky wok-tossed wheat noodles with shredded cabbage, carrot, capsicum, and soy.",
            imageResName = "img_noodles",
            spiceLevel = 0,
            isVegetarian = true,
            prepMinutes = 10,
            isPopular = true
        ),
        MenuItemEntity(
            id = 34,
            name = "Veg Schezwan Noodles",
            category = CATEGORY_NOODLES,
            price = 130.0,
            halfPrice = 80.0,
            fullByTwoPrice = 140.0,
            description = "Springy noodles tossed briskly in spicy house-made Schezwan chili-garlic sauce.",
            imageResName = "img_noodles",
            spiceLevel = 2,
            isVegetarian = true,
            prepMinutes = 11,
            isPopular = true
        ),
        MenuItemEntity(
            id = 35,
            name = "Veg Singapore Noodles",
            category = CATEGORY_NOODLES,
            price = 140.0,
            halfPrice = 90.0,
            fullByTwoPrice = 150.0,
            description = "Flavorful golden stir-fried noodles with bright ginger, pepper, and crisp vegetables.",
            imageResName = "img_noodles",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 12
        ),
        MenuItemEntity(
            id = 36,
            name = "Veg Hong Kong Noodles",
            category = CATEGORY_NOODLES,
            price = 140.0,
            halfPrice = 90.0,
            fullByTwoPrice = 150.0,
            description = "Sweet-and-spicy wok noodles tossed with red chili glaze and fresh scallions.",
            imageResName = "img_noodles",
            spiceLevel = 2,
            isVegetarian = true,
            prepMinutes = 12
        ),
        MenuItemEntity(
            id = 37,
            name = "Veg Manchurian Noodles",
            category = CATEGORY_NOODLES,
            price = 140.0,
            halfPrice = 90.0,
            fullByTwoPrice = 150.0,
            description = "Stir-fried noodles paired with savory crispy Manchurian balls and garlic soy.",
            imageResName = "img_noodles",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 13
        ),
        MenuItemEntity(
            id = 38,
            name = "Veg Chilly Noodles",
            category = CATEGORY_NOODLES,
            price = 140.0,
            halfPrice = 90.0,
            fullByTwoPrice = 150.0,
            description = "High-heat noodles tossed with green chilies, crushed garlic, and crisp capsicum.",
            imageResName = "img_noodles",
            spiceLevel = 3,
            isVegetarian = true,
            prepMinutes = 12
        ),
        MenuItemEntity(
            id = 39,
            name = "Veg Triple Noodles",
            category = CATEGORY_NOODLES,
            price = 200.0,
            halfPrice = 120.0,
            fullByTwoPrice = 210.0,
            description = "Hearty combo of Schezwan noodles, fried rice, crispy noodles, and rich Manchurian gravy.",
            imageResName = "img_noodles",
            spiceLevel = 2,
            isVegetarian = true,
            prepMinutes = 15,
            isPopular = true
        ),
        MenuItemEntity(
            id = 40,
            name = "Veg Shanghai Noodle",
            category = CATEGORY_NOODLES,
            price = 140.0,
            halfPrice = 90.0,
            fullByTwoPrice = 150.0,
            description = "Savory dark-soy wok noodles with smoky aroma and crunchy shredded vegetables.",
            imageResName = "img_noodles",
            spiceLevel = 1,
            isVegetarian = true,
            prepMinutes = 12
        ),
        MenuItemEntity(
            id = 41,
            name = "Veg Kolhapuri Noodle",
            category = CATEGORY_NOODLES,
            price = 140.0,
            halfPrice = 90.0,
            fullByTwoPrice = 150.0,
            description = "Bold spicy noodles fused with authentic Kolhapuri red-chili garlic masala.",
            imageResName = "img_noodles",
            spiceLevel = 3,
            isVegetarian = true,
            prepMinutes = 12
        )
    )
}
