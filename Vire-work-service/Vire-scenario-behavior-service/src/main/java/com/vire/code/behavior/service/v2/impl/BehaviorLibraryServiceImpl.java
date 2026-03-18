package com.vire.code.behavior.service.v2.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.base.utils.ZipUtil;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibraryEditRequest;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibraryImportRequest;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibrarySaveRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorLibrary;
import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorLibraryInfoVO;
import com.vire.code.behavior.mapper.v2.BehaviorLibraryMapper;
import com.vire.code.behavior.service.v2.IBehaviorLibraryService;
import com.vire.code.behavior.utils.AnalysisBehaviorFileUtil;
import com.vire.code.behavior.utils.LocalCacheUtil;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 行为库服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
@Slf4j
@Service
public class BehaviorLibraryServiceImpl extends ServiceImpl<BehaviorLibraryMapper, BehaviorLibrary> implements IBehaviorLibraryService {

    @Resource
    private AnalysisBehaviorFileUtil analysisBehaviorFileUtil;

    @Override
    public BehaviorLibraryInfoVO getInfo(Long id) {
        BehaviorLibrary behaviorLibrary = validateExist(id);
        return BeanUtil.toBean(behaviorLibrary,BehaviorLibraryInfoVO.class);
    }

    @Override
    public Long create(BehaviorLibrarySaveRequest request) {
        validateNameExist(request.getBehaviorName(),null,request.getGroupId());
        BehaviorLibrary behaviorLibrary = BeanUtil.toBean(request,BehaviorLibrary.class);
        save(behaviorLibrary);
        return behaviorLibrary.getId();
    }

    @Override
    public void update(BehaviorLibraryEditRequest request) {
        validateNameExist(request.getBehaviorName(),request.getId(),request.getGroupId());
        validateExist(request.getId());
        BehaviorLibrary behaviorLibrary = BeanUtil.toBean(request,BehaviorLibrary.class);
        updateById(behaviorLibrary);
    }

    private void validateNameExist(String name,Long id,Long groupId) {
        LambdaQueryWrapper<BehaviorLibrary> queryWrapper = Wrappers.lambdaQuery(BehaviorLibrary.class)
                .eq(BehaviorLibrary::getBehaviorName,name)
                .eq(BehaviorLibrary::getGroupId,groupId)
                .ne(ObjectUtil.isNotNull(id),BehaviorLibrary::getId,id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("行为库名称已存在");
        }
    }

    @Override
    public BehaviorLibrary validateExist(Long id) {
        BehaviorLibrary behaviorLibrary = getById(id);
        if (ObjectUtil.isNull(behaviorLibrary)) {
            throw new ServiceException("行为库不存在");
        }
        return behaviorLibrary;
    }

    @Override
    public void importBehavior(BehaviorLibraryImportRequest importRequest) throws IOException {
        MultipartFile[] files = importRequest.getFiles();
        for (MultipartFile file : files) {
            analysisBehaviorFileUtil.analysisFile(file,importRequest.getGroupId());
        }
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }

    @Override
    public List<BehaviorLibrary> selectListByKeyword(String keyword) {
        LambdaQueryWrapper<BehaviorLibrary> queryWrapper = Wrappers.lambdaQuery(BehaviorLibrary.class)
                .like(StrUtils.isNotBlank(keyword), BehaviorLibrary::getBehaviorName, keyword);
        return list(queryWrapper);
    }

    @Override
    public Map<Long, List<BehaviorLibrary>> selectMapByKeyword(String keyword) {
        List<BehaviorLibrary> behaviorLibraryList = selectListByKeyword(keyword);
        return CollUtils.groupBy(behaviorLibraryList,BehaviorLibrary::getGroupId);
    }
}
