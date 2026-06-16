package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.entity.UserT;
import com.example.demo.service.UserTService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    @Autowired
    private UserTService userTService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody UserT userT) {
        try {
            if (userT.getName() == null || userT.getName().isEmpty()) {
                return Result.error("用户名不能为空");
            }
            if (userT.getPassword() == null || userT.getPassword().isEmpty()) {
                return Result.error("密码不能为空");
            }
            UserT result = userTService.register(userT);
            if (result == null) {
                return Result.error("用户名已存在");
            }
            return Result.success("注册成功");
        } catch (Exception e) {
            log.error("注册时发生异常", e);
            return Result.error("注册失败，服务器内部错误");
        }
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> params) {
        try {
            String name = params.get("name");
            String password = params.get("password");
            if (name == null || name.isEmpty() || password == null || password.isEmpty()) {
                return Result.error("用户名和密码不能为空");
            }
            UserT user = userTService.login(name, password);
            if (user == null) {
                return Result.error("用户名或密码错误");
            }
            // 返回用户信息（不含密码）
            Map<String, Object> data = new HashMap<>();
            data.put("id", user.getId());
            data.put("name", user.getName());
            data.put("email", user.getEmail());
            data.put("avatar", user.getAvatar());
            return Result.success(data);
        } catch (Exception e) {
            log.error("登录时发生异常", e);
            return Result.error("登录失败，服务器内部错误");
        }
    }

    /**
     * 更新头像
     */
    @PostMapping("/updateAvatar")
    public Result<?> updateAvatar(@RequestBody Map<String, Object> params) {
        try {
            Object idObj = params.get("id");
            String avatar = (String) params.get("avatar");
            if (idObj == null || avatar == null) {
                return Result.error("参数不完整");
            }
            Integer id = ((Number) idObj).intValue();

            // 校验 base64 图片格式
            if (!avatar.startsWith("data:image/")) {
                return Result.error("头像数据格式无效，仅支持图片");
            }

            // 校验 base64 大小（不超过 8MB）
            long base64Size = avatar.length() * 3L / 4;
            if (base64Size > 8 * 1024 * 1024) {
                return Result.error("头像文件过大，请压缩后重试");
            }

            boolean success = userTService.updateAvatar(id, avatar);
            if (success) {
                log.info("用户 {} 头像更新成功", id);
                return Result.success("头像更新成功");
            } else {
                log.warn("用户 {} 头像更新失败：未找到该用户", id);
                return Result.error("头像更新失败，用户不存在");
            }
        } catch (Exception e) {
            log.error("更新头像时发生异常", e);
            return Result.error("头像更新失败：" + e.getMessage());
        }
    }

    /**
     * 根据 id 获取用户信息
     */
    @GetMapping("/userInfo")
    public Result<?> userInfo(@RequestParam Integer id) {
        UserT user = userTService.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("name", user.getName());
        data.put("email", user.getEmail());
        data.put("avatar", user.getAvatar());
        return Result.success(data);
    }

    /**
     * 修改密码
     */
    @PostMapping("/changePassword")
    public Result<?> changePassword(@RequestBody Map<String, String> params) {
        String name = params.get("name");
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        if (name == null || oldPassword == null || newPassword == null) {
            return Result.error("参数不完整");
        }
        boolean success = userTService.changePassword(name, oldPassword, newPassword);
        if (success) {
            return Result.success("密码修改成功");
        }
        return Result.error("旧密码不正确或用户不存在");
    }
}
