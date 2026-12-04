# Tasks

[English](README.md) · **Česky**

Správce úkolů pro Android, který funguje offline. Ukázka kódu: Kotlin, Jetpack
Compose, Navigation 3, Room a WorkManager.

<p>
  <img src="docs/screenshots/task-list.png" width="190" alt="Seznam úkolů">
  <img src="docs/screenshots/task-detail.png" width="190" alt="Detail úkolu">
  <img src="docs/screenshots/task-edit.png" width="190" alt="Úprava úkolu">
  <img src="docs/screenshots/task-list-dark.png" width="190" alt="Seznam úkolů v tmavém motivu">
</p>

Je to malá aplikace se strukturou velké. Každá feature má veřejný modul `api`
a soukromý modul `impl`, obecný kód je v `:core`. Na aplikaci této velikosti je
to víc modulů, než je nutné; kód uvnitř modulů je naopak co nejjednodušší.

Skutečný server neexistuje. Zastupuje ho jeden OkHttp interceptor, takže každý
požadavek dál prochází přes Retrofit, serializaci, auth interceptor a mapování
chyb.

## Spuštění

Otevřete projekt v Android Studiu a spusťte `app`, nebo:

```bash
./gradlew installDebug
```

Přihlaste se demo účtem, který je uvedený na přihlašovací obrazovce:
`demo@tasks.example`, heslo `tasks1234`.

V **Nastavení → Nástroje pro vývojáře** se nastavuje zpoždění simulovaného
serveru (0 ms, 500 ms, 2 s) a jeho chyba (bez připojení, chyba serveru,
vypršelé přihlášení). Je to nejrychlejší cesta, jak vidět stavy načítání,
offline a chyby a co se stane, když přihlášení vyprší.

## Co aplikace umí

- Úkoly s hledáním, filtrem a řazením; kategorie; vytvoření, úprava a smazání.
- Funguje offline. Změna se nejdřív uloží do Room a na pozadí ji odešle
  WorkManager. Konflikt rozhoduje verze úkolu na serveru.
- Onboarding a přihlášení. Token relace je šifrovaný klíčem z Android
  Keystore.
- Tři záložky, každá s vlastním back stackem; na telefonu spodní lišta, na
  širokém okně navigation rail.
- Světlý a tmavý motiv, angličtina a čeština, edge to edge, predictive back.

## Kde začít číst

| Téma | Soubor |
|---|---|
| Synchronizace: odeslání, konflikty, stažení | [`TaskRepositoryImpl`](feature/tasks/impl/src/main/kotlin/com/sample/tasks/feature/tasks/data/TaskRepositoryImpl.kt) |
| Dotazy v Room a transakce synchronizace | [`TaskDao`](feature/tasks/impl/src/main/kotlin/com/sample/tasks/feature/tasks/data/local/TaskDao.kt) |
| Synchronizace na pozadí | [`SyncTasksWorker`](feature/tasks/impl/src/main/kotlin/com/sample/tasks/feature/tasks/data/sync/SyncTasksWorker.kt) |
| Prezentační vzor | [`MviViewModel`](core/presentation/src/main/kotlin/com/sample/tasks/core/presentation/mvi/MviViewModel.kt), [`TaskListViewModel`](feature/tasks/impl/src/main/kotlin/com/sample/tasks/feature/tasks/presentation/tasklist/TaskListViewModel.kt) |
| Záložky a back stacky | [`Navigator`](core/presentation/src/main/kotlin/com/sample/tasks/core/presentation/navigation/Navigator.kt), [`TasksApp`](app/src/main/kotlin/com/sample/tasks/TasksApp.kt) |
| Šifrování tokenu relace | [`AndroidKeystoreTokenCipher`](feature/auth/impl/src/main/kotlin/com/sample/tasks/feature/auth/data/local/AndroidKeystoreTokenCipher.kt) |
| Převod HTTP chyb na doménové | [`safeApiCall`](core/network/src/main/kotlin/com/sample/tasks/core/network/SafeApiCall.kt), [`AuthInterceptor`](core/network/src/main/kotlin/com/sample/tasks/core/network/AuthInterceptor.kt) |
| Simulovaný server | [`FakeBackendInterceptor`](fakebackend/src/main/kotlin/com/sample/tasks/fakebackend/FakeBackendInterceptor.kt) |

## Architektura

### Moduly

```mermaid
graph TD
    app[":app"] --> impl["feature impl"]
    app --> api
    app --> core
    app --> service
    app --> fakebackend
    impl --> api["feature api"]
    impl --> core[":core:*"]
    impl -. jiné features .-> api
    api --> domain[":core:domain"]
    core --> domain
    service[":service"] --> domain
    fakebackend[":fakebackend"] --> devtoolsApi[":feature:devtools:api"]
```

| Modul | Obsah |
|---|---|
| `:app` | composition root: `Application`, `MainActivity`, záložky, start Koinu |
| `:core:domain` | čistý Kotlin: `DataResult`, `DomainException`, rozhraní, která může potřebovat kterýkoli modul |
| `:core:presentation` | `MviViewModel`, `Navigator`, motiv, komponenty `App*` |
| `:core:network` | OkHttp, Retrofit, `safeApiCall`, `AuthInterceptor` |
| `:core:system` | systémové služby Androidu za rozhraními |
| `:core:testing` | pomůcky sdílené unit testy modulů |
| `:service` | analytika a hlášení pádů za rozhraními |
| `:feature:auth`, `tasks`, `settings`, `devtools` | každá jeden modul `api` a jeden `impl` |
| `:feature:example` | šablona pro nové features a obrazovky, není součástí aplikace |
| `:fakebackend` | simulovaný server |
| `build-logic` | convention pluginy |

- Na modulu `impl` závisí jen `:app`. Feature, která potřebuje jinou feature,
  používá její `api`: navigační klíč nebo malé rozhraní, například
  `SessionRepository`.
- Když se má feature zapojit do něčeho, co vlastní jiná feature, vlastník
  vyhlásí rozhraní a ostatní zaregistrují implementace v Koinu. Odhlášení
  zavolá každý `SignOutCleanup`; `:app` posbírá obrazovky všech features přes
  `EntryProviderInstaller`.
- Uvnitř modulu `impl` jsou balíčky `presentation`, `domain`, `data` a `di`.
  `:core:domain` je čistě kotlinový modul, takže Android z něj drží venku už
  build.

### Prezentační vrstva

Jednosměrný tok dat se třemi typy na obrazovku: **State** (neměnná data class,
která popisuje všechno na obrazovce), **Intent** (co uživatel udělal) a
**Effect** (jednorázový pokyn pro UI, například navigace nebo snackbar).

- Composable obrazovky bere jen `(state, onIntent)`, takže má preview a testuje
  se bez ViewModelu.
- Načítání, data, prázdný stav, žádné výsledky a chyba jsou jedno sealed pole
  `content`, takže nikdy nemohou platit dva stavy najednou.
- Data z repozitářů vstupují do State přes
  `combine(...).stateIn(WhileSubscribed(5_000))`, nikdy sbíráním v `init`.
- Navigace je Navigation 3. Jeden `Navigator` vlastní kořenový stack a jeden
  stack na záložku. Který flow se zobrazí (onboarding, přihlášení, nebo
  záložky), se řídí uloženým stavem, takže odhlášení nebo odpověď 401 skončí
  na přihlašovací obrazovce odkudkoli.

Google doporučuje modelovat jako State i jednorázové události. Tady Effecty
zůstávají, protože dávají každé akci uživatele jednu cestu přes ViewModel.
Bezpečné jsou díky dvěma pravidlům: Effecty jdou přes bufferovaný `Channel`,
takže Effect odeslaný ve chvíli, kdy obrazovka není vidět, na ni počká;
a výsledek, který se nesmí ztratit (přihlášeno, uloženo, relace skončila), je
State.

### Data a synchronizace

Repozitář je jediný zdroj pravdy a UI ho jen pozoruje.

| Pravidlo | Proč |
|---|---|
| Lokální změna se uloží do Room jako čekající a naplánuje se synchronizace | UI reaguje hned a funguje offline |
| Id vznikají na zařízení; každý zápis je `PUT` nebo `DELETE` na toto id | opakování požadavku po ztracené odpovědi nic nezmění |
| Každý zápis nese verzi ze serveru, ze které vycházel; při 409 vyhrává kopie ze serveru a detail úkolu to oznámí | o tom, kdo je novější, nerozhodují hodiny zařízení |
| Server přijme starší verzi od relace, která zapsala tu aktuální | ztracená odpověď není konflikt, ani když se úkol před opakováním znovu upravil |
| Úkol je synchronizovaný, jen pokud se během odesílání nezměnil | úprava během odesílání se neztratí |
| Stažená data nahrazují jen synchronizované řádky; čekající a neúspěšné zůstávají | neodeslaná práce přežije obnovení |
| Výpadek připojení nebo chybu serveru zopakuje WorkManager; vypršelá relace relaci ukončí; odmítnutý úkol se označí jako neúspěšný a ostatní pokračují | jeden špatný úkol nezablokuje frontu |
| Běží vždy jen jedna synchronizace a opakuje se, dokud něco čeká | změna uložená během synchronizace se neztratí |

Chyby procházejí vrstvami jedním způsobem: remote data source převede chyby
knihoven a HTTP na `DomainException` (`safeApiCall`), repozitář z ní udělá
`DataResult` (`resultOf`) a ViewModel ho zpracuje přes `when`.

Úkoly a kategorie jsou v Room, nastavení v typovaném DataStore, relace
v souboru Preferences DataStore, který je vyřazený ze zálohy.

## Nová feature nebo obrazovka

`feature/example` je minimální funkční feature, která se překládá a testuje
s ostatními, takže nemůže zastarat. Dva krátké shell skripty ji zkopírují
a přejmenují, takže každá feature i obrazovka začíná stejným tvarem:

```bash
./create_feature.sh notes
```

```bash
./create_screen.sh tasks TaskHistory
```

První vytvoří `feature/notes` s moduly `api` a `impl` a přidá je do
`settings.gradle.kts`. Druhý přidá obrazovku do existující feature: klíč,
State, Intent, Effect, ViewModel, Screen a Entry, model s repozitářem a data
source, texty v obou jazycích a test ViewModelu. Oba vypíšou, co zbývá zapojit
ručně.

## Testy a CI

```bash
./gradlew ktlintCheck lintDebug test
```

Všechny testy běží na JVM, takže je CI spouští všechny:

- ViewModely (start aplikace, seznam úkolů, úprava úkolu, přihlášení) s ručně
  psanými fakes.
- Synchronizace proti Room v paměti: neúspěšná synchronizace zachová uložená
  data, úprava během odesílání se odešle znovu, konflikt nahradí lokální
  úkol, úkol smazaný na serveru zmizí.
- DAO, worker a Compose UI test seznamu úkolů na Robolectricu.
- Úložiště relace s falešnou šifrou: token se ukládá šifrovaný a token, který
  nejde dešifrovat, se čte jako odhlášení.
- Repozitáře pro odhlášení a remote config, Navigator, use casy, mappery,
  mapování síťových chyb, simulovaný server.
- Jeden test, který zavolá `verify()` na celý Koin graf. Koin je zvolený,
  protože nepotřebuje generování kódu a jeho moduly se čtou jako obyčejný
  Kotlin; díky tomuto testu spadne parametr konstruktoru bez definice už
  v CI, ne až za běhu.

GitHub Actions spouští ktlint, Android lint s varováními jako chybami, testy
a debug i release build při každém pull requestu a každém pushi do `main`.
Release build běží s R8 a zmenšováním resources; není podepsaný.

End-to-end flow pro [Maestro](https://maestro.dev) se přihlásí, přidá úkol
a počká, až se synchronizuje: `maestro test maestro/add_task.yaml`.

## Technologie

Kotlin, coroutines a Flow · Jetpack Compose, Material 3, Navigation 3 · Room,
DataStore, WorkManager · Retrofit, OkHttp, kotlinx.serialization · Koin,
Timber · JUnit, Turbine, Robolectric, Maestro · Gradle convention pluginy
a version catalog.

Minimální SDK 26, target SDK 37.

Font [Inter](https://rsms.me/inter/) je přibalený pod licencí
[SIL Open Font License](docs/licenses/Inter-OFL.txt).
