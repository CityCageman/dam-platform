package com.dam.app.appmarket;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration;

@SpringBootApplication(exclude = {MybatisPlusAutoConfiguration.class}, scanBasePackages = {"com.dam.app.appmarket", "com.dam.platform.common"})
public class AppMarketApplication {
    public static void main(String[] args) {
        SpringApplication.run(AppMarketApplication.class, args);
    }
}
