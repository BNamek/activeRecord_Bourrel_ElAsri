import activeRecord.DBConnection;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

public class TestDBConnection {

    @Test
    public void testGetInstance() {
        DBConnection db1 = DBConnection.getInstance();
        DBConnection db2 = DBConnection.getInstance();

        // On vérifie que les deux instances sont identiques
        assertTrue(db1 == db2);
    }

    @Test
    public void testGetConnection() throws SQLException {
        Connection con1 = DBConnection.getInstance().getConnection();
        Connection con2 = DBConnection.getInstance().getConnection();

        // On vérifie que les connexions ne sont pas nulles
        assertNotNull(con1);
        assertNotNull(con2);

        // On vérifie que les deux connexions sont identiques
        assertTrue(con1 == con2);
    }

    @Test
    public void testSetNomDB() throws SQLException {
        DBConnection db = DBConnection.getInstance();

        db.setNomDB("testpersonne");
        Connection con1 = db.getConnection();
        // On change de base de données
        db.setNomDB("testpersonne2");
        Connection con2 = db.getConnection();

        // On vérifie que les connexions sont différentes
        assertFalse(con1 == con2);

        // On vérifie que la nouvelle connexion existe
        assertNotNull(con2);

        // On vérifie le nom de la nouvelle base
        // Pour vérifier il faut crée la base de donné sur mysql pour que le test passe.
        assertEquals("testpersonne2", con2.getCatalog());

        // On revient à la base de données initiale
        db.setNomDB("testpersonne");

    }
}