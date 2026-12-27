#namespace("website.web.admin.article")

    #sql("queryAllTags")
        select zo_website_article_tag_id as tag_id,name as tag_name,color
        from zo_website_article_tag
        where deleted = '0'
          and created_user_id = #para(userId)
        order by sort_order
    #end

    #sql("queryArticleById")
        select zo_website_article_id,
               title,
               content,
               tag_value,
               tag_text,
               author_name,
               date_format(create_time,'%Y-%m-%d') create_time,
               date_format(publish_time,'%Y-%m-%d') as publish_time,
               recommend_read_time,
               cover_gradient,
               summary,
               ifnull(like_count,0) as like_count,
               ifnull(view_count,0) as view_count,
               a.status_value,a.status_text,
               a.sort_order,
               t.color,
               a.files
        from zo_website_article a
                 inner join zo_website_article_tag t on t.zo_website_article_tag_id = a.tag_value
        where zo_website_article_id = #para(id)
        order by a.create_time desc
    #end

    #sql("queryArticle")
        select zo_website_article_id,title,tag_value,tag_text,author_name,date_format(create_time,'%Y-%m-%d %H:%i') create_time,
               date_format(publish_time,'%Y-%m-%d %H:%i') as publish_time,recommend_read_time,cover_gradient,summary,ifnull(like_count,0) as like_count,
               ifnull(view_count,0) as view_count,status_value,status_text,sort_order
        from zo_website_article
        where deleted = '0'
          and created_user_id = #para(userId)
        #if(searchValue) and instr(title,#para(searchValue)) > 0 #end
        #if(tag) and tag_value = #para(tag) #end
        #if(status) and status_value = #para(status) #end
        order by create_time desc
    #end

#end