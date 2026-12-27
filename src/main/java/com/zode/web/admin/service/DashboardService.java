package com.zode.web.admin.service;

import com.jfinal.plugin.activerecord.Record;
import com.zo.platform.sdk.common.Result;

/**
 * @author zhoump
 * @date 2026/9/12
 * @purpose
 */
public interface DashboardService {


    /**
     * 仪表盘文章统计
     * @return
     */
    Record queryArticleStatics();


    /**
     * 每日统计发布文章数量
     * @return
     */
    Record queryArticleDayStatics();


    /**
     * 控制面板统计相关
     *
     * @return
     */
    Result queryNoteStatics(String month);
}
