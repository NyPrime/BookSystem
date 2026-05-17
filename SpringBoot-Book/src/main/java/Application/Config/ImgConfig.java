package Application.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ImgConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 前端访问URL：http://localhost:9090/book-images/1.jpg
        registry.addResourceHandler("/book-img/**")  // 前端访问的URL前缀（与目录名保持一致，方便记忆）
                .addResourceLocations("classpath:/book-img/");  // 相对路径配置（关键）
    }
}
