package Application.Service.Impl;

import Application.Mapper.BookMapper;
import Application.Pojo.Book;
import Application.Service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class BookServiceImpl implements BookService {

    // 图片基础URL（与静态资源映射的URL前缀一致）
    // 若前端与后端端口不同，需写完整路径（含IP和端口）
    private static final String BASE_IMAGE_URL = "http://localhost:9090/book-img/";

    @Autowired
    private final BookMapper bookMapper;

    public BookServiceImpl(BookMapper bookMapper) {
        this.bookMapper = bookMapper;
    }

    @Override
    public ArrayList<Book> getAllBooks() {
        ArrayList<Book> books = bookMapper.getAllBooks();

        // 为每本书拼接完整图片URL
        for (Book book : books) {
            String imageName = book.getBookImgUrl();  // 从数据库获取图片文件名（如1.jpg）

            // 处理图片不存在的情况（使用默认图）
            if (imageName == null || imageName.isEmpty()) {
                book.setBookImgUrl(BASE_IMAGE_URL + "default.png");
            } else {
                book.setBookImgUrl(BASE_IMAGE_URL + imageName);  // 拼接完整URL
            }
        }

        return books;
    }

    @Override
    public Book getBookByID(int book_ID) {
        Book book = bookMapper.getBookByID(book_ID);
        if (book != null) {
            String imageName = book.getBookImgUrl();
            book.setBookImgUrl(imageName != null ? BASE_IMAGE_URL + imageName : BASE_IMAGE_URL + "default.png");
        }
        return book;
    }

}
