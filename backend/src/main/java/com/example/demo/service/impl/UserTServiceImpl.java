package com.example.demo.service.impl;

import com.example.demo.dao.UserTMapper;
import com.example.demo.entity.UserT;
import com.example.demo.service.UserTService;
import com.example.demo.util.Md5Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserTServiceImpl implements UserTService {

    private static final Logger log = LoggerFactory.getLogger(UserTServiceImpl.class);

    @Autowired
    private UserTMapper userTMapper;

    @Override
    public UserT register(UserT userT) {
        // 检查用户名是否已存在
        UserT existing = userTMapper.findByName(userT.getName());
        if (existing != null) {
            return null; // 用户名已存在
        }
        // 密码 MD5 加密后存储
        userT.setPassword(Md5Util.encrypt(userT.getPassword()));
        userT.setMoney(0f);
        userTMapper.insert(userT);
        return userT;
    }

    @Override
    public UserT login(String name, String password) {
        // 先根据用户名查找用户，再验证密码
        UserT user = userTMapper.findByName(name);
        if (user != null && Md5Util.verify(password, user.getPassword())) {
            return user;
        }
        return null;
    }

    @Override
    public boolean changePassword(String name, String oldPassword, String newPassword) {
        // 先验证旧密码
        UserT user = userTMapper.findByName(name);
        if (user == null || !Md5Util.verify(oldPassword, user.getPassword())) {
            return false;
        }
        // 更新为新密码（MD5加密）
        int rows = userTMapper.updatePassword(name, user.getPassword(), Md5Util.encrypt(newPassword));
        return rows > 0;
    }

    @Override
    public UserT findById(Integer id) {
        return userTMapper.findById(id);
    }

    @Override
    public UserT findByName(String name) {
        return userTMapper.findByName(name);
    }

    @Override
    @Transactional
    public boolean updateAvatar(Integer id, String avatar) {
        // 先检查用户是否存在
        UserT user = userTMapper.findById(id);
        if (user == null) {
            log.warn("更新头像失败：用户 {} 不存在", id);
            return false;
        }
        int rows = userTMapper.updateAvatar(id, avatar);
        log.info("用户 {} 头像更新：影响行数={}", id, rows);
        return rows > 0;
    }
}
