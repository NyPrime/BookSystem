package Application.Mapper;
import Application.Pojo.Book;
import java.util.ArrayList;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface BookMapper {
    // 获取所有图书：添加字段映射
    @Select("select * from books_table")
    @Results({
            @Result(column = "Book_ID", property = "bookID"),       // 数据库字段Book_ID → 实体属性bookID
            @Result(column = "Book_Name", property = "bookName"),   // Book_Name → bookName
            @Result(column = "Book_Author", property = "bookAuthor"), // Book_Author → bookAuthor
            @Result(column = "Book_Price", property = "bookPrice"),   // Book_Price → bookPrice
            @Result(column = "Book_Type", property = "bookType"),     // Book_Type → bookType
            @Result(column = "BookImg_Url", property = "bookImgUrl") // Book_Img_Url → bookImgUrl（根据实际数据库字段名调整）
    })
    public ArrayList<Book> getAllBooks();

    // 根据ID获取图书：添加字段映射
    @Select("select * from books_table where Book_ID=#{bookID}")
    @Results({
            @Result(column = "Book_ID", property = "bookID"),
            @Result(column = "Book_Name", property = "bookName"),
            @Result(column = "Book_Author", property = "bookAuthor"),
            @Result(column = "Book_Price", property = "bookPrice"),
            @Result(column = "Book_Type", property = "bookType"),
            @Result(column = "BookImg_Url", property = "bookImgUrl")
    })
    public Book getBookByID(int bookID);
}
