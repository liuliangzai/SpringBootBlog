package com.wip.controller;

import com.github.pagehelper.PageInfo;
import com.wip.dto.cond.ContentCond;
import com.wip.model.ContentDomain;
import com.wip.service.article.ContentService;
import com.wip.utils.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api("博客API接口")
@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private ContentService contentService;

    @ApiOperation("获取文章列表")
    @GetMapping("/articles")
    public APIResponse getArticles(
            @ApiParam(name = "page", value = "页数", required = false, defaultValue = "1")
            @RequestParam(name = "page", required = false, defaultValue = "1") int page,
            
            @ApiParam(name = "limit", value = "每页数量", required = false, defaultValue = "10")
            @RequestParam(name = "limit", required = false, defaultValue = "10") int limit) {
        try {
            PageInfo<ContentDomain> articles = contentService.getArticlesByCond(new ContentCond(), page, limit);
            return APIResponse.success(articles);
        } catch (Exception e) {
            return APIResponse.fail("获取文章列表失败: " + e.getMessage());
        }
    }

    @ApiOperation("获取文章详情")
    @GetMapping("/articles/{cid}")
    public APIResponse getArticleDetail(
            @ApiParam(name = "cid", value = "文章ID", required = true)
            @PathVariable("cid") Integer cid) {
        try {
            ContentDomain article = contentService.getArticleById(cid);
            if (article == null) {
                return APIResponse.fail("文章不存在");
            }
            // 增加点击量
            ContentDomain updateContent = new ContentDomain();
            updateContent.setCid(cid);
            updateContent.setHits(article.getHits() + 1);
            contentService.updateContentByCid(updateContent);
            article.setHits(article.getHits() + 1);
            return APIResponse.success(article);
        } catch (Exception e) {
            return APIResponse.fail("获取文章详情失败: " + e.getMessage());
        }
    }

    // 其他API接口可以根据需要添加
}