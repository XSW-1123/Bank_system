package model;

public enum AccountStatus {
    // todo 账户状态枚举类
    ACTIVE("正常"),
    FROZEN("已冻结"),
    CLOSED("已销户");

    private final String desc;
    AccountStatus(String desc) { this.desc = desc; }
    public String getDesc() { return desc; }
}

