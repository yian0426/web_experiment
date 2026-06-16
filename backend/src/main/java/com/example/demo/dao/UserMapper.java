package com.example.demo.dao;

import com.example.demo.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {

    /** 查询所有一般用户 */
    List<User> findAll();

    /** 根据 id 查询 */
    User findById(@Param("id") Integer id);

    /** 新增用户 */
    int insert(User user);

    /** 更新用户 */
    int update(User user);

    /** 删除用户 */
    int deleteById(@Param("id") Integer id);

    /** 按姓名模糊搜索 */
    List<User> searchByName(@Param("name") String name);
}
