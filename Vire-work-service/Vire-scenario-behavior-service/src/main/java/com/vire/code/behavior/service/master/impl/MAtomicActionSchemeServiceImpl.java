package com.vire.code.behavior.service.master.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.behavior.entity.model.model.MAtomicActionSchemeDo;
import com.vire.code.behavior.mapper.model.MAtomicActionSchemeMapper;
import com.vire.code.behavior.service.master.MAtomicActionSchemeService;
import com.vire.code.behavior.utils.MinioUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service("mAtomicActionSchemeService")
public class MAtomicActionSchemeServiceImpl extends ServiceImpl<MAtomicActionSchemeMapper, MAtomicActionSchemeDo> implements MAtomicActionSchemeService {

    @Autowired
    private MinioUtils minioUtils;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteActionScheme(Long id){
        MAtomicActionSchemeDo schemeDo = getById(id);
        if (null == schemeDo) return;
        this.removeById(id);
        String fileUrl = schemeDo.getFileUrl();
        if (StringUtils.isNotBlank(fileUrl)){
            minioUtils.deleteFile(MinioUtils.getMinioFileName(fileUrl), minioUtils.getMinioBucketName(fileUrl));
        }

    }

    @Override
    public void removeInfo(List<Long> asList) {
        for (Long id : asList) {
            deleteActionScheme(id);
        }
    }
}