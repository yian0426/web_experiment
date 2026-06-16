package com.example.demo.entity;

import lombok.Data;
import java.util.Date;

/**
 * 登录用户表 (userT)
 */
@Data
public class UserT {
    private Integer id;
    private String name;
    private String password;
    private String email;
    private Date birthday;
    private Float money;
    private String avatar;
}
