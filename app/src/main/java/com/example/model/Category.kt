package com.example.model

data class Category(
    val id: String,
    val icon: String,
    val unit: String,
    val bn: String,
    val en: String,
    val hi: String
) {
    fun getLocalizedName(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> bn
        AppLanguage.EN -> en
        AppLanguage.HI -> hi
    }
}

val ALL_CATEGORIES = listOf(
    Category("walk", "🚶", "h", "হাঁটার সময়", "Walking", "चलना"),
    Category("run", "🏃", "h", "দৌড়ানোর সময়", "Running", "दौड़ना"),
    Category("sit", "🪑", "h", "বসে থাকার সময়", "Sitting", "बैठना"),
    Category("sleep", "😴", "h", "ঘুমের সময়", "Sleeping", "सोना"),
    Category("awake", "⏰", "h", "জাগ্রত থাকার সময়", "Awake Time", "जागना"),
    Category("food", "🍽️", "item", "খাবার গ্রহণ", "Food Intake", "भोजन"),
    Category("sports", "⚽", "h", "খেলাধুলা", "Sports", "खेलकूद"),
    Category("fun", "🎭", "h", "বিনোদন", "Entertainment", "मनोरंजन"),
    Category("friends", "👥", "friend", "বন্ধুদের লিস্ট", "Friends List", "मित्र सूची"),
    Category("notifyLoc", "📍", "alert", "নোটিফিকেশন ও লোকেশন", "Notify & Location", "सूचना व लोकेशन")
)
