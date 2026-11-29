package Services;

import model.Book;
import model.BookCopies;
import model.Readers;
import model.Users;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Locale;

public final class ServiceValidator {
    private ServiceValidator() {
    }

    public static void validateBook(Book book) {
        requireNotNull(book, "Book");
        requireText(book.getBookId(), "Book ID", 20);
        requireText(book.getTitle(), "Title", 255);
        requireOptionalText(book.getAuthorId(), "Author ID", 10);
        requireOptionalText(book.getCategoryId(), "Category ID", 10);
        requireOptionalText(book.getPublisherId(), "Publisher ID", 50);
        if (book.getPublicationYear() < 0 || book.getPublicationYear() > 65535) {
            throw new IllegalArgumentException("Publication year must be between 0 and 65535.");
        }
        if (book.getTotalCopies() < 0) {
            throw new IllegalArgumentException("Total copies cannot be negative.");
        }
        requireChoice(book.getStatus(), "Book status", "active", "inactive");
    }

    public static void validateBookCopy(BookCopies copy) {
        requireNotNull(copy, "Book copy");
        requireText(copy.getCopyId(), "Copy ID", 5);
        requireText(copy.getBookId(), "Book ID", 20);
        requireText(copy.getCopyCode(), "Copy code", 50);
        requireChoice(copy.getCopyStatus(), "Copy status",
                "available", "borrowed", "maintenance", "retired");
    }

    public static void validateUser(Users user) {
        requireNotNull(user, "User");
        requireText(user.getUserId(), "User ID", 30);
        requireText(user.getUsername(), "Username", 50);
        requireText(user.getPasswordHash(), "Password hash", 255);
        requireText(user.getFullName(), "Full name", 150);
        requireText(user.getPhone(), "Phone", 10);
        requireOptionalText(user.getEmail(), "Email", 255);
        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()
                && !user.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Email address is invalid.");
        }
        requireNotNull(user.getRole(), "User role");
        requireText(user.getRole().getRoleId(), "Role ID", 30);
    }

    public static void validateReader(Readers reader) {
        validateUser(reader);
        requireText(reader.getCitizenId(), "Citizen ID", 20);
        if (reader.getDate() != null && reader.getDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth cannot be in the future.");
        }
    }

    public static void requireText(String value, String field, int maxLength) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        if (value.trim().length() > maxLength) {
            throw new IllegalArgumentException(
                    field + " cannot exceed " + maxLength + " characters.");
        }
    }

    public static void requireOptionalText(String value, String field, int maxLength) {
        if (value != null && value.trim().length() > maxLength) {
            throw new IllegalArgumentException(
                    field + " cannot exceed " + maxLength + " characters.");
        }
    }

    private static void requireChoice(String value, String field, String... allowedValues) {
        if (value == null || Arrays.stream(allowedValues)
                .noneMatch(allowed -> allowed.equals(value.trim().toLowerCase(Locale.ROOT)))) {
            throw new IllegalArgumentException(
                    field + " must be one of: " + String.join(", ", allowedValues) + ".");
        }
    }

    private static void requireNotNull(Object value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " is required.");
        }
    }
}
