package Application.Service;

import Application.Pojo.User;

public interface UserService {
    public User userLogin(int userID, String userPassword);
}
