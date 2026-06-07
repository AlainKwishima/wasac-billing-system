package com.wasac.billing.validation;

public final class ValidationConstants {

    private ValidationConstants() {}

    public static final int NAME_MIN = 2;
    public static final int NAME_MAX = 80;
    public static final int EMAIL_MAX = 255;
    public static final int PASSWORD_MIN = 6;
    public static final int PASSWORD_MAX = 128;
    public static final int DESCRIPTION_MAX = 500;
    public static final int CODE_MAX = 50;
    public static final int VERIFICATION_CODE_MIN = 4;
    public static final int VERIFICATION_CODE_MAX = 10;

    public static final String NAME_PATTERN = "^[\\p{L}][\\p{L}\\s'.-]{1,79}$";
    public static final String ROLE_PATTERN = "^(ADMIN|OPERATOR|FINANCE|CUSTOMER)$";
    public static final String VERIFICATION_CODE_PATTERN = "^[0-9]{4,10}$";
    public static final String PHONE_PATTERN = "^\\+?[0-9]{9,15}$";
}
