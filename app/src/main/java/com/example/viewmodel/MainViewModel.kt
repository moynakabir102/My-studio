package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.location.Location
import android.location.LocationManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityEntry
import com.example.data.ActivityRepository
import com.example.data.AppDatabase
import com.example.model.ALL_CATEGORIES
import com.example.model.AppLanguage
import com.example.model.ReportPeriod
import com.example.model.ThemeMode
import com.example.util.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ActivityRepository
    private val prefs = application.getSharedPreferences("asif_rana_prefs", Context.MODE_PRIVATE)

    val allEntries: StateFlow<List<ActivityEntry>>

    private val _selectedCategory = MutableStateFlow("walk")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _currentPeriod = MutableStateFlow(ReportPeriod.DAILY)
    val currentPeriod: StateFlow<ReportPeriod> = _currentPeriod.asStateFlow()

    private val _currentLanguage = MutableStateFlow(
        AppLanguage.fromCode(prefs.getString("pref_lang", "bn") ?: "bn")
    )
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _currentTheme = MutableStateFlow(
        ThemeMode.fromCode(prefs.getString("pref_theme", "dark") ?: "dark")
    )
    val currentTheme: StateFlow<ThemeMode> = _currentTheme.asStateFlow()

    private val _currentLocationCoords = MutableStateFlow(
        prefs.getString("pref_last_loc", "") ?: ""
    )
    val currentLocationCoords: StateFlow<String> = _currentLocationCoords.asStateFlow()

    private val _snackBarMessage = MutableStateFlow<String?>(null)
    val snackBarMessage: StateFlow<String?> = _snackBarMessage.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ActivityRepository(database.activityDao())
        allEntries = repository.allEntries.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed initial sample data if completely empty
        viewModelScope.launch {
            allEntries.collect { entries ->
                if (entries.isEmpty()) {
                    seedDefaultData()
                }
            }
        }
    }

    private suspend fun seedDefaultData() {
        val now = System.currentTimeMillis()
        val samples = listOf(
            ActivityEntry(categoryId = "walk", label = "সকালের হাঁটা (Morning Walk)", value = 1.2, location = "City Park", timestamp = now - 3600000L),
            ActivityEntry(categoryId = "run", label = "জোগিং (Jogging)", value = 0.5, location = "Stadium Track", timestamp = now - 7200000L),
            ActivityEntry(categoryId = "food", label = "সকালের নাস্তা (Healthy Breakfast)", value = 1.0, location = "Home", timestamp = now - 10800000L),
            ActivityEntry(categoryId = "sit", label = "কম্পিউটার কাজ (Office Work)", value = 3.5, location = "Office", timestamp = now - 18000000L),
            ActivityEntry(categoryId = "sleep", label = "রাতের বিশ্রাম (Night Sleep)", value = 7.0, location = "Bedroom", timestamp = now - 86400000L),
            ActivityEntry(categoryId = "sports", label = "ফুটবল প্র্যাকটিস (Football)", value = 1.5, location = "Sports Ground", timestamp = now - 95000000L),
            ActivityEntry(categoryId = "friends", label = "ইমরান কবির ও বন্ধুরা (Imran Kabir & friends)", value = 3.0, location = "Cafe Corner", timestamp = now - 120000000L)
        )
        repository.insertAll(samples)
    }

    fun selectCategory(catId: String) {
        _selectedCategory.value = catId
    }

    fun setPeriod(period: ReportPeriod) {
        _currentPeriod.value = period
    }

    fun setLanguage(lang: AppLanguage) {
        _currentLanguage.value = lang
        prefs.edit().putString("pref_lang", lang.code).apply()
    }

    fun setTheme(theme: ThemeMode) {
        _currentTheme.value = theme
        prefs.edit().putString("pref_theme", theme.code).apply()
    }

    fun clearSnackBarMessage() {
        _snackBarMessage.value = null
    }

    fun addEntry(label: String, valueStr: String, locationInput: String) {
        val cleanLabel = label.trim()
        val numVal = valueStr.trim().toDoubleOrNull() ?: 1.0
        val finalLoc = locationInput.trim().ifEmpty { _currentLocationCoords.value }

        if (cleanLabel.isEmpty() && valueStr.trim().isEmpty()) {
            _snackBarMessage.value = "দয়া করে বিবরণ বা মান লিখুন"
            return
        }

        viewModelScope.launch {
            val entry = ActivityEntry(
                categoryId = _selectedCategory.value,
                label = cleanLabel.ifEmpty { ALL_CATEGORIES.find { it.id == _selectedCategory.value }?.bn ?: "কার্যক্রম" },
                value = numVal,
                location = finalLoc,
                timestamp = System.currentTimeMillis()
            )
            repository.insert(entry)
            _snackBarMessage.value = "যুক্ত করা হয়েছে!"
        }
    }

    fun deleteEntry(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
            _snackBarMessage.value = "মুছে ফেলা হয়েছে"
        }
    }

    fun fetchAndNotifyCurrentLocation() {
        val context = getApplication<Application>()
        try {
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            var bestLoc: Location? = null
            if (locationManager != null) {
                val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
                for (p in providers) {
                    try {
                        val loc = locationManager.getLastKnownLocation(p)
                        if (loc != null && (bestLoc == null || loc.accuracy < bestLoc!!.accuracy)) {
                            bestLoc = loc
                        }
                    } catch (_: SecurityException) {}
                }
            }

            val coords = if (bestLoc != null) {
                String.format("%.4f, %.4f", bestLoc.latitude, bestLoc.longitude)
            } else {
                "23.8103, 90.4125" // Dhaka Default if no GPS fix
            }

            _currentLocationCoords.value = coords
            prefs.edit().putString("pref_last_loc", coords).apply()

            NotificationHelper.showNotification(
                context,
                "ASIF RANA",
                "📍 বর্তমান লোকেশন: $coords"
            )
            _snackBarMessage.value = "লোকেশন আপডেট: $coords"
        } catch (e: Exception) {
            _snackBarMessage.value = "লোকেশন পাওয়া যায়নি: ${e.message}"
        }
    }

    fun exportToJson(): String {
        val entriesList = allEntries.value
        val root = JSONObject()
        root.put("app", "ASIF RANA")
        root.put("version", 1)
        root.put("lang", _currentLanguage.value.code)
        root.put("theme", _currentTheme.value.code)
        root.put("lastLocation", _currentLocationCoords.value)

        val jsonArray = JSONArray()
        for (item in entriesList) {
            val obj = JSONObject()
            obj.put("id", item.id.toString())
            obj.put("cat", item.categoryId)
            obj.put("label", item.label)
            obj.put("val", item.value)
            obj.put("loc", item.location)
            obj.put("ts", item.timestamp)
            jsonArray.put(obj)
        }
        root.put("entries", jsonArray)
        return root.toString(2)
    }

    fun importFromJson(jsonStr: String): Boolean {
        return try {
            val root = JSONObject(jsonStr)
            val jsonArray = if (root.has("entries")) {
                root.getJSONArray("entries")
            } else {
                JSONArray(jsonStr)
            }

            val newEntries = mutableListOf<ActivityEntry>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val cat = obj.optString("cat", obj.optString("categoryId", "walk"))
                val label = obj.optString("label", "")
                val value = obj.optDouble("val", obj.optDouble("value", 1.0))
                val loc = obj.optString("loc", obj.optString("location", ""))
                val ts = obj.optLong("ts", obj.optLong("timestamp", System.currentTimeMillis()))

                newEntries.add(
                    ActivityEntry(
                        categoryId = cat,
                        label = label,
                        value = value,
                        location = loc,
                        timestamp = ts
                    )
                )
            }

            if (root.has("lang")) {
                setLanguage(AppLanguage.fromCode(root.getString("lang")))
            }
            if (root.has("theme")) {
                setTheme(ThemeMode.fromCode(root.getString("theme")))
            }

            viewModelScope.launch {
                repository.insertAll(newEntries)
                _snackBarMessage.value = "সফলভাবে ${newEntries.size} টি এন্ট্রি রিস্টোর করা হয়েছে!"
            }
            true
        } catch (e: Exception) {
            _snackBarMessage.value = "ব্যাকআপ ফাইলটি সঠিক নয়: ${e.localizedMessage}"
            false
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            repository.clearAll()
            _snackBarMessage.value = "সমস্ত ডেটা মুছে ফেলা হয়েছে"
        }
    }
}
