package com.metoak.mes.common.util;

import com.metoak.mes.common.MOException;
import com.metoak.mes.common.dto.SnSequence;
import com.metoak.mes.common.result.ResultCodeEnum;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SnParseUtil {


    public static List<String> generateSn(String originSn, int count) {
        List<String> sns = new ArrayList<>();
        if (count <= 0) return sns;

        char[] chars = originSn.toCharArray();
        sns.add(originSn);
        int len = chars.length;
        int t = 0; // 尾号连续进位计数

        for (int k = 0; k < count-1; k++) {
            // 找到需要进位的位置
            t = 0;
            while (len - 1 - t >= 0 && chars[len - 1 - t] == '9') {
                chars[len - 1 - t] = '0'; // 9 -> 0
                t++;
            }

            // 如果还有位置可以进位
            if (len - 1 - t >= 0 && chars[len - 1 - t] >= '0' && chars[len - 1 - t] < '9') {
                chars[len - 1 - t] += 1; // 尾号 +1
            } else if (len - 1 - t < 0) {
                // 整个 SN 全是 9，无法生成更多
                break;
            } else {
                // 非数字字符不处理，终止
                break;
            }

            sns.add(new String(chars));
        }
        if (sns.size() < count) {
            throw new MOException(ResultCodeEnum.SN_SEQUENCE_EXCEEDS_MAX_LENGTH);
        }
        return sns;
    }

    public static void main(String[] args) {
        List<String> list = generateSn("ABC19999999999999999999999999", 5);
        list.forEach(System.out::println);
    }

}
