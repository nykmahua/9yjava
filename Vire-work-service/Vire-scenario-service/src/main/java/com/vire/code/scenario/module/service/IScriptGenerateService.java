package com.vire.code.scenario.module.service;

import com.vire.code.scenario.module.entity.vo.PlatTypeVo;
import com.vire.code.scenario.module.utils.script.PlatformType;
import com.vire.code.scenario.module.utils.script.ScriptTreeNode;

import java.io.OutputStream;
import java.util.List;

public interface IScriptGenerateService {

    String genComponentScript(long id);

    String genComponentArchive(long id, OutputStream output);

    String genPlatformTypeScript(long id);

    List<ScriptTreeNode> genPlatformTypeScriptTree(long id);

    String genPlatformTypeArchive(long id, OutputStream output);

    String validatePlatformType(long id);

    String validateComponent(long id);

    PlatformType getPlatType(long id);
}
