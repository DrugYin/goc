package com.creative.backend.controller.problem.param;

import com.creative.backend.pojo.PageQuery;
import lombok.Data;

import java.util.List;

/**
 * @author LiChongWei
 * @date 2025/11/12 16:16
 * @description
 */
@Data
public class QueryProblemsParam extends PageQuery {

    private String searchStr;

    private List<Integer> difficulties;

}
