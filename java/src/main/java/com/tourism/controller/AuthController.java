package com.tourism.controller;

import com.tourism.config.JwtUtil;
import com.tourism.entity.AdminUser;
import com.tourism.repository.AdminUserRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // 流动密钥：每次启动随机生成，打印到控制台
    private static String REGISTER_SECRET;

    static {
        REGISTER_SECRET = UUID.randomUUID().toString().substring(0, 8);
    }

    @Autowired
    private AdminUserRepository adminUserRepository;

    @Autowired
    private JwtUtil jwtUtil;

    // 获取流动密钥（供前端注册页调用，也可直接看控制台）
    @GetMapping("/secret")
    public Map<String, Object> getSecret() {
        Map<String, Object> res = new HashMap<>();
        res.put("secret", REGISTER_SECRET);
        return res;
    }

    // 注册
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> body) {
        Map<String, Object> res = new HashMap<>();
        String username = body.get("username");
        String password = body.get("password");
        String secret = body.get("secret");

        if (secret == null || !secret.equals(REGISTER_SECRET)) {
            res.put("success", false);
            res.put("message", "流动密钥错误，请联系管理员获取启动控制台中的密钥");
            return res;
        }
        if (username == null || username.trim().length() < 3) {
            res.put("success", false);
            res.put("message", "用户名至少3个字符");
            return res;
        }
        if (password == null || password.length() < 4) {
            res.put("success", false);
            res.put("message", "密码至少4个字符");
            return res;
        }
        if (adminUserRepository.existsByUsername(username.trim())) {
            res.put("success", false);
            res.put("message", "用户名已存在");
            return res;
        }

        AdminUser user = new AdminUser();
        user.setUsername(username.trim());
        String hash = BCrypt.hashpw(password, BCrypt.gensalt(12));
        user.setPasswordHash(hash);
        user.setCreatedAt(java.time.LocalDateTime.now());

        adminUserRepository.save(user);

        res.put("success", true);
        res.put("message", "注册成功，请登录");
        return res;
    }

    // 登录
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        Map<String, Object> res = new HashMap<>();
        String username = body.get("username");
        String password = body.get("password");

        if (username == null || password == null) {
            res.put("success", false);
            res.put("message", "用户名和密码不能为空");
            return res;
        }

        var opt = adminUserRepository.findByUsername(username.trim());
        if (opt.isEmpty()) {
            res.put("success", false);
            res.put("message", "用户名或密码错误");
            return res;
        }

        AdminUser user = opt.get();
        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            res.put("success", false);
            res.put("message", "用户名或密码错误");
            return res;
        }

        String token = jwtUtil.generateToken(user.getUsername());
        res.put("success", true);
        res.put("token", token);
        res.put("username", user.getUsername());
        return res;
    }

    // 验证 token
    @GetMapping("/verify")
    public Map<String, Object> verify(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Map<String, Object> res = new HashMap<>();
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            res.put("valid", false);
            return res;
        }
        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            res.put("valid", false);
            return res;
        }
        res.put("valid", true);
        res.put("username", jwtUtil.getUsernameFromToken(token));
        return res;
    }
}
