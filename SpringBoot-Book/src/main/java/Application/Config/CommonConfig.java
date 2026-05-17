package Application.Config;

import Application.Pojo.Book;
import Application.Pojo.Cart;
import Application.Pojo.User;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CommonConfig {
    //注入Bean对象
    @Bean
    public User user(){
        return new User();
    }

    @Bean
    public Book book(){
        return new Book();
    }

    @Bean
    public Cart cart(){
        return new Cart();
    }
}
