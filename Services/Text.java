package Services;

import java.sql.SQLException;
import repository.BooksRepository;
import model.Book;

public class Text {
     public static void main(String[] args) {
        BooksRepository b = new BooksRepository();
          b.insertt( "B0001",       // Mã sách chưa tồn tại, tối đa 20 ký tự
    "Tên sách",    
    "A0001",       // Mã tác giả đã có; dùng null nếu chưa có tác giả
    "C001",        // Mã thể loại đã có; có thể dùng null
    "P001",        // Mã nhà xuất bản đã có; có thể dùng null
    2024,          // Năm xuất bản: từ 0 đến 65535
    0,             // Số bản: được tính từ các bản sao thực tế
    "active"); 
    }
}
    
