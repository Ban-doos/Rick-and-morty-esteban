# Rick & Morty API — Architecture du projet Android

## 1. L'application

Application Android en **Kotlin** et **Jetpack Compose** qui consomme l'[API publique Rick and Morty](https://rickandmortyapi.com/documentation/#rest). Elle affiche :
- la liste paginée des personnages ;
- le détail d'un personnage, avec la carte de sa location ;
- le détail d'une location : nom, type, dimension et liste de ses résidents.

Toucher la carte d'une location fait vibrer l'appareil.

| Rôle | Bibliothèque |
|---|---|
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation3 (`NavDisplay`) |
| Injection de dépendances | Koin |
| Réseau | Ktor + kotlinx.serialization |
| Base locale | Room (KSP) |
| Préférences (pagination) | DataStore |
| Images | Coil 3 |

Tout le code est dans le module `:app`, sous le package `org.mathieu.cleanrmapi`. Toutes les versions de ces bibliothèques sont déclarées à un seul endroit, le catalogue `gradle/libs.versions.toml`.

---

## 2. Architecture

Le projet suit une architecture en couches (Clean Architecture). Chaque couche a une seule responsabilité, et les dépendances vont toujours **vers le domaine**.

```
        ┌──────────────────────────────────────────────┐
        │  ui            écrans Compose, ViewModels,   │
        │  presentation  contrats de navigation        │
        └──────────────────────┬───────────────────────┘
                               │ dépend de
                               ▼
        ┌──────────────────────────────────────────────┐
        │  domain   modèles, interfaces des repositories│
        │           et des Managers, use cases          │
        │           (Kotlin pur, aucun import Android)  │
        └──────────────────────▲───────────────────────┘
                               ┆ implémente (inversion de dépendance)
        ┌──────────────────────┴───────────────────────┐
        │  data     API Ktor, base Room, DataStore,    │
        │           implémentations des repositories   │
        │           et des Managers                    │
        └──────────────────────────────────────────────┘

        di/  assemble le tout avec Koin (seul endroit qui connaît data ET domain)
```

- **`domain`** définit *quoi* : `Character`, `Location`, `LocationRepository`, `VibrationManager`. Il ne sait pas si les données viennent du réseau ou d'une base.
- **`data`** définit *comment* : `LocationRepositoryImpl` implémente `LocationRepository` avec Ktor et Room. C'est `data` qui dépend du domaine, et non l'inverse.
- **`ui`** affiche et réagit. Un ViewModel ne connaît que les interfaces du domaine, injectées par Koin. Il ne voit ni Room, ni Ktor, ni le `Vibrator` Android.
- **`presentation`** ne contient que les **contrats de navigation**, comme `CharacterDetailsNavigation`. C'est une sous-partie de la couche UI : un ViewModel exprime une intention (« ouvrir la location ») sans connaître la pile d'écrans.
- **`di`** est le point d'assemblage : `DataModule` relie chaque interface du domaine à son implémentation dans `data`, `DomainModule` déclare les use cases.

---

## 3. Arborescence

À la racine du dépôt :

```
Rick-and-morty-esteban/
├── app/
│   ├── build.gradle.kts      configuration du module, dépendances en régions commentées
│   ├── lint.xml              règles Lint désactivées volontairement (voir la section 9)
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/             le code (arbre ci-dessous)
│       └── res/              ressources : values/ (anglais), values-fr/ (français)
├── docs/NAVIGATION.md        le système de navigation en détail
├── gradle/libs.versions.toml catalogue de toutes les versions
├── CONVENTIONS.md            règles de nommage
└── README.md
```

Dans le module `:app` :

```
org.mathieu.cleanrmapi
├── data/
│   ├── datasources/     LocationDataSource : accès « cache puis réseau » partagé par les repositories
│   ├── extensions/      fonctions d'extension (String.toIdFromUrl, Context.getVibrator)
│   ├── local/           base Room : CharacterDatabase, DAO
│   │   └── objects/     entités Room et leurs mappers (toEntity, toModel, toPreview)
│   ├── managers/        implémentations des Managers (VibrationManagerImpl)
│   ├── remote/          client Ktor et API (CharacterApi, LocationApi)
│   │   └── responses/   objets JSON de l'API (DTO)
│   └── repositories/    implémentations des repositories du domaine
├── di/                  modules Koin (DataModule, DomainModule)
├── domain/
│   ├── managers/        contrats des capacités natives (VibrationManager)
│   ├── models/          modèles métier : character/, location/
│   ├── repositories/    interfaces des repositories
│   └── usecases/        cas d'usage (GetLocationUseCase)
├── presentation/
│   └── navigation/      contrats de navigation, un par écran
└── ui/
    ├── core/            ViewModel de base (MVI), thème, composables réutilisables (LocationCard)
    ├── navigation/      pile d'écrans (AppScopeViewModel, AppRouter, AppNavHost)
    │   └── impl/        implémentation des contrats de navigation
    └── screens/         un dossier par écran : characters/, characterdetails/, locationdetails/
```

---

## 4. Le parcours d'un écran (MVI)

Chaque écran suit la même forme : **Screen + ViewModel + State**.
- **Screen** : il collecte le state, l'affiche et transmet les actions de l'utilisateur.
- **ViewModel** : il hérite de `ui/core/ViewModel`, détient le state et expose les actions.
- **State** : une `data class` qui décrit ce qui est affiché.

Les « intents » du MVI sont les **méthodes d'action du ViewModel**, nommées d'après le geste de l'utilisateur : `onLocationClicked()`, `onBackClicked()`. Il n'y a pas de classe `Intent` séparée.

Exemple de bout en bout : ouvrir une location depuis la fiche d'un personnage.

```
CharacterDetailsScreen        clic sur LocationCard
  → CharacterDetailsViewModel.onLocationClicked()
      → VibrationManager.vibrate()                       (capacité native)
      → CharacterDetailsNavigation.showLocationDetails(id) (intention de navigation)
          → AppRouter.push(LocationDetailsScreen(id))     (la pile change, NavDisplay affiche l'écran)

LocationDetailsScreen         LaunchedEffect(locationId) → viewModel.init(id)
  → LocationDetailsViewModel  fetchData { getLocation(id) }
      → GetLocationUseCase    (domain)
          → LocationRepository → LocationRepositoryImpl (data)
              → LocationDataSource : Room, sinon API Ktor puis sauvegarde
              → résidents : Room, sinon une seule requête character/1,2,3
  ← updateState { copy(name, type, dimension, residents) }
  ← collectAsStateWithLifecycle() : l'écran se recompose avec le nouveau state
```

L'état ne circule que dans un sens : action → ViewModel → state → écran (UDF).

Le state est collecté avec `collectAsStateWithLifecycle()`. Il n'est donc observé que lorsque l'écran est visible, au moins à l'état `STARTED`.

---

## 5. La navigation

Une seule Activity, `MainActivity`. Chaque écran est une clé `NavScreen` qui s'affiche elle-même, et la pile d'écrans est détenue par `AppScopeViewModel`.

Les ViewModels ne manipulent jamais la pile directement : ils appellent un contrat de `presentation/navigation`, implémenté dans `ui/navigation/impl/NavigationModule.kt`.

Le fonctionnement complet est détaillé dans **[docs/NAVIGATION.md](docs/NAVIGATION.md)**. Ce document était auparavant le README du dépôt.

---

## 6. Les données

- **Lecture locale prioritaire** : un personnage ou une location est lu dans Room. S'il n'y est pas, il est chargé par l'API, puis sauvegardé.
- **Versions légères** : `LocationPreview` (id, name, type, dimension) et `CharacterPreview` (id, name, avatarUrl).
  - Un `Character` contient une `LocationPreview`, et une `Location` contient des `CharacterPreview`.
  - Ainsi, charger un personnage n'oblige jamais à charger tous les résidents de sa location, et les modèles ne s'imbriquent pas à l'infini.
- **Liste des personnages** : la location de chaque personnage est lue dans le cache seulement, sans appel réseau par personnage. Son `type` et sa `dimension` peuvent donc être vides tant que la location n'a jamais été ouverte.
- **Résidents d'une location** : ceux qui sont en base sont lus dans Room. Les autres sont chargés en **une seule requête** (`character/1,2,3`) et **ne sont pas sauvegardés**, pour ne pas apparaître dans la liste paginée, qui lit la même table.
- **`origin`** reste une paire nom / id : le sujet ne demandait de `LocationPreview` que pour la location actuelle.
- **Schéma Room en version 2**, depuis l'ajout de `location_table`. Aucune migration n'est écrite : en cas de changement de schéma, les tables sont supprimées et le cache est reconstruit depuis l'API.

---

## 7. Managers et capacités natives

| Capacité | Contrat (domain) | Implémentation (data) | Permission |
|---|---|---|---|
| Vibration | `domain/managers/VibrationManager` | `data/managers/VibrationManagerImpl` | `VIBRATE`, permission normale accordée à l'installation |
| Stockage local | `domain/repositories/*Repository` | Room : `data/local/` | aucune |

- L'accès au matériel est centralisé dans un **Manager**, hors de la couche UI. Le ViewModel appelle `vibrationManager.vibrate()` sans jamais manipuler de service système.
- `VibrationManagerImpl` utilise l'extension `Context.getVibrator()` (`data/extensions/ContextExtensions.kt`) :
  - à partir d'Android 12, elle passe par `VibratorManager` ;
  - en dessous, elle utilise l'ancien `VIBRATOR_SERVICE`, nécessaire puisque le `minSdk` est 28.
- Koin fournit le Manager avec le **contexte de l'application**. Ce Manager est un singleton : il ne doit pas garder une Activity, qui fuirait après sa fermeture.

---

## 8. Lancer le projet

- **Prérequis** :
  - Android Studio compatible avec AGP 9.5 ;
  - JDK 17 ;
  - un appareil ou un émulateur sous Android 9 ou plus récent (`minSdk` 28).
- **API** : `https://rickandmortyapi.com/api/`, publique, sans clé ni compte. Une connexion Internet suffit.
- **Lancement** : ouvrir le dossier dans Android Studio, puis lancer la configuration `app`, ou exécuter `./gradlew :app:installDebug`.
- ⚠️ **Si une ancienne version est installée**, la désinstaller d'abord. Le passage au schéma 2 vide la base, alors que le numéro de page enregistré dans DataStore est conservé : la liste pourrait reprendre au milieu.
- La vibration ne se ressent pas sur un émulateur : il faut la tester sur un appareil physique.
- **Langue** : l'appli s'affiche en français si l'appareil est en français (`values-fr/`), et en anglais sinon.

---

## 9. Qualité du code

- **Lint** : `./gradlew :app:lintDebug` ne remonte aucun problème. Trois règles sont désactivées volontairement dans `app/lint.xml`, chacune avec sa justification :
  - `OldTargetApi` : le `targetSdk` reste à 34. À partir de 35, Android impose l'affichage plein écran (edge-to-edge), et les barres du haut passeraient sous la barre d'état ;
  - `GradleDependency` et `NewerVersionAvailable` : les versions plus récentes de core-ktx, lifecycle, du BOM Compose et de Coil exigent `compileSdk` 37.1. Les versions sont donc figées dans le catalogue.
- **Gradle** : aucun warning à la compilation. Aucune version n'est écrite dans les scripts : tout passe par `gradle/libs.versions.toml`.
- **Textes** : tous les textes affichés sont dans `strings.xml`, en anglais et en français. Lint ne détecte pas les textes en dur dans Compose : cette règle est donc écrite dans `CONVENTIONS.md`.
- **Accessibilité** : les icônes cliquables (flèches retour) ont une `contentDescription`, lue par TalkBack.
- **Cycle de vie** : chaque écran collecte son state avec `collectAsStateWithLifecycle()`.

---

## 10. Conventions et limites connues

Les conventions de nommage (fichiers, classes, actions, ressources) sont décrites dans **[CONVENTIONS.md](CONVENTIONS.md)**.

**Limites connues :**
- `ui/core/ViewModel.kt` importe `UiEvent` depuis l'écran `ui/screens/characterdetails` : la classe de base dépend donc d'un écran. Ce type d'événement devrait être déplacé dans `ui/core`.
- Seul l'écran `LocationDetails` passe par un use case. Les écrans de personnages appellent directement `CharacterRepository`, puisqu'un use case ne ferait que lui déléguer l'appel.
- La liste des personnages n'affiche le type et la dimension d'une location qu'une fois celle-ci mise en cache (voir la section 6).
