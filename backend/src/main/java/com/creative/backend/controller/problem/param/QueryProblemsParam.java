package com.creative.backend.controller.problem.param;

import com.creative.backend.pojo.PageQuery;
import java.util.List;
import lombok.Data;

@Data
public class QueryProblemsParam extends PageQuery {

    private String searchStr;

    private List<Integer> difficulties;
}
