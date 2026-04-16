package com.agenttallybook;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.agenttallybook.mapper")
@SpringBootApplication
public class TallybookApplication {

    public static void main(String[] args) {
        SpringApplication.run(TallybookApplication.class, args);
    }
}
