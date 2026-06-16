package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.entity.Article;
import com.example.demo.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@CrossOrigin
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @GetMapping
    public Result<List<Article>> list() {
        return Result.success(articleService.findAll());
    }

    @GetMapping("/search")
    public Result<List<Article>> search(@RequestParam String title) {
        return Result.success(articleService.searchByTitle(title));
    }

    @GetMapping("/{id}")
    public Result<Article> getById(@PathVariable Integer id) {
        Article a = articleService.findById(id);
        return a != null ? Result.success(a) : Result.error("文章不存在");
    }

    @PostMapping
    public Result<?> create(@RequestBody Article article) {
        if (article.getTitle() == null || article.getTitle().isEmpty()) {
            return Result.error("标题不能为空");
        }
        return Result.success(articleService.insert(article));
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody Article article) {
        article.setId(id);
        return articleService.update(article) ? Result.success("更新成功") : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        return articleService.deleteById(id) ? Result.success("删除成功") : Result.error("删除失败");
    }
}