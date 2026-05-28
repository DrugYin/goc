package com.creative.backend.controller.problem.vo;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProblemVO implements Serializable {

    private Long id;

    private String customId;

    private String title;

    private String url;

    private Integer difficulty;
}
