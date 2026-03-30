package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.scenario.entity.convert.IExperimentTaskDesignConvert;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskDesignCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskDesignModifyRequest;
import com.vire.code.scenario.scenario.entity.model.ExperimentTaskDesign;
import com.vire.code.scenario.scenario.entity.vo.ExperimentTaskDesignVo;
import com.vire.code.scenario.scenario.mapper.ExperimentTaskDesignMapper;
import com.vire.code.scenario.scenario.service.IExperimentTaskDesignService;
import com.vire.code.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 想定实验任务-设计服务实现类
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-03-30 14:38:50
 */
@Service
public class ExperimentTaskDesignServiceImpl extends ServiceImpl<ExperimentTaskDesignMapper, ExperimentTaskDesign> implements IExperimentTaskDesignService {

    @Autowired
    private IExperimentTaskDesignConvert experimentTaskDesignConvert;

    @Override
    public List<ExperimentTaskDesignVo> getList() {
        LambdaQueryWrapper<ExperimentTaskDesign> query = Wrappers.<ExperimentTaskDesign>lambdaQuery();

        List<ExperimentTaskDesign> experimentTaskDesignList = baseMapper.selectList(query);
        List<ExperimentTaskDesignVo> experimentTaskDesignVoList = experimentTaskDesignList.stream()
                .map(e -> experimentTaskDesignConvert.toVo(e))
                .collect(Collectors.toList());

        return experimentTaskDesignVoList;
    }

    @Override
    public ExperimentTaskDesignVo getById(Long id) {
        ExperimentTaskDesign experimentTaskDesign = baseMapper.selectById(id);
        if (experimentTaskDesign == null) {
            throw new ServiceException("想定实验任务-设计不存在");
        }

        ExperimentTaskDesignVo experimentTaskDesignVo = experimentTaskDesignConvert.toVo(experimentTaskDesign);
        return experimentTaskDesignVo;
    }

    @Override
    public Long create(ExperimentTaskDesignCreateRequest request) {
        ExperimentTaskDesign experimentTaskDesign = experimentTaskDesignConvert.toEntity(request);
        baseMapper.insert(experimentTaskDesign);
        return experimentTaskDesign.getId();
    }

    @Override
    public void modify(Long id, ExperimentTaskDesignModifyRequest request) {
        requireExists(id);
        ExperimentTaskDesign experimentTaskDesign = experimentTaskDesignConvert.toEntity(request);
        experimentTaskDesign.setId(id);
        baseMapper.updateById(experimentTaskDesign);
    }

    private void requireExists(Long id) {
        LambdaQueryWrapper<ExperimentTaskDesign> query = Wrappers.<ExperimentTaskDesign>lambdaQuery()
                .eq(ExperimentTaskDesign::getId, id);
        Integer count = baseMapper.selectCount(query);
        if (count == 0) {
            throw new ServiceException("想定实验任务-设计不存在");
        }
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

}
