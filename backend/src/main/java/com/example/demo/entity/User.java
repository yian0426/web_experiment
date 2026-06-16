package com.example.demo.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 一般用户信息表 (User)
 */
@Data
public class User {
    private Integer id;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date date;
    private String name;
    private String province;
    private String city;
    private String address;
    private String zip;
}
