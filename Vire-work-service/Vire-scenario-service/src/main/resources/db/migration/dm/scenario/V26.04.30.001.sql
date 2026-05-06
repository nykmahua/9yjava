CREATE TABLE "AER_ANALYSIS_SCRIPT"
(
    "ID" BIGINT IDENTITY(1, 1) NOT NULL,
    "SCRIPT_NAME" VARCHAR(50),
    "SCRIPT" TEXT,
    "DESCRIPTION" VARCHAR(2000),
    NOT CLUSTER PRIMARY KEY("ID")) STORAGE(ON "MAIN", CLUSTERBTR) ;

COMMENT ON TABLE "AER_ANALYSIS_SCRIPT" IS 'AER解析脚本表';
COMMENT ON COLUMN "AER_ANALYSIS_SCRIPT"."DESCRIPTION" IS '描述';
COMMENT ON COLUMN "AER_ANALYSIS_SCRIPT"."ID" IS 'ID';
COMMENT ON COLUMN "AER_ANALYSIS_SCRIPT"."SCRIPT" IS '脚本';
COMMENT ON COLUMN "AER_ANALYSIS_SCRIPT"."SCRIPT_NAME" IS '脚本名称';


alter table "AER_ANALYSIS_SCRIPT" add column("OUTPUT_FORMAT" VARCHAR(10));

comment on column "AER_ANALYSIS_SCRIPT"."OUTPUT_FORMAT" is '输出格式';

SET IDENTITY_INSERT "AER_ANALYSIS_SCRIPT" ON;
INSERT INTO "AER_ANALYSIS_SCRIPT"("ID","SCRIPT_NAME","SCRIPT","DESCRIPTION","OUTPUT_FORMAT") VALUES(1,'指挥链','# ****************************************************************************
# CUI
#
# The Advanced Framework for Simulation, Integration, and Modeling (AFSIM)
#
# Copyright 2021 Infoscitex, a DCS Company. All rights reserved.
#
# The use, dissemination or disclosure of data in this file is subject to
# limitation or restriction. See accompanying README and LICENSE for details.
# ****************************************************************************

# example_graph will read command chains from a provided AER file and generate
# a PDF of the entire scenario''s commandchain network.  This demonstrates using
# pymystic, using additional modules, and pulling data out of specific message types
#
# It is run with python and a command line argument to an AER file:
# > python example_graph path/myfile.aer
#
# IMPORTANT: This example requires both GraphViz and the graphviz Python module
#            Ensure that the path to GraphViz binaries is present in the PATH environment variable
#            Ensure that graphviz is present in the lib/site-packages of the Python installation

import os
os.environ["PATH"] += os.pathsep + r"../../bin"


import sys
import pymystic
from graphviz import Digraph
with pymystic.Reader(sys.argv[1]) as r:
   dot = Digraph(''command chains'')

   for a in r:
      if (a[''msgtype''] == ''MsgPlatformInfo''):
         dot.node(a[''name''])
         for c in a[''commandChains'']:
            dot.edge(c[''commander''], a[''name''])
if len(sys.argv)<2:
   print("用法：python example_graph.py path/myfile.aer> path/save.pdf")
   sys.exit(1)
save_path=sys.argv[2]

if save_path.lower().endswith(''.pdf''):
   save_path=save_path[:-4]
print(f"==================={save_path}")
dot.unflatten(10, True, 10).render(save_path, view=False)',null,'pdf');
INSERT INTO "AER_ANALYSIS_SCRIPT"("ID","SCRIPT_NAME","SCRIPT","DESCRIPTION","OUTPUT_FORMAT") VALUES(2,'消息','# ****************************************************************************
# CUI
#
# The Advanced Framework for Simulation, Integration, and Modeling (AFSIM)
#
# Copyright 2021 Infoscitex, a DCS Company. All rights reserved.
#
# The use, dissemination or disclosure of data in this file is subject to
# limitation or restriction. See accompanying README and LICENSE for details.
# ****************************************************************************

# example_message_list will read message from a provided AER file and generate
# a list of messages showing time, message-type, and if the message is a entity state
# the name of the relevant platform.  This example demonstrates using pymystic
# and pulling data out of specific message types
#
# It is run with python and a command line argument to an AER file:
# > python example_message_list path/myfile.aer

import sys
import pymystic
if len(sys.argv)<2:
   print("用法：python example_graph.py path/myfile.aer path/save.txt")
   sys.exit(1)
save_path=sys.argv[2]
with pymystic.Reader(sys.argv[1]) as r,open(save_path,''w'') as f:
   indexToName = {}
   for a in r:
      if (a[''msgtype''] == ''MsgPlatformInfo''):
         indexToName.update({a[''platformIndex''] : a[''name'']})
      if (a[''msgtype''] == ''MsgEntityState''):
         f.write(f"{a[''simTime'']}, {a[''msgtype'']}, {indexToName[a[''state''][''platformIndex'']]}\n")
      else:
         f.write(f"{a[''simTime'']}, '': '', {a[''msgtype'']}\n")',null,'txt');
INSERT INTO "AER_ANALYSIS_SCRIPT"("ID","SCRIPT_NAME","SCRIPT","DESCRIPTION","OUTPUT_FORMAT") VALUES(3,'平台消息','# ****************************************************************************
# CUI
#
# The Advanced Framework for Simulation, Integration, and Modeling (AFSIM)
#
# Copyright 2021 Infoscitex, a DCS Company. All rights reserved.
#
# The use, dissemination or disclosure of data in this file is subject to
# limitation or restriction. See accompanying README and LICENSE for details.
# ****************************************************************************

# example_print_message_data
# This example script formats and prints all data from each message of the input AER file.
# pymystic.reader.read returns messages as Python dictionaries. Some entries in a dictionary
# are themselves dictionaries
# This demonstrates using PyMystic to access all message data discretely, recursively
# parsing nested dictionary entries
# > python example_print_message_data path/myfile.aer

import pymystic
import sys

# FormatMessage
# A recursive message formatting function

def FormatMessage(aMsg, aIndent = 0, aIndentChar = ''\t'', aIndentSize = 8, aColJust = 50, aLengthLimit = 200, aEntryNameDelimiter = '':''):
   formattedMessage = ''''
   for entry in aMsg:
      indent = ''''
      for i in range (0, aIndent):
         indent += aIndentChar
      entryName   = str(entry)
      entryOffset = len(aIndentSize * indent + entryName)
      formattedMessage += indent + entryName + aEntryNameDelimiter
      if isinstance(aMsg[entry], dict):
         formattedMessage += ''\n'' + FormatMessage(aMsg[entry], aIndent+1)
      else:
         entryJust  = str().ljust(aColJust - entryOffset)
         entryValue = str(aMsg[entry])[0:aLengthLimit]
         formattedMessage += entryJust + entryValue + ''\n''
   return formattedMessage

if len(sys.argv)<2:
   print("用法：python example_graph.py path/myfile.aer path/save.txt")
   sys.exit(1)
save_path=sys.argv[2]
with pymystic.Reader(sys.argv[1]) as r ,open(save_path,''w'') as f:
   for message in r:
      # print(FormatMessage(message))
      f.write(f"{FormatMessage(message)}\n")
',null,'txt');

SET IDENTITY_INSERT "AER_ANALYSIS_SCRIPT" OFF;
