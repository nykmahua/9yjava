package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.utils.IdUtil;
import com.vire.code.scenario.scenario.entity.convert.IDataCollectSchemeConvert;
import com.vire.code.scenario.scenario.entity.form.DataCollectSchemeCreateRequest;
import com.vire.code.scenario.scenario.entity.form.DataCollectSchemeModifyRequest;
import com.vire.code.scenario.scenario.entity.model.DataCollectScheme;
import com.vire.code.scenario.scenario.entity.vo.DataCollectIndexVo;
import com.vire.code.scenario.scenario.entity.vo.DataCollectSchemeVo;
import com.vire.code.scenario.scenario.mapper.DataCollectSchemeMapper;
import com.vire.code.scenario.scenario.service.IDataCollectSchemeService;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class DataCollectSchemeServiceImpl extends ServiceImpl<DataCollectSchemeMapper, DataCollectScheme>
        implements IDataCollectSchemeService {

    @Autowired
    private IDataCollectSchemeConvert dataCollectSchemeConvert;

    @Override
    public List<DataCollectSchemeVo> getList() {
        LambdaQueryWrapper<DataCollectScheme> query = Wrappers.<DataCollectScheme>lambdaQuery()
                .select(DataCollectScheme::getId, DataCollectScheme::getName, DataCollectScheme::getDisplayName);

        List<DataCollectScheme> schemes = baseMapper.selectList(query);

        List<DataCollectSchemeVo> schemeVoList = schemes.stream()
                .map(s -> dataCollectSchemeConvert.toVo(s))
                .collect(Collectors.toList());
        return schemeVoList;
    }

    @Override
    public DataCollectSchemeVo getById(Long id) {
        DataCollectScheme scheme = baseMapper.selectById(id);
        if (scheme == null) {
            throw new ServiceException("采集方案不存在");
        }

        DataCollectSchemeVo schemeVo = dataCollectSchemeConvert.toVo(scheme);
        List<DataCollectIndexVo> indexes = getIndexes(schemeVo.getTemplate());
        schemeVo.setIndexes(indexes);
        return schemeVo;
    }

    @Override
    public String getTemplateByName(String name) {
        LambdaQueryWrapper<DataCollectScheme> query = Wrappers.<DataCollectScheme>lambdaQuery()
                .eq(DataCollectScheme::getName, name).last("limit 1");
        DataCollectScheme scheme = baseMapper.selectOne(query);
        if (scheme == null) {
            throw new ServiceException("采集方案不存在");
        }
        return scheme.getTemplate();
    }

    @Override
    public String replaceVarValue(String template, List<String> enabledIndexes) {
        Matcher matcher = indexPattern.matcher(template);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String name = "";
            if (matcher.groupCount() > 0) {
                name = StringUtils.trim(matcher.group(1));
            }
            if (enabledIndexes.contains(name)) {
                matcher.appendReplacement(sb, "true");
            } else {
                matcher.appendReplacement(sb, "false");
            }
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private final Pattern indexPattern = Pattern.
            compile("@var\\(\\s*([\\u4e00-\\u9fa5\\w]+)\\s*,\\s*([\\u4e00-\\u9fa5\\w]+)\\s*,\\s*([\\u4e00-\\u9fa5\\w]+)\\s*\\)");

    private List<DataCollectIndexVo> getIndexes(String template) {
        if (StringUtils.isBlank(template)) {
            return new ArrayList<>();
        }

        Matcher matcher = indexPattern.matcher(template);
        List<DataCollectIndexVo> indexes = new ArrayList<>();
        while (matcher.find()) {
            String name = null;
            String displayName = null;
            String enabledStr = null;
            if (matcher.groupCount() > 0) {
                name = StringUtils.trim(matcher.group(1));
            }
            if (matcher.groupCount() > 1) {
                displayName = StringUtils.trim(matcher.group(2));
            }
            if (matcher.groupCount() > 2) {
                enabledStr = StringUtils.trim(matcher.group(3));
            }
            boolean enabled = BooleanUtils.toBoolean(enabledStr);

            if (name != null && displayName != null) {
                DataCollectIndexVo indexVo = new DataCollectIndexVo();
                indexVo.setName(name);
                indexVo.setDisplayName(displayName);
                indexVo.setEnabled(enabled);
                indexes.add(indexVo);
            }
        }
        return indexes;
    }

    @Override
    public Long create(DataCollectSchemeCreateRequest request) {
        validateDisplayNameExist(request.getDisplayName(),null);
        DataCollectScheme scheme = dataCollectSchemeConvert.toEntity(request);
        scheme.setName(IdUtil.uuid());
        baseMapper.insert(scheme);
        return scheme.getId();
    }

    private void validateDisplayNameExist(@NotBlank(message = "显示名称不可为空") String displayName, Long id) {
        LambdaQueryWrapper<DataCollectScheme> queryWrapper = Wrappers.lambdaQuery(DataCollectScheme.class)
                .eq(DataCollectScheme::getDisplayName, displayName)
                .ne(ObjectUtil.isNotNull(id), DataCollectScheme::getId, id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("名称已存在");
        }
    }

    @Override
    public void modify(Long id, DataCollectSchemeModifyRequest request) {
        requireExists(id);
        DataCollectScheme scheme = dataCollectSchemeConvert.toEntity(request);
        scheme.setId(id);
        baseMapper.updateById(scheme);
    }

    private void requireExists(Long id) {
        LambdaQueryWrapper<DataCollectScheme> query = Wrappers.<DataCollectScheme>lambdaQuery()
                .eq(DataCollectScheme::getId, id);
        Integer count = baseMapper.selectCount(query);
        if (count == 0) {
            throw new ServiceException("采集方案不存在");
        }
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

}




