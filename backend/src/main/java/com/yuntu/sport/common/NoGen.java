package com.yuntu.sport.common;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 业务单号生成器。
 * 需求文档 4.1 约定业务编号单独成列（xxx_no），不对外暴露自增主键。
 * 规则：前缀 + 日期 + 4 位随机数，库上仍有唯一索引兜底。
 */
public final class NoGen {

    private static final DateTimeFormatter YMD = DateTimeFormatter.ofPattern("yyyyMMdd");

    private NoGen() {
    }

    private static String tail() {
        return String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }

    private static String today() {
        return LocalDate.now().format(YMD);
    }

    /** 学员编号 XY2026xxxx */
    public static String student() {
        return "XY" + today() + tail();
    }

    /** 课程编号 KC2026xxxx */
    public static String course() {
        return "KC" + today() + tail();
    }

    /** 课程报名号 BM2026xxxx */
    public static String enroll() {
        return "BM" + today() + tail();
    }

    /** 考级场次号 KJ2026xxxx */
    public static String exam() {
        return "KJ" + today() + tail();
    }

    /** 考级报名号 KB2026xxxx */
    public static String apply() {
        return "KB" + today() + tail();
    }

    /** 证书编号 JS-2026-0001（按年份流水，由 Service 传入序号） */
    public static String cert(int year, int seq) {
        return "JS-" + year + "-" + String.format("%04d", seq);
    }

    /** 通用流水号（文件等） */
    public static String flow(String prefix) {
        return prefix + System.currentTimeMillis() + tail();
    }
}
