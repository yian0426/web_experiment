package com.example.demo.service;

import com.example.demo.entity.Article;
import java.util.List;

public interface ArticleService {
    List<Article> findAll();
    Article findById(Integer id);
    Article insert(Article article);
    boolean update(Article article);
    boolean deleteById(Integer id);
    List<Article> searchByTitle(String title);
}