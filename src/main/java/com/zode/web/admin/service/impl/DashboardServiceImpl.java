package com.zode.web.admin.service.impl;

import com.common.base.BaseService;
import com.jfinal.kit.Kv;
import com.jfinal.plugin.activerecord.Db;
import com.jfinal.plugin.activerecord.Record;
import com.zo.platform.sdk.common.Result;
import com.zo.platform.sdk.common.kit.DateKit;
import com.zo.platform.sdk.common.kit.StrKit;
import com.zo.platform.starter.session.UserInfoSession;
import com.zode.web.admin.service.DashboardService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhoump
 * @date 2026/9/12
 * @purpose
 */
@Service
public class DashboardServiceImpl extends BaseService implements DashboardService {

    private static final String SQL_KEY = "admin.dashboard.sql.";

    @Resource
    private UserInfoSession userInfoSession;

    /**
     * 每日统计发布文章数量
     *
     * @return
     */
    @Override
    public Record queryArticleDayStatics() {
        List<Record> list = Db.find(Db.getSqlPara(SQL_KEY + "queryArticleDayStatics", Kv.by("userId",userInfoSession.getUserId())));
        Record data = new Record();
        list.forEach(r -> data.set(r.getStr("days"),r.getStr("num")));
        return data;
    }

    @Override
    public Record queryArticleStatics() {
        return Db.findFirst(Db.getSqlPara(SQL_KEY + "queryArticleStatics", Kv.by("userId",userInfoSession.getUserId())));
    }




    /**
     * 控制面板统计相关
     *
     * @return
     */
    @Override
    public Result queryNoteStatics(String month) {
        List<Record> noteList = Db.find(Db.getSqlPara(SQL_KEY + "queryNoteList",Kv.by("userId",userInfoSession.getUserId())));
        List<Record> chapterList = Db.find(Db.getSqlPara(SQL_KEY + "queryChapterList",Kv.by("userId",userInfoSession.getUserId())));
        Map<String, List<Record>> chapterMap = chapterList.stream().collect(Collectors.groupingBy(c -> c.getStr("note_id")));
        noteList.forEach(note -> {
            List<Record> cList = chapterMap.getOrDefault(note.getStr("id"), new LinkedList<>());
            if (cList.isEmpty()){
                note.set("process",0);
                note.set("chapter_num",0);
                note.set("section_num",0);
            }else{
                long complete = cList.stream().filter(c -> "1".equals(c.getStr("complete"))).count();
                BigDecimal process = new BigDecimal(complete).multiply(new BigDecimal(100)).divide(new BigDecimal(cList.size()), 2, RoundingMode.HALF_UP);
                note.set("process",process.doubleValue());
                note.set("chapter_num",cList.stream().filter(c -> "1".equals(c.getStr("tree_level"))).count());
                note.set("section_num",cList.stream().filter(c -> "2".equals(c.getStr("tree_level"))).count());
            }
        });
        long finish = noteList.stream().filter(note -> Double.compare(Double.parseDouble(note.getStr("process")), (double) 100) == 0).count();
        Record result = new Record();
        result.set("total",noteList.size());
        result.set("studying",noteList.size() - finish);
        result.set("finish",finish);
        // 本月学习天数
        List<Record> list = Db.find(Db.getSqlPara(SQL_KEY + "queryNoteDay"));
        String thisMonth = DateKit.formatDate2Str(new Date(), "yyyy-MM");
        long count = list.stream().filter(d -> StrKit.equals(thisMonth, d.getStr("month"))).count();
        result.set("monthStudy",count);
        // 学习日历图
        List<Record> dayList = list.stream().filter(d -> StrKit.equals(month, d.getStr("month"))).collect(Collectors.toList());
        result.set("days",dayList);
        // 复习日历
        List<Record> reviewList = Db.find(Db.getSqlPara(SQL_KEY + "queryReviewDay",Kv.by("month",month)));
        result.set("reviewDays",reviewList);
        return success().setData(result);
    }
}
