package ${package.Controller};

import com.vire.code.entity.vo.Result;
import ${package.Entity}.${entity};
import ${FormPkg}.${entity}SearchRequest;
import ${FormPkg}.${entity}SaveRequest;
import ${FormPkg}.${entity}EditRequest;
import ${FormPkg}.${entity}DeleteRequest;
import ${VoPkg}.${entity}VO;
import ${VoPkg}.${entity}InfoVO;
import ${package.Service}.I${entity}Service;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;
import javax.validation.Valid;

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
@Validated
public class ${table.controllerName} {

    @Resource
    private I${entity}Service ${entity?uncap_first}Service;

    @GetMapping("/page")
    @ApiOperation(value = "获取${table.comment!}列表-分页")
    public Result<Page<${entity}VO>> selectPage(Page<${entity}> page,${entity}SearchRequest searchRequest) {
        return Result.success(${entity?uncap_first}Service.selectPage(page,searchRequest));
    }

    @GetMapping
    @ApiOperation(value = "获取${table.comment!}列表")
    public Result<List<${entity}VO>> list(${entity}SearchRequest searchRequest) {
        List<${entity}VO> ${entity?uncap_first}List = ${entity?uncap_first}Service.list(searchRequest);
        return Result.success(${entity?uncap_first}List);
    }

    @GetMapping("/get-info")
    @ApiOperation(value = "获取${table.comment!}")
    public Result<${entity}InfoVO> getInfo(@ApiParam(value = "${table.comment!}ID") @RequestParam(value = "id") Long id) {
        ${entity}InfoVO ${entity?uncap_first} = ${entity?uncap_first}Service.getInfo(id);
        return Result.success(${entity?uncap_first});
    }

    @PostMapping
    @ApiOperation(value = "创建${table.comment!}")
    public Result<?> create(@Valid @RequestBody ${entity}SaveRequest saveRequest) {
        ${entity?uncap_first}Service.create(saveRequest);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "修改${table.comment!}")
    public Result<?> update(@Valid @RequestBody ${entity}EditRequest editRequest) {
        ${entity?uncap_first}Service.update(editRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除${table.comment!}")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        ${entity?uncap_first}Service.delete(id);
        return Result.success();
    }

    @DeleteMapping("/delete-batch")
    @ApiOperation(value = "批量删除${table.comment!}")
    public Result<?> deleteBatch(@Valid @RequestBody ${entity}DeleteRequest deleteRequest) {
        ${entity?uncap_first}Service.deleteBatch(deleteRequest);
        return Result.success();
    }

}
