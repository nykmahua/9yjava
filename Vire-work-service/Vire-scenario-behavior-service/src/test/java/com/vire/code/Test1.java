package com.vire.code;

import com.vire.code.utils.MinioUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

@Slf4j
public class Test1 {




    public static void main(String[] args) {
        String json = "{\"nodeName\":\"IsCurTargetAlive\",\"nodeChineseName\":\"当前目标存活\",\"nodeDesc\":\"判断当前设定的主目标信息中包含的平台是否存活，如果平台是存活的或目标信息中不包含平台（目标仅包含地理位置信息），则返回Success，其余情况返回Failure\",\"fileName\":\"condition_IsCurTargetAlive.txt\",\"nodeType\":8,\"variables\":[]}";
        String s = json.replaceAll("condition_IsCurTargetAlive", "condition_IsCurTargetAlive_bak");
        System.out.println(s);
    }


}
