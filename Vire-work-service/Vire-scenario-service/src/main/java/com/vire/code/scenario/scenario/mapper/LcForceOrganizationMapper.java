package com.vire.code.scenario.scenario.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.scenario.entity.dto.LcForceCountDTO;
import com.vire.code.scenario.scenario.entity.dto.LcForceOrgDTO;
import com.vire.code.scenario.scenario.entity.model.LcForceOrganization;
import com.vire.code.scenario.scenario.entity.vo.LcForceSearchVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LcForceOrganizationMapper extends BaseMapper<LcForceOrganization> {

    /**
     * 根据条件检索编制数据
     *
     * @param forceArmsList
     * @param theaterList
     * @param scoutTypeList
     * @return
     */
    List<LcForceOrganization> getForceOrgByFilter(@Param("forceArmsList") List<String> forceArmsList,
                                                  @Param("theaterList") List<String> theaterList,
                                                  @Param("scoutTypeList") List<String> scoutTypeList,
                                                  @Param("flag") String flag);


    /**
     * 根据条件检索编制数据2
     *
     * @param vo
     * @return
     */
    List<LcForceOrgDTO> getForceOrgByFilter2(@Param("vo") LcForceSearchVo vo);


    /**
     * 按照军兵种查询人员数量
     *
     * @param forceArms
     * @return
     */
    List<LcForceCountDTO> getPersonnelCountByForceArms(@Param("forceArms") String forceArms);

    /**
     * 按照战区查询人员数量
     *
     * @param theater
     * @return
     */
    List<LcForceCountDTO> getPersonnelCountByTheater(@Param("theater") String theater);

    /**
     * 按照军兵种查询装备数量
     *
     * @param forceArms
     * @return
     */
    List<LcForceCountDTO> getEquipmentCountByForceArms(@Param("forceArms") String forceArms);

    /**
     * 按照战区查询装备数量
     *
     * @param theater
     * @return
     */
    List<LcForceCountDTO> getEquipmentCountByTheater(@Param("theater") String theater);

    /**
     * 按照部队层级查询人员数量
     *
     * @param forceLevel
     * @return
     */
    List<LcForceCountDTO> getPersonnelCountByForceLevel(@Param("forceLevel") String forceLevel);

    /**
     * 按照部队层级查询装备数量
     *
     * @param forceLevel
     * @return
     */
    List<LcForceCountDTO> getEquipmentCountByForceLevel(@Param("forceLevel") String forceLevel);

    /**
     * 根据坐标经纬度检索部队
     *
     * @param lonAndLatList
     * @return
     */
    List<LcForceOrgDTO> getForceOrgByLonAndLat(@Param("lonAndLatList") List<String> lonAndLatList);


}
