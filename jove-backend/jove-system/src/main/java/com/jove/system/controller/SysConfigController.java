package com.jove.system.controller;

import com.jove.common.core.PageResult;
import com.jove.common.core.R;
import com.jove.system.domain.dto.SysConfigForm;
import com.jove.system.domain.dto.SysConfigQuery;
import com.jove.system.domain.vo.SysConfigVo;
import com.jove.system.service.SysConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统配置管理控制器
 *
 * @author jove
 */
@RestController
@RequestMapping("/system/config")
@RequiredArgsConstructor
public class SysConfigController {

    private final SysConfigService sysConfigService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:config:list')")
    public R<PageResult<SysConfigVo>> list(SysConfigQuery query,
                                           @RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(sysConfigService.page(query, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:config:query')")
    public R<SysConfigVo> getById(@PathVariable Long id) {
        return R.ok(sysConfigService.getById(id));
    }

    /**
     * 根据参数键名查询参数值（公共接口，带缓存）
     */
    @GetMapping("/configKey/{configKey}")
    public R<String> getByConfigKey(@PathVariable String configKey) {
        return R.ok(sysConfigService.getByConfigKey(configKey));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('system:config:add')")
    public R<Void> create(@Valid @RequestBody SysConfigForm form) {
        sysConfigService.create(form);
        return R.ok();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('system:config:edit')")
    public R<Void> update(@Valid @RequestBody SysConfigForm form) {
        sysConfigService.update(form);
        return R.ok();
    }

    @DeleteMapping("/{ids}")
    @PreAuthorize("hasAuthority('system:config:remove')")
    public R<Void> delete(@PathVariable List<Long> ids) {
        sysConfigService.delete(ids);
        return R.ok();
    }
}
