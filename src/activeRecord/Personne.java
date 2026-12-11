package activeRecord;

import java.sql.*;
import java.util.ArrayList;

public class Personne {
    private int id;
    private String nom;
    private String prenom;

    public Personne(String n, String p){
        this.nom=n;
        this.prenom=p;
        this.id=-1;
    }

    public static ArrayList<Personne> findAll() throws SQLException {
        ArrayList<Personne> liste = new ArrayList<Personne>();
        Connection connection = DBConnection.getInstance().getConnection();

        PreparedStatement preparedStatement = connection.prepareStatement("select * from Personne");
        ResultSet resultSet = preparedStatement.executeQuery();

        while (resultSet.next()){
            int id = resultSet.getInt("id");
            String nom = resultSet.getString("nom");
            String prenom = resultSet.getString("prenom");

            Personne p = new Personne(nom, prenom);
            p.id = id;
            liste.add(p);
        }
        return liste;
    }

    public static Personne findById(int num) throws SQLException {
        Personne p = null;
        Connection connection = DBConnection.getInstance().getConnection();

        PreparedStatement ps = connection.prepareStatement("select * from Personne where id=?");
        ps.setInt(1, num);
        ResultSet rs = ps.executeQuery();
        if (rs.next()){
            p = new Personne(rs.getString("nom"), rs.getString("prenom"));
            p.setId(rs.getInt("id"));
        }
        return p;
    }


    public static ArrayList<Personne> findByName(String n) throws SQLException {
        ArrayList<Personne> liste = new ArrayList<>();
        Connection connection = DBConnection.getInstance().getConnection();

        PreparedStatement ps = connection.prepareStatement("select * from Personne where nom = ?");
        ps.setString(1, n);
        ResultSet resultSet = ps.executeQuery();

        while (resultSet.next()){
            int id = resultSet.getInt("id");
            String nom = resultSet.getString("nom");
            String prenom = resultSet.getString("prenom");

            Personne p = new Personne(nom, prenom);
            p.id = id;
            liste.add(p);
        }
        return liste;
    }

    public static void createTable() throws SQLException{
        Connection connection = DBConnection.getInstance().getConnection();
        String requete = "create table personne (id Integer auto_increment,nom Varchar(50), prenom Varchar(50),primary key(id))";
        Statement s = connection.createStatement();
        s.executeUpdate(requete);
    }

    public static void deleteTable() throws SQLException{
        Connection connection = DBConnection.getInstance().getConnection();
        String requete = "drop table personne";
        Statement s = connection.createStatement();
        s.executeUpdate(requete);
    }

    public void delete() throws SQLException {
        if (this.id != -1) {
            Connection connection = DBConnection.getInstance().getConnection();
            PreparedStatement ps = connection.prepareStatement("delete from personne where id = ?");
            ps.setInt(1,this.id);
            ps.execute();
            this.id = -1;
        }
    }

    public void save() throws SQLException{
        if (this.id == -1){
            saveNew();
        }else {
            update();
        }
    }

    private void saveNew() throws SQLException{
        Connection connection = DBConnection.getInstance().getConnection();
        String requete = "INSERT INTO personne (nom, prenom) VALUES (?, ?)";
        PreparedStatement ps = connection.prepareStatement(requete,Statement.RETURN_GENERATED_KEYS);
        ps.setString(1,this.nom);
        ps.setString(2,this.prenom);

        ps.execute();

        ResultSet rs = ps.getGeneratedKeys();
        if (rs.next()){
            this.id = rs.getInt(1);
        }

    }

    private void update() throws SQLException{
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement("update personne set nom = ?, prenom = ? where id = ?");
        ps.setString(1,this.nom);
        ps.setString(2,this.prenom);
        ps.setInt(3,this.id);

        ps.executeUpdate();
    }



    public String getPrenom() {
        return prenom;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setId(int id) {
        this.id = id;
    }
}
