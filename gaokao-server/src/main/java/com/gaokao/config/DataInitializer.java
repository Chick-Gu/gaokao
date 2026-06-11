package com.gaokao.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gaokao.entity.User;
import com.gaokao.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;

    @Override
    public void run(String... args) {
        // 种子管理员：admin / admin
        if (!userMapper.exists(new LambdaQueryWrapper<User>().eq(User::getRole, "admin"))) {
            User admin = new User();
            admin.setPhone("admin");
            admin.setNickname("超级管理员");
            admin.setRole("admin");
            admin.setCreatedAt(LocalDateTime.now());
            admin.setUpdatedAt(LocalDateTime.now());
            userMapper.insert(admin);
            System.out.println("✅ 种子管理员已创建: phone=admin, nickname=超级管理员");
        }
    }
}
