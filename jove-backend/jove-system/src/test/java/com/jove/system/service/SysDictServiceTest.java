package com.jove.system.service;

import com.jove.common.exception.ServiceException;
import com.jove.system.domain.dto.SysDictForm;
import com.jove.system.domain.entity.SysDict;
import com.jove.system.mapper.SysDictMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SysDictServiceTest {

    @Mock
    private SysDictMapper sysDictMapper;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    private SysDictService service;

    @BeforeEach
    void setUp() {
        service = new SysDictService(sysDictMapper, redisTemplate);
    }

    @Test
    void createDataNodeCopiesDictTypeFromParentType() {
        SysDict parent = dict(10L, 0L, 1, "Enable Status", "sys_enable_status", null);
        when(sysDictMapper.selectById(10L)).thenReturn(parent);
        when(sysDictMapper.selectCount(any())).thenReturn(0L);

        SysDictForm form = new SysDictForm();
        form.setParentId(10L);
        form.setNodeType(2);
        form.setDictName("Enabled");
        form.setDictValue("1");
        form.setStatus(1);

        service.create(form);

        ArgumentCaptor<SysDict> captor = ArgumentCaptor.forClass(SysDict.class);
        verify(sysDictMapper).insert(captor.capture());
        assertThat(captor.getValue().getDictType()).isEqualTo("sys_enable_status");
    }

    @Test
    void createDataNodeRejectsMissingParentType() {
        SysDictForm form = new SysDictForm();
        form.setParentId(0L);
        form.setNodeType(2);
        form.setDictName("Enabled");
        form.setDictValue("1");

        assertThatThrownBy(() -> service.create(form))
                .isInstanceOf(ServiceException.class);
    }

    @Test
    void createDataNodeRejectsDuplicateValueWithinSameDictType() {
        SysDict parent = dict(10L, 0L, 1, "Enable Status", "sys_enable_status", null);
        when(sysDictMapper.selectById(10L)).thenReturn(parent);
        when(sysDictMapper.selectCount(any())).thenReturn(1L);

        SysDictForm form = new SysDictForm();
        form.setParentId(10L);
        form.setNodeType(2);
        form.setDictName("Enabled");
        form.setDictValue("1");

        assertThatThrownBy(() -> service.create(form))
                .isInstanceOf(ServiceException.class);
    }

    @Test
    void getByDictTypeReadsEnabledDataNodesByDictTypeAndCachesResult() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("sys_dict:TYPE:sys_enable_status")).thenReturn(null);
        when(sysDictMapper.selectList(any())).thenReturn(List.of(
                dict(11L, 10L, 2, "Enabled", "sys_enable_status", "1")
        ));

        var result = service.getByDictType("sys_enable_status");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDictName()).isEqualTo("Enabled");
        assertThat(result.get(0).getDictValue()).isEqualTo("1");
        verify(valueOperations).set(eq("sys_dict:TYPE:sys_enable_status"), any(), anyLong(), any());
    }

    @Test
    void deleteTypeNodeDeletesChildrenAndEvictsTypeCache() {
        SysDict type = dict(10L, 0L, 1, "Enable Status", "sys_enable_status", null);
        SysDict child = dict(11L, 10L, 2, "Enabled", "sys_enable_status", "1");
        when(sysDictMapper.selectById(10L)).thenReturn(type);
        when(sysDictMapper.selectList(any())).thenReturn(List.of(child), Collections.emptyList());

        service.delete(List.of(10L));

        verify(sysDictMapper).deleteById(11L);
        verify(sysDictMapper).deleteById(10L);
        verify(redisTemplate).delete("sys_dict:TYPE:sys_enable_status");
    }

    private SysDict dict(Long id, Long parentId, Integer nodeType, String name, String type, String value) {
        SysDict dict = new SysDict();
        dict.setId(id);
        dict.setParentId(parentId);
        dict.setNodeType(nodeType);
        dict.setDictName(name);
        dict.setDictType(type);
        dict.setDictValue(value);
        dict.setStatus(1);
        dict.setIsSystem(0);
        return dict;
    }
}
