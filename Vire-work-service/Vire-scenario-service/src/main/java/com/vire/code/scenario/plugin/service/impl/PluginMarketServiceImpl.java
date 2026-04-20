package com.vire.code.scenario.plugin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.vire.code.base.automigration.SchemaHistoryManager;
import com.vire.code.base.automigration.constant.SchemaType;
import com.vire.code.base.automigration.entity.SchemaHistory;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.constants.ErrorConstants;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.FeignUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.plugin.entity.form.market.*;
import com.vire.code.scenario.plugin.entity.model.PluginMarket;
import com.vire.code.scenario.plugin.entity.vo.market.PluginMarketTreeVO;
import com.vire.code.scenario.plugin.entity.vo.market.PluginMarketVO;
import com.vire.code.scenario.plugin.enums.PluginMarketTypeEnum;
import com.vire.code.scenario.plugin.mapper.PluginMarketMapper;
import com.vire.code.scenario.plugin.service.IPluginMarketService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.vire.code.scenario.plugin.init.InitPlugins.PLUGIN_SCRIPT;


/**
 * <p>
 * 插件市场表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-14 10:23:39
 */
@Service
public class PluginMarketServiceImpl extends ServiceImpl<PluginMarketMapper, PluginMarket> implements IPluginMarketService {

    @Resource
    private MinioFeignClient minioFeignClient;

    @Resource
    private SchemaHistoryManager schemaHistoryManager;

    @Override
    public List<PluginMarketVO> list(PluginMarketSearchForm pluginMarketSearchForm) {
        List<PluginMarket> pluginMarkets = selectListByEnableAndPluginTypeAndIsVisible(CommonConstants.TRUE.toString(),pluginMarketSearchForm.getPluginType(),pluginMarketSearchForm.getIsVisible(),pluginMarketSearchForm.getPluginName());
        return buildPluginMarketVO(pluginMarkets);
    }

    @Override
    public List<PluginMarketTreeVO> selectTreeList(PluginMarketSearchForm pluginMarketSearchForm) {
        List<PluginMarket> pluginMarkets = selectListByEnableAndPluginTypeAndIsVisible(null,null,null,pluginMarketSearchForm.getPluginName());
        Map<String, List<PluginMarket>> pluginMarketMap = CollUtils.groupBy(pluginMarkets, PluginMarket::getPluginType);
        return buildPluginMarketTreeVO(pluginMarketMap);
    }

    @Override
    public void update(PluginMarketEditForm pluginMarketEditForm) {
        PluginMarket pluginMarket = validateExist(pluginMarketEditForm.getId());

        if (StrUtil.isNotBlank(pluginMarketEditForm.getDescription())) {
            pluginMarket.setDescription(pluginMarketEditForm.getDescription());
        }

        if (StrUtil.isNotBlank(pluginMarketEditForm.getEnable())) {
            pluginMarket.setEnable(pluginMarketEditForm.getEnable());
        }

        updateById(pluginMarket);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateVisible(PluginMarketEditVisibleForm pluginMarketEditForm) {
        List<PluginMarketEditVisibleForm.PluginMarketForm> pluginMarketList = pluginMarketEditForm.getPluginMarketList();
        List<PluginMarket> pluginMarkets = BeanUtil.copyToList(pluginMarketList, PluginMarket.class);
        int sort = 1;
        for (PluginMarket pluginMarket : pluginMarkets) {
            pluginMarket.setSort(sort++);
        }
        updateBatchById(pluginMarkets);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(PluginMarketAddForm pluginMarketAddForm) {
        // 未初始化前,该接口不做处理
        List<SchemaHistory> taskHistory = schemaHistoryManager.getAllSuccessByType(SchemaType.TASK);
        boolean match = taskHistory.stream().anyMatch(e -> Objects.equals(e.getScript(), PLUGIN_SCRIPT));
        if (!match) {
            return;
        }

        List<PluginMarketAddForm.PluginMarketAddInfoForm> pluginMarketAddInfoFormList = pluginMarketAddForm.getPluginMarketAddInfoFormList();

        // 取名称
        List<String> nameList = CollUtils.mapToList(pluginMarketAddInfoFormList, PluginMarketAddForm.PluginMarketAddInfoForm::getName);

        // 查询数据库
        LambdaQueryWrapper<PluginMarket> queryWrapper = buildLambdaQueryWrapper(null, null, null,null);
        List<PluginMarket> list = list(queryWrapper);

        // 为空全部插入
        if (CollUtils.isEmpty(list)) {
            convertAndSave(pluginMarketAddInfoFormList);
            return;
        }

        // 取数据库已存在名称
        List<String> existNameList = CollUtils.mapToList(list, PluginMarket::getName);
        // 计算差集(需新增数据)
        Collection<String> saveSubtract = CollUtils.subtract(nameList, existNameList);
        // 计算差集(需删除数据)
        Collection<String> deleteSubtract = CollUtils.subtract(existNameList, nameList);
        // 过滤出需插入数据
        List<PluginMarketAddForm.PluginMarketAddInfoForm> pluginMarketAddInfoForms = CollUtils.filterToList(pluginMarketAddInfoFormList, item -> saveSubtract.contains(item.getName()));
        convertAndSave(pluginMarketAddInfoForms);
        // 过滤出需删除数据
        List<Long> deleteIdList = list.stream().filter(item -> deleteSubtract.contains(item.getName())).map(PluginMarket::getId).collect(Collectors.toList());
        removeByIds(deleteIdList);
    }

    @Override
    public String upload(MultipartFile file) {
        MinioFileCommonVo minioFileCommonVo = FeignUtils.invokeAndGetData(() -> minioFeignClient.addFile("plugin-market", file), ErrorConstants.MINO_FEIGN_ERROR_MESSAGE);
        return minioFileCommonVo.getMinioPath();
    }

    @Override
    public void getImage(String fileName, HttpServletResponse response) {
        response.setContentType("image/png");
        try( InputStream inputStream = minioFeignClient.getImageInputStream(fileName, "plugin-market");) {
            byte[] buffer = new byte[4096];
            int len;
            while((len = inputStream.read(buffer)) != -1) {
                response.getOutputStream().write(buffer,0,len);
            }
        } catch (Exception e) {
            throw new ServiceException("文件不存在");
        }
    }

    @Override
    public void delete(PluginMarketDeleteRequest pluginMarketDeleteRequest) {
        removeById(pluginMarketDeleteRequest.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void convertAndSave(List<PluginMarketAddForm.PluginMarketAddInfoForm> pluginMarketAddInfoFormList) {
        List<PluginMarket> pluginMarkets = BeanUtil.copyToList(pluginMarketAddInfoFormList, PluginMarket.class);
        pluginMarkets.forEach(item -> {
            item.setEnable(CommonConstants.TRUE.toString());
            item.setIsVisible(CommonConstants.TRUE.toString());
            item.setReleaseTime(LocalDateTime.now());
        });
        saveBatch(pluginMarkets);
    }

    private List<PluginMarketVO> buildPluginMarketVO(List<PluginMarket> pluginMarkets) {
        List<PluginMarketVO> result = new ArrayList<>();
        PluginMarketVO pluginMarketVO;
        for (PluginMarket pluginMarket : pluginMarkets) {
            pluginMarketVO = BeanUtil.toBean(pluginMarket, PluginMarketVO.class);
            pluginMarketVO.setLabel(pluginMarket.getName());
            pluginMarketVO.setValue(pluginMarket.getSign());
            pluginMarketVO.setIsVisible(pluginMarket.getIsVisible());
            pluginMarketVO.setIsVisibleUnInstall(PluginMarketTypeEnum.isVisibleUnInstall(pluginMarket.getPluginType()));
            result.add(pluginMarketVO);
        }
        return result;
    }

    private List<PluginMarketTreeVO> buildPluginMarketTreeVO(Map<String, List<PluginMarket>> pluginMarketMap) {
        List<PluginMarketTreeVO> result = new ArrayList<>();
        PluginMarketTreeVO pluginMarketTreeVO;
        for (Map.Entry<String, List<PluginMarket>> entry : pluginMarketMap.entrySet()) {
            String key = entry.getKey();
            List<PluginMarket> value = entry.getValue();

            pluginMarketTreeVO = new PluginMarketTreeVO();
            String description = PluginMarketTypeEnum.getDescriptionByPluginType(key);
            pluginMarketTreeVO.setName(description);

            List<PluginMarketVO> pluginMarketVOList = buildPluginMarketVO(value);
            pluginMarketTreeVO.setPluginMarketList(pluginMarketVOList);
            result.add(pluginMarketTreeVO);
        }
        return result;
    }

    private List<PluginMarket> selectListByEnableAndPluginTypeAndIsVisible(String enable,String pluginType,String isVisible,String pluginName) {
        LambdaQueryWrapper<PluginMarket> queryWrapper = buildLambdaQueryWrapper(enable,pluginType,isVisible,pluginName);
        queryWrapper.orderByAsc(PluginMarket::getSort);
        return list(queryWrapper);
    }

    private LambdaQueryWrapper<PluginMarket> buildLambdaQueryWrapper(String enable,String pluginType,String isVisible,String pluginName) {
        return Wrappers.lambdaQuery(PluginMarket.class)
                .eq(StrUtil.isNotBlank(enable),PluginMarket::getEnable,enable)
                .eq(StrUtil.isNotBlank(pluginType),PluginMarket::getPluginType,pluginType)
                .eq(StrUtil.isNotBlank(isVisible),PluginMarket::getIsVisible,isVisible)
                .like(StrUtil.isNotBlank(pluginName),PluginMarket::getName,pluginName);
    }

    private PluginMarket validateExist(Long id) {
        PluginMarket pluginMarket = getById(id);
        if (ObjectUtil.isNull(pluginMarket)) {
            throw new ServiceException("插件不存在");
        }
        return pluginMarket;
    }
}
