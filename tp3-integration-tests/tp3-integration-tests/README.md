# 🧪 Rapport TP3 – Validation des interactions entre composants (Tests d’intégration)

## 🔍 Objectif global

Ce TP vise à analyser et vérifier la collaboration entre différentes couches d’une application Java, notamment :
- la couche métier (Service)
- la couche d’accès aux données (DAO / Repository)
- la couche de contrôle (Controller)
- les services externes (API)

L’objectif principal est d’observer comment ces composants interagissent entre eux tout en utilisant des mocks pour simuler les dépendances.

---

## 🧩 Partie 1 : Gestion des utilisateurs

### ⚙️ Description du fonctionnement

Le module utilisateur repose sur une structure simple où :
- `UserService` joue le rôle d’intermédiaire
- `UserRepository` agit comme source de données

Le service récupère un utilisateur à partir de son identifiant en appelant le repository.

### 🎯 Ce qui est testé

Les tests permettent de vérifier :
- la validité de l’utilisateur retourné
- le comportement en cas d’utilisateur inexistant
- l’appel correct de la méthode `findUserById`

### 💡 Analyse

Le repository est simulé à l’aide d’un mock afin de :
- éviter une connexion réelle à une base de données
- contrôler les valeurs retournées
- observer les interactions

Cela permet de tester uniquement la logique du service.

---

## 🧩 Partie 2 : Traitement des commandes

### ⚙️ Architecture

Le flux d’exécution suit la chaîne suivante :

Controller → Service → DAO

Chaque composant a une responsabilité :
- `OrderController` reçoit la requête
- `OrderService` applique la logique métier
- `OrderDao` assure la persistance

### 🎯 Objectifs des tests

Les tests vérifient :
- la transmission correcte des données entre les couches
- la gestion des exceptions
- la validation des entrées (ex : commande nulle)

### 🔎 Approche utilisée

Grâce aux mocks, il est possible de :
- simuler le comportement du DAO
- tester la chaîne complète sans base réelle
- vérifier que chaque méthode est appelée correctement

---

## 🧩 Partie 3 : Communication avec une API externe

### ⚙️ Fonctionnement

Ce module repose sur :
- `ProductApiClient` pour les appels API
- `ProductService` pour la logique métier

Le service récupère les informations d’un produit depuis une API distante.

### 🎯 Cas étudiés

Trois scénarios sont testés :

#### ✅ Cas de succès
- le produit est correctement récupéré
- les données sont valides

#### ⚠️ Données invalides
- l’API renvoie un format incorrect
- une exception `InvalidDataFormatException` est déclenchée

#### ❌ Erreurs techniques
- indisponibilité du service (HTTP 503)
- timeout
- erreur réseau

### 💡 Intérêt des mocks

Les mocks permettent de :
- simuler différents types d’erreurs
- tester des situations rares
- garantir la stabilité des tests

---

## 🧠 Synthèse des concepts

### 🔹 Test d’intégration

Un test d’intégration vérifie que plusieurs composants fonctionnent correctement ensemble, contrairement aux tests unitaires qui testent des classes isolées.

---

### 🔹 Rôle des mocks

Les mocks servent à :
- remplacer des dépendances externes
- contrôler les résultats
- observer les interactions entre objets

---

### 🔹 Différence entre assert et verify

- `assert` permet de vérifier le résultat obtenu
- `verify` permet de vérifier les interactions (méthodes appelées, arguments, nombre d’appels)

---

## 🚀 Exécution des tests

Deux méthodes :

### ✔️ Ligne de commande
mvn test

### ✔️ IntelliJ IDEA
Clic droit sur le dossier `test` → Run All Tests

---

## ✅ Conclusion

Ce TP permet de comprendre l’importance de :
- la séparation en couches
- la vérification des interactions entre composants
- l’utilisation des mocks pour des tests fiables

<<<<<<< HEAD
Il constitue une base essentielle pour développer des applications robustes et bien testées.
=======
Il constitue une base essentielle pour développer des applications robustes et bien testées.
>>>>>>> 22049bd (Ajout de la suite du TP 3)
