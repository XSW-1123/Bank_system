package util;

public class CompoundInterestCalculator {
    // todo 复利计算器工具类

    public static double calculate(double principal, double rate, int years, int n) {
        if (principal < 0) throw new IllegalArgumentException("本金不能为负");
        if (rate < 0) throw new IllegalArgumentException("利率不能为负");
        if (years < 0) throw new IllegalArgumentException("年数不能为负");
        if (n <= 0) throw new IllegalArgumentException("复利次数必须大于0");
        return principal * Math.pow(1 + rate / n, n * years);
    }
}
