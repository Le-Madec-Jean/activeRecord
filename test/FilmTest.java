import activeRecord.DBCConnection;
import exception.RealisateurAbsentException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class FilmTest {

    @BeforeEach
    void setUp() throws SQLException {
        DBCConnection.setNomDB("testpersonne2");
        Connection connection = DBCConnection.getInstance().getConnection();
        assertNotNull(connection, "La connexion à la base de données doit être établie");

        // Suppression dans l'ordre inverse des clés étrangères (Film avant Personne)
        try {
            Film.deleteTable();
        } catch (SQLException ignored) {
        }
        try {
            Personne.deleteTable();
        } catch (SQLException ignored) {
        }

        // Création dans l'ordre des dépendances (Personne avant Film)
        Personne.createTable();
        Film.createTable();
    }

    @AfterEach
    void tearDown() {
        try {
            Film.deleteTable();
        } catch (SQLException ignored) {
        }
        try {
            Personne.deleteTable();
        } catch (SQLException ignored) {
        }
    }

    @Test
    void createTable() throws SQLException {
        Film.deleteTable();
        assertDoesNotThrow(Film::createTable);
        assertNull(Film.findById(1));
    }

    @Test
    void deleteTable() throws SQLException {
        assertDoesNotThrow(Film::deleteTable);
        assertThrows(SQLException.class, () -> Film.findById(1));
    }

    @Test
    void getId() {
        Personne p = new Personne("Christopher", "Nolan");
        Film f = new Film("Inception", p);
        assertEquals(-1, f.getId());
    }

    @Test
    void setId() {
        Personne p = new Personne("Christopher", "Nolan");
        Film f = new Film("Inception", p);
        f.setId(12);
        assertEquals(12, f.getId());
    }

    @Test
    void getTitre() {
        Personne p = new Personne("Denis", "Villeneuve");
        Film f = new Film("Dune", p);
        assertEquals("Dune", f.getTitre());
    }

    @Test
    void setTitre() {
        Personne p = new Personne("Denis", "Villeneuve");
        Film f = new Film("Dune", p);
        f.setTitre("Arrival");
        assertEquals("Arrival", f.getTitre());
    }

    @Test
    void getId_real() throws SQLException {
        Personne p = new Personne("Ridley", "Scott");
        Film fSansId = new Film("Alien", p);
        assertEquals(-1, fSansId.getId_real());

        p.save();
        Film fAvecId = new Film("Gladiator", p);
        assertEquals(p.getId(), fAvecId.getId_real());
    }

    @Test
    void setId_real() {
        Personne p = new Personne("Ridley", "Scott");
        Film f = new Film("Alien", p);
        f.setId_real(7);
        assertEquals(7, f.getId_real());
    }

    @Test
    void save() throws SQLException, RealisateurAbsentException {
        // Cas 1 : réalisateur non sauvegardé (id_real == -1) -> exception attendue
        Personne reaNonSauve = new Personne("Quentin", "Tarantino");
        Film filmInvalide = new Film("Pulp Fiction", reaNonSauve);
        assertThrows(RealisateurAbsentException.class, filmInvalide::save);

        // Cas 2 : insertion d'un nouveau film (id == -1)
        reaNonSauve.save();
        Film f = new Film("Pulp Fiction", reaNonSauve);
        f.save();

        assertNotEquals(-1, f.getId(), "L'id du film doit être mis à jour après l'insertion");
        Film enBase = Film.findById(f.getId());
        assertNotNull(enBase);
        assertEquals("Pulp Fiction", enBase.getTitre());
        assertEquals(reaNonSauve.getId(), enBase.getId_real());

        // Cas 3 : mise à jour d'un film existant (id != -1)
        Personne autreRea = new Personne("Martin", "Scorsese");
        autreRea.save();

        f.setTitre("Kill Bill");
        f.setId_real(autreRea.getId());
        f.save();

        Film apresMaj = Film.findById(f.getId());
        assertNotNull(apresMaj);
        assertEquals("Kill Bill", apresMaj.getTitre());
        assertEquals(autreRea.getId(), apresMaj.getId_real());
    }

    @Test
    void findById() throws SQLException, RealisateurAbsentException {
        Personne p = new Personne("Steven", "Spielberg");
        p.save();

        Film f = new Film("Jurassic Park", p);
        f.save();

        Film trouve = Film.findById(f.getId());
        assertNotNull(trouve);
        assertEquals(f.getId(), trouve.getId());
        assertEquals("Jurassic Park", trouve.getTitre());
        assertEquals(p.getId(), trouve.getId_real());

        assertNull(Film.findById(999), "Un id inexistant doit retourner null");
    }

    @Test
    void getRealisateur() throws SQLException, RealisateurAbsentException {
        Personne p = new Personne("Hayao", "Miyazaki");
        p.save();

        Film f = new Film("Le Voyage de Chihiro", p);
        f.save();

        Personne rea = f.getRealisateur(f.getId_real());
        assertNotNull(rea);
        assertEquals(p.getId(), rea.getId());
        assertEquals("Miyazaki", rea.getNom());
        assertEquals("Hayao", rea.getPrenom());

        assertNull(f.getRealisateur(999));
    }

    @Test
    void findByRealisateur() throws SQLException, RealisateurAbsentException {
        // Cas 1 : réalisateur null ou non sauvegardé -> RealisateurAbsentException
        assertThrows(RealisateurAbsentException.class, () -> Film.findByRealisateur(null));

        Personne reaNonSauve = new Personne("Peter", "Jackson");
        assertThrows(RealisateurAbsentException.class, () -> Film.findByRealisateur(reaNonSauve));

        // Cas 2 : réalisateur sauvegardé sans film
        Personne p1 = new Personne("Peter", "Jackson");
        p1.save();
        assertTrue(Film.findByRealisateur(p1).isEmpty());

        // Cas 3 : filtrage des films par réalisateur
        Personne p2 = new Personne("James", "Cameron");
        p2.save();

        Film f1 = new Film("Le Seigneur des Anneaux", p1);
        Film f2 = new Film("Le Hobbit", p1);
        Film f3 = new Film("Avatar", p2);
        f1.save();
        f2.save();
        f3.save();

        ArrayList<Film> filmsP1 = Film.findByRealisateur(p1);
        assertEquals(2, filmsP1.size());
        assertEquals("Le Seigneur des Anneaux", filmsP1.get(0).getTitre());
        assertEquals("Le Hobbit", filmsP1.get(1).getTitre());
    }
}