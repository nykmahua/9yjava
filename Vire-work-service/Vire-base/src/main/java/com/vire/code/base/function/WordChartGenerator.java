package com.vire.code.base.function;

import org.apache.poi.xwpf.usermodel.XWPFDocument;

import java.util.function.Consumer;

@FunctionalInterface
public interface WordChartGenerator extends Consumer<XWPFDocument> {
}
