package com.vire.code.behavior.service.master.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.behavior.entity.model.model.MAtomicActionSchemeDo;
import com.vire.code.behavior.mapper.model.MAtomicActionSchemeMapper;
import com.vire.code.behavior.service.master.MAtomicActionSchemeService;
import com.vire.code.behavior.utils.MinioUtils;
import com.vire.code.exception.ServiceException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service("mAtomicActionSchemeService")
public class MAtomicActionSchemeServiceImpl extends ServiceImpl<MAtomicActionSchemeMapper, MAtomicActionSchemeDo> implements MAtomicActionSchemeService {

    @Autowired
    private MinioUtils minioUtils;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteActionScheme(Long id){
        MAtomicActionSchemeDo schemeDo = getById(id);
        if (null == schemeDo) return;
        this.removeById(id);
        String fileUrl = schemeDo.getFileUrl();
        if (StringUtils.isNotBlank(fileUrl)){
            minioUtils.deleteFile(MinioUtils.getMinioFileName(fileUrl), minioUtils.getMinioBucketName(fileUrl));
        }

    }

    @Override
    public void removeInfo(List<Long> asList) {
        for (Long id : asList) {
            deleteActionScheme(id);
        }
    }

    @Override
    public Map<Long, MAtomicActionSchemeDo> selectMapByBehaviorIdList(List<Long> behaviorIdList) {
        List<MAtomicActionSchemeDo> mAtomicActionSchemeDos = selectListByBehaviorIdList(behaviorIdList);
        if (CollUtil.isEmpty(mAtomicActionSchemeDos)) {
            return Collections.emptyMap();
        }
        return mAtomicActionSchemeDos.stream().collect(Collectors.toMap(MAtomicActionSchemeDo::getId, Function.identity()));
    }

    @Override
    public MAtomicActionSchemeDo validateExist(Long id) {
        MAtomicActionSchemeDo actionSchemeDo = getById(id);
        if (ObjectUtil.isNull(actionSchemeDo)) {
            throw new ServiceException("行为树不存在");
        }
        return actionSchemeDo;
    }

    @Override
    public MAtomicActionSchemeDo update(Long id, String name) {
        MAtomicActionSchemeDo mAtomicActionSchemeDo = validateExist(id);
        mAtomicActionSchemeDo.setName(name);

        String actionJson = mAtomicActionSchemeDo.getActionJson();
        if (StrUtils.isNotBlank(actionJson)) {
            JSONObject jsonObject = JSONObject.parseObject(actionJson);
            if (jsonObject.containsKey("processorName")) {
                jsonObject.put("processorName",name);
            }
            String jsonString = JSONObject.toJSONString(jsonObject);
            mAtomicActionSchemeDo.setActionJson(jsonString);
        }

        updateById(mAtomicActionSchemeDo);
        return mAtomicActionSchemeDo;
    }

    private List<MAtomicActionSchemeDo> selectListByBehaviorIdList(List<Long> behaviorIdList) {
        LambdaQueryWrapper<MAtomicActionSchemeDo> queryWrapper = Wrappers.lambdaQuery(MAtomicActionSchemeDo.class)
                .in(MAtomicActionSchemeDo::getId, behaviorIdList);
        return list(queryWrapper);
    }
}