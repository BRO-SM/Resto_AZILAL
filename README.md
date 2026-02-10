# 🍽️ Système de Gestion de Restaurant - Resto AZILAL

Un système complet de gestion de restaurant développé en Java avec interface graphique Swing. Cette application permet de gérer les plats, les commandes, les tables et les statistiques de vente.

## 📋 Table des matières

- [Présentation](#présentation)
- [Fonctionnalités](#fonctionnalités)
- [Prérequis](#prérequis)
- [Installation](#installation)
- [Structure du projet](#structure-du-projet)
- [Utilisation](#utilisation)
- [Architecture](#architecture)
- [Technologies utilisées](#technologies-utilisées)
- [Contributions](#contributions)
- [Licence](#licence)

## 🎯 Présentation

**Resto AZILAL** est une application de gestion de restaurant modernisée qui simplifie les opérations quotidiennes d'un établissement culinaire. Elle offre une interface intuitive pour gérer les plats du menu, traiter les commandes des clients et analyser les performances de vente.

> Cet application est idéale pour les petits et moyens restaurants cherchant une solution digitale simple et efficace.

## ✨ Fonctionnalités

### 1. **Gestion des Plats** 📍
- Ajouter, modifier et supprimer des plats du menu
- Organiser les plats par catégories
- Définir les prix et descriptions
- Gérer la disponibilité des plats
- Attacher des images aux plats
- Affichage dynamique du menu

### 2. **Gestion des Commandes** 🛒
- Créer des commandes avec numéro de table
- Ajouter des plats aux commandes
- Trois modes de service :
  - **Sur place** (dine-in)
  - **À emporter** (takeaway)
  - **Livraison** (delivery)
- Suivi du statut des commandes :
  - En attente
  - En cours
  - Terminée
  - Annulée
- Calcul automatique du total
- Historique des commandes

### 3. **Tableau de Bord Statistique** 📊
- Vue d'ensemble des ventes du jour
- Revenus par catégorie
- Tendances de commandes
- Analyse des performances
- Graphiques de données

### 4. **Gestion de Base de Données** 💾
- Persistance des données
- Tables structurées pour plats et commandes
- Timestamps automatiques
- Intégrité des données

## 🔧 Prérequis

Avant de démarrer, assurez-vous d'avoir installé :

- **Java Development Kit (JDK)** : version 11 ou supérieure
- **Base de données** : MySQL, PostgreSQL ou SQLite (configurée dans la classe Database)
- **IDE recommandé** : IntelliJ IDEA, Eclipse ou VS Code avec extension Java

## 📦 Installation

### 1. Cloner ou télécharger le projet

```bash
git clone https://github.com/votre-username/Resto_AZILAL.git
cd Resto_AZILAL
```

### 2. Configurer la base de données

Modifiez les paramètres de connexion dans [src/database/Database.java](src/database/Database.java) :

```java
// Exemple de configuration
String url = "jdbc:mysql://localhost:3306/resto_azilal";
String user = "root";
String password = "votre_mot_de_passe";
```

### 3. Compiler le projet

```bash
javac -d bin -sourcepath src src/**/*.java
```

### 4. Exécuter l'application

```bash
java -cp bin Main
```

## 📁 Structure du projet

```
Resto_AZILAL/
├── src/
│   ├── Main.java                    # Point d'entrée de l'application
│   ├── controllers/
│   │   ├── PlatController.java      # Logique métier pour les plats
│   │   └── CommandeController.java  # Logique métier pour les commandes
│   ├── model/
│   │   ├── Plat.java               # Modèle de données pour les plats
│   │   ├── Commande.java           # Modèle de données pour les commandes
│   │   └── CommandeItem.java       # Modèle pour les articles de commande
│   ├── view/
│   │   ├── PlatView.java           # Interface de gestion des plats
│   │   ├── CommandeView.java       # Interface de gestion des commandes
│   │   ├── StatistiqueView.java    # Tableau de bord statistique
│   │   └── images/                 # Images pour l'interface
│   ├── database/
│   │   └── Database.java           # Gestion de la connexion DB
│   └── images/                     # Images de l'application
├── bin/                            # Fichiers compilés (généré)
├── lib/                            # Bibliothèques externes (si nécessaire)
└── README.md                       # Ce fichier
```

## 🚀 Utilisation

### Demarrage de l'application

Lancez l'application via votre IDE ou par ligne de commande (voir la section Installation).

### Navigation

L'interface principale contient trois onglets principaux :

1. **Plats** 🍽️
   - Visualisez la liste de tous les plats disponibles
   - Cliquez sur un plat pour voir ses détails
   - Utilisez les boutons pour ajouter ou éditer des plats

2. **Commandes** 📝
   - Sélectionnez un numéro de table
   - Choisissez le type de service
   - Ajoutez des plats à la commande
   - Validez et payez la commande

3. **Statistiques** 📈
   - Consultez les ventes du jour
   - Analysez les tendances par catégorie
   - Suivez les performances de votre restaurant

## 🏗️ Architecture

Le projet suit le pattern **MVC (Model-View-Controller)** :

```
┌─────────────────────────────────────┐
│         VIEW (Interface)            │
│  PlatView, CommandeView, StatsView  │
└────────────────────┬────────────────┘
                     │
┌────────────────────▼────────────────┐
│      CONTROLLER (Logique)           │
│  PlatController, CommandeController │
└────────────────────┬────────────────┘
                     │
┌────────────────────▼────────────────┐
│      MODEL (Données)                │
│  Plat, Commande, CommandeItem       │
└────────────────────┬────────────────┘
                     │
┌────────────────────▼────────────────┐
│      DATABASE (Persistance)         │
│         Database.java               │
└─────────────────────────────────────┘
```

## 🛠️ Technologies utilisées

| Technologie | Description |
|-------------|-------------|
| **Java** | Langage de programmation principal |
| **Swing** | Framework pour l'interface graphique (GUI) |
| **JDBC** | API pour l'accès à la base de données |
| **Database** | MySQL/PostgreSQL/SQLite (selon configuration) |

## 📚 Classes principales

### Model
- **Plat.java** : Représente un plat du menu avec prix, catégorie et disponibilité
- **Commande.java** : Représente une commande client avec table, type de service et statut
- **CommandeItem.java** : Article individuel dans une commande

### Controller
- **PlatController.java** : Gère les opérations CRUD pour les plats
- **CommandeController.java** : Gère la création et le suivi des commandes

### View
- **PlatView.java** : Interface pour afficher et gérer les plats
- **CommandeView.java** : Interface pour gérer les commandes
- **StatistiqueView.java** : Tableau de bord avec statistiques

### Database
- **Database.java** : Classe singleton pour la gestion de la connexion à la base de données

## 💡 Améliorations futures

- [ ] Système d'authentification utilisateur
- [ ] Gestion des employés et horaires
- [ ] Export des rapports en PDF
- [ ] Système de réservation de tables
- [ ] Intégration avec des systèmes de paiement
- [ ] Application mobile compagnon
- [ ] Multi-langue (FR/EN/AR)
- [ ] Système de stock automatisé

## 🤝 Contributions

Les contributions sont les bienvenues ! Pour contribuer :

1. Forkez le projet
2. Créez une branche pour votre fonctionnalité (`git checkout -b feature/AmazingFeature`)
3. Commitez vos changements (`git commit -m 'Add some AmazingFeature'`)
4. Poussez vers la branche (`git push origin feature/AmazingFeature`)
5. Ouvrez une Pull Request

## 📄 Licence

Ce projet est distribué sous la licence MIT. Voir le fichier LICENSE pour plus de détails.

## 👨‍💻 Auteur

Développé pour la gestion efficace des restaurants au Maroc et au-delà.

---

## 📞 Support

Pour toute question ou problème, veuillez ouvrir une issue ou nous contacter.

**Version actuelle** : 1.0.0  
**Dernière mise à jour** : Février 2026
