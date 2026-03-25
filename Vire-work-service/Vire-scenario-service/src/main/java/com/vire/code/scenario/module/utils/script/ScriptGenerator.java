package com.vire.code.scenario.module.utils.script;

import com.vire.code.base.utils.CollUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.utils.TreeBuilder;
import com.vire.code.scenario.scenario.utils.StrUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.stream.Collectors;

import static com.vire.code.scenario.module.utils.script.Constant.*;

@Slf4j
public class ScriptGenerator {

    @Getter
    private final List<WsfScript> scripts;

    @Setter
    private String ewxBinPath;

    public ScriptGenerator() {
        scripts = new ArrayList<>();
    }

    public void component(Component component) {
        WsfScript script = componentInternal(component);
        addScript(script, true, false);
        addSetup(script);
    }

    public void platformType(PlatformType platformType) {
        WsfScript script = platformTypeInternal(platformType);
        addScript(script, true, false);
        addSetup(script);
    }

    private WsfScript componentInternal(Component component) {
        String name = component.getName();
        String template = component.getTemplate();
        String parent = component.getParent();
        Map<String, String> params = component.getParams();

        String script = template;
        script = normalize(script);
        script = StringUtils.replace(script, BLOCK_NAME, name);
        script = StringUtils.replace(script, BLOCK_TYPE, parent);

        script = params(script, params);

        return makeScript(name, null, script, "components");
    }

    private WsfScript platformTypeInternal(PlatformType platformType) {
        Set<String> includes = new HashSet<>();
        PlatformType parentType = platformType.getParentType();
        if (parentType != null) {
            WsfScript script = platformTypeInternal(parentType);
            addScript(script, false, false);
            includes.add(script.getName());
        }

        String name = platformType.getName();
        String template = platformType.getTemplate();
        Map<String, String> params = platformType.getParams();

        String script = template;
        script = normalize(script);
        script = StringUtils.replace(script, BLOCK_NAME, name);
        script = StringUtils.replace(script, BLOCK_TYPE, platformType.getParent());

        script = params(script, params);

        StringBuilder sb = new StringBuilder();
        List<PlatformTypeComponent> components = platformType.getComponents();
        for (int i = 0; i < components.size(); i++) {
            PlatformTypeComponent component = components.get(i);
            String componentScript = platformTypeComponent(component, includes::add);
            sb.append(componentScript);
            if (i != components.size() - 1) {
                sb.append("\n");
            }
        }
        script = StringUtils.replace(script, BLOCK_COMPONENT, sb.toString());

        return makeScript(name, includes, script, "platforms");
    }


    private String platformTypeComponent(PlatformTypeComponent component, Consumer<String> addIncludesCallback) {
        Component parentType = component.getParentType();
        if (parentType != null) {
            WsfScript script = componentInternal(parentType);
            addScript(script, false, false);
            addIncludesCallback.accept(script.getName());
        }

        String template = component.getTemplate();
        String name = component.getName();
        Map<String, String> params = component.getParams();

        String script = template;
        script = normalize(script);

        String componentType = componentType(script);
        if (StringUtils.equals(componentType, "mover")) {
            name = "";
        }
        script = StringUtils.replace(script, BLOCK_NAME, name);
        script = StringUtils.replace(script, BLOCK_TYPE, component.getParent());
        script = updateIndent(script, 2);

        script = params(script, params);

        script = handlerInternalLink(script,component.getInternalLinkComponentName(),component.getName(),component.getParent());

        return script;
    }

    private String handlerInternalLink(String script, List<String> internalLinkComponentName,String componentName,String componentType) {
        if (CollUtils.isEmpty(internalLinkComponentName)) {
            return script;
        }
        String[] lines = script.split("\\n");
        String component = componentName + " " + componentType;

        List<String> newLine = new ArrayList<>();
        for (String line : lines) {
            newLine.add(line);
            if (!line.contains(component)) {
                continue;
            }
            for (String internalLink : internalLinkComponentName) {
                newLine.add("       internal_link " + internalLink);
            }
        }
        return StrUtils.join("\n",newLine);
    }

    private String params(String script, Map<String, String> params) {
        if (params == null) {
            return "";
        }

        for (String paramName : params.keySet()) {
            if (ignored.contains(paramName)) {
                continue;
            }
            script = script.replaceAll("\\$" + paramName + ".*?\\$", params.get(paramName));
        }
        return script;
    }

    private WsfScript makeScript(String name, Set<String> includes, String content, String type) {
        if (type == null) {
            type = "";
        }

        if (CollectionUtils.isNotEmpty(includes)) {
            StringBuilder sb = new StringBuilder();
            int i = 0;
            for (String include : includes) {
                sb.append("include_once ").append(include).append("\n");
                if (i != includes.size() - 1) {
                    sb.append("\n");
                }
                i++;
            }
            content = sb + "\n" + content;
        }

        WsfScript script = new WsfScript();
        script.setModelName(name);
        if (StringUtils.isEmpty(type)) {
            script.setName(name + ".txt");
        } else {
            script.setName(type + "/" + name + ".txt");
        }
        script.setContent(content);
        script.setIncludes(includes);
        return script;
    }

    private void addScript(WsfScript script, boolean main, boolean setup) {
        script.setMain(main);
        script.setSetup(setup);
        scripts.add(script);
    }

    private String componentType(String script) {
        Matcher matcher = PATTERN_COMPONENT.matcher(script);
        if (matcher.find()) {
            return matcher.group("component");
        }
        return null;
    }

    private String normalize(String script) {
        return StringUtils.replace(script, "\r\n", "\n");
    }

    private String updateIndent(String script, int level) {
        return Arrays.stream(StringUtils.split(script, "\n"))
                .map(line -> StringUtils.repeat(' ', (level - 1) * 4) + line)
                .collect(Collectors.joining("\n"));
    }

    private void addSetup(WsfScript script) {
        StringBuilder sb = new StringBuilder();
        sb.append("file_path .\n");
        sb.append("include_once ");
        sb.append(script.getName());
        sb.append("\n");

        WsfScript setupScript = makeScript("setup", null, sb.toString(), null);
        addScript(setupScript, false, true);
    }

    public Optional<WsfScript> getMain() {
        return scripts.stream()
                .filter(WsfScript::isMain)
                .findAny();
    }

    public String archive(OutputStream out) throws IOException {
        String zipName = "";
        Map<String, Boolean> generatedFiles = new HashMap<>();
        try (ZipArchiveOutputStream zout = new ZipArchiveOutputStream(out)) {
            for (WsfScript script : scripts) {
                String name = script.getName();
                if (generatedFiles.containsKey(name)) {
                    continue;
                }

                if (script.isMain()) {
                    zipName = script.getModelName();
                }

                ArchiveEntry entry = new ZipArchiveEntry(name);
                zout.putArchiveEntry(entry);
                IOUtils.write(script.getContent(), zout, "UTF-8");
                zout.closeArchiveEntry();

                generatedFiles.put(name, true);
            }
            zout.finish();
        }
        return zipName + ".zip";
    }

    public List<ScriptTreeNode> tree() {
        Set<ScriptTreeNode> treeNodes = new HashSet<>();
        for (WsfScript script : scripts) {
            String name = script.getName();
            String[] splits = StringUtils.split(name, "/");
            for (int i = 0; i < splits.length; i++) {
                String split = splits[i];
                ScriptTreeNode node = new ScriptTreeNode();
                node.setName(split);

                if (i > 0) {
                    node.setParent(splits[i - 1]);
                }

                if (i != splits.length - 1) {
                    node.setDir(true);
                } else {
                    node.setDir(false);
                    node.setContent(script.getContent());
                }
                treeNodes.add(node);
            }
        }
        return TreeBuilder.build(treeNodes);
    }

    public String validate() {
        Validator validator = new Validator(ewxBinPath);
        Path dir;
        try {
            dir = Files.createTempDirectory("vire-");
            dir.toFile().deleteOnExit();
        } catch (IOException e) {
            log.error("临时目录创建失败", e);
            throw new ServiceException("临时目录创建失败");
        }
        for (WsfScript script : scripts) {
            File file = new File(dir.toFile(), script.getName());
            try {
                FileUtils.write(file, script.getContent(), "UTF-8");
            } catch (IOException e) {
                log.error("文件写入失败失败", e);
                throw new ServiceException("文件写入失败");
            }
        }
        String msg = validator.validate(dir.resolve("setup.txt").toAbsolutePath().toString());
        FileUtils.deleteQuietly(dir.toFile());
        return msg;
    }

}
