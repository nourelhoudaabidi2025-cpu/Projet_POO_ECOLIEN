# 🌱 ECOLIEN — Valorisation urbaine durable

Projet intégré **COO / POO — 2BI (thème : ECOCITY)**

**ECOLIEN** réduit le gaspillage alimentaire urbain en connectant les **restaurants** aux **associations de protection animale** (invendus alimentaires) et aux **agriculteurs** (biodéchets pour le compost) de leur zone géographique, tout en mesurant le CO₂ évité.

## ✨ Fonctionnalités
* 🔐 Authentification multi-profils : Restaurant, AssociationAnimale, Agriculteur (BF-01)
* 📦 Publication de lots avec checklist de tri sanitaire obligatoire (BF-02, BF-03, RG-02)
* 🔎 Consultation des lots filtrés par profil (RG-01) et par zone géographique (BF-04)
* 🔒 Réservation unique d'un lot : `DISPONIBLE → RESERVE → COLLECTE` (BF-05, RG-03)
* 🌍 Bilan d'impact : kg valorisés et CO₂ évité (BF-06, RG-05)

## 🧱 Architecture (packages)
| Package | Contenu |
|---|---|
| `ecoliens.model` | Acteur (abstraite) → Restaurant, Beneficiaire (abstraite) → AssociationAnimale, Agriculteur ; Lot, Reservation, CategorieLot, StatutLot |
| `ecoliens.interfaces` | `Collectable`, `Impactable` (réalisées par `Lot`, utilisées par `GestionnaireEcoLien`) |
| `ecoliens.service` | `GestionnaireEcoLien` |
| `ecoliens.ui` | `MainApp`, `EcranConnexion`, `EspaceRestaurant`, `EspaceBeneficiaire`, `EcranBilan` (JavaFX) |
| `ecoliens.test` | `TestEcoLien` (tests console RG-01 à RG-05) |

## ▶️ Exécution
Prérequis : **Java 17+** et **SDK JavaFX 17+** (https://openjfx.io).

```bash
# Compilation (remplacer PATH_TO_FX par le dossier lib du SDK JavaFX)
javac -encoding UTF-8 --module-path PATH_TO_FX --add-modules javafx.controls -d out $(find src -name "*.java")

# Lancer l'application JavaFX
java --module-path PATH_TO_FX --add-modules javafx.controls -cp out ecoliens.ui.MainApp

# Lancer les tests (sans JavaFX)
java -cp out ecoliens.test.TestEcoLien
```

**IntelliJ :** File ▸ Project Structure ▸ Libraries ▸ ajouter le dossier `lib` du SDK JavaFX, puis dans *Run ▸ Edit Configurations ▸ VM options* :
`--module-path PATH_TO_FX --add-modules javafx.controls`

## 🔑 Comptes de démonstration (mot de passe `1234`)
| Profil | E-mail | Zone |
|---|---|---|
| Restaurant | resto@ecolien.tn / pizza@ecolien.tn | Tunis / Ben Arous |
| Association animale | refuge@ecolien.tn / spa@ecolien.tn | Tunis / Ben Arous |
| Agriculteur | salah@ecolien.tn / ferme@ecolien.tn | Tunis / Ben Arous |

## 👥 Répartition (cf. cahier de conception, section 9)
* **Aïcha Dakhlaoui** : `EspaceBeneficiaire`, README
* **Nour El Houda L'aabidi** : dépôt, hiérarchie des acteurs (`Acteur`, `Restaurant`, `Beneficiaire`, `AssociationAnimale`, `Agriculteur`)
* **Oumaima Bouzguenda** : `CategorieLot`, `StatutLot`, `Lot`, `Reservation`, `TestEcoLien`
* **Sarra Mansouri** : `MainApp`, `EcranConnexion`, `EspaceRestaurant`
* **Wiem Hosni** : `Collectable`, `Impactable`, `GestionnaireEcoLien`

📄 Cahier de conception : dossier [`docs/`](./docs)
