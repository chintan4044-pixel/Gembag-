package com.example.model

data class Product(
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val rating: Float,
    val reviewCount: Int,
    val description: String,
    val imageUrls: List<String>,
    val details: List<String>,
    val isBestSeller: Boolean = false,
    val isTrending: Boolean = false
)

object Categories {
    const val ALL = "All"
    const val HANDBAGS = "Handbags"
    const val NECKLACES = "Necklaces"
    const val RINGS = "Rings"
    const val BRACELETS = "Bracelets"

    val list = listOf(ALL, HANDBAGS, NECKLACES, RINGS, BRACELETS)
    
    // Icon tags for custom drawing or vector symbols
    fun getCategoryDescription(category: String): String {
        return when (category) {
            HANDBAGS -> "Leather Handbags & Minaudières"
            NECKLACES -> "Pendants & Chokas in Solid Gold"
            RINGS -> "Solitaires & Radiant Eternity Bands"
            BRACELETS -> "Gilded Cuffs & Fluid Diamond Bangles"
            else -> "Fine Curations"
        }
    }
}

val LuxuryProducts = listOf(
    // HANDBAGS
    Product(
        id = "bag_01",
        name = "Aura Calfskin Leather Satchel",
        category = Categories.HANDBAGS,
        price = 1450.0,
        rating = 4.9f,
        reviewCount = 18,
        description = "Chiseled from select full-grain Italian calfskin, the Aura Satchel features geometric brass hinges finished with 24K gold vacuum plating. Its interior is lined with premium midnight-black micro-suede, housing three secret security sleeves.",
        imageUrls = listOf(
            "https://images.unsplash.com/photo-1584917865442-de89df76afd3?auto=format&fit=crop&q=80&w=600",
            "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?auto=format&fit=crop&q=80&w=600"
        ),
        details = listOf(
            "100% full-grain calfskin leather",
            "Solid brass custom-cast hardware with 24K gold coat",
            "Dimensions: 24cm W x 18cm H x 11cm D",
            "Hand-lacquered edge painting",
            "Origin: Handcrafted in Florence, Italy"
        ),
        isBestSeller = true,
        isTrending = true
    ),
    Product(
        id = "bag_02",
        name = "Quilted Satin Demi Clutch",
        category = Categories.HANDBAGS,
        price = 890.0,
        rating = 4.8f,
        reviewCount = 12,
        description = "A sophisticated evening accompaniment, woven from lustrous silk-satin and draped with an interchangeable diamond-cut snake chain. Unlocks through an onyx-embellished clasp.",
        imageUrls = listOf(
            "https://images.unsplash.com/photo-1566150905458-1bf1fc15aae9?auto=format&fit=crop&q=80&w=600",
            "https://images.unsplash.com/photo-1594223274512-ad4803739b7c?auto=format&fit=crop&q=80&w=600"
        ),
        details = listOf(
            "Premium mulberry silk-satin blend",
            "Natural Onyx stone closure setting",
            "110cm detachable hand-polished faceted shoulder chain",
            "Designed layout for high-end smartphones and essentials",
            "Includes bespoke velvet storage dustbag"
        ),
        isBestSeller = false,
        isTrending = true
    ),
    Product(
        id = "bag_03",
        name = "Emerald Cocoon Python Case",
        category = Categories.HANDBAGS,
        price = 2800.0,
        rating = 5.0f,
        reviewCount = 6,
        description = "An archival treasure. Structured Python-embossed calfskin dyed in saturated royal emerald hues, accented by a solid hexagonal custom latch.",
        imageUrls = listOf(
            "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?auto=format&fit=crop&q=80&w=600",
            "https://images.unsplash.com/photo-1584917865442-de89df76afd3?auto=format&fit=crop&q=80&w=600"
        ),
        details = listOf(
            "Artisan scale-embossed heavy leather",
            "Satin gold custom hardware components",
            "Includes certification of origin and authenticity tag",
            "Weight: 0.6 kg",
            "Made in limited quantities (1 of 50 globally)"
        ),
        isBestSeller = false,
        isTrending = false
    ),

    // NECKLACES
    Product(
        id = "neck_01",
        name = "Solitaire Marquise Halo Pendant",
        category = Categories.NECKLACES,
        price = 4200.0,
        rating = 4.9f,
        reviewCount = 24,
        description = "An intricate showpiece. Highlighting a central 1.8-carat marquise-cut VVS1 diamond, embraced by a brilliant halo of micro-pave diamonds on an 18K yellow gold adjustable link-chain.",
        imageUrls = listOf(
            "https://images.unsplash.com/photo-1599643478518-a784e5dc4c8f?auto=format&fit=crop&q=80&w=600",
            "https://images.unsplash.com/photo-1617038260897-41a1f14a8ca0?auto=format&fit=crop&q=80&w=600"
        ),
        details = listOf(
            "1.8 carat main Marquise-cut Diamond (VVS1, Color E)",
            "0.45 carat micro-pave accent diamonds",
            "18-karat certified solid yellow gold chain base",
            "Adjustable safety clasp at 40cm, 42cm, and 45cm",
            "GIA certification laboratory booklet included"
        ),
        isBestSeller = true,
        isTrending = true
    ),
    Product(
        id = "neck_02",
        name = "Serein Royal Akoya Pearl Droplet",
        category = Categories.NECKLACES,
        price = 1950.0,
        rating = 4.7f,
        reviewCount = 15,
        description = "A glowing tribute to maritime luxury. Features an ultra-rare 11mm black Akoya sea pearl carrying iridescent violet overtones, suspended on a platinum bar holding two baguettes.",
        imageUrls = listOf(
            "https://images.unsplash.com/photo-1617038260897-41a1f14a8ca0?auto=format&fit=crop&q=80&w=600",
            "https://images.unsplash.com/photo-1599643478518-a784e5dc4c8f?auto=format&fit=crop&q=80&w=600"
        ),
        details = listOf(
            "11mm AAA-graded Saltwater Akoya Pearl",
            "Platinum PT950 heavy structural setting",
            "0.18 carat step-cut baguette diamonds",
            "Sliding toggle lock mechanism",
            "Fitted leather display case"
        ),
        isBestSeller = false,
        isTrending = true
    ),

    // RINGS
    Product(
        id = "ring_01",
        name = "Imperial Radiant Solitaire Band",
        category = Categories.RINGS,
        price = 7800.0,
        rating = 5.0f,
        reviewCount = 31,
        description = "Our signature engagement masterpiece. A magnificent 3.2-carat radiant-cut center stone set high above a delicate infinity pave shank. Designed to elevate light capture from every angle.",
        imageUrls = listOf(
            "https://images.unsplash.com/photo-1605100804763-247f67b3557e?auto=format&fit=crop&q=80&w=600",
            "https://images.unsplash.com/photo-1598560917505-59a3ad559071?auto=format&fit=crop&q=80&w=600"
        ),
        details = listOf(
            "3.20 carat central Radiant-cut Diamond (IF clarity, Color D)",
            "0.62 carat pave shank round-brilliants",
            "Solid platinum 950 claw prongs",
            "Lifetime sizing adjustments included",
            "Laser inscribed with GIA registry serial"
        ),
        isBestSeller = true,
        isTrending = false
    ),
    Product(
        id = "ring_02",
        name = "Saphir Vintage Marquise Loop",
        category = Categories.RINGS,
        price = 5300.0,
        rating = 4.8f,
        reviewCount = 19,
        description = "An antique revival. Centers an intensely rich 2.1-carat oval Ceylon sapphire, surrounded by a crown of delicate marquise diamonds resembling opening golden flower petals.",
        imageUrls = listOf(
            "https://images.unsplash.com/photo-1598560917505-59a3ad559071?auto=format&fit=crop&q=80&w=600",
            "https://images.unsplash.com/photo-1605100804763-247f67b3557e?auto=format&fit=crop&q=80&w=600"
        ),
        details = listOf(
            "2.1 carat unheated Royal Blue Sapphire from Ceylon",
            "0.75 carat marquise-cut supporting diamonds",
            "18-karat antique gold textured metal detailing",
            "Resists scratch with elevated prongs",
            "Bespoke cedarwood polishing box"
        ),
        isBestSeller = false,
        isTrending = true
    ),

    // BRACELETS
    Product(
        id = "brace_01",
        name = "Guilloché Gold Leaf Link",
        category = Categories.BRACELETS,
        price = 3200.0,
        rating = 4.9f,
        reviewCount = 14,
        description = "Inspired by vintage jewelry carvings, this bold golden leaf mesh chain utilizes concentric guilloché engraving to reflect light in radiant waves. Thick weight and smooth articulation.",
        imageUrls = listOf(
            "https://images.unsplash.com/photo-1611591437281-460bfbe1220a?auto=format&fit=crop&q=80&w=600",
            "https://images.unsplash.com/photo-1573408301185-9146fe634ad0?auto=format&fit=crop&q=80&w=600"
        ),
        details = listOf(
            "Solid 18-karat yellow gold (heavy 28g weight)",
            "Artisan-carved guilloché reflective patterns",
            "Completely articulating invisible links",
            "Patent-pending secure pressure clasp with safety latch",
            "Width: 1.2 cm"
        ),
        isBestSeller = false,
        isTrending = false
    ),
    Product(
        id = "brace_02",
        name = "Infinite Pave Horizon Cuff",
        category = Categories.BRACELETS,
        price = 6500.0,
        rating = 4.9f,
        reviewCount = 22,
        description = "A magnificent continuous band set with four parallel channels of flawless pave diamonds, framed by perfectly polished architectural gold ridges. Hinged for a flush, luxurious fit.",
        imageUrls = listOf(
            "https://images.unsplash.com/photo-1573408301185-9146fe634ad0?auto=format&fit=crop&q=80&w=600",
            "https://images.unsplash.com/photo-1611591437281-460bfbe1220a?auto=format&fit=crop&q=80&w=600"
        ),
        details = listOf(
            "Solid 18-karat rose gold formulation",
            "2.42 total carats brilliant white-cut diamonds",
            "Invisible side clasp mechanism",
            "Flawless internal mirror finish",
            "Certified premium jewelry certification of stamp"
        ),
        isBestSeller = true,
        isTrending = true
    )
)
