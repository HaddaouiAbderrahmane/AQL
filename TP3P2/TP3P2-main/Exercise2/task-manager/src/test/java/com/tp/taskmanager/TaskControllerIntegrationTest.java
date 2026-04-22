package com.tp.taskmanager;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tp.taskmanager.model.Task;
import com.tp.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration de la couche REST (TaskController) avec MockMvc.
 * Le conteneur MySQL est géré par Testcontainers (héritage AbstractIntegrationTest).
 * L'ensemble de la pile Spring Boot est chargée (@SpringBootTest + @AutoConfigureMockMvc).
 *
 * Remplace les tests MockMvc qui mockaient le service — ici, chaque requête HTTP
 * traverse contrôleur → service → repository → MySQL réel.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TaskControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanDb() {
        taskRepository.deleteAll();
    }

    // -----------------------------------------------------------------------
    // POST /api/tasks — créer
    // -----------------------------------------------------------------------
    @Test
    @Order(1)
    @DisplayName("POST /api/tasks — doit créer une tâche et retourner 201")
    void testCreateTask() throws Exception {
        Task task = new Task("Configurer strongSwan", "VPN site-à-site IPSec");

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Configurer strongSwan"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    // -----------------------------------------------------------------------
    // GET /api/tasks — liste vide
    // -----------------------------------------------------------------------
    @Test
    @Order(2)
    @DisplayName("GET /api/tasks — doit retourner un tableau vide quand aucune tâche")
    void testGetAllTasks_empty() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // -----------------------------------------------------------------------
    // GET /api/tasks — liste avec données
    // -----------------------------------------------------------------------
    @Test
    @Order(3)
    @DisplayName("GET /api/tasks — doit retourner toutes les tâches")
    void testGetAllTasks_withData() throws Exception {
        taskRepository.saveAll(List.of(
                new Task("TP DNS", "SEED Labs DNS Attack"),
                new Task("TP IPSec", "VPN strongSwan")
        ));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].title", containsInAnyOrder("TP DNS", "TP IPSec")));
    }

    // -----------------------------------------------------------------------
    // GET /api/tasks/{id} — trouvé
    // -----------------------------------------------------------------------
    @Test
    @Order(4)
    @DisplayName("GET /api/tasks/{id} — doit retourner la tâche avec le bon ID")
    void testGetTaskById_found() throws Exception {
        Task saved = taskRepository.save(new Task("Tâche spécifique", "Description"));

        mockMvc.perform(get("/api/tasks/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.title").value("Tâche spécifique"));
    }

    // -----------------------------------------------------------------------
    // GET /api/tasks/{id} — introuvable
    // -----------------------------------------------------------------------
    @Test
    @Order(5)
    @DisplayName("GET /api/tasks/{id} — doit retourner 404 pour ID inexistant")
    void testGetTaskById_notFound() throws Exception {
        mockMvc.perform(get("/api/tasks/99999"))
                .andExpect(status().isNotFound());
    }

    // -----------------------------------------------------------------------
    // PATCH /api/tasks/{id}/complete
    // -----------------------------------------------------------------------
    @Test
    @Order(6)
    @DisplayName("PATCH /api/tasks/{id}/complete — doit marquer la tâche comme complétée")
    void testMarkAsCompleted() throws Exception {
        Task task = taskRepository.save(new Task("À terminer", "En cours"));

        mockMvc.perform(patch("/api/tasks/" + task.getId() + "/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));

        // Vérifier en base
        assertThat(taskRepository.findById(task.getId()).get().isCompleted()).isTrue();
    }

    // -----------------------------------------------------------------------
    // PUT /api/tasks/{id} — mise à jour complète
    // -----------------------------------------------------------------------
    @Test
    @Order(7)
    @DisplayName("PUT /api/tasks/{id} — doit mettre à jour complètement la tâche")
    void testUpdateTask() throws Exception {
        Task original = taskRepository.save(new Task("Ancien titre", "Ancienne desc"));

        Task updated = new Task("Nouveau titre", "Nouvelle desc");
        updated.setCompleted(true);

        mockMvc.perform(put("/api/tasks/" + original.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Nouveau titre"))
                .andExpect(jsonPath("$.description").value("Nouvelle desc"))
                .andExpect(jsonPath("$.completed").value(true));
    }

    // -----------------------------------------------------------------------
    // DELETE /api/tasks/{id}
    // -----------------------------------------------------------------------
    @Test
    @Order(8)
    @DisplayName("DELETE /api/tasks/{id} — doit supprimer la tâche et retourner 204")
    void testDeleteTask() throws Exception {
        Task task = taskRepository.save(new Task("À supprimer", ""));

        mockMvc.perform(delete("/api/tasks/" + task.getId()))
                .andExpect(status().isNoContent());

        assertThat(taskRepository.findById(task.getId())).isEmpty();
    }

    // -----------------------------------------------------------------------
    // DELETE /api/tasks/{id} — ID inexistant → 404
    // -----------------------------------------------------------------------
    @Test
    @Order(9)
    @DisplayName("DELETE /api/tasks/{id} — doit retourner 404 si la tâche n'existe pas")
    void testDeleteTask_notFound() throws Exception {
        mockMvc.perform(delete("/api/tasks/99999"))
                .andExpect(status().isNotFound());
    }

    // -----------------------------------------------------------------------
    // GET /api/tasks/status?completed=true
    // -----------------------------------------------------------------------
    @Test
    @Order(10)
    @DisplayName("GET /api/tasks/status — doit filtrer selon le statut completed")
    void testGetTasksByStatus() throws Exception {
        Task t1 = new Task("T1", ""); t1.setCompleted(true);
        Task t2 = new Task("T2", ""); t2.setCompleted(false);
        taskRepository.saveAll(List.of(t1, t2));

        mockMvc.perform(get("/api/tasks/status").param("completed", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("T1"));
    }

    // -----------------------------------------------------------------------
    // GET /api/tasks/search?keyword=...
    // -----------------------------------------------------------------------
    @Test
    @Order(11)
    @DisplayName("GET /api/tasks/search — doit retourner les tâches dont le titre correspond")
    void testSearchTasks() throws Exception {
        taskRepository.saveAll(List.of(
                new Task("Attaque Kaminsky DNS", ""),
                new Task("Analyse trafic Wireshark", ""),
                new Task("DNS Rebinding Lab", "")
        ));

        mockMvc.perform(get("/api/tasks/search").param("keyword", "DNS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    // -----------------------------------------------------------------------
    // POST /api/tasks — titre vide → 400
    // -----------------------------------------------------------------------
    @Test
    @Order(12)
    @DisplayName("[NOUVEAU] POST /api/tasks — doit retourner 400 si le titre est vide")
    void testCreateTask_blankTitle() throws Exception {
        Task invalid = new Task("", "Description sans titre");

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }
}
