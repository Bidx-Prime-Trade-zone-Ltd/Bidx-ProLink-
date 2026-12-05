package com.example.data.catalogs

data class CountryOption(
    val code: String,
    val iso3: String,
    val name: String,
    val language: String
)

object CountriesCatalog {
    val INITIAL_COUNTRIES: List<CountryOption> = listOf(
        CountryOption("AG", "ATG", "Antigua and Barbuda", "en"),
        CountryOption("AU", "AUS", "Australia", "en"),
        CountryOption("AT", "AUT", "Austria", "de"),
        CountryOption("BS", "BHS", "Bahamas", "en"),
        CountryOption("BD", "BGD", "Bangladesh", "bn"),
        CountryOption("BB", "BRB", "Barbados", "en"),
        CountryOption("BE", "BEL", "Belgium", "nl"),
        CountryOption("BZ", "BLZ", "Belize", "en"),
        CountryOption("BW", "BWA", "Botswana", "en"),
        CountryOption("BG", "BGR", "Bulgaria", "bg"),
        CountryOption("CM", "CMR", "Cameroon", "fr"),
        CountryOption("CA", "CAN", "Canada", "en"),
        CountryOption("HR", "HRV", "Croatia", "hr"),
        CountryOption("CY", "CYP", "Cyprus", "el"),
        CountryOption("CZ", "CZE", "Czechia", "cs"),
        CountryOption("DK", "DNK", "Denmark", "da"),
        CountryOption("DM", "DMA", "Dominica", "en"),
        CountryOption("EE", "EST", "Estonia", "et"),
        CountryOption("SZ", "SWZ", "Eswatini", "en"),
        CountryOption("FJ", "FJI", "Fiji", "en"),
        CountryOption("FI", "FIN", "Finland", "fi"),
        CountryOption("FR", "FRA", "France", "fr"),
        CountryOption("DE", "DEU", "Germany", "de"),
        CountryOption("GH", "GHA", "Ghana", "en"),
        CountryOption("GR", "GRC", "Greece", "el"),
        CountryOption("GD", "GRD", "Grenada", "en"),
        CountryOption("GY", "GUY", "Guyana", "en"),
        CountryOption("HU", "HUN", "Hungary", "hu"),
        CountryOption("IN", "IND", "India", "hi"),
        CountryOption("IE", "IRL", "Ireland", "en"),
        CountryOption("IT", "ITA", "Italy", "it"),
        CountryOption("JM", "JAM", "Jamaica", "en"),
        CountryOption("KE", "KEN", "Kenya", "en"),
        CountryOption("KI", "KIR", "Kiribati", "en"),
        CountryOption("LV", "LVA", "Latvia", "lv"),
        CountryOption("LS", "LSO", "Lesotho", "en"),
        CountryOption("LR", "LBR", "Liberia", "en"),
        CountryOption("LT", "LTU", "Lithuania", "lt"),
        CountryOption("LU", "LUX", "Luxembourg", "fr"),
        CountryOption("MW", "MWI", "Malawi", "en"),
        CountryOption("MT", "MLT", "Malta", "mt"),
        CountryOption("MH", "MHL", "Marshall Islands", "en"),
        CountryOption("MU", "MUS", "Mauritius", "en"),
        CountryOption("FM", "FSM", "Micronesia", "en"),
        CountryOption("NA", "NAM", "Namibia", "en"),
        CountryOption("NR", "NRU", "Nauru", "en"),
        CountryOption("NL", "NLD", "Netherlands", "nl"),
        CountryOption("NZ", "NZL", "New Zealand", "en"),
        CountryOption("NG", "NGA", "Nigeria", "en"),
        CountryOption("PK", "PAK", "Pakistan", "ur"),
        CountryOption("PW", "PLW", "Palau", "en"),
        CountryOption("PG", "PNG", "Papua New Guinea", "en"),
        CountryOption("PH", "PHL", "Philippines", "en"),
        CountryOption("PL", "POL", "Poland", "pl"),
        CountryOption("PT", "PRT", "Portugal", "pt"),
        CountryOption("RO", "ROU", "Romania", "ro"),
        CountryOption("RW", "RWA", "Rwanda", "rw"),
        CountryOption("KN", "KNA", "Saint Kitts and Nevis", "en"),
        CountryOption("LC", "LCA", "Saint Lucia", "en"),
        CountryOption("VC", "VCT", "Saint Vincent and the Grenadines", "en"),
        CountryOption("WS", "WSM", "Samoa", "sm"),
        CountryOption("SC", "SYC", "Seychelles", "en"),
        CountryOption("SL", "SLE", "Sierra Leone", "en"),
        CountryOption("SG", "SGP", "Singapore", "en"),
        CountryOption("SK", "SVK", "Slovakia", "sk"),
        CountryOption("SI", "SVN", "Slovenia", "sl"),
        CountryOption("SB", "SLB", "Solomon Islands", "en"),
        CountryOption("ZA", "ZAF", "South Africa", "en"),
        CountryOption("SS", "SSD", "South Sudan", "en"),
        CountryOption("ES", "ESP", "Spain", "es"),
        CountryOption("SE", "SWE", "Sweden", "sv"),
        CountryOption("TZ", "TZA", "Tanzania", "sw"),
        CountryOption("GM", "GMB", "The Gambia", "en"),
        CountryOption("TO", "TON", "Tonga", "en"),
        CountryOption("TT", "TTO", "Trinidad and Tobago", "en"),
        CountryOption("TV", "TUV", "Tuvalu", "en"),
        CountryOption("UG", "UGA", "Uganda", "en"),
        CountryOption("GB", "GBR", "United Kingdom", "en"),
        CountryOption("US", "USA", "United States", "en"),
        CountryOption("VU", "VUT", "Vanuatu", "fr"),
        CountryOption("ZM", "ZMB", "Zambia", "en"),
        CountryOption("ZW", "ZWE", "Zimbabwe", "en")
    )

    val BY_CODE: Map<String, CountryOption> = INITIAL_COUNTRIES.associateBy { it.code }
    val BY_ISO3: Map<String, CountryOption> = INITIAL_COUNTRIES.associateBy { it.iso3 }

    val SUPPORTED_CURRENCIES: List<Pair<String, String>> = listOf(
        "NGN" to "Nigeria — NGN (₦)",
        "USD" to "United States — USD ($)",
        "GHS" to "Ghana — GHS (GH₵)",
        "KES" to "Kenya — KES (KSh)",
        "ZAR" to "South Africa — ZAR (R)",
        "GBP" to "United Kingdom — GBP (£)",
        "EUR" to "Euro — EUR (€)",
        "CAD" to "Canada — CAD ($)",
        "AUD" to "Australia — AUD ($)",
        "NZD" to "New Zealand — NZD ($)",
        "XOF" to "West African CFA franc — XOF",
        "XAF" to "Central African CFA franc — XAF",
        "EGP" to "Egypt — EGP",
        "MAD" to "Morocco — MAD",
        "INR" to "India — INR (₹)",
        "JPY" to "Japan — JPY (¥)",
        "CNY" to "China — CNY (¥)",
        "AED" to "United Arab Emirates — AED",
        "SAR" to "Saudi Arabia — SAR",
        "QAR" to "Qatar — QAR",
        "CHF" to "Switzerland — CHF",
        "SEK" to "Sweden — SEK",
        "NOK" to "Norway — NOK",
        "DKK" to "Denmark — DKK",
        "SGD" to "Singapore — SGD ($)",
        "HKD" to "Hong Kong — HKD ($)",
        "MYR" to "Malaysia — MYR",
        "PHP" to "Philippines — PHP (₱)",
        "IDR" to "Indonesia — IDR",
        "BRL" to "Brazil — BRL (R$)",
        "MXN" to "Mexico — MXN ($)",
        "THB" to "Thailand — THB (฿)",
        "TRY" to "Türkiye — TRY (₺)",
        "PKR" to "Pakistan — PKR (₨)",
        "BDT" to "Bangladesh — BDT (৳)",
        "UGX" to "Uganda — UGX",
        "TZS" to "Tanzania — TZS",
        "RWF" to "Rwanda — RWF",
        "ETB" to "Ethiopia — ETB",
        "ZMW" to "Zambia — ZMW"
    )

    fun regionSuggestionsForCountry(iso3: String): List<String> = when (iso3.uppercase()) {
        "NGA" -> listOf("Abuja (FCT)", "Lagos", "Oyo", "Rivers", "Kano", "Ogun", "Enugu", "Kaduna", "Delta", "Anambra", "Edo", "Akwa Ibom")
        "GHA" -> listOf("Greater Accra", "Ashanti", "Western", "Central", "Eastern", "Northern", "Volta", "Bono")
        "KEN" -> listOf("Nairobi", "Mombasa", "Kisumu", "Nakuru", "Kiambu", "Uasin Gishu", "Machakos", "Kajiado")
        "ZAF" -> listOf("Gauteng", "Western Cape", "KwaZulu-Natal", "Eastern Cape", "Free State", "Limpopo", "Mpumalanga")
        "GBR" -> listOf("Greater London", "Greater Manchester", "West Midlands", "West Yorkshire", "Scotland", "Wales", "Northern Ireland")
        "USA" -> listOf("California", "Texas", "New York", "Florida", "Illinois", "Georgia", "Washington", "Massachusetts")
        "CAN" -> listOf("Ontario", "British Columbia", "Alberta", "Quebec", "Manitoba", "Nova Scotia")
        "AUS" -> listOf("New South Wales", "Victoria", "Queensland", "Western Australia", "South Australia")
        "IND" -> listOf("Maharashtra", "Karnataka", "Delhi", "Tamil Nadu", "Telangana", "Gujarat", "Uttar Pradesh")
        else -> emptyList()
    }
}
