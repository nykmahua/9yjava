package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.evaluate.entity.dto.IndicatorSystemNodeFullDto;
import com.vire.code.evaluate.entity.dto.OperatorInfoDto;
import com.vire.code.evaluate.entity.dto.SystemNodePropertiesDto;
import com.vire.code.evaluate.entity.form.IndicatorSystemNodeSaveForm;
import com.vire.code.evaluate.entity.form.IndicatorSystemNodeUpdateRequest;
import com.vire.code.evaluate.entity.model.EvaluationDataInfo;
import com.vire.code.evaluate.entity.model.EvaluationFileData;
import com.vire.code.evaluate.entity.model.IndicatorInfo;
import com.vire.code.evaluate.entity.model.IndicatorSystemNode;
import com.vire.code.evaluate.entity.vo.DataItemInfoVo;
import com.vire.code.evaluate.entity.vo.IndicatorSystemNodeVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 指标体系节点 服务类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
public interface IIndicatorSystemNodeService extends IService<IndicatorSystemNode> {

    /**
     * 根据指标体系ID获取指标体系所有树节点
     *
     * @param id     指标体系id
     * @param levels 需要指标等级
     * @return 指标体系所有树节点
     */
    List<IndicatorSystemNodeVo> nodeVosBySystemId(Integer id, List<Integer> levels);

    /**
     * 根据指标体系ID获取指标体系所有树节点
     *
     * @param id 指标体系id
     * @return 指标体系所有树节点
     */
    List<IndicatorSystemNodeFullDto> nodeDtosBySystemId(Integer id);

    List<IndicatorSystemNode> getIndicatorSystemNodes(Integer systemId);

    /**
     * 根据指标体系ID获取指标体系所有树节点
     *
     * @param id 指标体系id
     * @return 指标体系所有树节点
     */
    List<IndicatorSystemNode> nodesBySystemId(Integer id);

    /**
     * 根据指标体系节点ID删除所有子节点
     *
     * @param id 节点id
     * @return 是否成功
     */
    boolean removeNodesByNodeId(Integer id);

    void removeNodesBySystemId(Integer systemId);

    /**
     * 拖动新增体系节点
     *
     * @param form 新增节点信息
     */
    IndicatorSystemNode saveTreeNode(IndicatorSystemNodeSaveForm form);

    /**
     * 三级节点配置数据属性
     *
     * @param nodeId         节点id
     * @param dataProperties 属性
     * @return 是否成功
     */
    boolean setNodePropertiesByMap(Integer nodeId, SystemNodePropertiesDto dataProperties);


    void setNodePropertiesByMap(Map<Integer, SystemNodePropertiesDto> dataPropertiesMap);

    /**
     * 获取节点是几级指标
     *
     * @return 指标层级
     */
    int getNodeIndicatorLevel(Integer nodeId);

    /**
     * 获取节点是几级指标
     *
     * @return 指标层级
     */
    Map<Integer, Integer> getNodeIndicatorLevelMap(List<Integer> nodeIds);


    /**
     * 获取节点自定义算子
     */
    Map<Integer, OperatorInfoDto> getNodeIndicatorOperators(List<Integer> nodeIds);

    /**
     * 获取节点自定义算子
     */
    OperatorInfoDto getNodeIndicatorOperator(Integer nodeId);

    /**
     * 获取节点算子数据项信息
     *
     * @param nodeId 节点
     */
    List<DataItemInfoVo> getOperatorDataItems(Integer nodeId);


    /**
     * 获取节点关联的数据信息
     *
     * @param nodeId 节点
     */
    List<EvaluationDataInfo> getNodeRelatedDataInfos(Integer nodeId, Integer configId);

    List<EvaluationFileData> getNodeRelatedFileDataInfos(Integer datasetId);

    /**
     * 从excel文件中解析指标体系节点
     *
     * @param systemId 指标体系id
     * @param file     excel文件
     */
    void parseExcel(Integer systemId, MultipartFile file) throws Exception;

    /**
     * 通过节点id获取指标信息
     *
     * @param nodeIds 节点id
     * @return 指标信息
     */
    List<IndicatorInfo> getIndicatorInfoByNodeIds(List<Integer> nodeIds);

    /**
     * 通过指标id获取节点
     *
     * @param indicatorId 指标id
     * @return 节点
     */
    List<IndicatorSystemNode> getNodesByIndicatorId(Integer indicatorId);

    String etDataItemNameById(Integer operatorId);

    List<DataItemInfoVo> getSystemDataItems(Integer systemId);

    /**
     * 修改目标值
     * @param request 修改参数
     */
    void updateAimValue(IndicatorSystemNodeUpdateRequest request);
}
