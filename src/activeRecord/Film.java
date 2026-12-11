package activeRecord;

import java.sql.*;
import java.util.ArrayList;

public class Film {
    private String titre;
    private int id;
    private int id_real;

    public Film(String titre, Personne realisateur) {
        this.titre = titre;
        this.id = -1;
        this.id_real = realisateur.getId();
    }

    private Film(String titre, int id, int id_real) {
        this.titre = titre;
        this.id = id;
        this.id_real = id_real;
    }

    public static Film findById(int id) throws SQLException {
        Connection connection = DBConnection.getInstance().getConnection();
        String sql = "SELECT id, titre, id_rea FROM film WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Film(
                            rs.getString("titre"),
                            rs.getInt("id"),
                            rs.getInt("id_rea")
                    );
                }
            }
        }

        return null;
    }

    public Personne getRealisateur() throws SQLException {
        return Personne.findById(this.id_real);
    }


    public String getTitre() {
        return titre;
    }

    public int getId() {
        return id;
    }

    public int getId_real() {
        return id_real;
    }

    public static void createTable() throws SQLException {
        Connection connection = DBConnection.getInstance().getConnection();

        String requete = "create table film (id int auto_increment, titre varchar(40) not null, id_rea int, primary key(id), foreign key(id_rea) references personne(id))";

        Statement s = connection.createStatement();
        s.executeUpdate(requete);
    }

    public static void deleteTable() throws SQLException {
        Connection connection = DBConnection.getInstance().getConnection();

        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("drop table if exists film");
        }
    }

    public void save() throws SQLException, RealisateurAbsentException {
        if (this.id_real == -1) {
            throw new RealisateurAbsentException();
        }

        if (this.id == -1) {
            saveNew();
        } else {
            update();
        }
    }

    private void saveNew() throws SQLException {
        Connection connection = DBConnection.getInstance().getConnection();
        String sql = "insert into film (titre, id_rea) values (?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, this.titre);
            ps.setInt(2, this.id_real);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    this.id = rs.getInt(1);
                }
            }
        }
    }

    private void update() throws SQLException {
        Connection connection = DBConnection.getInstance().getConnection();
        String sql = "update film set titre = ?, id_rea = ? where id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, this.titre);
            ps.setInt(2, this.id_real);
            ps.setInt(3, this.id);
            ps.executeUpdate();
        }
    }

    public void delete() throws SQLException {
        if (this.id == -1) {
            return;
        }

        Connection connection = DBConnection.getInstance().getConnection();
        String sql = "delete from film where id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, this.id);
            ps.executeUpdate();
            this.id = -1;
        }
    }

    public static ArrayList<Film> findByRealisateur(Personne realisateur)
            throws SQLException {
        ArrayList<Film> films = new ArrayList<>();
        Connection connection = DBConnection.getInstance().getConnection();
        String sql = "select id, titre, id_rea from film where id_rea = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, realisateur.getId());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    films.add(new Film(
                            rs.getString("titre"),
                            rs.getInt("id"),
                            rs.getInt("id_rea")
                    ));
                }
            }
        }

        return films;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setId_real(int id_real) {
        this.id_real = id_real;
    }
}
