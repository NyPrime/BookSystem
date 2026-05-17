// 测试类的包可以保持org.example.springboot，但需要显式指定主启动类
package org.example.springboot;

import Application.Application;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = Application.class) // 显式指定主启动类
public class ApplicationTests {
    @Test
    void contextLoads() {
    }
}