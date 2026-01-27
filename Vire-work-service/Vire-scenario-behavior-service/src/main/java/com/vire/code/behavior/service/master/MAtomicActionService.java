package com.vire.code.behavior.service.master;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.behavior.entity.model.model.MAtomicActionDo;
import com.vire.code.behavior.entity.resp.KVPair;
import com.vire.code.behavior.entity.vo.model.MAtomicActionParseVo;
import com.vire.code.behavior.entity.vo.model.MAtomicActionVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
* @author V
* @description 针对表【m_atomic_action(原子行为表)】的数据库操作Service
* @createDate 2024-12-04 10:22:44
*/
public interface MAtomicActionService extends IService<MAtomicActionDo> {

    void addOrUpdate(MAtomicActionVo vo);

    Page<MAtomicActionDo> pageMAutoAct(Integer currPage, Integer pageSize, Long moduleId);


    /**
     * 根据id删除原子行为以及文件
     * @param ids
     */
    void removeAct(List<Long> ids);

    /**
     * 解析最终拼接好的json，传入c++获取最终的txt文件
     * @param vo
     * @return
     */
    String parseLastJson(MAtomicActionParseVo vo);

    /**
     * 解析txt文件
     * @param file
     */
    JSONObject parseFile(MultipartFile file);

}
