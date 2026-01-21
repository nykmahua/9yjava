package ${ConvertPkg};

import ${package.Entity}.${entity};
import ${VoPkg}.${entity}Vo;
import ${FormPkg}.${entity}CreateRequest;
import ${FormPkg}.${entity}ModifyRequest;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * <p>
 * ${table.comment!}数据转换
 * </p>
 *
 * @author ${author}
 * @date ${date}
 */
@Mapper(componentModel = "spring")
public interface I${entity}Convert {

    ${entity} toEntity(${entity}CreateRequest request);

    ${entity} toEntity(${entity}ModifyRequest request);

    ${entity}Vo toVo(${entity} entity);

    List<${entity}Vo> toVo(List<${entity}> entities);

}