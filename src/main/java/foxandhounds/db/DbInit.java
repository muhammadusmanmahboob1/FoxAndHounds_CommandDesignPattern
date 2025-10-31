package foxandhounds.db;

import org.h2.tools.RunScript;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;

public class DbInit {

    public static void initInMemoryDb() throws Exception {
        String jdbcUrl = "jdbc:h2:mem:fox;DB_CLOSE_DELAY=-1";

        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "")) {
            InputStream is = DbInit.class.getResourceAsStream("/createDbScript.txt");
            if (is == null) {
                throw new IllegalStateException("db creating script NOT FOUND in resources!");
            }
            RunScript.execute(conn, new InputStreamReader(is, StandardCharsets.UTF_8));
        }
    }

    public static String getInMemoryUrl() {
        return "jdbc:h2:mem:fox;DB_CLOSE_DELAY=-1";
    }

    public static void initDb() {
        try {
            initInMemoryDb();
            System.out.println("In-memory H2 DB initialized.");
        } catch (Exception e) {
            System.err.println("DB INIT FAILED: " + e.getMessage());
            e.printStackTrace();
            return;
        }
    }

}
