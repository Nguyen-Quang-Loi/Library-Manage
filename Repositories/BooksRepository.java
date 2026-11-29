package Repositories;

import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.Book;

public class BooksRepository {
    private static final String SELECT_COLUMNS =
            "SELECT b.book_id, b.title, author.author_id, b.category_id, "
                    + "b.publisher_id, b.publication_year, "
                    + "(SELECT COUNT(*) FROM dbo.book_copies c "
                    + "WHERE c.book_id = b.book_id) AS total_copies, b.status "
                    + "FROM dbo.books b "
                    + "OUTER APPLY (SELECT TOP (1) ba.author_id "
                    + "FROM dbo.book_authors ba WHERE ba.book_id = b.book_id "
                    + "ORDER BY ba.author_id) author";

    public List<Book> findAll() throws SQLException {
        List<Book> books = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     SELECT_COLUMNS + " ORDER BY b.title, b.book_id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) { // next duyệt qua 4 bưocws
                books.add(mapRow(resultSet)); // mapRow tạo thành
                                              // 1 đối tượng thêm vào book
            }
        }
        return books;
    }

    public Optional<Book> findById(String bookId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     SELECT_COLUMNS + " WHERE b.book_id = ?")) {
            statement.setString(1, bookId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() // trua hoặc false
                        ? Optional.of(mapRow(resultSet))
                        : Optional.empty();
            }
        }
    }

    public Optional<Book> searchByTitle(String title) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     SELECT_COLUMNS + " WHERE b.title LIKE ? ORDER BY b.title, b.book_id")) {
            statement.setString(1, title);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        ? Optional.of(mapRow(resultSet))
                        : Optional.empty();
            }
        }
        }

    public void insert(Book book) throws SQLException {
        String sql = "INSERT INTO dbo.books "
                + "(book_id, title, category_id, publisher_id, publication_year, "
                + "min_reader_age, status) VALUES (?, ?, ?, ?, ?, 0, ?)";
        try (Connection connection = DatabaseConnection.getConnection()) {
                        connection.setAutoCommit(false);
            try {
                insertBookRow(connection, sql, book);
                addAuthorLink(connection, book);
                connection.commit();
            } catch (SQLException | RuntimeException exception) { // sử lý lỗi
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public boolean update(Book book) throws SQLException {
        String sql = "UPDATE dbo.books SET title = ?, category_id = ?, "
                + "publisher_id = ?, publication_year = ?, status = ?, "
                + "updated_at = GETDATE() WHERE book_id = ?";
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int updatedRows;
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, book.getTitle());
                    statement.setString(2, book.getCategoryId());
                    statement.setString(3, book.getPublisherId());
                    statement.setInt(4, book.getPublicationYear());
                    statement.setString(5, book.getStatus());
                    statement.setString(6, book.getBookId());
                    updatedRows = statement.executeUpdate();
                }
                if (updatedRows == 0) {
                    connection.rollback();
                    return false;
                }
                addAuthorLink(connection, book);
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public boolean deleteById(String bookId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM dbo.books WHERE book_id = ?")) {
            statement.setString(1, bookId);
            return statement.executeUpdate() == 1;
        }
    }

    private static void insertBookRow(Connection connection, String sql, Book book)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, book.getBookId());
            statement.setString(2, book.getTitle());
            statement.setString(3, book.getCategoryId());
            statement.setString(4, book.getPublisherId());
            statement.setInt(5, book.getPublicationYear());
            statement.setString(6, book.getStatus());
            statement.executeUpdate();
        }
    }

    private static void addAuthorLink(Connection connection, Book book) throws SQLException {
        if (book.getAuthorId() != null && !book.getAuthorId().trim().isEmpty()) {
            try (PreparedStatement insert = connection.prepareStatement(
                    "INSERT INTO dbo.book_authors (book_id, author_id) "
                            + "SELECT ?, ? WHERE NOT EXISTS (SELECT 1 FROM dbo.book_authors "
                            + "WHERE book_id = ? AND author_id = ?)")) {
                insert.setString(1, book.getBookId());
                insert.setString(2, book.getAuthorId());
                insert.setString(3, book.getBookId());
                insert.setString(4, book.getAuthorId());
                insert.executeUpdate(); // thực thì insert và trả về số dòng đã thêm
            }
        }
    }

    private static void rollback(Connection connection, Exception exception) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            exception.addSuppressed(rollbackException);
        }
    }

    private static Book mapRow(ResultSet resultSet) throws SQLException {
        Book book = new Book();
        book.setBookId(resultSet.getString("book_id"));
        book.setTitle(resultSet.getString("title"));
        book.setAuthorId(resultSet.getString("author_id"));
        book.setCategoryId(resultSet.getString("category_id"));
        book.setPublisherId(resultSet.getString("publisher_id"));
        int year = resultSet.getInt("publication_year");
        book.setPublicationYear(resultSet.wasNull() ? 0 : year);
        book.setTotalCopies(resultSet.getInt("total_copies"));
        book.setStatus(resultSet.getString("status"));
        return book;
    }
}

   
