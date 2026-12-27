package com.zode.web.api.service;

import com.zo.platform.sdk.common.Result;
import com.zode.web.api.dto.ApiSaveDto;

/**
 * @author zhoump
 * @date 2026/12/26
 * @purpose
 */
public interface ApiAdminService {

    /**
     * 保存
     * @param apiSaveDto
     * @return
     */
    Result saveApi(ApiSaveDto apiSaveDto);

    /**
     * 查询api数据
     * @param id
     * @return
     */
    Result queryApiById(String id);

    /**
     * 删除
     * @param id
     * @return
     */
    Result deleteApi(String id);

    /**
     * 查询api列表
     * @return
     */
    Result queryApiList();

    /**
     * 保存标签
     * @param id
     * @param name
     * @param color
     * @return
     */
    Result saveApiTag(String id,String name, String color);

    /**
     * 删除标签
     * @param id
     * @return
     */
    Result deleteApiTag(String id);

    /**
     * 查询标签
     * @return
     */
    Result queryApiTagList();
}
