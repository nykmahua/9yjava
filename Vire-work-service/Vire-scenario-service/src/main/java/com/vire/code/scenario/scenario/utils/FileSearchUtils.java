package com.vire.code.scenario.scenario.utils;

import com.vire.code.scenario.scenario.entity.vo.FileTreeVo;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class FileSearchUtils {

    public static List<FileTreeVo> search(String rootPath,List<FileTreeVo> children,String keyword) {
        if (StringUtils.isBlank(keyword)) {
            return children;
        }
        return doSearch(rootPath,children,keyword);
    }

    private static List<FileTreeVo> doSearch(String rootPath,List<FileTreeVo> nodes, String keyword) {
        List<FileTreeVo> result = new ArrayList<>();
        if (nodes == null || nodes.isEmpty()) {
            return result;
        }

        String lowerKeyWord = keyword.toLowerCase();
        for (FileTreeVo node : nodes) {
           // 递归过滤子节点.
            List<FileTreeVo> filteredChildren = doSearch(rootPath, node.getChildren(), keyword);
            // 判断当前文件是否匹配
            boolean selfMatch = false;
            if (!node.getIsDir()) {
                // 文件名不区分大小写匹配
                boolean nameMatch = node.getName() != null && node.getName().toLowerCase().contains(lowerKeyWord);
                // 文件内容不区分大小写匹配
                boolean contentMatch = false;
                if (node.getName() != null) {
                    File file = new File(rootPath,node.getPath());
                    contentMatch = containsKeyword(file,lowerKeyWord);
                }
                selfMatch = nameMatch || contentMatch;
            }
            if (selfMatch || !filteredChildren.isEmpty()) {
                FileTreeVo copy = new FileTreeVo();
                copy.setName(node.getName());
                copy.setPath(node.getPath());
                copy.setIsDir(node.getIsDir());
                copy.setChildren(filteredChildren);
                result.add(copy);
            }
        }
        return result;
    }

    private static boolean containsKeyword(File file, String lowerKeyword) {
        if (file == null || !file.exists() || file.isDirectory() || !file.isFile()) {
            return false;
        }
        try {
            return Files.lines(file.toPath(), StandardCharsets.UTF_8)
                    .map(String::toLowerCase)
                    .anyMatch(line -> line.contains(lowerKeyword));
        } catch (Exception e) {
            return false;
        }
    }
}
