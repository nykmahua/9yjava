package ${package.Service};

import ${superServiceClassPackage};
import ${FormPkg}.${entity}SearchRequest;
import ${FormPkg}.${entity}SaveRequest;
import ${FormPkg}.${entity}EditRequest;
import ${FormPkg}.${entity}DeleteRequest;
import ${package.Entity}.${entity};
import ${VoPkg}.${entity}VO;
import ${VoPkg}.${entity}InfoVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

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

    Page<${entity}VO> selectPage(Page<${entity}> page,${entity}SearchRequest searchRequest);

    List<${entity}VO> list(${entity}SearchRequest searchRequest);

    ${entity}InfoVO getInfo(Long id);

    void create(${entity}SaveRequest request);

    void update(${entity}EditRequest request);

    void delete(Long id);

    void deleteBatch(${entity}DeleteRequest request);

}