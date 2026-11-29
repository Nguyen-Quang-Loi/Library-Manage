package Repositories;

import database.DatabaseConnection;
import model.BookCopies;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookCopiesRepository {
    private static final String SELECT_COLUMNS =
            "SELECT copy_id, book_id, copy_code, copy_status, created_at "
                    + "FROM dbo.book_copies";

    public List<BookCopies> findAll() throws SQLException {
        List<BookCopies> copies = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     SELECT_COLUMNS + " ORDER BY copy_id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                copies.add(mapRow(resultSet));
            }
        }
        return copies;
    }

    public Optional<BookCopies> findById(String copyId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     SELECT_COLUMNS + " WHERE copy_id = ?")) {
            statement.setString(1, copyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        ? Optional.of(mapRow(resultSet))
                        : Optional.empty();
            }
        }
    }

    public List<BookCopies> findByBookId(String bookId) throws SQLException {
        List<BookCopies> copies = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     SELECT_COLUMNS + " WHERE book_id = ? ORDER BY copy_id")) {
            statement.setString(1, bookId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    copies.add(mapRow(resultSet));
                }
            }
        }
        return copies;
    }

    public boolean borrowCopy(String copyId) throws SQLException {
        String sql = "UPDATE dbo.book_copies "
                + "SET copy_status = 'borrowed' "
                + "WHERE copy_id = ? AND copy_status = 'available'";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, copyId);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean returnCopy(String copyId) throws SQLException {
        String sql = "UPDATE dbo.book_copies "
                + "SET copy_status = 'available' "
                + "WHERE copy_id = ? AND copy_status = 'borrowed'";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, copyId);
            return statement.executeUpdate() == 1;
        }
    }

    public void insert(BookCopies copy) throws SQLException {
        String sql = "INSERT INTO dbo.book_copies "
                + "(copy_id, book_id, copy_code, copy_status) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, copy.getCopyId());
            statement.setString(2, copy.getBookId());
            statement.setString(3, copy.getCopyCode());
            statement.setString(4, copy.getCopyStatus());
            statement.executeUpdate();
        }
    }

    public boolean update(BookCopies copy) throws SQLException {
        String sql = "UPDATE dbo.book_copies "
                + "SET book_id = ?, copy_code = ?, copy_status = ? WHERE copy_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, copy.getBookId());
            statement.setString(2, copy.getCopyCode());
            statement.setString(3, copy.getCopyStatus());
            statement.setString(4, copy.getCopyId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean deleteById(String copyId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM dbo.book_copies WHERE copy_id = ?")) {
            statement.setString(1, copyId);
            return statement.executeUpdate() == 1;
        }
    }

    private static BookCopies mapRow(ResultSet resultSet) throws SQLException {
        BookCopies copy = new BookCopies();
        copy.setCopyId(resultSet.getString("copy_id"));
        copy.setBookId(resultSet.getString("book_id"));
        copy.setCopyCode(resultSet.getString("copy_code"));
        copy.setCopyStatus(resultSet.getString("copy_status"));
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        copy.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        return copy;
    }
}
