package com.vire.code.scenario.module.utils;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.InitCommand;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.revwalk.RevCommit;

import java.io.File;
import java.io.IOException;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/16 9:39
 */
public class GitUtil {

    public static void main(String[] args) throws GitAPIException, IOException {
//        InitCommand init = Git.init();
//        init.setBare(true);
//        init.setDirectory(new File("D:\\workspace_lhr\\tmp\\git-repository\\xxxx.git"));
//        Git call = init.call();

        Git open = Git.open(new File("D:\\workspace_lhr\\tmp\\client\\project"));
        RevCommit next = open.log().setMaxCount(1).call().iterator().next();
        System.out.println();
    }
}
