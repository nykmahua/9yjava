package com.vire.code.scenario.scenario.service.impl;

import com.vire.code.scenario.module.utils.ZipUtil;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.scenario.scenario.entity.vo.ScenarioVo;
import com.vire.code.scenario.scenario.service.IScenarioCreateService;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.scenario.scenario.utils.scenariobuilder.Builder;
import com.vire.code.scenario.scenario.utils.scenariobuilder.Reader;
import com.vire.code.scenario.scenario.utils.scenariobuilder.Scenario;
import org.apache.commons.io.FileUtils;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class ScenarioCreateServiceImpl implements IScenarioCreateService {

    private final IScenarioService scenarioService;

    public ScenarioCreateServiceImpl(IScenarioService scenarioService) {
        this.scenarioService = scenarioService;
    }

    @Override
    public Long createFromExcel(InputStream inputStream) throws IOException {
        Reader reader = new Reader(inputStream);
        Scenario scenario = reader.readScenario();
        String setupContent = Builder.build(scenario);

        Path tmpDir = Files.createTempDirectory("vire");
        try {
            File projectDir = tmpDir.resolve("project").toFile();
            if (!projectDir.exists()) {
                projectDir.mkdir();
            }

            File setupFile = projectDir.toPath().resolve("setup.txt").toFile();
            FileUtils.writeStringToFile(setupFile, setupContent, "UTF-8");

            Path tmpDir2 = Files.createTempDirectory("vire");
            File projectZip = tmpDir2.resolve("project.zip").toFile();
            if (!projectZip.exists()) {
                projectZip.createNewFile();
            }
            ZipUtil.zipFile(projectDir, Files.newOutputStream(projectZip.toPath()), false);

            MockMultipartFile multipartFile = new MockMultipartFile(
                    "file", "project.zip",
                    "application/zip", Files.newInputStream(projectZip.toPath()));
            ScenarioVo scenarioVo = scenarioService.addByFile(null, scenario.getName(), multipartFile, Constants.IS_CASE_NO, "txt");
            return scenarioVo.getId();
        } finally {
            FileUtils.deleteQuietly(tmpDir.toFile());
        }
    }

}
