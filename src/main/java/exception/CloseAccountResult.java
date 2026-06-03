package exception;

public class CloseAccountResult{
    // todo 结果封装类



    private final String receiptNo;                     // 销户凭证号（唯一标识本次销户）
    private final String accountNumber;                 // 被销户的账号
    private final String holderName;                    // 账户持有人姓名
    private final double refundAmount;                  // 销户时退还的金额（账户余额可能退还现金）
    
    private final String closeTime;                     // 销户操作的时间（可读格式）

    public CloseAccountResult(String receiptNo, String accountNumber, String holderName,
                              double refundAmount, String closeTime) {
        this.receiptNo = receiptNo;
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.refundAmount = refundAmount;
        this.closeTime = closeTime;
    }

    public String toReceipt() {
        return "========== 销户凭证 ==========\n"
                + " 凭证号  ：" + receiptNo       + "\n"
                + " 账  号  ：" + accountNumber   + "\n"
                + " 姓  名  ：" + holderName      + "\n"
                + " 退还金额：" + refundAmount    + " 元\n"
                + " 销户时间：" + closeTime       + "\n"
                + "============================";
    }

    public String getReceiptNo()       { return receiptNo; }
    public String getAccountNumber()   { return accountNumber; }
    public double getRefundAmount()    { return refundAmount; }
}
