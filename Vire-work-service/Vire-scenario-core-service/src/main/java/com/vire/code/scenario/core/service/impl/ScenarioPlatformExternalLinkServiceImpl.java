package com.vire.code.scenario.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkSearchRequest;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkSaveRequest;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkEditRequest;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkDeleteRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformExternalLink;
import com.vire.code.scenario.core.entity.vo.scenario.external.ScenarioPlatformExternalLinkVO;
import com.vire.code.scenario.core.entity.vo.scenario.external.ScenarioPlatformExternalLinkInfoVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioPlatformExternalLinkMapper;
import com.vire.code.scenario.core.service.IScenarioPlatformExternalLinkService;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.base.utils.PageConvertUtil;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 想定平台外部链接服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 12:19:04
 */
@Service
public class ScenarioPlatformExternalLinkServiceImpl extends ServiceImpl<ScenarioPlatformExternalLinkMapper, ScenarioPlatformExternalLink> implements IScenarioPlatformExternalLinkService {

    @Resource
    private ScenarioCache scenarioCache;


    @Override
    public List<ScenarioPlatformExternalLinkVO> list(ScenarioPlatformExternalLinkSearchRequest searchRequest) {
        LambdaQueryWrapper<ScenarioPlatformExternalLink> queryWrapper = Wrappers.<ScenarioPlatformExternalLink>lambdaQuery();
        List<ScenarioPlatformExternalLink> scenarioPlatformExternalLinkList = list(queryWrapper);
        return BeanUtil.copyToList(scenarioPlatformExternalLinkList,ScenarioPlatformExternalLinkVO.class);
    }

    @Override
    public ScenarioPlatformExternalLinkInfoVO getInfo(Long platformId) {

        return BeanUtil.toBean(scenarioPlatformExternalLink,ScenarioPlatformExternalLinkInfoVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ScenarioPlatformExternalLinkSaveRequest request) {
        delete(request.getScenarioId(),request.getPlatformId());

        Long versionId = scenarioCache.getCurrentVersionId(request.getScenarioId());
        List<ScenarioPlatformExternalLink> scenarioPlatformExternalLinkList = BeanUtil.copyToList(request.getExternalLinkSaveInfoList(),ScenarioPlatformExternalLink.class);
        scenarioPlatformExternalLinkList.forEach(item -> {
            item.setScenarioId(request.getScenarioId());
            item.setVersionId(versionId);
            item.setPlatformId(request.getPlatformId());
        });
        saveBatch(scenarioPlatformExternalLinkList);
    }

    private ScenarioPlatformExternalLink validateExist(Long id) {
        ScenarioPlatformExternalLink scenarioPlatformExternalLink = getById(id);
        if (ObjectUtil.isNull(scenarioPlatformExternalLink)) {
            throw new ServiceException("想定平台外部链接不存在");
        }
        return scenarioPlatformExternalLink;
    }

    @Override
    public void delete(Long scenarioId,Long platformId) {
        LambdaQueryWrapper<ScenarioPlatformExternalLink> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformId);
        remove(queryWrapper);
    }

    @Override
    public void deleteBatch(ScenarioPlatformExternalLinkDeleteRequest request) {
        List<Long> idList = request.getIdList();
        removeByIds(idList);
    }

    private LambdaQueryWrapper<ScenarioPlatformExternalLink> buildLambdaQueryWrapper(Long scenarioId,Long platformId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioPlatformExternalLink.class)
                .eq(ScenarioPlatformExternalLink::getScenarioId,scenarioId)
                .eq(ScenarioPlatformExternalLink::getPlatformId,scenarioId)
                .eq(ScenarioPlatformExternalLink::getVersionId,versionId);
    }

}
