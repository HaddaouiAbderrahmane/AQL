package com.tp.taskmanager;

import com.tp.taskmanager.model.Task;
import com.tp.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests d'intégration pour TaskRepository avec une vraie base de données MySQL
 * démarrée dans un conteneur Docker via Testcontainers.
 *
 * Remplacement de : tests unitaires avec mocks Mockito ou base H2 en mémoire.
 * Avantage : comportement identique à la production (MySQL réel, contraintes JPA réelles).
 */
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TaskRepositoryIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    // -----------------------------------------------------------------------
    // Scénario 1 : Créer et retrouver une tâche par son ID
    // -----------------------------------------------------------------------
    @Test
    @Order(1)
    @DisplayName("Doit sauvegarder une tâche et la retrouver par son ID")
    void testSaveAndFindById() {
        // GIVEN
        Task task = new Task("Préparer le rapport", "Rapport de fin de module");

        // WHEN
        Task saved = taskRepository.save(task);

        // THEN
        assertThat(saved.getId()).isNotNull();
        Optional<Task> found = taskRepository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Préparer le rapport");
        assertThat(found.get().getDescription()).isEqualTo("Rapport de fin de module");
        assertThat(found.get().isCompleted()).isFalse();
        assertThat(found.get().getCreatedAt()).isNotNull();
    }

    // -----------------------------------------------------------------------
    // Scénario 2 : Récupérer toutes les tâches
    // -----------------------------------------------------------------------
    @Test
    @Order(2)
    @DisplayName("Doit récupérer toutes les tâches enregistrées")
    void testFindAll() {
        // GIVEN
        taskRepository.save(new Task("Tâche A", "Description A"));
        taskRepository.save(new Task("Tâche B", "Description B"));
        taskRepository.save(new Task("Tâche C", "Description C"));

        // WHEN
        List<Task> tasks = taskRepository.findAll();

        // THEN
        assertThat(tasks).hasSize(3);
        assertThat(tasks).extracting(Task::getTitle)
                .containsExactlyInAnyOrder("Tâche A", "Tâche B", "Tâche C");
    }

    // -----------------------------------------------------------------------
    // Scénario 3 : Filtrer par statut (complétée / en cours)
    // -----------------------------------------------------------------------
    @Test
    @Order(3)
    @DisplayName("Doit filtrer les tâches selon leur statut complété/non complété")
    void testFindByCompleted() {
        // GIVEN
        Task t1 = new Task("Tâche terminée", "Done");
        t1.setCompleted(true);
        Task t2 = new Task("Tâche en cours", "En attente");
        t2.setCompleted(false);
        taskRepository.save(t1);
        taskRepository.save(t2);

        // WHEN
        List<Task> completed = taskRepository.findByCompleted(true);
        List<Task> pending   = taskRepository.findByCompleted(false);

        // THEN
        assertThat(completed).hasSize(1);
        assertThat(completed.get(0).getTitle()).isEqualTo("Tâche terminée");
        assertThat(pending).hasSize(1);
        assertThat(pending.get(0).getTitle()).isEqualTo("Tâche en cours");
    }

    // -----------------------------------------------------------------------
    // Scénario 4 : Recherche par mot-clé dans le titre (LIKE insensible à la casse)
    // -----------------------------------------------------------------------
    @Test
    @Order(4)
    @DisplayName("Doit rechercher des tâches par mot-clé dans le titre (insensible à la casse)")
    void testSearchByTitle() {
        // GIVEN
        taskRepository.save(new Task("Réviser le cours de réseau", "TP réseau"));
        taskRepository.save(new Task("Préparer la soutenance", "Slides + rapport"));
        taskRepository.save(new Task("Lire les articles de réseau", "Articles CVPR"));

        // WHEN
        List<Task> results = taskRepository.searchByTitle("réseau");

        // THEN
        assertThat(results).hasSize(2);
        assertThat(results).extracting(Task::getTitle)
                .allMatch(title -> title.toLowerCase().contains("réseau"));
    }

    // -----------------------------------------------------------------------
    // Scénario 5 : Mettre à jour une tâche existante
    // -----------------------------------------------------------------------
    @Test
    @Order(5)
    @DisplayName("Doit mettre à jour le titre et le statut d'une tâche")
    void testUpdateTask() {
        // GIVEN
        Task task = taskRepository.save(new Task("Titre initial", "Description initiale"));

        // WHEN
        task.setTitle("Titre modifié");
        task.setCompleted(true);
        Task updated = taskRepository.save(task);

        // THEN
        assertThat(updated.getTitle()).isEqualTo("Titre modifié");
        assertThat(updated.isCompleted()).isTrue();
        // Vérifier en relisant depuis la base
        Optional<Task> fromDb = taskRepository.findById(updated.getId());
        assertThat(fromDb).isPresent();
        assertThat(fromDb.get().getTitle()).isEqualTo("Titre modifié");
        assertThat(fromDb.get().isCompleted()).isTrue();
    }

    // -----------------------------------------------------------------------
    // Scénario 6 : Supprimer une tâche
    // -----------------------------------------------------------------------
    @Test
    @Order(6)
    @DisplayName("Doit supprimer une tâche et ne plus la retrouver ensuite")
    void testDeleteTask() {
        // GIVEN
        Task task = taskRepository.save(new Task("À supprimer", "Sera effacée"));
        Long id = task.getId();

        // WHEN
        taskRepository.deleteById(id);

        // THEN
        Optional<Task> deleted = taskRepository.findById(id);
        assertThat(deleted).isEmpty();
    }

    // -----------------------------------------------------------------------
    // Scénario 7 : Compter les tâches complétées / en cours
    // -----------------------------------------------------------------------
    @Test
    @Order(7)
    @DisplayName("Doit compter correctement les tâches complétées et en attente")
    void testCountByCompleted() {
        // GIVEN
        Task t1 = new Task("T1", ""); t1.setCompleted(true);
        Task t2 = new Task("T2", ""); t2.setCompleted(true);
        Task t3 = new Task("T3", ""); t3.setCompleted(false);
        taskRepository.saveAll(List.of(t1, t2, t3));

        // WHEN
        long completedCount = taskRepository.countByCompleted(true);
        long pendingCount   = taskRepository.countByCompleted(false);

        // THEN
        assertThat(completedCount).isEqualTo(2);
        assertThat(pendingCount).isEqualTo(1);
    }

    // -----------------------------------------------------------------------
    // Scénario 8 (NOUVEAU) : Contrainte NOT NULL sur le titre
    // -----------------------------------------------------------------------
    @Test
    @Order(8)
    @DisplayName("[NOUVEAU] Doit rejeter une tâche avec un titre null (contrainte DB réelle)")
    void testTitleCannotBeNull() {
        // GIVEN
        Task task = new Task();
        task.setTitle(null);
        task.setDescription("Description sans titre");

        // WHEN / THEN
        // Avec H2 ce test passerait souvent en silence ; MySQL applique la contrainte NOT NULL
        assertThatThrownBy(() -> taskRepository.saveAndFlush(task))
                .isInstanceOf(Exception.class);
    }
}
