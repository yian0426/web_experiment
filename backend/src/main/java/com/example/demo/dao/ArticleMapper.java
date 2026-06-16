package com.example.demo.dao;

import com.example.demo.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ArticleMapper {
    List<Article> findAll();
    Article findById(@Param("id") Integer id);
    int insert(Article article);
    int update(Article article);
    int deleteById(@Param("id") Integer id);
    List<Article> searchByTitle(@Param("title") String title);
}