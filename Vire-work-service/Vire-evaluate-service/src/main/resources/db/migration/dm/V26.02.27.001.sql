SET IDENTITY_INSERT EE_OPERATOR_INFO ON;
INSERT INTO "EE_OPERATOR_INFO"("ID","NAME","TYPE","DATA","DESCRIPTION") VALUES(17,'乘1算子',2,'{"dataVariables":[{"name":"a"}],"script":"# main函数为算子入口\n\ndef main(a):\n    return a;\n    #代码"}','返回数据本身');
SET IDENTITY_INSERT EE_OPERATOR_INFO OFF;