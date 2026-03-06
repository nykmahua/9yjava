package com.vire.code.scenario.module.controller;

import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.ValidationUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.scenario.module.entity.form.ResourceAddForm;
import com.vire.code.scenario.module.entity.form.ResourceSearchForm;
import com.vire.code.scenario.module.entity.form.ResourceUpdateForm;
import com.vire.code.scenario.module.entity.form.literature.LiteratureUpdateRequest;
import com.vire.code.scenario.module.entity.model.Resource;
import com.vire.code.scenario.module.entity.vo.Model3DCategoryNodeVo;
import com.vire.code.scenario.module.entity.vo.Model3DVo;
import com.vire.code.scenario.module.entity.vo.ResourceBatchAddResultDto;
import com.vire.code.scenario.module.entity.vo.ResourceVo;
import com.vire.code.scenario.module.service.IResourceService;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import com.vire.code.utils.StringUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 19:15
 */
@RestController
@RequestMapping("/resource")
@Api(tags = "资源库", value = "资源库")
public class ResourceController {

    @Autowired
    private IResourceService resourceService;

    @ApiOperation(value = "添加资源")
    @PostMapping("/add")
    public Result<List<ResourceBatchAddResultDto.ResourceAddResultInfoVo>> addResource(ResourceAddForm addForm) {
        ValidationUtil.check(addForm);
        addForm.preCheck();
        ResourceBatchAddResultDto resultDto = resourceService.addResource(addForm, LoginUtil.currentUserId());
        String duplicateMessage = resultDto.getDuplicateMessage();
        Result<List<ResourceBatchAddResultDto.ResourceAddResultInfoVo>> result;
        if (StringUtils.isNotBlank(duplicateMessage)) {
            result = new Result<>(SystemErrorType.SYSTEM_ERROR.getCode(), duplicateMessage, resultDto.getAddList());
        } else {
            result = Result.success(resultDto.getAddList());
        }
        return result;
    }

    @ApiOperation(value = "添加单个资源")
    @PostMapping("/addSingle")
    public Result<?> addSingleResource(ResourceAddForm addForm) {
        ValidationUtil.check(addForm);
        addForm.preCheck();
        Resource resource = resourceService.addSingleResource(addForm, LoginUtil.currentUserId());
        return Result.success(resource);
    }

    @ApiOperation(value = "更新缩略图")
    @PostMapping("/updateThumbnail")
    public Result<?> updateThumbnail(@RequestParam(value = "id") Long id,
                                     @RequestParam(value = "file") MultipartFile thumbnailFile) {
        String fileId = resourceService.updateThumbnail(id, thumbnailFile);
        return Result.success(fileId);
    }

    @ApiOperation(value = "更新[三维模型的缩放比例和朝向]")
    @PostMapping("/updateThreeDimensionInfo")
    public Result<?> updateThreeDimensionInfo(@RequestBody @Validated ResourceUpdateForm form) {
        resourceService.updateThreeDimensionInfo(form);
        return Result.success("更新三维模型成功");
    }

    @ApiOperation(value = "资源列表")
    @PostMapping("/search")
    public Result<ResultPage<ResourceVo>> search(@RequestParam(value = "randomId", required = false) String randomId, @RequestBody @Validated ResourceSearchForm searchForm) {
        if (StringUtils.isNotBlank(searchForm.getRandomId()) || StringUtils.isNotBlank(randomId)) {
            if (StringUtils.isNotBlank(randomId)) {
                searchForm.setRandomId(randomId);
            }
        }
        ResultPage<ResourceVo> result = resourceService.search(searchForm);
        return Result.success(result);
    }

    @ApiOperation(value = "三维模型树")
    @PostMapping("/tree")
    public Result<List<Model3DCategoryNodeVo>> tree() {
        List<Model3DCategoryNodeVo> result = resourceService.modelTree();
        return Result.success(result);
    }

    @ApiOperation(value = "删除资源")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam("id") Long id) {
        resourceService.delete(id);
        return Result.success("删除成功");
    }

    @ApiOperation(value = "批量删除资源")
    @PostMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestBody List<Long> ids) {
        resourceService.deleteBatch(ids);
        return Result.success("删除成功");
    }

    @ApiOperation(value = "清除资源")
    @DeleteMapping(value = "/clear")
    public Result<?> clear(@RequestParam("type") Integer type) {
        resourceService.clear(type);
        return Result.success("删除成功");
    }

//    @HasLicense(prohibition = {ProductLimitEnum.DASIM_ATSS})
    @ApiOperation(value = "获取三维模型/图片")
    @GetMapping(value = "/download")
    @NoLogin
    public void download(@RequestParam("id") Long id, HttpServletResponse response) {
        resourceService.download(id, response);
    }

//    @HasLicense(prohibition = {ProductLimitEnum.ATSS_DEV, ProductLimitEnum.ATSS_USER})
    @ApiOperation(value = "获取文献")
    @GetMapping(value = "/getLiterature")
    public void getLiterature(@RequestParam("id") Long id, HttpServletResponse response) {
        resourceService.getLiterature(id, response);
    }


}
