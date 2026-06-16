package com.example.demo.dao;

import com.example.demo.entity.UserT;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserTMapper {

    /** 根据用户名查找用户 */
    UserT findByName(@Param("name") String name);

    /** 根据用户名和密码查找用户（用于登录） */
    UserT login(@Param("name") String name, @Param("password") String password);

    /** 注册新用户 */
    int insert(UserT userT);

    /** 修改密码 */
    int updatePassword(@Param("name") String name,
                       @Param("oldPassword") String oldPassword,
                       @Param("newPassword") String newPassword);

    /** 根据 id 查找用户 */
    UserT findById(@Param("id") Integer id);

    /** 更新头像 */
    int updateAvatar(@Param("id") Integer id, @Param("avatar") String avatar);
}
