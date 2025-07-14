package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.model.LcForceDeploy;
import com.vire.code.scenario.scenario.entity.model.LcForceEquipment;
import com.vire.code.scenario.scenario.entity.model.LcForceOrganization;
import com.vire.code.scenario.scenario.entity.model.LcForcePersonnel;
import com.vire.code.scenario.scenario.mapper.LcForceDeployMapper;
import com.vire.code.scenario.scenario.mapper.LcForceEquipmentMapper;
import com.vire.code.scenario.scenario.mapper.LcForceOrganizationMapper;
import com.vire.code.scenario.scenario.mapper.LcForcePersonnelMapper;
import com.vire.code.scenario.scenario.service.ILcForceOrganizationService;
import com.vire.code.scenario.scenario.utils.UuidUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class LcForceOrganizationServiceImpl implements ILcForceOrganizationService {

    @Autowired
    private LcForceOrganizationMapper lcForceOrganizationMapper;
    @Autowired
    private LcForcePersonnelMapper lcForcePersonnelMapper;
    @Autowired
    private LcForceEquipmentMapper lcForceEquipmentMapper;
    @Autowired
    private LcForceDeployMapper lcForceDeployMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void analysisWord(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (!fileName.endsWith(".docx")) throw new ServiceException("请上传docx文档");
        try (InputStream inputStream = file.getInputStream()) {
            List<List<String>> tableData = parseWordTable(inputStream);
            log.info("word表格数据:{}",tableData);
            int i = 0;
            String forceName = null;
            for (List<String> tableDatum : tableData) {
                if (!checkAllIsEmpty(tableDatum)) {
                    if (i >= 2) {
                        LcForceOrganization one = lcForceOrganizationMapper.selectOne(new LambdaQueryWrapper<LcForceOrganization>()
                                .eq(LcForceOrganization::getForceName, tableDatum.get(4)));
                        Long forceId;
                        Long personnelId;
                        if (checkBefore7IsEmpty(tableDatum)) {
                            LcForceOrganization lcForceOrganization = lcForceOrganizationMapper.selectOne(new LambdaQueryWrapper<LcForceOrganization>()
                                    .eq(LcForceOrganization::getForceName, forceName));
                            forceId = lcForceOrganization.getForceId();
                            LcForcePersonnel lcForcePersonnel = lcForcePersonnelMapper.selectOne(new LambdaQueryWrapper<LcForcePersonnel>()
                                    .eq(LcForcePersonnel::getForceId, forceId));
                            personnelId = lcForcePersonnel.getId();
                        } else {
                            LcForceOrganization lcForceOrganization = new LcForceOrganization(
                                    UuidUtil.uuid(),
                                    tableDatum.get(1),
                                    Objects.nonNull(one) ? one.getForceId() : UuidUtil.uuid(),
                                    tableDatum.get(2),
                                    tableDatum.get(3),
                                    tableDatum.get(4)
                            );
                            forceId = lcForceOrganization.getForceId();

                            LcForcePersonnel lcForcePersonnel = new LcForcePersonnel(
                                    UuidUtil.uuid(),
                                    lcForceOrganization.getForceId(),
                                    tableDatum.get(5),
                                    tableDatum.get(6),
                                    tableDatum.get(7)
                            );
                            personnelId = lcForcePersonnel.getId();
                            // 部队编制新增
                            lcForceOrganizationMapper.insert(lcForceOrganization);
                            // 人员编制新增
                            lcForcePersonnelMapper.insert(lcForcePersonnel);
                        }

                        LcForceEquipment lcForceEquipment = new LcForceEquipment(
                                UuidUtil.uuid(),
                                forceId,
                                tableDatum.get(8),
                                tableDatum.get(9),
                                tableDatum.get(10),
                                tableDatum.get(11)
                        );

                        LcForceDeploy lcForceDeploy = new LcForceDeploy(
                                UuidUtil.uuid(),
                                forceId,
                                lcForceEquipment.getId(),
                                personnelId,
                                "",
                                "",
                                tableDatum.get(13),
                                tableDatum.get(14)
                        );

                        // 部队装备新增
                        lcForceEquipmentMapper.insert(lcForceEquipment);
                        // 装备力量部署新增
                        lcForceDeployMapper.insert(lcForceDeploy);
                        if (!StringUtils.isEmpty(tableDatum.get(1))) {
                            forceName = tableDatum.get(1);
                        }
                    }
                    i ++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private List<List<String>> parseWordTable(InputStream inputStream) {
        List<List<String>> tableList = new ArrayList<>();
        try (XWPFDocument document = new XWPFDocument(inputStream)){
            for (XWPFTable table : document.getTables()) {
                for (XWPFTableRow row : table.getRows()) {
                    List<String> rowList = new ArrayList<>();
                    for (XWPFTableCell tableCell : row.getTableCells()) {
                        String text = tableCell.getText().trim();
                        rowList.add(text.isEmpty() ? "" : text);
                    }
                    tableList.add(rowList);
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return tableList;
    }

    /**
     * 校验数据是否为空
     * @param tableDatum
     * @return
     */
    private boolean checkAllIsEmpty(List<String> tableDatum) {
        if (tableDatum == null || tableDatum.isEmpty()) {
            return true;
        }

        for (String table : tableDatum) {
            if (table == null || table.trim().isEmpty()) {
                continue;
            } else {
                return false;
            }
        }
        return true;
    }

    /**
     * 检验前7列是否为空
     * @param tableDatum
     * @return
     */
    private boolean checkBefore7IsEmpty(List<String> tableDatum) {
        if (tableDatum == null || tableDatum.size() <= 7) {
            return false;
        }
        for (int i = 0; i <= 7; i++) {
            String str = tableDatum.get(i);
            if (str == null ||str.trim().isEmpty()) {
                continue;
            } else {
                return false;
            }
        }
        return true;
    }

}
