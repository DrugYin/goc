package com.creative.backend.controller.problem.param;

import com.creative.backend.pojo.PageQuery;
import lombok.Data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;

/**
 * @author LiChongWei
 * @date 2025/11/12 16:16
 * @description 题目查询参数
 */
@Data
public class QueryProblemsParam extends PageQuery {

    /**
     * 搜索关键字
     */
    private String searchStr;

    /**
     * 难度列表
     */
    private List<Integer> difficulties;

}
