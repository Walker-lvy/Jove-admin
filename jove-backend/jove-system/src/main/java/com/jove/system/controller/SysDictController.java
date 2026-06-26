package com.jove.system.controller;

import com.jove.common.core.PageResult;
import com.jove.common.core.R;
import com.jove.common.core.SortItem;
import com.jove.system.domain.dto.SysDictForm;
import com.jove.system.domain.dto.SysDictQuery;
import com.jove.system.domain.vo.SysDictVo;
import com.jove.system.service.SysDictService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 字典管理控制器
 *
 * @author jove
 */
@RestController
@RequestMapping("/system/dict")
@RequiredArgsConstructor
public class SysDictController {

    private final SysDictService sysDictService;

    // ==================== 分页 ====================

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:dict:list')")
    public R<PageResult<SysDictVo>> list(SysDictQuery query,
                                         @RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(sysDictService.page(query, pageNum, pageSize));
    }

    // ==================== 树 ====================

    @PreAuthorize("@ss.hasPermission('system:dict:list')")
    @GetMapping("/tree")
    public R<List<SysDictVo>> tree(SysDictQuery query) {
        return R.ok(sysDictService.tree(query));
    }

    @PreAuthorize("@ss.hasPermission('system:dict:list')")
    @GetMapping("/treeSelect")
    public R<List<SysDictVo>> treeSelect() {
        return R.ok(sysDictService.treeSelect());
    }

    // ==================== 详情 ====================

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dict:query')")
    public R<SysDictVo> getById(@PathVariable Long id) {
        return R.ok(sysDictService.getById(id));
    }

    // ==================== 公共缓存接口 ====================

    @GetMapping("/type/{dictType}")
    public R<List<SysDictVo>> getByDictType(@PathVariable String dictType) {
        return R.ok(sysDictService.getByDictType(dictType));
    }

    // ==================== 创建 ====================

    @PostMapping
    @PreAuthorize("hasAuthority('system:dict:add')")
    public R<Void> create(@Valid @RequestBody SysDictForm form) {
        sysDictService.create(form);
        return R.ok();
    }

    // ==================== 更新 ====================

    @PutMapping
    @PreAuthorize("hasAuthority('system:dict:edit')")
    public R<Void> update(@Valid @RequestBody SysDictForm form) {
        sysDictService.update(form);
        return R.ok();
    }

    // ==================== 删除 ====================

    @DeleteMapping("/{ids}")
    @PreAuthorize("hasAuthority('system:dict:remove')")
    public R<Void> delete(@PathVariable List<Long> ids) {
        sysDictService.delete(ids);
        return R.ok();
    }

    // ==================== 排序 ====================

    @PutMapping("/sort")
    @PreAuthorize("hasAuthority('system:dict:edit')")
    public R<Void> updateSort(@RequestBody List<SortItem> items) {
        sysDictService.updateSort(items);
        return R.ok();
    }
}
