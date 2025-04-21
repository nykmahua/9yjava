package com.vire.generator;

/**
 * sql字段转换工具
 *
 * @author tangfeihong
 * @date 2022/8/9 15:28
 */
public class MyFieldSqlFormatter {


    public static void main(String[] args) {
        FieldSqlFormatter sqlFormatter = FieldSqlFormatter.build();
        // 开启别名
        // sqlFormatter.enableAnotherName(Boolean.FALSE);
        sqlFormatter.enableAnotherName(Boolean.TRUE);
        // 忽略默认字段
        sqlFormatter.ignoreField(Boolean.TRUE);
        // 增加忽略字段
        // sqlFormatter.addIgnoreFields("");

        String fieldSql = "id\n" +
                "        , code, name, default_role, description, created_time, updated_time, created_by, updated_by";
        // 字段前缀
        String head = "r";

        sqlFormatter.fieldSqlFormat(fieldSql, head);
    }

}
