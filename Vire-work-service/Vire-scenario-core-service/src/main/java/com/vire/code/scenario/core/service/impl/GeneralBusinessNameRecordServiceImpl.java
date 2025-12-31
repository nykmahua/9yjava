package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.common.general.GeneralBusinessNameForm;
import com.vire.code.scenario.core.entity.model.scenario.GeneralBusinessNameRecord;
import com.vire.code.scenario.core.enums.BusinessTypeEnum;
import com.vire.code.scenario.core.mapper.scenario.GeneralBusinessNameRecordMapper;
import com.vire.code.scenario.core.service.IGeneralBusinessNameRecordService;
import com.vire.code.scenario.core.service.comm.BusinessNameExistValidate;
import com.vire.code.scenario.core.service.comm.BusinessNameValidateRouter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.concurrent.atomic.AtomicInteger;


/**
 * <p>
 * 生成业务名称记录表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-30 17:07:39
 */
@Service
public class GeneralBusinessNameRecordServiceImpl extends ServiceImpl<GeneralBusinessNameRecordMapper, GeneralBusinessNameRecord> implements IGeneralBusinessNameRecordService {

    @Resource
    private BusinessNameValidateRouter businessNameValidateRouter;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String generalName(BusinessTypeEnum businessTypeEnum, GeneralBusinessNameForm generalBusinessNameForm) {
        GeneralBusinessNameRecord generalBusinessNameRecord = getByBusinessIdAndVersionIdAndBusinessName(generalBusinessNameForm.getBusinessId(), generalBusinessNameForm.getVersionId(), generalBusinessNameForm.getBusinessName(),businessTypeEnum.getBusinessType());
        AtomicInteger serialNumber = new AtomicInteger();
        if (ObjectUtil.isNotNull(generalBusinessNameRecord)) {
            serialNumber = new AtomicInteger(generalBusinessNameRecord.getSerialNumber());
        } else {
            generalBusinessNameRecord = new GeneralBusinessNameRecord();
            generalBusinessNameRecord.setBusinessId(generalBusinessNameForm.getBusinessId());
            generalBusinessNameRecord.setBusinessName(generalBusinessNameForm.getBusinessName());
            generalBusinessNameRecord.setVersionId(generalBusinessNameForm.getVersionId());
            generalBusinessNameRecord.setBusinessType(businessTypeEnum.getBusinessType());
        }
        BusinessNameExistValidate validateService = businessNameValidateRouter.getValidateService(businessTypeEnum);
        String finalName = doGeneralName(validateService,generalBusinessNameForm.getBusinessId(),generalBusinessNameForm.getBusinessName(),serialNumber);
        generalBusinessNameRecord.setSerialNumber(serialNumber.get());
        saveOrUpdate(generalBusinessNameRecord);
        return finalName;
    }

    private String doGeneralName(BusinessNameExistValidate validateService,Long businessId,String businessName, AtomicInteger serialNumber) {
        String finalName = businessName + CommConstants.LINE + serialNumber.incrementAndGet();
        if (validateService.exists(businessId,finalName)) {
            doGeneralName(validateService,businessId,businessName,serialNumber);
        }
        return finalName;
    }

    private GeneralBusinessNameRecord getByBusinessIdAndVersionIdAndBusinessName(Long businessId,Long versionId,String businessName,String businessType) {
        LambdaQueryWrapper<GeneralBusinessNameRecord> queryWrapper = buildLambdaQueryWrapper(businessId, versionId, businessName,businessType);
        return getOne(queryWrapper);
    }

    private LambdaQueryWrapper<GeneralBusinessNameRecord> buildLambdaQueryWrapper(Long businessId,Long versionId,String businessName,String businessType) {
        return Wrappers.lambdaQuery(GeneralBusinessNameRecord.class)
                .eq(GeneralBusinessNameRecord::getBusinessId,businessId)
                .eq(GeneralBusinessNameRecord::getBusinessName,businessName)
                .eq(GeneralBusinessNameRecord::getBusinessType,businessType)
                .eq(ObjectUtil.isNotNull(versionId),GeneralBusinessNameRecord::getVersionId,versionId);
    }
}
