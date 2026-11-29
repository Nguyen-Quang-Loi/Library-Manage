package Services;

import java.sql.SQLException;
import java.util.Scanner;

import model.Book;

public class Text {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Ma sach: ");
            String bookId = scanner.nextLine();

            System.out.print("Ten sach: ");
            String title = scanner.nextLine();

            System.out.print("Ma tac gia (Enter neu khong co): ");
            String authorId = readOptional(scanner);

            System.out.print("Ma the loai (Enter neu khong co): ");
            String categoryId = readOptional(scanner);

            System.out.print("Ma nha xuat ban (Enter neu khong co): ");
            String publisherId = readOptional(scanner);

            System.out.print("Nam xuat ban: ");
            int publicationYear = Integer.parseInt(scanner.nextLine().trim());

            Book book = new Book(
                    bookId,
                    title,
                    authorId,
                    categoryId,
                    publisherId,
                    publicationYear,
                    0,
                    "active"
            );

            BooksService booksService = new BooksService();
            booksService.addBook(book);
            System.out.println("Them sach thanh cong.");
        } catch (IllegalArgumentException exception) {
            System.out.println("Thong tin sach khong hop le: " + exception.getMessage());
        } catch (SQLException exception) {
            System.out.println("Khong the luu sach vao database: " + exception.getMessage());
        }
    }

    private static String readOptional(Scanner scanner) {
        String value = scanner.nextLine().trim();
        return value.isEmpty() ? null : value;
    }
}
    
