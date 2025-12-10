import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection con;

    public static Connection getConnection() {
        try {
            if (con == null || con.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");

                String url = "jdbc:mysql://localhost:3306/BankDB";
                String uname = "root";
                String pass = "root";

                con = DriverManager.getConnection(url, uname, pass);
                System.out.println("Database connected.");
            }
        } catch (Exception e) {
            System.out.println("DB connection error: " + e.getMessage());
        }
        return con;
    }
}
