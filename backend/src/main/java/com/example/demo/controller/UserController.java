package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 查询所有用户（列表展示）
     */
    @GetMapping
    public Result<List<User>> list() {
        return Result.success(userService.findAll());
    }

    /**
     * 按姓名搜索
     */
    @GetMapping("/search")
    public Result<List<User>> search(@RequestParam String name) {
        return Result.success(userService.searchByName(name));
    }

    /**
     * 根据 id 查询
     */
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Integer id) {
        User user = userService.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    /**
     * 新增用户
     */
    @PostMapping
    public Result<?> create(@RequestBody User user) {
        if (user.getName() == null || user.getName().isEmpty()) {
            return Result.error("姓名不能为空");
        }
        User result = userService.insert(user);
        return Result.success(result);
    }

    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody User user) {
        user.setId(id);
        boolean success = userService.update(user);
        if (success) {
            return Result.success("更新成功");
        }
        return Result.error("更新失败");
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        boolean success = userService.deleteById(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }
}
