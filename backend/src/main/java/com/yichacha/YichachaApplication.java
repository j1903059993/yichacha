package com.yichacha;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.yichacha.module.*.mapper")
public class YichachaApplication {

    public static void main(String[] args) {
        SpringApplication.run(YichachaApplication.class, args);
    }
}
