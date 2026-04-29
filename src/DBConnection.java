import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection getConnection() {
        try {
            System.out.println("Trying DB connection...");

            Class.forName("org.postgresql.Driver");

            String url = "jdbc:postgresql://localhost:5432/sports_club";
            String user = "postgres";
            String password = "11r148y1";

            Connection con = DriverManager.getConnection(url, user, password);

            System.out.println("DB Connected ✔");

            return con;

        } catch (Exception e) {
            System.out.println("DB CONNECTION FAILED ❌");
            e.printStackTrace();

            throw new RuntimeException("Database connection failed"); // 🔥 important
        }
    }
}