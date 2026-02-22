import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App {
    private static final String db = "jdbc:postgresql://localhost:5432/DU3";
    private static final String user = "postgres";
    private static final String password = "password123";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int studentId = -1;

        while (true) {
            System.out.print("Zadaj prihlasovacie meno: ");
            String login = sc.nextLine();

            studentId = findStudentId(login);

            if (studentId != -1) {
                break;
            }
            System.out.println("Neplatne prihlasovacie meno, skus znova.");
        }

        List<Integer> pridelenia = vypisTesty(studentId);

        if (pridelenia.isEmpty()) {
            System.out.println("Nemáš pridelené žiadne testy.");
            return;
        }

        int vyber = -1;
        while (vyber < 1 || vyber > pridelenia.size()){
            System.out.print("Vyber cislo testu: ");
            vyber = sc.nextInt();
        }

        int pridelenieId = pridelenia.get(vyber - 1);
        System.out.println("Vybral si test s pridelenieid = " + pridelenieId);

        int testId = getTestId(pridelenieId);
        int vysledokId = createVysledok(pridelenieId);

        spustiTest(testId,vysledokId);
    }

    private static int findStudentId(String login){
        String sql = """
                SELECT studentid
                FROM student
                WHERE LOWER(prihlasovacie_meno) = LOWER(?)
                """;

        try(Connection conn = DriverManager.getConnection(db, user, password);
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, login);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("studentid");
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return -1;
    }

    private static List<Integer> vypisTesty(int studentId){
        List<Integer> pridelenia = new ArrayList<>();

        String sql = """
                SELECT
                    p.pridelenieid,
                    t.nazov,
                    u.meno,
                    u.priezvisko,
                    p.cas_pridelenia,
                    MAX(v.skore) AS najlepsi_vysledok
                FROM pridelenie p
                JOIN test t ON p.testid = t.testid
                JOIN ucitel u ON p.ucitelid = u.ucitelid
                LEFT JOIN vysledok v ON p.pridelenieid = v.pridelenieid
                WHERE p.studentid = ?
                GROUP BY p.pridelenieid, t.nazov, u.meno, u.priezvisko, p.cas_pridelenia
                ORDER BY p.cas_pridelenia
                """;
        try(Connection conn = DriverManager.getConnection(db, user, password);
            PreparedStatement ps = conn.prepareStatement(sql)){

            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            int i = 1;
            System.out.println("\nPridelene testy:");
            while (rs.next()) {
                pridelenia.add(rs.getInt("pridelenieid"));

                String nazov = rs.getString("nazov");
                String ucitel = rs.getString("meno") + " " + rs.getString("priezvisko");
                Timestamp cas = rs.getTimestamp("cas_pridelenia");
                String najlepsiVysledok;
                if (rs.getObject("najlepsi_vysledok") == null) {
                    najlepsiVysledok = "nevypracovane";
                } else {
                    najlepsiVysledok = String.valueOf(rs.getInt("najlepsi_vysledok")) + "%";
                }

                System.out.println(i++ + ") " + nazov + ", " + ucitel + ", " + cas
                        + ", " + najlepsiVysledok);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return pridelenia;
    }

    private static int getTestId(int pridekenieId){
        String sql = "SELECT testId FROM pridelenie WHERE pridelenieId = ?";

        try(Connection conn = DriverManager.getConnection(db, user, password);
            PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1,pridekenieId);
            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                return rs.getInt("testId");
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return -1;
    }

    private static int createVysledok(int pridelenieId){
        String sql = """
                INSERT INTO vysledok (pridelenieid, skore, cas_vypracovania)
                VALUES (?, NULL, CURRENT_TIMESTAMP)
                """;

        try(Connection conn = DriverManager.getConnection(db, user, password);
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){

            ps.setInt(1,pridelenieId);
            ps.executeUpdate();

            //ziskame generovane id pomocou SERIAL v databaze, lebo inak by sme nevedeli konzistentne vygenerovat volne id
            ResultSet rs = ps.getGeneratedKeys();
            if(rs.next()){
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        throw new RuntimeException("Nepodarilo sa ziskat vygenerovane Id.");
    }

    private static void spustiTest(int testId, int vysledokId){
        String sql = "SELECT * FROM otazka WHERE testid = ? ORDER BY otazkaid";

        int spravne = 0;
        int pocet = 0;

        Scanner sc = new Scanner(System.in);
        try(Connection conn = DriverManager.getConnection(db, user, password);
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, testId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                pocet++;

                int otazkaId = rs.getInt("otazkaid");
                String spravna = rs.getString("spravne");

                System.out.println("\n" + rs.getString("text"));
                System.out.println("A) " + rs.getString("spravne"));
                System.out.println("B) " + rs.getString("nespravne1"));
                System.out.println("C) " + rs.getString("nespravne2"));
                System.out.println("D) " + rs.getString("nespravne3"));

                System.out.print("Tvoja odpoved (a/b/c/d): ");
                String odpoved = sc.nextLine().toLowerCase();

                String textOdpovede = switch (odpoved) {
                    case "a" -> rs.getString("spravne");
                    case "b" -> rs.getString("nespravne1");
                    case "c" -> rs.getString("nespravne2");
                    case "d" -> rs.getString("nespravne3");
                    default -> throw new IllegalStateException("Unexpected value: " + odpoved);
                };

                ulozOdpoved(vysledokId, otazkaId, textOdpovede);

                if(textOdpovede.equals(spravna)){
                    spravne++;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        int percenta = (int) Math.round((spravne * 100.0) / pocet);
        aktualizujVysledok(vysledokId, percenta);

        System.out.println("Uspesnost: " + percenta + " %");
    }

    private static void ulozOdpoved(int vysledokId, int otazkaId,String odpoved){
        String sql = """
                INSERT INTO odpoved(vysledokid,otazkaid,text_odpovede) 
                VALUES (?,?,?)
                """;

        try(Connection conn = DriverManager.getConnection(db, user, password);
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1,vysledokId);
            ps.setInt(2,otazkaId);
            ps.setString(3,odpoved);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static void aktualizujVysledok(int vysledokId, int skore){
        String sql = "UPDATE vysledok SET skore = ? WHERE vysledokid = ?";
        try(Connection conn = DriverManager.getConnection(db, user, password);
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1,skore);
            ps.setInt(2,vysledokId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}
