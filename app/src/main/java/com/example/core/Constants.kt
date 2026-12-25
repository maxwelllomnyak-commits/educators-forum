package com.example.core

data class OfficialSourceLink(
    val title: String,
    val institution: String,
    val level: String,
    val description: String,
    val url: String,
    val availability: String = "Official External Portal"
)

data class LegalSection(
    val title: String,
    val content: String
)

object EducatorsConstants {
    const val STANDARD_PRICE_KES = 5
    const val BOOTSTRAPPED_ADMIN_EMAIL = "maxwelllomnyak@gmail.com"
    const val FOUNDER_NAME = "LERTE MAXWELL"

    val EDUCATION_LEVELS = listOf(
        "Pre-primary",
        "Primary",
        "Junior School",
        "Senior School",
        "SNE & Adapted"
    )

    val GRADES_BY_LEVEL: Map<String, List<String>> = mapOf(
        "Pre-primary" to listOf("PP1", "PP2"),
        "Primary" to listOf("Grade 1", "Grade 2", "Grade 3", "Grade 4", "Grade 5", "Grade 6"),
        "Junior School" to listOf("Grade 7", "Grade 8", "Grade 9"),
        "Senior School" to listOf("Grade 10", "Grade 11", "Grade 12"),
        "SNE & Adapted" to listOf("Foundation", "Intermediate", "Pre-Vocational", "Adapted Grades")
    )

    val ALL_GRADES: List<String> = GRADES_BY_LEVEL.values.flatten()

    val QUICK_ACCESS_CATEGORIES = listOf(
        "School timetables",
        "Schemes of work",
        "Lesson plans",
        "End-term examinations",
        "Marking schemes",
        "Assessment rubrics",
        "Worksheets",
        "TPAD professional documents",
        "Teacher personal timetables",
        "ICT integration resources"
    )

    val RESOURCE_CATEGORIES = listOf(
        "School timetables",
        "Teacher personal timetables",
        "Class timetables",
        "Schemes of work",
        "Lesson plans",
        "Lesson notes",
        "Records of work",
        "End-term examinations",
        "Midterm examinations",
        "Continuous assessment tasks",
        "Revision papers",
        "Marking schemes",
        "Assessment rubrics",
        "Learner progress records",
        "Report card templates",
        "TPAD professional documents",
        "Attendance registers",
        "Class registers",
        "Lesson observation tools",
        "Individualised Education Programme templates",
        "Guidance and counselling records",
        "Co-curricular records",
        "Teaching and learning aids",
        "Worksheets",
        "Flashcards",
        "PowerPoint presentations",
        "ICT integration resources",
        "School administration documents",
        "Teacher professional development materials",
        "Special Needs Education resources"
    )

    val LEARNING_AREAS = listOf(
        "Mathematics",
        "English",
        "Kiswahili",
        "Integrated Science",
        "Science and Technology",
        "Social Studies",
        "Agriculture and Nutrition",
        "Creative Arts and Sports",
        "Pre-Technical Studies",
        "CRE",
        "IRE",
        "HRE",
        "Environmental Activities",
        "Mathematical Activities",
        "Language Activities",
        "Hygiene and Nutrition",
        "Business Studies",
        "Computer Science",
        "Life Skills Education",
        "General Administration"
    )

    val TERMS = listOf("Term 1", "Term 2", "Term 3", "Annual")
    val FILE_TYPES = listOf("PDF", "DOC", "DOCX", "XLS", "XLSX", "PPT", "PPTX", "JPEG", "PNG", "ZIP")

    val COMMUNITY_CATEGORIES = listOf(
        "Discussions",
        "Educational News",
        "Professional Articles",
        "Teaching Ideas",
        "Webinars",
        "Educator Achievements",
        "ICT & AI in Education",
        "Resource Sharing"
    )

    val AI_TOOLS = listOf(
        "Scheme of Work",
        "Lesson Plan",
        "Lesson Notes",
        "Assessment Questions",
        "Marking Scheme",
        "Worksheet",
        "Classroom Activities",
        "Revision Material",
        "Assessment Rubric",
        "Differentiated Learning"
    )

    // Real official external Kenyan curriculum and TSC portals (direct links only; never invented documents)
    val OFFICIAL_SOURCES = listOf(
        OfficialSourceLink(
            title = "KICD Official Portal",
            institution = "Kenya Institute of Curriculum Development",
            level = "All Levels",
            description = "Official national curriculum development updates, circulars, and notices.",
            url = "https://kicd.ac.ke/"
        ),
        OfficialSourceLink(
            title = "CBC / CBE Curriculum Designs",
            institution = "KICD",
            level = "PP1 – Grade 12",
            description = "Official curriculum designs published directly by KICD.",
            url = "https://kicd.ac.ke/cbc-materials/curriculum-designs/"
        ),
        OfficialSourceLink(
            title = "Approved Course Materials",
            institution = "KICD",
            level = "All Levels",
            description = "Official list of KICD-evaluated and approved course books and materials.",
            url = "https://kicd.ac.ke/cbc-materials/approved-cbc-course-materials/"
        ),
        OfficialSourceLink(
            title = "Kenya Education Cloud",
            institution = "KICD / KEC",
            level = "Pre-primary to Senior",
            description = "Official digital learning portal hosting interactive content and radio broadcasts.",
            url = "https://kec.ac.ke/"
        ),
        OfficialSourceLink(
            title = "KICD Digital Content LMS",
            institution = "KICD",
            level = "All Levels",
            description = "Official learning management system for digital curriculum content.",
            url = "https://lms.kec.ac.ke/"
        ),
        OfficialSourceLink(
            title = "Teachers Service Commission",
            institution = "TSC Kenya",
            level = "Professional",
            description = "Official TSC portal for teacher registration, circulars, and career guidelines.",
            url = "https://www.tsc.go.ke/"
        ),
        OfficialSourceLink(
            title = "TSC T-Learn Portal",
            institution = "TSC Kenya",
            level = "Teacher PD",
            description = "Official teacher professional development and digital courses platform.",
            url = "https://tlearn.tsc.go.ke/"
        ),
        OfficialSourceLink(
            title = "TSC TPAD Portal",
            institution = "TSC Kenya",
            level = "Appraisal",
            description = "Official Teacher Performance Appraisal and Development (TPAD2) portal.",
            url = "https://tpad2.tsc.go.ke/"
        )
    )

    val LEGAL_SECTIONS = listOf(
        LegalSection(
            title = "Independent Platform Disclaimer",
            content = "Educators Forum is an independent digital resource marketplace designed and developed by LERTE MAXWELL in Kenya. It is not affiliated with, sponsored by, or endorsed by the Kenya Institute of Curriculum Development (KICD) or the Teachers Service Commission (TSC). Official KICD/TSC materials are linked directly to their respective official websites."
        ),
        LegalSection(
            title = "Payment & M-Pesa Terms (KSh 5 Standard)",
            content = "Paid individual documents are priced at KES 5.00 by default unless otherwise set by an administrator. Free and promotional resources are clearly labelled. Documents are NEVER unlocked solely on client-entered confirmation codes or device reports: automated STK Push payments require verified Daraja server callbacks, and manual M-Pesa QR submissions remain PENDING_VERIFICATION until confirmed by an authorised administrator."
        ),
        LegalSection(
            title = "Refund & Dispute Policy",
            content = "If you accidentally pay twice for the same document version or a payment is debited without unlocking access, submit a dispute with your M-Pesa transaction code and order reference from your Orders history so an administrator can verify and refund or unlock your purchase."
        ),
        LegalSection(
            title = "Copyright & Document Licensing",
            content = "Educators Forum respects intellectual property. Only authorised original or properly licensed teaching resources are hosted. Protected official publications are linked directly to their official source websites without bypassing logins or copyright restrictions."
        ),
        LegalSection(
            title = "Privacy & Kenya Data Protection Act Compliance",
            content = "User accounts authenticate via Google Sign-In. Profile details, saved resources, orders, and AI drafts are isolated per user using strict Firestore security rules. Never upload or share learners' personal identifiable information in community posts or AI Teacher Assistant prompts."
        ),
        LegalSection(
            title = "AI Teacher Assistant Notice",
            content = "All outputs generated by the AI Teacher Assistant are AI-assisted drafts powered by Gemini via Firebase AI Logic. Teachers must review, edit, and verify curriculum alignment, factual accuracy, and age appropriateness before classroom use."
        ),
        LegalSection(
            title = "Terms of Service",
            content = "By using Educators Forum, educators agree to use downloaded resources responsibly for legitimate educational purposes, refrain from unauthorised redistribution of paid resources, and uphold respectful, professional conduct in community discussions."
        )
    )
}
