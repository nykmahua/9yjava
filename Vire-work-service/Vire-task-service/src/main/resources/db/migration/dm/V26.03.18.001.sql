/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

CREATE TABLE "TASK_SESSION"
(
    "ID" BIGINT IDENTITY(1, 1) NOT NULL,
    "USER_IDS" TEXT,
    "SESSION_ID" VARCHAR(50),
    "SCENARIO_ID" BIGINT,
    NOT CLUSTER PRIMARY KEY("ID")) STORAGE(ON "MAIN", CLUSTERBTR) ;

COMMENT ON TABLE "TASK_SESSION" IS '任务会话';
COMMENT ON COLUMN "TASK_SESSION"."ID" IS '主键';
COMMENT ON COLUMN "TASK_SESSION"."SCENARIO_ID" IS '想定ID';
COMMENT ON COLUMN "TASK_SESSION"."SESSION_ID" IS '会话ID';
COMMENT ON COLUMN "TASK_SESSION"."USER_IDS" IS '用户ID';