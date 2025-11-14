package com.creative.backend.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author LiChongWei
 * @date 2025/11/12 16:10
 * @description
 */
@AllArgsConstructor
@Data
public class PageResult<T> implements Serializable {

    private Long total;

    private List<T> data;

}
