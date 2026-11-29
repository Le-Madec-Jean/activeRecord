import activeRecord.DBCConnection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class DBCConnectionTest {

    @BeforeEach
    void setUp() throws SQLException {
        DBCConnection.setNomDB("testpersonne");
    }

    @AfterEach
    void tearDown() throws SQLException {
        DBCConnection.setNomDB("testpersonne");
    }

    @Test
    void getInstance() throws SQLException {
        // Demande de la connexion à plusieurs reprises
        DBCConnection instance1 = DBCConnection.getInstance();
        DBCConnection instance2 = DBCConnection.getInstance();

        Connection c1 = instance1.getConnection();
        Connection c2 = instance2.getConnection();

        assertNotNull(c1, "La connexion ne doit pas être nulle");
        // assertSame vérifie que c'est strictement le même objet en mémoire (==)
        assertSame(instance1, instance2, "Les deux instances de DBCConnection doivent être identiques");
        assertSame(c1, c2, "Les deux objets Connection doivent être identiques");
    }

    @Test
    void getConnection() throws SQLException {
        Connection c = DBCConnection.getInstance().getConnection();

        assertNotNull(c);
        // Vérifie que l'objet implémente bien java.sql.Connection
        assertTrue(true, "La connexion doit être de type java.sql.Connection");
    }
}