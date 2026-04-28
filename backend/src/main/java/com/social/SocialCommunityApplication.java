package com.social;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.social.mapper")
public class SocialCommunityApplication {

    public static void main(String[] args) {
        SpringApplication.run(SocialCommunityApplication.class, args);
    }
}
