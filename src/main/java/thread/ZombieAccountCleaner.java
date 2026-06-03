package thread;

import model.Account;
import service.Bank;

import java.util.Comparator;
import java.util.PriorityQueue;

public class ZombieAccountCleaner implements Runnable {
    // todo 僵尸账户排查线程

    private final Bank bank;
    /** 2 年未活动 */
    private static final long DORMANT_MS = 2L * 365 * 24 * 60 * 60 * 1000;

    public ZombieAccountCleaner(Bank bank) { this.bank = bank; }

    @Override
    public void run() {
        PriorityQueue<Account> pq = new PriorityQueue<>(
                Comparator.comparingLong(Account::getLastActiveTime));

        for (Account a : bank.listActiveAccounts()) {
            if (System.currentTimeMillis() - a.getLastActiveTime() > DORMANT_MS
                    && Math.abs(a.getBalance()) < 1e-6) {
                pq.offer(a);
            }
        }
        while (!pq.isEmpty()) {
            Account z = pq.poll();
            try {
                bank.closeAccountBySystem(z.getAccountNumber(), "SYS_CLEANER");
            } catch (Exception ignored) {}
        }
    }
}
