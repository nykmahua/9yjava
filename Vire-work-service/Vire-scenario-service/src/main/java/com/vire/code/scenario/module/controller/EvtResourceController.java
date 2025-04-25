package com.vire.code.scenario.module.controller;


import com.vire.code.base.utils.LoginUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.Listener.EvtFileParesEventListener;
import com.vire.code.scenario.module.entity.model.EvtResource;
import com.vire.code.scenario.module.event.EvtFileParesEvent;
import com.vire.code.scenario.module.service.IEvtResourceService;
import com.vire.code.scenario.module.entity.vo.EvtResourceVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;
@Slf4j
@RestController
@RequestMapping("/resource")
@Api(tags = "evt资源库", value = "evt资源库")
public class EvtResourceController {

    @Resource
    private IEvtResourceService iEvtResourceService;

    @Autowired
    private ApplicationContext applicationContext;


    @ApiOperation(value = "添加evt 文件资源")
    @PostMapping("/addEvtFiles")
    public Result<Object> addEvtFiles(@RequestParam("file") MultipartFile[] files) {
        Result fail = checkAddEvtParam(files);
        if (fail != null) return fail;
        List<String> fileIds = iEvtResourceService.addEvtResource(files, LoginUtil.currentUserId());
        if(fileIds !=null || !fileIds.isEmpty()){
            //对事件进行监听，解析事件阅读器evt文件
            applicationContext.publishEvent(new EvtFileParesEvent(this,fileIds));
            return Result.success("上传成功");
        }
        return Result.success("上传失败");
    }

    @ApiOperation("读取事件文件表")
    @PostMapping("/evtList")
    public Result<List<EvtResource>> evtList(@RequestBody EvtResourceVo evtResourceVo){
       return Result.success(iEvtResourceService.selectEvtResourceVos(evtResourceVo));
    }

    @ApiOperation("删除evt事件")
    @PostMapping("/deleteVet")
    public Result<List<EvtResource>> deleteVet(@RequestBody List<String> fileIds){
        if(fileIds.isEmpty()){
            return Result.fail();
        }
        iEvtResourceService.deleteVetByFileIds(fileIds);
        return Result.success();
    }

    private Result checkAddEvtParam(MultipartFile[] files) {
        if (files.length == 0) {
            return Result.fail("未上传evt文件");
        }
        for (MultipartFile file : files) {
            String originalFilename = file.getOriginalFilename();
            if (StringUtils.isEmpty(originalFilename)) {
                log.info("存在文件名缺失的evt文件,请找到后重新上传");
                return Result.fail("存在文件名缺失的evt文件,请找到后重新上传");
            }
            int lastIndex = originalFilename.lastIndexOf(".");
            if (lastIndex == -1 || lastIndex >= originalFilename.length() - 1) {
                log.info("evt文件格式错误，错误的文件名:【{}】",originalFilename);
                return Result.fail("evt文件格式错误，错误的文件名:【" + originalFilename + "】");
            }
            String suffix = originalFilename.substring(lastIndex + 1);
            if (!"evt".equals(suffix)) {
                log.info("evt文件格式错误，错误的文件名:【{}】",originalFilename);
                return Result.fail("evt文件格式错误，错误的文件名:【" + originalFilename + "】");
            }
        }
        return null;
    }

}
