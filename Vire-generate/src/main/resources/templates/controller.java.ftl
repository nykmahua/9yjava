package ${package.Controller};

import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.entity.form.${entity}CreateRequest;
import com.vire.code.evaluate.entity.form.${entity}ModifyRequest;
import com.vire.code.evaluate.entity.vo.${entity}Vo;
import com.vire.code.evaluate.service.I${entity}Service;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private I${entity}Service ${entity?uncap_first}Service;

    @GetMapping("")
    @ApiOperation(value = "获取${table.comment!}列表", notes = "获取${table.comment!}列表")
    public Result<List<${entity}Vo>> getList() {
        List<${entity}Vo> ${entity?uncap_first}List = ${entity?uncap_first}Service.getList();
        return Result.success(${entity?uncap_first}List);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取${table.comment!}", notes = "根据想定ID获取${table.comment!}")
    public Result<${entity}Vo> getById(@ApiParam(value = "${table.comment!}ID") @PathVariable long id) {
        ${entity}Vo ${entity?uncap_first} = ${entity?uncap_first}Service.getById(id);
        return Result.success(${entity?uncap_first});
    }

    @PostMapping("")
    @ApiOperation(value = "创建${table.comment!}")
    public Result<Long> create(@Validated @RequestBody ${entity}CreateRequest request) {
        Long id = ${entity?uncap_first}Service.create(request);
        return Result.success(id);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "修改${table.comment!}")
    public Result<?> modify(@ApiParam(value = "${table.comment!}ID") @PathVariable long id,
                            @Validated @RequestBody ${entity}ModifyRequest request) {
        ${entity?uncap_first}Service.modify(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除${table.comment!}")
    public Result<?> remove(@ApiParam(value = "${table.comment!}ID") @PathVariable long id) {
        ${entity?uncap_first}Service.remove(id);
        return Result.success();
    }

}
