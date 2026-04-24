package com.vire.code.asset.center.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.asset.center.entity.form.environment.data.EnvironmentCnDataSearchRequest;
import com.vire.code.asset.center.entity.form.environment.data.EnvironmentCnDataSaveRequest;
import com.vire.code.asset.center.entity.form.environment.data.EnvironmentCnDataEditRequest;
import com.vire.code.asset.center.entity.form.environment.data.EnvironmentCnDataDeleteRequest;
import com.vire.code.asset.center.entity.model.EnvironmentCnData;
import com.vire.code.asset.center.entity.vo.environment.data.EnvironmentCnDataVO;
import com.vire.code.asset.center.entity.vo.environment.data.EnvironmentCnDataInfoVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * <p>
 * 环境数据服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-04-22 13:48:47
 */
public interface IEnvironmentCnDataService extends IService<EnvironmentCnData> {

    Page<EnvironmentCnDataVO> selectPage(Page<EnvironmentCnData> page,EnvironmentCnDataSearchRequest searchRequest);

    List<EnvironmentCnDataVO> list(EnvironmentCnDataSearchRequest searchRequest);

    EnvironmentCnDataInfoVO getInfo(Long id);

    Long create(EnvironmentCnDataSaveRequest request);

    void update(EnvironmentCnDataEditRequest request);

    void delete(Long id);

    void deleteBatch(EnvironmentCnDataDeleteRequest request);
}