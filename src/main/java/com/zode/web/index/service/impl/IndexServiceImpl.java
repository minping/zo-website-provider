package com.zode.web.index.service.impl;

import com.common.base.BaseService;
import com.jfinal.kit.Kv;
import com.jfinal.plugin.activerecord.Db;
import com.jfinal.plugin.activerecord.Record;
import com.zo.platform.sdk.common.Result;
import com.zo.platform.starter.session.UserInfoSession;
import com.zode.web.index.service.IndexService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhoump
 * @date 2026/5/21
 * @purpose
 */
@Service
public class IndexServiceImpl extends BaseService implements IndexService {

    public static final String SQL_KEY = "website.web.index.";

    @Resource
    private UserInfoSession userInfoSession;

    /**
     * 首页 统计
     *
     * @return
     */
    @Override
    public Result queryStatics() {
        Record statics = Db.findFirst(Db.getSqlPara(SQL_KEY + "queryArticleStatics"));
        LocalDate startDate = LocalDate.parse("2026-05-01");
        LocalDate endDate = LocalDate.now();
        long between = ChronoUnit.DAYS.between(startDate, endDate);
        statics.set("days",between);
        return success().setData(statics);
    }

    /**
     * 关于的信息接口
     *
     * @return
     */
    @Override
    public Result aboutMe() {
        Record authInfo = Db.findFirst(Db.getSqlPara("website.web.auth.sql.queryInfoById", Kv.by("userId", userInfoSession.getUserId())));
        if (authInfo == null) {
            return Result.me().success().setData(new HashMap<>());
        }
        List<Record> processList = Db.find(Db.getSqlPara("website.web.auth.sql.queryProcessById", Kv.by("id", authInfo.getStr("id"))));
        Map<String, Object> data = new HashMap<>();
        authInfo.set("work_time",calculateWorkExperience(authInfo.getStr("work_time"))+"年");
        data.put("info", authInfo);
        data.put("processList", processList);
        List<Record> projectList = Db.find(Db.getSqlPara("website.web.auth.sql.queryProjectList", Kv.by("userId", userInfoSession.getUserId())));
        data.put("projectList", projectList);
        List<Record> productList = Db.find(Db.getSqlPara("website.web.auth.sql.queryProductList", Kv.by("userId", userInfoSession.getUserId())));
        data.put("productList", productList);
        return Result.me().success().setData(data);
    }

    /**
     * 计算工作年限（精确到小数）
     * @param startYearMonth 入职年月，格式：yyyy-MM
     * @return 工作年限（例如：3.5表示3年6个月）
     */
    public double calculateWorkExperience(String startYearMonth) {
        DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
        YearMonth start = YearMonth.parse(startYearMonth, FORMATTER);
        YearMonth current = YearMonth.now();

        long months = ChronoUnit.MONTHS.between(start, current);
        return months < 0 ? 0.0 : Math.round(months / 12.0 * 10.0) / 10.0;
    }


}
