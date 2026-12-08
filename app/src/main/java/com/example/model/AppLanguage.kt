package com.example.model

enum class AppLanguage(val code: String, val displayName: String) {
    BN("bn", "বাংলা"),
    EN("en", "English"),
    HI("hi", "हिन्दी");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.find { it.code.equals(code, ignoreCase = true) } ?: BN
    }
}

enum class ThemeMode(val code: String, val displayName: String) {
    DARK("dark", "Dark"),
    AUTO("auto", "Auto"),
    LIGHT("light", "Light");

    companion object {
        fun fromCode(code: String): ThemeMode =
            entries.find { it.code.equals(code, ignoreCase = true) } ?: DARK
    }
}

enum class ReportPeriod(val code: String) {
    DAILY("daily"),
    WEEKLY("weekly"),
    MONTHLY("monthly"),
    YEARLY("yearly");

    fun getDurationMillis(): Long = when (this) {
        DAILY -> 24L * 60 * 60 * 1000
        WEEKLY -> 7L * 24 * 60 * 60 * 1000
        MONTHLY -> 30L * 24 * 60 * 60 * 1000
        YEARLY -> 365L * 24 * 60 * 60 * 1000
    }

    fun getLocalizedLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> when (this) {
            DAILY -> "দৈনিক"
            WEEKLY -> "সাপ্তাহিক"
            MONTHLY -> "মাসিক"
            YEARLY -> "বছরের"
        }
        AppLanguage.EN -> when (this) {
            DAILY -> "Daily"
            WEEKLY -> "Weekly"
            MONTHLY -> "Monthly"
            YEARLY -> "Yearly"
        }
        AppLanguage.HI -> when (this) {
            DAILY -> "दैनिक"
            WEEKLY -> "साप्ताहिक"
            MONTHLY -> "मासिक"
            YEARLY -> "वार्षिक"
        }
    }
}

object AppStrings {
    fun allDash(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "সব ড্যাশবোর্ড (আলাদা আলাদা ড্যাশবোর্ড)"
        AppLanguage.EN -> "All Individual Dashboards"
        AppLanguage.HI -> "सभी अलग-अलग डैशबोर्ड"
    }

    fun reportsTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "দৈনিক, সাপ্তাহিক, মাসিক ও বছরের রিপোর্ট"
        AppLanguage.EN -> "Daily, Weekly, Monthly & Yearly Reports"
        AppLanguage.HI -> "दैनिक, साप्ताहिक, मासिक और वार्षिक रिपोर्ट"
    }

    fun mapTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "🗺️ পুরো রিপোর্ট ম্যাপ আকারে (Activity & Location Flow)"
        AppLanguage.EN -> "🗺️ Full Report Visual Map (Activity & Location Flow)"
        AppLanguage.HI -> "🗺️ पूरा रिपोर्ट मैप रूप में (Activity & Location Flow)"
    }

    fun labelPlaceholder(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "নাম / খাবারের তালিকা / বন্ধু / বিবরণ"
        AppLanguage.EN -> "Item / Meal / Friend / Note"
        AppLanguage.HI -> "विवरण / भोजन / मित्र / नोट"
    }

    fun valuePlaceholder(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "সময় (ঘণ্টা) বা পরিমাণ"
        AppLanguage.EN -> "Hours or Amount"
        AppLanguage.HI -> "घंटे या मात्रा"
    }

    fun locationPlaceholder(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "লোকেশন (ঐচ্ছিক)"
        AppLanguage.EN -> "Location (optional)"
        AppLanguage.HI -> "स्थान (वैकल्पिक)"
    }

    fun addBtn(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "➕ যুক্ত করুন"
        AppLanguage.EN -> "➕ Add Entry"
        AppLanguage.HI -> "➕ जोड़ें"
    }

    fun total(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "মোট"
        AppLanguage.EN -> "Total"
        AppLanguage.HI -> "कुल"
    }

    fun records(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "রেকর্ড"
        AppLanguage.EN -> "records"
        AppLanguage.HI -> "रिकॉर्ड"
    }

    fun developerWatermark(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "ডেভেলপ বাই imran KABIR"
        AppLanguage.EN -> "Developed by Imran Kabir"
        AppLanguage.HI -> "इमरान कबीर द्वारा विकसित"
    }

    fun noEntriesYet(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "কোনো এন্ট্রি পাওয়া যায়নি। নতুন তথ্য যুক্ত করুন।"
        AppLanguage.EN -> "No entries yet. Add some activity data above."
        AppLanguage.HI -> "अभी कोई प्रविष्टि नहीं है। ऊपर गतिविधि जोड़ें।"
    }

    fun mapHint(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "ম্যাপ দেখার জন্য কয়েকটি এন্ট্রি যুক্ত করুন"
        AppLanguage.EN -> "Add entries to see interactive activity visual flow map"
        AppLanguage.HI -> "मैप देखने के लिए कुछ प्रविष्टियाँ जोड़ें"
    }

    fun shareApp(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "শেয়ার অ্যাপ"
        AppLanguage.EN -> "Share App"
        AppLanguage.HI -> "शेयर ऐप"
    }

    fun shareAppDialogTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "অ্যাপ শেয়ার করুন (QR Code)"
        AppLanguage.EN -> "Share ASIF RANA App"
        AppLanguage.HI -> "ऐप शेयर करें (QR Code)"
    }

    fun shareAppSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "আপনার ফোনের ক্যামেরা বা QR স্ক্যানার দিয়ে স্ক্যান করে দ্রুত অ্যাপটি ওপেন ও ইনস্টল করুন।"
        AppLanguage.EN -> "Scan this QR code with your mobile device to open the app URL for quick access and installation."
        AppLanguage.HI -> "अपने मोबाइल डिवाइस से यह QR कोड स्कैन करके तुरंत ऐप URL खोलें और इंस्टॉल करें।"
    }

    fun copyLink(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "লিংক কপি"
        AppLanguage.EN -> "Copy Link"
        AppLanguage.HI -> "लिंक कॉपी"
    }

    fun linkCopied(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "অ্যাপ লিংক কপি করা হয়েছে!"
        AppLanguage.EN -> "App link copied to clipboard!"
        AppLanguage.HI -> "ऐप लिंक कॉपी हो गया!"
    }

    fun shareLink(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "শেয়ার লিংক"
        AppLanguage.EN -> "Share Link"
        AppLanguage.HI -> "लिंक शेयर"
    }

    fun close(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "বন্ধ করুন"
        AppLanguage.EN -> "Close"
        AppLanguage.HI -> "बंद करें"
    }

    fun howToInstallTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "📲 হোম স্ক্রিনে ইনস্টল (এক ক্লিকে ব্যবহার)"
        AppLanguage.EN -> "📲 How to Install (One-Tap Home Screen Access)"
        AppLanguage.HI -> "📲 होम स्क्रीन पर इंस्टॉल (एक टैप एक्सेस)"
    }

    fun howToInstallSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "APK ছাড়াই সরাসরি ফোনের হোম স্ক্রিনে অ্যাপের মতো ইনস্টল করে এক ট্যাপেই ব্যবহার করুন:"
        AppLanguage.EN -> "Add the app URL directly to your Android home screen (PWA) for instant one-tap access just like an APK:"
        AppLanguage.HI -> "बिना APK के सीधे अपने Android होम स्क्रीन पर जोड़ें और ऐप की तरह एक टैप में चलाएं:"
    }

    fun installStep1Title(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "১. Chrome ব্রাউজারে লিংক খুলুন"
        AppLanguage.EN -> "1. Open App Link in Chrome"
        AppLanguage.HI -> "1. Chrome ब्राउज़र में लिंक खोलें"
    }

    fun installStep1Desc(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "নিচের 'Open in Browser' বাটনে ট্যাপ করুন অথবা QR কোড স্ক্যান করে ফোনের Chrome-এ খুলুন।"
        AppLanguage.EN -> "Tap 'Open in Browser' below or scan the QR code to launch the app page in Android Chrome."
        AppLanguage.HI -> "नीचे 'Open in Browser' पर टैप करें या Android Chrome में खोलने के लिए QR कोड स्कैन करें।"
    }

    fun installStep2Title(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "২. ব্রাউজারের মেনু (⋮) খুলুন"
        AppLanguage.EN -> "2. Tap the Menu (⋮) Icon"
        AppLanguage.HI -> "2. मेनू (⋮) आइकन पर टैप करें"
    }

    fun installStep2Desc(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "Chrome-এর একদম উপরে ডানদিকে থাকা ৩টি ডট (⋮) মেনু বাটনে ট্যাপ করুন।"
        AppLanguage.EN -> "Tap the three-dot menu (⋮) in the top-right corner of Chrome."
        AppLanguage.HI -> "Chrome के ऊपर दाईं ओर तीन डॉट (⋮) वाले मेनू पर टैप करें।"
    }

    fun installStep3Title(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "৩. 'Add to Home screen' সিলেক্ট করুন"
        AppLanguage.EN -> "3. Select 'Add to Home screen'"
        AppLanguage.HI -> "3. 'Add to Home screen' चुनें"
    }

    fun installStep3Desc(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "মেনু থেকে 'Add to Home screen' অথবা 'Install app' অপশনটি বেছে নিন।"
        AppLanguage.EN -> "Choose 'Add to Home screen' or 'Install app' from the browser menu."
        AppLanguage.HI -> "मेनू से 'Add to Home screen' या 'Install app' विकल्प चुनें।"
    }

    fun installStep4Title(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "৪. 'Install / Add' কনফার্ম করুন"
        AppLanguage.EN -> "4. Tap 'Install' or 'Add'"
        AppLanguage.HI -> "4. 'Install' या 'Add' पर टैप करें"
    }

    fun installStep4Desc(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "হোম স্ক্রিনে ASIF RANA আইকন যুক্ত হয়ে যাবে—এরপর যেকোনো সময় এক ক্লিকেই ওপেন করতে পারবেন!"
        AppLanguage.EN -> "Confirm to place the ASIF RANA icon on your home screen for direct one-tap launch anytime."
        AppLanguage.HI -> "पुष्टि करते ही ASIF RANA आइकन होम स्क्रीन पर आ जाएगा—कभी भी एक टैप से खोलें!"
    }

    fun openInBrowser(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "ব্রাউজারে খুলুন"
        AppLanguage.EN -> "Open in Browser"
        AppLanguage.HI -> "ब्राउज़र में खोलें"
    }

    fun spotRoadMapTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "🗺️ প্রতিটি স্পটের রোড ম্যাপ (Spot Road Maps)"
        AppLanguage.EN -> "🗺️ Individual Spot Road Maps"
        AppLanguage.HI -> "🗺️ प्रत्येक स्थान का रोड मैप"
    }

    fun spotRoadMapSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "প্রতিটি লোকেশনের জন্য আলাদা বিস্তারিত রোড ম্যাপ, চেকপয়েন্ট ও লাইভ রুট:"
        AppLanguage.EN -> "Dedicated road map, waypoints & live route tracking for each spot:"
        AppLanguage.HI -> "प्रत्येक स्थान के लिए अलग रोड मैप, वेपॉइंट्स और लाइव रूट:"
    }

    fun spotSelectPrompt(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "স্পট নির্বাচন করুন"
        AppLanguage.EN -> "Select Spot"
        AppLanguage.HI -> "स्थान चुनें"
    }

    fun openInGoogleMaps(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "গুগল ম্যাপে রোড রুট"
        AppLanguage.EN -> "Open in Google Maps"
        AppLanguage.HI -> "गूगल मैप्स में रोड रूट"
    }

    fun totalTimeAtSpot(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "স্পটে কাটানো সময়"
        AppLanguage.EN -> "Time at Spot"
        AppLanguage.HI -> "स्थान पर समय"
    }

    fun spotWaypoints(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "চেকপয়েন্ট ও কার্যক্রম"
        AppLanguage.EN -> "Waypoints & Activities"
        AppLanguage.HI -> "वेपॉइंट्स व गतिविधियां"
    }

    fun liveRouteStatus(lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> "রোড রুট সক্রিয়"
        AppLanguage.EN -> "Road Route Active"
        AppLanguage.HI -> "रोड रूट सक्रिय"
    }
}
