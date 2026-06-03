package util;

import model.Info;

import java.util.Comparator;
import java.util.List;

public class SortTransactions {
    // todo 操作明细排序类

    public static void sortByDate(List<Info> list) {
        list.sort(Comparator.comparing(Info::getDate));
    }

    public static void sortByAmount(List<Info> list) {
        list.sort(Comparator.comparingDouble(Info::getAmount));
    }

    public static void sortByType(List<Info> list) {
        list.sort(Comparator.comparing(Info::getType));
    }
}
