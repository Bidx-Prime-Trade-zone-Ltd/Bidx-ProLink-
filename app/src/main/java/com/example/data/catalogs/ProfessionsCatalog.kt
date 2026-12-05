package com.example.data.catalogs

data class HomeCategoryTile(
    val displayName: String,
    val groupName: String,
    val isMore: Boolean = false
)

data class ProfessionGroup(
    val name: String,
    val services: List<String>
)

data class ProfessionItem(
    val name: String,
    val group: String
)

object ProfessionsCatalog {
    val HOME_CATEGORY_TILES: List<HomeCategoryTile> = listOf(
        HomeCategoryTile("Electrical & Power", "Electrical & Power"),
        HomeCategoryTile("Plumbing & Water", "Plumbing & Water"),
        HomeCategoryTile("Driving & Delivery", "Driving & Delivery"),
        HomeCategoryTile("Automotive & Transport", "Automotive & Transport"),
        HomeCategoryTile("Building & Masonry", "Building & Masonry"),
        HomeCategoryTile("Carpentry & Furniture", "Carpentry & Furniture"),
        HomeCategoryTile("Cooling & Refrigeration", "Cooling & Refrigeration"),
        HomeCategoryTile("Cleaning & Home Care", "Cleaning & Domestic"),
        HomeCategoryTile("More categories", "", isMore = true)
    )

    val PROFESSION_GROUPS: List<ProfessionGroup> = listOf(
        ProfessionGroup(
            "Electrical & Power",
            listOf(
                "Electrician", "House wiring", "Industrial electrician", "Electrical maintenance",
                "Power systems technician", "Transformer technician", "Meter installer",
                "Generator technician", "Solar installer", "Inverter technician",
                "Renewable energy engineer", "Electrical engineer", "Electrical inspector",
                "Smart home installer"
            )
        ),
        ProfessionGroup(
            "Plumbing & Water",
            listOf(
                "Plumber", "Pipe fitter", "Borehole driller", "Pump technician",
                "Water treatment technician", "Bathroom installer", "Drainage technician",
                "Sewage technician", "Irrigation installer"
            )
        ),
        ProfessionGroup(
            "Building & Masonry",
            listOf(
                "Bricklayer", "Block maker", "Mason", "Plasterer", "Concrete worker", "Tiler",
                "Roofing contractor", "Roof installer", "Scaffolder", "POP ceiling installer",
                "Floor screeding", "Waterproofing technician", "Site supervisor",
                "Building contractor", "Civil engineer", "Quantity surveyor", "Land surveyor",
                "Architect", "Structural engineer"
            )
        ),
        ProfessionGroup(
            "Carpentry & Furniture",
            listOf(
                "Carpenter", "Furniture maker", "Cabinet maker", "Joiner", "Upholsterer",
                "Furniture restorer", "Door installer", "Kitchen fitter", "Wood carver",
                "Interior woodworker", "Aluminium fabricator", "Glass installer"
            )
        ),
        ProfessionGroup(
            "Painting & Decoration",
            listOf(
                "House painter", "Industrial painter", "Spray painter", "Wall decorator",
                "Wallpaper installer", "POP designer", "Interior decorator", "Interior designer",
                "Exterior finishing", "Sign painter"
            )
        ),
        ProfessionGroup(
            "Cooling & Refrigeration",
            listOf(
                "AC installer", "AC repair technician", "Refrigerator repairer",
                "Cold room technician", "HVAC engineer", "Ventilation installer",
                "Freezer repairer", "Chiller technician"
            )
        ),
        ProfessionGroup(
            "Automotive & Transport",
            listOf(
                "Auto mechanic", "Auto electrician", "Panel beater", "Auto painter", "Vulcanizer",
                "Tyre specialist", "Vehicle diagnostic technician", "Diesel mechanic",
                "Motorcycle mechanic", "Tricycle mechanic", "Auto AC technician", "Car detailer",
                "Car washer", "Vehicle upholsterer"
            )
        ),
        ProfessionGroup(
            "Driving & Delivery",
            listOf(
                "Driver", "Private driver", "Corporate driver", "Chauffeur", "Truck driver",
                "Heavy-duty driver", "Delivery driver", "Dispatch rider", "Logistics operator",
                "Fleet manager"
            )
        ),
        ProfessionGroup(
            "Welding & Metalwork",
            listOf(
                "Welder", "Iron bender", "Steel fabricator", "Metal fabricator", "Blacksmith",
                "Gate maker", "Railing installer", "Machinist", "CNC operator",
                "Foundry technician", "Sheet metal worker"
            )
        ),
        ProfessionGroup(
            "ICT & Software",
            listOf(
                "Software developer", "Frontend developer", "Backend developer", "Full stack developer",
                "Mobile app developer", "Web designer", "UI/UX designer", "QA tester",
                "Cybersecurity specialist", "IT support technician", "Network engineer",
                "Cloud engineer", "DevOps engineer", "Database administrator", "Data analyst",
                "Data scientist", "AI engineer", "Computer technician", "Laptop repair technician",
                "Phone repair technician", "CCTV installer", "Telecom technician",
                "Fiber optic technician", "Computer trainer"
            )
        ),
        ProfessionGroup(
            "Beauty & Grooming",
            listOf(
                "Barber", "Hair stylist", "Braider", "Hairdresser", "Makeup artist",
                "Nail technician", "Lash technician", "Skincare specialist", "Esthetician",
                "Spa therapist", "Massage therapist", "Gele artist", "Beauty trainer"
            )
        ),
        ProfessionGroup(
            "Fashion & Textiles",
            listOf(
                "Tailor", "Fashion designer", "Dressmaker", "Pattern maker", "Embroidery specialist",
                "Textile printer", "Weaver", "Shoe maker", "Bag maker", "Leather worker",
                "Jewellery maker", "Costume designer", "Alterations specialist"
            )
        ),
        ProfessionGroup(
            "Food & Catering",
            listOf(
                "Chef", "Cook", "Caterer", "Baker", "Pastry chef", "Cake decorator",
                "Small chops maker", "Food vendor", "Bartender", "Mixologist", "Food processor",
                "Butcher", "Fish processor", "Food safety consultant"
            )
        ),
        ProfessionGroup(
            "Cleaning & Domestic",
            listOf(
                "House cleaner", "Office cleaner", "Deep cleaning specialist",
                "Post-construction cleaner", "Laundry professional", "Dry cleaner",
                "Carpet cleaner", "Sofa cleaner", "Pest control technician", "Fumigator",
                "Housekeeper", "Nanny", "Caregiver", "Domestic assistant"
            )
        ),
        ProfessionGroup(
            "Events & Entertainment",
            listOf(
                "Event planner", "Event decorator", "MC", "DJ", "Live band musician", "Singer",
                "Dancer", "Sound engineer", "Lighting technician", "Stage designer",
                "Event photographer", "Videographer", "Wedding planner", "Usher",
                "Cinematographer", "Film editor", "Content creator"
            )
        ),
        ProfessionGroup(
            "Education & Training",
            listOf(
                "Primary school tutor", "Secondary school tutor", "Mathematics tutor",
                "English tutor", "Science tutor", "Language tutor", "Coding tutor",
                "Music teacher", "Vocational trainer", "Driving instructor", "Exam coach",
                "Career coach", "Adult literacy teacher", "Special needs educator",
                "Online instructor"
            )
        ),
        ProfessionGroup(
            "Health & Wellness",
            listOf(
                "Doctor", "Nurse", "Midwife", "Pharmacist", "Physiotherapist", "Dentist",
                "Optometrist", "Medical laboratory scientist", "Nutritionist", "Dietitian",
                "Psychologist", "Counsellor", "Occupational therapist", "Fitness trainer",
                "Yoga instructor", "Health educator", "Community health worker"
            )
        ),
        ProfessionGroup(
            "Legal & Compliance",
            listOf(
                "Lawyer", "Legal consultant", "Paralegal", "Notary", "Company secretary",
                "Compliance officer", "Tax consultant", "Immigration consultant",
                "Document preparation specialist"
            )
        ),
        ProfessionGroup(
            "Business & Finance",
            listOf(
                "Accountant", "Bookkeeper", "Auditor", "Financial analyst", "Business consultant",
                "Management consultant", "HR consultant", "Recruiter", "Payroll specialist",
                "Procurement specialist", "Sales consultant", "Marketing consultant",
                "Business development consultant", "Insurance broker", "Investment adviser"
            )
        ),
        ProfessionGroup(
            "Marketing & Creative",
            listOf(
                "Graphic designer", "Brand designer", "Illustrator", "Copywriter", "SEO specialist",
                "Digital marketer", "Social media manager", "Content strategist",
                "Public relations specialist", "Animator", "3D artist", "Product designer",
                "Voice-over artist", "Translator", "Interpreter", "Proofreader", "Editor"
            )
        ),
        ProfessionGroup(
            "Agriculture & Livestock",
            listOf(
                "Farmer", "Crop specialist", "Agronomist", "Poultry farmer", "Fish farmer",
                "Livestock farmer", "Veterinarian", "Animal health technician", "Beekeeper",
                "Agro-processing technician", "Farm equipment mechanic", "Irrigation specialist",
                "Greenhouse technician", "Agricultural extension worker", "Landscaper"
            )
        ),
        ProfessionGroup(
            "Property & Real Estate",
            listOf(
                "Estate agent", "Property manager", "Facility manager", "Real estate valuer",
                "Building inspector", "Home inspector", "Property photographer",
                "Letting agent", "Estate surveyor"
            )
        ),
        ProfessionGroup(
            "Security & Safety",
            listOf(
                "Security guard", "Security consultant", "Fire safety technician",
                "Fire alarm installer", "Access control installer", "CCTV technician",
                "Occupational safety officer", "Risk assessor", "Emergency response trainer"
            )
        ),
        ProfessionGroup(
            "Travel & Hospitality",
            listOf(
                "Tour guide", "Travel agent", "Hotel manager", "Hotel receptionist",
                "Guest services officer", "Housekeeping supervisor", "Tour operator",
                "Hospitality trainer", "Reservation agent"
            )
        ),
        ProfessionGroup(
            "Marine & Aviation",
            listOf(
                "Marine engineer", "Boat mechanic", "Boat operator", "Ship electrician", "Diver",
                "Marine technician", "Aircraft mechanic", "Aircraft electrician", "Drone pilot",
                "Drone repair technician", "Aviation technician"
            )
        ),
        ProfessionGroup(
            "Manufacturing & Industry",
            listOf(
                "Machine operator", "Industrial mechanic", "Production supervisor",
                "Quality control inspector", "Packaging technician", "Printing technician",
                "3D printing technician", "Industrial automation technician",
                "Instrumentation technician", "Textile machine operator"
            )
        ),
        ProfessionGroup(
            "Artisan & Handicraft",
            listOf(
                "Potter", "Ceramic artist", "Sculptor", "Wood carver", "Bead maker",
                "Basket weaver", "Cobbler", "Leather artisan", "Traditional craftsperson",
                "Sign writer"
            )
        ),
        ProfessionGroup(
            "Office & Administration",
            listOf(
                "Virtual assistant", "Administrative assistant", "Secretary",
                "Data entry specialist", "Customer support agent", "Call centre agent",
                "Office manager", "Personal assistant", "Project coordinator",
                "Operations assistant"
            )
        ),
        ProfessionGroup(
            "Sports & Recreation",
            listOf(
                "Sports coach", "Football coach", "Swimming instructor", "Personal trainer",
                "Martial arts instructor", "Dance instructor", "Recreation instructor", "Referee"
            )
        ),
        ProfessionGroup(
            "Research & Science",
            listOf(
                "Research assistant", "Laboratory technician", "Chemist", "Biologist",
                "Environmental scientist", "Geologist", "Survey technician", "GIS specialist",
                "Statistician", "Research consultant"
            )
        ),
        ProfessionGroup(
            "Community & Social Services",
            listOf(
                "Social worker", "Community organiser", "NGO consultant", "Career counsellor",
                "Disability support worker", "Youth mentor", "Family support worker"
            )
        ),
        ProfessionGroup(
            "Other Specialist Services",
            listOf(
                "Repair technician", "Installation specialist", "Maintenance contractor",
                "Consultant", "Freelancer", "Other professional"
            )
        )
    )

    val ALL_PROFESSIONS: List<ProfessionItem> = PROFESSION_GROUPS.flatMap { group ->
        group.services.map { service -> ProfessionItem(service, group.name) }
    }
}
