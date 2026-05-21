package br.com.planet.routermanagerupdate.service;

import br.com.planet.routermanagerupdate.dto.ClientCheckInRequest;
import br.com.planet.routermanagerupdate.dto.ClientInfoResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class ClientCheckInService {

    private static final String DATABASE_FILE = "clients.db";

    private final String databaseUrl = "jdbc:sqlite:" + Path.of(System.getProperty("user.dir"), DATABASE_FILE);

    @PostConstruct
    public void init() throws SQLException {
        try (Connection connection = openConnection();
             Statement statement = connection.createStatement()) {
            //IA: tabela simples e local para manter o updater independente de banco externo e seguro para uso offline.
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS client_checkins (
                        client_id TEXT PRIMARY KEY,
                        hostname TEXT,
                        installed_version TEXT,
                        last_update_status TEXT,
                        last_update_version TEXT,
                        error_message TEXT,
                        first_seen_at TEXT NOT NULL,
                        last_seen_at TEXT NOT NULL
                    )
                    """);
        }
    }

    public ClientInfoResponse register(ClientCheckInRequest request) throws SQLException {
        String clientId = normalizeRequired(request.getClientId(), "clientId");
        String now = Instant.now().toString();

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     INSERT INTO client_checkins (
                         client_id,
                         hostname,
                         installed_version,
                         last_update_status,
                         last_update_version,
                         error_message,
                         first_seen_at,
                         last_seen_at
                     ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                     ON CONFLICT(client_id) DO UPDATE SET
                         hostname = excluded.hostname,
                         installed_version = excluded.installed_version,
                         last_update_status = excluded.last_update_status,
                         last_update_version = excluded.last_update_version,
                         error_message = excluded.error_message,
                         last_seen_at = excluded.last_seen_at
                     """)) {
            statement.setString(1, clientId);
            statement.setString(2, normalizeOptional(request.getHostname()));
            statement.setString(3, normalizeOptional(request.getInstalledVersion()));
            statement.setString(4, normalizeOptional(request.getLastUpdateStatus()));
            statement.setString(5, normalizeOptional(request.getLastUpdateVersion()));
            statement.setString(6, normalizeOptional(request.getErrorMessage()));
            statement.setString(7, now);
            statement.setString(8, now);
            statement.executeUpdate();
        }

        return findByClientId(clientId);
    }

    public List<ClientInfoResponse> list() throws SQLException {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     SELECT client_id,
                            hostname,
                            installed_version,
                            last_update_status,
                            last_update_version,
                            error_message,
                            first_seen_at,
                            last_seen_at
                     FROM client_checkins
                     ORDER BY last_seen_at DESC
                     """);
             ResultSet resultSet = statement.executeQuery()) {
            List<ClientInfoResponse> clients = new ArrayList<>();
            while (resultSet.next()) {
                clients.add(map(resultSet));
            }
            return clients;
        }
    }

    private ClientInfoResponse findByClientId(String clientId) throws SQLException {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     SELECT client_id,
                            hostname,
                            installed_version,
                            last_update_status,
                            last_update_version,
                            error_message,
                            first_seen_at,
                            last_seen_at
                     FROM client_checkins
                     WHERE client_id = ?
                     """)) {
            statement.setString(1, clientId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return map(resultSet);
                }
            }
        }

        throw new IllegalStateException("Notebook nao encontrado apos check-in");
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(databaseUrl);
    }

    private ClientInfoResponse map(ResultSet resultSet) throws SQLException {
        ClientInfoResponse response = new ClientInfoResponse();
        response.setClientId(resultSet.getString("client_id"));
        response.setHostname(resultSet.getString("hostname"));
        response.setInstalledVersion(resultSet.getString("installed_version"));
        response.setLastUpdateStatus(resultSet.getString("last_update_status"));
        response.setLastUpdateVersion(resultSet.getString("last_update_version"));
        response.setErrorMessage(resultSet.getString("error_message"));
        response.setFirstSeenAt(resultSet.getString("first_seen_at"));
        response.setLastSeenAt(resultSet.getString("last_seen_at"));
        return response;
    }

    private String normalizeRequired(String value, String fieldName) {
        String normalized = normalizeOptional(value);
        if (normalized == null) {
            throw new IllegalArgumentException(fieldName + " e obrigatorio");
        }
        return normalized;
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
