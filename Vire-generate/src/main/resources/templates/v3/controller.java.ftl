package ${package.Controller};

import com.vire.code.entity.vo.Result;
import ${FormPkg}.${entity}CreateRequest;
import ${FormPkg}.${entity}EditRequest;
import ${VoPkg}.${entity}VO;
import ${package.Service}.I${entity}Service;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * ${table.comment!}服务
 * </p>
 *
 * @author ${author}
 * @date ${date}
 */
@RestController
@Api(tags = "${table.comment!}服务", value = "${table.comment!}服务")
@RequestMapping("/${controllerMappingHyphen}")
public class ${table.controllerName} {

    @Resource
    private I${entity}Service ${entity?uncap_first}Service;

    @GetMapping("")
    @ApiOperation(value = "获取${table.comment!}列表", notes = "获取${table.comment!}列表")
    public Result<List<${entity}VO>> list() {
        List<${entity}VO> ${entity?uncap_first}List = ${entity?uncap_first}Service.list();
        return Result.success(${entity?uncap_first}List);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取${table.comment!}", notes = "根据想定ID获取${table.comment!}")
    public Result<${entity}VO> getById(@ApiParam(value = "${table.comment!}ID") @PathVariable long id) {
        ${entity}Vo ${entity?uncap_first} = ${entity?uncap_first}Service.getById(id);
        return Result.success(${entity?uncap_first});
    }

    @PostMapping
    @ApiOperation(value = "创建${table.comment!}")
    public Result<Long> create(@Validated @RequestBody ${entity}SaveRequest saveRequest) {
        Long id = ${entity?uncap_first}Service.create(request);
        return Result.success(id);
    }

    @PutMapping
    @ApiOperation(value = "修改${table.comment!}")
    public Result<?> update(@Valid @RequestBody ${entity}EditRequest editRequest) {
        ${entity?uncap_first}Service.update(id, request);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除${table.comment!}")
    public Result<?> delete(@RequestParam(value = "id") long id) {
        ${entity?uncap_first}Service.delete(id);
        return Result.success();
    }

}
