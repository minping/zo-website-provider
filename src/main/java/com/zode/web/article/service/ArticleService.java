package com.zode.web.article.service;

import com.zo.platform.sdk.common.Result;
import com.jfinal.plugin.activerecord.Record;
import com.zode.web.article.dto.ArticleVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @author zhoump
 * @date 2026/5/17
 * @purpose
 */
public interface ArticleService {

    /**
     * 查询全部标签
     * @return
     */
    List<Record> queryAllTags();


    /**
     * 文章详情
     * @param id
     * @return
     */
    Record queryArticleDetail(String id);

    /**
     * 查看最新文章
     * @return
     */
    List<Record> queryIndexArticle();


    /**
     * 浏览文章
     * @param id
     */
    void viewArticle(String id);

    /**
     * 点赞文章
     * @param id
     */
    void likeArticle(String id);

    /**
     * 获取推荐文章
     * @param id
     * @return
     */
    List<Record> queryRecommendArticle(String id);

    /**
     * 技术标签统计
     * @return
     */
    List<Record> queryAllTagStatics();


    /**
     * 查询全部文章
     * @param searchValue
     * @param tag
     * @return
     */
    Result queryAllArticle(String searchValue, String tag,long pageSize,long pageNum);
    Result queryAllArticleCount(String searchValue, String tag);

}
