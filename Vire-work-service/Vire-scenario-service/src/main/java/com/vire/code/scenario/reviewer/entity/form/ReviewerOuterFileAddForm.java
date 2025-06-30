package com.vire.code.scenario.reviewer.entity.form;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class ReviewerOuterFileAddForm {
    private String name;
    private MultipartFile file;

    private String fileType;
}
