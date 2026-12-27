package com.zode.web.api.service.impl;

import com.common.base.BaseService;
import com.zo.platform.sdk.common.Result;
import com.jfinal.kit.Kv;
import com.jfinal.plugin.activerecord.Db;
import com.jfinal.plugin.activerecord.Record;
import com.zo.platform.sdk.common.kit.DateKit;
import com.zo.platform.sdk.common.kit.StrKit;
import com.zo.platform.starter.session.UserInfoSession;
import com.zode.web.api.dto.ApiSaveDto;
import com.zode.web.api.service.ApiService;
import com.zode.web.api.dto.ApiParamDto;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zhoump
 * @date 2026/5/31
 * @purpose
 */
@Service
public class ApiServiceImpl extends BaseService implements ApiService {

    private final String SQL_KEY = "website.web.api.sql.";

    /**
     * 查询api数据
     *
     * @param id
     * @return
     */
    @Override
    public Result queryApiById(String id) {
        Record api = Db.findById("zo_website_api", "zo_website_api_id", id);
        List<Record> list = Db.find(Db.getSqlPara(SQL_KEY + "queryApiParamList", Kv.by("apiId",id)));
        api.set("paramList",list);
        return success().setData(api);
    }


    /**
     * 查询标签
     *
     * @return
     */
    @Override
    public Result queryApiTagList() {
        List<Record> list = Db.find(Db.getSqlPara(SQL_KEY + "queryApiTagList"));
        return success().setData(list);
    }

    /**
     * 首页查询精选api
     *
     * @return
     */
    @Override
    public Result querySomeApiList() {
        List<Record> tagList = Db.find(Db.getSqlPara(SQL_KEY + "queryApiTagList"));
        Map<String, Record> tagMap = tagList.stream().collect(Collectors.toMap(tag -> tag.getStr("tag_id"), Function.identity()));
        List<Record> list = Db.find(Db.getSqlPara(SQL_KEY + "querySomeApiList"));
        list.forEach(api ->{
            api.set("tags", this.getTagList(api.getStr("tag_value"),tagMap));
        });
        return success().setData(list);
    }

    private List<Record> getTagList(String tagValue,  Map<String, Record> tagMap) {
        if (StrKit.isBlank(tagValue)) return Collections.emptyList();
        List<Record> result = new LinkedList<>();
        String[] tagArr = tagValue.split("\\^");
        for (String id : tagArr) {
            Record tag = tagMap.get(id);
            result.add(tag);
        }
        return result;
    }

    /**
     * 查询api
     *
     * @param searchValue
     * @param tag
     * @return
     */
    @Override
    public Result queryAllApiList(String searchValue, String tag) {
        Kv kv = Kv.create();
        if (StrKit.isNotBlank(searchValue)){
            kv.set("searchValue",searchValue);
        }
        if (StrKit.isNotBlank(tag)){
            kv.set("tag",tag);
        }
        List<Record> tagList = Db.find(Db.getSqlPara(SQL_KEY + "queryApiTagList"));
        Map<String, Record> tagMap = tagList.stream().collect(Collectors.toMap(t -> t.getStr("tag_id"), Function.identity()));
        List<Record> list = Db.find(Db.getSqlPara(SQL_KEY + "querySomeApiList",kv));
        list.forEach(api ->{
            api.set("tags", this.getTagList(api.getStr("tag_value"),tagMap));
        });
        return success().setData(list);
    }
}
