DELETE FROM EE_OPERATOR_INFO WHERE ID IN (1, 2, 3, 4, 5, 6, 7, 8, 9);

SET IDENTITY_INSERT EE_OPERATOR_INFO ON;
INSERT INTO "EE_OPERATOR_INFO"("ID","NAME","TYPE","DATA","DESCRIPTION") VALUES(1,'加法算子',2,'{"dataVariables":[{"name":"a"},{"name":"b"}],"script":"# main函数为算子入口\n\ndef main(a,b):\n    return a+b;"}','');
INSERT INTO "EE_OPERATOR_INFO"("ID","NAME","TYPE","DATA","DESCRIPTION") VALUES(2,'减法算子',2,'{"dataVariables":[{"name":"a"},{"name":"b"}],"script":"# main函数为算子入口\n\ndef main(a,b):\n    return a-b;"}','');
INSERT INTO "EE_OPERATOR_INFO"("ID","NAME","TYPE","DATA","DESCRIPTION") VALUES(3,'乘法算子',2,'{"dataVariables":[{"name":"a"},{"name":"b"}],"script":"# main函数为算子入口\n\ndef main(a,b):\n    return a*b;"}','');
INSERT INTO "EE_OPERATOR_INFO"("ID","NAME","TYPE","DATA","DESCRIPTION") VALUES(4,'除法算子',2,'{"dataVariables":[{"name":"a"},{"name":"b"}],"script":"# main函数为算子入口\n\ndef main(a,b):\n    return a/b;"}','');
INSERT INTO "EE_OPERATOR_INFO"("ID","NAME","TYPE","DATA","DESCRIPTION") VALUES(5,'平方算子',2,'{"dataVariables":[{"name":"a"}],"script":"# main函数为算子入口\n\ndef main(a):\n    return  a ** 2;"}','');
INSERT INTO "EE_OPERATOR_INFO"("ID","NAME","TYPE","DATA","DESCRIPTION") VALUES(6,'平方根算子',2,'{"dataVariables":[{"name":"a"}],"script":"# main函数为算子入口\n\ndef main(a):\n    return a ** 0.5;"}','');
INSERT INTO "EE_OPERATOR_INFO"("ID","NAME","TYPE","DATA","DESCRIPTION") VALUES(7,'最大值算子',2,'{"dataVariables":[{"name":"a"},{"name":"b"}],"script":"# main函数为算子入口\n\ndef main(a,b):\n    return max(a, b)"}','');
INSERT INTO "EE_OPERATOR_INFO"("ID","NAME","TYPE","DATA","DESCRIPTION") VALUES(8,'最小值算子',2,'{"dataVariables":[{"name":"a"},{"name":"b"}],"script":"# main函数为算子入口\n\ndef main(a, b):\n    return min(a, b)"}','');
INSERT INTO "EE_OPERATOR_INFO"("ID","NAME","TYPE","DATA","DESCRIPTION") VALUES(9,'平均值算子',2,'{"dataVariables":[{"name":"a"},{"name":"b"}],"script":"# main函数为算子入口\n\ndef main(a, b):\n    return (a+b) / 2"}','');
SET IDENTITY_INSERT EE_OPERATOR_INFO OFF;