package com.gaokao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gaokao.common.JwtUtil;
import com.gaokao.common.Result;
import com.gaokao.entity.User;
import com.gaokao.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserMapper userMapper;

    // ── 手机号登录 ──
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String nickname = body.getOrDefault("nickname", "考生");

        User u = userMapper.selectOne(
            new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (u == null) {
            u = new User();
            u.setPhone(phone);
            u.setNickname(nickname);
            u.setRole("user");
            u.setCreatedAt(LocalDateTime.now());
            u.setUpdatedAt(LocalDateTime.now());
            userMapper.insert(u);
        }

        String token = JwtUtil.generate(u.getId(), u.getRole());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("token", token);
        result.put("userId", u.getId());
        result.put("nickname", u.getNickname());
        result.put("role", u.getRole());
        return Result.success(result);
    }

    // ── 获取当前用户信息 ──
    @GetMapping("/me")
    public Result<User> me(HttpServletRequest req) {
        Long uid = (Long) req.getAttribute("userId");
        User u = userMapper.selectById(uid);
        if (u != null) u.setOpenid(null); // 不暴露敏感字段
        return Result.success(u);
    }

    // ── 注销账号 ──
    @DeleteMapping("/me")
    public Result<String> deleteMe(HttpServletRequest req) {
        Long uid = (Long) req.getAttribute("userId");
        User u = userMapper.selectById(uid);
        if (u == null) return Result.error("用户不存在");
        if ("admin".equals(u.getRole())) return Result.error("管理员账号请联系上级注销");
        userMapper.deleteById(uid);
        return Result.success("账号已注销");
    }

    // ── 更新昵称 ──
    @PutMapping("/me")
    public Result<User> updateMe(@RequestBody Map<String, String> body, HttpServletRequest req) {
        Long uid = (Long) req.getAttribute("userId");
        User u = userMapper.selectById(uid);
        if (u == null) return Result.error("用户不存在");
        if (body.containsKey("nickname")) u.setNickname(body.get("nickname"));
        u.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(u);
        u.setOpenid(null);
        return Result.success(u);
    }
}
