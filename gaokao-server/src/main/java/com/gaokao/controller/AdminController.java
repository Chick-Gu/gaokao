package com.gaokao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gaokao.common.Result;
import com.gaokao.entity.User;
import com.gaokao.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserMapper userMapper;

    // ── 用户列表（分页+搜索） ──
    @GetMapping("/users")
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<User> w = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty())
            w.and(q -> q.like(User::getPhone, keyword).or().like(User::getNickname, keyword));
        w.orderByDesc(User::getCreatedAt);
        IPage<User> p = userMapper.selectPage(new Page<>(page, size), w);
        p.getRecords().forEach(u -> u.setOpenid(null)); // 脱敏
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", p.getRecords());
        data.put("total", p.getTotal());
        data.put("page", p.getCurrent());
        data.put("pages", p.getPages());
        return Result.success(data);
    }

    // ── 创建/编辑用户 ──
    @PostMapping("/users")
    public Result<User> save(@RequestBody User user) {
        user.setUpdatedAt(LocalDateTime.now());
        if (user.getId() != null) {
            userMapper.updateById(user);
        } else {
            user.setCreatedAt(LocalDateTime.now());
            userMapper.insert(user);
        }
        user.setOpenid(null);
        return Result.success(user);
    }

    // ── 删除用户 ──
    @DeleteMapping("/users/{id}")
    public Result<String> delete(@PathVariable Long id) {
        User u = userMapper.selectById(id);
        if (u == null) return Result.error("用户不存在");
        userMapper.deleteById(id);
        return Result.success("已删除");
    }

    // ── 批量删除 ──
    @PostMapping("/users/batch-delete")
    public Result<String> batchDelete(@RequestBody Map<String, List<Long>> body) {
        userMapper.deleteBatchIds(body.get("ids"));
        return Result.success("已批量删除");
    }

    // ── 统计 ──
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("total", userMapper.selectCount(null));
        s.put("admins", userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, "admin")));
        s.put("today", userMapper.selectCount(
            new LambdaQueryWrapper<User>().ge(User::getCreatedAt, LocalDateTime.now().toLocalDate())));
        return Result.success(s);
    }
}
