package Application.Mapper;
import Application.Pojo.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;


@Mapper
public interface UserMapper {
    @Select("select * from user_table where User_ID = #{ userID }")
    //显式映射数据库字段到实体类
    @Results({
            @Result(column = "User_ID", property = "userID"),
            @Result(column = "User_Name", property = "userName"),
            @Result(column = "User_Password", property = "userPassword"),
            @Result(column = "User_Type", property = "userType")
    })
    public User getUserById(int userID);
}
