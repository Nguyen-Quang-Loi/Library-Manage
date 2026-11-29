package Services;

import Repositories.BooksRepository;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import model.Book;

public class BooksService {
    private final BooksRepository repository;

    public BooksService() {
        this(new BooksRepository());
    }

    public BooksService(BooksRepository repository) {
        this.repository = repository;
    }

    public List<Book> getAllBooks() throws SQLException {
        return repository.findAll();
    }

    public Optional<Book> getBook(String bookId) throws SQLException {
        ServiceValidator.requireText(bookId, "Book ID", 20);
        return repository.findById(bookId.trim());
    }

    public List<Book> searchBooksByTitle(String title) throws SQLException {
        ServiceValidator.requireText(title, "Title", 255);
        return repository.searchByTitle(title.trim());
    }

    public void addBook(Book book) throws SQLException { 
        if (book != null && (book.getStatus() == null || book.getStatus().trim().isEmpty())) {
            book.setStatus("active");// isEmpty : trống , kiểm tra chuỗi có rỗng khoong 
        }
        if (book != null && book.getStatus() != null) {
            book.setStatus(book.getStatus().trim().toLowerCase(java.util.Locale.ROOT));
        }
        ServiceValidator.validateBook(book); // Validator: xác thực
        repository.insert(book);
    }

    public boolean updateBook(Book book) throws SQLException {
        if (book != null && book.getStatus() != null) {
            book.setStatus(book.getStatus().trim().toLowerCase(java.util.Locale.ROOT));
        }
        ServiceValidator.validateBook(book);
        return repository.update(book);
    }

    public boolean deactivateBook(String bookId) throws SQLException {
        Book book = getBook(bookId).orElse(null);
        if (book == null) {
            return false;
        }
        book.setStatus("inactive");
        return repository.update(book);
    }

    public boolean deleteBook(String bookId) throws SQLException {
        ServiceValidator.requireText(bookId, "Book ID", 20);
        return repository.deleteById(bookId.trim());
    }
 
}

