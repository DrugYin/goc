package com.creative.backend.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.creative.backend.domain.SysConfig;
import com.creative.backend.mapper.SysConfigMapper;
import com.creative.backend.pojo.ResponseResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/configs")
public class AdminConfigController {

    private final SysConfigMapper configMapper;

    @GetMapping
    public ResponseResult<List<SysConfig>> listConfigs() {
        return ResponseResult.success(configMapper.selectList(new LambdaQueryWrapper<SysConfig>()
                .orderByAsc(SysConfig::getId)));
    }

    @PutMapping
    public ResponseResult<Void> updateConfig(@RequestBody SysConfig config) {
        SysConfig existing = configMapper.selectById(config.getId());
        if (existing == null) {
            return ResponseResult.fail("配置不存在");
        }
        existing.setConfigValue(config.getConfigValue());
        existing.setDescription(config.getDescription());
        configMapper.updateById(existing);
        return ResponseResult.success();
    }
}
