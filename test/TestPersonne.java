import activeRecord.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class TestPersonne {

    @BeforeEach
    public void initialisation() throws SQLException {
        // On utilise la base réservée aux tests
        DBConnection.getInstance().setNomDB("testpersonne2");

        // On crée la table
        Personne.createTable();

        // On crée les personnes
        Personne p1 = new Personne("Spielberg", "Steven");
        Personne p2 = new Personne("Scott", "Ridley");
        Personne p3 = new Personne("Kubrick", "Stanley");
        Personne p4 = new Personne("Fincher", "David");

        // On ajoute les personnes dans la base
        p1.save();
        p2.save();
        p3.save();
        p4.save();
    }

    @AfterEach
    public void nettoyage() throws SQLException {
        // On supprime la table de test
        Personne.deleteTable();

        // On revient sur la base principale
        DBConnection.getInstance().setNomDB("testpersonne");
    }

    // Question 7.1
    @Test
    public void testFindAll() throws SQLException {
        ArrayList<Personne> liste = Personne.findAll();

        // On vérifie que la liste existe
        assertNotNull(liste);

        // On vérifie qu'il y a bien 4 personnes
        assertEquals(4, liste.size());
    }

    // Question 7.2
    @Test
    public void testFindById() throws SQLException {
        Personne p = Personne.findById(1);

        // On vérifie que la personne existe
        assertNotNull(p);

        // On vérifie les informations de la personne
        assertEquals(1, p.getId());
        assertEquals("Spielberg", p.getNom());
        assertEquals("Steven", p.getPrenom());
    }

    @Test
    public void testFindByIdInexistant() throws SQLException {
        Personne p = Personne.findById(100);

        // On vérifie que la personne n'existe pas
        assertTrue(p == null);
    }

    // Question 7.3
    @Test
    public void testFindByName() throws SQLException {
        ArrayList<Personne> liste = Personne.findByName("Scott");

        // On vérifie que la liste existe
        assertNotNull(liste);

        // On vérifie qu'une seule personne a été trouvée
        assertEquals(1, liste.size());

        // On vérifie les informations de la personne
        Personne p = liste.get(0);

        assertEquals(2, p.getId());
        assertEquals("Scott", p.getNom());
        assertEquals("Ridley", p.getPrenom());
    }

    @Test
    public void testFindByNameInexistant() throws SQLException {
        ArrayList<Personne> liste = Personne.findByName("Inconnu");

        // On vérifie que la liste est vide
        assertNotNull(liste);
        assertTrue(liste.isEmpty());
    }

    @Test
    public void testDelete() throws SQLException {
        Personne p = Personne.findById(1);

        // On vérifie que la personne existe
        assertNotNull(p);

        // On supprime la personne
        p.delete();

        // On vérifie que son id est remis à -1
        assertEquals(-1, p.getId());

        // On vérifie qu'elle n'existe plus dans la base
        assertTrue(Personne.findById(1) == null);

        // On vérifie qu'il ne reste que 3 personnes
        assertEquals(3, Personne.findAll().size());
    }

    @Test
    public void testSaveNew() throws SQLException {
        Personne p = new Personne("Dupont", "Paul");

        // On vérifie que la personne n'est pas encore enregistrée
        assertEquals(-1, p.getId());

        p.save();

        // On vérifie qu'un identifiant a été attribué
        assertTrue(p.getId() != -1);

        // On récupère la personne dans la base
        Personne resultat = Personne.findById(p.getId());

        assertNotNull(resultat);
        assertEquals("Dupont", resultat.getNom());
        assertEquals("Paul", resultat.getPrenom());

        // On vérifie qu'il y a maintenant 5 personnes
        assertEquals(5, Personne.findAll().size());
    }

    @Test
    public void testUpdate() throws SQLException {
        Personne p = Personne.findById(1);

        assertNotNull(p);

        // On sauvegarde son identifiant
        int id = p.getId();

        // On modifie ses informations
        p.setNom("Dupont");
        p.setPrenom("Paul");

        p.save();

        // On vérifie que son identifiant n'a pas changé
        assertEquals(id, p.getId());

        // On récupère la personne modifiée
        Personne resultat = Personne.findById(id);

        assertNotNull(resultat);
        assertEquals("Dupont", resultat.getNom());
        assertEquals("Paul", resultat.getPrenom());

        // On vérifie qu'aucune personne n'a été ajoutée
        assertEquals(4, Personne.findAll().size());
    }
}