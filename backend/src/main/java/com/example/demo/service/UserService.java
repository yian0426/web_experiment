package com.example.demo.service;

import com.example.demo.entity.User;
import java.util.List;

public interface UserService {

    /** 查询所有 */
    List<User> findAll();

    /** 根据 id 查询 */
    User findById(Integer id);

    /** 新增 */
    User insert(User user);

    /** 更新 */
    boolean update(User user);

    /** 删除 */
    boolean deleteById(Integer id);

    /** 按姓名搜索 */
    List<User> searchByName(String name);
}
