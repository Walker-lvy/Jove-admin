package com.jove.common.core;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 通用树形结构节点
 * <p>
 * 适用于部门树、菜单树、分类树等场景。
 * 使用方式：将扁平列表通过 {@link com.jove.common.utils.TreeUtils} 转为树形结构。
 * </p>
 *
 * @param <T> 节点 ID 类型（通常为 Long 或 String）
 * @author jove
 */
@Data
public class TreeNode<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 节点 ID
     */
    private T id;

    /**
     * 父节点 ID
     */
    private T parentId;

    /**
     * 节点名称
     */
    private String label;

    /**
     * 节点权重 / 排序号
     */
    private Integer weight;

    /**
     * 扩展属性（存放业务字段，如 icon、path、type 等）
     */
    private Map<String, Object> extra;

    /**
     * 子节点列表
     */
    private List<TreeNode<T>> children = new ArrayList<>();

    /**
     * 添加子节点
     *
     * @param child 子节点
     */
    public void addChild(TreeNode<T> child) {
        this.children.add(child);
    }
}
