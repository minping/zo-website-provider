package com.zode.web.notes.controller;

import com.common.base.BaseController;
import com.jfinal.plugin.activerecord.Record;
import com.zo.platform.sdk.common.Result;
import com.zode.web.notes.dto.ChapterSaveVo;
import com.zode.web.notes.dto.NoteSaveVo;
import com.zode.web.notes.service.NotesAdminService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhoump
 * @date 2026/8/15
 * @purpose 笔记后台维护模块
 */
@RestController
@RequestMapping("/admin/notes")
public class NotesAdminController extends BaseController {

    @Resource
    private NotesAdminService notesService;

    @PostMapping("/saveNote")
    public Result saveNote(@RequestBody NoteSaveVo noteSaveVo){
        return notesService.saveNote(noteSaveVo);
    }

    @GetMapping("/updateStatus")
    public Result updateStatus(String id,String status){
        return notesService.updateStatus(id,status);
    }

    @GetMapping("/queryNoteDetail")
    public Result queryNoteDetail(String id){
        return notesService.queryNoteDetail(id);
    }

    @GetMapping("/deleteNote")
    public Result deleteNote(String id){
        return notesService.deleteNote(id);
    }

    @GetMapping("/queryNoteList")
    public Result queryNoteList(){
        return notesService.queryNoteList();
    }

    @PostMapping("/saveChapter")
    public Result saveChapter(@RequestBody ChapterSaveVo chapterSaveVo){
        return notesService.saveChapter(chapterSaveVo);
    }

    @GetMapping("/queryChapter")
    public Result queryChapter(String id){
        return notesService.queryChapter(id);
    }

    @GetMapping("/queryChapterList")
    public Result queryChapterList(String noteId){
        return notesService.queryChapterList(noteId);
    }

    @GetMapping("/deleteChapter")
    public Result deleteChapter(String id){
        return notesService.deleteChapter(id);
    }

    @GetMapping("/completeChapter")
    public Result completeChapter(String id){
        return notesService.completeChapter(id);
    }

    @GetMapping("/queryAllTags")
    public Result queryAllTags(){
        List<Record> list = notesService.queryAllTags();
        return Result.me().success().setData(list);
    }

    @PostMapping("/insertTag")
    public Result insertTag(String tagName,String tagColor){
        return notesService.insertTag(tagName,tagColor) ? Result.me().success() : Result.me().error();
    }

    @GetMapping("/deleteTag")
    public Result deleteTag(String tagId){
        return notesService.deleteTag(tagId) ? Result.me().success() : Result.me().error();
    }
}
