package com.wip.service.site.impl;

import com.wip.dto.StatisticsDto;
import com.wip.model.CommentDomain;
import com.wip.model.ContentDomain;
import com.wip.service.comment.CommentService;
import com.wip.service.site.SiteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 内存站点服务实现类
 */
@Service
public class SiteServiceImpl implements SiteService {

    private static final Logger LOGGER = LoggerFactory.getLogger(SiteServiceImpl.class);

    @Autowired
    private CommentService commentService;

    @Autowired
    private com.wip.service.article.ContentService contentService;

    @Override
    @Cacheable(value = "siteCache", key = "'comments_' + #p0")
    public List<CommentDomain> getComments(int limit) {
        LOGGER.debug("Enter recentComments method: limit={}", limit);
        if (limit < 0 || limit > 10) {
            limit = 10;
        }
        // 这里简化实现，直接返回前limit条评论
        return commentService.getCommentsByCond(null, 1, limit).getList();
    }

    @Override
    @Cacheable(value = "siteCache", key = "'newArticles_' + #p0")
    public List<ContentDomain> getNewArticles(int limit) {
        LOGGER.debug("Enter recentArticles method:limit={}",limit);
        if (limit < 0 || limit > 10) {
            limit = 10;
        }
        // 这里简化实现，直接返回前limit条文章
        return contentService.getArticlesByCond(null, 1, limit).getList();
    }

    @Override
    @Cacheable(value = "siteCache", key = "'statistics_'")
    public StatisticsDto getStatistics() {
        LOGGER.debug("Enter recentStatistics method");

        StatisticsDto rs = new StatisticsDto();
        rs.setArticles((long) contentService.getArticlesByCond(null, 1, Integer.MAX_VALUE).getSize());
        rs.setComments((long) commentService.getCommentsByCond(null, 1, Integer.MAX_VALUE).getSize());
        rs.setLinks(0L); // 链接数暂时为0
        rs.setAttachs(0L); // 附件数暂时为0
        LOGGER.debug("Exit recentStatistics method");
        return rs;
    }
}