package com.vire.code.behavior.controller.model;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.behavior.entity.model.model.MAtomicActionDo;
import com.vire.code.behavior.entity.resp.KVPair;
import com.vire.code.behavior.enums.BehaviorCategoryDataTypeEnum;
import com.vire.code.entity.vo.Result;
import com.vire.code.behavior.entity.vo.model.MAtomicActionParseVo;
import com.vire.code.behavior.entity.vo.model.MAtomicActionVo;
import com.vire.code.behavior.service.master.MAtomicActionService;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

/**
* @author V
* @description 针对表【m_atomic_action(原子行为表)】的数据库操作Service
* @createDate 2024-12-04 10:22:44
*/
@Validated
@RestController
@Api(tags = "模型原子行为接口", value = "模型原子行为接口")
@RequestMapping("/mAutoAct")
@Slf4j
public class MAtomicActionController {


    @Autowired
    private MAtomicActionService service;


    @ApiOperation(value = "新增/编辑模型原子行为", notes = "新增/编辑模型原子行为")
    @ApiResponses(@ApiResponse(code = 200, message = "处理成功", response = Result.class))
    @PostMapping("/saveOrUpdate")
    public Result<Boolean> saveOrUpdate(MAtomicActionVo vo){
        service.addOrUpdate(vo);
        return Result.success(true);
    }

    @ApiOperation(value = "原子行为列表分页", notes = "原子行为列表")
    @ApiResponses(@ApiResponse(code = 200, message = "处理成功", response = Result.class))
    @GetMapping("/page")
    public Result<Page<MAtomicActionDo>> page(@RequestParam(value = "currPage",required = false)Integer currPage,
                                              @RequestParam(value = "pageSize",required = false)Integer pageSize,
                                              @RequestParam(value = "moduleId",required = false)Long moduleId){
        Page<MAtomicActionDo> page = service.pageMAutoAct(currPage, pageSize, moduleId);
        return Result.success(page);
    }

    @ApiOperation(value = "原子行为删除", notes = "原子行为删除")
    @ApiResponses(@ApiResponse(code = 200, message = "处理成功", response = Result.class))
    @DeleteMapping("/{ids}")
    public Result del(@PathVariable("ids") List<Long> ids){
        service.removeAct(ids);
        return Result.success();
    }

    @ApiOperation(value = "原子行为根据id查询信息", notes = "原子行为根据id查询信息")
    @ApiResponses(@ApiResponse(code = 200, message = "处理成功", response = Result.class))
    @GetMapping("/{id}")
    public Result<MAtomicActionDo> getInfo(@PathVariable("id") Long id){
        return Result.success(service.getById(id));
    }

    @ApiOperation(value = "行为建模-保存/修改方案并解析拼接好的json获得txt文件", notes = "行为建模-最终")
    @ApiResponses(@ApiResponse(code = 200, message = "处理成功", response = Result.class))
    @PostMapping("/parseLastJson")
    public Result parseLastJson(@Valid @RequestBody MAtomicActionParseVo vo){
        service.parseLastJson(vo);
        return Result.success();
    }

    @ApiOperation(value = "行为建模-提前解析txt文件用于展示", notes = "行为建模-提前处理txt")
    @ApiResponses(@ApiResponse(code = 200, message = "处理成功", response = Result.class))
    @PostMapping("/parseFile")
    public Result parseFile(MultipartFile file){
        return Result.success(service.parseFile(file));
    }
}
