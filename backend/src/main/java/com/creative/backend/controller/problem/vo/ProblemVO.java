package com.creative.backend.controller.problem.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author LiChongWei
 * @date 2025/11/12 16:08
 * @description
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProblemVO implements Serializable {

    private Long id;

    private Long customId;

    private String title;

    private String url;

    private int difficulty;

}
