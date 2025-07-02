package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.scenario.module.entity.dto.BehaviorAnalysisDTO;
import com.vire.code.scenario.module.entity.dto.BehaviorModelDTO;
import com.vire.code.scenario.module.entity.dto.NavigationAnalysisDTO;
import com.vire.code.scenario.module.entity.dto.NavigationModelDTO;
import com.vire.code.scenario.module.entity.vo.BehaviorModelVo;
import com.vire.code.scenario.module.entity.vo.ModelUpdateVo;
import com.vire.code.scenario.module.entity.vo.NavigationModelVo;
import com.vire.code.scenario.scenario.entity.dto.K3SBehaviorModelDTO;
import com.vire.code.scenario.scenario.entity.dto.K3SBehaviorModelNodeDTO;
import com.vire.code.scenario.scenario.entity.dto.K3SNavigationModelDTO;
import com.vire.code.scenario.scenario.entity.dto.K3SNavigationModelNodeDTO;
import com.vire.code.scenario.scenario.entity.model.K3SBehaviorModel;
import com.vire.code.scenario.scenario.entity.model.K3SNavigationModel;
import com.vire.code.scenario.scenario.mapper.K3SBehaviorModelMapper;
import com.vire.code.scenario.scenario.mapper.K3SNavigationModelMapper;
import com.vire.code.scenario.scenario.service.IK3SModelService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class K3SModelServiceImpl implements IK3SModelService {

    @Autowired
    private K3SBehaviorModelMapper k3SBehaviorModelMapper;
    @Autowired
    private K3SNavigationModelMapper k3SNavigationModelMapper;

    @Override
    public BehaviorModelDTO saveBehTxt(String txtJson, String fileName, BehaviorModelVo vo) {
        K3SBehaviorModel k3SBehaviorModel = new K3SBehaviorModel();
        k3SBehaviorModel.setBehaviorName(vo.getBehaviorName());
        k3SBehaviorModel.setParentId(vo.getParentId());
        k3SBehaviorModel.setBehaviorDesc(vo.getBehaviorDesc());
        BehaviorModelDTO behaviorModelDTO = new BehaviorModelDTO();
        Map<String, String> map = txtDataMap(txtJson);
        if (!map.isEmpty()) {
            k3SBehaviorModel.setFileJson(txtJson);
            k3SBehaviorModel.setFileName(fileName);
            behaviorModelDTO.setTxtJsonMap(map);
            behaviorModelDTO.setBehTxtJson(txtJson);
            behaviorModelDTO.setFlag(true);
        } else {
            behaviorModelDTO.setFlag(false);
        }
        k3SBehaviorModelMapper.insert(k3SBehaviorModel);
        return behaviorModelDTO;
    }

    @Override
    public NavigationModelDTO saveNavTxt(String txtJson, String fileName, NavigationModelVo vo) {
        K3SNavigationModel k3SNavigationModel = new K3SNavigationModel();
        k3SNavigationModel.setNavigationName(vo.getNavigationName());
        k3SNavigationModel.setParentId(vo.getParentId());
        k3SNavigationModel.setNavigationDesc(vo.getNavigationDesc());
        NavigationModelDTO navigationModelDTO = new NavigationModelDTO();
        Map<String, String> map = txtDataMap(txtJson);
        if (!map.isEmpty()) {
            k3SNavigationModel.setFileJson(txtJson);
            k3SNavigationModel.setFileName(fileName);
            navigationModelDTO.setNavTxtJson(txtJson);
            navigationModelDTO.setTxtJsonMap(map);
            navigationModelDTO.setFlag(true);
        } else {
            navigationModelDTO.setFlag(false);
        }
        k3SNavigationModelMapper.insert(k3SNavigationModel);
        return navigationModelDTO;
    }


    @Override
    public void behTxtAnalysis(BehaviorAnalysisDTO dto, HttpServletResponse response) {
        Map<String, String> behMap = dto.getBehMap();
        K3SBehaviorModel k3SBehaviorModel = k3SBehaviorModelMapper.selectOne(new LambdaQueryWrapper<K3SBehaviorModel>()
                .eq(K3SBehaviorModel::getId, Integer.valueOf(dto.getNodeId())));

        String fileJson = k3SBehaviorModel.getFileJson();
        String newTxtData = txtDataReplaceMap(fileJson, behMap);
        K3SBehaviorModel model = new K3SBehaviorModel();
        model.setId(k3SBehaviorModel.getId());
        model.setBehaviorJson(newTxtData);
        List<String> valList = new ArrayList<>(behMap.values());
        String value = String.join(",", valList);
        model.setBehaviorAnalysis(value);
        k3SBehaviorModelMapper.updateById(model);
        //写入文件内容，下载txt更新后文件
        try (FileWriter fileWriter = new FileWriter(k3SBehaviorModel.getFileName())){
            fileWriter.write(newTxtData);
            //InputStream is = new FileInputStream(new File(k3SBehaviorModel.getFileName()));
            //response.setCharacterEncoding("utf-8");
            response.setContentType("text/plain;charset=utf-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + k3SBehaviorModel.getFileName());
            ServletOutputStream out = response.getOutputStream();
            byte[] buf = newTxtData.getBytes();
            out.write(buf);

            out.flush();
            out.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void navTxtAnalysis(NavigationAnalysisDTO dto, HttpServletResponse response) {
        Map<String, String> navMap = dto.getNavMap();
        K3SNavigationModel k3SNavigationModel = k3SNavigationModelMapper.selectOne(new LambdaQueryWrapper<K3SNavigationModel>()
                .eq(K3SNavigationModel::getId, Integer.valueOf(dto.getNodeId())));

        String fileJson = k3SNavigationModel.getFileJson();
        String newTxtData = txtDataReplaceMap(fileJson, navMap);
        K3SNavigationModel model = new K3SNavigationModel();
        model.setId(k3SNavigationModel.getId());
        model.setNavigationJson(newTxtData);
        List<String> valList = new ArrayList<>(navMap.values());
        String value = String.join(",", valList);
        model.setNavigationAnalysis(value);
        k3SNavigationModelMapper.updateById(model);
        //写入文件内容，下载txt更新后文件
        try (FileWriter fileWriter = new FileWriter(k3SNavigationModel.getFileName())){
            fileWriter.write(newTxtData);
            response.setContentType("text/plain;charset=utf-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + k3SNavigationModel.getFileName());
            ServletOutputStream out = response.getOutputStream();
            byte[] buf = newTxtData.getBytes();
            out.write(buf);

            out.flush();
            out.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteBehaviorModel(String id) {
        K3SBehaviorModel k3SBehaviorModel = k3SBehaviorModelMapper.selectOne(new LambdaQueryWrapper<K3SBehaviorModel>()
                .eq(K3SBehaviorModel::getId, Integer.valueOf(id)));
        if (k3SBehaviorModel.getParentId().equals("0")) {
            k3SBehaviorModelMapper.delete(new LambdaQueryWrapper<K3SBehaviorModel>()
                    .eq(K3SBehaviorModel::getParentId, id));
            k3SBehaviorModelMapper.delete(new LambdaQueryWrapper<K3SBehaviorModel>()
                    .eq(K3SBehaviorModel::getId, Integer.valueOf(id)));
        } else {
            k3SBehaviorModelMapper.delete(new LambdaQueryWrapper<K3SBehaviorModel>()
                    .eq(K3SBehaviorModel::getId, Integer.valueOf(id)));
        }
    }

    @Override
    public void deleteNavigationModel(String id) {
        K3SNavigationModel k3SNavigationModel = k3SNavigationModelMapper.selectOne(new LambdaQueryWrapper<K3SNavigationModel>()
                .eq(K3SNavigationModel::getId, Integer.valueOf(id)));
        if (k3SNavigationModel.getParentId().equals("0")) {
            k3SNavigationModelMapper.delete(new LambdaQueryWrapper<K3SNavigationModel>()
                    .eq(K3SNavigationModel::getParentId, id));
            k3SNavigationModelMapper.delete(new LambdaQueryWrapper<K3SNavigationModel>()
                    .eq(K3SNavigationModel::getId, Integer.valueOf(id)));
        } else {
            k3SNavigationModelMapper.delete(new LambdaQueryWrapper<K3SNavigationModel>()
                    .eq(K3SNavigationModel::getId, Integer.valueOf(id)));
        }
    }

    @Override
    public void updateBehaviorModel(ModelUpdateVo vo) {
        K3SBehaviorModel k3SBehaviorModel = new K3SBehaviorModel();
        k3SBehaviorModel.setId(Long.valueOf(vo.getId()));
        if (!StringUtils.isBlank(vo.getBehaviorName())) {
            k3SBehaviorModel.setBehaviorName(vo.getBehaviorName());
        }
        if (!StringUtils.isBlank(vo.getBehaviorGroupName())) {
            k3SBehaviorModel.setBehaviorGroupName(vo.getBehaviorGroupName());
        }
        k3SBehaviorModelMapper.update(k3SBehaviorModel, new LambdaQueryWrapper<K3SBehaviorModel>()
                .eq(K3SBehaviorModel::getId, vo.getId()));

    }

    @Override
    public void updateNavigationModel(ModelUpdateVo vo) {
        K3SNavigationModel k3SNavigationModel = new K3SNavigationModel();
        k3SNavigationModel.setId(Long.valueOf(vo.getId()));
        if (!StringUtils.isBlank(vo.getNavigationName())) {
            k3SNavigationModel.setNavigationName(vo.getBehaviorName());
        }
        if (!StringUtils.isBlank(vo.getBehaviorGroupName())) {
            k3SNavigationModel.setNavigationGroupName(vo.getBehaviorGroupName());
        }
        k3SNavigationModelMapper.update(k3SNavigationModel, new LambdaQueryWrapper<K3SNavigationModel>()
                .eq(K3SNavigationModel::getId, vo.getId()));
    }

    @Override
    public void addBehaviorModel(String behaviorGroupName) {
        K3SBehaviorModel k3SBehaviorModel = new K3SBehaviorModel();
        k3SBehaviorModel.setBehaviorGroupName(behaviorGroupName);
        k3SBehaviorModel.setParentId("0");
        k3SBehaviorModelMapper.insert(k3SBehaviorModel);
    }

    @Override
    public List<K3SBehaviorModelDTO> listBehaviorModel() {
        List<K3SBehaviorModelDTO> list = new ArrayList<>();
        List<K3SBehaviorModel> k3SBehaviorModels = k3SBehaviorModelMapper.selectList(new LambdaQueryWrapper<K3SBehaviorModel>()
                .eq(K3SBehaviorModel::getParentId,"0"));
        for (K3SBehaviorModel k3SBehaviorModel : k3SBehaviorModels) {
            String id = String.valueOf(k3SBehaviorModel.getId());
            K3SBehaviorModelDTO k3SBehaviorModelDTO = new K3SBehaviorModelDTO();
            k3SBehaviorModelDTO.setId(id);
            k3SBehaviorModelDTO.setBehaviorGroupName(k3SBehaviorModel.getBehaviorGroupName());
            List<K3SBehaviorModel> nodeList = k3SBehaviorModelMapper.selectList(new LambdaQueryWrapper<K3SBehaviorModel>()
                    .eq(K3SBehaviorModel::getParentId, id));
            List<K3SBehaviorModelNodeDTO> nodeDTOList = new ArrayList<>();
            if (!CollectionUtils.isEmpty(nodeList)) {
                for (K3SBehaviorModel node : nodeList) {
                    K3SBehaviorModelNodeDTO k3SBehaviorModelNodeDTO = new K3SBehaviorModelNodeDTO();
                    BeanUtils.copyProperties(node, k3SBehaviorModelNodeDTO);
                    k3SBehaviorModelNodeDTO.setNodeId(String.valueOf(node.getId()));
                    String behaviorAnalysis = node.getBehaviorAnalysis();
                    if (StringUtils.isNotBlank(behaviorAnalysis)) {
                        Map<String, String> map = analysisMap(behaviorAnalysis);
                        k3SBehaviorModelNodeDTO.setBehaviorKey(map);
                    }
                    nodeDTOList.add(k3SBehaviorModelNodeDTO);
                }
            }
            k3SBehaviorModelDTO.setChildren(nodeDTOList);
            list.add(k3SBehaviorModelDTO);
        }
        return list;
    }

    @Override
    public void addNavigationModel(String navigationGroupName) {
        K3SNavigationModel k3SNavigationModel = new K3SNavigationModel();
        k3SNavigationModel.setNavigationGroupName(navigationGroupName);
        k3SNavigationModel.setParentId("0");
        k3SNavigationModelMapper.insert(k3SNavigationModel);
    }

    @Override
    public List<K3SNavigationModelDTO> listNavigationModel() {
        List<K3SNavigationModelDTO> list = new ArrayList<>();
        List<K3SNavigationModel> k3SNavigationModels = k3SNavigationModelMapper.selectList(new LambdaQueryWrapper<K3SNavigationModel>()
                .eq(K3SNavigationModel::getParentId,"0"));
        for (K3SNavigationModel k3SNavigationModel : k3SNavigationModels) {
            String id = String.valueOf(k3SNavigationModel.getId());
            K3SNavigationModelDTO k3SNavigationModelDTO = new K3SNavigationModelDTO();
            k3SNavigationModelDTO.setId(id);
            k3SNavigationModelDTO.setNavigationGroupName(k3SNavigationModel.getNavigationGroupName());
            List<K3SNavigationModel> nodeList = k3SNavigationModelMapper.selectList(new LambdaQueryWrapper<K3SNavigationModel>()
                    .eq(K3SNavigationModel::getParentId, id));
            List<K3SNavigationModelNodeDTO> nodeDTOList = new ArrayList<>();
            if (!CollectionUtils.isEmpty(nodeList)) {
                for (K3SNavigationModel node : nodeList) {
                    K3SNavigationModelNodeDTO k3SNavigationModelNodeDTO = new K3SNavigationModelNodeDTO();
                    BeanUtils.copyProperties(node, k3SNavigationModelNodeDTO);
                    k3SNavigationModelNodeDTO.setNodeId(String.valueOf(node.getId()));
                    String navigationAnalysis = node.getNavigationAnalysis();
                    if (StringUtils.isNotBlank(navigationAnalysis)) {
                        Map<String, String> map = analysisMap(navigationAnalysis);
                        k3SNavigationModelNodeDTO.setNavigationKey(map);
                    }
                    nodeDTOList.add(k3SNavigationModelNodeDTO);
                }
            }
            k3SNavigationModelDTO.setChildren(nodeDTOList);
            list.add(k3SNavigationModelDTO);
        }
        return list;
    }

    private Map<String, String> txtDataMap(String txtJson) {
        Map<String, String> map = new HashMap<>();
        char start = '[', end = ']';
        int startIndex = txtJson.indexOf(start);
        int endIndex = txtJson.indexOf(end);
        if (startIndex != -1 && endIndex != -1 && startIndex < endIndex) {
            String txtJsonSub = txtJson.substring(startIndex + 1, endIndex);
            String[] txtSplit = txtJsonSub.split("#");
            List<String> txtStrList = Arrays.asList(txtSplit);
            List<String> finalTxtList = new ArrayList<>();
            for (String s : txtStrList) {
                boolean contains = s.contains("\n\t");
                if (!contains) {
                    finalTxtList.add(s);
                }
            }
            List<String> disList = finalTxtList.stream().filter(t -> !t.trim().isEmpty()).collect(Collectors.toList());
            for (String dis : disList) {
                String[] indexArr = dis.split("=");
                String[] arr = indexArr[0].split(" ");
                map.put(arr[1], dis);
            }
        }
        return map;
    }

    private String txtDataReplaceMap(String txtJson, Map<String, String> map) {
        String strAll = null;
        char start = '[', end = ']';
        int startIndex = txtJson.indexOf(start);
        int endIndex = txtJson.indexOf(end);
        if (startIndex != -1 && endIndex != -1 && startIndex < endIndex) {
            String txtJsonSub = txtJson.substring(startIndex + 1, endIndex);
            String[] txtSplit = txtJsonSub.split("#");
            List<String> txtStrList = Arrays.asList(txtSplit);
            List<String> finalTxtList = new ArrayList<>();
            for (String s : txtStrList) {
                boolean contains = s.contains("\n\t");
                if (!contains) {
                    finalTxtList.add(s);
                }
            }
            List<String> list = new ArrayList<>();
            List<String> disList = finalTxtList.stream().filter(t -> !t.trim().isEmpty()).collect(Collectors.toList());
            for (String dis : disList) {
                String[] indexArr = dis.split("=");
                String[] arr = indexArr[0].split(" ");
                String replaceData = map.get(arr[1]);
                String finalStr =  arr[0] + " " + arr[1] + " = " + replaceData + ";";
                list.add(finalStr);
            }
            StringBuilder sb = new StringBuilder();
            for (String o : list) {
                sb.append(o).append("\n\t");
            }
            String newTxtJson = txtJson.replace(txtJsonSub, sb.toString());
            String beforeStr = removeSpecialChar(newTxtJson, '[');
            strAll = removeSpecialChar(beforeStr, ']');
        }
        return strAll;
    }

    private Map<String, String> analysisMap(String analysis){
        Map<String, String> map = new HashMap<>();
        String[] split = analysis.split(",");
        List<String> disList = Arrays.stream(split).filter(t -> !t.trim().isEmpty()).collect(Collectors.toList());;
        for (String dis : disList) {
            String[] indexArr = dis.split("=");
            String[] arr = indexArr[0].split(" ");
            String value = removeSpecialChar(indexArr[1], ';');
            map.put(arr[1], value);
        }
        return map;
    }

    private static String removeSpecialChar(String arr, char specialChar){
        StringBuilder deleteString = new StringBuilder();
        for (int i = 0; i < arr.length(); i ++) {
            if (arr.charAt(i) != specialChar) {
                deleteString.append(arr.charAt(i));
            }
        }
        return deleteString.toString();
    }

}
