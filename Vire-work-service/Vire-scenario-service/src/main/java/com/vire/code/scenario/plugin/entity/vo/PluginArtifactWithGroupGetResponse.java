package com.vire.code.scenario.plugin.entity.vo;

import com.vire.code.scenario.version.entity.vo.VersionVo;
import lombok.Data;

import java.util.List;

@Data
public class PluginArtifactWithGroupGetResponse {

    private List<Group> groups;

    @Data
    public static class Artifact {
        private Long id;
        private String pluginId;
        private String name;
        private String author;
        private String description;
        private Long versionId;
        private Long groupId;
        private boolean installed;
        private String installedVersionNumber;
        private VersionVo installedVersion;
        private VersionVo latestVersion;
    }

    @Data
    public static class Group {
        private long id;
        private String name;
        List<Artifact> artifacts;
    }

}
