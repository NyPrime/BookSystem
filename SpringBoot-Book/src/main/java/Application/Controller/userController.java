package Application.Controller;

import Application.Pojo.User;
import Application.Pojo.Result.LoginResult;
import Application.Service.UserService;
import Application.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "http://localhost:5173/")
public class userController {

    @Autowired
    private UserService userService;

    @RequestMapping("/userLogin")
    public LoginResult login(@RequestBody User user) {
        try {
            // 获取前端传递的账号密码
            int userID = user.getUserID();
            String userPassword = user.getUserPassword();

            // 调用Service验证用户（验证成功返回用户信息，失败抛异常）
            User loginUser = userService.userLogin(userID, userPassword);

            // 生成Token（使用之前的JwtUtils工具类）
            String token = JwtUtils.generateToken(userID);

            System.out.println("生成Token成功"+ token);
            System.out.println(LoginResult.success(token, loginUser));

            // 返回成功响应（包含Token和用户信息）
            return LoginResult.success(token, loginUser);
        } catch (RuntimeException e) {
            // 捕获Service层抛出的异常（用户不存在/密码错误）
            return LoginResult.fail(e.getMessage());
        }
    }
}
