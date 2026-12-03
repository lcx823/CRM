package com.crm.module.system.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.crm.common.BizException;
import com.crm.module.system.entity.SysDict;
import com.crm.module.system.mapper.SysDictMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DictService {

    private final SysDictMapper dictMapper;
    private volatile Map<String, List<SysDict>> cache;

    public List<SysDict> list(String type, String keyword) {
        return dictMapper.selectList(Wrappers.<SysDict>lambdaQuery()
                .eq(type != null && !type.isBlank(), SysDict::getDictType, type)
                .and(keyword != null && !keyword.isBlank(), w -> w
                        .like(SysDict::getDictLabel, keyword).or().like(SysDict::getDictType, keyword))
                .orderByAsc(SysDict::getDictType).orderByAsc(SysDict::getSort));
    }

    public Map<String, List<SysDict>> grouped() {
        if (cache == null) {
            cache = list(null, null).stream()
                    .collect(Collectors.groupingBy(SysDict::getDictType, LinkedHashMap::new, Collectors.toList()));
        }
        return cache;
    }

    public SysDict create(SysDict dict) {
        dictMapper.insert(dict);
        cache = null;
        return dict;
    }

    public SysDict update(Long id, SysDict dict) {
        SysDict exists = dictMapper.selectById(id);
        if (exists == null) {
            throw new BizException("字典项不存在");
        }
        dict.setId(id);
        dictMapper.updateById(dict);
        cache = null;
        return dict;
    }

    public void delete(Long id) {
        dictMapper.deleteById(id);
        cache = null;
    }
}
