package Services;

import Repositories.BookCopiesRepository;
import model.BookCopies;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class BookCopiesService {
    private final BookCopiesRepository repository;

    public BookCopiesService() {
        this(new BookCopiesRepository());
    }

    public BookCopiesService(BookCopiesRepository repository) {
        this.repository = repository;
    }

    public List<BookCopies> getAllCopies() throws SQLException {
        return repository.findAll();
    }

    public Optional<BookCopies> getCopy(String copyId) throws SQLException {
        ServiceValidator.requireText(copyId, "Copy ID", 5);
        return repository.findById(copyId.trim());
    }

    public List<BookCopies> getCopiesForBook(String bookId) throws SQLException {
        ServiceValidator.requireText(bookId, "Book ID", 20);
        return repository.findByBookId(bookId.trim());
    }

    public void addCopy(BookCopies copy) throws SQLException {
        if (copy != null && (copy.getCopyStatus() == null
                || copy.getCopyStatus().trim().isEmpty())) {
            copy.setCopyStatus("available");
        }
        if (copy != null && copy.getCopyStatus() != null) {
            copy.setCopyStatus(copy.getCopyStatus().trim().toLowerCase(java.util.Locale.ROOT));
        }
        ServiceValidator.validateBookCopy(copy);
        repository.insert(copy);
    }

    public boolean updateCopy(BookCopies copy) throws SQLException {
        if (copy != null && copy.getCopyStatus() != null) {
            copy.setCopyStatus(copy.getCopyStatus().trim().toLowerCase(java.util.Locale.ROOT));
        }
        ServiceValidator.validateBookCopy(copy);
        return repository.update(copy);
    }

    public boolean retireCopy(String copyId) throws SQLException {
        BookCopies copy = getCopy(copyId).orElse(null);
        if (copy == null) {
            return false;
        }
        copy.setCopyStatus("retired");
        return repository.update(copy);
    }

    public boolean borrowCopy(String copyId) throws SQLException {
        ServiceValidator.requireText(copyId, "Copy ID", 5);
        return repository.borrowCopy(copyId.trim());
    }

    public boolean returnCopy(String copyId) throws SQLException {
        ServiceValidator.requireText(copyId, "Copy ID", 5);
        return repository.returnCopy(copyId.trim());
    }

    public boolean deleteCopy(String copyId) throws SQLException {
        ServiceValidator.requireText(copyId, "Copy ID", 5);
        return repository.deleteById(copyId.trim());
    }
}
