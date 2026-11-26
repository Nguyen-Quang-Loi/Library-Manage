package Repositories;

import database.DatabaseConnection;
import model.Role;
import model.Users;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsersRepository {
    private static final String SELECT_COLUMNS =
            "SELECT u.user_id, u.username, u.password_hash, u.full_name, "
                    + "u.email, u.phone, u.status, u.created_at, u.role_id, "
                    + "r.role_name, r.description AS role_description "
                    + "FROM dbo.users u LEFT JOIN dbo.roles r ON r.role_id = u.role_id";

    public List<Users> findAll() throws SQLException {
        List<Users> users = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     SELECT_COLUMNS + " ORDER BY u.full_name, u.user_id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                users.add(mapRow(resultSet));
            }
        }
        return users;
    }

    public Optional<Users> findById(String userId) throws SQLException {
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

    public Optional<Users> findByUsername(String username) throws SQLException {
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

    public void insert(Users user) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            insertUser(connection, user);
        }
    }

    public boolean update(Users user) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return updateUser(connection, user);
        }
    }

    public boolean deleteById(String userId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM dbo.users WHERE user_id = ?")) {
            statement.setString(1, userId);
            return statement.executeUpdate() == 1;
        }
    }

    void insertUser(Connection connection, Users user) throws SQLException {
        String sql = "INSERT INTO dbo.users "
                + "(user_id, role_id, username, password_hash, full_name, email, phone, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUserId());
            statement.setString(2, user.getRole().getRoleId());
            statement.setString(3, user.getUsername());
            statement.setString(4, user.getPasswordHash());
            statement.setString(5, user.getFullName());
            setNullableString(statement, 6, user.getEmail());
            statement.setString(7, user.getPhone());
            statement.setString(8, user.isActive() ? "active" : "restricted");
            statement.executeUpdate();
        }
    }

    boolean updateUser(Connection connection, Users user) throws SQLException {
        String sql = "UPDATE dbo.users SET role_id = ?, username = ?, "
                + "password_hash = ?, full_name = ?, email = ?, phone = ?, status = ? "
                + "WHERE user_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getRole().getRoleId());
            statement.setString(2, user.getUsername());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getFullName());
            setNullableString(statement, 5, user.getEmail());
            statement.setString(6, user.getPhone());
            statement.setString(7, user.isActive() ? "active" : "restricted");
            statement.setString(8, user.getUserId());
            return statement.executeUpdate() == 1;
        }
    }

    private static void setNullableString(PreparedStatement statement, int index, String value)
            throws SQLException {
        if (value == null || value.trim().isEmpty()) {
            statement.setNull(index, java.sql.Types.VARCHAR);
        } else {
            statement.setString(index, value);
        }
    }

    static Users mapRow(ResultSet resultSet) throws SQLException {
        Users user = new Users();
        user.setUserId(resultSet.getString("user_id"));
        user.setUsername(resultSet.getString("username"));
        user.setPasswordHash(resultSet.getString("password_hash"));
        user.setFullName(resultSet.getString("full_name"));
        user.setEmail(resultSet.getString("email"));
        user.setPhone(resultSet.getString("phone"));
        user.setActive("active".equalsIgnoreCase(resultSet.getString("status")));
        String roleId = resultSet.getString("role_id");
        user.setRole(roleId == null ? null : new Role(
                roleId,
                resultSet.getString("role_name"),
                resultSet.getString("role_description")));
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        user.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        return user;
    }
}
