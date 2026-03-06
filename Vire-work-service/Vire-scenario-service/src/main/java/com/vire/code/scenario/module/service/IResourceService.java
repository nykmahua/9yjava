package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.scenario.module.entity.form.ResourceAddForm;
import com.vire.code.scenario.module.entity.form.ResourceSearchForm;
import com.vire.code.scenario.module.entity.form.ResourceUpdateForm;
import com.vire.code.scenario.module.entity.form.literature.LiteratureUpdateRequest;
import com.vire.code.scenario.module.entity.model.Resource;
import com.vire.code.scenario.module.entity.vo.Model3DCategoryNodeVo;
import com.vire.code.scenario.module.entity.vo.ResourceBatchAddResultDto;
import com.vire.code.scenario.module.entity.vo.ResourceVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 18:59
 */
public interface IResourceService extends IService<Resource> {

    /**
     * 添加资源
     *
     * @param addForm
     */
    ResourceBatchAddResultDto addResource(ResourceAddForm addForm, Long userId);

    Resource addSingleResource(ResourceAddForm addForm, Long userId);

    /**
     * @param id
     * @param base64Pic 缩略图
     */
    String updateThumbnail(Long id, MultipartFile base64Pic);

    /**
     * 更新三维模型的缩放比例和偏转角度
     *
     * @param form
     */
    void updateThreeDimensionInfo(ResourceUpdateForm form);

    ResultPage<ResourceVo> search(ResourceSearchForm searchForm);

    List<Model3DCategoryNodeVo> modelTree();

    /**
     * 资源ID
     *
     * @param id
     */
    void delete(Long id);

    /**
     * 物理删除
     *
     * @param id
     */
    void clearPhysically(Long id);

    /**
     * 恢复
     *
     * @param id
     */
    void recover(Long id);

    void deleteBatch(List<Long> ids);

    void deleteBatchCacheResources(List<Long> ids);

    void clear(Integer type);

    void download(Long id, HttpServletResponse response);

    void getLiterature(Long id, HttpServletResponse response);

    /**
     *  查询资源数据
     * @param resourceIdList 资源 ID 集合
     * @return 资源 Map
     */
    Map<Long, String> selectMapByIdList(List<Long> resourceIdList);

    /**
     * 编辑文献
     * @param request 编辑数据
     */
    void updateLiterature(LiteratureUpdateRequest request);
}
