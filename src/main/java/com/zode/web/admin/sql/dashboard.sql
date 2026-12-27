#namespace("admin.dashboard.sql")

    #sql("queryArticleDayStatics")
        SELECT
            COUNT(*) AS num,
            DATE_FORMAT(create_time,'%Y-%m-%d') AS days
        FROM zo_website_article
        WHERE deleted = '0'
         and created_user_id = #para(userId)
        GROUP BY DATE_FORMAT(create_time,'%Y-%m-%d')
    #end


    #sql("queryArticleStatics")
        SELECT
            COUNT(zo_website_article_id) AS num,
            SUM(CASE WHEN status_value = '1' THEN 1 ELSE 0 END) AS publish_num,
            SUM(CASE WHEN status_value = '0' THEN 1 ELSE 0 END) AS un_publish_num,
            SUM(IFNULL(like_count,0)) AS like_count,
            SUM(IFNULL(view_count,0)) AS view_count
        FROM zo_website_article
        WHERE deleted = '0'
          and created_user_id = #para(userId)
    #end


    #sql("queryNoteList")
        SELECT zo_website_note_id AS id,name,author,DATE_FORMAT(created_time,'%Y年%m月%d日') AS created_time,DATE_FORMAT(updated_time,'%Y年%m月%d日') AS updated_time,preface,status_value,status_text
        FROM zo_website_note
        WHERE deleted = '0'
          #if(publish == '1')
          AND status_value = '1'
        #end
        AND created_user_id = #para(userId)
        ORDER BY status_value DESC,updated_time DESC
    #end

    #sql("queryChapterList")
        select zo_website_note_chapter_id as id,zo_website_note_id as note_id,title,orders,ifnull(complete,'0') as complete,
               tree_pid,tree_global_id,tree_level,text_char_count,code_line_count,complete
        from zo_website_note_chapter
        where deleted = '0'
          #if(noteId)
          and zo_website_note_id = #para(noteId)
        #end
          AND created_user_id = #para(userId)
        order by tree_level asc,orders+0 asc
    #end

    #sql("queryNoteDay")
        SELECT  DATE_FORMAT(nc.created_time,'%Y-%m-%d') AS day,COUNT(1) AS num,any_value(DATE_FORMAT(nc.created_time,'%Y-%m')) AS month
        FROM zo_website_note_chapter nc
                 INNER JOIN zo_website_note n ON nc.zo_website_note_id = n.zo_website_note_id AND n.deleted = '0'
        WHERE nc.deleted = '0'
          AND nc.tree_level = '2'
          AND nc.content IS NOT NULL
          AND nc.created_user_id = #para(userId)
        GROUP BY DATE_FORMAT(nc.created_time,'%Y-%m-%d')
    #end

    #sql("queryReviewDay")
        SELECT  DATE_FORMAT(nc.created_time,'%Y-%m-%d') AS day,COUNT(1) AS num,any_value(DATE_FORMAT(nc.created_time,'%Y-%m')) AS month
        FROM zo_website_study_record nc
        WHERE nc.deleted = '0'
          #if(month)
          and DATE_FORMAT(nc.created_time,'%Y-%m') = #para(month)
        #end
          AND nc.created_user_id = #para(userId)
        GROUP BY DATE_FORMAT(nc.created_time,'%Y-%m-%d')
        ORDER BY DATE_FORMAT(nc.created_time,'%Y-%m-%d') DESC
    #end

#end