package Application;

import Application.Pojo.Book;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.ComponentScan;

//手动指定
//@ComponentScan(basePackages = "Application")
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        ApplicationContext ac =  SpringApplication.run(Application.class, args);

//        Country country = ac.getBean(Country.class);
//        System.out.println(ac.getBean("province"));
//        System.out.println(country);

    }
}

