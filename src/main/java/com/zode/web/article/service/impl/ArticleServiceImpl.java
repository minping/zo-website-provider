package com.zode.web.article.service.impl;

import com.common.base.BaseService;
import com.zo.platform.sdk.common.Result;
import com.file.service.FileStorageService;
import com.jfinal.kit.Kv;
import com.jfinal.plugin.activerecord.Db;
import com.jfinal.plugin.activerecord.Record;
import com.zo.platform.sdk.common.kit.DateKit;
import com.zo.platform.sdk.common.kit.StrKit;
import com.zo.platform.starter.session.UserInfoSession;
import com.zode.web.article.dto.ArticleVo;
import com.zode.web.article.service.ArticleService;
import com.zode.web.article.util.ColorGenerator;
import com.zode.web.article.util.ColorUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhoump
 * @date 2026/5/17
 * @purpose
 */
@Service
public class ArticleServiceImpl extends BaseService implements ArticleService {

    public static final String SQL_KEY = "website.web.article.";

    @Override
    public List<Record> queryAllTags() {
        return Db.find(Db.getSqlPara(SQL_KEY + "queryAllTags"));
    }

    /**
     * 技术标签统计
     *
     * @return
     */
    @Override
    public List<Record> queryAllTagStatics() {
        List<Record> list = Db.find(Db.getSqlPara(SQL_KEY + "queryAllTagStatics"));
        list = list.stream().filter(l -> l.getInt("num") > 0).collect(Collectors.toList());
        return list;
    }


    /**
     * 获取推荐文章
     *
     * @param id
     * @return
     */
    @Override
    public List<Record> queryRecommendArticle(String id) {
        Record article = Db.findFirst(Db.getSqlPara(SQL_KEY + "queryArticleById", Kv.by("id",id)));
        // 获取标签
        String tagValue = article.getStr("tag_value");
        List<Record> articleList = Db.find(Db.getSqlPara(SQL_KEY + "queryRecommendArticle", Kv.by("tag",tagValue).set("id",id)));
        return articleList;
    }


    /**
     * 查看最新文章
     *
     * @return
     */
    @Override
    public List<Record> queryIndexArticle() {
        List<Record> articleList = Db.find(Db.getSqlPara(SQL_KEY + "queryIndexArticle"));
        return articleList;
    }


    @Override
    public Record queryArticleDetail(String id) {
        Record article = Db.findFirst(Db.getSqlPara(SQL_KEY + "queryArticleById", Kv.by("id",id)));
        return article;
    }

    /**
     * 浏览文章
     *
     * @param id
     */
    @Override
    public void viewArticle(String id) {
        Db.update(Db.getSqlPara(SQL_KEY+"viewArticle",Kv.by("id",id)));
    }

    /**
     * 点赞文章
     *
     * @param id
     */
    @Override
    public void likeArticle(String id) {
        Db.update(Db.getSqlPara(SQL_KEY+"likeArticle",Kv.by("id",id)));
    }


    /**
     * 查询全部文章
     *
     * @param searchValue
     * @param tag
     * @return
     */
    @Override
    public Result queryAllArticle(String searchValue, String tag,long pageSize,long pageNum) {
        Kv kv = Kv.create();
        if (StrKit.isNotBlank(searchValue)){
            kv.set("searchValue",searchValue);
        }
        if (StrKit.isNotBlank(tag)){
            kv.set("tag",tag);
        }
        kv.set("status_value","1");
        List<Record> articleList = Db.find(Db.getSqlPara(SQL_KEY + "queryAllArticle", kv));
        articleList = articleList.stream().skip((pageNum - 1) * pageSize).limit(pageSize).collect(Collectors.toList());
        return Result.me().setData(articleList);
    }

    @Override
    public Result queryAllArticleCount(String searchValue, String tag) {
        Kv kv = Kv.create();
        if (StrKit.isNotBlank(searchValue)){
            kv.set("searchValue",searchValue);
        }
        if (StrKit.isNotBlank(tag)){
            kv.set("tag",tag);
        }
        kv.set("status_value","1");
        Record count = Db.findFirst(Db.getSqlPara(SQL_KEY + "queryAllArticleCount", kv));
        return Result.me().setData(Kv.by("count",count.getStr("num")));
    }
}
