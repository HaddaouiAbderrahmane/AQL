# TP3 - Tests d'intégration - Partie 1

## Structure du projet

```
tp3-integration-tests/
├── pom.xml
├── README.md
└── src/
    ├── main/java/com/tp3/
    │   ├── exercise1/
    │   │   ├── User.java
    │   │   ├── UserRepository.java       ← interface
    │   │   └── UserService.java
    │   ├── exercise2/
    │   │   ├── Order.java
    │   │   ├── OrderDao.java             ← interface
    │   │   ├── OrderService.java
    │   │   └── OrderController.java
    │   └── exercise3/
    │       ├── Product.java
    │       ├── ProductApiClient.java     ← interface
    │       ├── ProductService.java
    │       ├── ApiCallException.java
    │       └── InvalidDataFormatException.java
    └── test/java/com/tp3/
        ├── exercise1/UserServiceTest.java
        ├── exercise2/OrderControllerTest.java
        └── exercise3/ProductServiceTest.java
```

---

## Exercice 1 – Interaction Simple entre Modules

### Classes implémentées
- **`User`** : modèle avec `id`, `name`, `email`.
- **`UserRepository`** : interface avec `findUserById(long id)`.
- **`UserService`** : injecte `UserRepository` et délègue via `getUserById(long id)`.

### Tests
| Test | Description |
|------|-------------|
| `testGetUserById_ReturnsCorrectUser` | Vérifie que le bon utilisateur est retourné |
| `testGetUserById_ReturnsNull_WhenUserNotFound` | Vérifie le cas utilisateur inexistant |
| `testGetUserById_CallsRepositoryWithCorrectId` | Vérifie que `findUserById` est appelé avec le bon `id` |

### Pourquoi utiliser un mock ici ?
`UserRepository` représente une vraie base de données. Le mock permet de tester `UserService` de façon isolée, sans connexion réseau ni base réelle, ce qui rend les tests rapides et déterministes.

---

## Exercice 2 – Interaction avec une Base de Données avec des Mocks

### Classes implémentées
- **`Order`** : modèle avec `id`, `product`, `quantity`, `price`.
- **`OrderDao`** : interface avec `saveOrder(Order order)`.
- **`OrderService`** : injecte `OrderDao`, valide et persiste la commande.
- **`OrderController`** : injecte `OrderService` et délègue la création de commande.

### Tests
| Test | Description |
|------|-------------|
| `testCreateOrder_CallsServiceWithCorrectOrder` | Vérifie que `OrderService.createOrder` est bien appelé |
| `testCreateOrder_PropagatesCallToDao` | Vérifie la chaîne complète Controller → Service → Dao |
| `testCreateOrder_ThrowsException_WhenServiceFails` | Vérifie la propagation des exceptions |
| `testCreateOrder_NullOrder_ThrowsException` | Vérifie la validation d'une commande nulle |

### Architecture testée
```
OrderController → OrderService → OrderDao
```
Les mocks permettent de tester chaque maillon indépendamment ou en chaîne.

---

## Exercice 3 – Intégration d'API avec Mocking

### Classes implémentées
- **`Product`** : modèle avec `id`, `name`, `price`, `category`.
- **`ProductApiClient`** : interface avec `getProduct(String productId)`.
- **`ProductService`** : injecte `ProductApiClient` et délègue la récupération.
- **`ApiCallException`** : exception pour les échecs d'appel API.
- **`InvalidDataFormatException`** : exception pour les formats incompatibles.

### Scénarios testés

#### Scénario 1 – Récupération réussie
| Test | Description |
|------|-------------|
| `testGetProduct_Success` | Retourne le produit avec toutes ses propriétés correctes |
| `testGetProduct_CallsApiClientWithCorrectId` | Vérifie le bon `productId` transmis au client |

#### Scénario 2 – Format de données incompatible
| Test | Description |
|------|-------------|
| `testGetProduct_InvalidDataFormat` | Propage `InvalidDataFormatException` si l'API renvoie un format inconnu |

#### Scénario 3 – Échec d'appel API
| Test | Description |
|------|-------------|
| `testGetProduct_ApiCallFailure` | Propage `ApiCallException` (HTTP 503) |
| `testGetProduct_Timeout` | Propage `ApiCallException` en cas de timeout |
| `testGetProduct_NetworkError` | Propage `ApiCallException` avec cause réseau (`ConnectException`) |

---

## Questions de réflexion

### Qu'est-ce qu'un test d'intégration ?
Un test d'intégration vérifie le bon fonctionnement de **plusieurs modules ensemble**, par opposition aux tests unitaires qui testent chaque classe isolément. Il s'assure que les interactions entre composants (services, DAOs, API) sont correctes.

### Pourquoi utiliser des mocks dans les tests d'intégration ?
Les mocks permettent de :
- Remplacer les dépendances lentes ou non disponibles (BD, API externes)
- Contrôler les réponses pour tester des scénarios précis (succès, erreurs, timeouts)
- Vérifier les interactions : quelles méthodes ont été appelées, avec quels arguments

### Quelle est la différence entre `verify` et `assert` ?
- **`assert`** vérifie le **résultat** (valeur retournée, exception levée)
- **`verify`** vérifie le **comportement** (interactions avec les mocks : méthode appelée, combien de fois, avec quels arguments)

---

## Lancer les tests

```bash
mvn test
```

Ou depuis IntelliJ IDEA : clic droit sur le répertoire `test` → *Run All Tests*
