package mechecklist;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Shared MySQL connection helper for the ME Checklist module.
 *
 * Connection details confirmed from the server SQL dumps (192.168.52.167).
 * Uses a 3-second connect timeout so the app falls back to DEMO MODE quickly
 * when the server is unreachable (e.g. working off-site).
 */
public class DBConnection {

    private static final Logger LOGGER = Logger.getLogger(DBConnection.class.getName());

    // ── Connection parameters ─────────────────────────────────────────────
    // IP confirmed from SQL dump header (Host: 192.168.52.167).
    // Switch to "MYSQLSERVER" if the office hostname is preferred on the LAN.
    private static final String HOST     = "192.168.52.167";   // was: MYSQLSERVER
    private static final String PORT     = "3306";
    private static final String DATABASE = "ucam";              // default schema
    private static final String USER     = "ascent";
    private static final String PASSWORD = "Ascent~2024";

    private static final String JDBC_URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?zeroDateTimeBehavior=convertToNull"
            + "&autoReconnect=true"
            + "&useSSL=false"
            + "&allowPublicKeyRetrieval=true"
            + "&connectTimeout=3000"    // fail fast if server unreachable (3 s)
            + "&socketTimeout=10000";   // drop stalled query after 10 s

    /**
     * Opens and returns a new MySQL connection.
     * The caller is responsible for closing it.
     */
    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver").newInstance();
        Connection conn = DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
        LOGGER.info("ME-Checklist: DB connection established → " + HOST + ":" + PORT);
        return conn;
    }

    /**
     * Checks whether a table with the given name exists anywhere in the connected server.
     *
     * @param conn  an open connection
     * @param tName table name to check (exact match)
     * @return true if the table exists
     */
    public static boolean tableExists(Connection conn, String tName) {
        try {
            DatabaseMetaData dbm    = conn.getMetaData();
            ResultSet        tables = dbm.getTables(null, null, tName, null);
            return tables.next();
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "tableExists check failed for: " + tName, ex);
            return false;
        }
    }

    /** Private constructor – utility class, not instantiable. */
    private DBConnection() {}
}
