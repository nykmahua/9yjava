package com.vire.code.behavior.service.v2;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.behavior.entity.form.v2.behavior.file.BehaviorScriptFileEditRequest;
import com.vire.code.behavior.entity.form.v2.behavior.file.BehaviorScriptFileSaveRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorScriptFile;
import com.vire.code.behavior.entity.vo.v2.behavior.file.BehaviorScriptFileInfoVO;
import com.vire.code.behavior.entity.vo.v2.script.BehaviorNodeVO;
import com.vire.code.behavior.utils.AnalysisBehaviorFileUtil;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 行为树脚本文件表(未被引用的脚本)服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-12 10:24:53
 */
public interface IBehaviorScriptFileService extends IService<BehaviorScriptFile> {


    /**
     * 新增行为脚本文件
     * @param request 新增数据
     * @return ID
     */
    Long create(BehaviorScriptFileSaveRequest request);

    /**
     * 修改行为脚本文件
     * @param request 修改数据
     */
    void update(BehaviorScriptFileEditRequest request);

    /**
     * 删除行为脚本文件
     * @param id ID
     */
    void delete(Long id);

    /**
     * 修改行为脚本文件数据
     * @param behaviorScriptFile 行为脚本文件数据
     * @param behaviorScript  脚本数据
     */
    void update(BehaviorScriptFile behaviorScriptFile, AnalysisBehaviorFileUtil.BehaviorScript behaviorScript);

    /**
     * 根据行为 ID 查询所有文件数据(不包括目录)
     * @param behaviorId 行为 ID
     * @return 文件数据 Map
     */
    Map<String, BehaviorScriptFileInfoVO> selectMapFileByBehaviorId(Long behaviorId);

    /**
     * 行为 ID
     * @param behaviorId 行为 ID
     * @return 行为节点
     */
    List<BehaviorNodeVO> buildBehaviorNodeVO(Long behaviorId);

    void create(String fullPath,Long behaviorId, Long businessId,String businessType,String script);

    /**
     * 根据行为 ID 查询行为文件数据
     * @param behaviorId 行为 ID
     * @return 行为数据
     */
    List<BehaviorScriptFile> selectListByBehaviorId(Long behaviorId);


    List<BehaviorScriptFile> selectListByBehaviorIdAndBusinessType(Long behaviorId,String businessType);

    /**
     * 获取根节点 ID
     * @param behaviorId 行为 ID
     * @param businessId 业务 ID
     * @param businessType 业务类型
     * @return ID
     */
    Long getRootNodeId(Long behaviorId,Long businessId, String businessType);

    void deleteByBehaviorIdAndBusinessType(Long behaviorId);

    /**
     * 获取 setup 文件
     * @param behaviorId 行为 ID
     * @return setup 文件
     */
    BehaviorScriptFile getSetupBehaviorScriptFile(Long behaviorId);

    /**
     * 根据全路径查询指定节点数据
     * @param includePath 路径
     * @param behaviorId 行为 ID
     * @return 节点数据
     */
    BehaviorScriptFile getByFullPathAndBehaviorId(String includePath, Long behaviorId);

    /**
     * 校验是否存在
     * @param behaviorId 行为 ID
     * @param businessId 业务 ID
     * @param businessType 业务类型
     * @return 存在
     */
    boolean validateExist(Long behaviorId, Long businessId, String businessType);

    /**
     * 校验并创建文件目录
     * @param parentNodeType 父级节点类型
     * @param nodeName 节点名称
     * @param nodeLinkId 节点 ID
     * @param behaviorId 行为 ID
     */
    void validateAndCreate(Integer parentNodeType, String nodeName, Long nodeLinkId, Long behaviorId,String scriptFileId);

    /**
     * 查询文件数据
     * @param businessIdList 业务 ID
     * @param businessType 业务类型
     * @param behaviorId 行为 ID
     * @return 文件数据
     */
    Map<Long, BehaviorScriptFile> selectMapByBusinessIdAndBusinessType(List<Long> businessIdList, String businessType,Long behaviorId);

    /**
     * 删除未使用到的文件 ID
     * @param useScriptFileId 使用文件 ID
     * @param behaviorId 行为 ID
     * @param businessType 业务类型
     */
    void removeNotUseScriptFile(List<Long> useScriptFileId,Long behaviorId,String businessType);
}
