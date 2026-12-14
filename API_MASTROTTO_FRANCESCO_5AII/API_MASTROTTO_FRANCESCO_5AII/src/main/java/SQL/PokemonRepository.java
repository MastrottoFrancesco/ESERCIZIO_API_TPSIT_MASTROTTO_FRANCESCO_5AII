package SQL;

import model.PokemonInfo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Optional;

public class PokemonRepository {
    private final String jdbcUrl;

    public PokemonRepository(String dbFileName) {
        this.jdbcUrl = "jdbc:sqlite:" + dbFileName;
        initTable();
    }

    private void initTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS pokemon (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL UNIQUE,
                    type1 TEXT NOT NULL,
                    type2 TEXT
                );
                """;

        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Errore inizializzazione SQLite: " + e.getMessage(), e);
        }
    }

    public Optional<PokemonInfo> findByNameOrId(String query) {
        String trimmed = query.trim();
        boolean isNumber;
        int parsedId = 0;

        try {
            parsedId = Integer.parseInt(trimmed);
            isNumber = true;
        } catch (NumberFormatException _) {
            isNumber = false;
        }

        String sql = isNumber
                ? "SELECT id, name, type1, type2 FROM pokemon WHERE id = ?"
                : "SELECT id, name, type1, type2 FROM pokemon WHERE LOWER(name) = LOWER(?)";

        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (isNumber) {
                pstmt.setInt(1, parsedId);
            } else {
                pstmt.setString(1, trimmed);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new PokemonInfo(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("type1"),
                            rs.getString("type2")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Errore lettura SQLite: " + e.getMessage());
        }

        return Optional.empty();
    }

    public void save(PokemonInfo pokemon) {
        String sql = """
                INSERT OR IGNORE INTO pokemon (id, name, type1, type2)
                VALUES (?, ?, ?, ?);
                """;

        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, pokemon.id());
            pstmt.setString(2, pokemon.name().toLowerCase());
            pstmt.setString(3, pokemon.type1());

            if (pokemon.type2() != null && !pokemon.type2().isBlank()) {
                pstmt.setString(4, pokemon.type2());
            } else {
                pstmt.setNull(4, Types.VARCHAR);
            }

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Errore salvataggio SQLite: " + e.getMessage());
        }
    }
}