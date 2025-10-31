package foxandhounds.db;

import org.h2.tools.RunScript;
import org.h2.tools.Server;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;

public class DbInit {
Server webServer;

    public static void initInMemoryDb() throws Exception {
        String jdbcUrl = "jdbc:h2:mem:fox;DB_CLOSE_DELAY=-1";

        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "")) {
            InputStream is = DbInit.class.getResourceAsStream("/createDbScript.txt");
            if (is == null) {
                throw new IllegalStateException("db creating script NOT FOUND in resources!");
            }
            RunScript.execute(conn, new InputStreamReader(is, StandardCharsets.UTF_8));
            webServer = Server.createWebServer("-web","-webPort","8082").start();
            System.out.println("You can see the db with H2 console started at: http://localhost:8082");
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
    public static void stopWebServer() {
        if (webServer != null) {
            webServer.stop();
        }
    }


}
