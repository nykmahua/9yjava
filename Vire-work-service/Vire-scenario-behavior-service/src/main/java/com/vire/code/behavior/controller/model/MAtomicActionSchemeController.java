package com.vire.code.behavior.controller.model;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.behavior.config.MinioConfig;
import com.vire.code.behavior.entity.model.BehaviorCategory;
import com.vire.code.behavior.entity.model.model.MAtomicActionSchemeDo;
import com.vire.code.behavior.entity.resp.KVPair;
import com.vire.code.behavior.entity.vo.MAtomicActionSchemeVo;
import com.vire.code.behavior.service.BehaviorCategoryService;
import com.vire.code.behavior.utils.FileUtils;
import com.vire.code.behavior.utils.LocalCacheUtil;
import com.vire.code.behavior.utils.MinioUtils;
import com.vire.code.behavior.utils.NativeDllLoadUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.behavior.service.master.MAtomicActionSchemeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.entity.ContentType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * 原子行为树方案表
 *
 * @author vire
 * @email vire
 * @date 2024-12-05 16:43:42
 */
@RestController
@Api(tags = "原子行为树方案表", value = "原子行为树方案表")
@RequestMapping("matomicactionscheme")
public class MAtomicActionSchemeController {
    @Autowired
    private MAtomicActionSchemeService mAtomicActionSchemeService;

    @Autowired
    private BehaviorCategoryService behaviorCategoryService;
    @Autowired
    private MinioConfig minioConfig;
    @Autowired
    private MinioUtils minioUtils;
    @Autowired
    private NativeDllLoadUtil dllLoadUtil;

    /**
     * 信息
     */
    @GetMapping("/info/{id}")
    @ApiOperation(value = "基础功能-根据id查询详细信息", notes = "根据id查询详细信息")
    @ApiResponses(@ApiResponse(code = 200, message = "处理成功", response = Result.class))
    public Result<MAtomicActionSchemeVo> info(@PathVariable("id") Long id) {
        MAtomicActionSchemeDo mAtomicActionScheme = mAtomicActionSchemeService.getById(id);
        if (Objects.isNull(mAtomicActionScheme)) {
            throw new ServiceException("行为树不存在");
        }
        BehaviorCategory behaviorCategory = behaviorCategoryService.getById(id);
        if (Objects.isNull(behaviorCategory)) {
            throw new ServiceException("行为树不存在");
        }
        MAtomicActionSchemeVo mAtomicActionSchemeVo = BeanUtil.copyProperties(mAtomicActionScheme, MAtomicActionSchemeVo.class);
        mAtomicActionSchemeVo.setName(behaviorCategory.getName());
        mAtomicActionSchemeVo.setDesc(behaviorCategory.getDesc());
        mAtomicActionSchemeVo.setLabel(behaviorCategory.getLabel());
        return Result.success(mAtomicActionSchemeVo);
    }

    @ApiOperation(value = "基础功能-根据id生成副本内容", notes = "根据id生成副本内容")
    @PostMapping("/bak/{id}")
    Result<MAtomicActionSchemeVo> bak(@PathVariable("id") Long id, @RequestBody Map<String, String> a) {
        String actionJson = a.get("actionJson");
        MAtomicActionSchemeDo mAtomicActionScheme = mAtomicActionSchemeService.getById(id);
        if (Objects.isNull(mAtomicActionScheme)) {
            throw new ServiceException("行为树不存在");
        }
        BehaviorCategory behaviorCategory = behaviorCategoryService.getById(id);
        if (Objects.isNull(behaviorCategory)) {
            throw new ServiceException("行为树不存在");
        }
        MAtomicActionSchemeVo mAtomicActionSchemeVo = BeanUtil.copyProperties(mAtomicActionScheme, MAtomicActionSchemeVo.class);
        mAtomicActionSchemeVo.setName(behaviorCategory.getName());
        mAtomicActionSchemeVo.setDesc(behaviorCategory.getDesc());
        mAtomicActionSchemeVo.setLabel(behaviorCategory.getLabel());

        actionJson = StringUtils.isNotBlank(actionJson) ? actionJson : mAtomicActionScheme.getActionJson();
        if (StringUtils.isNotBlank(actionJson)) {
            JSONObject jsonObject = JSONObject.parseObject(actionJson);
            JSONArray nodes = jsonObject.getJSONArray("nodes");
            for (int i = 0; i < nodes.size(); i++) {
                JSONObject nodesObj = nodes.getJSONObject(i);
                String minioUrl = nodesObj.getString("minioUrl");
                if (StringUtils.isNotBlank(minioUrl)) {
                    if (!minioUrl.startsWith(minioConfig.getEndpoint())) {
                        // 拼成完整的路径
                        minioUrl = minioUtils.setModelBucketPath(minioUrl);
                    }
                    nodesObj.put("minioUrl", minioUrl);
                }
            }
            actionJson = JSONObject.toJSONString(jsonObject);

            // 写入文件
            String dir = LocalCacheUtil.obtainRandomActionLocalCachePath();
            String fastSimpleUUID = IdUtil.fastSimpleUUID();
            try {
                String jsonPath = dir + File.separator + fastSimpleUUID + ".json";
                String txtPath = dir + File.separator + fastSimpleUUID + ".txt";
                FileUtil.writeString(actionJson, jsonPath, Charset.defaultCharset());

                if (!FileUtil.exist(txtPath)) FileUtil.touch(txtPath);
                // 接收C++返回值
                // 传入C++
                String resC = dllLoadUtil.generateProcessor(jsonPath, txtPath);
                if (StringUtils.isBlank(resC)) throw new ServiceException("C++生成txt失败");

                File txtFile = new File(txtPath);
                mAtomicActionSchemeVo.setBakContent(FileUtil.readString(txtFile, StandardCharsets.UTF_8));
            } finally {
                // 删除目录
                FileUtil.del(dir);
            }
        } else {
            throw new ServiceException("行为树无内容");
        }
        return Result.success(mAtomicActionSchemeVo);
    }

    /**
     * 保存
     */
    @PostMapping("/save")
    @ApiOperation(value = "基础功能-新增", notes = "新增")
    @ApiResponses(@ApiResponse(code = 200, message = "处理成功", response = Result.class))
    public Result save(@RequestBody MAtomicActionSchemeDo mAtomicActionScheme) {
        if (StringUtils.isBlank(mAtomicActionScheme.getName())) throw new ServiceException("名称不能为空");
        int count = mAtomicActionSchemeService.count(new LambdaQueryWrapper<MAtomicActionSchemeDo>().eq(MAtomicActionSchemeDo::getName, mAtomicActionScheme.getName()));
        if (count > 0) throw new ServiceException("已存在相同名称数据");
        if (StringUtils.isBlank(mAtomicActionScheme.getName())) throw new ServiceException("名称不能为空");
        mAtomicActionSchemeService.save(mAtomicActionScheme);

        return Result.success();
    }

    /**
     * 修改
     */
    @PostMapping("/update")
    @ApiOperation(value = "基础功能-修改", notes = "修改")
    @ApiResponses(@ApiResponse(code = 200, message = "处理成功", response = Result.class))
    public Result update(@RequestBody MAtomicActionSchemeDo mAtomicActionScheme) {
        mAtomicActionSchemeService.updateById(mAtomicActionScheme);

        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete")
    @ApiOperation(value = "基础功能-批量删除", notes = "批量删除")
    @ApiResponses(@ApiResponse(code = 200, message = "处理成功", response = Result.class))
    public Result delete(@RequestBody Long[] ids) {
        mAtomicActionSchemeService.removeInfo(Arrays.asList(ids));

        return Result.success();
    }

}
