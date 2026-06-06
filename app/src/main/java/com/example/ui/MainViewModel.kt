package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val preferencesManager = PreferencesManager(context)
    private val firebaseRepository = FirebaseRepository(context)

    // Authentication States
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    private val _isLoggingIn = MutableStateFlow(false)
    val isLoggingIn: StateFlow<Boolean> = _isLoggingIn

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError

    // Configurations state
    val themeAccent: StateFlow<String> = preferencesManager.selectedTheme.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Neon"
    )

    val playerMode: StateFlow<String> = preferencesManager.playerMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Smart"
    )

    val defaultLiveFormat: StateFlow<String> = preferencesManager.defaultLiveFormat.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "ts"
    )

    val defaultVodFormat: StateFlow<String> = preferencesManager.defaultVodFormat.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "mkv"
    )

    val appLanguage: StateFlow<String> = preferencesManager.appLanguage.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "ar"
    )

    val gridColumns: StateFlow<Int> = preferencesManager.gridColumns.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 3
    )

    val isLandscapeMode: StateFlow<Boolean> = preferencesManager.isLandscapeMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val vodPlaybackSpeed: StateFlow<Float> = preferencesManager.vodPlaybackSpeed.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 1.0f
    )

    val vodAspectRatio: StateFlow<String> = preferencesManager.vodAspectRatio.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Fit"
    )

    val vodRepeatMode: StateFlow<Boolean> = preferencesManager.vodRepeatMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val vodVolumeBoost: StateFlow<String> = preferencesManager.vodVolumeBoost.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Standard"
    )

    fun setVodPlaybackSpeed(speed: Float) {
        viewModelScope.launch {
            preferencesManager.saveVodPlaybackSpeed(speed)
        }
    }

    fun setVodAspectRatio(ratio: String) {
        viewModelScope.launch {
            preferencesManager.saveVodAspectRatio(ratio)
        }
    }

    fun setVodRepeatMode(repeat: Boolean) {
        viewModelScope.launch {
            preferencesManager.saveVodRepeatMode(repeat)
        }
    }

    fun setVodVolumeBoost(boostMode: String) {
        viewModelScope.launch {
            preferencesManager.saveVodVolumeBoost(boostMode)
        }
    }

    // active playlist details
    private var xtreamService: XtreamService? = null
    var activeHostState = ""
        private set
    var activeUsernameState = ""
        private set
    var activePasswordState = ""
        private set

    // Current Navigation states
    private val _activeTab = MutableStateFlow("live") // live, movies, series, favorites, settings
    val activeTab: StateFlow<String> = _activeTab

    // Video Player state
    private val _selectedStreamUrl = MutableStateFlow<String?>(null)
    val selectedStreamUrl: StateFlow<String?> = _selectedStreamUrl

    private val _selectedStreamName = MutableStateFlow<String?>(null)
    val selectedStreamName: StateFlow<String?> = _selectedStreamName

    private val _selectedStreamLogoUrl = MutableStateFlow<String?>(null)
    val selectedStreamLogoUrl: StateFlow<String?> = _selectedStreamLogoUrl

    private val _selectedStreamQualities = MutableStateFlow<List<ChannelQuality>>(emptyList())
    val selectedStreamQualities: StateFlow<List<ChannelQuality>> = _selectedStreamQualities

    private val _selectedStreamId = MutableStateFlow<Int?>(null)
    val selectedStreamId: StateFlow<Int?> = _selectedStreamId

    private val _selectedSupabasePlaybackMode = MutableStateFlow<String?>(null)
    val selectedSupabasePlaybackMode: StateFlow<String?> = _selectedSupabasePlaybackMode

    private val _selectedSupabaseUserAgent = MutableStateFlow<String?>(null)
    val selectedSupabaseUserAgent: StateFlow<String?> = _selectedSupabaseUserAgent

    // Supabase Channels (Firebase RTDB main_channels) state
    private val _supabaseChannels = MutableStateFlow<List<SupabaseChannel>>(emptyList())
    val supabaseChannels: StateFlow<List<SupabaseChannel>> = _supabaseChannels

    // Firebase RTDB main_categories state
    private val _supabaseCategories = MutableStateFlow<List<ChannelCategory>>(emptyList())
    val supabaseCategories: StateFlow<List<ChannelCategory>> = _supabaseCategories

    private val _supabaseError = MutableStateFlow<String?>(null)
    val supabaseError: StateFlow<String?> = _supabaseError

    private val _publishResult = MutableStateFlow<Result<Unit>?>(null)
    val publishResult: StateFlow<Result<Unit>?> = _publishResult

    // Real-time online users
    val displayedOnlineUsersCount: StateFlow<Int> = firebaseRepository.listenOnlineUsersCount()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 1
        )

    private val _isDeveloperUnlocked = MutableStateFlow(false)
    val isDeveloperUnlocked: StateFlow<Boolean> = _isDeveloperUnlocked

    fun unlockDeveloperSection(password: String): Boolean {
        if (password == "LoopAdmin2026") {
            _isDeveloperUnlocked.value = true
            return true
        }
        return false
    }

    fun registerOnlineUser(androidId: String) {
        firebaseRepository.registerOnlineUser(androidId)
    }

    fun unregisterOnlineUser(androidId: String) {
        firebaseRepository.unregisterOnlineUser(androidId)
    }

    fun clearPublishResult() {
        _publishResult.value = null
    }

    fun fetchSupabaseChannels() {
        _isContentLoading.value = true
        _supabaseError.value = null
        viewModelScope.launch {
            try {
                // Fetch categories
                val cats = withContext(Dispatchers.IO) {
                    firebaseRepository.getCategories()
                }
                _supabaseCategories.value = cats.sortedBy { it.sortOrder }

                // Fetch channels
                val list = withContext(Dispatchers.IO) {
                    firebaseRepository.getChannels()
                }
                _supabaseChannels.value = list.sortedBy { it.sortOrder }
                _supabaseError.value = null
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error fetching Firebase RTDB channels/categories: ${e.message}", e)
                val errMsg = if (e is java.net.UnknownHostException || e.message?.contains("Unable to resolve host") == true) {
                    if (appLanguage.value == "ar") "خطأ في الاتصال بالإنترنت: يرجى التحقق من اتصال جهازك بالشبكة." else "Internet connection error: Please verify your device's network connection."
                } else {
                    e.message ?: e.toString()
                }
                _supabaseError.value = errMsg
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    fun publishChannel(
        name: String,
        logoUrl: String,
        userAgent: String?,
        mainStreamUrl: String,
        qualitiesList: List<ChannelQuality>,
        categoryId: String = "main",
        sortOrder: Int = 0,
        aspectRatio: String = "1:1",
        cardSize: String = "1x1",
        playbackMode: String = "auto"
    ) {
        viewModelScope.launch {
            _isContentLoading.value = true
            _publishResult.value = null
            try {
                val channel = SupabaseChannel(
                    name = name,
                    logoUrl = logoUrl,
                    userAgent = userAgent?.ifEmpty { null },
                    mainStreamUrl = mainStreamUrl,
                    qualities = qualitiesList.ifEmpty { null },
                    categoryId = categoryId,
                    sortOrder = sortOrder,
                    aspectRatio = aspectRatio,
                    cardSize = cardSize,
                    playbackMode = playbackMode
                )
                withContext(Dispatchers.IO) {
                    firebaseRepository.insertChannel(channel)
                }
                _publishResult.value = Result.success(Unit)
                fetchSupabaseChannels()
            } catch (e: Exception) {
                val readableException = if (e is java.net.UnknownHostException || e.message?.contains("Unable to resolve host") == true) {
                    val errMsg = if (appLanguage.value == "ar") {
                        "خطأ في الاتصال بالشبكة: يرجى التحقق من اتصال وجدار الحماية الخاص بالإنترنت."
                    } else {
                        "Network error: Please check your internet connection of this device."
                    }
                    Exception(errMsg, e)
                } else {
                    e
                }
                _publishResult.value = Result.failure(readableException)
                Log.e("MainViewModel", "Error publishing channel to Firebase: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    fun publishCategory(
        name: String,
        logoUrl: String,
        sortOrder: Int,
        placement: String = "top"
    ) {
        viewModelScope.launch {
            _isContentLoading.value = true
            _publishResult.value = null
            try {
                val cat = ChannelCategory(
                    id = name.lowercase().replace(" ", "_") + "_" + System.currentTimeMillis(),
                    name = name,
                    logoUrl = logoUrl,
                    sortOrder = sortOrder,
                    placement = placement
                )
                withContext(Dispatchers.IO) {
                    firebaseRepository.insertCategory(cat)
                }
                _publishResult.value = Result.success(Unit)
                fetchSupabaseChannels()
            } catch (e: Exception) {
                _publishResult.value = Result.failure(e)
                Log.e("MainViewModel", "Error publishing category to Firebase: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    fun deleteChannel(firebaseKey: String) {
        viewModelScope.launch {
            _isContentLoading.value = true
            try {
                withContext(Dispatchers.IO) {
                    firebaseRepository.deleteChannel(firebaseKey)
                }
                fetchSupabaseChannels()
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error deleting channel: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    fun updateChannel(firebaseKey: String, channel: SupabaseChannel) {
        viewModelScope.launch {
            _isContentLoading.value = true
            try {
                withContext(Dispatchers.IO) {
                    firebaseRepository.updateChannel(firebaseKey, channel)
                }
                fetchSupabaseChannels()
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error updating channel: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    fun deleteCategory(firebaseKey: String) {
        viewModelScope.launch {
            _isContentLoading.value = true
            try {
                withContext(Dispatchers.IO) {
                    firebaseRepository.deleteCategory(firebaseKey)
                }
                fetchSupabaseChannels()
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error deleting category: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    fun selectSupabasePlayback(channel: SupabaseChannel) {
        _selectedStreamUrl.value = channel.mainStreamUrl ?: ""
        _selectedStreamName.value = channel.name ?: ""
        _selectedStreamLogoUrl.value = channel.logoUrl ?: ""
        _selectedSupabasePlaybackMode.value = channel.playbackMode
        _selectedStreamQualities.value = channel.qualities ?: emptyList()
        _selectedSupabaseUserAgent.value = channel.userAgent
    }

    // Loading indicator for IPTV lists
    private val _isContentLoading = MutableStateFlow(false)
    val isContentLoading: StateFlow<Boolean> = _isContentLoading

    // Dynamic Categories retrieved from Xtream API
    private val _liveCategories = MutableStateFlow<List<XtreamCategory>>(emptyList())
    val liveCategories: StateFlow<List<XtreamCategory>> = _liveCategories

    private val _movieCategories = MutableStateFlow<List<XtreamCategory>>(emptyList())
    val movieCategories: StateFlow<List<XtreamCategory>> = _movieCategories

    private val _seriesCategories = MutableStateFlow<List<XtreamCategory>>(emptyList())
    val seriesCategories: StateFlow<List<XtreamCategory>> = _seriesCategories

    // Selected category ID for each source
    private val _selectedLiveCategoryId = MutableStateFlow<String?>(null)
    val selectedLiveCategoryId: StateFlow<String?> = _selectedLiveCategoryId

    private val _selectedMovieCategoryId = MutableStateFlow<String?>(null)
    val selectedMovieCategoryId: StateFlow<String?> = _selectedMovieCategoryId

    private val _selectedSeriesCategoryId = MutableStateFlow<String?>(null)
    val selectedSeriesCategoryId: StateFlow<String?> = _selectedSeriesCategoryId

    // Fetched streams lists
    private val _liveStreams = MutableStateFlow<List<LiveStreamItem>>(emptyList())
    val liveStreams: StateFlow<List<LiveStreamItem>> = _liveStreams

    private val _movieStreams = MutableStateFlow<List<MovieStreamItem>>(emptyList())
    val movieStreams: StateFlow<List<MovieStreamItem>> = _movieStreams

    private val _seriesItems = MutableStateFlow<List<SeriesItem>>(emptyList())
    val seriesItems: StateFlow<List<SeriesItem>> = _seriesItems

    // Star/Favorites
    val favoriteLiveIds: StateFlow<Set<String>> = preferencesManager.favoriteLiveStreams.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    val favoriteMovieIds: StateFlow<Set<String>> = preferencesManager.favoriteMovies.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    val favoriteSeriesIds: StateFlow<Set<String>> = preferencesManager.favoriteSeries.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    // Series detail state
    private val _activeSeriesEpisodes = MutableStateFlow<List<SeriesEpisode>>(emptyList())
    val activeSeriesEpisodes: StateFlow<List<SeriesEpisode>> = _activeSeriesEpisodes

    private val _selectedSeries = MutableStateFlow<SeriesItem?>(null)
    val selectedSeries: StateFlow<SeriesItem?> = _selectedSeries

    init {
        // Check if there are active saved credentials for automatic logs
        viewModelScope.launch {
            preferencesManager.isLoggedIn.distinctUntilChanged().collect { loggedIn ->
                _isLoggedIn.value = loggedIn
                if (loggedIn) {
                    preferencesManager.credentials.distinctUntilChanged().take(1).collect { triple ->
                        if (triple != null) {
                            activeHostState = triple.first
                            activeUsernameState = triple.second
                            activePasswordState = triple.third
                            xtreamService = XtreamClientBuilder.create(activeHostState)
                            // Load initial live categories
                            fetchTabCategories("live")
                        }
                    }
                }
            }
        }
        fetchSupabaseChannels()
    }

    fun login(code: String) {
        if (code.trim().isEmpty()) {
            _loginError.value = "الرجاء إدخال كود التفعيل"
            return
        }

        _isLoggingIn.value = true
        _loginError.value = null

        viewModelScope.launch {
            val credentials = firebaseRepository.fetchCredentials(code.trim())
            if (credentials != null) {
                // Save credentials locally
                preferencesManager.saveCredentials(
                    host = credentials.host,
                    username = credentials.username,
                    password = credentials.password
                )
                preferencesManager.saveDefaultLiveFormat(credentials.defaultLiveFormat)
                preferencesManager.saveDefaultVodFormat(credentials.defaultVodFormat)
                
                activeHostState = credentials.host
                activeUsernameState = credentials.username
                activePasswordState = credentials.password
                xtreamService = XtreamClientBuilder.create(activeHostState)
                
                _isLoggedIn.value = true
                _loginError.value = null
                fetchTabCategories("live")
            } else {
                _loginError.value = "كود تفعيل غير صحيح أو منتهي الصلاحية"
            }
            _isLoggingIn.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            preferencesManager.clearSession()
            xtreamService = null
            activeHostState = ""
            activeUsernameState = ""
            activePasswordState = ""
            _isLoggedIn.value = false
            _liveCategories.value = emptyList()
            _movieCategories.value = emptyList()
            _seriesCategories.value = emptyList()
            _liveStreams.value = emptyList()
            _movieStreams.value = emptyList()
            _seriesItems.value = emptyList()
            _selectedLiveCategoryId.value = null
            _selectedMovieCategoryId.value = null
            _selectedSeriesCategoryId.value = null
        }
    }

    fun setTab(tab: String) {
        _activeTab.value = tab
        _selectedSeries.value = null
        _activeSeriesEpisodes.value = emptyList()
        viewModelScope.launch {
            fetchTabCategories(tab)
            if (tab == "main_channels") {
                fetchSupabaseChannels()
            }
        }
    }

    fun selectLiveCategory(categoryId: String) {
        _selectedLiveCategoryId.value = categoryId
        fetchLiveStreams(categoryId)
    }

    fun selectMovieCategory(categoryId: String) {
        _selectedMovieCategoryId.value = categoryId
        fetchMovieStreams(categoryId)
    }

    fun selectSeriesCategory(categoryId: String) {
        _selectedSeriesCategoryId.value = categoryId
        fetchSeries(categoryId)
    }

    fun setPlayerTheme(accent: String) {
        viewModelScope.launch {
            preferencesManager.saveTheme(accent)
        }
    }

    fun setAppLanguage(lang: String) {
        viewModelScope.launch {
            preferencesManager.saveAppLanguage(lang)
        }
    }

    fun setGridColumns(cols: Int) {
        viewModelScope.launch {
            preferencesManager.saveGridColumns(cols)
        }
    }

    fun setPlayerTypeMode(mode: String) {
        viewModelScope.launch {
            preferencesManager.savePlayerMode(mode)
        }
    }

    fun setDefaultLiveFormat(format: String) {
        viewModelScope.launch {
            preferencesManager.saveDefaultLiveFormat(format)
        }
    }

    fun setDefaultVodFormat(format: String) {
        viewModelScope.launch {
            preferencesManager.saveDefaultVodFormat(format)
        }
    }

    fun createServerActivationCode(
        codeName: String,
        host: String,
        username: String,
        password: String,
        defaultLiveFormat: String,
        defaultVodFormat: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val res = firebaseRepository.addActivationCode(
                    codeName = codeName.trim(),
                    host = host.trim(),
                    username = username.trim(),
                    password = password.trim(),
                    defaultLiveFormat = defaultLiveFormat,
                    defaultVodFormat = defaultVodFormat
                )
                onResult(res)
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }

    fun setLandscapeMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.saveLandscapeMode(enabled)
        }
    }

    // Toggle Favorites
    fun toggleFavoriteLive(itemId: String) {
        viewModelScope.launch { preferencesManager.toggleFavoriteLive(itemId) }
    }

    fun toggleFavoriteMovie(itemId: String) {
        viewModelScope.launch { preferencesManager.toggleFavoriteMovie(itemId) }
    }

    fun toggleFavoriteSeries(itemId: String) {
        viewModelScope.launch { preferencesManager.toggleFavoriteSeries(itemId) }
    }

    // Load Live Streams of selected category
    private fun fetchLiveStreams(categoryId: String) {
        val service = xtreamService ?: return
        _isContentLoading.value = true
        _liveStreams.value = emptyList()
        viewModelScope.launch {
            try {
                val streams = if (categoryId == "all") {
                    service.getLiveStreams(
                        username = activeUsernameState,
                        password = activePasswordState
                    )
                } else {
                    service.getLiveStreamsByCategory(
                        username = activeUsernameState,
                        password = activePasswordState,
                        categoryId = categoryId
                    )
                }
                _liveStreams.value = streams
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error live streams: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    // Load VOD streams
    private fun fetchMovieStreams(categoryId: String) {
        val service = xtreamService ?: return
        _isContentLoading.value = true
        _movieStreams.value = emptyList()
        viewModelScope.launch {
            try {
                val movies = if (categoryId == "all") {
                    service.getVodStreams(
                        username = activeUsernameState,
                        password = activePasswordState
                    )
                } else {
                    service.getVodStreamsByCategory(
                        username = activeUsernameState,
                        password = activePasswordState,
                        categoryId = categoryId
                    )
                }
                _movieStreams.value = movies
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error movies streams: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    // Load Series
    private fun fetchSeries(categoryId: String) {
        val service = xtreamService ?: return
        _isContentLoading.value = true
        _seriesItems.value = emptyList()
        viewModelScope.launch {
            try {
                val series = if (categoryId == "all") {
                    service.getSeries(
                        username = activeUsernameState,
                        password = activePasswordState
                    )
                } else {
                    service.getSeriesByCategory(
                        username = activeUsernameState,
                        password = activePasswordState,
                        categoryId = categoryId
                    )
                }
                _seriesItems.value = series
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error series: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    // Open Series details and load episodes
    fun selectSeriesDetails(series: SeriesItem) {
        _selectedSeries.value = series
        _isContentLoading.value = true
        _activeSeriesEpisodes.value = emptyList()
        val service = xtreamService ?: return
        viewModelScope.launch {
            try {
                val response = service.getSeriesInfo(
                    username = activeUsernameState,
                    password = activePasswordState,
                    seriesId = series.seriesId
                )
                // Map of season -> episodes list, keeping the season key intact inside SeriesEpisode
                val episodesList = mutableListOf<SeriesEpisode>()
                response.episodes?.forEach { (seasonKey, list) ->
                    list.forEach { ep ->
                        episodesList.add(ep.copy(seasonNum = seasonKey))
                    }
                }
                _activeSeriesEpisodes.value = episodesList
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error fetching series info: ${e.message}")
            } finally {
                _isContentLoading.value = false
            }
        }
    }

    fun ensureMoviesAndSeriesLoaded() {
        val service = xtreamService ?: return
        viewModelScope.launch {
            if (_movieStreams.value.isEmpty()) {
                try {
                    val movies = service.getVodStreams(activeUsernameState, activePasswordState)
                    _movieStreams.value = movies
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Error fetching movies for potentials: ${e.message}")
                }
            }
            if (_seriesItems.value.isEmpty()) {
                try {
                    val series = service.getSeries(activeUsernameState, activePasswordState)
                    _seriesItems.value = series
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Error fetching series for potentials: ${e.message}")
                }
            }
        }
    }

    fun closeSeriesDetails() {
        _selectedSeries.value = null
        _activeSeriesEpisodes.value = emptyList()
    }

    // Dynamically retrieve URL format based on play settings (Smart, HLS, TS, etc.)
    fun selectLivePlayback(itemId: Int, itemName: String, logoUrl: String? = null) {
        val cleanHost = activeHostState.trimEnd('/')
        val format = defaultLiveFormat.value
        val ext = when (format) {
            "m3u8" -> ".m3u8"
            "ts" -> ".ts"
            "Standard" -> ""
            else -> if (format.contains("m3u8")) ".m3u8" else ".ts"
        }
        val url = "$cleanHost/live/$activeUsernameState/$activePasswordState/$itemId$ext"
        _selectedStreamId.value = itemId
        _selectedStreamName.value = itemName
        _selectedStreamLogoUrl.value = logoUrl
        _selectedStreamUrl.value = url
    }

    private suspend fun checkUrlActive(urlString: String): Boolean = withContext(Dispatchers.IO) {
        var connection: java.net.HttpURLConnection? = null
        try {
            val url = java.net.URL(urlString)
            connection = url.openConnection() as java.net.HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("Range", "bytes=0-0")
            connection.connectTimeout = 1200
            connection.readTimeout = 1200
            val code = connection.responseCode
            code in 200..399
        } catch (e: java.lang.Exception) {
            false
        } finally {
            connection?.disconnect()
        }
    }

    fun selectMoviePlayback(itemId: Int, container: String?, itemName: String, logoUrl: String? = null) {
        val cleanHost = activeHostState.trimEnd('/')
        _selectedStreamId.value = itemId
        _selectedStreamName.value = itemName
        _selectedStreamLogoUrl.value = logoUrl
        
        val format = defaultVodFormat.value.lowercase()
        if (format == "smart") {
            viewModelScope.launch {
                val mkvUrl = "$cleanHost/movie/$activeUsernameState/$activePasswordState/$itemId.mkv"
                val mp4Url = "$cleanHost/movie/$activeUsernameState/$activePasswordState/$itemId.mp4"
                
                val isMkvActive = async { checkUrlActive(mkvUrl) }
                val isMp4Active = async { checkUrlActive(mp4Url) }
                
                val mkvOk = isMkvActive.await()
                if (mkvOk) {
                    _selectedStreamUrl.value = mkvUrl
                } else {
                    val mp4Ok = isMp4Active.await()
                    if (mp4Ok) {
                        _selectedStreamUrl.value = mp4Url
                    } else {
                        // fallback to default MP4
                        _selectedStreamUrl.value = mp4Url
                    }
                }
            }
        } else {
            val ext = if (format.isNotEmpty()) format else (container ?: "mp4")
            val url = "$cleanHost/movie/$activeUsernameState/$activePasswordState/$itemId.$ext"
            _selectedStreamUrl.value = url
        }
    }

    fun selectEpisodePlayback(episodeId: String, container: String?, episodeTitle: String, logoUrl: String? = null) {
        val cleanHost = activeHostState.trimEnd('/')
        _selectedStreamId.value = episodeId.toIntOrNull()
        _selectedStreamName.value = episodeTitle
        _selectedStreamLogoUrl.value = logoUrl
        
        val format = defaultVodFormat.value.lowercase()
        if (format == "smart") {
            viewModelScope.launch {
                val mkvUrl = "$cleanHost/series/$activeUsernameState/$activePasswordState/$episodeId.mkv"
                val mp4Url = "$cleanHost/series/$activeUsernameState/$activePasswordState/$episodeId.mp4"
                
                val isMkvActive = async { checkUrlActive(mkvUrl) }
                val isMp4Active = async { checkUrlActive(mp4Url) }
                
                val mkvOk = isMkvActive.await()
                if (mkvOk) {
                    _selectedStreamUrl.value = mkvUrl
                } else {
                    val mp4Ok = isMp4Active.await()
                    if (mp4Ok) {
                        _selectedStreamUrl.value = mp4Url
                    } else {
                        // fallback to default MP4
                        _selectedStreamUrl.value = mp4Url
                    }
                }
            }
        } else {
            val ext = if (format.isNotEmpty()) format else (container ?: "mp4")
            val url = "$cleanHost/series/$activeUsernameState/$activePasswordState/$episodeId.$ext"
            _selectedStreamUrl.value = url
        }
    }

    fun playOfflineFile(localPath: String, title: String, logoUrl: String? = null) {
        val fileUri = "file://$localPath"
        _selectedStreamId.value = null
        _selectedStreamName.value = title
        _selectedStreamLogoUrl.value = logoUrl
        _selectedStreamUrl.value = fileUri
        _selectedStreamQualities.value = emptyList()
    }

    fun clearPlayback() {
        _selectedStreamId.value = null
        _selectedStreamUrl.value = null
        _selectedStreamName.value = null
        _selectedStreamLogoUrl.value = null
        _selectedStreamQualities.value = emptyList()
        _selectedSupabasePlaybackMode.value = null
        _selectedSupabaseUserAgent.value = null
    }

    fun playStreamDirectly(streamId: Int, streamName: String) {
        viewModelScope.launch {
            // Wait / ensure active credentials are loaded from local preferences if they aren't already cached
            if (activeHostState.isEmpty() || activeUsernameState.isEmpty() || activePasswordState.isEmpty()) {
                val triple = preferencesManager.credentials.distinctUntilChanged().first()
                if (triple != null) {
                    activeHostState = triple.first
                    activeUsernameState = triple.second
                    activePasswordState = triple.third
                    xtreamService = XtreamClientBuilder.create(activeHostState)
                }
            }
            if (activeHostState.isNotEmpty() && activeUsernameState.isNotEmpty() && activePasswordState.isNotEmpty()) {
                _isLoggedIn.value = true
                selectLivePlayback(streamId, streamName)
            } else {
                Log.e("MainViewModel", "Cannot play via deep link: credentials not configured.")
            }
        }
    }

    fun handleDeepLinkUri(uriString: String?) {
        if (uriString.isNullOrEmpty()) return
        try {
            val uri = android.net.Uri.parse(uriString)
            if (uri != null && uri.scheme == "looplive" && uri.host == "stream") {
                val idStr = uri.getQueryParameter("id")
                val nameStr = uri.getQueryParameter("name") ?: "Shared Channel"
                val id = idStr?.toIntOrNull()
                if (id != null) {
                    val decodedName = try {
                        java.net.URLDecoder.decode(nameStr, "UTF-8")
                    } catch (e: Exception) {
                        nameStr
                    }
                    playStreamDirectly(id, decodedName)
                }
            }
        } catch (e: Exception) {
            Log.e("MainViewModel", "Error parsing deep link: ${e.message}")
        }
    }

    // Fetch horizontal category items for specified tab
    private suspend fun fetchTabCategories(tab: String) {
        val service = xtreamService ?: return
        when (tab) {
            "live" -> {
                if (_liveCategories.value.isNotEmpty()) return
                _isContentLoading.value = true
                try {
                    val cats = service.getLiveCategories(activeUsernameState, activePasswordState)
                    val fullCats = listOf(XtreamCategory("all", "الكل", 0)) + cats
                    _liveCategories.value = fullCats
                    if (fullCats.isNotEmpty() && _selectedLiveCategoryId.value == null) {
                        selectLiveCategory("all")
                    }
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Error live categories: ${e.message}")
                } finally {
                    _isContentLoading.value = false
                }
            }
            "movies" -> {
                if (_movieCategories.value.isNotEmpty()) return
                _isContentLoading.value = true
                try {
                    val cats = service.getVodCategories(activeUsernameState, activePasswordState)
                    val fullCats = listOf(XtreamCategory("all", "الكل", 0)) + cats
                    _movieCategories.value = fullCats
                    if (fullCats.isNotEmpty() && _selectedMovieCategoryId.value == null) {
                        selectMovieCategory("all")
                    }
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Error movies categories: ${e.message}")
                } finally {
                    _isContentLoading.value = false
                }
            }
            "series" -> {
                if (_seriesCategories.value.isNotEmpty()) return
                _isContentLoading.value = true
                try {
                    val cats = service.getSeriesCategories(activeUsernameState, activePasswordState)
                    val fullCats = listOf(XtreamCategory("all", "الكل", 0)) + cats
                    _seriesCategories.value = fullCats
                    if (fullCats.isNotEmpty() && _selectedSeriesCategoryId.value == null) {
                        selectSeriesCategory("all")
                    }
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Error series categories: ${e.message}")
                } finally {
                    _isContentLoading.value = false
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
    }
}
