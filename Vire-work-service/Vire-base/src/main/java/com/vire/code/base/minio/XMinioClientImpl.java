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

import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MinioClient;

public class XMinioClientImpl implements XMinioClient {

    private final MinioClient minioClient;

    public XMinioClientImpl(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    public GetObjectResponse get(String bucketName, String object) {
        GetObjectArgs.Builder builder = GetObjectArgs.builder()
                .bucket(bucketName)
                .object(object);
        try {
            return minioClient.getObject(builder.build());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
