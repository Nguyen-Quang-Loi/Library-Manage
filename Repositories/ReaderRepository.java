package Repositories;

import database.DatabaseConnection;
import model.Readers;
import model.Role;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReaderRepository {
    private static final String SELECT_COLUMNS =
            "SELECT u.user_id, u.username, u.password_hash, u.full_name, "
                    + "u.email, u.phone, u.status, u.created_at, u.role_id, "
                    + "role.role_name, role.description AS role_description, "
                    + "reader.date_of_birth, reader.citizen_id "
                    + "FROM dbo.readers reader "
                    + "JOIN dbo.users u ON u.user_id = reader.user_id "
                    + "LEFT JOIN dbo.roles role ON role.role_id = u.role_id";

    private final UsersRepository usersRepository = new UsersRepository();

    public List<Readers> findAll() throws SQLException {
        List<Readers> readers = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     SELECT_COLUMNS + " ORDER BY u.full_name, u.user_id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                readers.add(mapRow(resultSet));
            }
        }
        return readers;
    }

    public Optional<Readers> findById(String userId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     SELECT_COLUMNS + " WHERE u.user_id = ?")) {
            statement.setString(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        ? Optional.of(mapRow(resultSet))
                        : Optional.empty();
            }
        }
    }

    public Optional<Readers> findByUsername(String username) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     SELECT_COLUMNS + " WHERE u.username = ?")) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        ? Optional.of(mapRow(resultSet))
                        : Optional.empty();
            }
        }
    }

    public void insert(Readers reader) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                usersRepository.insertUser(connection, reader);
                String sql = "INSERT INTO dbo.readers "
                        + "(user_id, date_of_birth, citizen_id) VALUES (?, ?, ?)";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, reader.getUserId());
                    setDate(statement, 2, reader.getDate());
                    statement.setString(3, reader.getCitizenId());
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public boolean update(Readers reader) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!usersRepository.updateUser(connection, reader)) {
                    connection.rollback();
                    return false;
                }
                String sql = "UPDATE dbo.readers SET date_of_birth = ?, citizen_id = ?, "
                        + "updated_at = GETDATE() "
                        + "WHERE user_id = ?";
                int updatedRows;
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    setDate(statement, 1, reader.getDate());
                    statement.setString(2, reader.getCitizenId());
                    statement.setString(3, reader.getUserId());
                    updatedRows = statement.executeUpdate();
                }
                if (updatedRows == 0) {
                    connection.rollback();
                    return false;
                }
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public boolean deleteById(String userId) throws SQLException {
        String sql = "DELETE FROM dbo.users WHERE user_id = ? "
                + "AND EXISTS (SELECT 1 FROM dbo.readers WHERE user_id = ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, userId);
            statement.setString(2, userId);
            return statement.executeUpdate() == 1;
        }
    }

    private static Readers mapRow(ResultSet resultSet) throws SQLException {
        Readers reader = new Readers();
        reader.setUserId(resultSet.getString("user_id"));
        reader.setUsername(resultSet.getString("username"));
        reader.setPasswordHash(resultSet.getString("password_hash"));
        reader.setFullName(resultSet.getString("full_name"));
        reader.setEmail(resultSet.getString("email"));
        reader.setPhone(resultSet.getString("phone"));
        reader.setActive("active".equalsIgnoreCase(resultSet.getString("status")));

        String roleId = resultSet.getString("role_id");
        reader.setRole(roleId == null ? null : new Role(
                roleId,
                resultSet.getString("role_name"),
                resultSet.getString("role_description")));
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        reader.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());

        Date dateOfBirth = resultSet.getDate("date_of_birth");
        reader.setDate(dateOfBirth == null ? null : dateOfBirth.toLocalDate());
        reader.setCitizenId(resultSet.getString("citizen_id"));
        return reader;
    }

    private static void setDate(PreparedStatement statement, int index, java.time.LocalDate value)
            throws SQLException {
        if (value == null) {
            statement.setNull(index, java.sql.Types.DATE);
        } else {
            statement.setDate(index, Date.valueOf(value));
        }
    }

    private static void rollback(Connection connection, Exception exception) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            exception.addSuppressed(rollbackException);
        }
    }
}
