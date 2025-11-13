package com.creative.backend.controller.problem.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @author LiChongWei
 * @date 2025/11/12 16:08
 * @description
 */
@Data
public class ProblemVO implements Serializable {

    private Long id;

    private Long customId;

    private String title;

    private String url;

    private int difficulty;

}
