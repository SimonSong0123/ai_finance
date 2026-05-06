package com.simon.finance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 智能财务报表系统启动类
 */
@SpringBootApplication(scanBasePackages = {"com.simon.finance"})
public class FinanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinanceApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  智能财务报表系统启动成功！");
        System.out.println("  访问地址: http://localhost:8080");
        System.out.println("  API文档: http://localhost:8080/swagger-ui/index.html");
        System.out.println("  前端页面: http://localhost:8080/templates/ai-chat.html");
        System.out.println("========================================\n");
    }
}
