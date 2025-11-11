package ${package.ServiceImpl};

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import ${superServiceImplClassPackage};
import com.vire.code.evaluate.entity.convert.I${entity}Convert;
import ${FormPkg}.${entity}CreateRequest;
import ${FormPkg}.${entity}ModifyRequest;
import ${package.Entity}.${entity};
import ${VoPkg}.${entity}Vo;
import ${package.Mapper}.${table.mapperName};
import ${package.Service}.${table.serviceName};
import com.vire.code.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    @Autowired
    private I${entity}Convert ${entity?uncap_first}Convert;

    @Override
    public List<${entity}Vo> getList() {
        LambdaQueryWrapper<${entity}> query = Wrappers.<${entity}>lambdaQuery();

        List<${entity}> ${entity?uncap_first}List = baseMapper.selectList(query);
        List<${entity}Vo> ${entity?uncap_first}VoList = ${entity?uncap_first}List.stream()
                .map(e -> ${entity?uncap_first}Convert.toVo(e))
                .collect(Collectors.toList());

        return ${entity?uncap_first}VoList;
    }

    @Override
    public ${entity}Vo getById(Long id) {
        ${entity} ${entity?uncap_first} = baseMapper.selectById(id);
        if (${entity?uncap_first} == null) {
            throw new ServiceException("${table.comment!}不存在");
        }

        ${entity}Vo ${entity?uncap_first}Vo = ${entity?uncap_first}Convert.toVo(${entity?uncap_first});
        return ${entity?uncap_first}Vo;
    }

    @Override
    public Long create(${entity}CreateRequest request) {
        ${entity} ${entity?uncap_first} = ${entity?uncap_first}Convert.toEntity(request);
        baseMapper.insert(${entity?uncap_first});
        return ${entity?uncap_first}.getId();
    }

    @Override
    public void modify(Long id, ${entity}ModifyRequest request) {
        requireExists(id);
        ${entity} ${entity?uncap_first} = ${entity?uncap_first}Convert.toEntity(request);
        ${entity?uncap_first}.setId(id);
        baseMapper.updateById(${entity?uncap_first});
    }

    private void requireExists(Long id) {
        LambdaQueryWrapper<${entity}> query = Wrappers.<${entity}>lambdaQuery()
                .eq(${entity}::getId, id);
        Integer count = baseMapper.selectCount(query);
        if (count == 0) {
            throw new ServiceException("${table.comment!}不存在");
        }
    }

    @Override
    public void remove(Long id) {
        baseMapper.deleteById(id);
    }

}
