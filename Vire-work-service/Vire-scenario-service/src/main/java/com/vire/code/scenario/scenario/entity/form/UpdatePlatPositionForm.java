package com.vire.code.scenario.scenario.entity.form;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdatePlatPositionForm {

    /** 方位角。 */
    private Double heading;

    /** 距离，单位为千米。 */
    private Double distance;

    /** 兵力编组ID。 */
    private Long relationId;

    /** 已部署编组信息ID。 */
    private Long platInfoId;

    /** 直接定位时的新经纬度。 */
    private BigDecimal newLon;
    private BigDecimal newLat;
}
