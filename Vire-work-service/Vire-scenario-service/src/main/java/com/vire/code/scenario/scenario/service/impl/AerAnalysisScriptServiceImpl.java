package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.form.aer.AerAnalysisScriptEditRequest;
import com.vire.code.scenario.scenario.entity.form.aer.AerAnalysisScriptSaveRequest;
import com.vire.code.scenario.scenario.entity.form.aer.AerAnalysisScriptSearchRequest;
import com.vire.code.scenario.scenario.entity.model.AerAnalysisScript;
import com.vire.code.scenario.scenario.entity.vo.aer.AerAnalysisScriptInfoVO;
import com.vire.code.scenario.scenario.entity.vo.aer.AerAnalysisScriptVO;
import com.vire.code.scenario.scenario.mapper.AerAnalysisScriptMapper;
import com.vire.code.scenario.scenario.service.IAerAnalysisScriptService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * AER解析脚本表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-04-29 09:23:15
 */
@Service
public class AerAnalysisScriptServiceImpl extends ServiceImpl<AerAnalysisScriptMapper, AerAnalysisScript> implements IAerAnalysisScriptService {

    @Override
    public List<AerAnalysisScriptVO> list(AerAnalysisScriptSearchRequest searchRequest) {
        LambdaQueryWrapper<AerAnalysisScript> queryWrapper = Wrappers.<AerAnalysisScript>lambdaQuery();
        List<AerAnalysisScript> aerAnalysisScriptList = list(queryWrapper);
        return BeanUtil.copyToList(aerAnalysisScriptList,AerAnalysisScriptVO.class);
    }

    @Override
    public AerAnalysisScriptInfoVO getInfo(Long id) {
        AerAnalysisScript aerAnalysisScript = validateExist(id);
        return BeanUtil.toBean(aerAnalysisScript,AerAnalysisScriptInfoVO.class);
    }

    @Override
    public Long create(AerAnalysisScriptSaveRequest request) {
        validateNameExist(request.getScriptName(),null);
        AerAnalysisScript aerAnalysisScript = BeanUtil.toBean(request,AerAnalysisScript.class);
        save(aerAnalysisScript);
        return aerAnalysisScript.getId();
    }

    @Override
    public void update(AerAnalysisScriptEditRequest request) {
        validateExist(request.getId());
        validateNameExist(request.getScriptName(),request.getId());
        AerAnalysisScript aerAnalysisScript = BeanUtil.toBean(request,AerAnalysisScript.class);
        updateById(aerAnalysisScript);
    }

    private void validateNameExist(String name,Long id) {
        LambdaQueryWrapper<AerAnalysisScript> queryWrapper = Wrappers.lambdaQuery(AerAnalysisScript.class)
                .eq(AerAnalysisScript::getScriptName, name)
                .ne(ObjectUtil.isNotNull(id),AerAnalysisScript::getId,id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("AER解析脚本名称已存在");
        }
    }

    private AerAnalysisScript validateExist(Long id) {
        AerAnalysisScript aerAnalysisScript = getById(id);
        if (ObjectUtil.isNull(aerAnalysisScript)) {
            throw new ServiceException("AER解析脚本不存在");
        }
        return aerAnalysisScript;
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }

    @Override
    public void upload(String scriptName,String outputFormat, MultipartFile file, HttpServletResponse response) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)
        )) {
            AerAnalysisScript aerAnalysisScript = new AerAnalysisScript();
            aerAnalysisScript.setScriptName(scriptName);
            String script = reader.lines().collect(Collectors.joining("\n"));
            aerAnalysisScript.setScript(script);
            aerAnalysisScript.setOutputFormat(outputFormat);
            save(aerAnalysisScript);
        }
    }
}
