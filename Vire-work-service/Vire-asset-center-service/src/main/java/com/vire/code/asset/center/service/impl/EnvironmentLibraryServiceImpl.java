package com.vire.code.asset.center.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.asset.center.entity.form.environment.EnvironmentLibraryDeleteRequest;
import com.vire.code.asset.center.entity.form.environment.EnvironmentLibraryEditRequest;
import com.vire.code.asset.center.entity.form.environment.EnvironmentLibrarySaveRequest;
import com.vire.code.asset.center.entity.form.environment.EnvironmentLibrarySearchRequest;
import com.vire.code.asset.center.entity.model.EnvironmentLibrary;
import com.vire.code.asset.center.entity.vo.environment.EnvironmentLibraryInfoVO;
import com.vire.code.asset.center.entity.vo.environment.EnvironmentLibraryVO;
import com.vire.code.asset.center.mapper.EnvironmentLibraryMapper;
import com.vire.code.asset.center.service.IEnvironmentLibraryService;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.LambdaQueryWrapperUtil;
import com.vire.code.base.utils.PageConvertUtil;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * <p>
 * 环境库服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-28 11:33:43
 */
@Service
public class EnvironmentLibraryServiceImpl extends ServiceImpl<EnvironmentLibraryMapper, EnvironmentLibrary> implements IEnvironmentLibraryService {

    @Override
    public Page<EnvironmentLibraryVO> selectPage(Page<EnvironmentLibrary> page, EnvironmentLibrarySearchRequest searchRequest) {
        LambdaQueryWrapper<EnvironmentLibrary> queryWrapper = buildLambdaQueryWrapper(searchRequest);
        Page<EnvironmentLibrary> environmentLibraryPage = page(page,queryWrapper);
        return PageConvertUtil.convert(environmentLibraryPage, EnvironmentLibraryVO.class);
    }

    @Override
    public List<EnvironmentLibraryVO> list(EnvironmentLibrarySearchRequest searchRequest) {
        LambdaQueryWrapper<EnvironmentLibrary> queryWrapper = buildLambdaQueryWrapper(searchRequest);
        List<EnvironmentLibrary> environmentLibraryList = list(queryWrapper);
        return BeanUtil.copyToList(environmentLibraryList,EnvironmentLibraryVO.class);
    }

    @Override
    public EnvironmentLibraryInfoVO getInfo(Long id) {
        EnvironmentLibrary environmentLibrary = validateExist(id);
        return BeanUtil.toBean(environmentLibrary, EnvironmentLibraryInfoVO.class);
    }

    @Override
    public Long create(EnvironmentLibrarySaveRequest request) {
        validateNameExist(request.getEnvironmentName(),null);
        EnvironmentLibrary environmentLibrary = BeanUtil.toBean(request,EnvironmentLibrary.class);
        save(environmentLibrary);
        return environmentLibrary.getId();
    }

    @Override
    public void update(EnvironmentLibraryEditRequest request) {
        validateNameExist(request.getEnvironmentName(),request.getId());
        EnvironmentLibrary environmentLibrary = BeanUtil.toBean(request,EnvironmentLibrary.class);
        updateById(environmentLibrary);
    }

    private void validateNameExist(String name,Long id) {
        LambdaQueryWrapper<EnvironmentLibrary> queryWrapper = Wrappers.lambdaQuery(EnvironmentLibrary.class)
                .eq(EnvironmentLibrary::getEnvironmentName,name)
                .ne(ObjectUtil.isNotNull(id),EnvironmentLibrary::getId,id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("环境名称已存在");
        }
    }

    private EnvironmentLibrary validateExist(Long id) {
        EnvironmentLibrary environmentLibrary = getById(id);
        if (ObjectUtil.isNull(environmentLibrary)) {
            throw new ServiceException("环境不存在");
        }
        return environmentLibrary;
    }

    private LambdaQueryWrapper<EnvironmentLibrary> buildLambdaQueryWrapper(EnvironmentLibrarySearchRequest request) {
        LambdaQueryWrapper<EnvironmentLibrary> queryWrapper = Wrappers.lambdaQuery(EnvironmentLibrary.class);
        return LambdaQueryWrapperUtil.likeIgnoreCase(queryWrapper,"environment_name",request.getEnvironmentName());
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(EnvironmentLibraryDeleteRequest environmentLibraryDeleteRequest) {
        List<Long> idList = environmentLibraryDeleteRequest.getIdList();
        if (CollUtils.isEmpty(idList)) {
            throw new ServiceException("请选择要删除的数据");
        }
        removeByIds(idList);
    }

}
