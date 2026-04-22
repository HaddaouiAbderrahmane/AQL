package com.tp.taskmanager;

import com.tp.taskmanager.model.AppUser;
import com.tp.taskmanager.repository.UserRepository;
import com.tp.taskmanager.service.UserService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests d'intégration de la couche UserService avec MySQL réel (Testcontainers).
 * Remplace les mocks Mockito pour couvrir les contraintes d'unicité d'email
 * et la persistance réelle.
 */
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void cleanDb() {
        userRepository.deleteAll();
    }

    // -----------------------------------------------------------------------
    // Scénario 1 : créer un utilisateur
    // -----------------------------------------------------------------------
    @Test
    @Order(1)
    @DisplayName("createUser — doit persister l'utilisateur avec un ID généré")
    void testCreateUser() {
        AppUser user = new AppUser("Haddaoui Abderrahmane", "haddaoui@rsd.dz");

        AppUser saved = userService.createUser(user);

        assertThat(saved.getId()).isNotNull().isPositive();
        assertThat(saved.getName()).isEqualTo("Haddaoui Abderrahmane");
        assertThat(saved.getEmail()).isEqualTo("haddaoui@rsd.dz");
    }

    // -----------------------------------------------------------------------
    // Scénario 2 : email en double → exception métier
    // -----------------------------------------------------------------------
    @Test
    @Order(2)
    @DisplayName("createUser — doit lever une exception si l'email existe déjà")
    void testCreateUser_duplicateEmail() {
        userService.createUser(new AppUser("Premier", "dup@test.dz"));

        assertThatThrownBy(() -> userService.createUser(new AppUser("Second", "dup@test.dz")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("dup@test.dz");
    }

    // -----------------------------------------------------------------------
    // Scénario 3 : findById — trouvé
    // -----------------------------------------------------------------------
    @Test
    @Order(3)
    @DisplayName("findById — doit retourner l'utilisateur existant")
    void testFindById_found() {
        AppUser saved = userService.createUser(new AppUser("Alice", "alice@test.dz"));

        Optional<AppUser> found = userService.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Alice");
    }

    // -----------------------------------------------------------------------
    // Scénario 4 : findById — introuvable
    // -----------------------------------------------------------------------
    @Test
    @Order(4)
    @DisplayName("findById — doit retourner Optional.empty() pour ID inexistant")
    void testFindById_notFound() {
        Optional<AppUser> found = userService.findById(99999L);

        assertThat(found).isEmpty();
    }

    // -----------------------------------------------------------------------
    // Scénario 5 : findByEmail
    // -----------------------------------------------------------------------
    @Test
    @Order(5)
    @DisplayName("findByEmail — doit retrouver l'utilisateur par son email")
    void testFindByEmail() {
        userService.createUser(new AppUser("Bob", "bob@rsd.dz"));

        Optional<AppUser> found = userService.findByEmail("bob@rsd.dz");

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Bob");
    }

    // -----------------------------------------------------------------------
    // Scénario 6 : findAll
    // -----------------------------------------------------------------------
    @Test
    @Order(6)
    @DisplayName("findAll — doit retourner tous les utilisateurs enregistrés")
    void testFindAll() {
        userService.createUser(new AppUser("User1", "u1@test.dz"));
        userService.createUser(new AppUser("User2", "u2@test.dz"));
        userService.createUser(new AppUser("User3", "u3@test.dz"));

        List<AppUser> all = userService.findAll();

        assertThat(all).hasSize(3);
        assertThat(all).extracting(AppUser::getName)
                .containsExactlyInAnyOrder("User1", "User2", "User3");
    }

    // -----------------------------------------------------------------------
    // Scénario 7 : deleteById — existant
    // -----------------------------------------------------------------------
    @Test
    @Order(7)
    @DisplayName("deleteById — doit supprimer l'utilisateur de la base")
    void testDeleteById() {
        AppUser user = userService.createUser(new AppUser("À supprimer", "del@test.dz"));
        Long id = user.getId();

        userService.deleteById(id);

        assertThat(userService.findById(id)).isEmpty();
    }

    // -----------------------------------------------------------------------
    // Scénario 8 : deleteById — ID inexistant → exception
    // -----------------------------------------------------------------------
    @Test
    @Order(8)
    @DisplayName("deleteById — doit lever IllegalArgumentException pour ID inexistant")
    void testDeleteById_notFound() {
        assertThatThrownBy(() -> userService.deleteById(99999L))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // -----------------------------------------------------------------------
    // Scénario 9 (NOUVEAU) : contrainte d'unicité directement au niveau DB
    // -----------------------------------------------------------------------
    @Test
    @Order(9)
    @DisplayName("[NOUVEAU] Email unique — contrainte DB appliquée par MySQL réel")
    void testEmailUniqueConstraint_atDbLevel() {
        // On bypasse le service pour tester la contrainte directement
        userRepository.save(new AppUser("Direct1", "unique@db.dz"));

        AppUser dup = new AppUser("Direct2", "unique@db.dz");
        assertThatThrownBy(() -> userRepository.saveAndFlush(dup))
                .isInstanceOf(Exception.class);
        // Ce test serait silencieux avec H2 sans config explicite ;
        // MySQL enforce la contrainte UNIQUE sur la colonne email.
    }
}
