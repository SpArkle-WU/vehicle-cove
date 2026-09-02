package cn.wolfcode.business.util;

import java.util.regex.Pattern;

/**
 * 手机号码校验工具类
 * 支持大陆、香港、澳门手机号
 */
public class RegexUtil {

    // ==================== 常量定义 ====================

    /**
     * 大陆手机号正则（2024年最新号段）
     * 移动：134-139、147、148、150-152、157-159、172、178、182-184、187-188、195、197、198
     * 联通：130-132、145-146、155-156、166、171、175-176、185-186、196
     * 电信：133、149、153、173、174、177、180-181、189、190、191、193、199
     * 广电：192
     * 虚拟运营商：162、165、167、170-171
     */
    private static final String CHINA_PHONE_REGEX =
            "^1(3[0-9]|4[5-9]|5[0-35-9]|6[2-7]|7[0-8]|8[0-9]|9[0-9])\\d{8}$";

    /**
     * 香港手机号正则
     * 5、6、8、9开头 + 7位数字 = 8位
     */
    private static final String HK_PHONE_REGEX = "^[5689]\\d{7}$";

    /**
     * 澳门手机号正则
     * 6开头 + 7位数字 = 8位
     */
    private static final String MACAU_PHONE_REGEX = "^6\\d{7}$";

    /**
     * 台湾手机号正则
     * 09开头 + 8位数字 = 10位
     */
    private static final String TAIWAN_PHONE_REGEX = "^09\\d{8}$";

    private static final Pattern CHINA_PATTERN = Pattern.compile(CHINA_PHONE_REGEX);
    private static final Pattern HK_PATTERN = Pattern.compile(HK_PHONE_REGEX);
    private static final Pattern MACAU_PATTERN = Pattern.compile(MACAU_PHONE_REGEX);
    private static final Pattern TAIWAN_PATTERN = Pattern.compile(TAIWAN_PHONE_REGEX);

    // ==================== 对外接口 ====================

    /**
     * 校验是否为合法手机号（大陆/香港/澳门/台湾）
     */
    public static boolean isPhoneLegal(String phone) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        // 去除首尾空格
        phone = phone.trim();
        return isChinaPhoneLegal(phone)
                || isHKPhoneLegal(phone)
                || isMacauPhoneLegal(phone)
                || isTaiwanPhoneLegal(phone);
    }

    /**
     * 校验是否为大陆手机号
     */
    public static boolean isChinaPhoneLegal(String phone) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        return CHINA_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * 校验是否为香港手机号
     */
    public static boolean isHKPhoneLegal(String phone) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        return HK_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * 校验是否为澳门手机号
     */
    public static boolean isMacauPhoneLegal(String phone) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        return MACAU_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * 校验是否为台湾手机号
     */
    public static boolean isTaiwanPhoneLegal(String phone) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        return TAIWAN_PATTERN.matcher(phone.trim()).matches();
    }

    // ==================== 测试 ====================

    public static void main(String[] args) {
        // 大陆测试
        System.out.println("大陆号段测试：");
        System.out.println("13812345678 -> " + isPhoneLegal("13812345678"));  // true
        System.out.println("14712345678 -> " + isPhoneLegal("14712345678"));  // true
        System.out.println("16212345678 -> " + isPhoneLegal("16212345678"));  // true
        System.out.println("19812345678 -> " + isPhoneLegal("19812345678"));  // true
        System.out.println("19912345678 -> " + isPhoneLegal("19912345678"));  // true
        System.out.println("12345678901 -> " + isPhoneLegal("12345678901"));  // false

        System.out.println("\n香港号段测试：");
        System.out.println("51234567 -> " + isPhoneLegal("51234567"));        // true
        System.out.println("91234567 -> " + isPhoneLegal("91234567"));        // true

        System.out.println("\n澳门号段测试：");
        System.out.println("61234567 -> " + isPhoneLegal("61234567"));        // true

        System.out.println("\n台湾号段测试：");
        System.out.println("0912345678 -> " + isPhoneLegal("0912345678"));    // true

        System.out.println("\n边界测试：");
        System.out.println("null -> " + isPhoneLegal(null));                  // false
        System.out.println("空字符串 -> " + isPhoneLegal(""));                // false
        System.out.println("  13812345678  -> " + isPhoneLegal("  13812345678  ")); // true
    }
}