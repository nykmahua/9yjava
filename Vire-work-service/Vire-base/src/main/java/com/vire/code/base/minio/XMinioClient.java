/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.base.minio;

import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import io.minio.GetObjectResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;

public interface XMinioClient {

    GetObjectResponse get(Long fileId);

    GetObjectResponse get(String bucket, String object);

    void getArchive(OutputStream output, Long... fileIds);

    void download(Long fileId, File dest);

    MinioFileCommonVo upload(String bucket, MultipartFile file);

    MinioFileCommonVo getFileInfo(Long fileId);

    Map<Long, MinioFileCommonVo> getMultiFileInfoAsMap(List<Long> fileIds);

    MinioFileCommonVo upload(String bucket, File file);

    MinioFileCommonVo upload(String bucket, String name, Long size, InputStream input);

    MinioFileCommonVo upload(String bucket, String name, InputStream input);

    MinioFileCommonVo upload(String bucket, String name, Long size, String contentType, InputStream input);

}
