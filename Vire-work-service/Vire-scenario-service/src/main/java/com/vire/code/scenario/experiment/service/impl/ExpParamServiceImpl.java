package com.vire.code.scenario.experiment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.experiment.entity.form.ExpParamCreateRequest;
import com.vire.code.scenario.experiment.entity.form.ExpParamModifyRequest;
import com.vire.code.scenario.experiment.entity.model.ExpParam;
import com.vire.code.scenario.experiment.entity.vo.ExpParamVo;
import com.vire.code.scenario.experiment.service.IExpParamService;
import com.vire.code.scenario.experiment.mapper.ExpParamMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class ExpParamServiceImpl extends ServiceImpl<ExpParamMapper, ExpParam>
        implements IExpParamService {

    @Override
    public List<ExpParamVo> getParams(long schemeId) {
        LambdaQueryWrapper<ExpParam> query = Wrappers.<ExpParam>lambdaQuery().eq(ExpParam::getSchemeId, schemeId);
        List<ExpParam> params = baseMapper.selectList(query);
        List<ExpParamVo> paramVoList = new ArrayList<>();
        for (ExpParam param : params) {
            ExpParamVo paramVo = new ExpParamVo();
            BeanUtils.copyProperties(param, paramVo);
            paramVoList.add(paramVo);
        }
        return paramVoList;
    }

    @Override
    public long create(ExpParamCreateRequest request) {
        ExpParam param = new ExpParam();
        BeanUtils.copyProperties(request, param);
        baseMapper.insert(param);
        return param.getId();
    }

    @Override
    public void modify(long id, ExpParamModifyRequest request) {
        ExpParam param = baseMapper.selectById(id);
        if (param == null) {
            throw new ServiceException("参数不存在");
        }
        BeanUtils.copyProperties(request, param);
        param.setId(id);
        baseMapper.updateById(param);
    }

    @Override
    public void remove(long id) {
        baseMapper.deleteById(id);
    }

}




