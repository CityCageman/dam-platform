package com.dam.ai.modelgateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 模型网关服务启动类
 * <p>
 * 统一封装模型供应商调用：流式输出与一次性完成，业务服务不直接持有模型密钥。
 * 复用 platform-common 的统一响应、异常处理；不连接数据库（已排除数据源自动装配）。
 *
 * @author DAM Platform
 */
@EnableScheduling
@SpringBootApplication(scanBasePackages = {"com.dam.ai.modelgateway", "com.dam.platform.common"})
public class AiModelGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiModelGatewayApplication.class, args);
    }
}
