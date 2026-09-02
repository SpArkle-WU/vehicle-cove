package cn.wolfcode.business.util;

import java.util.regex.Pattern;

/**
 * 车牌号识别工具类
 * 支持：民用车牌、新能源车牌、特种车牌、武警车牌、军牌、港澳车牌
 */
public class VehiclePlateNoUtil {

    private static final Pattern CHINESE_CHAR_PATTERN = Pattern.compile("^[\\u4e00-\\u9fa5]");

    /**
     * 获取车牌类型信息
     *
     * @param plateNo 车牌号（支持大小写，会自动转大写）
     * @return 匹配的枚举，不匹配返回 null
     */
    public static VehiclePlateNoEnum getVehiclePlateNo(String plateNo) {
        if (plateNo == null || plateNo.isEmpty()) {
            return null;
        }

        // 统一转为大写
        String normalized = plateNo.trim().toUpperCase();

        // 快速长度过滤：国内车牌一般 7-8 位（新能源8位，普通7位）
        int len = normalized.length();
        if (len < 7 || len > 8) {
            return null;
        }

        for (VehiclePlateNoEnum type : VehiclePlateNoEnum.values()) {
            if (type.pattern.matcher(normalized).matches()) {
                return type;
            }
        }
        return null;
    }

    /**
     * 判断是否为合法的车牌号（任意支持的类型）
     */
    public static boolean isValidPlateNo(String plateNo) {
        return getVehiclePlateNo(plateNo) != null;
    }

    /**
     * 判断是否为新能源车牌
     */
    public static boolean isNewEnergyPlate(String plateNo) {
        VehiclePlateNoEnum type = getVehiclePlateNo(plateNo);
        return type == VehiclePlateNoEnum.SMALL_NEW_ENERGY
                || type == VehiclePlateNoEnum.LARGE_NEW_ENERGY;
    }

    public enum VehiclePlateNoEnum {
        // ==================== 普通民用 ====================
        /**
         * 民用车牌（7位）
         * 格式：省份简称(1) + 城市代码(1) + 5位字母数字
         * 示例：京A12345
         */
        CIVIL(1, "民用车牌",
                Pattern.compile("^[京津冀晋蒙辽吉黑沪苏浙皖闽赣鲁豫鄂湘粤桂琼川贵云渝藏陕甘青宁新][A-Z][A-Z0-9]{5}$")),

        // ==================== 新能源 ====================
        /**
         * 小型新能源车牌（8位）
         * 格式：省份简称 + 城市代码 + D/F + 5位字母数字
         * 示例：京AD12345
         */
        SMALL_NEW_ENERGY(2, "小型新能源车牌",
                Pattern.compile("^[京津冀晋蒙辽吉黑沪苏浙皖闽赣鲁豫鄂湘粤桂琼川贵云渝藏陕甘青宁新][A-Z][DF][A-Z0-9]{5}$")),

        /**
         * 大型新能源车牌（8位）
         * 格式：省份简称 + 城市代码 + 5位字母数字 + D/F
         * 示例：京A12345D
         */
        LARGE_NEW_ENERGY(3, "大型新能源车牌",
                Pattern.compile("^[京津冀晋蒙辽吉黑沪苏浙皖闽赣鲁豫鄂湘粤桂琼川贵云渝藏陕甘青宁新][A-Z][A-Z0-9]{5}[DF]$")),

        // ==================== 特种车辆 ====================
        /**
         * 特种车牌（挂、警、学、领、港、澳）
         * 格式：省份简称 + 城市代码 + 4位字母数字 + 特种标识
         * 示例：京A1234警
         */
        SPECIAL(4, "特种车牌（挂/警/学/领/港/澳）",
                Pattern.compile("^[京津冀晋蒙辽吉黑沪苏浙皖闽赣鲁豫鄂湘粤桂琼川贵云渝藏陕甘青宁新][A-Z][A-Z0-9]{4}[挂警学领港澳]$")),

        /**
         * 使馆车牌
         * 格式：省份简称 + 使 + 3位数字
         * 示例：京使123
         */
        EMBASSY(5, "使馆车牌",
                Pattern.compile("^[京津冀晋蒙辽吉黑沪苏浙皖闽赣鲁豫鄂湘粤桂琼川贵云渝藏陕甘青宁新]使[0-9]{3}$")),

        // ==================== 军警 ====================
        /**
         * 武警车牌（2019式新式）
         * 格式：WJ + 省份简称 + 5位字母数字
         * 示例：WJ京12345
         * 旧式：WJ + 数字
         */
        ARMED_POLICE(6, "武警车牌",
                Pattern.compile("^WJ[京津冀晋蒙辽吉黑沪苏浙皖闽赣鲁豫鄂湘粤桂琼川贵云渝藏陕甘青宁新]?[A-Z0-9]{5}$")),

        /**
         * 军牌（解放军）
         * 格式：军区简称 + 单位代码 + 5位数字
         * 示例：北A12345、空B12345
         * 注：军牌格式非常复杂，这里简化匹配
         */
        MILITARY(7, "军用车牌",
                Pattern.compile("^[北南空海陆]?[A-Z][A-Z0-9]{5}$")),

        // ==================== 港澳 ====================
        /**
         * 香港入出内地车牌（粤Z牌照）
         * 格式：粤Z + 4位字母数字 + 港
         * 示例：粤Z1234港
         */
        HK_CROSS_BORDER(8, "香港入出内地车牌",
                Pattern.compile("^粤Z[A-Z0-9]{4}港$")),

        /**
         * 澳门入出内地车牌（粤Z牌照）
         * 格式：粤Z + 4位字母数字 + 澳
         * 示例：粤Z1234澳
         */
        MACAU_CROSS_BORDER(9, "澳门入出内地车牌",
                Pattern.compile("^粤Z[A-Z0-9]{4}澳$")),

        /**
         * 香港本地车牌（简化）
         * 格式：2位字母 + 2-4位数字，或 1-2位字母 + 1-4位数字
         * 示例：AB1234、A1234
         */
        HK_LOCAL(10, "香港本地车牌",
                Pattern.compile("^[A-Z]{1,2}[0-9]{1,4}$")),

        // ==================== 其他 ====================
        /**
         * 教练车
         * 格式：省份简称 + 城市代码 + 4位字母数字 + 学
         * 示例：京A123学
         */
        TRAINING(11, "教练车牌",
                Pattern.compile("^[京津冀晋蒙辽吉黑沪苏浙皖闽赣鲁豫鄂湘粤桂琼川贵云渝藏陕甘青宁新][A-Z][A-Z0-9]{4}学$")),

        /**
         * 临时车牌
         * 格式：省份简称 + 临 + 5位字母数字
         * 示例：京临12345
         */
        TEMPORARY(12, "临时车牌",
                Pattern.compile("^[京津冀晋蒙辽吉黑沪苏浙皖闽赣鲁豫鄂湘粤桂琼川贵云渝藏陕甘青宁新]临[A-Z0-9]{5}$"));

        private final int code;
        private final String description;
        private final Pattern pattern;

        VehiclePlateNoEnum(int code, String description, Pattern pattern) {
            this.code = code;
            this.description = description;
            this.pattern = pattern;
        }

        public int getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }

        public Pattern getPattern() {
            return pattern;
        }

        @Override
        public String toString() {
            return code + ":" + description;
        }
    }

    // ==================== 测试 ====================
    public static void main(String[] args) {
        String[] testPlates = {
                // 民用
                "京A12345",
                "沪B67890",
                // 新能源
                "京AD12345",
                "京A12345D",
                // 特种
                "京A1234警",
                "京A1234挂",
                // 使馆
                "京使123",
                // 武警
                "WJ京12345",
                "WJ12345",
                // 军牌
                "北A12345",
                // 港澳跨境
                "粤Z1234港",
                "粤Z1234澳",
                // 香港本地（简化版）
                "HK1234",
                "AB1234",
                // 教练车
                "京A123学",
                // 临时
                "京临12345",
                // 无效
                "京A123",
                "1234567",
                "京A1234",
                null,
                ""
        };

        System.out.println("========== 车牌识别测试 ==========\n");
        for (String plate : testPlates) {
            VehiclePlateNoEnum result = getVehiclePlateNo(plate);
            if (result != null) {
                System.out.println("✅ " + plate + " → " + result.getDescription() + " (code: " + result.getCode() + ")");
            } else {
                System.out.println("❌ " + plate + " → 不匹配或无效车牌");
            }
        }

        System.out.println("\n========== 新能源检测 ==========");
        System.out.println("京AD12345 → " + (isNewEnergyPlate("京AD12345") ? "新能源" : "非新能源"));
        System.out.println("京A12345 → " + (isNewEnergyPlate("京A12345") ? "新能源" : "非新能源"));
    }
}