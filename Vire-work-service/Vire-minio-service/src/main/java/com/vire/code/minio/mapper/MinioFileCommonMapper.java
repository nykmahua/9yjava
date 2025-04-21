package com.vire.code.minio.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.minio.entity.model.MinioFileCommon;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author vire
 * @create 2021-06-30 16:49:56
 * @describe 文件管理mapper类
 */
@Mapper
public interface MinioFileCommonMapper extends BaseMapper<MinioFileCommon> {

}
