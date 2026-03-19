package com.vire.code.behavior.service.v2;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibraryDeleteRequest;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibraryEditRequest;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibraryImportRequest;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibrarySaveRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorLibrary;
import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorLibraryInfoVO;
import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorLibraryVO;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 行为库服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
public interface IBehaviorLibraryService extends IService<BehaviorLibrary> {

    BehaviorLibraryInfoVO getInfo(Long id);

    Long create(BehaviorLibrarySaveRequest request);

    void update(BehaviorLibraryEditRequest request);

    void delete(Long id);

    List<BehaviorLibrary> selectListByKeyword(String keyword);

    /**
     * 查询行为库数据
     * @param keyword 查询条件
     * @return 行为库数据
     */
    Map<Long,List<BehaviorLibraryVO>> selectMapByKeyword(String keyword);

    /**
     * 校验行为库是否存在
     * @param behaviorId 行为 ID
     * @return 行为库
     */
    BehaviorLibrary validateExist(Long behaviorId);

    /**
     * 导入行为库
     * @param importRequest 导入数据
     */
    void importBehavior(BehaviorLibraryImportRequest importRequest) throws Exception;
}
