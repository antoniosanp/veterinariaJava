package service;

import dao.UsuarioDAO;
import model.entity.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import util.PasswordUtil;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para AuthService.
 * Usa un UsuarioDAO en memoria (mock manual).
 */
class AuthServiceTest {

    private AuthService authService;
    private final List<Usuario> db = new ArrayList<>();
    private int nextId = 1;

    @BeforeEach
    void setUp() {
        db.clear();
        nextId = 1;

        UsuarioDAO dao = new UsuarioDAO() {
            @Override public Usuario save(Usuario u) {
                u.setId(nextId++);
                db.add(u);
                return u;
            }
            @Override public Optional<Usuario> findById(Integer id) {
                return db.stream().filter(u -> u.getId() == id).findFirst();
            }
            @Override public List<Usuario> findAll() { return new ArrayList<>(db); }
            @Override public boolean update(Usuario u) {
                findById(u.getId()).ifPresent(existing -> {
                    existing.setNombre(u.getNombre());
                    existing.setEmail(u.getEmail());
                    existing.setPassword(u.getPassword());
                });
                return true;
            }
            @Override public boolean deleteById(Integer id) {
                return db.removeIf(u -> u.getId() == id);
            }
            @Override public Optional<Usuario> findByEmail(String email) {
                return db.stream().filter(u -> u.getEmail().equalsIgnoreCase(email)).findFirst();
            }
        };

        authService = new AuthService(dao);
    }

    @Test
    void registrarUsuarioEncriptaPassword() {
        Usuario u = authService.registrar("Juan", "juan@vet.com", "secreto");
        assertTrue(u.getId() > 0);
        assertNotEquals("secreto", u.getPassword());
        assertEquals(PasswordUtil.hash("secreto"), u.getPassword());
    }

    @Test
    void loginConCredencialesCorrectasRetornaUsuario() {
        authService.registrar("Juan", "juan@vet.com", "secreto");
        Optional<Usuario> result = authService.login("juan@vet.com", "secreto");
        assertTrue(result.isPresent());
        assertEquals("Juan", result.get().getNombre());
    }

    @Test
    void loginConPasswordIncorrectaRetornaVacio() {
        authService.registrar("Juan", "juan@vet.com", "secreto");
        Optional<Usuario> result = authService.login("juan@vet.com", "mala");
        assertTrue(result.isEmpty());
    }

    @Test
    void registrarEmailDuplicadoLanzaExcepcion() {
        authService.registrar("Juan", "juan@vet.com", "secreto");
        assertThrows(IllegalArgumentException.class, () ->
            authService.registrar("Otro", "juan@vet.com", "otro")
        );
    }
}

