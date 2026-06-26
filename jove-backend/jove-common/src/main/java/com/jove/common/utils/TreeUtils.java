package com.jove.common.utils;

import com.jove.common.core.TreeNode;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 树形结构工具类
 * <p>
 * 将扁平的列表数据转为树形结构，支持自定义 ID 提取和排序。
 * </p>
 *
 * @author jove
 */
public class TreeUtils {

    private TreeUtils() {
    }

    /**
     * 将扁平列表构建为树形结构
     *
     * @param nodes        扁平的节点列表
     * @param rootParentId 根节点的父ID（通常为 0L 或 null）
     * @param <T>          节点 ID 类型
     * @return 树形结构的根节点列表
     */
    public static <T> List<TreeNode<T>> buildTree(List<TreeNode<T>> nodes, T rootParentId) {
        if (nodes == null || nodes.isEmpty()) {
            return Collections.emptyList();
        }

        Map<T, List<TreeNode<T>>> parentIdMap = nodes.stream()
                .collect(Collectors.groupingBy(node ->
                        node.getParentId() != null ? node.getParentId() : null
                ));

        for (TreeNode<T> node : nodes) {
            List<TreeNode<T>> children = parentIdMap.get(node.getId());
            if (children != null) {
                children.sort(Comparator.comparing(
                        n -> n.getWeight() != null ? n.getWeight() : 0
                ));
                node.setChildren(children);
            }
        }

        List<TreeNode<T>> roots = parentIdMap.get(rootParentId);
        if (roots != null) {
            roots.sort(Comparator.comparing(
                    n -> n.getWeight() != null ? n.getWeight() : 0
            ));
        }
        return roots != null ? roots : Collections.emptyList();
    }

    /**
     * 将业务对象列表转换为树形节点列表并构建树
     *
     * @param items        业务对象列表
     * @param idExtractor  提取 ID 的函数
     * @param pidExtractor 提取父 ID 的函数
     * @param labelMapper  提取显示名称的函数
     * @param rootParentId 根节点的父ID
     * @param <E>          业务对象类型
     * @param <T>          ID 类型
     * @return 树形结构根节点列表
     */
    public static <E, T> List<TreeNode<T>> buildTree(
            List<E> items,
            Function<E, T> idExtractor,
            Function<E, T> pidExtractor,
            Function<E, String> labelMapper,
            T rootParentId) {

        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }

        List<TreeNode<T>> nodes = items.stream().map(item -> {
            TreeNode<T> node = new TreeNode<>();
            node.setId(idExtractor.apply(item));
            node.setParentId(pidExtractor.apply(item));
            node.setLabel(labelMapper.apply(item));
            return node;
        }).collect(Collectors.toList());

        return buildTree(nodes, rootParentId);
    }

    /**
     * 获取树中所有子节点（递归展开）
     *
     * @param node 树节点
     * @param <T>  ID 类型
     * @return 所有后代节点的扁平列表（不包含自身）
     */
    public static <T> List<TreeNode<T>> getAllChildren(TreeNode<T> node) {
        if (node == null || node.getChildren() == null || node.getChildren().isEmpty()) {
            return Collections.emptyList();
        }

        List<TreeNode<T>> result = new ArrayList<>();
        Deque<TreeNode<T>> stack = new ArrayDeque<>(node.getChildren());

        while (!stack.isEmpty()) {
            TreeNode<T> current = stack.pop();
            result.add(current);
            if (current.getChildren() != null && !current.getChildren().isEmpty()) {
                stack.addAll(current.getChildren());
            }
        }
        return result;
    }
}
