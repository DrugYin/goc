package com.creative.backend.controller.problem.param;

import com.creative.backend.pojo.PageQuery;
import lombok.Data;

/**
 * @author LiChongWei
 * @date 2025/11/12 16:16
 * @description
 */
@Data
public class QueryProblemParam extends PageQuery {

    private String searchStr;

}
