package com.vire.code.scenario.module.init;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.scenario.module.entity.model.ModelCategoryForm;
import com.vire.code.scenario.module.entity.model.ModelMetaInfo;
import com.vire.code.scenario.module.service.IModelCategoryFormService;
import com.vire.code.scenario.module.service.IModelMetaInfoService;
import com.vire.code.utils.StringUtils;
import org.apache.commons.compress.utils.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 补充模型分类的数据
 *
 * @author luohuanran@vire.cn
 * @date 2024/12/2 14:36
 */
@Order(value = 1)
//@Component
public class InsertModelCategoryContentInit implements ApplicationRunner {

    @Autowired
    private IModelCategoryFormService modelCategoryFormService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 清空平台组件模型分类
        modelCategoryFormService.remove(new LambdaQueryWrapper<ModelCategoryForm>()
                .and(a-> a.likeRight(ModelCategoryForm::getEnginePath, "实体模型.平台组件模型.").or().isNull(ModelCategoryForm::getEnginePath)));

        ClassPathResource classPathResource = new ClassPathResource("module/classification.json");
        String read = IoUtil.read(classPathResource.getInputStream(), StandardCharsets.UTF_8);
        JSONArray array = JSON.parseArray(read);
        for (int i = 0; i < array.size(); i++) {
            JSONObject object = array.getJSONObject(i);
            Set<String> keys = object.keySet();
            for (String key : keys) {
                String type = key;
                String engineClassification = object.getString(key);
                // 去掉前两位
                List<String> clsTmp = Arrays.asList(engineClassification.split("\\."));

                List<String> categoryTmp = new ArrayList<>();
                long currentCategory = 0L;
                long parentId = 0L;
                for (int i1 = 0; i1 < clsTmp.size(); i1++) {
                    String c = clsTmp.get(i1);
                    categoryTmp.add(c);
                    String engineCategoryPath = String.join(".", categoryTmp);
                    String showCategoryPath = engineCategoryPath;
                    String showName = "Show" + c;
                    List<ModelCategoryForm> list = modelCategoryFormService.list(new LambdaQueryWrapper<ModelCategoryForm>()
                            .eq(ModelCategoryForm::getEnginePath, engineCategoryPath));
                    if (CollectionUtil.isNotEmpty(list)) {
                        // 存在不进行处理
                        parentId = list.get(0).getCategoryId();
                    } else {
                        ModelCategoryForm form = new ModelCategoryForm();
                        form.setCategoryName(showName);
//                        form.setEngineCategoryName(engineName);

                        form.setCurrentCategory(currentCategory);
                        form.setCurrentLevel(currentCategory);
                        form.setParentId(parentId);
                        if (i1 == clsTmp.size() - 1) {
                            form.setType(type);
                        }

//                        form.setShowPath(showCategoryPath);
                        form.setEnginePath(engineCategoryPath);
                        form.setCreatedBy("0");
                        form.setUpdatedBy("0");
                        form.setDescrip("");
                        modelCategoryFormService.save(form);
                        parentId = form.getCategoryId();
                    }

                    currentCategory++;
                }
            }
        }
    }
}
