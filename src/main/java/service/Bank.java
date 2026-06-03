package service;

import exception.CloseAccountException;
import exception.CloseAccountResult;
import model.Account;
import model.AccountStatus;
import model.CreditAccount;
import model.Customer;
import model.Info;
import util.CompoundInterestCalculator;
import util.CreditLimitManager;
import util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;

public class Bank {

    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final PriorityQueue<Customer> serviceQueue = new PriorityQueue<>();

    /* ============ 开户 ============ */
    public Account openAccount(String holderName, String idCard, String password) {
        Account a = new Account(holderName, idCard, password);
        try {
            accountDAO.insert(a);
        } catch (SQLException e) {
            throw new RuntimeException("开户失败：" + e.getMessage(), e);
        }
        return a;
    }

    public CreditAccount openCreditAccount(String holderName, String idCard,
                                           String password, double creditLimit) {
        CreditAccount c = new CreditAccount(holderName, idCard, password, creditLimit);
        try {
            accountDAO.insert(c);
        } catch (SQLException e) {
            throw new RuntimeException("开户失败：" + e.getMessage(), e);
        }
        return c;
    }

    public Account getAccount(String accountNumber) {
        try {
            Account a = accountDAO.findByAccountNumber(accountNumber);
            if (a != null) {
                a.loadHistory(transactionDAO.findByAccountNumber(accountNumber));
            }
            return a;
        } catch (SQLException e) {
            throw new RuntimeException("查询账户失败：" + e.getMessage(), e);
        }
    }

    public void printAllAccountsInfo() {
        try {
            for (Account a : accountDAO.listActiveAccounts()) {
                a.showInfo();
                System.out.println("---------------");
            }
        } catch (SQLException e) {
            System.err.println("查询所有账户失败：" + e.getMessage());
        }
    }

    public List<Account> listActiveAccounts() {
        try {
            return accountDAO.listActiveAccounts();
        } catch (SQLException e) {
            throw new RuntimeException("查询活跃账户失败：" + e.getMessage(), e);
        }
    }

    /* ============ 存款 ============ */
    public void deposit(String accountNumber, double amount) throws Exception {
        Connection conn = DBUtil.getConnection();
        try {
            conn.setAutoCommit(false);

            Account a = accountDAO.findByAccountNumberInTx(conn, accountNumber);
            if (a == null) throw new Exception("账户不存在");
            if (a.getStatus() != AccountStatus.ACTIVE) throw new Exception("账户不可用");

            double newBalance = a.getBalance() + amount;
            accountDAO.updateBalanceAndStatus(conn, accountNumber, newBalance, AccountStatus.ACTIVE);
            transactionDAO.insert(conn, accountNumber,
                    new Info("存款", amount, newBalance));

            conn.commit();
            a.updateLocalBalance(newBalance);
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.close();
        }
    }

    /* ============ 取款 ============ */
    public void withdraw(String accountNumber, double amount) throws Exception {
        Connection conn = DBUtil.getConnection();
        try {
            conn.setAutoCommit(false);

            Account a = accountDAO.findByAccountNumberInTx(conn, accountNumber);
            if (a == null) throw new Exception("账户不存在");
            if (a.getStatus() != AccountStatus.ACTIVE) throw new Exception("账户不可用");
            if (amount > a.getBalance()) throw new Exception("余额不足");

            double newBalance = a.getBalance() - amount;
            accountDAO.updateBalanceAndStatus(conn, accountNumber, newBalance, AccountStatus.ACTIVE);
            transactionDAO.insert(conn, accountNumber,
                    new Info("取款", amount, newBalance));

            conn.commit();
            a.updateLocalBalance(newBalance);
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.close();
        }
    }

    /* ============ 转账 ============ */
    public void transfer(String fromNo, String toNo, double amount) throws Exception {
        if (amount <= 0) throw new Exception("转账金额必须大于 0");

        Connection conn = DBUtil.getConnection();
        try {
            conn.setAutoCommit(false);

            Account from = accountDAO.findByAccountNumberInTx(conn, fromNo);
            if (from == null) throw new Exception("转出账户不存在");
            if (from.getStatus() != AccountStatus.ACTIVE) throw new Exception("转出账户不可用");
            if (amount > from.getBalance()) throw new Exception("转出账户余额不足");

            Account to = accountDAO.findByAccountNumberInTx(conn, toNo);
            if (to == null) throw new Exception("转入账户不存在");
            if (to.getStatus() != AccountStatus.ACTIVE) throw new Exception("转入账户不可用");

            double fromNewBalance = from.getBalance() - amount;
            double toNewBalance = to.getBalance() + amount;

            accountDAO.updateBalanceAndStatus(conn, fromNo, fromNewBalance, AccountStatus.ACTIVE);
            accountDAO.updateBalanceAndStatus(conn, toNo, toNewBalance, AccountStatus.ACTIVE);

            transactionDAO.insert(conn, fromNo,
                    new Info("转账转出", amount, fromNewBalance));
            transactionDAO.insert(conn, toNo,
                    new Info("转账转入", amount, toNewBalance));

            conn.commit();
            from.updateLocalBalance(fromNewBalance);
            to.updateLocalBalance(toNewBalance);
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.close();
        }
    }

    /* ============ 销户主算法 ============ */
    public CloseAccountResult closeAccount(String accountNumber,
                                           String inputPassword,
                                           String inputIdCard,
                                           boolean userConfirmed)
            throws CloseAccountException {
        Account account = getAccount(accountNumber);
        if (account == null)
            throw new CloseAccountException(CloseAccountException.Reason.account_not_found);

        account.verifyForClose(inputPassword, inputIdCard);

        if (!userConfirmed)
            throw new CloseAccountException(CloseAccountException.Reason.cancelled);

        double refund = 0.0;
        double original = account.getBalance();
        if (original > 1e-6) {
            try {
                account.moneyOut(original);
                refund = original;
            } catch (Exception e) {
                throw new CloseAccountException(
                        CloseAccountException.Reason.balance_not_zero, e.getMessage());
            }
        }
        try {
            account.checkFundsForClose();
        } catch (CloseAccountException e) {
            if (refund > 0) {
                try { account.moneyIn(refund); } catch (Exception ignore) {}
            }
            throw e;
        }

        account.markClosed();
        try {
            accountDAO.updateStatus(accountNumber, AccountStatus.CLOSED);
            transactionDAO.insertAutoCommit(accountNumber,
                    new Info("销户", 0, account.getBalance()));
        } catch (SQLException e) {
            throw new CloseAccountException(
                    CloseAccountException.Reason.archive_failed, e.getMessage());
        }

        String closeTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String receiptNo = generateReceiptNo();
        return new CloseAccountResult(
                receiptNo, accountNumber, account.getHolderName(),
                refund, closeTime);
    }

    /** 系统级销户：免密，仅限零余额僵尸账户 */
    public CloseAccountResult closeAccountBySystem(String accountNumber, String operator)
            throws CloseAccountException {
        Account account = getAccount(accountNumber);
        if (account == null)
            throw new CloseAccountException(CloseAccountException.Reason.account_not_found);
        if (Math.abs(account.getBalance()) > 1e-6)
            throw new CloseAccountException(
                    CloseAccountException.Reason.balance_not_zero,
                    "系统销户仅支持零余额账户");

        account.markClosed();
        try {
            accountDAO.updateStatus(accountNumber, AccountStatus.CLOSED);
            transactionDAO.insertAutoCommit(accountNumber,
                    new Info("系统销户", 0, 0));
        } catch (SQLException e) {
            throw new CloseAccountException(
                    CloseAccountException.Reason.archive_failed, e.getMessage());
        }

        String closeTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String receiptNo = generateReceiptNo();
        return new CloseAccountResult(receiptNo, accountNumber,
                account.getHolderName(), 0.0, closeTime);
    }

    /* ============ 复利预测 ============ */
    public double calculateProjectedInterest(String accountNumber,
                                              double annualRate,
                                              int years,
                                              int compoundsPerYear) {
        Account a = getAccount(accountNumber);
        if (a == null) throw new RuntimeException("账户不存在");
        return CompoundInterestCalculator.calculate(
                a.getBalance(), annualRate, years, compoundsPerYear);
    }

    /* ============ 信用额度批量分配 ============ */
    public Map<CreditAccount, Double> autoAllocateCreditLimits() {
        List<CreditAccount> creditAccounts = new ArrayList<>();
        try {
            for (Account a : accountDAO.listActiveAccounts()) {
                if (a instanceof CreditAccount) {
                    creditAccounts.add((CreditAccount) a);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询信用账户失败：" + e.getMessage(), e);
        }
        Map<CreditAccount, Double> result = CreditLimitManager.allocate(creditAccounts);
        for (CreditAccount ca : creditAccounts) {
            try {
                accountDAO.updateBalance(ca.getAccountNumber(), ca.getBalance());
            } catch (SQLException e) {
                System.err.println("同步信用额度失败：" + e.getMessage());
            }
        }
        return result;
    }

    /* ============ VIP 客户排队 ============ */
    public void enqueueCustomer(String name, int priority) {
        serviceQueue.offer(new Customer(name, priority));
    }

    public Customer dequeueNextCustomer() {
        return serviceQueue.poll();
    }

    public Customer peekNextCustomer() {
        return serviceQueue.peek();
    }

    public int queueSize() {
        return serviceQueue.size();
    }

    public List<Customer> getQueueSnapshot() {
        List<Customer> snapshot = new ArrayList<>(serviceQueue);
        snapshot.sort(null);
        return snapshot;
    }

    /* ============ 持久化（停用，由 DAO 实时写入） ============ */
    public void loadAllAccounts() {
    }

    public void saveAllAccounts() {
    }

    /* ============ 私有工具 ============ */
    private String generateReceiptNo() {
        return String.format("RCP%d%03d",
                System.currentTimeMillis(), new Random().nextInt(1000));
    }
}