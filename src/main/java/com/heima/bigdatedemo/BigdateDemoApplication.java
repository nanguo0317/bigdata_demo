package com.heima.bigdatedemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

@MapperScan("com.heima.bigdatedemo.mapper")
@SpringBootApplication
public class BigdateDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(BigdateDemoApplication.class, args);
    }

}
