package model;

public class Customer implements Comparable<Customer>{
    // todo 排队客户类（用于优先队列）  是否为会员
    private String name;
    private int priority;  // 数值越大优先级越高

    public Customer(String name, int priority) {
        this.name = name;
        this.priority = priority;
    }

    public String getName() {
        return name;
    }

    public int getPriority() {
        return priority;
    }
    @Override
    public int compareTo(Customer other) {
        // 降序：高优先级先出队
        return Integer.compare(other.priority, this.priority);
    }

    @Override
    public String toString() {
        return name + " (Priority: " + priority + ")";
    }
}
