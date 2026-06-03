package ui;

import model.Account;
import service.Bank;
import thread.ClockThread;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainMenuFrame extends JFrame {
    // todo 主菜单页面

    private final Account account;
    private final Bank bank;
    private JLabel      infoLabel;
    private JLabel      clockLabel;
    private ClockThread clockThread;

    public MainMenuFrame(Account account, Bank bank) {
        this.account = account;
        this.bank    = bank;

        setTitle("ATM - 主菜单");
        setSize(460, 480);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setContentPane(new BackgroundPanel());
        setLayout(new BorderLayout(10, 10));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (clockThread != null) clockThread.stop();
                dispose();
            }
        });

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        infoLabel = new JLabel("", SwingConstants.CENTER);
        infoLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        infoLabel.setForeground(ATMTheme.TEXT);
        infoLabel.setOpaque(true);
        infoLabel.setBackground(Color.WHITE);
        infoLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        refreshInfo();
        RoundedPanel card = new RoundedPanel();
        card.setLayout(new BorderLayout());
        card.add(infoLabel, BorderLayout.CENTER);
        top.add(card, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        /* ═══ 中间：3 × 2 按钮网格 ═══ */
        JPanel grid = new JPanel(new GridLayout(3, 2, 15, 15));
        grid.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        grid.setOpaque(false);

        ATMButton btnMoneyIn = new ATMButton("存    款", ATMTheme.SUCCESS);
        ATMButton btnMoneyOut = new ATMButton("取    款", ATMTheme.PRIMARY);
        ATMButton btnBalance  = new ATMButton("查询余额", new Color(255, 160, 0));
        ATMButton btnHistory  = new ATMButton("查询明细", new Color(128, 0, 128));
        ATMButton btnClose    = new ATMButton("销    户", ATMTheme.DANGER);
        ATMButton btnLogout   = new ATMButton("退    出", ATMTheme.SUB_TEXT);

        grid.add(btnMoneyIn);  grid.add(btnMoneyOut);
        grid.add(btnBalance);  grid.add(btnHistory);
        grid.add(btnClose);    grid.add(btnLogout);
        add(grid, BorderLayout.CENTER);

        /* ═══ 底部：时钟 ═══ */
        clockLabel = new JLabel("", SwingConstants.CENTER);
        clockLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        clockLabel.setForeground(ATMTheme.SUB_TEXT);
        clockLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        add(clockLabel, BorderLayout.SOUTH);
        clockThread = new ClockThread(clockLabel);
        clockThread.start();

        /* ═══ 按钮事件 ═══ */
        btnMoneyIn.addActionListener(e ->
                openOperation(OperationFrame.Mode.money_in));

        btnMoneyOut.addActionListener(e ->
                openOperation(OperationFrame.Mode.money_out));

        btnBalance.addActionListener(e ->
                openOperation(OperationFrame.Mode.balance));

        btnHistory.addActionListener(e ->
                openOperation(OperationFrame.Mode.history));

        btnClose.addActionListener(e ->
                openOperation(OperationFrame.Mode.close_account));

        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
    }

    // 私有工具
    /* —————— 打开操作界面 —————— */
    private void openOperation(OperationFrame.Mode mode) {
        new OperationFrame(account, mode, this, bank).setVisible(true);
        this.setVisible(false);
    }

    /** 从操作页返回时刷新信息 */
    public void returnFromOperation() {
        Account fresh = bank.getAccount(account.getAccountNumber());
        if (fresh != null) {
            this.account.updateLocalBalance(fresh.getBalance());
        }
        refreshInfo();
        this.setVisible(true);
    }

    private void refreshInfo() {
        infoLabel.setText(String.format(
                "<html><center>"
                        + "欢迎您，<b>%s</b><br>"
                        + "账号：%s<br>"
                        + "余额：¥ %.2f　　状态：%s"
                        + "</center></html>",
                account.getHolderName(),
                account.getAccountNumber(),
                account.getBalance(),
                account.getStatus().getDesc()));
    }

    }
