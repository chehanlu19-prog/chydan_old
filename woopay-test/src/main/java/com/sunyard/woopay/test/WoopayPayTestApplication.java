package com.sunyard.woopay.test;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * @author pigx archetype
 *         <p>
 *         项目启动类
 */
@ComponentScan
@SpringBootApplication
public class WoopayPayTestApplication {
    public static void main(String[] args) {
        SpringApplication.run(WoopayPayTestApplication.class, args);
    }
}
