package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.io.IoUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.constants.MinioBucketConstants;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.minio.XMinioClient;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.scenario.scenario.entity.form.ScriptFunctionLibrarySearchRequest;
import com.vire.code.scenario.scenario.entity.form.ScriptFunctionLibrarySaveRequest;
import com.vire.code.scenario.scenario.entity.form.ScriptFunctionLibraryEditRequest;
import com.vire.code.scenario.scenario.entity.model.ScriptFunctionLibrary;
import com.vire.code.scenario.scenario.entity.vo.ScriptFunctionLibraryVO;
import com.vire.code.scenario.scenario.mapper.ScriptFunctionLibraryMapper;
import com.vire.code.scenario.scenario.service.IScriptFunctionLibraryService;
import com.vire.code.exception.ServiceException;
import io.minio.GetObjectResponse;
import org.springframework.stereotype.Service;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 脚本函数库服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-08 09:14:32
 */
@Service
public class ScriptFunctionLibraryServiceImpl extends ServiceImpl<ScriptFunctionLibraryMapper, ScriptFunctionLibrary> implements IScriptFunctionLibraryService {

    @Resource
    private XMinioClient xMinioClient;

    @Override
    public List<ScriptFunctionLibraryVO> list(ScriptFunctionLibrarySearchRequest searchRequest) {
        LambdaQueryWrapper<ScriptFunctionLibrary> queryWrapper = Wrappers.<ScriptFunctionLibrary>lambdaQuery();
        List<ScriptFunctionLibrary> scriptFunctionLibraryList = list(queryWrapper);
        if (CollUtils.isEmpty(scriptFunctionLibraryList)) {
            return Collections.emptyList();
        }
        return CollUtils.mapToList(scriptFunctionLibraryList,item -> {
            ScriptFunctionLibraryVO libraryVO = BeanUtil.toBean(item, ScriptFunctionLibraryVO.class);
            GetObjectResponse response = xMinioClient.get(libraryVO.getFileId());
            String content = IoUtil.read(response, StandardCharsets.UTF_8);
            libraryVO.setScriptContent(content);
            return libraryVO;
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ScriptFunctionLibrarySaveRequest request) {
        validateNameExist(request.getName(),null);
        ScriptFunctionLibrary scriptFunctionLibrary = BeanUtil.toBean(request,ScriptFunctionLibrary.class);

        MinioFileCommonVo commonVo = xMinioClient.upload(MinioBucketConstants.SCRIPT_FUNCTION_LIBRARY_BUCKET, request.getFile());
        if (ObjectUtil.isNull(commonVo)) {
            throw new ServiceException("文件上传失败");
        }
        scriptFunctionLibrary.setFileId(commonVo.getId());
        scriptFunctionLibrary.setFileName(commonVo.getOriginalName());

        save(scriptFunctionLibrary);
        return scriptFunctionLibrary.getId();
    }

    @Override
    public void update(ScriptFunctionLibraryEditRequest request) {
        validateNameExist(request.getName(),request.getId());
        ScriptFunctionLibrary scriptFunction = validateExist(request.getId());
        ScriptFunctionLibrary scriptFunctionLibrary = BeanUtil.toBean(request,ScriptFunctionLibrary.class);

        if (StrUtils.isNotBlank(request.getScriptContent())) {
            byte[] bytes = request.getScriptContent().getBytes(StandardCharsets.UTF_8);
            InputStream inputStream = new ByteArrayInputStream(bytes);
            MinioFileCommonVo commonVo = xMinioClient.upload(MinioBucketConstants.SCRIPT_FUNCTION_LIBRARY_BUCKET, scriptFunction.getFileName(), bytes.length - 1L, inputStream);
            if (ObjectUtil.isNull(commonVo)) {
                throw new ServiceException("文件上传失败");
            }
            scriptFunctionLibrary.setFileId(commonVo.getId());
            scriptFunctionLibrary.setFileName(commonVo.getOriginalName());
        }

        updateById(scriptFunctionLibrary);
    }

    private void validateNameExist(String name,Long id) {
        LambdaQueryWrapper<ScriptFunctionLibrary> queryWrapper = Wrappers.lambdaQuery(ScriptFunctionLibrary.class)
                .eq(ScriptFunctionLibrary::getName,name)
                .ne(ObjectUtil.isNotNull(id),ScriptFunctionLibrary::getId,id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("脚本函数库名称已存在");
        }
    }

    private ScriptFunctionLibrary validateExist(Long id) {
        ScriptFunctionLibrary scriptFunctionLibrary = getById(id);
        if (ObjectUtil.isNull(scriptFunctionLibrary)) {
            throw new ServiceException("脚本函数库不存在");
        }
        return scriptFunctionLibrary;
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }
}
