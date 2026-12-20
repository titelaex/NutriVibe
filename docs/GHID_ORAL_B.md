# Ghid pentru susținerea orală – Persoana B

Criterii susținute: **1 UI**, **2 Stabilitate**, **3 MVVM/UDF**, **4 Navigație**, **5 Room**.

## Unde e fiecare lucru în cod

| Criteriu | Fișiere de arătat |
|---|---|
| 3 MVVM / UDF | `ui/dashboard/DashboardViewModel.kt` (combine + stateIn), `ui/login/LoginViewModel.kt` (MutableStateFlow privat, Channel de evenimente), `ui/common/ObserveAsEvents.kt` |
| 5 Room | `data/local/AppDatabase.kt`, `data/local/dao/MealDao.kt`, `data/local/entity/MealEntity.kt`, `data/repository/MealRepository.kt` |
| 4 Navigație | `navigation/Routes.kt` (rute `@Serializable`), `navigation/NavGraph.kt` (popUpTo, launchSingleTop), `ui/recipedetail/RecipeDetailViewModel.kt` (`toRoute<RecipeDetail>()`) |
| 1 UI | `ui/theme/Theme.kt` (`nutriColors`, light/dark), `ui/common/StateViews.kt` (Empty/Loading/Offline), `GridCells.Adaptive` în `RecipesScreen.kt`, `NavigationSuiteScaffold` în `NavGraph.kt` |
| 2 Stabilitate | `logic/Validators.kt` + `ui/common/FormFields.kt` (isError + supportingText), `data/NetworkMonitor.kt`, `data/repository/Results.kt` (`safeCall`, `SyncStatus`) |
| DI | `di/AppContainer.kt`, `NutriVibeApp.kt`, factory-urile `companion object { val Factory }` din fiecare ViewModel |

## Fluxul complet (de știut pe de rost)

Adăugare masă: `DashboardScreen` (click Salvează) → `DashboardViewModel.onSaveMeal()` validează → `MealRepository.saveMeal()` → `MealDao.upsert(synced=false)` → Room re-emite `observeMealsForDate` → `combine` produce un nou `DashboardUiState` → `collectAsStateWithLifecycle` → recompoziție. Apoi repository-ul trimite masa la server; dacă reușește, o marchează `synced=true`, altfel ViewModel-ul trimite un `ShowMessage` („se sincronizează când revii online”).

## Întrebări probabile și răspunsuri scurte

**De ce supraviețuiește ViewModel-ul rotirii?** La rotire Activity-ul e distrus și recreat, dar `ViewModelStore` este păstrat (prin `onRetainNonConfigurationInstance`). ViewModel-ul e distrus doar când ecranul iese definitiv (pop din stivă sau `finish()`), moment în care se apelează `onCleared()` și se anulează `viewModelScope`.

**Ce e UDF și unde e definită starea?** Starea curge într-un singur sens (ViewModel → UI), evenimentele în sens invers (UI → ViewModel prin funcții `onX()`). Starea e definită în clasele `XUiState` (data class imutabile), ținute în `MutableStateFlow` privat și expuse ca `StateFlow` public read-only.

**StateFlow vs Flow vs collectAsStateWithLifecycle?** `Flow` e rece: pornește la fiecare colectare. `StateFlow` e cald, are mereu o valoare curentă și o dă imediat noilor colectori. `stateIn(...)` transformă un Flow în StateFlow. `collectAsStateWithLifecycle` colectează doar cât ecranul e cel puțin STARTED (oprește colectarea în fundal, economisește resurse).

**De ce `WhileSubscribed(5000)`?** Fluxurile din Room rămân active încă 5 s după ce UI-ul nu mai ascultă; la o rotire (care durează < 5 s) nu se reface interogarea.

**De ce Channel pentru evenimente și nu StateFlow?** Un Snackbar sau o navigare trebuie consumate o singură dată; dacă ar fi în stare, s-ar repeta la recompoziție/rotire.

**Ce face fiecare adnotare Room?** `@Entity` = tabel; `@PrimaryKey` = cheie primară; `@ColumnInfo` = numele coloanei; `@Index` = index pentru interogări rapide; `@Dao` = interfață de acces; `@Query` = SQL verificat la compilare; `@Upsert` = insert sau update; `@Insert(onConflict=IGNORE)`, `@Update`, `@Delete`; `@Transaction` = operații atomice; `@Database` = lista entităților + versiune. Codul e generat de **KSP** la compilare.

**De ce `Flow` în DAO?** Room urmărește tabelele din query și re-emite automat rezultatul la orice modificare → UI-ul se actualizează singur, fără refresh manual. Funcțiile `suspend` rulează pe un thread de fundal (Room le mută singur).

**Ce înseamnă offline-first / sursa unică de adevăr?** UI-ul citește doar din Room. Rețeaua doar actualizează Room. Dacă nu e internet, aplicația merge cu datele locale.

**popUpTo / inclusive / launchSingleTop?** `popUpTo<Login>` scoate din stivă tot până la Login; `inclusive = true` îl scoate și pe Login → după login, Back iese din aplicație. `launchSingleTop` nu pune a doua oară același ecran dacă e deja în vârf. `saveState/restoreState` păstrează starea fiecărui tab la comutare.

**Cum se transmite un argument type-safe?** `navController.navigate(RecipeDetail(recipeId = id))`; în ViewModel: `savedStateHandle.toRoute<RecipeDetail>().recipeId`. Compilatorul verifică tipul; nu există chei string.

**De ce ViewModel-ul nu primește NavController?** NavController e legat de UI/Activity; dacă l-ar ține ViewModel-ul (care trăiește mai mult), ar fi memory leak. ViewModel-ul emite un eveniment, iar graful de navigație decide.

**Unde sunt apelurile asincrone?** În `viewModelScope.launch { ... }` din ViewModel-uri; funcțiile `suspend` din repository/DAO; rețeaua pe `Dispatchers.IO` (`HttpHelper`), parsarea JSON pe `Dispatchers.Default`.

**De ce `safeCall` și nu `runCatching`?** `runCatching` prinde și `CancellationException`, deci ar „înghiți” anularea corutinei când ViewModel-ul e distrus.

**De ce AGP 9.0.0 și nu cel mai nou?** Android Studio 2025.3.1 suportă cel mult AGP 9.0.0, iar plugin-ul lui de Kotlin e 2.2.20. Versiunile cele mai noi de Compose, core, lifecycle și navigation cer AGP 9.1+ (scrie în `aar-metadata.properties` din fiecare bibliotecă). Kotlin 2.5 și Firebase BOM 35 (compilat cu Kotlin 2.4) au metadate pe care IDE-ul nu le poate citi, pentru că un compilator Kotlin citește metadate cel mult cu o versiune mai noi. De aceea am ales ultima versiune a fiecărei biblioteci compatibilă cu acest IDE:
- Kotlin 2.2.21
- Compose BOM 2026.06.01
- core 1.18.0
- lifecycle 2.10.0
- navigation 2.9.8
- Firebase BOM 34.19.0
- `compileSdk` 36.1

După actualizarea Android Studio se pot ridica înapoi.

## De împărțit cu Student A

- `data/repository/AuthRepository.kt` a fost creat ca să scoatem Firebase din ecrane; e pe criteriul 7 (A) – A trebuie să-l poată explica.
- `data/remote/firestore/*` și `data/remote/ExerciseDataSource.kt` sunt implementări temporare. A le înlocuiește cu Retrofit către Ktor: implementează interfețele din `data/remote/RemoteDataSources.kt` și schimbă o linie în `AppContainer`.
- `logic/FitnessCalculator.kt` se mută pe server (A).
