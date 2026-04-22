package com.tp.taskmanager;

import com.tp.taskmanager.model.Task;
import com.tp.taskmanager.repository.TaskRepository;
import com.tp.taskmanager.service.TaskService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests d'intégration de la couche Service avec MySQL réel via Testcontainers.
 * Remplace les anciens tests Mockito (mock du repository) pour couvrir
 * les cas réels de persistance et de transaction.
 */
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TaskServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void cleanDb() {
        taskRepository.deleteAll();
    }

    // -----------------------------------------------------------------------
    // Scénario 1 : createTask
    // -----------------------------------------------------------------------
    @Test
    @Order(1)
    @DisplayName("createTask — doit persister la tâche et lui attribuer un ID")
    void testCreateTask() {
        Task task = new Task("Implémenter le module RMI", "Authentification distribuée");

        Task result = taskService.createTask(task);

        assertThat(result.getId()).isNotNull().isPositive();
        assertThat(result.getCreatedAt()).isNotNull();
        assertThat(result.isCompleted()).isFalse();
    }

    // -----------------------------------------------------------------------
    // Scénario 2 : findById — tâche existante
    // -----------------------------------------------------------------------
    @Test
    @Order(2)
    @DisplayName("findById — doit retrouver une tâche existante")
    void testFindById_found() {
        Task saved = taskService.createTask(new Task("Tâche test", "Description test"));

        Optional<Task> found = taskService.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Tâche test");
    }

    // -----------------------------------------------------------------------
    // Scénario 3 : findById — tâche introuvable
    // -----------------------------------------------------------------------
    @Test
    @Order(3)
    @DisplayName("findById — doit retourner Optional.empty() pour un ID inexistant")
    void testFindById_notFound() {
        Optional<Task> found = taskService.findById(99999L);

        assertThat(found).isEmpty();
    }

    // -----------------------------------------------------------------------
    // Scénario 4 : findAll
    // -----------------------------------------------------------------------
    @Test
    @Order(4)
    @DisplayName("findAll — doit retourner toutes les tâches enregistrées")
    void testFindAll() {
        taskService.createTask(new Task("Tâche 1", "Desc 1"));
        taskService.createTask(new Task("Tâche 2", "Desc 2"));

        List<Task> all = taskService.findAll();

        assertThat(all).hasSize(2);
    }

    // -----------------------------------------------------------------------
    // Scénario 5 : markAsCompleted
    // -----------------------------------------------------------------------
    @Test
    @Order(5)
    @DisplayName("markAsCompleted — doit passer isCompleted à true et persister")
    void testMarkAsCompleted() {
        Task task = taskService.createTask(new Task("À terminer", "En cours"));
        assertThat(task.isCompleted()).isFalse();

        Task completed = taskService.markAsCompleted(task.getId());

        assertThat(completed.isCompleted()).isTrue();
        // Vérifier la persistence en relisant
        Optional<Task> fromDb = taskService.findById(task.getId());
        assertThat(fromDb).isPresent();
        assertThat(fromDb.get().isCompleted()).isTrue();
    }

    // -----------------------------------------------------------------------
    // Scénario 6 : markAsCompleted — ID inexistant → exception
    // -----------------------------------------------------------------------
    @Test
    @Order(6)
    @DisplayName("markAsCompleted — doit lever IllegalArgumentException pour ID inexistant")
    void testMarkAsCompleted_notFound() {
        assertThatThrownBy(() -> taskService.markAsCompleted(99999L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99999");
    }

    // -----------------------------------------------------------------------
    // Scénario 7 : updateTask
    // -----------------------------------------------------------------------
    @Test
    @Order(7)
    @DisplayName("updateTask — doit mettre à jour titre, description et statut")
    void testUpdateTask() {
        Task original = taskService.createTask(new Task("Titre original", "Desc original"));

        Task patch = new Task("Titre modifié", "Desc modifiée");
        patch.setCompleted(true);
        Task updated = taskService.updateTask(original.getId(), patch);

        assertThat(updated.getTitle()).isEqualTo("Titre modifié");
        assertThat(updated.getDescription()).isEqualTo("Desc modifiée");
        assertThat(updated.isCompleted()).isTrue();
    }

    // -----------------------------------------------------------------------
    // Scénario 8 : deleteById — tâche existante
    // -----------------------------------------------------------------------
    @Test
    @Order(8)
    @DisplayName("deleteById — doit supprimer la tâche de la base")
    void testDeleteById() {
        Task task = taskService.createTask(new Task("À supprimer", ""));
        Long id = task.getId();

        taskService.deleteById(id);

        assertThat(taskService.findById(id)).isEmpty();
    }

    // -----------------------------------------------------------------------
    // Scénario 9 : deleteById — ID inexistant → exception
    // -----------------------------------------------------------------------
    @Test
    @Order(9)
    @DisplayName("deleteById — doit lever IllegalArgumentException pour ID inexistant")
    void testDeleteById_notFound() {
        assertThatThrownBy(() -> taskService.deleteById(99999L))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // -----------------------------------------------------------------------
    // Scénario 10 : countCompleted / countPending
    // -----------------------------------------------------------------------
    @Test
    @Order(10)
    @DisplayName("countCompleted/countPending — doit retourner les bons compteurs")
    void testCounters() {
        Task t1 = taskService.createTask(new Task("T1", ""));
        Task t2 = taskService.createTask(new Task("T2", ""));
        taskService.createTask(new Task("T3", ""));

        taskService.markAsCompleted(t1.getId());
        taskService.markAsCompleted(t2.getId());

        assertThat(taskService.countCompleted()).isEqualTo(2);
        assertThat(taskService.countPending()).isEqualTo(1);
    }

    // -----------------------------------------------------------------------
    // Scénario 11 : searchByTitle
    // -----------------------------------------------------------------------
    @Test
    @Order(11)
    @DisplayName("searchByTitle — doit retrouver les tâches dont le titre contient le mot-clé")
    void testSearchByTitle() {
        taskService.createTask(new Task("Révision DNS", "TP SEED Labs DNS"));
        taskService.createTask(new Task("Rapport IPSec", "VPN strongSwan"));
        taskService.createTask(new Task("Analyse DNS rebinding", "Attaque DNS"));

        List<Task> results = taskService.searchByTitle("DNS");

        assertThat(results).hasSize(2);
        assertThat(results).extracting(Task::getTitle)
                .allMatch(t -> t.toUpperCase().contains("DNS"));
    }

    // -----------------------------------------------------------------------
    // Scénario 12 (NOUVEAU) : findByCompleted après plusieurs opérations
    // -----------------------------------------------------------------------
    @Test
    @Order(12)
    @DisplayName("[NOUVEAU] findByCompleted — cohérence après plusieurs create/markAsCompleted")
    void testFindByCompleted_afterMixedOps() {
        for (int i = 1; i <= 5; i++) {
            taskService.createTask(new Task("Tâche " + i, ""));
        }
        List<Task> all = taskService.findAll();
        taskService.markAsCompleted(all.get(0).getId());
        taskService.markAsCompleted(all.get(1).getId());

        List<Task> pending   = taskService.findByCompleted(false);
        List<Task> completed = taskService.findByCompleted(true);

        assertThat(pending).hasSize(3);
        assertThat(completed).hasSize(2);
    }
}
