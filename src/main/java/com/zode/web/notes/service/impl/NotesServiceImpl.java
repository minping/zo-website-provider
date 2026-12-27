package com.zode.web.notes.service.impl;

import com.common.base.BaseService;
import com.zo.platform.sdk.common.Result;
import com.jfinal.kit.Kv;
import com.jfinal.plugin.activerecord.Db;
import com.jfinal.plugin.activerecord.Record;
import com.jfinal.plugin.activerecord.TreeInfo;
import com.zo.platform.sdk.common.kit.DateKit;
import com.zo.platform.sdk.common.kit.StrKit;
import com.zo.platform.starter.session.UserInfoSession;
import com.zode.web.article.util.ColorGenerator;
import com.zode.web.fsrs.calculator.FSRSCurveCalculator;
import com.zode.web.fsrs.dto.CardState;
import com.zode.web.fsrs.dto.ReviewRecord;
import com.zode.web.fsrs.dto.Series;
import com.zode.web.fsrs.service.FsrsService;
import com.zode.web.fsrs.dto.Rating;
import com.zode.web.notes.dto.*;
import com.zode.web.notes.service.NotesService;
import com.zode.web.notes.util.CommonMarkMdStat;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhoump
 * @date 2026/8/15
 * @purpose
 */
@Service
public class NotesServiceImpl extends BaseService implements NotesService {


    private final String SQL_KEY = "web.notes.sql.";

    private static final Random RANDOM = new Random();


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
     * 查询已发布笔记
     *
     * @return
     */
    @Override
    public Result queryNoteListPublished() {
        List<Record> noteList = Db.find(Db.getSqlPara(SQL_KEY + "queryNoteList",Kv.by("publish","1")));
        List<Record> chapterList = Db.find(Db.getSqlPara(SQL_KEY + "queryChapterList"));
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
                note.set("text_char_count",cList.stream().filter(c -> c.get("text_char_count")!= null).map(c->c.getLong("text_char_count")).reduce(0L,Long::sum));
                note.set("code_line_count",cList.stream().filter(c -> c.getStr("code_line_count")!= null).map(c->c.getLong("code_line_count")).reduce(0L,Long::sum));
            }
        });
        return success().setData(noteList);
    }



    /**
     * 笔记id
     *
     * @param noteId
     * @return
     */
    @Override
    public Result queryChapterList(String noteId) {
        List<Record> chapterList = Db.findTree(new TreeInfo("id", "tree_pid"), Db.getSqlPara(SQL_KEY + "queryChapterList", Kv.by("noteId", noteId)));
        return success().setData(chapterList);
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
     * 随机获取一篇笔记小节
     *
     * @return
     */
    @Override
    public Result getRandomContent(String noteId) {
        String today = DateKit.formatDate2Str(new Date(), DateKit.YYYY_MM_DD);
        Kv para = Kv.by("today", today);
        if(StrKit.isNotBlank(noteId)){
            // 选择某一篇笔记
            para.set("noteId",noteId);
        }
        List<Record> list = Db.find(Db.getSqlPara(SQL_KEY + "getTodayNoStudy", para));
        if (list.isEmpty()) {
            // 今日没有可学习的小节（都已打卡或已斩杀）：返回业务提示，避免 randomInt(-1) 抛异常导致 500
            return Result.me().error().setMessage(StrKit.isNotBlank(noteId)
                    ? "这篇笔记今天没有可学习的小节了，换一篇试试吧"
                    : "今天没有可学习的小节了，明天再来吧");
        }
        int index = randomInt(list.size()-1);
        return success().setData(Kv.by("id",list.get(index).getStr("id")));
    }

    /**
     * 获取 0 ~ max 的随机整数，闭区间 [0, max]
     * @param max 最大值（包含）
     * @return 随机int
     */
    public int randomInt(int max) {
        if (max < 0) {
            throw new IllegalArgumentException("max不能小于0");
        }
        // nextInt(n) 返回 [0, n)，所以要+1才能包含max
        return RANDOM.nextInt(max + 1);
    }


    /**
     * 批量计算笔记
     *
     * @return
     */
    @Override
    public Result batchCountMd() {
        List<Record> chapterList = Db.find(Db.getSqlPara(SQL_KEY + "queryChapterList"));
        List<Record> upList = chapterList.stream().map(c -> {
            Record up = new Record();
            // 计算字数以及代码行数
            CommonMarkMdStat.Count count = CommonMarkMdStat.readMarkDown(c.getStr("content"));
            if ( StrKit.isNotBlank(c.getStr("content"))){
                up.set("text_char_count", count.textCharCount);
                up.set("code_line_count", count.codeLineCount);
            }else{
                up.set("text_char_count", 0);
                up.set("code_line_count", 0);
            }
            up.set("zo_website_note_chapter_id", c.getStr("id"));
            return up;
        }).collect(Collectors.toList());
        Db.batchUpdate("zo_website_note_chapter","zo_website_note_chapter_id",upList,50);
        return success();
    }

    /**
     * 获取笔记时间线
     *
     * @param noteId
     * @return
     */
    @Override
    public Result getNoteLine(String noteId) {
        if (StrKit.isBlank(noteId)){
            return error().setMessage("参数错误");
        }
        StudyLineDto studyLineDto = new StudyLineDto();
        Record note =  Db.findById("zo_website_note", "zo_website_note_id", noteId);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        LocalDateTime localDateTime = LocalDateTime.parse(note.getStr("created_time"), formatter);
        studyLineDto.setStartTime(localDateTime.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")));
        studyLineDto.setName(note.getStr("name"));
        List<Record> list = Db.find(Db.getSqlPara(SQL_KEY + "queryNoteLine", Kv.by("noteId", noteId)));
        if (!list.isEmpty()){
            Map<String, List<Record>> lineTimeMap = list.stream().collect(Collectors.groupingBy(l -> l.getStr("line_time")));
            List<Line> lineList = lineTimeMap.entrySet().stream().map(entry -> {
                Line line = new Line();
                line.setLineTime(entry.getKey());
                line.setLineMonth(entry.getValue().get(0).getStr("line_month"));
                List<Content> contentList = entry.getValue().stream()
                        .map(r -> new Content(r.getStr("id"), r.getStr("title"), r.getStr("complete")))
                        .collect(Collectors.toList());
                line.setContentList(contentList);
                return line;
            }).collect(Collectors.toList());
            studyLineDto.setLineList(lineList);
        }
        return success().setData(studyLineDto);
    }

    @Override
    public List<Record> queryAllTags() {
        return Db.find(Db.getSqlPara(SQL_KEY + "queryAllTags"));
    }



    @Override
    public Result queryThinkingData() {
        List<Record> tree = Db.findTree(new TreeInfo("id", "pid"), Db.getSqlPara(SQL_KEY + "queryTree"));
        return success().setData(tree);
    }
}
