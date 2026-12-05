package com.example.data.catalogs

data class DocumentRequirement(
    val id: String,
    val documentType: String,
    val title: String,
    val description: String,
    val required: Boolean,
    val conditional: Boolean,
    val countryIso3: String,
    val countryName: String,
    val professionFamily: String,
    val authority: String?,
    val jurisdictionStatus: String,
    val jurisdictionNote: String,
    val evidenceRoute: String,
    val collectReference: Boolean
)

private data class FamilyRuleDef(
    val id: String,
    val title: String,
    val description: String,
    val conditional: Boolean = false
)

object ProfessionalRequirementsCatalog {

    private val REGULATED_GROUPS = setOf(
        "Health & Wellness", "Legal & Compliance", "Education & Training",
        "Building & Masonry", "Electrical & Power", "Business & Finance",
        "Property & Real Estate", "Security & Safety", "Marine & Aviation",
        "Research & Science", "Community & Social Services"
    )

    private val COUNTRY_AUTHORITIES: Map<String, Map<String, String>> = mapOf(
        "NGA" to mapOf(
            "medical" to "Medical and Dental Council of Nigeria (MDCN)",
            "nursing" to "Nursing and Midwifery Council of Nigeria (NMCN)",
            "pharmacy" to "Pharmacists Council of Nigeria (PCN)",
            "teaching" to "Teachers Registration Council of Nigeria (TRCN)",
            "electrical" to "Nigerian Electricity Management Services Agency (NEMSA)",
            "driving" to "Federal Road Safety Corps (FRSC) / relevant state licensing authority",
            "legal" to "Legal Practitioners Disciplinary Committee / Supreme Court enrolment",
            "engineering" to "Council for the Regulation of Engineering in Nigeria (COREN)",
            "accounting" to "ICAN or ANAN, as applicable",
            "optometry" to "Optometrists and Dispensing Opticians Registration Board of Nigeria",
            "laboratory" to "Medical Laboratory Science Council of Nigeria",
            "physiotherapy" to "Medical Rehabilitation Therapists Board of Nigeria",
            "veterinary" to "Veterinary Council of Nigeria",
            "architecture" to "Architects Registration Council of Nigeria (ARCON)"
        ),
        "GHA" to mapOf(
            "medical" to "Medical and Dental Council Ghana",
            "nursing" to "Nursing and Midwifery Council Ghana",
            "pharmacy" to "Pharmacy Council Ghana",
            "teaching" to "National Teaching Council",
            "electrical" to "Energy Commission Ghana",
            "driving" to "Driver and Vehicle Licensing Authority (DVLA)",
            "legal" to "General Legal Council",
            "engineering" to "Engineering Council Ghana",
            "accounting" to "Institute of Chartered Accountants Ghana",
            "laboratory" to "Allied Health Professions Council Ghana",
            "physiotherapy" to "Allied Health Professions Council Ghana",
            "veterinary" to "Veterinary Council of Ghana",
            "architecture" to "Architects Registration Council Ghana"
        ),
        "KEN" to mapOf(
            "medical" to "Kenya Medical Practitioners and Dentists Council (KMPDC)",
            "nursing" to "Nursing Council of Kenya",
            "pharmacy" to "Pharmacy and Poisons Board",
            "teaching" to "Teachers Service Commission (TSC)",
            "electrical" to "Energy and Petroleum Regulatory Authority (EPRA), where applicable",
            "driving" to "National Transport and Safety Authority (NTSA)",
            "legal" to "Law Society of Kenya / Advocates Complaints Commission",
            "engineering" to "Engineers Board of Kenya",
            "accounting" to "Institute of Certified Public Accountants of Kenya",
            "laboratory" to "Kenya Medical Laboratory Technicians and Technologists Board",
            "veterinary" to "Kenya Veterinary Board",
            "architecture" to "Board of Registration of Architects and Quantity Surveyors"
        ),
        "ZAF" to mapOf(
            "medical" to "Health Professions Council of South Africa (HPCSA)",
            "nursing" to "South African Nursing Council (SANC)",
            "pharmacy" to "South African Pharmacy Council (SAPC)",
            "teaching" to "South African Council for Educators (SACE)",
            "electrical" to "Department of Employment and Labour / applicable electrical installation authority",
            "driving" to "Driving licence authority and relevant PrDP issuing authority",
            "legal" to "Legal Practice Council",
            "engineering" to "Engineering Council of South Africa (ECSA)",
            "accounting" to "South African Institute of Chartered Accountants (SAICA), where applicable",
            "optometry" to "Health Professions Council of South Africa (HPCSA)",
            "laboratory" to "Health Professions Council of South Africa (HPCSA)",
            "physiotherapy" to "Health Professions Council of South Africa (HPCSA)",
            "veterinary" to "South African Veterinary Council",
            "architecture" to "South African Council for the Architectural Profession (SACAP)"
        )
    )

    private val CREDENTIAL_GUIDANCE: Map<String, String> = mapOf(
        "NGA" to "Nigeria: Trade Test Certificate (Grade I, II or III), recognised technical-college or apprenticeship certificate, National Skills Qualification (NSQ) or relevant competence certificate.",
        "GHA" to "Ghana: NVTI Trade Test Certificate, CTVET National Proficiency or National Certificate, or another recognised trade/TVET qualification.",
        "KEN" to "Kenya: NITA Trade Test Certificate, recognised TVET/CBET qualification or artisan certificate relevant to your trade.",
        "UGA" to "Uganda: DIT Uganda Vocational Qualification (UVQF), recognised vocational/trade-test award or relevant technical certificate.",
        "TZA" to "Tanzania: VETA vocational award/National Vocational Award (NVA), trade assessment certificate or relevant technical qualification.",
        "RWA" to "Rwanda: RTB/TVET occupational qualification, recognised vocational competence certificate or relevant trade certificate.",
        "ZAF" to "South Africa: QCTO occupational qualification or trade certificate, recognised apprenticeship completion or relevant professional certificate.",
        "ZMB" to "Zambia: TEVETA-accredited craft, technician or vocational qualification, trade certificate or competence award.",
        "ZWE" to "Zimbabwe: HEXCO National Certificate, recognised apprenticeship/trade-test certificate or relevant technical qualification.",
        "BWA" to "Botswana: BQA-registered vocational qualification, recognised trade-test certificate or relevant technical award.",
        "NAM" to "Namibia: NTA-accredited vocational qualification, recognised trade-test certificate or relevant technical award.",
        "MWI" to "Malawi: TEVETA-recognised vocational qualification, trade-test certificate or relevant technical/competence certificate.",
        "GBR" to "United Kingdom: relevant NVQ/SVQ, apprenticeship certificate, recognised trade qualification or current industry registration/licence where applicable.",
        "IRL" to "Ireland: relevant QQI award, SOLAS/apprenticeship qualification, recognised trade certificate or industry registration where applicable.",
        "USA" to "United States: relevant state/provincial occupational licence where required, apprenticeship completion, recognised trade certificate or industry certification.",
        "CAN" to "Canada: provincial/territorial Certificate of Qualification, Red Seal endorsement where applicable, apprenticeship completion or relevant trade certification.",
        "AUS" to "Australia: relevant AQF Certificate III/IV, trade qualification, apprenticeship completion or state/territory licence where required.",
        "NZL" to "New Zealand: NZQA-recognised qualification, New Zealand Certificate in a relevant trade, apprenticeship completion or occupational registration where required.",
        "IND" to "India: NCVT/SCVT ITI certificate, NSQF-aligned skill qualification, apprenticeship certificate or relevant professional registration."
    )

    fun getCredentialGuidance(iso3: String): String =
        CREDENTIAL_GUIDANCE[iso3.uppercase()]
            ?: "Upload a recognised qualification or competence certificate issued by an accredited training provider, trade-testing body, professional association, employer apprenticeship programme or relevant authority in your country. If your trade has no formal certificate, provide the strongest available evidence of training and practical competence for manual review."

    private val FAMILY_RULES: Map<String, List<FamilyRuleDef>> = mapOf(
        "veterinary" to listOf(
            FamilyRuleDef("veterinary_qualification", "Veterinary qualification", "Upload your recognised veterinary medicine or veterinary science qualification."),
            FamilyRuleDef("professional_registration", "Veterinary registration", "Upload registration with the competent veterinary statutory body where required.", true)
        ),
        "optometry" to listOf(
            FamilyRuleDef("optometry_qualification", "Optometry qualification", "Upload your recognised optometry qualification."),
            FamilyRuleDef("professional_registration", "Optometry registration", "Upload current registration or licence where required.", true)
        ),
        "laboratory" to listOf(
            FamilyRuleDef("laboratory_qualification", "Medical laboratory qualification", "Upload your recognised medical laboratory science or laboratory technology qualification."),
            FamilyRuleDef("professional_registration", "Laboratory professional registration", "Upload registration with the competent statutory body where required.", true)
        ),
        "physiotherapy" to listOf(
            FamilyRuleDef("physiotherapy_qualification", "Physiotherapy qualification", "Upload your recognised physiotherapy qualification."),
            FamilyRuleDef("professional_registration", "Physiotherapy registration", "Upload current registration or licence where required.", true)
        ),
        "psychology" to listOf(
            FamilyRuleDef("psychology_qualification", "Psychology qualification", "Upload your psychology qualification relevant to the services you offer."),
            FamilyRuleDef("professional_registration", "Psychology registration / practice authority", "Upload statutory registration or practice authorisation where required for your psychology specialty.", true)
        ),
        "architecture" to listOf(
            FamilyRuleDef("architecture_qualification", "Architecture qualification", "Upload your recognised architecture degree or professional qualification."),
            FamilyRuleDef("professional_registration", "Architect registration", "Upload registration or practising authorisation where required to offer regulated architectural services.", true)
        ),
        "medical" to listOf(
            FamilyRuleDef("primary_qualification", "Primary professional qualification", "Upload your recognised medical, dental or relevant clinical degree/diploma."),
            FamilyRuleDef("professional_registration", "Professional registration", "Upload registration or licensing evidence from the competent health-profession regulator, if registration is required for your role.", true),
            FamilyRuleDef("practice_authority", "Current authority to practise", "Upload current practising licence, annual retention evidence or equivalent where your jurisdiction requires it.", true)
        ),
        "nursing" to listOf(
            FamilyRuleDef("primary_qualification", "Nursing / midwifery qualification", "Upload your recognised nursing or midwifery qualification."),
            FamilyRuleDef("professional_registration", "Nursing / midwifery registration", "Upload current registration or licence from the competent nursing regulator where required.", true),
            FamilyRuleDef("practice_authority", "Current practice licence", "Upload current practising evidence where your jurisdiction requires renewal.", true)
        ),
        "pharmacy" to listOf(
            FamilyRuleDef("primary_qualification", "Pharmacy qualification", "Upload your recognised pharmacy degree or diploma."),
            FamilyRuleDef("professional_registration", "Pharmacy registration", "Upload registration from the competent pharmacy regulator where required.", true),
            FamilyRuleDef("practice_authority", "Current practising authority", "Upload current licence or annual retention evidence where required.", true)
        ),
        "teaching" to listOf(
            FamilyRuleDef("teaching_qualification", "Teaching qualification", "Upload an accepted teaching qualification for the level you teach."),
            FamilyRuleDef("teacher_registration", "Teacher registration / licence", "Upload teacher registration or licence where required for your role and country.", true)
        ),
        "driving" to listOf(
            FamilyRuleDef("driving_licence", "Driving licence", "Upload a valid licence showing the vehicle class/category you are qualified to drive."),
            FamilyRuleDef("driver_training", "Driver training / competence", "Upload recognised driving-school, professional driver training, apprenticeship or practical competence evidence appropriate to your driver category."),
            FamilyRuleDef("professional_permit", "Professional driving permit", "Upload commercial passenger, goods, public service or other additional permit only if required for the selected driving activity in your country.", true)
        ),
        "electrical" to listOf(
            FamilyRuleDef("trade_qualification", "Electrical trade / technical qualification", "Upload a relevant electrical trade certificate, technical qualification, apprenticeship completion or recognised competency award."),
            FamilyRuleDef("installation_authority", "Electrical installation certification / licence", "Upload the applicable installer or contractor certification where your country regulates the work you perform.", true)
        ),
        "skilled_trade" to listOf(
            FamilyRuleDef("trade_qualification", "Trade qualification / competency evidence", "Upload a relevant trade-test certificate, vocational award, apprenticeship completion certificate or recognised occupational competency certificate."),
            FamilyRuleDef("work_evidence", "Practical work evidence", "Provide a portfolio, work samples or employer/client reference demonstrating your trade competence.", true)
        ),
        "engineering" to listOf(
            FamilyRuleDef("engineering_qualification", "Engineering qualification", "Upload your recognised engineering degree, diploma or technician qualification relevant to this specialisation."),
            FamilyRuleDef("professional_registration", "Professional engineering registration", "Upload registration or practising authorisation where your country requires it for the work you offer.", true)
        ),
        "legal" to listOf(
            FamilyRuleDef("law_qualification", "Legal qualification", "Upload the recognised law qualification appropriate to the legal role you selected."),
            FamilyRuleDef("professional_registration", "Professional admission / practising certificate", "Upload bar admission, practising certificate or other statutory authorisation where required.", true)
        ),
        "accounting" to listOf(
            FamilyRuleDef("accounting_qualification", "Accounting qualification", "Upload a relevant accounting, finance or bookkeeping qualification, or recognised competence award."),
            FamilyRuleDef("professional_membership", "Professional membership / practising authority", "Upload professional-body membership or practising authorisation if required for the services you advertise.", true)
        ),
        "creative" to listOf(
            FamilyRuleDef("portfolio", "Professional portfolio", "Upload a portfolio or examples of your own completed work."),
            FamilyRuleDef("training_evidence", "Relevant training / experience evidence", "Upload relevant course certificates, apprenticeship evidence or professional references if available.", true)
        ),
        "technology" to listOf(
            FamilyRuleDef("skills_portfolio", "Technical portfolio / work evidence", "Upload project samples, code portfolio, deployed work or client references relevant to your technical specialisation."),
            FamilyRuleDef("technical_certification", "Technical certification", "Upload relevant industry certification or formal technical qualification if you hold one.", true)
        ),
        "care" to listOf(
            FamilyRuleDef("care_training", "Care / support training", "Upload relevant caregiver, social-care, first-aid or safeguarding training appropriate to the services you offer."),
            FamilyRuleDef("registration", "Required care registration / clearance", "Upload statutory registration or role-specific clearance only where your country requires it for this activity.", true)
        ),
        "aviation" to listOf(
            FamilyRuleDef("aviation_licence", "Aviation / marine licence", "Upload the current licence and ratings issued for the aircraft, vessel or activity you operate."),
            FamilyRuleDef("technical_qualification", "Technical qualification / medical", "Upload required technical qualifications, endorsements and current medical evidence where the regulator requires them.", true)
        ),
        "general" to listOf(
            FamilyRuleDef("competence_evidence", "Qualification or competence evidence", "Upload a relevant certificate, vocational award, apprenticeship completion or employer training record."),
            FamilyRuleDef("work_portfolio", "Work portfolio / references", "Upload examples of completed work, client references or employer confirmation.", true)
        )
    )

    fun professionFamily(group: String, profession: String): String {
        val g = group.lowercase()
        val p = profession.lowercase()
        if (Regex("veterinarian|veterinary").containsMatchIn(p)) return "veterinary"
        if (p.contains("optometrist")) return "optometry"
        if (p.contains("medical laboratory")) return "laboratory"
        if (p.contains("physiotherapist")) return "physiotherapy"
        if (p.contains("psychologist")) return "psychology"
        if (p.contains("architect")) return "architecture"
        if (Regex("doctor|physician|surgeon|dentist|pharmacist|dietitian|nutritionist").containsMatchIn(p)) {
            return if (p.contains("pharmac")) "pharmacy" else "medical"
        }
        if (Regex("nurse|midwife").containsMatchIn(p)) return "nursing"
        if (Regex("driver|chauffeur|dispatch rider|delivery driver|truck driver").containsMatchIn(p)) return "driving"
        if (Regex("teacher|tutor|educator|instructor|lecturer|trainer").containsMatchIn(p) || g.contains("education")) return "teaching"
        if (Regex("electrician|electrical|power systems|meter installer|solar installer|inverter technician").containsMatchIn(p) || g.contains("electrical")) return "electrical"
        if (Regex("engineer|architect|quantity surveyor|land surveyor").containsMatchIn(p)) return "engineering"
        if (Regex("lawyer|legal|paralegal|notary").containsMatchIn(p)) return "legal"
        if (Regex("accountant|auditor|bookkeeper|investment adviser|financial analyst").containsMatchIn(p)) return "accounting"
        if (Regex("photograph|videograph|graphic designer|fashion designer|tailor|musician|singer|artist|illustrator|animator|content creator|writer|editor|makeup artist|hair stylist|barber").containsMatchIn(p)) return "creative"
        if (Regex("software|developer|cybersecurity|network|cloud engineer|data analyst|data scientist|database|it support|computer technician|qa tester|devops|ui/ux").containsMatchIn(p)) return "technology"
        if (Regex("caregiver|nanny|social worker|disability support|community health").containsMatchIn(p)) return "care"
        if (Regex("pilot|aviation|aircraft|marine|boat operator|diver").containsMatchIn(p)) return "aviation"
        if (group in setOf("Building & Masonry", "Plumbing & Water", "Carpentry & Furniture", "Welding & Metalwork", "Automotive & Transport", "Cooling & Refrigeration", "Manufacturing & Industry", "Agriculture & Livestock", "Artisan & Handicraft")) return "skilled_trade"
        if (g.contains("health")) return "care"
        return "general"
    }

    private fun authorityFor(countryIso3: String, family: String): String? {
        val authorities = COUNTRY_AUTHORITIES[countryIso3] ?: return null
        return authorities[family]
    }

    private val COLLECT_REFERENCE_IDS = setOf(
        "professional_registration", "practice_authority", "driving_licence",
        "teacher_registration", "professional_permit", "installation_authority",
        "aviation_licence", "professional_membership"
    )

    fun getRequirements(countryIso3: String, group: String, profession: String): List<DocumentRequirement> {
        val iso3 = countryIso3.uppercase()
        val countryName = CountriesCatalog.BY_ISO3[iso3]?.name ?: "your selected country"
        val family = professionFamily(group, profession)
        val authority = authorityFor(iso3, family)
        val definitions = FAMILY_RULES[family] ?: FAMILY_RULES.getValue("general")
        val authorityIdx = if (family == "driving") 2 else 1
        val regulated = group in REGULATED_GROUPS

        return definitions.mapIndexed { index, def ->
            val relevantAuthority = if (index == authorityIdx) authority else null
            val desc = if (authority != null && index == authorityIdx) {
                "${def.description} Issuing authority in $countryName: $authority."
            } else def.description

            DocumentRequirement(
                id = def.id,
                documentType = "professional_${def.id}",
                title = def.title,
                description = desc,
                required = !def.conditional || (def.conditional && authority != null && regulated),
                conditional = def.conditional,
                countryIso3 = iso3,
                countryName = countryName,
                professionFamily = family,
                authority = relevantAuthority,
                jurisdictionStatus = if (authority != null) "country_authority_configured" else "country_specific_review_required",
                jurisdictionNote = if (authority != null) {
                    "Requirements are assessed under $countryName rules. Where the occupation is not legally regulated, upload the relevant competence evidence instead of an unavailable statutory licence."
                } else {
                    "The exact regulator and local licence rules for this profession in $countryName still require official confirmation. Submit the primary qualification or practical competence evidence for manual Admin review."
                },
                evidenceRoute = if (family in setOf("creative", "technology", "general", "skilled_trade")) {
                    "qualification_or_practical_evidence"
                } else {
                    "formal_qualification_and_regulatory_evidence"
                },
                collectReference = def.id in COLLECT_REFERENCE_IDS
            )
        }
    }
}
