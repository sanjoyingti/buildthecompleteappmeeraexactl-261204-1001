package com.aibuilt.buildthecompleteappmeeraexactl.viewmodel

import android.Manifest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aibuilt.buildthecompleteappmeeraexactl.data.AppContainer
import com.aibuilt.buildthecompleteappmeeraexactl.data.system.Routing
import com.aibuilt.buildthecompleteappmeeraexactl.data.system.StandbyBus
import com.aibuilt.buildthecompleteappmeeraexactl.model.AppSettings
import com.aibuilt.buildthecompleteappmeeraexactl.model.ChatMessage
import com.aibuilt.buildthecompleteappmeeraexactl.model.ConnectionResult
import com.aibuilt.buildthecompleteappmeeraexactl.model.Expression
import com.aibuilt.buildthecompleteappmeeraexactl.model.Lines
import com.aibuilt.buildthecompleteappmeeraexactl.model.Mood
import com.aibuilt.buildthecompleteappmeeraexactl.model.Motion
import com.aibuilt.buildthecompleteappmeeraexactl.model.Outfit
import com.aibuilt.buildthecompleteappmeeraexactl.model.StockWardrobe
import com.aibuilt.buildthecompleteappmeeraexactl.model.UndressStage
import com.aibuilt.buildthecompleteappmeeraexactl.model.UnderwearStyle
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearItem
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot
import com.aibuilt.buildthecompleteappmeeraexactl.service.MeeraStandbyService
import com.aibuilt.buildthecompleteappmeeraexactl.ui.theme.Look
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Screen { STAGE, CHAT, OUTFIT, WARDROBE, DANCE, SETTINGS, API }

data class UiState(
    val settings: AppSettings = AppSettings(),
    val look: Look = Look(),
    val messages: List<ChatMessage> = emptyList(),
    val expression: Expression = Expression.SMILE,
    val motion: Motion = Motion.IDLE,
    val motionStart: Float = 0f,
    val stage: UndressStage = UndressStage.DRESSED,
    val dressSlip: Float = 0f,
    val underwearSlip: Float = 0f,
    val seducing: Boolean = false,
    val seductionLevel: Float = 0f,
    val mood: Mood = Mood.PLAYFUL,
    val listening: Boolean = false,
    val thinking: Boolean = false,
    val micRms: Float = 0f,
    val beat: Float = 0f,
    val danceMode: String = "OFF",
    val worn: List<WearItem> = StockWardrobe.items.filter { it.slot == WearSlot.HAT },
    val wardrobe: List<WearItem> = StockWardrobe.items,
    val adjusting: WearItem? = null,
    val busy: Boolean = false,
    val toast: String? = null,
    val pendingConfirm: Routing? = null,
    val connection: ConnectionResult? = null,
    val testingConnection: Boolean = false,
    val standby: Boolean = false,
    val micPermissionAsked: Boolean = false
)

class MeeraViewModel(private val c: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    val greetingChannel = Channel<String>(Channel.BUFFERED)

    private var clock = 0f
    private var ticker: Job? = null
    private var idleJob: Job? = null
    private var emoteJob: Job? = null
    private var moodSetByVoice = false
    private var greetingDone = false
    private var lastSpokenLine = ""

    fun bootstrap() {
        viewModelScope.launch {
            c.settingsStore.flow().collect { s ->
                if (!moodSetByVoice) _state.update { it.copy(settings = s, mood = s.defaultMood) }
                else _state.update { it.copy(settings = s) }
                applyVoice(s)
            }
        }
        viewModelScope.launch {
            c.lookStore.flow.collect { (o, u) -> _state.update { it.copy(look = Look(o, u)) } }
        }
        viewModelScope.launch { c.wardrobeStore.load() }
        viewModelScope.launch {
            c.wardrobeStore.items.collect { list ->
                _state.update { it.copy(wardrobe = StockWardrobe.items + list) }
            }
        }
        viewModelScope.launch {
            c.beatEngine.beat.collect { b -> _state.update { it.copy(beat = b) } }
        }
        viewModelScope.launch {
            c.speaker.mouth.collect { m -> mouth = m }
        }
        viewModelScope.launch {
            c.recognizer.listening.collect { l -> _state.update { it.copy(listening = l) } }
        }
        viewModelScope.launch {
            c.recognizer.rms.collect { r -> _state.update { it.copy(micRms = r }) }
        }
        c.recognizer.onSentence = { text -> handleHeard(text) }
        c.recognizer.onError = { err -> onRecognizerError(err) }
        c.speaker.init()
        startClock()
        viewModelScope.launch {
            StandbyBus.sentences.collect { sentence -> handleHeard(sentence, fromStandby = true) }
        }
        viewModelScope.launch {
            StandbyBus.serviceActive.collect { active -> _state.update { it.copy(standby = active) } }
        }
    }

    /** A single clock the canvas reads for motion timing. */
    private var mouth = 0f

    fun mouthLevel(): Float = mouth

    private fun startClock() {
        ticker?.cancel()
        ticker = viewModelScope.launch {
            val step = 0.033f
            while (true) {
                delay(33)
                clock += step
            }
        }
        idleJob?.cancel()
        idleJob = viewModelScope.launch {
            while (true) {
                delay(24_000)
                if (_state.value.messages.isNotEmpty() && !_state.value.thinking &&
                    !c.speaker.speaking.value && !_state.value.seducing &&
                    _state.value.motion == Motion.IDLE
                ) {
                    say(Lines.seed(), speakIt = true)
                }
            }
        }
    }

    fun clock(): Float = clock

    private fun applyVoice(s: AppSettings) {
        c.speaker.applyVoice(s.voicePitch, s.voiceSpeed, whisper = _state.value.seducing)
    }

    // ---------------- lifecycle ----------------

    fun onAppOpened() {
        if (greetingDone) return
        greetingDone = true
        viewModelScope.launch {
            delay(700)
            val line = Lines.greetings.random()
            greetingChannel.send(line)
            say(line, speakIt = true)
            setExpression(Expression.SMILE, 4200)
            startWakeWordIfAllowed()
        }
    }

    fun onActivityStart() {
        if (_state.value.settings.wakeWordEnabled) startWakeWordIfAllowed()
    }

    fun onActivityStop() {
        c.recognizer.stop()
    }

    fun onPermissionsResult(granted: Map<String, Boolean>) {
        if (granted[Manifest.permission.RECORD_AUDIO] == true) {
            _state.update { it.copy(micPermissionAsked = true) }
            startWakeWordIfAllowed()
        }
    }

    fun onRecognizerError(code: Int) {
        _state.update { it.copy(listening = false) }
        if (code == 9 || code == 7) toast("I couldn't hear you clearly.")
    }

    fun shutdown() {
        ticker?.cancel()
        idleJob?.cancel()
        emoteJob?.cancel()
        c.speaker.shutdown()
        c.beatEngine.stop()
    }

    // ---------------- speech ----------------

    fun speak(text: String) {
        viewModelScope.launch { say(text, speakIt = true) }
    }

    private suspend fun say(text: String, speakIt: Boolean) {
        if (text.isBlank()) return
        lastSpokenLine = text
        _state.update { it.copy(messages = it.messages + ChatMessage(fromMeera = true, text = text)) }
        if (speakIt) {
            c.speaker.applyVoice(
                _state.value.settings.voicePitch,
                _state.value.settings.voiceSpeed,
                whisper = _state.value.seducing
            )
            c.speaker.speak(text)
        }
    }

    private fun toast(text: String) {
        _state.update { it.copy(toast = text) }
        viewModelScope.launch {
            delay(2600)
            _state.update { if (it.toast == text) it.copy(toast = null) else it }
        }
    }

    fun clearToast() = _state.update { it.copy(toast = null) }

    // ---------------- listening ----------------

    fun toggleMic() {
        if (_state.value.standby) {
            stopStandby()
        }
        if (_state.value.listening) {
            c.recognizer.stop()
            return
        }
        if (!c.permissions.hasMic) {
            toast("I need the microphone first.")
            return
        }
        c.speaker.stop()
        c.recognizer.start(wakeWordMode = false)
    }

    fun startStandby() {
        if (!c.permissions.hasMic) {
            toast("Allow the microphone to let me listen.")
            return
        }
        if (_state.value.standby) return
        MeeraStandbyService.start(c.context)
        toast("Meera mode on — say my name.")
    }

    fun stopStandby() {
        MeeraStandbyService.stop(c.context)
        _state.update { it.copy(standby = false) }
    }

    private fun startWakeWordIfAllowed() {
        if (!_state.value.settings.wakeWordEnabled) return
        if (!c.permissions.hasMic) return
        MeeraStandbyService.start(c.context)
    }

    private fun handleHeard(text: String, fromStandby: Boolean = false) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        if (fromStandby) {
            val lower = trimmed.lowercase()
            val at = lower.indexOf("meera")
            if (at < 0) return
            val rest = trimmed.substring(at + 5).trim().trimStart(',', '.', '!', ' ')
            if (rest.isEmpty()) {
                say("Yes? I'm listening.", speakIt = true)
                return
            }
            submit(rest)
            return
        }
        submit(trimmed)
    }

    // ---------------- routing ----------------

    fun submit(raw: String) {
        val text = raw.trim()
        if (text.isEmpty()) return
        c.speaker.stop()
        _state.update {
            it.copy(messages = it.messages + ChatMessage(fromMeera = false, text = text), thinking = true)
        }
        val route = c.router.route(text)
        viewModelScope.launch {
            if (route != null) {
                val confirmLine = perform(route)
                if (_state.value.settings.apiReady) {
                    askApi(text, confirmLine)
                } else {
                    say(confirmLine ?: Lines.unknown(text), speakIt = true)
                }
            } else if (_state.value.settings.apiReady) {
                askApi(text, null)
            } else {
                say(Lines.unknown(text), speakIt = true)
            }
            _state.update { it.copy(thinking = false) }
        }
    }

    private suspend fun askApi(text: String, fallback: String?) {
        val settings = _state.value.settings
        val history = _state.value.messages
        val result = c.apiClient.chat(settings, history, text)
        result.onSuccess { reply ->
            val cleaned = reply.trim()
            if (cleaned.isEmpty()) {
                say(fallback ?: Lines.unknown(text), speakIt = true)
                return@onSuccess
            }
            val tags = Regex("\\[([a-zA-Z_]+)]").findAll(cleaned).map { it.groupValues[1] }.toList()
            val spoken = cleaned.replace(Regex("\\[[a-zA-Z_]+]"), "").trim()
            say(spoken.ifEmpty { fallback ?: "Mmm." }, speakIt = true)
            tags.forEach { tag -> c.router.fromTag(tag)?.let { perform(it) } }
        }.onFailure {
            say(fallback ?: Lines.unknown(text), speakIt = true)
        }
    }

    /** Runs an action, returns the line she says (if any) or null when silent. */
    private suspend fun perform(route: Routing): String? = when (route) {
        is Routing.MotionCmd -> {
            setMotion(route.motion)
            Lines.motionLine(route.motion)
        }
        is Routing.ExpressionCmd -> {
            setExpression(route.expression, 5000)
            Lines.expressionLine(route.expression)
        }
        Routing.Undress -> { undress(); Lines.undress.random() }
        Routing.UndressOne -> { undressOneStep(); Lines.undress.random() }
        Routing.FullUndress -> { fullUndress(); "All of it, then." }
        Routing.Dress -> { dress(); Lines.dress.random() }
        Routing.DressOne -> { dressOneStep(); "One layer back on." }
        Routing.Seduce -> { startSeduce(); Lines.seduction.random() }
        Routing.More -> { more(); Lines.more.random() }
        Routing.Less -> { less(); Lines.less.random() }
        Routing.StopSeduce -> { stopSeduce(); Lines.seductionEnd.random() }
        is Routing.MoodChange -> { setMood(route.mood); Lines.moodLine(route.mood) }
        is Routing.PlaySong -> {
            c.beatEngine.stop()
            _state.update { it.copy(danceMode = "OFF") }
            c.mediaBridge.playOnYouTubeFirstResult(route.query)
            Lines.songLine(route.query)
        }
        Routing.NextSong -> c.mediaBridge.next()
        Routing.PrevSong -> c.mediaBridge.previous()
        Routing.PauseSong -> c.mediaBridge.pause()
        Routing.ResumeSong -> c.mediaBridge.resume()
        Routing.StopSong -> {
            c.beatEngine.stop()
            _state.update { it.copy(danceMode = "OFF") }
            c.mediaBridge.stop()
        }
        is Routing.VolumeUp -> if (route.steps >= 0) c.systemController.volumeBy(1) else c.systemController.volumeBy(-1)
        is Routing.SetVolume -> c.systemController.setVolumePercent(route.percent)
        Routing.Mute -> c.systemController.mute()
        is Routing.Brightness -> c.systemController.brightness(route.delta)
        is Routing.SetBrightness -> c.systemController.setBrightness(route.percent)
        is Routing.Torch -> c.systemController.torch(route.on)
        is Routing.Dnd -> c.systemController.dnd(route.on)
        is Routing.OpenApp -> c.systemController.openApp(route.name)
        is Routing.Call -> {
            _state.update { it.copy(pendingConfirm = route) }
            "Shall I call ${route.name}?"
        }
        is Routing.Message -> {
            _state.update { it.copy(pendingConfirm = route) }
            "Shall I message ${route.name}?"
        }
        is Routing.Alarm -> c.systemController.alarm(route.hour, route.minute, route.label)
        is Routing.Timer -> c.systemController.timer(route.seconds)
        is Routing.Reminder -> c.systemController.reminder(route.text, route.atMillis)
        is Routing.CalendarEvent -> c.systemController.calendarEvent(route.title, route.atMillis)
        is Routing.Search -> c.systemController.searchWeb(route.query)
        is Routing.OpenSite -> c.systemController.openSite(route.url)
        is Routing.OpenSwitch -> c.systemController.openSwitch(route.which)
        is Routing.Wear -> wearByName(route.objectName, route.slot)
        is Routing.Adjust -> adjustWorn(route.direction, route.amount)
        is Routing.TakeOff -> takeOff(route.objectName)
        Routing.WakeWordOn -> { startStandby(); "Listening for my name." }
        Routing.WhoAreYou -> Lines.whoAreYou()
        is Routing.Unknown -> null
    }

    fun confirmPending(yes: Boolean) {
        val route = _state.value.pendingConfirm ?: return
        _state.update { it.copy(pendingConfirm = null) }
        viewModelScope.launch {
            val line = when (route) {
                is Routing.Call -> if (yes) c.systemController.call(route.name) else "Alright, no call."
                is Routing.Message -> if (yes) c.systemController.message(route.name) else "No message then."
                else -> null
            }
            say(line ?: "Okay.", speakIt = true)
        }
    }

    // ---------------- state helpers ----------------

    fun setMotion(motion: Motion) {
        _state.update { it.copy(motion = motion, motionStart = clock) }
        if (motion == Motion.IDLE) return
        emoteJob?.cancel()
        emoteJob = viewModelScope.launch {
            delay(if (motion == Motion.DANCE) 60_000 else 5_000)
            if (_state.value.motion == motion) {
                _state.update { it.copy(motion = if (_state.value.seducing) Motion.IDLE else Motion.IDLE) }
            }
        }
    }

    fun setExpression(expression: Expression, holdMillis: Long = 4500) {
        _state.update { it.copy(expression = expression) }
        emoteJob?.cancel()
        emoteJob = viewModelScope.launch {
            delay(holdMillis)
            if (_state.value.expression == expression) {
                _state.update { it.copy(expression = Expression.SMILE) }
            }
        }
    }

    fun setMood(mood: Mood) {
        moodSetByVoice = true
        _state.update { it.copy(mood = mood) }
        viewModelScope.launch { c.settingsStore.update { p, k -> k.mood(p, mood.ordinal.toString()) } }
    }

    fun setDefaultMood(mood: Mood) {
        viewModelScope.launch {
            c.settingsStore.update { p, k -> k.mood(p, mood.ordinal.toString()) }
            _state.update { it.copy(mood = mood) }
        }
    }

    // ---------------- undress ----------------

    fun undress() {
        _state.update { it.copy(stage = UndressStage.UNDERWEAR_ONLY, dressSlip = 1f) }
        animateSlip(dress = true)
        if (_state.value.seducing) escalateLevel()
    }

    fun fullUndress() {
        _state.update { it.copy(stage = UndressStage.NUDE, dressSlip = 1f, underwearSlip = 1f) }
        animateSlip(dress = true, underwear = true)
    }

    fun dress() {
        _state.update { it.copy(stage = UndressStage.DRESSED, dressSlip = 0f, underwearSlip = 0f) }
    }

    fun undressOneStep() {
        _state.update {
            when (it.stage) {
                UndressStage.DRESSED -> it.copy(stage = UndressStage.ONE_STEP, dressSlip = 1f)
                UndressStage.ONE_STEP -> it.copy(stage = UndressStage.UNDERWEAR_ONLY, underwearSlip = 0f)
                UndressStage.UNDERWEAR_ONLY -> it.copy(stage = UndressStage.NUDE, underwearSlip = 1f)
                UndressStage.NUDE -> it
            }
        }
        animateSlip(dress = _state.value.stage != UndressStage.UNDERWEAR_ONLY)
        animateSlip(underwear = _state.value.stage == UndressStage.UNDERWEAR_ONLY)
    }

    fun dressOneStep() {
        _state.update {
            when (it.stage) {
                UndressStage.NUDE -> it.copy(stage = UndressStage.UNDERWEAR_ONLY, underwearSlip = 0f)
                UndressStage.UNDERWEAR_ONLY -> it.copy(stage = UndressStage.ONE_STEP, underwearSlip = 0f)
                UndressStage.ONE_STEP -> it.copy(stage = UndressStage.DRESSED, dressSlip = 0f)
                UndressStage.DRESSED -> it
            }
        }
    }

    private fun animateSlip(dress: Boolean = false, underwear: Boolean = false) {
        viewModelScope.launch {
            val steps = 24
            for (i in 1..steps) {
                val t = i / steps.toFloat()
                val eased = t * t * (3f - 2f * t)
                _state.update {
                    it.copy(
                        dressSlip = if (dress) eased else it.dressSlip,
                        underwearSlip = if (underwear) eased else it.underwearSlip
                    )
                }
                delay(24)
            }
        }
    }

    // ---------------- seduction ----------------

    fun startSeduce() {
        _state.update { it.copy(seducing = true, seductionLevel = 0.35f, expression = Expression.HALF_SMILE) }
        c.speaker.applyVoice(_state.value.settings.voicePitch, _state.value.settings.voiceSpeed, whisper = true)
        animateSlip()
        viewModelScope.launch {
            delay(9000)
            if (_state.value.seducing && _state.value.stage == UndressStage.DRESSED) {
                undress()
                say("Let me take this off for you…", speakIt = true)
            }
        }
        viewModelScope.launch {
            while (_state.value.seducing) {
                delay(14_000)
                if (_state.value.seducing) say(Lines.seduction.random(), speakIt = true)
            }
        }
    }

    private fun escalateLevel() {
        _state.update { it.copy(seductionLevel = (it.seductionLevel + 0.15f).coerceAtMost(1f)) }
    }

    private fun more() {
        escalateLevel()
        if (_state.value.stage != UndressStage.NUDE) undressOneStep()
    }

    private fun less() {
        _state.update { it.copy(seductionLevel = (it.seductionLevel - 0.15f).coerceAtLeast(0f)) }
    }

    fun stopSeduce() {
        _state.update { it.copy(seducing = false, seductionLevel = 0f) }
        c.speaker.applyVoice(_state.value.settings.voicePitch, _state.value.settings.voiceSpeed, whisper = false)
    }

    // ---------------- wardrobe ----------------

    private suspend fun wearByName(name: String, slot: WearSlot): String {
        val stock = StockWardrobe.byName(name)
        val saved = _state.value.wardrobe.firstOrNull {
            it.name.equals(name, true) || it.displayName.equals(name, true)
        }
        val item = saved ?: stock
        if (item != null) {
            wear(item)
            return Lines.wearLine(item.displayName)
        }
        _state.update { it.copy(busy = true) }
        val result = c.modelFetcher.fetch(c.wardrobeStore, name, slot, name)
        _state.update { it.copy(busy = false) }
        return result.fold(
            onSuccess = { fetched ->
                c.wardrobeStore.add(fetched)
                wear(fetched)
                _state.update { it.copy(adjusting = fetched) }
                "I found a $name — ${Lines.wearLine(name)} You can adjust it if you like."
            },
            onFailure = { e ->
                val fallback = StockWardrobe.byName(name)
                if (fallback != null) {
                    wear(fallback)
                    Lines.wearLine(fallback.displayName)
                } else {
                    "I couldn't find a $name to fetch (${e.message?.take(50)})."
                }
            }
        )
    }

    fun wear(item: WearItem) {
        _state.update { st ->
            val without = st.worn.filterNot { it.slot == item.slot }
            st.copy(worn = without + item)
        }
    }

    fun takeOff(name: String) {
        _state.update { st ->
            st.copy(worn = st.worn.filterNot { it.name.contains(name, true) || it.displayName.contains(name, true) })
        }
    }

    private suspend fun takeOffAndLine(name: String): String {
        takeOff(name)
        return Lines.takeOffLine(name)
    }

    private fun adjustWorn(direction: String, amount: Float): String {
        val target = _state.value.worn.lastOrNull() ?: return "Nothing to adjust."
        val updated = when (direction) {
            "bigger" -> target.copy(scale = (target.scale + amount).coerceAtMost(3f))
            "smaller" -> target.copy(scale = (target.scale - amount).coerceAtLeast(0.3f))
            "up" -> target.copy(offsetY = target.offsetY - amount)
            "down" -> target.copy(offsetY = target.offsetY + amount)
            "left" -> target.copy(offsetX = target.offsetX - amount)
            "right" -> target.copy(offsetX = target.offsetX + amount)
            else -> return "Nothing to adjust."
        }
        _state.update { st -> st.copy(worn = st.worn.map { if (it.id == target.id) updated else it }) }
        if (!updated.builtIn) {
            viewModelScope.launch {
                c.wardrobeStore.updateFit(updated.id, updated.scale, updated.offsetX, updated.offsetY, updated.twist)
            }
        }
        return Lines.adjustLine(direction)
    }

    fun saveFit(item: WearItem) {
        viewModelScope.launch { c.wardrobeStore.updateFit(item.id, item.scale, item.offsetX, item.offsetY, item.twist) }
        toast("Fit saved.")
    }

    fun updateWorn(scale: Float, offsetX: Float, offsetY: Float, twist: Float, target: WearItem) {
        _state.update { st ->
            st.copy(worn = st.worn.map {
                if (it.slot == target.slot) it.copy(scale = scale, offsetX = offsetX, offsetY = offsetY, twist = twist) else it
            })
        }
    }

    fun setAdjusting(item: WearItem?) = _state.update { it.copy(adjusting = item) }

    fun fetchWear(name: String, slot: WearSlot) {
        if (name.isBlank()) return
        viewModelScope.launch {
            toast("Looking for a $name…")
            _state.update { it.copy(busy = true) }
            val result = c.modelFetcher.fetch(c.wardrobeStore, name, slot, name)
            _state.update { it.copy(busy = false) }
            result.onSuccess { item -> c.wardrobeStore.add(item); wear(item); _state.update { it.copy(adjusting = item) } }
            result.onFailure { toast("Couldn't fetch a $name.") }
        }
    }

    fun removeSaved(item: WearItem) {
        viewModelScope.launch { c.wardrobeStore.remove(item.id) }
        takeOff(item.name)
    }

    // ---------------- settings ----------------

    fun setHair(i: Int) = save { p, k -> k.hair(p, i) }
    fun setSkin(i: Int) = save { p, k -> k.skin(p, i) }
    fun setRoom(i: Int) = save { p, k -> k.room(p, i) }
    fun setOutfit(o: Outfit) = save { p, k -> k.outfit(p, o.ordinal) }
    fun setUnderwearStyle(u: UnderwearStyle) = save { p, k -> k.underwear(p, u.ordinal) }
    fun setPitch(v: Float) = save { p, k -> k.pitch(p, v) }
    fun setSpeed(v: Float) = save { p, k -> k.speed(p, v) }
    fun setIntensity(v: Float) = save { p, k -> k.intensity(p, v) }
    fun setDanceSpeed(v: Float) = save { p, k -> k.danceSpeed(p, v) }
    fun setReact(v: Boolean) = save { p, k -> k.reacts(p, v) }
    fun setWake(v: Boolean) {
        save { p, k -> k.wake(p, v) }
        if (v) startStandby() else stopStandby()
    }

    fun setOutfitColour(i: Int) { viewModelScope.launch { c.lookStore.setOutfit(i) } }
    fun setUnderwearColour(i: Int) { viewModelScope.launch { c.lookStore.setUnderwear(i) } }

    private fun save(block: (androidx.datastore.preferences.core.MutablePreferences, com.aibuilt.buildthecompleteappmeeraexactl.data.local.SettingsStore.Keys) -> Unit) {
        viewModelScope.launch { c.settingsStore.update { p, k -> block(p, k) } }
    }

    // ---------------- API screen ----------------

    fun saveApi(address: String, key: String, model: String, prompt: String, temperature: Float) {
        viewModelScope.launch {
            c.settingsStore.update { p, k ->
                k.apiAddress(p, address.trim())
                k.apiKey(p, key.trim())
                k.apiModel(p, model.trim().ifBlank { "gpt-4o-mini" })
                k.systemPrompt(p, prompt.trim().ifBlank { AppSettings.DEFAULT_PROMPT })
                k.temperature(p, temperature.coerceIn(0f, 2f))
            }
            toast("Saved.")
        }
    }

    fun saveModelSiteKey(key: String) {
        viewModelScope.launch { c.settingsStore.update { p, k -> k.modelSiteKey(p, key.trim()) } }
    }

    fun testConnection(address: String, key: String, model: String, temperature: Float) {
        _state.update { it.copy(testingConnection = true, connection = null) }
        viewModelScope.launch {
            val probe = _state.value.settings.copy(
                apiAddress = address.trim(),
                apiKey = key.trim(),
                apiModel = model.trim(),
                temperature = temperature
            )
            val result = c.apiClient.test(probe)
            _state.update { it.copy(testingConnection = false, connection = result) }
        }
    }

    // ---------------- dance ----------------

    fun danceToSong(uri: android.net.Uri) {
        c.beatEngine.setTempo(112f * _state.value.settings.danceSpeed)
        c.beatEngine.startSong(uri)
        _state.update { it.copy(danceMode = "SONG") }
        setMotion(Motion.DANCE)
        viewModelScope.launch { say("Ooh, I like this one. Watch me.", speakIt = true) }
    }

    fun danceToMic() {
        c.beatEngine.setTempo(112f * _state.value.settings.danceSpeed)
        c.beatEngine.startMic()
        _state.update { it.copy(danceMode = "MIC") }
        setMotion(Motion.DANCE)
        viewModelScope.launch { say("Listening to the room — let's move.", speakIt = true) }
    }

    fun stopDance() {
        c.beatEngine.stop()
        _state.update { it.copy(danceMode = "OFF", motion = Motion.IDLE) }
    }

    fun singCurrent() {
        viewModelScope.launch {
            val lines = listOf(
                "I'm singing just for you… la la la.",
                "Mmm, da da dee — can you hear me?",
                "This one's yours: la-la-laa."
            )
            setMotion(Motion.DANCE)
            say(lines.random(), speakIt = true)
        }
    }

    // ---------------- misc ----------------

    fun onDanceSpeedChange(v: Float) {
        setDanceSpeed(v)
        c.beatEngine.setTempo(112f * v)
    }

    fun quickSay(text: String) = submit(text)
}
