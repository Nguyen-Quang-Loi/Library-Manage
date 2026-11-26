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
     public static void main(String[] args) {
       BooksService booksService = new BooksService();

       Book book = new Book(
    "B0001",       // Mã sách chưa tồn tại, tối đa 20 ký tự
    "Tên sách",    // Bắt buộc
    "A0001",       // Mã tác giả đã có; dùng null nếu chưa có tác giả
    "C001",        // Mã thể loại đã có; có thể dùng null
    "P001",        // Mã nhà xuất bản đã có; có thể dùng null
    2024,          // Năm xuất bản: từ 0 đến 65535
    0,             // Số bản: được tính từ các bản sao thực tế
    "active"
);
 try {
    booksService.addBook(book);
    System.out.println("Thêm sách thành công");
} catch (IllegalArgumentException e) {
    System.out.println("Thông tin sách không hợp lệ: " + e.getMessage());
} catch (SQLException e) {
    System.out.println("Không thể lưu sách: " + e.getMessage());
}
}
}
