package com.sunyard.woopay.service.channel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 分页查询公共字段
 * @Author caodaoqiang
 * @Date 2018/7/5 15:50
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageReqDto {

    /**
     * 页数
     */
    private int start;

    /**
     * 每页数据长度
     */
    private int pageSize;

    /**
     * 排序字段名+ 排序方式
     */
    private String orderBy;
}
