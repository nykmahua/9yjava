package com.vire.code.scenario.elevation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.scenario.elevation.entity.model.ElevationFile;
import com.vire.code.scenario.elevation.entity.vo.ElevationFileVO;
import org.apache.ibatis.annotations.Param;

public interface ElevationFileMapper extends BaseMapper<ElevationFile> {

    Page<ElevationFileVO> selectElevationPage(Page<ElevationFileVO> page,
                                              @Param("keyword") String keyword);
}
