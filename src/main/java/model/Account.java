package model;

import exception.CloseAccountException;
import util.EncryptionUtil;

import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

public class Account {
    // todo 银行账户类
    private String accountNumber;          // 账号
    private String holderName;             // 储户姓名
    private String idCard;                 // 身份证号码
    private double balance;                // 存款余额
    private String password;               // 密码
    private List<Info> transactionHistory; // 操作明细

    // 状态字段（销户算法所需）
    private AccountStatus status = AccountStatus.ACTIVE;
    private int           wrongPwdCount = 0;
    private long          lastActiveTime = System.currentTimeMillis();
    private static final int MAX_WRONG_PWD = 3;

    public Account(String holderName, String idCard, String password) {
        this.accountNumber = setNum();
        this.holderName = holderName;
        this.idCard = idCard;
        this.password = hashPassword(password);
        this.balance = 0.0;
        this.transactionHistory = new ArrayList<>();
    }

    // todo  从数据库恢复已有账户
    public Account(String accountNumber, String holderName, String idCard,
                   String passwordHash, double balance,
                   AccountStatus status, long lastActiveTime, int wrongCount) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.idCard = idCard;
        this.password = passwordHash;
        this.balance = balance;
        this.status = status;
        this.lastActiveTime = lastActiveTime;
        this.wrongPwdCount = wrongCount;
        this.transactionHistory = new ArrayList<>();
    }


    public void moneyIn(double amount) throws Exception {
        if (status != AccountStatus.ACTIVE) throw new Exception("账户不可用");
        if (amount <= 0) throw new Exception("存款金额必须大于 0");
        else {
            this.balance += amount;
            this.transactionHistory.add(new Info("存款", amount, balance));
        }
        touch();
    }

    public void moneyOut(double amount) throws Exception {
        if (status != AccountStatus.ACTIVE) throw new Exception("账户不可用");
        if (amount <= 0)         throw new Exception("取款金额必须大于 0");
        if (amount > balance) {
            throw new Exception("余额不足，无法取款");
        }
        balance -= amount;
        this.transactionHistory.add(new Info("取款", amount, balance));
        touch();
    }

    public void showInfo() {
        System.out.println("账号：" + accountNumber);
        System.out.println("姓名：" + holderName);
        System.out.println("身份证号码：" + getMaskedIdCard());
        System.out.println("余额：" + balance);
        System.out.println("状态：" + status.getDesc());
    }

    // 销户专用：身份+密码三层校验
    public void verifyForClose(String inputPwd, String inputIdCard)
            throws CloseAccountException {
        if (status == AccountStatus.CLOSED)
            throw new CloseAccountException(CloseAccountException.Reason.already_closed);
        if (status == AccountStatus.FROZEN)
            throw new CloseAccountException(CloseAccountException.Reason.frozen);
        if (!this.idCard.equals(inputIdCard))
            throw new CloseAccountException(CloseAccountException.Reason.id_card_mismatch);
        if (!this.password.equals(hashPassword(inputPwd))) {
            wrongPwdCount++;
            if (wrongPwdCount >= MAX_WRONG_PWD) {
                this.status = AccountStatus.FROZEN;
                throw new CloseAccountException(CloseAccountException.Reason.too_many_attempts);
            }
            throw new CloseAccountException(
                    CloseAccountException.Reason.password_wrong,
                    "剩余尝试 " + (MAX_WRONG_PWD - wrongPwdCount) + " 次");
        }
        wrongPwdCount = 0;
    }

    /** 资金检查 */
    public void checkFundsForClose() throws CloseAccountException {
        if (Math.abs(balance) > 1e-6)
            throw new CloseAccountException(
                    CloseAccountException.Reason.balance_not_zero,
                    "当前余额 " + balance);
    }

    /** 由 Bank 调用：标记销户终态 */
    public void markClosed() {
        this.status = AccountStatus.CLOSED;
        this.transactionHistory.add(new Info("销户", 0, balance));
    }


    public boolean verifyPassword(String psw) throws Exception {
        if (!this.password.equals(hashPassword(psw))) {
            throw new Exception("密码错误");
        }
        return true;
    }

    public List<Info> getTransactionHistory() {  //查询操作明细
        return transactionHistory;
    }

    public double getBalance() {
        return balance;
    }

    public String getHolderName() {
        return holderName;
    }

    public String getIdCard() {
        return idCard;
    }

    public String getMaskedIdCard() {
        if (idCard.length() <= 10) return idCard;
        return idCard.substring(0, 6) + "********" + idCard.substring(idCard.length() - 4);
    }


    public AccountStatus getStatus() {
        return status;
    }

    public String getPasswordHash() {
        return password;
    }

    public int getWrongPwdCount() {
        return wrongPwdCount;
    }

    public void updateLocalBalance(double newBalance) {
        this.balance = newBalance;
    }

    public void loadHistory(List<Info> history) {
        this.transactionHistory = new ArrayList<>(history);
    }

    public long getLastActiveTime() {
        return lastActiveTime;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    void forceSetBalance(double v) { this.balance = v; }

    // 私有工具
    private static String hashPassword(String raw) {
        try {
            return EncryptionUtil.encryptPassword(raw);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }

    private String setNum() {
        return "Ngc" + System.currentTimeMillis();  //唯一账号
    }

    private void touch() { this.lastActiveTime = System.currentTimeMillis(); }

}
