package com.zode.web.article.service.impl;

import com.common.base.BaseService;
import com.file.service.FileStorageService;
import com.jfinal.kit.Kv;
import com.jfinal.plugin.activerecord.Db;
import com.jfinal.plugin.activerecord.Record;
import com.zo.platform.sdk.common.Result;
import com.zo.platform.sdk.common.kit.DateKit;
import com.zo.platform.sdk.common.kit.StrKit;
import com.zo.platform.starter.session.UserInfoSession;
import com.zode.web.article.service.AdminArticleService;
import com.zode.web.article.dto.ArticleVo;
import com.zode.web.article.util.ColorGenerator;
import com.zode.web.article.util.ColorUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhoump
 * @date 2026/12/26
 * @purpose
 */
@Service
public class AdminArticleServiceImpl extends BaseService implements AdminArticleService {

    @Resource
    private UserInfoSession userInfoSession;

    public static final String SQL_KEY = "website.web.admin.article.";

    @Value("${zode.server.path}")
    private String serverPath;

    @Resource
    private FileStorageService fileStorageService;

    @Override
    public List<Record> queryAllTags() {
        return Db.find(Db.getSqlPara(SQL_KEY + "queryAllTags", Kv.by("userId",userInfoSession.getUserId())));
    }

    @Override
    public boolean insertTag(String tagName,String tagColor) {
        Record save = new Record();
        save.set("zo_website_article_tag_id", StrKit.uuid());
        save.set("name",tagName);
        save.set("color", StrKit.isBlank(tagColor) ? ColorGenerator.generateRandomHex() : tagColor);
        save.set("deleted",0);
        save.set("sort_order",0);
        save.set("created_user_name",userInfoSession.getUserName());
        save.set("created_user_id",userInfoSession.getUserId());
        return Db.save("zo_website_article_tag", "zo_website_article_tag_id", save);
    }

    @Override
    public boolean deleteTag(String tagId) {
        Record update = new Record();
        update.set("zo_website_article_tag_id", tagId);
        update.set("deleted", 1);
        return Db.update("zo_website_article_tag", "zo_website_article_tag_id", update);
    }

    @Override
    public boolean insertArticle(ArticleVo articleVo) {
        Record save = new Record();
        String id = articleVo.getId();
        boolean isAdd = false;
        if (StrKit.isBlank(id)){
            id = StrKit.uuid();
            isAdd = true;
        }
        save.set("zo_website_article_id",id);
        save.set("title",articleVo.getTitle());
        save.set("content",articleVo.getContent());
        save.set("summary",articleVo.getSummary());
        if (StrKit.isNotBlank(articleVo.getTagValue())){
            save.set("tag_value",articleVo.getTagValue());
            save.set("tag_text",articleVo.getTagText());
        }else{
            save.set("tag_value","d1c6505e6c344859b1e40cfa82434a14");
            save.set("tag_text","Java");
        }
        if (StrKit.isNotBlank(articleVo.getAuthorName())){
            save.set("author_name",articleVo.getAuthorName());
        }else{
            save.set("author_name","Meking");
        }
        if (StrKit.isNotBlank(articleVo.getStatusValue())){
            save.set("status_value",articleVo.getStatusValue());
            save.set("status_text",articleVo.getStatusText());
        }
        if (isAdd){
            save.set("create_time", DateKit.getNowTime());
            save.set("created_user_name",userInfoSession.getUserName());
            save.set("created_user_id",userInfoSession.getUserId());
        }
        save.set("update_time", DateKit.getNowTime());
        if ("1".equals(articleVo.getStatusValue())){
            // 发布
            save.set("publish_time", DateKit.getNowTime());
        }
        save.set("recommend_read_time", articleVo.getRecommendReadTime());
        if (StrKit.isNotBlank(articleVo.getCoverGradient())){
            save.set("cover_gradient", articleVo.getCoverGradient());
        }else{
            String[] colors = ColorUtil.getRandomGradientHexColors();
            String coverGradient = StrKit.format("linear-gradient(135deg, {} 0%, {} 100%)", colors[0], colors[1]);
            save.set("cover_gradient", coverGradient);
        }
        save.set("deleted", 0);
        save.set("files", articleVo.getFiles());
        if (isAdd){
            return Db.save("zo_website_article",save);
        }else{
            return Db.update("zo_website_article","zo_website_article_id",save);
        }
    }


    @Override
    public List<Record> queryArticle(String searchValue, String tag, String status) {
        Kv kv = Kv.create();
        if (StrKit.isNotBlank(searchValue)){
            kv.set("searchValue",searchValue);
        }
        if (StrKit.isNotBlank(tag)){
            kv.set("tag",tag);
        }
        if (StrKit.isNotBlank(status)){
            kv.set("status",status);
        }
        kv.set("userId",userInfoSession.getUserId());
        List<Record> articleList = Db.find(Db.getSqlPara(SQL_KEY + "queryArticle", kv));
        return articleList;
    }

    @Override
    public Record queryArticleDetail(String id) {
        Record article = Db.findFirst(Db.getSqlPara(SQL_KEY + "queryArticleById", Kv.by("id",id)));
        return article;
    }

    @Override
    public void dealArticle(String id, String type) {
        Record update = new Record();
        update.set("zo_website_article_id",id);
        if ("delete".equals(type)){
            update.set("deleted",1);
        }else if ("publish".equals(type)){
            update.set("status_value","1");
            update.set("status_text","已发布");
            update.set("publish_time",DateKit.getNowTime());
        }else if ("unpublish".equals(type)){
            update.set("status_value","0");
            update.set("status_text","草稿");
            update.set("publish_time",null);
        }
        Db.update("zo_website_article","zo_website_article_id",update);
    }


    /**
     * 上传图片
     *
     * @param file
     * @return
     */
    @Override
    public Result uploadImage(MultipartFile file) {
        Result result = fileStorageService.uploadFile(file);
        if (result.isSuccess()){
            Record data = (Record) result.getData();
            return success().setData(Kv.by("url",serverPath + "/file/download/" +  data.getStr("zo_file_id")));
        }else {
            return result;
        }
    }
}
