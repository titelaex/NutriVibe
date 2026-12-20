package com.unitbv.fmi.fitnessapp.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.unitbv.fmi.fitnessapp.data.repository.MealRepository
import com.unitbv.fmi.fitnessapp.data.repository.Product
import com.unitbv.fmi.fitnessapp.data.repository.ProductRepository
import com.unitbv.fmi.fitnessapp.data.repository.ProfileRepository
import com.unitbv.fmi.fitnessapp.data.repository.SyncStatus
import com.unitbv.fmi.fitnessapp.data.repository.safeCall
import com.unitbv.fmi.fitnessapp.logic.StreakCalculator
import com.unitbv.fmi.fitnessapp.logic.Validators
import com.unitbv.fmi.fitnessapp.models.Meal
import com.unitbv.fmi.fitnessapp.models.MealType
import com.unitbv.fmi.fitnessapp.models.UserStats
import com.unitbv.fmi.fitnessapp.ui.common.appContainer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.UUID

/** Formularul dialogului "Adaugă/Editează masă" - tinut in ViewModel ca sa supravietuiasca rotirii. */
data class MealForm(
    val editingId: String? = null,
    val name: String = "",
    val grams: String = "",
    val calories: String = "",
    val protein: String = "",
    val carbs: String = "",
    val fats: String = "",
    val type: String = MealType.LUNCH,
    val errors: Map<String, String> = emptyMap(),
    /** produsul scanat: la schimbarea gramajului, caloriile si macro-urile se recalculeaza */
    val product: Product? = null,
    val isScanning: Boolean = false,
    val isLookingUpProduct: Boolean = false,
    val scanError: String? = null
) {
    val isEditing get() = editingId != null

    /** Completeaza valorile din produs pentru gramajul curent (implicit 100 g). */
    fun withProduct(product: Product): MealForm {
        val g = grams.trim().toIntOrNull()?.takeIf { it > 0 } ?: 100
        return copy(
            product = product,
            name = product.name,
            grams = g.toString(),
            calories = product.caloriesFor(g).toString(),
            protein = product.proteinFor(g).toString(),
            carbs = product.carbsFor(g).toString(),
            fats = product.fatsFor(g).toString(),
            isLookingUpProduct = false,
            scanError = null
        )
    }

    /** La modificarea gramajului unui produs scanat, recalculam restul valorilor. */
    fun withGrams(value: String): MealForm {
        val p = product ?: return copy(grams = value)
        val g = value.trim().toIntOrNull() ?: return copy(grams = value)
        return copy(
            grams = value,
            calories = p.caloriesFor(g).toString(),
            protein = p.proteinFor(g).toString(),
            carbs = p.carbsFor(g).toString(),
            fats = p.fatsFor(g).toString()
        )
    }
}

data class DashboardUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val selectedDate: LocalDate = LocalDate.now(),
    val dates: List<LocalDate> = emptyList(),
    val meals: List<Meal> = emptyList(),
    val profile: UserStats? = null,
    val mealForm: MealForm? = null
) {
    // valori derivate din stare (calculate, nu stocate separat -> nu pot fi desincronizate)
    val consumedCalories get() = meals.sumOf { it.calories }
    val goalCalories get() = profile?.dailyCalories?.takeIf { it > 0 } ?: 2000
    val progress get() = consumedCalories.toFloat() / goalCalories
    val totalProtein get() = meals.sumOf { it.protein }
    val totalCarbs get() = meals.sumOf { it.carbs }
    val totalFats get() = meals.sumOf { it.fats }
    val isTodayGoalMet get() = profile?.lastStreakDate == LocalDate.now().toString()
}

sealed interface DashboardEvent {
    data class ShowMessage(val message: String) : DashboardEvent
    data class MealDeleted(val meal: Meal) : DashboardEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val mealRepository: MealRepository,
    private val profileRepository: ProfileRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val selectedDate = MutableStateFlow(LocalDate.now())
    private val isRefreshing = MutableStateFlow(false)
    private val mealForm = MutableStateFlow<MealForm?>(null)

    // flatMapLatest: cand se schimba ziua, se anuleaza observarea zilei vechi si incepe cea noua
    private val mealsForSelectedDate = selectedDate.flatMapLatest { mealRepository.observeMeals(it) }
    private val profile = profileRepository.observeProfile()

    /**
     * Starea UI = combinatia fluxurilor din Room + starea locala a ecranului.
     * stateIn(WhileSubscribed(5000)): fluxurile raman active 5s dupa ce UI-ul nu mai asculta
     * (ex. in timpul rotirii), deci nu se reface interogarea la fiecare rotire.
     */
    val uiState: StateFlow<DashboardUiState> = combine(
        selectedDate, mealsForSelectedDate, profile, isRefreshing, mealForm
    ) { date, meals, profile, refreshing, form ->
        DashboardUiState(
            isLoading = false,
            isRefreshing = refreshing,
            selectedDate = date,
            dates = lastSevenDays(),
            meals = meals,
            profile = profile,
            mealForm = form
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState(dates = lastSevenDays()))

    private val _events = Channel<DashboardEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        refresh()
        observeStreak()
    }

    fun onDateSelected(date: LocalDate) {
        if (date == selectedDate.value) return
        selectedDate.value = date
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            profileRepository.refresh()
            mealRepository.refresh(selectedDate.value).onFailure {
                _events.send(DashboardEvent.ShowMessage("Nu s-au putut sincroniza mesele. Afișăm datele locale."))
            }
            isRefreshing.value = false
        }
    }

    // ---- dialog masa ----

    fun onAddMealClick() { mealForm.value = MealForm() }

    fun onEditMealClick(meal: Meal) {
        mealForm.value = MealForm(
            editingId = meal.id, name = meal.name, grams = meal.grams.toString(),
            calories = meal.calories.toString(), protein = meal.protein.toString(),
            carbs = meal.carbs.toString(), fats = meal.fats.toString(), type = meal.type
        )
    }

    fun onDismissMealForm() { mealForm.value = null }

    fun onMealFormChange(transform: (MealForm) -> MealForm) =
        mealForm.update { form -> form?.let { transform(it).copy(errors = emptyMap()) } }

    // ---- Scanare cod de bare (CameraX + ML Kit in UI, cautarea produsului pe serverul Ktor) ----

    fun onScanClick() = mealForm.update { it?.copy(isScanning = true, scanError = null) }

    fun onScanDismiss() = mealForm.update { it?.copy(isScanning = false) }

    fun onBarcodeScanned(barcode: String) {
        mealForm.update { it?.copy(isScanning = false, isLookingUpProduct = true, scanError = null) }
        viewModelScope.launch {
            safeCall { productRepository.getByBarcode(barcode) }
                .onSuccess { product -> mealForm.update { it?.withProduct(product) } }
                .onFailure { e ->
                    mealForm.update {
                        it?.copy(isLookingUpProduct = false, scanError = e.message ?: "Produsul nu a putut fi încărcat.")
                    }
                }
        }
    }

    fun onSaveMeal() {
        val form = mealForm.value ?: return
        val errors = buildMap {
            Validators.required(form.name, "Numele mesei")?.let { put("name", it) }
            Validators.intInRange(form.calories, 0..10_000, "Caloriile")?.let { put("calories", it) }
            Validators.optionalNonNegativeInt(form.grams)?.let { put("grams", it) }
            Validators.optionalNonNegativeInt(form.protein, 1_000)?.let { put("protein", it) }
            Validators.optionalNonNegativeInt(form.carbs, 1_000)?.let { put("carbs", it) }
            Validators.optionalNonNegativeInt(form.fats, 1_000)?.let { put("fats", it) }
        }
        if (errors.isNotEmpty()) {
            mealForm.value = form.copy(errors = errors)
            return
        }
        val date = selectedDate.value
        val existing = uiState.value.meals.firstOrNull { it.id == form.editingId }
        val meal = Meal(
            id = form.editingId ?: UUID.randomUUID().toString(),
            name = form.name.trim(),
            grams = form.grams.toIntOrZero(),
            calories = form.calories.toIntOrZero(),
            protein = form.protein.toIntOrZero(),
            carbs = form.carbs.toIntOrZero(),
            fats = form.fats.toIntOrZero(),
            type = form.type,
            date = date.toString(),
            timestamp = existing?.timestamp
                ?: date.atTime(LocalTime.now()).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        mealForm.value = null
        viewModelScope.launch {
            safeCall { mealRepository.saveMeal(meal) }
                .onSuccess { if (it == SyncStatus.LOCAL_ONLY) _events.send(DashboardEvent.ShowMessage("Salvată pe telefon. Se sincronizează când revii online.")) }
                .onFailure { _events.send(DashboardEvent.ShowMessage("Nu am putut salva masa.")) }
        }
    }

    fun onDeleteMeal(meal: Meal) {
        viewModelScope.launch {
            safeCall { mealRepository.deleteMeal(meal) }
                .onSuccess { _events.send(DashboardEvent.MealDeleted(meal)) }
                .onFailure { _events.send(DashboardEvent.ShowMessage("Nu am putut șterge masa.")) }
        }
    }

    fun onUndoDelete(meal: Meal) {
        viewModelScope.launch { safeCall { mealRepository.saveMeal(meal) } }
    }

    /** Actualizeaza streak-ul cand se schimba mesele de AZI sau profilul. */
    private fun observeStreak() {
        viewModelScope.launch {
            combine(mealRepository.observeMeals(LocalDate.now()), profile) { meals, profile -> meals to profile }
                .collect { (meals, profile) ->
                    if (profile == null) return@collect
                    val updated = StreakCalculator.update(
                        current = StreakCalculator.Streak(profile.calorieStreak, profile.lastStreakDate),
                        consumedToday = meals.sumOf { it.calories },
                        goal = profile.dailyCalories,
                        today = LocalDate.now()
                    ) ?: return@collect
                    safeCall {
                        profileRepository.updateProfile(profile.copy(calorieStreak = updated.count, lastStreakDate = updated.lastDate))
                    }
                }
        }
    }

    private fun lastSevenDays(): List<LocalDate> {
        val today = LocalDate.now()
        return (6 downTo 0).map { today.minusDays(it.toLong()) }
    }

    private fun String.toIntOrZero() = trim().toIntOrNull() ?: 0

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val c = appContainer()
                DashboardViewModel(c.mealRepository, c.profileRepository, c.productRepository)
            }
        }
    }
}
