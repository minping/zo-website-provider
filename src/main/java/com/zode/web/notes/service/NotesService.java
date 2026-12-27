package com.zode.web.notes.service;

import com.jfinal.plugin.activerecord.Record;
import com.zo.platform.sdk.common.Result;
import com.zode.web.notes.dto.ChapterSaveVo;
import com.zode.web.notes.dto.NoteSaveVo;

import java.util.List;

/**
 * @author zhoump
 * @date 2026/8/15
 * @purpose
 */
public interface NotesService {


    /**
     * 查询笔记详情
     * @param id
     * @return
     */
    Result queryNoteDetail(String id);

    /**
     * 查询已发布笔记
     * @return
     */
    Result queryNoteListPublished();


    /**
     * 笔记id
     * @param noteId
     * @return
     */
    Result queryChapterList(String noteId);

    /**
     * 查询章节详情
     * @param id
     * @return
     */
    Result queryChapter(String id);


    /**
     * 随机获取一篇笔记小节
     * @return
     */
    Result getRandomContent(String noteId);


    /**
     * 批量计算笔记
     * @return
     */
    Result batchCountMd();

    /**
     * 获取笔记时间线
     * @param noteId
     * @return
     */
    Result getNoteLine(String noteId);

    List<Record> queryAllTags();


    Result queryThinkingData();

}
