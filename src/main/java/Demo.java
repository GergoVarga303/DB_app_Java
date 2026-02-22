import java.sql.*;

public class Demo {
    public static void main(String[] args) {
        String db = "jdbc:postgresql://localhost:5432/DU3";
        String user = "postgres";
        String password = "password123";

        try (Connection conn = DriverManager.getConnection(db, user, password)) {
            System.out.println("Connected successfully!");
            String sql = "SELECT * FROM student";

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    System.out.println(
                            rs.getInt("studentid") + " " +
                                    rs.getString("meno") + " " +
                                    rs.getString("priezvisko") + " " +
                                    rs.getString("prihlasovacie_meno")
                    );
                }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println(e.getClass().getName()+": "+e.getMessage());
            System.exit(0);
        }
    }
}