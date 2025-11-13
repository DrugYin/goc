package com.creative.backend.mapper;

import com.creative.backend.domain.SysProblem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
* @author Barbuda
* @description 针对表【sys_problem(题目)】的数据库操作Mapper
* @createDate 2025-11-12 15:29:23
* @Entity .domain.SysProblem
*/
@Mapper
public interface SysProblemMapper extends BaseMapper<SysProblem> {

    SysProblem selectById(Long id);

}




