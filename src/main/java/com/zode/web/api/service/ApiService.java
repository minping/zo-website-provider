package com.zode.web.api.service;

import com.zo.platform.sdk.common.Result;
import com.zode.web.api.dto.ApiSaveDto;

/**
 * @author zhoump
 * @date 2026/5/31
 * @purpose
 */
public interface ApiService {


    /**
     * 查询api数据
     * @param id
     * @return
     */
    Result queryApiById(String id);


    /**
     * 查询标签
     * @return
     */
    Result queryApiTagList();

    /**
     * 首页查询精选api
     * @return
     */
    Result querySomeApiList();

    /**
     * 查询api
     * @param searchValue
     * @param tag
     * @return
     */
    Result queryAllApiList(String searchValue, String tag);
}
