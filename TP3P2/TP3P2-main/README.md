# TP 3 – Partie 2 : Docker et Testcontainers

Réalisé par : Haddaoui Abderrahmane  
Spécialité : RSD

## Exercice 2 : Tests d’intégration avec Testcontainers (Application de gestion de tâches)

### 2. Étude des tests déjà présents

Identification des tests existants :  
Dans le projet task-manager, les tests se trouvent dans le répertoire src/test/java/pl/rengreen/taskmanager/. On y distingue principalement des tests de la couche Web (contrôleurs) utilisant MockMvc (comme TaskControllerTest et LoginControllerTest), ainsi que des tests de la couche métier (services) tels que TaskServiceImplTest, UserServiceImplTest ou encore RoleServiceImplTest.

Approches utilisées :  
Les tests existants reposent en grande partie sur le mocking avec le framework Mockito (annotations @Mock et @InjectMocks). Cela signifie que les appels à la base de données sont simulés et non réellement exécutés. En complément, une base de données en mémoire H2 est utilisée pour simplifier l’exécution des tests.

Limites de ces tests :  
- Écart avec l’environnement réel : l’utilisation de mocks ou de H2 ne reflète pas fidèlement le comportement d’une base de données réelle comme MySQL ou PostgreSQL, notamment au niveau du dialecte SQL.  
- Faux positifs : certaines erreurs liées au mapping JPA ou aux contraintes de la base peuvent ne pas être détectées, car la couche de persistance est simulée.  
- Couverture limitée : les méthodes des repositories sont mockées, ce qui empêche de tester réellement les opérations sur les données et les requêtes SQL.

### 5. Analyse comparative

Comparaison entre les anciens tests et ceux utilisant Testcontainers :

- Couverture :  
Les tests réécrits avec @SpringBootTest et Testcontainers permettent de tester l’application avec une vraie base de données MySQL, ce qui améliore considérablement la couverture, en particulier pour la couche de persistance.

- Lisibilité :  
La logique des tests reste globalement claire, mais nécessite une configuration supplémentaire, comme l’utilisation de @Container et @DynamicPropertySource pour connecter dynamiquement la base de données du conteneur.

- Maintenabilité :  
Grâce à Docker et Testcontainers, il n’est plus nécessaire de configurer une base de données localement. Tous les tests s’exécutent dans un environnement standardisé, ce qui facilite la maintenance et la portabilité du projet.

- Fiabilité :  
Les tests deviennent plus fiables, car ils s’exécutent sur un vrai moteur de base de données. Cela permet de détecter les erreurs réelles avant le déploiement en production.

### Avantages et inconvénients de Testcontainers

Avantages :  
- Tests plus réalistes en utilisant des services réels (base de données, etc.).  
- Isolation complète des tests grâce aux conteneurs, garantissant des résultats reproductibles.  
- Gestion automatique du cycle de vie des conteneurs (démarrage et arrêt).

Inconvénients :  
- Temps d’exécution plus élevé à cause du démarrage des conteneurs et du contexte Spring.  
- Dépendance à Docker, qui doit être installé et opérationnel sur la machine.