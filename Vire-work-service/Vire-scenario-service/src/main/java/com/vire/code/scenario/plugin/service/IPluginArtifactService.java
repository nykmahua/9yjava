package com.vire.code.scenario.plugin.service;

import com.vire.code.scenario.common.entity.form.MultiDimRatingSaveRequest;
import com.vire.code.scenario.plugin.entity.form.PluginArtifactInfoModifyRequest;
import com.vire.code.scenario.plugin.entity.form.PluginArtifactUploadRequest;
import com.vire.code.scenario.plugin.entity.model.PluginArtifact;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.plugin.entity.vo.PluginArtifactReadmeGetResponse;
import com.vire.code.scenario.plugin.entity.vo.PluginArtifactVo;
import com.vire.code.scenario.plugin.entity.vo.PluginArtifactWithGroupGetResponse;
import com.vire.code.scenario.plugin.entity.vo.PluginArtifactUploadResponse;

import java.io.IOException;
import java.io.OutputStream;

public interface IPluginArtifactService extends IService<PluginArtifact> {

    PluginArtifactVo getArtifactById(Long id);

    PluginArtifactWithGroupGetResponse getArtifactsWithGroup(String keyword);

    PluginArtifactReadmeGetResponse getReadme(Long id) throws IOException;

    void getReadmeImages(Long id, String path, OutputStream os) throws IOException;

    PluginArtifactUploadResponse upload(PluginArtifactUploadRequest request);

    void modifyArtifactInfo(long id, PluginArtifactInfoModifyRequest request);

    void removeArtifact(Long id);

    String download(long id, Long versionId, OutputStream os) throws IOException;

    int saveRatings(long id, MultiDimRatingSaveRequest request);

    void install(long id, Long versionId);

    void uninstall(long id);

}
