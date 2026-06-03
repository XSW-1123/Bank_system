package model;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Info implements Comparable<Info>, Serializable {
    // todo 操作明细类
    private static final long serialVersionUID = 1L;

    private String type;
    private double amount;
    private double remainBalance;
    private String date;

    public Info(String type, double amount, double remainBalance) {
        this.type = type;
        this.amount = amount;
        this.remainBalance = remainBalance;
        this.date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public double getRemainBalance() {
        return remainBalance;
    }

    public String getDate() {
        return date;
    }

    @Override
    public int compareTo(Info o) {
        return this.date.compareTo(o.date);
    }
}