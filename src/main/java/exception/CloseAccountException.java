package exception;

public class CloseAccountException extends Exception {
    // todo 异常类
    private static final long serialVersionUID = 1L;     // 给可序列化类加的一个版本标签
    public enum Reason {
        account_not_found ("账户不存在"),
        already_closed    ("账户已销户，不可重复操作"),
        frozen            ("账户已冻结，请先解冻"),
        id_card_mismatch  ("身份证与开户信息不匹配"),
        password_wrong    ("密码错误"),
        too_many_attempts ("密码错误次数过多，账户已冻结"),
        balance_not_zero  ("余额不为零"),
        credit_owed       ("信用账户存在透支欠款，请先还清"),
        archive_failed    ("归档写入失败，已回滚"),
        cancelled         ("用户取消操作");

        private final String msg;
        Reason(String msg) { this.msg = msg; }
        public String getMsg() { return msg; }
    }

    private final Reason reason;

    // 构造器
    public CloseAccountException(Reason reason) {
        super(reason.getMsg());
        this.reason = reason;
    }

    public CloseAccountException(Reason reason, String detail) {
        super(reason.getMsg() + "（" + detail + "）");
        this.reason = reason;
    }

    public Reason getReason() { return reason; }
}