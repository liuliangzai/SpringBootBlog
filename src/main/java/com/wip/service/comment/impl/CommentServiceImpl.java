package com.wip.service.comment.impl;

import com.wip.constant.ErrorConstant;
import com.wip.dto.cond.CommentCond;
import com.wip.exception.BusinessException;
import com.wip.model.CommentDomain;
import com.wip.model.ContentDomain;
import com.wip.service.article.ContentService;
import com.wip.service.comment.CommentService;
import com.wip.utils.DateKit;
import com.wip.utils.TaleUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 评论服务实现类
 */
@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private ContentService contentService;

    private static final Map<Integer, CommentDomain> COMMENTS = new ConcurrentHashMap<>();
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger(1);

    /**
     * 评论状态：正常
     */
    private static final String STATUS_NORMAL = "approved";
    /**
     * 评论状态：不显示
     */
    private static final String STATUS_BLANK = "not_audit";

    static {
        // 初始化一些虚拟评论数据
        for (int i = 1; i <= 5; i++) {
            CommentDomain comment = new CommentDomain();
            comment.setCoid(ID_GENERATOR.getAndIncrement());
            comment.setCid(i); // 对应文章ID
            comment.setAuthor("热心网友" + i);
            comment.setContent("这是一篇关于猫咪的文章的评论，写得真好！" + i);
            comment.setEmail("user" + i + "@example.com");
            comment.setUrl("http://example.com");
            comment.setIp("192.168.1." + i);
            comment.setStatus(STATUS_NORMAL);
            comment.setCreated(DateKit.getCurrentUnixTime());
            // 移除setModified方法调用，因为CommentDomain类中没有该方法
            COMMENTS.put(comment.getCoid(), comment);
        }
    }

    @Override
    @Transactional
    @CacheEvict(value = "commentCache", allEntries = true)
    public void addComment(CommentDomain comments) {
        String msg = null;

        if (null == comments) {
            msg = "评论对象为空";
        }
        if (comments == null) {
            throw BusinessException.withErrorCode("评论不能为空");
        }
        if (StringUtils.isBlank(comments.getAuthor())) {
            comments.setAuthor("热心网友");
        }
        if (StringUtils.isNotBlank(comments.getEmail()) && !TaleUtils.isEmail(comments.getEmail())) {
            msg = "请输入正确的邮箱格式";
        }
        if (StringUtils.isBlank(comments.getContent())) {
            msg = "评论内容不能为空";
        }
        if (comments.getContent().length() < 5 || comments.getContent().length() > 2000) {
            msg = "评论字数在5-2000个字符";
        }
        if (null == comments.getCid()) {
            msg = "评论文章不能为空";
        }
        if (msg != null)
            throw BusinessException.withErrorCode(msg);

        ContentDomain article = contentService.getArticleById(comments.getCid());
        if (null == article) {
            throw BusinessException.withErrorCode("该文章不存在");
        }

        comments.setOwnerId(1); // 默认管理员
        comments.setStatus(STATUS_BLANK);
        comments.setCreated(DateKit.getCurrentUnixTime());
        // 移除setModified方法调用，因为CommentDomain类中没有该方法
        comments.setCoid(ID_GENERATOR.getAndIncrement());

        COMMENTS.put(comments.getCoid(), comments);

        // 更新文章评论数
        ContentDomain temp = new ContentDomain();
        temp.setCid(article.getCid());
        Integer count = article.getCommentsNum();
        if (null == count) {
            count = 0;
        }
        temp.setCommentsNum(count + 1);
        contentService.updateContentByCid(temp);
    }

    @Override
    public List<CommentDomain> getCommentsByCId(Integer cid) {
        if (null == cid)
            throw BusinessException.withErrorCode(ErrorConstant.Common.PARAM_IS_EMPTY);

        List<CommentDomain> result = new ArrayList<>();
        for (CommentDomain comment : COMMENTS.values()) {
            if (cid.equals(comment.getCid()) && STATUS_NORMAL.equals(comment.getStatus())) {
                result.add(comment);
            }
        }
        return result;
    }

    @Override
    public PageInfo<CommentDomain> getCommentsByCond(CommentCond commentCond, int pageNum, int pageSize) {
        if (null == commentCond)
            throw BusinessException.withErrorCode(ErrorConstant.Common.PARAM_IS_EMPTY);

        // 使用PageHelper进行分页
        PageHelper.startPage(pageNum, pageSize);

        List<CommentDomain> result = new ArrayList<>();
        for (CommentDomain comment : COMMENTS.values()) {
            // 这里可以根据CommentCond的条件进行过滤
            result.add(comment);
        }

        return new PageInfo<>(result);
    }

    @Override
    @Cacheable(value = "commentCache", key = "'commentById_' + #p0")
    public CommentDomain getCommentById(Integer coid) {
        if (null == coid)
            throw BusinessException.withErrorCode(ErrorConstant.Common.PARAM_IS_EMPTY);
        return COMMENTS.get(coid);
    }

    @Override
    @CacheEvict(value = "commentCache", allEntries = true)
    public void updateCommentStatus(Integer coid, String status) {
        if (null == coid)
            throw BusinessException.withErrorCode(ErrorConstant.Common.PARAM_IS_EMPTY);

        CommentDomain comment = COMMENTS.get(coid);
        if (comment != null) {
            comment.setStatus(status);
            // 移除setModified方法调用，因为CommentDomain类中没有该方法
            COMMENTS.put(comment.getCoid(), comment);
        }
    }

    @Override
    public void deleteComment(Integer coid) {
        if (null == coid)
            throw BusinessException.withErrorCode(ErrorConstant.Common.PARAM_IS_EMPTY);

        CommentDomain comment = COMMENTS.get(coid);
        if (comment != null) {
            COMMENTS.remove(coid);
            // 更新文章评论数
            ContentDomain article = contentService.getArticleById(comment.getCid());
            if (article != null) {
                ContentDomain temp = new ContentDomain();
                temp.setCid(article.getCid());
                Integer count = article.getCommentsNum();
                if (null == count || count <= 0) {
                    count = 0;
                } else {
                    count--;
                }
                temp.setCommentsNum(count);
                contentService.updateContentByCid(temp);
            }
        }
    }
}