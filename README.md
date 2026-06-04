<p align="center">
  <img src="assets/screenshots/ic_launcher.svg" width="100" height="100" alt="Pharmacie de Garde Logo">
</p>

<h1 align="center">Pharmacie de Garde</h1>

<p align="center">
  <strong>Application Android de consultation des pharmacies de garde</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-1.9.22-purple?logo=kotlin">
  <img src="https://img.shields.io/badge/API-26%2B-green">
  <img src="https://img.shields.io/badge/Architecture-UI%20%E2%86%92%20Repository%20%E2%86%92%20(Retrofit%20%2B%20Room)-blue">
  <img src="https://img.shields.io/badge/MVVM-Architecture-orange">
  <img src="https://img.shields.io/badge/Retrofit-2.9.0-red">
  <img src="https://img.shields.io/badge/Room-2.6.1-brightgreen">
</p>

<br>

## Aperçu

| Login | Liste des pharmacies | Détail pharmacie |
|-------|---------------------|-----------------|
| <img src="assets/screenshots/page%20de%20connexion.jpeg" width="200"> | <img src="assets/screenshots/liste%20des%20pharmacies.jpeg" width="200"> | <img src="assets/screenshots/detail%20pharmacie.jpeg" width="200"> |

<br>

## Fonctionnalités

- **Authentification sécurisée** — Connexion avec session persistante via EncryptedSharedPreferences (AES-256)
- **Consommation d'API REST** — Récupération des données depuis [mockapi.io](https://mockapi.io) via Retrofit
- **Stockage local** — Base de données locale avec Room pour le mode hors-ligne
- **Synchronisation Online / Offline** — Bascule automatique entre API et cache local
- **Mode hors-ligne** — Bannière orange visible quand l'internet est indisponible
- **Interface Material 3** — UI moderne avec cartes, swipe-to-refresh et gestion d'états
- **Gestion d'erreurs avancée** — Snackbar avec bouton "Réessayer", fallback automatique

<br>

## Architecture

```
                         +-------------------+
                         |        UI         |
                         | (Activities + VM) |
                         +--------+----------+
                                  |
                                  v
                         +-------------------+
                         |    Repository     |
                         +--------+----------+
                                  |
                 +----------------+----------------+
                 |                                 |
                 v                                 v
          +------------+                    +------------+
          |  Retrofit  |                    |    Room    |
          |  (Remote)  |                    |   (Local)  |
          +------------+                    +------------+
```

### Structure du projet

```
app/
├── src/main/java/com/example/pharmaciegarde/
│   ├── ui/
│   │   ├── login/          # LoginActivity + LoginViewModel
│   │   ├── pharmacies/     # PharmaciesActivity + PharmacyDetailActivity + PharmaciesViewModel
│   │   └── adapter/        # PharmacyAdapter (RecyclerView)
│   ├── data/
│   │   ├── remote/         # Retrofit (PharmacyApi, RetrofitClient)
│   │   ├── local/          # Room (PharmacyEntity, PharmacyDao, PharmacyDatabase)
│   │   └── repository/     # PharmacyRepository (sync online/offline)
│   ├── model/              # Pharmacy data class
│   └── utils/              # SessionManager, NetworkUtils
```

<br>

## Stack technique

| Technologie | Utilisation |
|---|---|
| **Kotlin** | Langage de développement |
| **XML** | Layouts Material Design 3 |
| **MVVM + LiveData** | Architecture |
| **Retrofit 2 + OkHttp** | Client HTTP |
| **Room (KSP)** | Base de données locale |
| **EncryptedSharedPreferences** | Session utilisateur chiffrée |
| **Coroutines** | Opérations asynchrones |
| **mockapi.io** | API REST backend |

<br>

## Identifiants de test

| Champ | Valeur |
|---|---|
| Email | `admin@gmail.com` |
| Mot de passe | `1234` |

<br>

## Bonus implémentés

- [x] Chiffrement des données dans SharedPreferences (AES-256 GCM + SIV)
- [x] Architecture MVVM (ViewModel + LiveData + ViewBinding)
- [x] Gestion avancée des erreurs (Snackbar + fallback)
- [x] Interface utilisateur améliorée (Material 3)

<br>

## Installation

1. Clonez le dépôt :
```bash
git clone https://github.com/StailiSaad/TP-DE-SYNTH-SE-M206.git
```

2. Ouvrez le projet dans **Android Studio**

3. Laissez Gradle synchroniser les dépendances

4. Pour utiliser votre propre API :
   - Créez un projet sur [mockapi.io](https://mockapi.io)
   - Créez une ressource `pharmacies` avec les champs : `id`, `name`, `address`, `phone`
   - Modifiez l'URL dans `data/remote/RetrofitClient.kt`

5. Lancez l'application sur votre appareil ou émulateur

<br>

## Auteur

**Saad Staili** 

- 📧 Email : saadstaili1903@gmail.com
- 💼 LinkedIn : [Saad Staili](https://linkedin.com/in/saad-staili)
- 🐙 GitHub : [@StailiSaad](https://github.com/StailiSaad)
