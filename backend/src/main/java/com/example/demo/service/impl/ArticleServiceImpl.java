package com.example.demo.service.impl;

import com.example.demo.dao.ArticleMapper;
import com.example.demo.entity.Article;
import com.example.demo.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Override
    public List<Article> findAll() { return articleMapper.findAll(); }
    @Override
    public Article findById(Integer id) { return articleMapper.findById(id); }
    @Override
    public Article insert(Article article) { articleMapper.insert(article); return article; }
    @Override
    public boolean update(Article article) { return articleMapper.update(article) > 0; }
    @Override
    public boolean deleteById(Integer id) { return articleMapper.deleteById(id) > 0; }
    @Override
    public List<Article> searchByTitle(String title) { return articleMapper.searchByTitle(title); }
}