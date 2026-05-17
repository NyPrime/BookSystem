package Application.Controller;

import Application.Pojo.Book;
import Application.Pojo.Result.BookResult; // 导入统一响应类
import Application.Service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;

@RestController
@RequestMapping("/book")
@CrossOrigin(origins = "http://localhost:5173/")
public class bookController {

    @Autowired
    private BookService bookService;

    // 获取所有图书：用BookCommonResult包装列表数据
    @RequestMapping("/getAllBooks")
    public BookResult getAllBooks(){
        ArrayList<Book> books = bookService.getAllBooks();
        // 调用success方法，将图书列表放入data字段
        return BookResult.success(books);
    }

    // 根据ID获取图书：用BookCommonResult包装单本图书数据
    @RequestMapping("/getBookById")
    public BookResult getBookByID(int bookID){
        Book book = bookService.getBookByID(bookID);
        // 若查询不到图书，可返回失败响应（可选优化）
        if (book == null) {
            return BookResult.fail("未找到ID为" + bookID + "的图书");
        }
        return BookResult.success(book);
    }

}