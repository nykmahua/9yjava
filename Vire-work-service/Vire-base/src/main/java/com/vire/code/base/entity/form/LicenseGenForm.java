package com.vire.code.base.entity.form;

import lombok.Data;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/10 14:05
 */
@Data
public class LicenseGenForm {

    // 序列号
    private String serialNumber;

    private Integer userLimit;

    private Integer dateLimit;

    private Integer productLimit;

    private Integer deployEnv;

    private Integer version;

    private Integer userMaxCount;

    private Date activeDate;

    private String expireDate;

    private String authCode;
    // 解决方案Code
    private List<Integer> solutionCodes;

    private Integer licenseType;
    private String authorizationServerIp;
    private String authorizationServerPort;

    public boolean isExpire() {
        String currentDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        return currentDate.compareTo(this.expireDate) > 0;
    }
}
