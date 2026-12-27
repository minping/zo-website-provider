package com.zode.web.notes.service;

import com.jfinal.plugin.activerecord.Record;
import com.zo.platform.sdk.common.Result;
import com.zode.web.notes.dto.ChapterSaveVo;
import com.zode.web.notes.dto.NoteSaveVo;

import java.util.List;

/**
 * @author zhoump
 * @date 2026/12/26
 * @purpose
 */
public interface NotesAdminService {


    /**
     * 保存笔记
     * @param noteSaveVo
     * @return
     */
    Result saveNote(NoteSaveVo noteSaveVo);

    /**
     * 更新发布状态
     * @param status
     * @return
     */
    Result updateStatus(String id, String status);

    /**
     * 删除笔记
     * @param id
     * @return
     */
    Result deleteNote(String id);

    /**
     * 查询笔记列表
     * @return
     */
    Result queryNoteList();

    /**
     * 保存章节
     * @param chapterSaveVo
     * @return
     */
    Result saveChapter(ChapterSaveVo chapterSaveVo);

    /**
     * 删除章节
     * @param id
     * @return
     */
    Result deleteChapter(String id);

    /**
     * 完成本章节
     * @param id
     * @return
     */
    Result completeChapter(String id);

    boolean insertTag(String tagName, String tagColor);

    boolean deleteTag(String tagId);

    /**
     * 查询笔记详情
     * @param id
     * @return
     */
    Result queryNoteDetail(String id);

    /**
     * 查询章节详情
     * @param id
     * @return
     */
    Result queryChapter(String id);

    /**
     * 笔记id
     * @param noteId
     * @return
     */
    Result queryChapterList(String noteId);

    List<Record> queryAllTags();
}
