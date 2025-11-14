package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.utils.IdUtil;
import com.vire.code.scenario.common.utils.TreeBuilder;
import com.vire.code.scenario.module.entity.convert.IPlatCategoryConvert;
import com.vire.code.scenario.module.entity.form.PlatCategoryCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatCategoryModifyRequest;
import com.vire.code.scenario.module.entity.model.PlatCategory;
import com.vire.code.scenario.module.entity.vo.PlatCategoryTreeVo;
import com.vire.code.scenario.module.mapper.PlatCategoryMapper;
import com.vire.code.scenario.module.service.IPlatCategoryService;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class PlatCategoryServiceImpl extends ServiceImpl<PlatCategoryMapper, PlatCategory>
        implements IPlatCategoryService {

    private final IPlatCategoryConvert platCategoryConvert;

    public PlatCategoryServiceImpl(IPlatCategoryConvert platCategoryConvert) {
        this.platCategoryConvert = platCategoryConvert;
    }

    @Override
    public List<PlatCategoryTreeVo> getTree() {
        LambdaQueryWrapper<PlatCategory> query = Wrappers.lambdaQuery();
        List<PlatCategory> categories = baseMapper.selectList(query);

        List<PlatCategoryTreeVo> categoryTreeVoList = platCategoryConvert.toVo(categories);
        List<PlatCategoryTreeVo> tree = TreeBuilder.build(categoryTreeVoList);

        return tree;
    }

    @Override
    public long create(PlatCategoryCreateRequest request) {
        requireUniqueName(null, request.getName());
        Long parentId = request.getParentId();
        String parentUuid = null;
        if (parentId != null) {
            PlatCategory parentCategory = baseMapper.selectById(parentId);
            parentUuid = parentCategory.getUuid();
        }

        PlatCategory category = platCategoryConvert.toEntity(request);
        category.setUuid(IdUtil.uuid());
        category.setParentUuid(parentUuid);
        baseMapper.insert(category);
        return category.getId();
    }

    @Override
    public void modify(long id, PlatCategoryModifyRequest request) {
        requireExists(id);
        requireUniqueName(id, request.getName());

        PlatCategory category = platCategoryConvert.toEntity(request);
        category.setId(id);
        baseMapper.updateById(category);
    }

    @Override
    public void remove(long id) {
        requireNoChild(id);

        baseMapper.deleteById(id);
    }

    private void requireUniqueName(Long id, String name) {
        LambdaQueryWrapper<PlatCategory> query = Wrappers.<PlatCategory>lambdaQuery()
                .eq(PlatCategory::getName, name);
        if (id != null) {
            query = query.ne(PlatCategory::getId, id);
        }
        Integer count = baseMapper.selectCount(query);
        if (count > 0) {
            throw new ServiceException("平台类型分类名称[" + name + "]重复");
        }
    }

    private void requireExists(Long id) {
        LambdaQueryWrapper<PlatCategory> query = Wrappers.<PlatCategory>lambdaQuery()
                .eq(PlatCategory::getId, id);
        Integer count = baseMapper.selectCount(query);
        if (count == 0) {
            throw new ServiceException("平台类型分类不存在");
        }
    }

    private void requireNoChild(Long id) {
        LambdaQueryWrapper<PlatCategory> query = Wrappers.<PlatCategory>lambdaQuery()
                .eq(PlatCategory::getParentId, id);
        Integer count = baseMapper.selectCount(query);
        if (count > 0) {
            throw new ServiceException("请先删除子数据");
        }
    }

}




