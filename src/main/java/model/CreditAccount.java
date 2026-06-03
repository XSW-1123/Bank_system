package model;

import exception.CloseAccountException;

public class CreditAccount extends Account {
    // todo 信用账户类
    private double creditLimit;   // 信用额度

    public CreditAccount(String name, String id, String psw, double creditLimit) {
        super(name, id, psw);
        this.creditLimit = creditLimit;
    }

    @Override
    public void moneyOut(double amount) throws Exception {
        if (getStatus() != AccountStatus.ACTIVE) throw new Exception("账户不可用");
        if (amount <= 0)
            throw new Exception("取款金额必须大于 0");
        if (amount > getBalance() + creditLimit)
            throw new Exception("余额不足，且超出信用额度，无法取款");
        forceSetBalance(getBalance() - amount);
        getTransactionHistory().add(new Info("取款（信用）", amount, getBalance()));
    }

    public void setCreditLimit(double limit) {
        this.creditLimit = limit;
    }

    // 信用账户：透支未还不可销户
    @Override
    public void checkFundsForClose() throws CloseAccountException {
        double b = getBalance();
        if (b < -1e-6)
            throw new CloseAccountException(
                    CloseAccountException.Reason.credit_owed,
                    "当前透支 " + Math.abs(b));
        if (b > 1e-6)
            throw new CloseAccountException(
                    CloseAccountException.Reason.balance_not_zero,
                    "当前余额 " + b);
    }

}
