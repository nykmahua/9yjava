package com.vire.code.scenario.module.init;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.scenario.module.entity.model.ModelCategoryForm;
import com.vire.code.scenario.module.service.IModelCategoryFormService;
import com.vire.code.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;

import java.util.ArrayList;
import java.util.List;

/**
 * 补充模型分类的数据
 *
 * @author luohuanran@vire.cn
 * @date 2024/12/2 14:36
 */
@Order(value = 2)
//@Component
public class FillModelCategoryContentInit implements ApplicationRunner {

    @Autowired
    private IModelCategoryFormService modelCategoryFormService;

    @Override
    public void run(ApplicationArguments args) {
        // 循环进行处理
        List<ModelCategoryForm> tmpList = new ArrayList<>();
        ModelCategoryForm startVirtual = new ModelCategoryForm();
        startVirtual.setCategoryId(0L);
        startVirtual.setCurrentCategory(-1L);
        tmpList.add(startVirtual);
        do {
            List<ModelCategoryForm> targetL = new ArrayList<>();
            for (ModelCategoryForm tmp : tmpList) {
                // 获取下一级
                List<ModelCategoryForm> list = modelCategoryFormService.list(new LambdaQueryWrapper<ModelCategoryForm>()
                        .eq(ModelCategoryForm::getParentId, tmp.getCategoryId()));
                for (ModelCategoryForm ttmp : list) {
                    ttmp.setCurrentCategory(tmp.getCurrentCategory() + 1);
                    ttmp.setCurrentLevel(ttmp.getCurrentCategory());
                    ttmp.setShowPath(StringUtils.isBlank(tmp.getShowPath()) ? (ttmp.getCategoryName()) : (tmp.getShowPath() + "." + ttmp.getCategoryName()));
                }
                targetL.addAll(list);
            }
            modelCategoryFormService.updateBatchById(targetL);
            tmpList = targetL;
        } while (tmpList.size() > 0);
    }

//    private void dealMetaInfo() {
//        int pageNo = 1;
//        int size = 100;
//
//        List<ModelMetaInfo> metaInfos;
//        do {
//            metaInfos = modelMetaInfoService.page(new Page<>(pageNo, size), new LambdaQueryWrapper<ModelMetaInfo>()
//                    .orderByAsc(ModelMetaInfo::getModule)).getRecords();
//            if (CollectionUtil.isNotEmpty(metaInfos)) {
//                metaInfos.forEach(a -> {
//                    String classification = a.getClassification();
//                    String[] classificationArray = classification.split("\\.");
//                    int num = 0;
//                    List<String> tttmpList = new ArrayList<>();
//                    for (String tmp : classificationArray) {
//                        if (num >= 2) {
//                            String t = tmp.replace("Show", "");
//                            tttmpList.add(String.join("", "Show", t));
//                        } else {
//                            tttmpList.add(tmp);
//                        }
//                        num++;
//                    }
//                    a.setClassification(String.join(".", tttmpList));
//                    a.setModelClassification("Show" + a.getModelClassification().replace("Show", ""));
//                    a.setModelTypeFir("Show" + a.getModelTypeFir().replace("Show", ""));
//                    a.setModelTypeSec("Show" + a.getModelTypeSec().replace("Show", ""));
//                });
//                modelMetaInfoService.updateBatchById(metaInfos);
//            }
//            pageNo++;
//        } while (metaInfos.size() > 0);
//    }
}
