package ${package.ServiceImpl};

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import ${superServiceImplClassPackage};
import ${FormPkg}.${entity}SearchRequest;
import ${FormPkg}.${entity}SaveRequest;
import ${FormPkg}.${entity}EditRequest;
import ${FormPkg}.${entity}DeleteRequest;
import ${package.Entity}.${entity};
import ${VoPkg}.${entity}VO;
import ${VoPkg}.${entity}InfoVO;
import ${package.Mapper}.${table.mapperName};
import ${package.Service}.${table.serviceName};
import com.vire.code.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.base.utils.PageConvertUtil;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * ${table.comment!}服务实现类
 * </p>
 *
 * @author ${author}
 * @date ${date}
 */
@Service
public class ${table.serviceImplName} extends ${superServiceImplClass}<${table.mapperName}, ${entity}> implements ${table.serviceName} {

    @Override
    public Page<${entity}VO> selectPage(Page<${entity}> page,${entity}SearchRequest searchRequest) {
        LambdaQueryWrapper<${entity}> queryWrapper = Wrappers.<${entity}>lambdaQuery();
        Page<${entity}> ${entity?uncap_first}Page = page(page,queryWrapper);
        return PageConvertUtil.convert(${entity?uncap_first}Page,${entity}VO.class);
    }

    @Override
    public List<${entity}VO> list(${entity}SearchRequest searchRequest) {
        LambdaQueryWrapper<${entity}> queryWrapper = Wrappers.<${entity}>lambdaQuery();
        List<${entity}> ${entity?uncap_first}List = list(queryWrapper);
        return BeanUtil.copyToList(${entity?uncap_first}List,${entity}VO.class);
    }

    @Override
    public ${entity}InfoVO getInfo(Long id) {
        ${entity} ${entity?uncap_first} = validateExist(id);
        return BeanUtil.toBean(${entity?uncap_first},${entity}InfoVO.class);
    }

    @Override
    public Long create(${entity}SaveRequest request) {
        ${entity} ${entity?uncap_first} = BeanUtil.toBean(request,${entity}.class);
        save(${entity?uncap_first});
        return ${entity?uncap_first}.getId();
    }

    @Override
    public void update(${entity}EditRequest request) {
        validateExist(request.getId());
        ${entity} ${entity?uncap_first} = BeanUtil.toBean(request,${entity}.class);
        updateById(${entity?uncap_first});
    }

    private void validateNameExist(String name,Long id) {
        LambdaQueryWrapper<${entity}> queryWrapper = Wrappers.lambdaQuery(${entity}.class);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("${table.comment!}名称已存在");
        }
    }

    private ${entity} validateExist(Long id) {
        ${entity} ${entity?uncap_first} = getById(id);
        if (ObjectUtil.isNull(${entity?uncap_first})) {
            throw new ServiceException("${table.comment!}不存在");
        }
        return ${entity?uncap_first};
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }

    @Override
    public void deleteBatch(${entity}DeleteRequest request) {
        List<Long> idList = request.getIdList();
        removeByIds(idList);
    }

}
