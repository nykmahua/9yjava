package com.vire.code.scenario.module.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ZipUtil;
import com.sun.jna.Pointer;
import org.junit.Test;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ModelLibraryServiceImplTest {

    /**
     * 测试拉取模型库至本地, 存在localPath时: 应该拉取到指定的localPath中
     */
    @Test
    public void getModuleLibraryLocalPath() {

        String localPath = "D:\\workspace_lhr\\tmp\\test\\vire_model_lj_1";
        // localPath不为空, 只是文件不存在, 则路径使用以前的
        File oldFile = new File(localPath);
        String oldParentPath = oldFile.getParentFile().getAbsoluteFile().toString();
        File oldParentDir = FileUtil.file(oldParentPath);
        System.out.println("oldParentPath:" + oldParentPath);

        File file = new File("D:\\workspace_lhr\\EWX上云\\模型库\\vire_model_lj_withdb.zip");
        File unzip;
        try {
            unzip = ZipUtil.unzip(file, oldParentDir, Charset.forName("GBK"));
        } catch (Exception e) {
            unzip = ZipUtil.unzip(file, oldParentDir, StandardCharsets.UTF_8);
        }
        System.out.println("解压缩目录:" + unzip.getAbsolutePath());

        String[] list = oldParentDir.list();
        assert list != null;
        String rootName = list[0];
        String tmpFilePath = oldParentDir.getAbsolutePath() + "/" + rootName;
        String oldRootName = oldFile.getName();
        if (!rootName.equals(oldRootName)) {
            // 新的模型库本地目录与原记录的不一致, 进行重命名
            FileUtil.rename(new File(tmpFilePath), oldRootName, true);
        }
        System.out.println("处理完成");
    }




    @Test
    public void aa() throws IOException {
        FileReader fileReader = new FileReader("D:\\txb\\1st_one_on_one.evt");
        BufferedReader br = new BufferedReader(fileReader);
        String line = null;
//        String regex= "\\s+([^:]+):([^\\s]+)";
//        String regex= "(^|\\s+)(\\w+):\\s+(\\S+)";
        String regex= "(^|\\s+)(?!\\w+:)(\\w+):\\s+(\\S+)";
        Pattern pattern = Pattern.compile(regex);

        while ((line = br.readLine())!= null){
            Matcher matcher = pattern.matcher(line);
            while (matcher.find()){
                String key = matcher.group(2);
                String value = matcher.group(3);
                System.out.println("key: "+key +"   value: "+value);
            }
        }
        br.close();
        fileReader.close();

//        System.out.println(evtTest("23:51:02"));
    }

}