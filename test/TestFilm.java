import activeRecord.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class TestFilm {
    private Personne realisateur;

    @BeforeEach
    void preparerTables() throws SQLException {
        Personne.createTable();
        Film.createTable();

        realisateur = new Personne("Scott", "Ridley");
        realisateur.save();

        Connection connection = DBConnection.getInstance().getConnection();
        String sql = "insert into film (id, titre, id_rea) values (?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, 2);
            ps.setString(2, "Alien");
            ps.setInt(3, realisateur.getId());
            ps.executeUpdate();
        }
    }

    @Test
    void findByIdRetrouveAlien() throws SQLException {
        Film film = Film.findById(2);

        assertNotNull(film);
        assertEquals("Alien", film.getTitre());
    }

    @Test
    void getRealisateurRetrouveRidleyScott() throws SQLException {
        Film film = Film.findById(2);
        assertNotNull(film);

        Personne realisateurTrouve = film.getRealisateur();

        assertNotNull(realisateurTrouve);
        assertEquals(realisateur.getId(), realisateurTrouve.getId());
    }

    @AfterEach
    void nettoyerTables() throws SQLException {
        Film.deleteTable();
        Personne.deleteTable();
    }

    @Test
    void deleteSupprimeAlien() throws SQLException {
        Film film = Film.findById(2);
        assertNotNull(film);

        film.delete();

        assertNull(Film.findById(2));
        assertEquals(-1, film.getId());
    }

    @Test
    void findByRealisateurRetrouveLesFilmsDeRidleyScott() throws SQLException {
        ArrayList<Film> films = Film.findByRealisateur(realisateur);

        assertEquals(1, films.size());
        assertEquals("Alien", films.get(0).getTitre());
    }

    @Test
    void saveRefuseUnRealisateurNonEnregistre() {
        Personne realisateurNonEnregistre = new Personne("Kubrick", "Stanley");
        Film film = new Film("Orange Mecanique", realisateurNonEnregistre);

        assertThrows(RealisateurAbsentException.class, () -> film.save());
    }
}
