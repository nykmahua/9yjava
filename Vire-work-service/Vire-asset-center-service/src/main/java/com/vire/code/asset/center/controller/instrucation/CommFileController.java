package com.vire.code.asset.center.controller.instrucation;

import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.entity.vo.Result;
import com.vire.code.asset.center.constants.InstructionConstants;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@Api(tags = "使用说明文件服务", value = "使用说明文件服务")
@RequestMapping("/instruction-file")
public class CommFileController {

    @Resource
    private MinioFeignClient minioFeignClient;

    @GetMapping("/{fileName}")
    @ApiOperation(value = "获取文件临时访问地址")
    public Result<String> getFileTempUrl(@PathVariable String fileName) {
        return minioFeignClient.getFileTempUrl(fileName, InstructionConstants.MINIO_BUCKET);
    }
}
