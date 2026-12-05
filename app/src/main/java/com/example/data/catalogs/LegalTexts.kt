package com.example.data.catalogs

data class LegalSection(
    val heading: String,
    val body: String
)

object LegalTexts {
    val howItWorksSteps = listOf(
        Triple("01", "Find a professional", "Search by trade, skill or location and compare professional profiles."),
        Triple("02", "Discuss your job", "Contact the professional, explain what you need and agree on the scope."),
        Triple("03", "Confirm the details", "Record the agreed work, cost and timeline before work begins."),
        Triple("04", "Get the work done", "Stay in touch and share feedback after the job is complete.")
    )

    val termsSections = listOf(
        LegalSection("Effective date: 8 November 2026", "These Terms and Conditions govern your use of Bidx ProLink, operated by BIDX PRIME TRADE ZONE LTD (\"Bidx\", \"we\", \"us\"). By registering or using the service, you agree to these terms."),
        LegalSection("1. The service", "Bidx ProLink helps customers discover independent professionals and helps professionals present their skills, experience and work. Unless a specific feature states otherwise, Bidx provides discovery and communication tools; it is not the employer, agent, contractor or guarantor of independent professionals and does not itself perform or supervise jobs."),
        LegalSection("2. Accounts", "Provide accurate and current information, use an email address you control, protect your password and notify us promptly of suspected unauthorised access. You must be at least 18 years old to register, create an account, access the platform, or register as a professional."),
        LegalSection("3. Professional registration and verification", "Professionals must provide truthful identity, location, business, skills, experience and qualification information. You may only submit photographs and documents you are authorised to use. A verification status indicates only the checks specifically completed by Bidx; it is not a guarantee of skill, licensing, safety, quality or future performance."),
        LegalSection("4. Customer and professional responsibilities", "Users are responsible for independently discussing and agreeing job scope, price, materials, timing, access, warranties and payment arrangements before work begins. Treat other users respectfully and comply with applicable laws."),
        LegalSection("5. Plans and payments", "The Professional Annual Plan is priced at US$5.00 for 12 months of professional profile visibility. Membership starts or extends only after successful payment verification. Payment functionality is made available only when a supported payment provider is configured."),
        LegalSection("6. Acceptable use", "You must not use Bidx ProLink for scams, spam, unlawful activity, misleading credentials, fake reviews, unauthorised scraping, malware, security attacks or infringement of another person's rights."),
        LegalSection("7. User content", "You retain ownership of content you submit. You grant Bidx a limited, non-exclusive licence to host, display and process it only as needed to operate, secure and improve the service."),
        LegalSection("8. Safety and independent agreements", "Check a professional's details and credentials, discuss the work and agree the terms before hiring. Report suspected fraud or unsafe behaviour to Support@bidxpro.online."),
        LegalSection("9. Suspension and termination", "We may restrict or suspend access where reasonably necessary to protect users or comply with law. You may stop using the service and request account deletion through Settings in the app."),
        LegalSection("10. Governing law", "These terms are governed by the laws of the Federal Republic of Nigeria, subject to mandatory rights and protections that apply to you.")
    )

    val privacySections = listOf(
        LegalSection("Effective date: 18 November 2026", "This Privacy Policy explains how BIDX PRIME TRADE ZONE LTD collects, uses, stores, protects and shares personal information in connection with Bidx ProLink."),
        LegalSection("1. Information we collect", "Account and registration information (email, identifiers, preferences); Personal and contact details (name, phone, WhatsApp, date of birth, country, address); Professional and business details (trade, skills, experience, portfolio); Identification and supporting documents submitted for manual verification; Communications, support messages and work request records."),
        LegalSection("2. Why we collect and use your information", "To create and administer your account; verify professional applications manually; maintain the approved professional directory; support direct work requests, conversations and itemized invoices; provide customer support; and prevent fraud or misuse."),
        LegalSection("3. Professional documentation and review", "Submitted work IDs and qualification certificates are used strictly for administrative review and are not published on public professional profiles. Access is restricted to authorised personnel."),
        LegalSection("4. Your privacy rights and choices", "You may request access, correction or deletion of your personal information. Use the Delete My Account option in Account & Security or email Support@bidxpro.online."),
        LegalSection("5. Children's privacy", "Bidx ProLink is intended for individuals who are at least 18 years old. People under 18 are not permitted to create an account or register as professionals."),
        LegalSection("6. Contact and applicable law", "Contact Bidx Prime Trade Zone Ltd at Support@bidxpro.online or Info@bidxpro.online. Handled in accordance with applicable data-protection laws including the Nigeria Data Protection Act 2023 where applicable.")
    )

    val platformPolicySections = listOf(
        LegalSection("Effective date: 18 November 2026", "This ProLink Platform Policy explains the standards that apply to everyone using Bidx ProLink, operated by BIDX PRIME TRADE ZONE LTD. It applies alongside the Terms and Conditions and Privacy Policy."),
        LegalSection("1. Eligibility & single country", "You must be at least 18 years old. Applicants select their home country at account setup; the registered country remains locked to your account unless approved via Support."),
        LegalSection("2. Documents and manual review", "Applicants submit clear, genuine working IDs and relevant trade/qualification documents. Bidx reviews submitted documents manually. Approval confirms only platform review and is not a government endorsement or statutory licence."),
        LegalSection("3. Conduct and hiring", "Customers and professionals agree scope, price, schedule, warranty and payment arrangements directly before work begins. Report suspected policy violations to Support@bidxpro.online.")
    )
}
