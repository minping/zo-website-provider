package com.zode.web.notes.service.impl;

import com.common.base.BaseService;
import com.jfinal.kit.Kv;
import com.jfinal.plugin.activerecord.Db;
import com.jfinal.plugin.activerecord.Record;
import com.jfinal.plugin.activerecord.TreeInfo;
import com.zo.platform.sdk.common.Result;
import com.zo.platform.sdk.common.kit.DateKit;
import com.zo.platform.sdk.common.kit.StrKit;
import com.zo.platform.starter.session.UserInfoSession;
import com.zode.web.article.util.ColorGenerator;
import com.zode.web.notes.dto.ChapterSaveVo;
import com.zode.web.notes.dto.NoteSaveVo;
import com.zode.web.notes.service.NotesAdminService;
import com.zode.web.notes.util.CommonMarkMdStat;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhoump
 * @date 2026/12/26
 * @purpose
 */
@Service
public class NotesAdminServiceImpl extends BaseService implements NotesAdminService {


    @Resource
    UserInfoSession userInfoSession;

    private final String SQL_KEY = "web.notes.admin.sql.";

    /**
     * 保存笔记
     *
     * @param noteSaveVo
     * @return
     */
    @Override
    public Result saveNote(NoteSaveVo noteSaveVo) {
        Record note = new Record();
        note.set("name",noteSaveVo.getName());
        note.set("author",noteSaveVo.getAuthor());
        note.set("preface",noteSaveVo.getPreface());
        note.set("status_value",noteSaveVo.getStatusValue());
        note.set("status_text","0".equals(noteSaveVo.getStatusValue()) ? "未发布": "已发布" );
        note.set("deleted","0");
        note.set("tag_value",noteSaveVo.getTagId());
        note.set("tag_text",noteSaveVo.getTagName());
        String noteId;
        if (StrKit.isBlank(noteSaveVo.getId())){
            // 新增
            noteId = StrKit.uuid();
            note.set("zo_website_note_id",noteId);
            note.set("created_time", DateKit.getNowTime());
            note.set("updated_time", DateKit.getNowTime());
            note.set("created_user_name", userInfoSession.getUserName());
            note.set("created_user_id", userInfoSession.getUserId());
            Db.save("zo_website_note",note);
        }else{
            // 更新
            noteId = noteSaveVo.getId();
            note.set("zo_website_note_id",noteId);
            note.set("updated_time", DateKit.getNowTime());
            Db.update("zo_website_note","zo_website_note_id",note);
        }
        return success();
    }

    /**
     * 更新发布状态
     *
     * @param id
     * @param status
     * @return
     */
    @Override
    public Result updateStatus(String id, String status) {
        if (StrKit.isBlank(id) || StrKit.isBlank(status)){
            return error().setMessage("参数错误");
        }
        Record note = new Record();
        note.set("zo_website_note_id",id);
        note.set("status_value",status);
        note.set("status_text","0".equals(status) ? "未发布": "已发布");
        Db.update("zo_website_note","zo_website_note_id",note);
        return success();
    }

    /**
     * 删除笔记
     *
     * @param id
     * @return
     */
    @Override
    public Result deleteNote(String id) {
        if (StrKit.isBlank(id)){
            return error().setMessage("参数错误");
        }
        Record note = new Record();
        note.set("zo_website_note_id",id);
        note.set("deleted","1");
        Db.update("zo_website_note","zo_website_note_id",note);
        return success();
    }

    /**
     * 查询笔记列表
     *
     * @return
     */
    @Override
    public Result queryNoteList() {
        List<Record> noteList = Db.find(Db.getSqlPara(SQL_KEY + "queryNoteList",Kv.by("userId",userInfoSession.getUserId())));
        List<Record> chapterList = Db.find(Db.getSqlPara(SQL_KEY + "queryChapterList",Kv.by("userId",userInfoSession.getUserId())));
        Map<String, List<Record>> chapterMap = chapterList.stream().collect(Collectors.groupingBy(c -> c.getStr("note_id")));
        noteList.forEach(note -> {
            List<Record> cList = chapterMap.getOrDefault(note.getStr("id"), new LinkedList<>());
            if (cList.isEmpty()){
                note.set("process",0);
            }else{
                long complete = cList.stream().filter(c -> "1".equals(c.getStr("complete"))).count();
                BigDecimal process = new BigDecimal(complete).multiply(new BigDecimal(100)).divide(new BigDecimal(cList.size()), 2, RoundingMode.HALF_UP);
                note.set("process",process.doubleValue());
            }
        });
        return success().setData(noteList);
    }
    /**
     * 保存章节
     *
     * @param chapterSaveVo
     * @return
     */
    @Override
    public Result saveChapter(ChapterSaveVo chapterSaveVo) {
        Record chapter = new Record();
        chapter.set("title",chapterSaveVo.getTitle());
        chapter.set("orders",chapterSaveVo.getOrders());
        chapter.set("zo_website_note_id",chapterSaveVo.getNoteId());
        chapter.set("deleted","0");
        if (StrKit.isNotBlank(chapterSaveVo.getContent())){
            chapter.set("content",chapterSaveVo.getContent());
        }
        String chapterId = StrKit.isBlank(chapterSaveVo.getId()) ? StrKit.uuid() : chapterSaveVo.getId();
        chapter.set("zo_website_note_chapter_id",chapterId);
        chapter.set("updated_time", DateKit.getNowTime());
        chapter.set("created_user_name", userInfoSession.getUserName());
        chapter.set("created_user_id", userInfoSession.getUserId());
        // 处理树结构
        if (StrKit.isNotBlank(chapterSaveVo.getPid())){
            Record pInfo = Db.findById("zo_website_note_chapter", "zo_website_note_chapter_id", chapterSaveVo.getPid());
            chapter.set("tree_pid",pInfo.getStr("zo_website_note_chapter_id"));
            chapter.set("tree_global_id",pInfo.getStr("zo_website_note_chapter_id")+"."+chapterId);
            chapter.set("tree_level",Integer.parseInt(pInfo.getStr("tree_level"))+1);
        }else{
            chapter.set("tree_pid",null);
            chapter.set("tree_global_id",chapterId);
            chapter.set("tree_level",1);
        }
        // 计算字数以及代码行数
        if (StrKit.isNotBlank(chapterSaveVo.getContent())){
            CommonMarkMdStat.Count count = CommonMarkMdStat.readMarkDown(chapterSaveVo.getContent());
            chapter.set("text_char_count",count.textCharCount);
            chapter.set("code_line_count",count.codeLineCount);
        }else{
            chapter.set("text_char_count",0);
            chapter.set("code_line_count",0);
        }
        if (StrKit.isBlank(chapterSaveVo.getId())){
            // 新增
            chapter.set("created_time", DateKit.getNowTime());
            chapter.set("complete","0");
            Db.save("zo_website_note_chapter",chapter);
        }else{
            // 更新
            Db.update("zo_website_note_chapter","zo_website_note_chapter_id",chapter);
        }
        // 更新笔记的修改时间
        Record up = new Record().set("zo_website_note_id", chapterSaveVo.getNoteId()).set("updated_time", DateKit.getNowTime());
        Db.update("zo_website_note","zo_website_note_id",up);
        // 返回章节 id：前端保存成功后据此自动定位到该章节（新建时为全新 id）
        return success(chapterId);
    }

    /**
     * 删除章节
     *
     * @param id
     * @return
     */
    @Override
    public Result deleteChapter(String id) {
        if (StrKit.isBlank(id)){
            return error().setMessage("参数错误");
        }
        Record note = new Record();
        note.set("zo_website_note_chapter_id",id);
        note.set("deleted","1");
        Db.update("zo_website_note_chapter","zo_website_note_chapter_id",note);
        return success();
    }

    /**
     * 完成本章节
     *
     * @param id
     * @return
     */
    @Override
    public Result completeChapter(String id) {
        if (StrKit.isBlank(id)){
            return error().setMessage("参数错误");
        }
        List<Record> list = Db.find(Db.getSqlPara(SQL_KEY + "querySonChapter", Kv.by("pid", id)));
        List<Record> updateList = new LinkedList<>();
        if (!list.isEmpty()){
            // 完成章节顺带把下面的小节全部完成
            list.forEach( l -> {
                Record note = new Record();
                note.set("zo_website_note_chapter_id",l.getStr("zo_website_note_chapter_id"));
                note.set("complete","1");
                updateList.add(note);
            });
        }
        Record note = new Record();
        note.set("zo_website_note_chapter_id",id);
        note.set("complete","1");
        updateList.add(note);
        Db.batchUpdate("zo_website_note_chapter","zo_website_note_chapter_id",updateList,20);
        return success();
    }

    @Override
    public boolean deleteTag(String tagId) {
        Record update = new Record();
        update.set("zo_website_note_tag_id", tagId);
        update.set("deleted", 1);
        return Db.update("zo_website_note_tag", "zo_website_note_tag_id", update);
    }

    @Override
    public boolean insertTag(String tagName, String tagColor) {
        Record save = new Record();
        save.set("zo_website_note_tag_id", StrKit.uuid());
        save.set("name",tagName);
        save.set("color", StrKit.isBlank(tagColor) ? ColorGenerator.generateRandomHex() : tagColor);
        save.set("deleted",0);
        save.set("created_user_name", userInfoSession.getUserName());
        save.set("created_user_id", userInfoSession.getUserId());
        return Db.save("zo_website_note_tag", "zo_website_note_tag_id", save);
    }

    /**
     * 查询笔记详情
     *
     * @param id
     * @return
     */
    @Override
    public Result queryNoteDetail(String id) {
        Record note =  Db.findById("zo_website_note", "zo_website_note_id", id);
        note.set("id",note.getStr("zo_website_note_id"));
        return success().setData(note);
    }

    /**
     * 查询章节详情
     *
     * @param id
     * @return
     */
    @Override
    public Result queryChapter(String id) {
        Record chapter = Db.findFirst(Db.getSqlPara(SQL_KEY + "queryChapter", Kv.by("id", id)));
        return success().setData(chapter);
    }

    /**
     * 笔记id
     *
     * @param noteId
     * @return
     */
    @Override
    public Result queryChapterList(String noteId) {
        List<Record> chapterList = Db.findTree(new TreeInfo("id", "tree_pid"), Db.getSqlPara(SQL_KEY + "queryChapterList", Kv.by("noteId", noteId).set("userId",userInfoSession.getUserId())));
        return success().setData(chapterList);
    }

    @Override
    public List<Record> queryAllTags() {
        return Db.find(Db.getSqlPara(SQL_KEY + "queryAllTags",Kv.by("userId",userInfoSession.getUserId())));
    }
}
