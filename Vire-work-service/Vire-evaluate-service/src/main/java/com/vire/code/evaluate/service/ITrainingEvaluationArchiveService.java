package com.vire.code.evaluate.service;

import com.vire.code.evaluate.entity.form.IndicatorSystemTaskExportRequest;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface ITrainingEvaluationArchiveService {

    void exportArchive(IndicatorSystemTaskExportRequest request, HttpServletResponse response);

    List<Long> importArchive(MultipartFile file);
}
