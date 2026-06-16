package com.example.demo.service;

import com.example.demo.entity.UserT;

public interface UserTService {

    /** 用户注册 */
    UserT register(UserT userT);

    /** 用户登录 */
    UserT login(String name, String password);

    /** 修改密码 */
    boolean changePassword(String name, String oldPassword, String newPassword);

    /** 根据 id 查询 */
    UserT findById(Integer id);

    /** 根据用户名查询 */
    UserT findByName(String name);

    /** 更新头像 */
    boolean updateAvatar(Integer id, String avatar);
}
