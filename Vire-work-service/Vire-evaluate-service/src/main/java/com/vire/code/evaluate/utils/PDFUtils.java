package com.vire.code.evaluate.utils;

import com.aspose.words.Document;
import com.aspose.words.SaveFormat;
import com.vire.code.base.utils.ResponseUtils;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

public class PDFUtils {

    public static void exportPDF(String fileName,XWPFDocument doc, HttpServletResponse response) throws Exception{
        ByteArrayOutputStream wordBao = new ByteArrayOutputStream();
        doc.write(wordBao);
        doc.close();

        ByteArrayOutputStream pdfBao = new ByteArrayOutputStream();
        try(ByteArrayInputStream wordBai = new ByteArrayInputStream(wordBao.toByteArray())) {
            Document asposeDoc = new Document(wordBai);
            asposeDoc.save(pdfBao, SaveFormat.PDF);
        }

        ResponseUtils.downloadResponseHeader(fileName,response);

        try (OutputStream os = response.getOutputStream()) {
            pdfBao.writeTo(os);
            os.flush();
        }
    }
}
