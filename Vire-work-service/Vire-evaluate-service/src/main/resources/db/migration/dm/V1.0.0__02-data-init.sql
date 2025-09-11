

SET IDENTITY_INSERT EE_OPERATOR_INFO ON;

INSERT INTO EE_OPERATOR_INFO (ID, NAME, TYPE, DATA) VALUES (1, '集合加法算子', 0, '{"formula":"list.sum(A)","valuesName":"A"}');
INSERT INTO EE_OPERATOR_INFO (ID, NAME, TYPE, DATA) VALUES (2, '集合减法算子', 0, '{"formula":"-list.sum(A)","valuesName":"A"}');
INSERT INTO EE_OPERATOR_INFO (ID, NAME, TYPE, DATA) VALUES (3, '集合乘法算子', 0, '{"formula":"reduce(A,lambda (a,b)->a*b end, 1)","valuesName":"A"}');
INSERT INTO EE_OPERATOR_INFO (ID, NAME, TYPE, DATA) VALUES (4, '集合除法算子', 0, '{"formula":"reduce(A,lambda (a,b)->a/b end, 1)","valuesName":"A"}');
INSERT INTO EE_OPERATOR_INFO (ID, NAME, TYPE, DATA) VALUES (5, '集合平方算子', 0, '{"formula":"reduce(A,lambda (a,b)->a+math.pow(b,2) end, 0)","valuesName":"A"}');
INSERT INTO EE_OPERATOR_INFO (ID, NAME, TYPE, DATA) VALUES (6, '集合平方根算子', 0, '{"formula":"math.pow(reduce(A,lambda (a,b)->a+math.pow(b,2) end, 0),0.5)","valuesName":"A"}');
INSERT INTO EE_OPERATOR_INFO (ID, NAME, TYPE, DATA) VALUES (7, '集合最大值算子', 0, '{"formula":"list.max(A)","valuesName":"A"}');
INSERT INTO EE_OPERATOR_INFO (ID, NAME, TYPE, DATA) VALUES (8, '集合最小值算子', 0, '{"formula":"list.min(A)","valuesName":"A"}');
INSERT INTO EE_OPERATOR_INFO (ID, NAME, TYPE, DATA) VALUES (9, '集合平均值算子', 0, '{"formula":"list.avg(A)","valuesName":"A"}');

SET IDENTITY_INSERT EE_OPERATOR_INFO OFF;




SET IDENTITY_INSERT EE_DATA_ITEM_INFO ON;

INSERT INTO EE_DATA_ITEM_INFO (ID, NAME, TYPE, UNIT, ENGLISH_NAME) VALUES (1, '误码率', 'double', null, 'BitErrorRate');
INSERT INTO EE_DATA_ITEM_INFO (ID, NAME, TYPE, UNIT, ENGLISH_NAME) VALUES (2, '传输速率', 'double', null, 'DataRate');
INSERT INTO EE_DATA_ITEM_INFO (ID, NAME, TYPE, UNIT, ENGLISH_NAME) VALUES (3, '信噪比', 'double', null, 'SNR');

SET IDENTITY_INSERT EE_DATA_ITEM_INFO OFF;
