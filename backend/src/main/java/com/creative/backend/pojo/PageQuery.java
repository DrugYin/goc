package com.creative.backend.pojo;

import lombok.Data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * @author LiChongWei
 * @date 2025/11/12 16:10
 * @description 分页查询基类
 */
@Data
public class PageQuery {

    /**
     * 页码，从1开始
     */
    @Min(value = 1, message = "页码必须大于0")
    private int page = 1;

    /**
     * 每页大小
     */
    @Min(value = 1, message = "每页大小必须大于0")
    @Max(value = 100, message = "每页大小不能超过100")
    private int pageSize = 10;

}
