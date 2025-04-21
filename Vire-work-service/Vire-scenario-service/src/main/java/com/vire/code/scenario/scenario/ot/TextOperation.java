package com.vire.code.scenario.scenario.ot;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author luohuanran@vire.cn
 * @date 2025/2/14 9:32
 */
@Data
public class TextOperation {
    // 操作类型：插入、删除、保留
    // 插入: object instanceOf String
    // 删除: object instanceOf Integer, object < 0
    // 保留: object instanceOf Integer, object > 0
    private List<Object> ops;
    private int baseLength;
    private int targetLength;

    public static boolean isRetain(Object op) {
        return op instanceof Integer && (Integer) op > 0;
    }

    public static boolean isDelete(Object op) {
        return op instanceof Integer && (Integer) op < 0;
    }

    public static boolean isInsert(Object op) {
        return op instanceof String;
    }

    public TextOperation retain(Integer n) {
        if (n == 0) {
            return this;
        }
        this.baseLength += n;
        this.targetLength += n;
        int lastIndex = this.ops.size() - 1;
        Object o = this.ops.get(lastIndex);
        if (isRetain(o)) {
            Integer tmp = (Integer) o;
            this.ops.set(lastIndex, tmp + n);
        } else {
            this.ops.add(n);
        }
        return this;
    }

    public TextOperation insert(String str) {
        if ("".equals(str)) return this;
        this.targetLength += str.length();
        int lastIndex = this.ops.size() - 1;
        Object lastO = this.ops.get(lastIndex);
        if (isInsert(lastO)) {
            this.ops.set(lastIndex, lastO + str);
        } else if (isDelete(lastO)) {
            int lastTwoIndex = this.ops.size() - 2;
            Object lastTwoO = this.ops.get(lastTwoIndex);
            if (isInsert(lastTwoO)) {
                this.ops.set(lastTwoIndex, lastTwoO + str);
            } else {
                this.ops.add(lastO);
                this.ops.set(lastTwoIndex, str);
            }
        } else {
            this.ops.add(str);
        }
        return this;
    }

    public TextOperation delete(Integer n) {
        if (n == 0) return this;
        if (n > 0) {
            n = -n;
        }
        this.baseLength -= n;
        int lastIndex = this.ops.size() - 1;
        Object lastO = this.ops.get(lastIndex);
        if (isDelete(lastO)) {
            this.ops.set(lastIndex, (Integer) lastO + n);
        } else {
            this.ops.add(n);
        }
        return this;
    }

    public boolean isNoop() {
        if (this.ops.isEmpty()) {
            return true;
        }
        return this.ops.size() == 1 && isRetain(this.ops.get(0));
    }

    public static TextOperation fromJson(List<Object> ops) {
        TextOperation textOperation = new TextOperation();
        for (Object op : ops) {
            if (isRetain(op)) {
                textOperation.retain((Integer) op);
            } else if (isInsert(op)) {
                textOperation.insert((String) op);
            } else if (isDelete(op)) {
                textOperation.delete((Integer) op);
            } else {
                throw new RuntimeException("unknown operation: " + op);
            }
        }
        return textOperation;
    }

    public String apply(String str) {
        TextOperation operation = this;
        if (str.length() != operation.baseLength) {
            throw new RuntimeException("The operation's base length must be equal to the string's length.");
        }
        List<String> newStr = new ArrayList<>();
        int j = 0;
        int strIndex = 0;
        List<Object> ops = this.ops;
        for (Object op : ops) {
            if (isRetain(op)) {
                if (strIndex + (Integer) op > str.length()) {
                    throw new RuntimeException("Operation can't retain more characters than are left in the string.");
                }
                newStr.add(str.substring(strIndex, strIndex + (Integer) op));
                j++;
                strIndex += (Integer) op;
            } else if (isInsert(op)) {
                newStr.add((String) op);
            } else {
                strIndex -= (Integer) op;
            }
        }
        if (strIndex != str.length()) {
            throw new RuntimeException("The operation didn't operate on the whole string.");
        }
        return String.join("", newStr);
    }

    public TextOperation invert(String str) {
        int strIndex = 0;
        TextOperation inverse = new TextOperation();
        for (Object op : this.ops) {
            if (isRetain(op)) {
                inverse.retain((Integer) op);
                strIndex += (Integer) op;
            } else if (isInsert(op)) {
                inverse.delete(((String) op).length());
            } else {
                inverse.insert(str.substring(strIndex, strIndex - (Integer) op));
                strIndex -= (Integer) op;
            }
        }
        return inverse;
    }

    public TextOperation compose(TextOperation operation2) {
        TextOperation operation1 = this;
        if (operation1.targetLength != operation2.baseLength) {
            throw new Error("The base length of the second operation has to be the target length of the first operation");
        }
        TextOperation operation = new TextOperation();
        List<Object> ops1 = operation1.ops;
        List<Object> ops2 = operation2.ops;
        int i1 = 0, i2 = 0;

        Object op1 = getOpByIndex(ops1, i1);
        i1++;
        Object op2 = getOpByIndex(ops2, i2);
        i2++;
        while (true) {
            if (Objects.isNull(op1) && Objects.isNull(op2)) {
                break;
            }

            if (Objects.nonNull(op1) && isDelete(op1)) {
                operation.delete((Integer) op1);
                op1 = getOpByIndex(ops1, i1);
                i1++;
                continue;
            }
            if (Objects.nonNull(op2) && isInsert(op2)) {
                operation.insert((String) op2);
                op2 = getOpByIndex(ops2, i2);
                i2++;
                continue;
            }
            if (Objects.isNull(op1)) {
                throw new RuntimeException("Cannot compose operations: first operation is too short.");
            }
            if (Objects.isNull(op2)) {
                throw new RuntimeException("Cannot compose operations: first operation is too long.");
            }

            if (isRetain(op1) && isRetain(op2)) {
                if ((Integer) op1 > (Integer) op2) {
                    operation.retain((Integer) op2);
                    op1 = (Integer) op1 - (Integer) op2;
                    op2 = getOpByIndex(ops2, i2);
                    i2++;
                } else if (op1 == op2) {
                    operation.retain((Integer) op1);
                    op1 = getOpByIndex(ops1, i1);
                    i1++;
                    op2 = getOpByIndex(ops2, i2);
                    i2++;
                } else {
                    operation.retain((Integer) op1);
                    op2 = (Integer) op2 - (Integer) op1;
                    op1 = getOpByIndex(ops1, i1);
                    i1++;
                }
            } else if (isInsert(op1) && isDelete(op2)) {
                String op1Str = (String) op1;
                Integer op2Int = (Integer) op2;
                if (op1Str.length() > -op2Int) {
                    op1 = op1Str.substring(-op2Int);
                    op2 = getOpByIndex(ops2, i2);
                    i2++;
                } else if (op1Str.length() == -op2Int) {
                    op1 = getOpByIndex(ops1, i1);
                    i1++;
                    op2 = getOpByIndex(ops2, i2);
                    i2++;
                } else {
                    op2 = op2Int + op1Str.length();
                    op1 = getOpByIndex(ops1, i1);
                    i1++;
                }
            } else if (isInsert(op1) && isRetain(op2)) {
                String op1Str = (String) op1;
                int op2Int = (Integer) op2;
                if (op1Str.length() > op2Int) {
                    operation.insert(op1Str.substring(0, op2Int));
                    op1 = op1Str.substring(op2Int);
                    op2 = getOpByIndex(ops2, i2);
                    i2++;
                } else if (op1Str.length() == op2Int) {
                    operation.insert(op1Str);
                    op1 = getOpByIndex(ops1, i1);
                    i1++;
                    op2 = getOpByIndex(ops2, i2);
                    i2++;
                } else {
                    operation.insert(op1Str);
                    op2 = op2Int - op1Str.length();
                    op1 = getOpByIndex(ops1, i1);
                    i1++;
                }
            } else if (isRetain(op1) && isDelete(op2)) {
                int op1Int = (Integer) op1;
                int op2Int = (Integer) op2;
                if (op1Int > -op2Int) {
                    operation.delete(op2Int);
                    op1 = op1Int + op2Int;
                    op2 = getOpByIndex(ops2, i2);
                    i2++;
                } else if (op1Int == -op2Int) {
                    operation.delete(op2Int);
                    op1 = getOpByIndex(ops1, i1);
                    i1++;
                    op2 = getOpByIndex(ops2, i2);
                    i2++;
                } else {
                    operation.delete(op2Int);
                    op2 = op2Int + op1Int;
                    op1 = getOpByIndex(ops1, i1);
                    i1++;
                }
            } else {
                throw new Error(
                        "This shouldn't happen: op1: " +
                                op1 + ", op2: " +
                                op2
                );
            }
        }
        return operation;
    }


    public static TextOperation[] transform(TextOperation operation1, TextOperation operation2) {
        if (operation1.baseLength != operation2.baseLength) {
            throw new Error("The base length of the second operation has to be the target length of the first operation");
        }
        TextOperation operation1Prime = new TextOperation();
        TextOperation operation2Prime = new TextOperation();
        List<Object> ops1 = operation1.ops;
        List<Object> ops2 = operation2.ops;
        int i1 = 0, i2 = 0;

        Object op1 = getOpByIndex(ops1, i1);
        i1++;
        Object op2 = getOpByIndex(ops2, i2);
        i2++;
        while (true) {
            if (Objects.isNull(op1) && Objects.isNull(op2)) {
                break;
            }

            if (Objects.nonNull(op1) && isInsert(op1)) {
                String op1Str = (String) op1;
                operation1Prime.insert(op1Str);
                operation2Prime.retain(op1Str.length());
                op1 = getOpByIndex(ops1, i1);
                i1++;
                continue;
            }
            if (Objects.nonNull(op2) && isInsert(op2)) {
                String op2Str = (String) op2;
                operation1Prime.retain(op2Str.length());
                operation2Prime.insert(op2Str);
                op2 = getOpByIndex(ops2, i2);
                i2++;
                continue;
            }

            if (Objects.isNull(op1)) {
                throw new RuntimeException("Cannot compose operations: first operation is too short.");
            }
            if (Objects.isNull(op2)) {
                throw new RuntimeException("Cannot compose operations: first operation is too long.");
            }

            int minl;
            if (isRetain(op1) && isRetain(op2)) {
                int op1Int = (Integer) op1;
                int op2Int = (Integer) op2;
                if (op1Int > op2Int) {
                    minl = op2Int;
                    op1 = op1Int - op2Int;
                    op2 = getOpByIndex(ops2, i2);
                    i2++;
                } else if (op1Int == op2Int) {
                    minl = op2Int;
                    op1 = getOpByIndex(ops1, i1);
                    i1++;
                    op2 = getOpByIndex(ops2, i2);
                    i2++;
                } else {
                    minl = op1Int;
                    op2 = op2Int - op1Int;
                    op1 = getOpByIndex(ops1, i1);
                    i1++;
                }
                operation1Prime.retain(minl);
                operation2Prime.retain(minl);
            } else if (isDelete(op1) && isDelete(op2)) {
                int op1Int = (Integer) op1;
                int op2Int = (Integer) op2;
                if (-op1Int > -op2Int) {
                    op1 = op1Int - op2Int;
                    op2 = getOpByIndex(ops2, i2);
                    i2++;
                } else if (op1Int == op2Int) {
                    op1 = getOpByIndex(ops1, i1);
                    i1++;
                    op2 = getOpByIndex(ops2, i2);
                    i2++;
                } else {
                    op2 = op2Int - op1Int;
                    op1 = getOpByIndex(ops1, i1);
                    i1++;
                }
            } else if (isDelete(op1) && isRetain(op2)) {
                int op1Int = (Integer) op1;
                int op2Int = (Integer) op2;
                if (-op1Int > op2Int) {
                    minl = op2Int;
                    op1 = op1Int + op2Int;
                    op2 = getOpByIndex(ops2, i2);
                    i2++;
                } else if (-op1Int == op2Int) {
                    minl = op2Int;
                    op1 = getOpByIndex(ops1, i1);
                    i1++;
                    op2 = getOpByIndex(ops2, i2);
                    i2++;
                } else {
                    minl = -op1Int;
                    op2 = op2Int + op1Int;
                    op1 = getOpByIndex(ops1, i1);
                    i1++;
                }
                operation1Prime.delete(minl);
            } else if (isRetain(op1) && isDelete(op2)) {
                int op1Int = (Integer) op1;
                int op2Int = (Integer) op2;
                if (op1Int > -op2Int) {
                    minl = -op2Int;
                    op1 = op1Int + op2Int;
                    op2 = getOpByIndex(ops2, i2);
                    i2++;
                } else if (op1Int == -op2Int) {
                    minl = op1Int;
                    op1 = getOpByIndex(ops1, i1);
                    i1++;
                    op2 = getOpByIndex(ops2, i2);
                    i2++;
                } else {
                    minl = op1Int;
                    op2 = op2Int + op1Int;
                    op1 = getOpByIndex(ops1, i1);
                    i1++;
                }
                operation2Prime.delete(minl);
            } else {
                throw new RuntimeException("The two operations aren't compatible");
            }
        }
        return new TextOperation[]{operation1Prime, operation2Prime};
    }

    public static Object getOpByIndex(List<Object> ops, int index) {
        return index > ops.size() - 1 ? null : ops.get(index);
    }
}
