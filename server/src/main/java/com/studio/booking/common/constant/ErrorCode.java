package com.studio.booking.common.constant;

/**
 * 业务错误码常量
 */
public class ErrorCode {

    // 通用错误 1xxx
    public static final int SUCCESS = 200;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;
    public static final int SERVER_ERROR = 500;

    // 业务错误 2xxx
    public static final int USER_NOT_FOUND = 2001;
    public static final int USER_PASSWORD_ERROR = 2002;
    public static final int USER_ALREADY_EXISTS = 2003;
    public static final int USER_IS_BLACKLISTED = 2004;
    public static final int USER_PHONE_EXISTS = 2005;

    // 场景相关 3xxx
    public static final int STUDIO_NOT_FOUND = 3001;
    public static final int STUDIO_OFFLINE = 3002;
    public static final int STUDIO_ALREADY_EXISTS = 3003;

    // 预约相关 4xxx
    public static final int BOOKING_NOT_FOUND = 4001;
    public static final int BOOKING_TIME_CONFLICT = 4002;
    public static final int BOOKING_CANNOT_CANCEL = 4003;
    public static final int BOOKING_ALREADY_APPROVED = 4004;
    public static final int BOOKING_ALREADY_REJECTED = 4005;

    // 订单相关 5xxx
    public static final int ORDER_NOT_FOUND = 5001;
    public static final int ORDER_ALREADY_PAID = 5002;
    public static final int ORDER_NOT_PAID = 5003;
    public static final int ORDER_REFUND_FAIL = 5004;

    // 支付相关 6xxx
    public static final int PAYMENT_FAILED = 6001;
    public static final int PAYMENT_SIGN_ERROR = 6002;
    public static final int PAYMENT_TIMEOUT = 6003;

    // 验证码相关 7xxx
    public static final int VERIFY_CODE_ERROR = 7001;
    public static final int VERIFY_CODE_EXPIRED = 7002;
    public static final int VERIFY_CODE_SEND_TOO_FREQUENT = 7003;

    // 参数校验相关 9xxx
    public static final int VALID_ERROR = 9001;
}
