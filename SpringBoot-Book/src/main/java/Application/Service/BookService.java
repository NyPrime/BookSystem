package Application.Service;

import Application.Pojo.Book;
import java.util.ArrayList;

public interface BookService {
    public ArrayList<Book> getAllBooks();
    public Book getBookByID(int book_ID);
}
