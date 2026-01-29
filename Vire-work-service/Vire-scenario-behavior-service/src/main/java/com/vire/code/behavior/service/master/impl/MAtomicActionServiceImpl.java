package com.vire.code.behavior.service.master.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.behavior.config.MinioConfig;
import com.vire.code.behavior.constant.VireConstant;
import com.vire.code.behavior.entity.dto.ActionJsonDTO;
import com.vire.code.behavior.entity.model.model.MAtomicActionDo;
import com.vire.code.behavior.entity.model.model.MAtomicActionSchemeDo;
import com.vire.code.behavior.entity.vo.model.MAtomicActionParseVo;
import com.vire.code.behavior.entity.vo.model.MAtomicActionVo;
import com.vire.code.behavior.mapper.model.MAtomicActionMapper;
import com.vire.code.behavior.service.master.MAtomicActionSchemeService;
import com.vire.code.behavior.service.master.MAtomicActionService;
import com.vire.code.behavior.utils.FileUtils;
import com.vire.code.behavior.utils.LocalCacheUtil;
import com.vire.code.behavior.utils.MinioUtils;
import com.vire.code.behavior.utils.NativeDllLoadUtil;
import com.vire.code.exception.ServiceException;
import lombok.SneakyThrows;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.entity.ContentType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.*;

/**
 * @author V
 * @description 针对表【m_atomic_action(原子行为表)】的数据库操作Service实现
 * @createDate 2024-12-04 10:22:44
 */
@Service
public class MAtomicActionServiceImpl extends ServiceImpl<MAtomicActionMapper, MAtomicActionDo>
        implements MAtomicActionService {

    @Autowired
    private MinioConfig minioConfig;
    @Autowired
    private MinioUtils minioUtils;
    @Autowired
    private NativeDllLoadUtil dllLoadUtil;
    @Autowired
    private MAtomicActionSchemeService actionSchemeService;

    @SneakyThrows
    @Override
    public void addOrUpdate(MAtomicActionVo vo) {

        MAtomicActionDo mAtomicActionDo = BeanUtil.copyProperties(vo, MAtomicActionDo.class);
        mAtomicActionDo.setNodeType(vo.getAtomicActionNodeType());
        MultipartFile file = vo.getFile();
        String dir = LocalCacheUtil.actionLocalCachePath();

        if (null != file) {
            String originalFilename = file.getOriginalFilename();
            File newFile = FileUtil.newFile(dir + File.separator + originalFilename);
            File touch = FileUtil.touch(newFile);
            file.transferTo(touch);
            String behavior = dllLoadUtil.parserActionOrConditionNode(touch.getAbsolutePath());
            mAtomicActionDo.setJson(behavior);

            // 上传minio
            String url = minioUtils.uploadFile(FileUtils.fileToMultipartFile(touch), minioConfig.getBucketNameModel(), FileUtils.randomFileNameByDate());
            mAtomicActionDo.setMinioPath(minioUtils.setModelBucketPath(url));
        }

        MAtomicActionDo byId = getById(vo.getId());
        if (Objects.isNull(byId)) {
            this.save(mAtomicActionDo);
        } else {
            this.updateById(mAtomicActionDo);
        }
    }

    @Override
    public Page<MAtomicActionDo> pageMAutoAct(Integer currPage, Integer pageSize, Long moduleId) {
        currPage = null == currPage ? 1 : currPage;
        pageSize = null == pageSize ? 10 : pageSize;
        return this.page(new Page<>(currPage, pageSize), new LambdaQueryWrapper<MAtomicActionDo>().isNull(MAtomicActionDo::getSourceId));
    }

    @Override
    public void removeAct(List<Long> ids) {
        String actionLocalCachePath = LocalCacheUtil.actionLocalCachePath();
        for (Long id : ids) {

            MAtomicActionDo action = this.getById(id);
            if (null == action) continue;
            String minioPath = action.getMinioPath();

            // 删除本地文件
            String json = action.getJson();
            if (StringUtils.isNotBlank(json)) {
                JSONObject contentObj = JSONObject.parseObject(json);
                String fileName = contentObj.getString("fileName");
                File temp = FileUtil.newFile(actionLocalCachePath + File.separator + fileName);
                if (FileUtil.exist(temp)) FileUtil.del(temp);
            }

            this.removeById(id);

            if (StringUtils.isNotBlank(minioPath)) {
                minioUtils.deleteFile(MinioUtils.getMinioFileName(minioPath), minioConfig.getBucketNameModel());
            }

        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String parseLastJson(MAtomicActionParseVo vo) {
        String actionJson = vo.getActionJson();
        String resC = "";
        Long schemeId = null;
        String uploadUrl = null;
        if (StringUtils.isNotBlank(actionJson)) {

            JSONObject jsonObject = JSONObject.parseObject(actionJson);
            JSONArray nodes = jsonObject.getJSONArray("nodes");
            if (CollectionUtils.isNotEmpty(nodes)) {
                for (int i = 0; i < nodes.size(); i++) {
                    JSONObject nodesObj = nodes.getJSONObject(i);
                    String minioUrl = nodesObj.getString("minioUrl");
                    if (StringUtils.isNotBlank(minioUrl)) {
                        if (!minioUrl.startsWith(minioConfig.getEndpoint())) {
                            // 拼成完整的路径
                            minioUrl = minioUtils.setModelBucketPath(minioUrl);
                        }
                        nodesObj.put("minioUrl", minioUrl);
                    }
                }
                actionJson = JSONObject.toJSONString(jsonObject);
            }

            if (vo.getType().equals(String.valueOf(VireConstant.SCHEME_TYPE_DECISION_TREE))) {
                ObjectMapper om = new ObjectMapper();
                ActionJsonDTO nodeDto = new ActionJsonDTO();
                try {
                    nodeDto = om.readValue(actionJson, new TypeReference<ActionJsonDTO>() {
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
                if (!com.alibaba.nacos.common.utils.CollectionUtils.isEmpty(nodeDto.getNodes())) {
                    Map<String, List<ActionJsonDTO.Nodes>> map = new HashMap<>();
                    List<ActionJsonDTO.Nodes> nodes1 = new ArrayList<>();
                    for (ActionJsonDTO.Nodes node : nodeDto.getNodes()) {
                        map.computeIfAbsent(node.getParentId(), k -> new ArrayList<>()).add(node);
                        nodes1.add(node);
                    }

                    List<ActionJsonDTO.Nodes> writeNodes = new ArrayList<>();
                    for (ActionJsonDTO.Nodes node : nodes1) {
                        if ("root".equals(node.getParentId())) {
                            node.setNodeFlag("root");
                        } else {
                            List<ActionJsonDTO.Nodes> children = map.get(node.getParentId());
                            if (children != null) {
                                int nodeIndex = children.indexOf(node);
                                if (children.size() == 2) {
                                    node.setNodeFlag(nodeIndex == 0 ? "left" : "right");
                                } else if (children.size() == 1) {
                                    node.setNodeFlag("left");
                                } else {
                                    node.setNodeFlag("left");
                                }
                            }
                        }
                        writeNodes.add(node);
                    }
                    nodeDto.setNodes(writeNodes);
                    actionJson = JSONObject.toJSONString(nodeDto);
                } else {
                    actionJson = JSONObject.toJSONString(jsonObject);
                }
            } else {
                actionJson = JSONObject.toJSONString(jsonObject);
            }

            // 写入文件
            String dir = LocalCacheUtil.obtainRandomActionLocalCachePath();
            String fastSimpleUUID = IdUtil.fastSimpleUUID();

            String jsonPath = dir + File.separator + fastSimpleUUID + ".json";
            String txtPath = dir + File.separator + fastSimpleUUID + ".txt";
            FileUtil.writeString(actionJson, jsonPath, Charset.defaultCharset());

            if (!FileUtil.exist(txtPath)) FileUtil.touch(txtPath);
            // 接收C++返回值
            // 传入C++
            if (vo.getType().equals(String.valueOf(VireConstant.SCHEME_TYPE_BEHAVIOR_TREE)) || vo.getType().equals(String.valueOf(VireConstant.SCHEME_TYPE_DECISION_TREE))) {
                resC = dllLoadUtil.generateProcessor(jsonPath, txtPath);
            } else if (vo.getType().equals(String.valueOf(VireConstant.SCHEME_TYPE_STATE_MACHINE))) {
                resC = dllLoadUtil.stateMachineProcessor(jsonPath, txtPath);
            } else if (vo.getType().equals(String.valueOf(VireConstant.SCHEME_TYPE_ACTIVITY_DIAGRAM))) {
                // 等待c++接口
                resC = dllLoadUtil.generateProcessor(jsonPath, txtPath);
            }
            if (StringUtils.isBlank(resC)) throw new ServiceException("C++生成txt失败");

            File txtFile = new File(txtPath);
            try {
                MultipartFile multipartFile = new MockMultipartFile(txtFile.getName(), txtFile.getName(), ContentType.APPLICATION_OCTET_STREAM.toString(), new FileInputStream(txtFile));
                uploadUrl = minioUtils.uploadFile(multipartFile, minioConfig.getBucketNameModel(), FileUtils.randomFileNameByDate());
                uploadUrl = minioUtils.setModelBucketPath(uploadUrl);
                schemeId = vo.getSchemeId();
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                // 删除目录
                FileUtil.del(dir);
            }
        }

        MAtomicActionSchemeDo scheme = new MAtomicActionSchemeDo();
        if (StringUtils.isNotBlank(vo.getFileUrl())) {
            scheme = actionSchemeService.getById(schemeId);
            scheme.setFileUrl(uploadUrl);
            scheme.setActionJson(actionJson);
            scheme.setSchemeJson(vo.getSchemeJson());
            if (StringUtils.isNotBlank(vo.getDesc())) scheme.setDesc(vo.getDesc());
            actionSchemeService.updateById(scheme);
        } else {
            if (vo.getSchemeId() != null) {
                // 如果有方案id，且fileUrl为空，则说明是首次画图，这个时候再保存副本
                scheme = actionSchemeService.getById(schemeId);
                scheme.setFileUrl(uploadUrl);
                scheme.setActionJson(actionJson);
                scheme.setSchemeJson(vo.getSchemeJson());
                if (StringUtils.isNotBlank(vo.getDesc())) scheme.setDesc(vo.getDesc());
                scheme.setName(vo.getName());
                actionSchemeService.updateById(scheme);
            } else {
                // 文件地址为空且 方案id为空，则为首次在外部新增
                scheme.setFileUrl(uploadUrl);
                scheme.setActionJson(actionJson);
                scheme.setSchemeJson(vo.getSchemeJson());
                scheme.setDesc(vo.getDesc());
                scheme.setName(vo.getName());
                actionSchemeService.save(scheme);
            }
        }
        return uploadUrl;
    }

    @Override
    public JSONObject parseFile(MultipartFile file) {
        JSONObject json = new JSONObject();
        String dir = LocalCacheUtil.actionLocalCachePath();
        String parserBehavior = null;
        try {
            File newFile = FileUtil.newFile(dir + File.separator + file.getOriginalFilename());
            File touch = FileUtil.touch(newFile);
            try {
                file.transferTo(touch);
            } catch (IOException e) {
                e.printStackTrace();
            }
            parserBehavior = dllLoadUtil.parserActionOrConditionNode(touch.getAbsolutePath());

            // 上传minio
            String path = minioUtils.uploadFile(FileUtils.fileToMultipartFile(touch), minioConfig.getBucketNameModel(), FileUtils.randomFileNameByDate());
            path = minioUtils.setModelBucketPath(path);
            json.put("parserBehavior", parserBehavior);
            json.put("minioPath", path);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("解析失败: {}", e);
        }

        return json;
    }

}




