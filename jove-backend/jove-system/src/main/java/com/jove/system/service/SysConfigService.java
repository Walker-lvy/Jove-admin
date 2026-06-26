package com.jove.system.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jove.common.core.PageResult;
import com.jove.common.exception.ServiceException;
import com.jove.system.domain.dto.SysConfigForm;
import com.jove.system.domain.dto.SysConfigQuery;
import com.jove.system.domain.entity.SysConfig;
import com.jove.system.domain.vo.SysConfigVo;
import com.jove.system.mapper.SysConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 系统配置管理服务
 * <p>
 * 提供系统配置参数的 CRUD 操作和 Redis 缓存管理。
 * 缓存 Key 格式：sys_config:KEY:{configKey}
 * </p>
 *
 * @author jove
 */
@Service
@RequiredArgsConstructor
public class SysConfigService {

    private static final String CACHE_KEY_PREFIX = "sys_config:KEY:";
    private static final long CACHE_EXPIRE_HOURS = 24;

    private final SysConfigMapper sysConfigMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 分页查询系统配置
     */
    public PageResult<SysConfigVo> page(SysConfigQuery query, int pageNum, int pageSize) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(query.getConfigName()), SysConfig::getConfigName, query.getConfigName());
        wrapper.like(StrUtil.isNotBlank(query.getConfigKey()), SysConfig::getConfigKey, query.getConfigKey());
        wrapper.eq(StrUtil.isNotBlank(query.getConfigType()), SysConfig::getConfigType, query.getConfigType());
        wrapper.orderByDesc(SysConfig::getId);

        Page<SysConfig> page = sysConfigMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);

        List<SysConfigVo> voList = page.getRecords().stream().map(entity -> {
            SysConfigVo vo = new SysConfigVo();
            BeanUtils.copyProperties(entity, vo);
            return vo;
        }).toList();

        return new PageResult<>(voList, page.getTotal());
    }

    /**
     * 查询配置详情
     */
    public SysConfigVo getById(Long id) {
        SysConfig entity = sysConfigMapper.selectById(id);
        if (entity == null) {
            throw new ServiceException("配置参数不存在");
        }
        SysConfigVo vo = new SysConfigVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    /**
     * 根据参数键名查询参数值（带 Redis 缓存）
     *
     * @param configKey 参数键名
     * @return 参数值
     */
    public String getByConfigKey(String configKey) {
        String cacheKey = CACHE_KEY_PREFIX + configKey;

        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached.toString();
        }

        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, configKey);
        SysConfig entity = sysConfigMapper.selectOne(wrapper);

        String value = entity != null ? entity.getConfigValue() : null;
        if (value != null) {
            redisTemplate.opsForValue().set(cacheKey, value, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        }
        return value;
    }

    /**
     * 新增配置
     */
    public void create(SysConfigForm form) {
        checkConfigKeyUnique(form.getConfigKey(), null);

        SysConfig entity = new SysConfig();
        BeanUtils.copyProperties(form, entity);
        sysConfigMapper.insert(entity);
    }

    /**
     * 修改配置
     */
    public void update(SysConfigForm form) {
        SysConfig existing = sysConfigMapper.selectById(form.getId());
        if (existing == null) {
            throw new ServiceException("配置参数不存在");
        }

        if (!existing.getConfigKey().equals(form.getConfigKey())) {
            checkConfigKeyUnique(form.getConfigKey(), form.getId());
            evictCache(existing.getConfigKey());
        }

        BeanUtils.copyProperties(form, existing);
        sysConfigMapper.updateById(existing);
        evictCache(form.getConfigKey());
    }

    /**
     * 删除配置（物理删除）
     */
    public void delete(List<Long> ids) {
        for (Long id : ids) {
            SysConfig entity = sysConfigMapper.selectById(id);
            if (entity == null) {
                continue;
            }
            if ("Y".equals(entity.getConfigType())) {
                throw new ServiceException("内置配置'" + entity.getConfigKey() + "'不可删除");
            }
            sysConfigMapper.deleteById(id);
            evictCache(entity.getConfigKey());
        }
    }

    /**
     * 校验参数键名唯一性
     */
    private void checkConfigKeyUnique(String configKey, Long excludeId) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, configKey);
        wrapper.ne(excludeId != null, SysConfig::getId, excludeId);
        Long count = sysConfigMapper.selectCount(wrapper);
        if (count > 0) {
            throw new ServiceException("参数键名'" + configKey + "'已存在");
        }
    }

    /**
     * 清除指定参数键名的缓存
     */
    private void evictCache(String configKey) {
        redisTemplate.delete(CACHE_KEY_PREFIX + configKey);
    }
}
