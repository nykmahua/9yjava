package com.vire.code.scenario.module.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import com.vire.code.base.utils.ExecUtil;
import com.vire.code.base.utils.ParallelUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.config.VcsConfig;
import com.vire.code.scenario.module.utils.LocalCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import dm.jdbc.util.StringUtil;
import lombok.Data;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.tools.zip.ZipEntry;
import org.eclipse.jgit.api.*;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.*;
import org.eclipse.jgit.merge.MergeStrategy;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.transport.RefSpec;
import org.eclipse.jgit.transport.URIish;
import org.eclipse.jgit.treewalk.TreeWalk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.Future;
import java.util.zip.ZipOutputStream;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/16 9:41
 */
@Slf4j
@Service
public class VcsService {

    static {
        ArchiveCommand.registerFormat("zip", new ArchiveCommand.Format<Closeable>() {
            @Override
            public Closeable createArchiveOutputStream(OutputStream outputStream) throws IOException {
                return new ZipOutputStream(outputStream);
            }

//            @Override
//            public Closeable createArchiveOutputStream(OutputStream outputStream, Map<String, Object> o) throws IOException {
//                return new ZipOutputStream(outputStream);
//            }
//
//            @Override
//            public void putEntry(Closeable closeable, ObjectId tree, String s, FileMode mode, ObjectLoader objectLoader) throws IOException {
//                ZipOutputStream zipOutputStream = (ZipOutputStream) closeable;
//                zipOutputStream.putNextEntry(new ZipEntry(s));
//                IoUtil.copy(objectLoader.openStream(), zipOutputStream);
//            }

            @Override
            public Closeable createArchiveOutputStream(OutputStream outputStream, Map<String, Object> o) throws IOException {
                return new ZipOutputStream(outputStream);
            }

            @Override
            public void putEntry(Closeable closeable, ObjectId tree, String s, FileMode mode, ObjectLoader objectLoader) throws IOException {
                ZipOutputStream zipOutputStream = (ZipOutputStream) closeable;
                zipOutputStream.putNextEntry(new ZipEntry(s));
                IoUtil.copy(objectLoader.openStream(), zipOutputStream);
            }

            @Override
            public Iterable<String> suffixes() {
                return null;
            }
        });
    }

    @Autowired
    private VcsConfig vcsConfig;

    private static final boolean existGitInEnv;

    static {
        existGitInEnv = existGitInEnv();
    }


    /**
     * 创建远程仓库
     *
     * @param repositoryName 仓库名称
     * @return 远程仓库地址
     */
    public String createRemoteRepository(String repositoryName) {
        Boolean local = vcsConfig.getLocal();
        if (Objects.nonNull(local) && local) {
            // 暂时用本地模式进行处理
            String repositoryDirPrefix = vcsConfig.getDir();
            String repositoryDir = Paths.get(repositoryDirPrefix, repositoryName + ".git").toAbsolutePath().toString();
            Git ignored = null;
            try {
                ignored = Git.init().setDirectory(new File(repositoryDir)).setBare(true).call();
                return repositoryDir;
            } catch (GitAPIException e) {
                log.error("本地模式, 创建远程仓库异常, {}", e.getMessage());
                throw new ServiceException("创建远程仓库失败");
            } finally {
                if (Objects.nonNull(ignored)) {
                    ignored.close();
                }
            }
        }
        throw new ServiceException("暂不支持");
    }

    public void removeRemoteRepository(String repositoryName) {
        Boolean local = vcsConfig.getLocal();
        if (Objects.nonNull(local) && local) {
            // 暂时用本地模式进行处理
            String repositoryDirPrefix = vcsConfig.getDir();
            String repositoryDir = Paths.get(repositoryDirPrefix, repositoryName + ".git").toAbsolutePath().toString();
            try {
                FileUtil.del(new File(repositoryDir));
                return;
            } catch (Exception e) {
                throw new ServiceException("删除远程仓库失败");
            }
        }
        throw new ServiceException("暂不支持");
    }

    /**
     * 初始化：从远程克隆代码至本地, 提交一个空commit
     *
     * @param repositoryName
     * @param localDir
     */
    public String init(String repositoryName, String localDir) {
        Boolean local = vcsConfig.getLocal();
        if (Objects.nonNull(local) && local) {
            // 暂时用本地模式进行处理
            String repositoryDirPrefix = vcsConfig.getDir();
            String repositoryDir = Paths.get(repositoryDirPrefix, repositoryName + ".git").toAbsolutePath().toString();
            Git git = null;
            try {
                git = Git.init().setDirectory(new File(localDir)).call();

                String remoteName = "origin";
                String branch = "master";
                String remoteUrl = new URIish(repositoryDir).toString();

                StoredConfig config = git.getRepository().getConfig();
                config.setString("remote", remoteName, "url", remoteUrl);
                config.setString("remote", remoteName, "fetch", "+refs/heads/*:refs/remotes/origin/*");
                String remoteBranch = "refs/heads/" + branch;
                config.setString("branch", branch, "remote", remoteName);
                config.setString("branch", branch, "merge", remoteBranch);
                config.setString("user", null, "name", "system");
                config.setString("user", null, "email", "system@vire.com");
                config.save();

                // 创建一个空提交
                String commitHash = git.commit().setMessage("empty commit").setAll(true).call().getName();
                git.push().call();
                return commitHash;
            } catch (IOException | GitAPIException | URISyntaxException e) {
                log.error("本地模式, 初始化本地仓库异常, {}", e.getMessage());
                throw new ServiceException("初始化本地仓库失败");
            } finally {
                if (Objects.nonNull(git)) {
                    git.close();
                }
            }
        }
        throw new ServiceException("暂不支持");
    }

    /**
     * 获取当前最新的commitID
     *
     * @param localDir
     * @return
     */
    public String currentHeadCommitHash(String localDir) {
        Git git = null;
        try {
            git = Git.open(new File(localDir));
            git.pull().call();
            return git.getRepository().resolve("HEAD" + "^{commit}").getName();
        } catch (IOException | GitAPIException e) {
            log.error("更新本地仓库异常, {}", e.getMessage());
            throw new ServiceException("更新本地仓库失败");
        } finally {
            if (Objects.nonNull(git)) {
                git.close();
            }
        }
    }


    public void initPull(String repositoryName, String localDir) {
        Boolean local = vcsConfig.getLocal();
        if (Objects.nonNull(local) && local) {
            // 暂时用本地模式进行处理
            String repositoryDirPrefix = vcsConfig.getDir();
            String repositoryDir = Paths.get(repositoryDirPrefix, repositoryName + ".git").toAbsolutePath().toString();
            Git git = null;
            try {
                git = Git.init().setDirectory(new File(localDir)).call();
                String remoteUrl = new URIish(repositoryDir).toString();
                String remoteName = "origin";
                String branch = "master";
                StoredConfig config = git.getRepository().getConfig();
                config.setString("remote", remoteName, "url", remoteUrl);
                config.setString("remote", remoteName, "fetch", "+refs/heads/*:refs/remotes/origin/*");
                String remoteBranch = "refs/heads/" + branch;
                config.setString("branch", branch, "remote", remoteName);
                config.setString("branch", branch, "merge", remoteBranch);
                config.setString("user", null, "name", "system");
                config.setString("user", null, "email", "system@vire.com");
                config.save();

                git.pull().call();
                return;
            } catch (IOException | GitAPIException | URISyntaxException e) {
                log.error("本地模式, 初始化本地仓库异常, {}", e.getMessage());
                throw new ServiceException("初始化本地仓库失败");
            } finally {
                if (Objects.nonNull(git)) {
                    git.close();
                }
            }
        }
        throw new ServiceException("暂不支持");
    }

    /**
     * 从远程拉取主分支，切换至指定分支，（不存在则并从指定的commit建立新的分支）
     * 在远程仓库中建立该分支
     *
     * @param repositoryName
     * @param commitHash
     * @param branchName
     * @param localDir
     */
    @SneakyThrows
    public void initAndCheckOutBranchOnCertainCommit(String repositoryName, String commitHash, String branchName, String localDir) {
        Boolean local = vcsConfig.getLocal();
        if (Objects.nonNull(local) && local) {
            // 暂时用本地模式进行处理
            String repositoryDirPrefix = vcsConfig.getDir();
            String repositoryDir = Paths.get(repositoryDirPrefix, repositoryName + ".git").toAbsolutePath().toString();
            Git git = null;
            try {
                git = Git.init().setDirectory(new File(localDir)).call();
                String remoteUrl = new URIish(repositoryDir).toString();
                String remoteName = "origin";
                String branch = "master";

                StoredConfig config = git.getRepository().getConfig();
                config.setString("remote", remoteName, "url", remoteUrl);
                config.setString("remote", remoteName, "fetch", "+refs/heads/*:refs/remotes/origin/*");

                config.setString("branch", branch, "remote", remoteName);
                config.setString("branch", branch, "merge", "refs/heads/" + branch);

                config.setString("user", null, "name", "system");
                config.setString("user", null, "email", "system@vire.com");
                config.save();

                // 拉取远程主分支
                if (existGitInEnv) {
                    ExecUtil.execNormalExit(new String[]{"git", "pull"}, null, new File(localDir), 60, "git pull", null);
                } else {
                    git.pull().call();
                }
                if (existRemoteBranch(git, branchName)) {
                    git.branchCreate().setStartPoint("refs/remotes/origin/" + branchName)
                            .setUpstreamMode(CreateBranchCommand.SetupUpstreamMode.SET_UPSTREAM)
                            .setName(branchName).call();
                    if (existGitInEnv) {
                        ExecUtil.execNormalExit(new String[]{"git", "checkout", branchName}, null, new File(localDir), 60, "git checkout", null);
                    } else {
                        git.checkout().setName(branchName).call();
                    }
                } else {
                    git.checkout().setCreateBranch(true).setName(branchName).setStartPoint(commitHash).call();
                    config.setString("branch", branchName, "remote", remoteName);
                    config.setString("branch", branchName, "merge", "refs/heads/" + branchName);
                    config.save();
                    if (existGitInEnv) {
                        ExecUtil.execNormalExit(new String[]{"git", "push", "-f", "origin", branchName}, null, new File(localDir), 60, "git push", null);
                    } else {
                        git.push().setForce(true).call();
                    }
                }
//                git.status().call();
                return;
            } catch (IOException | GitAPIException | URISyntaxException e) {
                try {
                    // 将localDir清空
                    FileUtil.clean(localDir);
                } catch (Exception ignore) {

                }
                log.error("本地模式, 初始化本地仓库异常, {}", e.getMessage());
                throw new ServiceException("初始化本地仓库失败");
            } finally {
                if (Objects.nonNull(git)) {
                    git.close();
                }
            }
        }
        throw new ServiceException("暂不支持");
    }

    private boolean existRemoteBranch(Git git, String branchName) {
        try {
            String remoteBranchTmp = "refs/heads/" + branchName;
            Collection<Ref> list = git.lsRemote().setRemote("origin").setHeads(true).call();
            if (CollectionUtil.isNotEmpty(list)) {
                for (Ref ref : list) {
                    if (ref.getName().equals(remoteBranchTmp)) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            throw new ServiceException("检查远程分支是否存在失败");
        }
    }

    public void update(String localDir) {
        Git git = null;
        try {
            git = Git.open(new File(localDir));
            git.pull().call();
        } catch (IOException | GitAPIException e) {
            log.error("本地模式, 更新本地仓库异常, {}", e.getMessage());
            throw new ServiceException("更新本地仓库失败");
        } finally {
            if (Objects.nonNull(git)) {
                git.close();
            }
        }
    }

    public void copy(String localDir, String commitHash, String targetLocalPath) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        Git git = null;

        try {
            git = Git.open(new File(localDir));
            ObjectId tree = ObjectId.fromString(commitHash);
            TreeWalk walk = new TreeWalk(git.getRepository());
            MutableObjectId idBuf = new MutableObjectId();
            ObjectReader reader = walk.getObjectReader();
            RevWalk rw = new RevWalk(walk.getObjectReader());
            walk.reset(rw.parseTree(tree));
            walk.setRecursive(true);

            Path targetPath = Paths.get(targetLocalPath);

            List<Future<Void>> futureList = new ArrayList<>();
            while (walk.next()) {
                String name = walk.getPathString();
                FileMode mode = walk.getFileMode(0);
                if (mode != FileMode.TREE) {
                    walk.getObjectId(idBuf, 0);
                    File file = targetPath.resolve(name).toFile();
                    ObjectStream objectStream = reader.open(idBuf).openStream();
                    Future<Void> future = ParallelUtil.submit(() -> {
                        FileUtil.writeFromStream(objectStream, file);
                        return null;
                    });
                    futureList.add(future);
                }
            }
            ParallelUtil.awaitAll(futureList);
        } catch (IOException e) {
            log.error("本地模式, 复制仓库异常", e);
            throw new ServiceException("复制仓库失败");
        } finally {
            if (Objects.nonNull(git)) {
                git.close();
            }
        }
        stopWatch.stop();
        log.info("复制仓库文件耗时：{}", stopWatch.getTotalTimeSeconds());
    }

    public void rollBackLastCommit(String localDir) {
        Git git = null;
        try {
            git = Git.open(new File(localDir));
            // 回退上一次
            git.reset().setMode(ResetCommand.ResetType.HARD).setRef("HEAD^1").call();
            git.push().setForce(true).call();
            git.clean().setCleanDirectories(true).call();
        } catch (Exception e) {
            log.error("本地模式, 回滚异常, {}", e.getMessage());
            throw new ServiceException("回滚失败");
        } finally {
            if (Objects.nonNull(git)) {
                git.close();
            }
        }
    }

    public void resetHead(String localDir) {
        Git git = null;
        try {
            // 进行一次提交
            git = Git.open(new File(localDir));

            // 回退上一次
            git.reset().setMode(ResetCommand.ResetType.HARD).setRef("HEAD").call();
            git.clean().setCleanDirectories(true).call();
        } catch (Exception e) {
            log.error("本地模式, 回滚异常, {}", e.getMessage());
            throw new ServiceException("回滚失败");
        } finally {
            if (Objects.nonNull(git)) {
                git.close();
            }
        }
    }

    public void resetLastCommit(String localDir) {
        Git git = null;
        try {
            // 进行一次提交
            git = Git.open(new File(localDir));

            // 回退上一次
            git.reset().setMode(ResetCommand.ResetType.HARD).setRef("HEAD^1").call();
            git.clean().setCleanDirectories(true).call();
        } catch (Exception e) {
            log.error("本地模式, 回滚异常, {}", e.getMessage());
            throw new ServiceException("回滚失败");
        } finally {
            if (Objects.nonNull(git)) {
                git.close();
            }
        }
    }

    /**
     * 在当前版本下进行提交不建立新分支
     *
     * @param localDir
     * @param commitMsg
     * @return
     */
    public String commit(String localDir, String commitMsg) {
        boolean commit = false;
        boolean push = false;
        Git git = null;
        try {
            git = Git.open(new File(localDir));
            RevCommit revCommit = commitOnly(commitMsg, git);
            commit = true;
            git.push().call();
            push = true;
            return revCommit.getName();
        } catch (Exception e) {
            log.error("本地模式, 提交远程仓库异常, 进行回滚", e);
            if (commit) {
                if (push) {
                    // 已commit,未push, 则回退至上次commit并同步远程
                    try {
                        rollBackLastCommit(localDir);
                    } catch (Exception ignore) {
                    }
                } else {
                    // 已commit,未push, 则回退至上次commit
                    try {
                        resetLastCommit(localDir);
                    } catch (Exception ignore) {

                    }
                }
            } else {
                // 没提交成功，则将当前的变更去掉
                try {
                    resetHead(localDir);
                } catch (Exception ignore) {

                }
            }
            throw new ServiceException("提交远程仓库失败");
        } finally {
            if (Objects.nonNull(git)) {
                git.close();
            }
        }
    }

    private static RevCommit commitOnly(String commitMsg, Git git) throws GitAPIException {
        Status call = git.status().call();
        Set<String> addCalls = new HashSet<>();
        if (CollectionUtil.isNotEmpty(call.getAdded())) {
            addCalls.addAll(call.getAdded());
        }
        if (CollectionUtil.isNotEmpty(call.getModified())) {
            addCalls.addAll(call.getModified());
        }
        if (CollectionUtil.isNotEmpty(call.getChanged())) {
            addCalls.addAll(call.getChanged());
        }
        if (CollectionUtil.isNotEmpty(call.getUntracked())) {
            addCalls.addAll(call.getUntracked());
        }
        if (CollectionUtil.isNotEmpty(addCalls)) {
            AddCommand add = git.add();
            addCalls.forEach(add::addFilepattern);
            add.call();
        }

        Set<String> deleted = new HashSet<>();
        if (CollectionUtil.isNotEmpty(call.getRemoved())) {
            deleted.addAll(call.getRemoved());
        }
        if (CollectionUtil.isNotEmpty(call.getMissing())) {
            deleted.addAll(call.getMissing());
        }
        if (CollectionUtil.isNotEmpty(deleted)) {
            RmCommand rm = git.rm();
            deleted.forEach(rm::addFilepattern);
            rm.call();
        }

        return git.commit().setMessage(commitMsg).call();
    }

    public void pullAndPush(String localDir, String commitMsg) {
        boolean commit = false;
        Git git = null;
        try {
            git = Git.open(new File(localDir));
            Status call = git.status().call();
            Set<String> addCalls = new HashSet<>();
            if (CollectionUtil.isNotEmpty(call.getAdded())) {
                addCalls.addAll(call.getAdded());
            }
            if (CollectionUtil.isNotEmpty(call.getModified())) {
                addCalls.addAll(call.getModified());
            }
            if (CollectionUtil.isNotEmpty(call.getChanged())) {
                addCalls.addAll(call.getChanged());
            }
            if (CollectionUtil.isNotEmpty(call.getUntracked())) {
                addCalls.addAll(call.getUntracked());
            }

            if (CollectionUtil.isNotEmpty(addCalls)) {
                AddCommand add = git.add();
                addCalls.forEach(add::addFilepattern);
                add.call();
            }

            Set<String> deleted = new HashSet<>();
            if (CollectionUtil.isNotEmpty(call.getRemoved())) {
                deleted.addAll(call.getRemoved());
            }
            if (CollectionUtil.isNotEmpty(call.getMissing())) {
                deleted.addAll(call.getMissing());
            }
            if (CollectionUtil.isNotEmpty(deleted)) {
                RmCommand rm = git.rm();
                deleted.forEach(rm::addFilepattern);
                rm.call();
            }

            boolean changed = CollectionUtil.isNotEmpty(addCalls) || CollectionUtil.isNotEmpty(deleted);
            if (changed) {
                // 拉取更新，遇到冲突时以远程为主
                git.fetch().call();
                RevCommit revCommit = git.commit().setMessage(commitMsg).call();
                commit = true;
                git.merge().include(revCommit).setStrategy(MergeStrategy.THEIRS).call();
                git.push().setForce(true).call();
            } else {
                git.pull().call();
            }
        } catch (Exception e) {
            log.error("本地模式, 提交远程仓库异常, 进行回滚", e);
            if (commit) {
                try {
                    resetLastCommit(localDir);
                } catch (Exception ignore) {

                }
            } else {
                // 没提交成功，则将当前的变更去掉
                try {
                    resetHead(localDir);
                } catch (Exception ignore) {

                }
            }
            throw new ServiceException("提交远程仓库失败");
        } finally {
            if (Objects.nonNull(git)) {
                git.close();
            }
        }
    }

    public void deleteRemoteBranch(String repositoryName, String branchNamePrefix) {
        Boolean local = vcsConfig.getLocal();
        if (Objects.nonNull(local) && local) {
            String randomDir = LocalCacheUtil.genModelCommonCacheRandomPath("DeleteRemoteBranch");
            initPull(repositoryName, randomDir);

            Git git = null;
            try {
                git = Git.open(new File(randomDir));
                Collection<Ref> list = git.lsRemote().setRemote("origin").setHeads(true).call();
                List<String> deleteRemoteBranchName = new ArrayList<>();
                if (CollectionUtil.isNotEmpty(list)) {
                    for (Ref ref : list) {
                        if (ref.getName().startsWith("refs/heads/" + branchNamePrefix)) {
                            deleteRemoteBranchName.add("refs/remotes/origin/" + ref.getName().substring("refs/heads/".length()));
                        }
                    }
                }
                if (CollectionUtil.isNotEmpty(deleteRemoteBranchName)) {
                    PushCommand pushCommand = git.push().setRemote("origin");
                    for (String deleteRemoteName : deleteRemoteBranchName) {
                        pushCommand.add(deleteRemoteName);
                    }
                    pushCommand.setForce(true).call();
                }
                return;
            } catch (IOException | GitAPIException e) {
                log.error("删除远程分支异常, {}", e.getMessage());
                throw new ServiceException("删除远程分支失败");
            } finally {
                if (Objects.nonNull(git)) {
                    git.close();
                }

                try {
                    com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(Paths.get(randomDir));
                } catch (Exception ignore) {

                }
            }
        }
        throw new ServiceException("暂不支持");
    }

    /**
     * 将libraryPath模型库的当前分支都推送至指定的远程分支
     */
    public void createRemoteBranch(String localDirPath, Long newScenarioId) {
        String randomDir = LocalCacheUtil.genModelCommonCacheRandomPath("CreateRemoteBranch");
        // 将localDirPath拷贝一份，在新的一份上进行提交
        FileUtil.copyContent(FileUtil.file(localDirPath), FileUtil.file(randomDir), true);

        Git git = null;
        try {
            git = Git.open(new File(randomDir));
            commitOnly("想定另存", git);
            // 推送至指定远程分支
            StoredConfig config = git.getRepository().getConfig();
            String currentBranch = currentBranchName(git);
            String[] split = currentBranch.split("-");
            String versionId = split[split.length - 1];
            String targetRemoteBranchName = ScenarioCacheUtil.genScenarioRemoteBranchName(newScenarioId, Long.parseLong(versionId));
            String remoteName = "origin";
            config.setString("branch", currentBranch, "remote", remoteName);
            config.setString("branch", currentBranch, "merge", "refs/heads/" + targetRemoteBranchName);
            config.save();
            git.push()
                    .setRefSpecs(new RefSpec(currentBranch + ":refs/heads/" + targetRemoteBranchName))
                    .setForce(true).call();
        } catch (IOException | GitAPIException e) {
            log.error("创建远程分支异常, {}", e.getMessage());
            throw new ServiceException("创建远程分支失败");
        } finally {
            if (Objects.nonNull(git)) {
                git.close();
            }
            try {
                com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(Paths.get(randomDir));
            } catch (Exception ignore) {

            }
        }
    }

    public void createRemoteBranch(String repositoryName, String originRemoteBranch, String targetRemoteBranchName) {
        String randomDir = LocalCacheUtil.genModelCommonCacheRandomPath("CreateRemoteBranch");
        initAndCheckOutBranchOnCertainCommit(repositoryName, "HEAD", originRemoteBranch, randomDir);

        Git git = null;
        try {
            git = Git.open(new File(randomDir));
            commitOnly("想定另存", git);
            // 推送至指定远程分支
            StoredConfig config = git.getRepository().getConfig();
            String remoteName = "origin";
            config.setString("branch", originRemoteBranch, "remote", remoteName);
            config.setString("branch", originRemoteBranch, "merge", "refs/heads/" + targetRemoteBranchName);
            config.save();
            git.push().setRefSpecs(new RefSpec(originRemoteBranch + ":refs/heads/" + targetRemoteBranchName)).setForce(true).call();
        } catch (IOException | GitAPIException e) {
            log.error("创建远程分支异常, {}", e.getMessage());
            throw new ServiceException("创建远程分支失败");
        } finally {
            if (Objects.nonNull(git)) {
                git.close();
            }
            try {
                com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(Paths.get(randomDir));
            } catch (Exception ignore) {

            }
        }
    }

    /**
     * 当前分支
     *
     * @param git
     * @return
     * @throws IOException
     */
    private String currentBranchName(Git git) throws IOException {
        Ref ref = git.getRepository().findRef("HEAD");
        String name = ref.getLeaf().getName();
        String[] split = name.split("/");
        return split[split.length - 1];
    }

    /**
     * 重置当前目录至指定commitHash
     *
     * @param localDir
     * @param commitHash
     */
    public void reset(String localDir, String commitHash) {
        Git git = null;
        try {
            git = Git.open(new File(localDir));
            git.reset().setRef(commitHash).setMode(ResetCommand.ResetType.HARD).call();
            git.push().setForce(true).call();
        } catch (IOException | GitAPIException e) {
            log.error("初始化本地仓库异常, {}", e.getMessage());
            throw new ServiceException("初始化本地仓库失败");
        } finally {
            if (Objects.nonNull(git)) {
                git.close();
            }
        }
    }

    /**
     * 浅克隆远程仓库
     *
     * @param remoteRepositoryUrl
     * @param accessToken
     * @param branch
     * @return 本地仓库目录
     */
    public RepositoryInfo cloneShallowRemoteRepositoryToLocal(String remoteRepositoryUrl, String accessToken, String branch, String sudDir) {

        String remoteUri;
        if (remoteRepositoryUrl.startsWith("http")) {
            // 假定指定的是https:
            int i = remoteRepositoryUrl.indexOf(":");
            remoteUri = remoteRepositoryUrl.substring(0, i + 3) + "auth2:" + accessToken + "@" + remoteRepositoryUrl.substring(i + 3);
        } else {
            throw new ServiceException("远程仓库暂不支持非HTTP/HTTPS的连接方式");
        }
        String dir = LocalCacheUtil.genModelCommonCacheRandomPath("CloneRemoteRepository");
        Path path = Paths.get(dir);

        String title = "克隆远程仓库:" + remoteUri + "===" + sudDir + "======";

        RepositoryInfo repositoryInfo = new RepositoryInfo();
        log.debug("开始拉取远程仓库, {}", remoteUri);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        boolean b = existGitInEnv();
        if (b) {
            try {
                File exeDir = new File(".");
                // 走Git原生指令
                String cloneCommandPattern = "git clone --filter=blob:none --no-checkout --depth=1 -b %s %s %s";
                String cloneCommand = String.format(cloneCommandPattern, branch, remoteUri, dir.replace("\\", "\\\\"));
                int exitCode = ExecUtil.exec(cloneCommand, null, exeDir, 1 * 60, title + " " + cloneCommand, null);
                if (exitCode != 0) {
                    throw new ServiceException("克隆远程仓库异常");
                }
                exeDir = new File(dir);
                if (StringUtil.isNotEmpty(sudDir)) {
                    String sparseCheckoutInitCommand = "git sparse-checkout init --cone";
                    exitCode = ExecUtil.exec(sparseCheckoutInitCommand, null, exeDir, 5, title + " " + sparseCheckoutInitCommand, null);
                    if (exitCode != 0) {
                        throw new ServiceException("克隆远程仓库异常");
                    }

                    String sparseCheckoutSubDirCommandPattern = "git sparse-checkout set %s";
                    String sparseCheckoutSubDirCommand = String.format(sparseCheckoutSubDirCommandPattern, sudDir);
                    exitCode = ExecUtil.exec(sparseCheckoutSubDirCommand, null, exeDir, 5, title + " " + sparseCheckoutSubDirCommand, null);
                    if (exitCode != 0) {
                        throw new ServiceException("克隆远程仓库异常");
                    }
                }

                String configCommand = "git config --local core.longpaths true";
                exitCode = ExecUtil.exec(configCommand, null, exeDir, 5 * 60, title + " " + configCommand, null);
                if (exitCode != 0) {
                    throw new ServiceException("克隆远程仓库异常");
                }

                String checkoutCommand = "git checkout";
                exitCode = ExecUtil.exec(checkoutCommand, null, exeDir, 5 * 60, title + " " + checkoutCommand, null);
                if (exitCode != 0) {
                    throw new ServiceException("克隆远程仓库异常");
                }
                repositoryInfo.setDir(dir);
                repositoryInfo.setCommitHash(currentHeadCommitHash(dir));
            } catch (Exception e) {
                log.error("克隆远程仓库失败", e);
                try {
                    com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(path);
                } catch (Exception exception) {
                    log.error("删除克隆仓库目录失败", exception);
                }
                throw new ServiceException("克隆远程仓库失败");
            }
        } else {
            //noinspection EmptyTryBlock
            try (Git ignored = Git.cloneRepository()
                    .setURI(remoteUri)
                    .setBranch(branch)
                    .setDepth(1)
                    .setBare(true)
                    .setNoCheckout(true)
                    .setDirectory(path.toFile())
                    .call();) {
                repositoryInfo.setDir(dir);
                repositoryInfo.setCommitHash(currentHeadCommitHash(dir));
            } catch (GitAPIException e) {
                log.error("克隆远程仓库失败", e);
                try {
                    com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(path);
                } catch (Exception exception) {
                    log.error("删除克隆仓库目录失败", exception);
                }
                throw new ServiceException("克隆远程仓库失败");
            }
        }

        // 清除.git目录
        com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(Paths.get(dir, ".git"));
        stopWatch.stop();
        log.debug("结束拉取远程仓库, {}, 耗时:{}", remoteUri, stopWatch.getTotalTimeSeconds());
        return repositoryInfo;
    }

    public List<String> getRemoteRepositoryBranch(String remoteRepositoryUrl, String accessToken) {
        String remoteUri;
        if (remoteRepositoryUrl.startsWith("http")) {
            // 假定指定的是https:
            int i = remoteRepositoryUrl.indexOf(":");
            remoteUri = remoteRepositoryUrl.substring(0, i + 3) + "auth2:" + accessToken + "@" + remoteRepositoryUrl.substring(i + 3);
        } else {
            throw new ServiceException("远程仓库暂不支持非HTTP/HTTPS的连接方式");
        }
        List<String> branches = new ArrayList<>();
        try {
            Collection<Ref> call = Git.lsRemoteRepository().setRemote(remoteUri).call();
            for (Ref ref : call) {
                if (ref instanceof ObjectIdRef) {
                    String[] split = ref.getName().split("/");
                    branches.add(split[split.length - 1]);
                }
            }
        } catch (GitAPIException e) {
            log.error("获取远程仓库分支列表异常", e);
            throw new ServiceException("远程仓库不可用, 请检查地址和令牌是否填写正确");
        }

        return branches;
    }

    public boolean existInCommit(String localDirPath, String commitHash, String filePath) {
        if (existGitInEnv) {
            return existInCommitGIT(localDirPath, commitHash, filePath);
        }
        return existInCommitJGIT(localDirPath, commitHash, filePath);
    }

    private boolean existInCommitGIT(String localDirPath, String commitHash, String filePath) {
        String cmd = String.format("git cat-file -e %s:%s", commitHash, filePath);
        int exitCode;
        try {
            exitCode = ExecUtil.exec(cmd, null, new File(localDirPath), 50, "existInCommit", null);
        } catch (IOException e) {
            log.error("Git 命令执行失败", e);
            throw new ServiceException("Git 命令执行失败");
        }
        return exitCode == 0;
    }

    private boolean existInCommitJGIT(String localDirPath, String commitHash, String filePath) {
        return false;
    }

    public void rollbackSingleFile(String localDirPath, String commitHash, String filePath) {
        if (existGitInEnv) {
            rollbackSingleFileGIT(localDirPath, commitHash, filePath);
        }
        rollbackSingleFileJGIT(localDirPath, commitHash, filePath);
    }

    private void rollbackSingleFileGIT(String localDirPath, String commitHash, String filePath) {
        String cmd = String.format("git checkout %s -- %s", commitHash, filePath);
        try {
            ExecUtil.exec(cmd, null, new File(localDirPath), 50, "rollbackSingleFile", null);
        } catch (IOException e) {
            log.error("Git 命令执行失败", e);
            throw new ServiceException("Git 命令执行失败");
        }
    }

    private void rollbackSingleFileJGIT(String localDirPath, String commitHash, String filePath) {

    }

    @Data
    public static class RepositoryInfo {
        private String commitHash;
        private String dir;
    }

    private static boolean existGitInEnv() {
        boolean exists = false;
        try {
            int code = ExecUtil.exec("git --version", null, new File("."), 50, "获取Git版本", null);
            exists = code == 0;
        } catch (Exception ignore) {

        }
        return exists;
    }

    public static void main(String[] args) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        VcsService vcsService = new VcsService();
        VcsConfig vcsConfig = new VcsConfig();
        vcsConfig.setLocal(true);
        vcsConfig.setDir("D:\\workspace_lhr\\soft\\dasim_cloud_2025R1_common\\services\\server\\engine\\EWX\\git-repository");
        vcsService.vcsConfig = vcsConfig;
        String localDir = "D:\\workspace_lhr\\tmp\\5";
        vcsService.initAndCheckOutBranchOnCertainCommit("f3fe29aa12c8467092d9bbfb54d65d41", "7c3f7e7", "tst", localDir);

        stopWatch.stop();
        System.out.println(stopWatch.prettyPrint());
    }
}
