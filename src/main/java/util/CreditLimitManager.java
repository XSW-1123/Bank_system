package util;

import model.CreditAccount;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CreditLimitManager {
    // todo 贪心分配信用额度类

    /** 贪心策略：余额越多，分配额度越大（按余额降序处理），额度 = 余额 × 0.5 */
    public static Map<CreditAccount, Double> allocate(List<CreditAccount> accounts) {
        List<CreditAccount> sorted = new ArrayList<>(accounts);
        sorted.sort((a, b) -> Double.compare(b.getBalance(), a.getBalance()));
        Map<CreditAccount, Double> result = new LinkedHashMap<>();
        for (CreditAccount ca : sorted) {
            double limit = ca.getBalance() * 0.5;
            ca.setCreditLimit(limit);
            result.put(ca, limit);
            System.out.println("账户 " + ca.getAccountNumber() + " 分配额度：" + limit);
        }
        return result;
    }
}
