package ${package.Service};

import ${superServiceClassPackage};
import ${FormPkg}.${entity}CreateRequest;
import ${FormPkg}.${entity}ModifyRequest;
import ${package.Entity}.${entity};
import ${VoPkg}.${entity}Vo;

import java.util.List;

/**
 * <p>
 * ${table.comment!}服务类
 * </p>
 *
 * @author ${author}
 * @date ${date}
 */
public interface ${table.serviceName} extends ${superServiceClass}<${entity}> {

    List<${entity}Vo> getList();

    ${entity}Vo getById(Long id);

    Long create(${entity}CreateRequest request);

    void modify(Long id, ${entity}ModifyRequest request);

    void remove(Long id);

}