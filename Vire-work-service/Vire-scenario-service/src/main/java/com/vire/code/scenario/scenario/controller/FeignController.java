package com.vire.code.scenario.scenario.controller;

import cn.hutool.core.bean.BeanUtil;
import com.vire.code.base.entity.form.ProjectDesignPlaybackForm;
import com.vire.code.base.entity.vo.ExperimentDesignVo;
import com.vire.code.base.entity.vo.ProjectDesignPlaybackVO;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.model.ExperimentDesign;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.scenario.scenario.service.provider.ExperimentDesignProvider;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@RestController
@Api(tags = "内部服务调用接口", value = "内部服务调用接口")
@RequestMapping("/inner-feign")
public class FeignController {

    @Resource
    private IReplayRecordService replayRecordService;

    @Resource
    private ExperimentDesignProvider designProvider;

    @GetMapping("/get-project-design-playback")
    public Result<ProjectDesignPlaybackVO> get(ProjectDesignPlaybackForm projectDesignPlaybackForm) {
        ProjectDesignPlaybackVO projectDesignPlaybackVO = new ProjectDesignPlaybackVO();

        // 查询回放
        if (CollUtils.isNotEmpty(projectDesignPlaybackForm.getBatchIdList())) {
            Map<String, Integer> countedReplayFile = replayRecordService.countReplayFile(projectDesignPlaybackForm.getBatchIdList());
            projectDesignPlaybackVO.setReplayFileMap(countedReplayFile);
        }
        // 试验方案
        if (CollUtils.isNotEmpty(projectDesignPlaybackForm.getDesignIdList())) {
            List<ExperimentDesign> designs = designProvider.listByIds(projectDesignPlaybackForm.getDesignIdList());
            List<ExperimentDesignVo> experimentDesignVos = BeanUtil.copyToList(designs, ExperimentDesignVo.class);
            Map<Long, ExperimentDesignVo> experimentDesignVoMap = CollUtils.listToMap(experimentDesignVos, ExperimentDesignVo::getId, Function.identity());
            projectDesignPlaybackVO.setExperimentDesignMap(experimentDesignVoMap);
        }
        return Result.success(projectDesignPlaybackVO);
    }
}
