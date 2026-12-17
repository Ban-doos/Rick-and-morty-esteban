# Conventions du projet

## Code Kotlin
- Packages en minuscules. Une couche par dossier racine : `data`, `domain`, `presentation`, `ui`, `di`.
- Code, noms et KDoc en **anglais**.
- Les implémentations de la couche `data` (repositories, API, data sources, Managers) sont `internal`.

## Nommage des classes

| Élément | Convention | Exemple |
|---|---|---|
| Modèle du domaine | nom métier | `Location` |
| Version légère d'un modèle | `<Modèle>Preview` | `LocationPreview` |
| Interface de repository | `<Sujet>Repository` (domain) | `LocationRepository` |
| Implémentation | `<Interface>Impl` (data) | `LocationRepositoryImpl` |
| Use case | `<Verbe><Sujet>UseCase`, appelé avec `invoke` | `GetLocationUseCase` |
| Manager | `<Capacité>Manager` / `<Capacité>ManagerImpl` | `VibrationManager` |
| API réseau | `<Sujet>Api` | `LocationApi` |
| Entité Room / DAO | `<Sujet>Entity` / `<Sujet>Dao` | `LocationEntity` |
| Objet JSON | `<Sujet>Response` | `LocationResponse` |
| Écran | `<Écran>Screen` + `<Écran>ViewModel` + `<Écran>State` | `LocationDetailsScreen` |
| Contrat de navigation | `<Écran>Navigation`, implémenté par `<Écran>NavigationImpl` | `LocationDetailsNavigation` |

## Fonctions
- **Actions de ViewModel** : `on<Élément><Geste>`, au nom du geste de l'utilisateur, par exemple `onLocationClicked()` ou `onBackClicked()`.
- **Intentions de navigation** : `show<Écran>(id)` pour ouvrir un écran, `goBack()` pour le fermer.
- **Mappers**, dans le fichier de l'entité :
  - `toEntity()` : de l'API vers Room ;
  - `toModel()` : de Room vers le domaine ;
  - `toPreview()` : vers la version légère.
- **Fonctions d'extension** : dans `data/extensions/<TypeÉtendu>Extensions.kt`.

## Ressources
- **Chaînes** : `snake_case`, préfixées par l'écran ou le composant qui les affiche, comme `location_card_label` ou `location_residents_title`. Les libellés communs n'ont pas de préfixe, comme `back`.
- **Aucun texte en dur dans les composables** : tout passe par `stringResource(R.string.…)`. Les `@Preview` peuvent utiliser des valeurs d'exemple.
- **Variantes** : chaque texte existe en anglais (`values/`, par défaut) et en français (`values-fr/`). Un nouveau texte s'ajoute dans les deux fichiers. Les noms propres comme `app_name` sont marqués `translatable="false"`.

## Commits
- Format : `[Couche ou Feature] Phrase au passé, en anglais`, par exemple `[Feature/Location] Added the location details screen`.
