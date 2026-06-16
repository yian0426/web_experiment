package com.example.demo.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Article {
    private Integer id;
    private String title;
    private String author;
    private String category;
    private Date date;
    private String status;
}