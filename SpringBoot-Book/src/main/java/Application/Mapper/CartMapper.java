package Application.Mapper;

import Application.Pojo.Cart;
import org.apache.ibatis.annotations.*;

import java.util.ArrayList;

@Mapper
public interface CartMapper {

    // 获取用户的购物车（查询语句，保留@Results做结果映射）
    @Select("select * from user_cart where User_ID = #{userID}")
    @Results({
            @Result(column = "User_ID", property = "userID"), // 数据库列User_ID→对象属性userID
            @Result(column = "Book_ID", property = "bookID"), // 补充其他列的映射（如果需要）
            @Result(column = "Book_Number", property = "bookNumber")
    })
    public ArrayList<Cart> getCartByUserID(@Param("userID") int userID); // 添@Param指定参数名


    // 添加商品（增删改语句移除@Results，修正SQL和占位符）
    @Insert("insert into user_cart (User_ID, Book_ID, Book_Number) values (#{userID}, #{bookID}, #{bookNumber})")
    public int InsertCart(
            @Param("userID") int userID,
            @Param("bookID") int bookID,
            @Param("bookNumber") int bookNumber
    ); // 多参数添加@Param


    // 商品数量加一
    @Update("update user_cart set Book_Number = Book_Number + 1 where User_ID = #{userID} and Book_ID = #{bookID}")
    public int IncrementCart(
            @Param("userID") int userID,
            @Param("bookID") int bookID
    );


    // 商品数量减一
    @Update("update user_cart set Book_Number = Book_Number - 1 where User_ID = #{userID} and Book_ID = #{bookID}")
    public int DecrementCart(
            @Param("userID") int userID,
            @Param("bookID") int bookID
    );

    // 删除单个商品
    @Delete("delete from user_cart where User_ID = #{userID} and Book_ID = #{bookID}")
    public int DeleteGood(
            @Param("userID") int userID,
            @Param("bookID") int bookID
    );

    // 清空购物车
    @Delete("delete from user_cart where User_ID = #{userID}")
    public int DeleteCart(@Param("userID") int userID);

}
