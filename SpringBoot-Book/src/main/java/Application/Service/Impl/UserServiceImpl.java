package Application.Service.Impl;

import Application.Mapper.UserMapper;
import Application.Pojo.User;
import Application.Service.UserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public User userLogin(int userID, String userPassword) {
        //根据用户ID查询数据库
        User user = userMapper.getUserById(userID);

        //若无用户
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        //密码错误
        if (!user.getUserPassword().equals(userPassword)) {
            throw new RuntimeException("密码错误");
        }
        //隐藏密码，避免返回前端
        user.setUserPassword("");
        //返回用户对象
        return user;
    }
}
