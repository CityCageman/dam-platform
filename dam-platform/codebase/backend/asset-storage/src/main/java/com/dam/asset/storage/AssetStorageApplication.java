package com.dam.asset.storage;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class, MybatisPlusAutoConfiguration.class},
        scanBasePackages = {"com.dam.asset.storage", "com.dam.platform.common"})
public class AssetStorageApplication {
    public static void main(String[] args) {
        SpringApplication.run(AssetStorageApplication.class, args);
    }
}
