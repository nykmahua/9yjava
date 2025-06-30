package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.dto.BehaviorAnalysisDTO;
import com.vire.code.scenario.module.entity.dto.BehaviorModelDTO;
import com.vire.code.scenario.module.entity.dto.NavigationAnalysisDTO;
import com.vire.code.scenario.module.entity.dto.NavigationModelDTO;
import com.vire.code.scenario.module.entity.vo.BehaviorModelVo;
import com.vire.code.scenario.module.entity.vo.GroupNameVo;
import com.vire.code.scenario.module.entity.vo.ModelUpdateVo;
import com.vire.code.scenario.module.entity.vo.NavigationModelVo;
import com.vire.code.scenario.scenario.entity.dto.K3SBehaviorModelDTO;
import com.vire.code.scenario.scenario.entity.dto.K3SNavigationModelDTO;
import com.vire.code.scenario.scenario.service.IK3SModelService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@Api(tags = "K3S模型管理", value = "K3S模型管理")
@RequestMapping("/k3sModel")
@Slf4j
public class K3SModelController {

    @Autowired
    private IK3SModelService k3SModelService;

    /**
     * 保存txt文件
     * @return
     */
    @ApiOperation(value = "保存行为txt文件")
    @PostMapping(value = "/saveBehTxt", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<BehaviorModelDTO> saveBehTxt(@RequestPart("file") MultipartFile file,
                                               @RequestParam("parentId") String parentId,
                                               @RequestParam("behaviorName") String behaviorName) {

        BehaviorModelVo vo = new BehaviorModelVo();
        vo.setParentId(parentId);
        vo.setBehaviorName(behaviorName);

        BehaviorModelDTO behaviorModelDTO = new BehaviorModelDTO();
        try {
            String originalFilename = file.getOriginalFilename();
            String txtJson = new String(file.getBytes(), StandardCharsets.UTF_8);
            behaviorModelDTO = k3SModelService.saveBehTxt(txtJson, originalFilename, vo);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.success(behaviorModelDTO);
    }

    /**
     * 保存txt文件
     * @return
     */
    @ApiOperation(value = "保存导航txt文件")
    @PostMapping(value = "/saveNavTxt", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<NavigationModelDTO> saveNavTxt(@RequestPart("file") MultipartFile file,
                                                 @RequestParam("parentId") String parentId,
                                                 @RequestParam("navigationName") String navigationName) {
        NavigationModelVo vo = new NavigationModelVo();
        vo.setParentId(parentId);
        vo.setNavigationName(navigationName);

        NavigationModelDTO navigationModelDTO = new NavigationModelDTO();
        try {
            String originalFilename = file.getOriginalFilename();
            String txtJson = new String(file.getBytes());
            navigationModelDTO = k3SModelService.saveNavTxt(txtJson, originalFilename, vo);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.success(navigationModelDTO);
    }

    /**
     * 解析txt文件
     * @return
     */
    @ApiOperation(value = "行为模型txt文件解析，数据生成新的txt文件")
    @PostMapping(value = "/behaviorAnalysis")
    public Result<Boolean> behaviorAnalysis(@RequestBody BehaviorAnalysisDTO dto, HttpServletResponse response) {
        try {
            k3SModelService.behTxtAnalysis(dto, response);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail(false);
        }
        return Result.success(true);
    }

    /**
     * 解析txt文件
     * @return
     */
    @ApiOperation(value = "导航模型txt文件解析，数据生成新的txt文件")
    @PostMapping(value = "/navigationAnalysis")
    public Result<Boolean> navigationAnalysis(@RequestBody NavigationAnalysisDTO dto, HttpServletResponse response) {
        try {
            k3SModelService.navTxtAnalysis(dto, response);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail(false);
        }
        return Result.success(true);
    }

    @ApiOperation(value = "新增行为模型分组名称")
    @PostMapping(value = "/addBehaviorModel")
    public Result<String> addBehaviorModel(@RequestBody GroupNameVo vo){
        String behaviorGroupName = vo.getBehaviorGroupName();
        k3SModelService.addBehaviorModel(behaviorGroupName);
        return Result.success(Result.SUCCESSFUL_MSG);
    }

    @ApiOperation(value = "查询行为模型")
    @GetMapping(value = "/listBehaviorModel")
    public Result<List<K3SBehaviorModelDTO>> listBehaviorModel(){
        List<K3SBehaviorModelDTO> list = k3SModelService.listBehaviorModel();
        return Result.success(list);
    }

    @ApiOperation(value = "新增导航模型分组名称")
    @PostMapping(value = "/addNavigationModel")
    public Result<String> addNavigationModel(@RequestBody GroupNameVo vo){
        String navigationGroupName = vo.getNavigationGroupName();
        k3SModelService.addNavigationModel(navigationGroupName);
        return Result.success(Result.SUCCESSFUL_MSG);
    }


    @ApiOperation(value = "查询导航模型")
    @GetMapping(value = "/listNavigationModel")
    public Result<List<K3SNavigationModelDTO>> listNavigationModel(){
        List<K3SNavigationModelDTO> list = k3SModelService.listNavigationModel();
        return Result.success(list);
    }

    @ApiOperation(value = "删除行为模型数据")
    @GetMapping(value = "/deleteBehaviorModel")
    public Result<Boolean> deleteBehaviorModel(@RequestParam("id") String id){
        k3SModelService.deleteBehaviorModel(id);
        return Result.success(true);
    }

    @ApiOperation(value = "删除导航模型数据")
    @GetMapping(value = "/deleteNavigationModel")
    public Result<Boolean> deleteNavigationModel(@RequestParam("id") String id){
        k3SModelService.deleteNavigationModel(id);
        return Result.success(true);
    }

    @ApiOperation(value = "修改行为模型数据")
    @PostMapping(value = "/updateBehaviorModel")
    public Result<String> updateBehaviorModel(@RequestBody ModelUpdateVo vo){
        k3SModelService.updateBehaviorModel(vo);
        return Result.success(Result.SUCCESSFUL_MSG);
    }

    @ApiOperation(value = "修改导航模型数据")
    @PostMapping(value = "/updateNavigationModel")
    public Result<String> updateNavigationModel(@RequestBody ModelUpdateVo vo){
        k3SModelService.updateNavigationModel(vo);
        return Result.success(Result.SUCCESSFUL_MSG);
    }


}
