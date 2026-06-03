package ui;

import exception.CloseAccountException;
import exception.CloseAccountResult;
import model.Account;
import model.Info;
import service.Bank;
import thread.ClockThread;
import util.SortTransactions;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;


public class OperationFrame extends JFrame {
    // todo 操作页面

    /** 操作类型枚举 */
    public enum Mode {
        money_in("存款"), money_out("取款"), balance("查询余额"),
        history("查询明细"), close_account("销户");

        private final String title;
        Mode(String title) { this.title = title; }
        public String getTitle() { return title; }
    }

    private final Account account;
    private final Bank bank;
    private final Mode          mode;
    private final MainMenuFrame parent;
    private JLabel              clockLabel;
    private ClockThread clockThread;

    public OperationFrame(Account account, Mode mode, MainMenuFrame parent, Bank bank) {
        this.account = account;
        this.bank    = bank;
        this.mode    = mode;
        this.parent  = parent;

        setTitle("ATM - " + mode.getTitle());
        setSize(520, 480);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setContentPane(new BackgroundPanel());
        setLayout(new BorderLayout(10, 10));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (clockThread != null) clockThread.stop();
                goBack();
            }
        });

        /* ═══ 顶部标题 ═══ */
        JLabel header = new JLabel(mode.getTitle(),
                SwingConstants.CENTER);
        header.setFont(new Font("微软雅黑", Font.BOLD, 22));
        header.setForeground(ATMTheme.TEXT);
        header.setBorder(BorderFactory.createEmptyBorder(12, 0, 5, 0));
        add(header, BorderLayout.NORTH);

        RoundedPanel card = new RoundedPanel();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JPanel content = buildContentPanel();
        card.add(content, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        JButton backBtn = new JButton("← 返回主菜单");
        backBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        backBtn.addActionListener(e -> goBack());
        bottom.add(backBtn, BorderLayout.WEST);

        clockLabel = new JLabel("", SwingConstants.CENTER);
        clockLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        clockLabel.setForeground(ATMTheme.SUB_TEXT);
        bottom.add(clockLabel, BorderLayout.CENTER);
        bottom.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        add(bottom, BorderLayout.SOUTH);

        clockThread = new ClockThread(clockLabel);
        clockThread.start();
    }


    // 根据 Mode 构建不同的中间面板
    private JPanel buildContentPanel() {
        switch (mode) {
            case money_in:       return buildMoneyInPanel();
            case money_out:      return buildMoneyOutPanel();
            case balance:       return buildBalancePanel();
            case history:       return buildHistoryPanel();
            case close_account: return buildClosePanel();
            default:            return new JPanel();
        }
    }

    /* ========== 存款面板 ========== */
    private JPanel buildMoneyInPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints g = gbc();

        g.gridy = 0;
        p.add(new JLabel("当前余额：¥ " +
                String.format("%.2f", account.getBalance())), g);

        g.gridy = 1;
        p.add(new JLabel("存款金额（元）："), g);
        JTextField amountField = new JTextField(15);
        g.gridy = 2;
        p.add(amountField, g);

        // 快捷金额按钮
        JPanel quick = new JPanel(new FlowLayout());
        quick.setOpaque(false);
        for (int v : new int[]{100, 500, 1000, 5000}) {
            JButton b = new JButton("¥" + v);
            b.addActionListener(e -> amountField.setText(String.valueOf(v)));
            quick.add(b);
        }
        g.gridy = 3;
        p.add(quick, g);

        ATMButton confirm = new ATMButton("确 认 存 款", ATMTheme.SUCCESS);
        g.gridy = 4;
        p.add(confirm, g);

        JLabel resultLabel = new JLabel(" ", SwingConstants.CENTER);
        resultLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        g.gridy = 5;
        p.add(resultLabel, g);

        confirm.addActionListener(e -> {
            try {
                double amt = Double.parseDouble(amountField.getText().trim());
                bank.deposit(account.getAccountNumber(), amt);
                account.updateLocalBalance(account.getBalance() + amt);
                account.getTransactionHistory().add(new Info("存款", amt, account.getBalance()));
                resultLabel.setForeground(ATMTheme.SUCCESS);
                resultLabel.setText("存款成功！当前余额：¥ "
                        + String.format("%.2f", account.getBalance()));
                amountField.setText("");
            } catch (NumberFormatException nfe) {
                resultLabel.setForeground(ATMTheme.DANGER);
                resultLabel.setText("请输入有效数字！");
            } catch (Exception ex) {
                resultLabel.setForeground(ATMTheme.DANGER);
                resultLabel.setText(ex.getMessage());
            }
        });

        return p;
    }

    /* ========== 取款面板 ========== */
    private JPanel buildMoneyOutPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints g = gbc();

        g.gridy = 0;
        p.add(new JLabel("当前余额：¥ "
                + String.format("%.2f", account.getBalance())), g);

        g.gridy = 1;
        p.add(new JLabel("取款金额（元）："), g);
        JTextField amountField = new JTextField(15);
        g.gridy = 2;
        p.add(amountField, g);

        JPanel quick = new JPanel(new FlowLayout());
        quick.setOpaque(false);
        for (int v : new int[]{100, 500, 1000, 2000, 5000}) {
            JButton b = new JButton("¥" + v);
            b.addActionListener(e -> amountField.setText(String.valueOf(v)));
            quick.add(b);
        }
        g.gridy = 3;
        p.add(quick, g);

        ATMButton confirm = new ATMButton("确 认 取 款", ATMTheme.PRIMARY);
        g.gridy = 4;
        p.add(confirm, g);

        JLabel resultLabel = new JLabel(" ", SwingConstants.CENTER);
        resultLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        g.gridy = 5;
        p.add(resultLabel, g);

        confirm.addActionListener(e -> {
            try {
                double amt = Double.parseDouble(amountField.getText().trim());
                bank.withdraw(account.getAccountNumber(), amt);
                account.updateLocalBalance(account.getBalance() - amt);
                account.getTransactionHistory().add(new Info("取款", amt, account.getBalance()));
                resultLabel.setForeground(ATMTheme.SUCCESS);
                resultLabel.setText("取款成功！当前余额：¥ "
                        + String.format("%.2f", account.getBalance()));
                amountField.setText("");
            } catch (NumberFormatException nfe) {
                resultLabel.setForeground(ATMTheme.DANGER);
                resultLabel.setText("请输入有效数字！");
            } catch (Exception ex) {
                resultLabel.setForeground(ATMTheme.DANGER);
                resultLabel.setText(ex.getMessage());
            }
        });

        return p;
    }

    /* ========== 余额查询面板 ========== */
    private JPanel buildBalancePanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints g = gbc();

        g.gridy = 0;
        JLabel nameL = new JLabel("姓名：" + account.getHolderName());
        nameL.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        nameL.setForeground(ATMTheme.TEXT);
        p.add(nameL, g);

        g.gridy = 1;
        JLabel accL = new JLabel("账号：" + account.getAccountNumber());
        accL.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        accL.setForeground(ATMTheme.TEXT);
        p.add(accL, g);

        g.gridy = 2;
        JLabel idL = new JLabel("身份证：" + account.getMaskedIdCard());
        idL.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        idL.setForeground(ATMTheme.SUB_TEXT);
        p.add(idL, g);

        g.gridy = 3;
        JLabel balL = new JLabel(String.format("余额：¥ %.2f", account.getBalance()));
        balL.setFont(new Font("微软雅黑", Font.BOLD, 26));
        balL.setForeground(ATMTheme.SUCCESS);
        p.add(balL, g);

        g.gridy = 4;
        JLabel statusL = new JLabel("状态：" + account.getStatus().getDesc());
        statusL.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        statusL.setForeground(ATMTheme.SUB_TEXT);
        p.add(statusL, g);

        return p;
    }

    /* ========== 操作明细面板（含排序） ========== */
    private JPanel buildHistoryPanel() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // 排序按钮栏
        JPanel sortBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sortBar.setOpaque(false);
        sortBar.add(new JLabel("排序方式："));
        JButton byDate   = new JButton("按时间");
        JButton byAmount = new JButton("按金额");
        JButton byType   = new JButton("按类型");
        sortBar.add(byDate); sortBar.add(byAmount); sortBar.add(byType);
        p.add(sortBar, BorderLayout.NORTH);

        // 明细表格
        String[] cols = {"#", "操作类型", "金额 (¥)", "余额 (¥)", "时间"};
        HistoryTableModel tableModel = new HistoryTableModel(cols);
        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowHeight(24);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(235, 240, 245));
        table.setGridColor(new Color(230, 230, 230));
        table.setShowGrid(true);

        // 渲染器
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(160);
        for (int i = 0; i < 5; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        p.add(new JScrollPane(table), BorderLayout.CENTER);

        // 填充数据的方法
        Runnable refresh = () -> {
            List<Info> list = account.getTransactionHistory();
            Object[][] data = new Object[list.size()][5];
            for (int idx = 0; idx < list.size(); idx++) {
                Info i = list.get(idx);
                data[idx][0] = idx + 1;
                data[idx][1] = i.getType();
                data[idx][2] = String.format("%.2f", i.getAmount());
                data[idx][3] = String.format("%.2f", i.getRemainBalance());
                data[idx][4] = i.getDate();
            }
            tableModel.setData(data);
        };
        refresh.run(); // 初始加载

        byDate.addActionListener(e -> {
            SortTransactions.sortByDate(account.getTransactionHistory());
            refresh.run();
        });
        byAmount.addActionListener(e -> {
            SortTransactions.sortByAmount(account.getTransactionHistory());
            refresh.run();
        });
        byType.addActionListener(e -> {
            SortTransactions.sortByType(account.getTransactionHistory());
            refresh.run();
        });

        return p;
    }

    /* ========== 销户面板 ========== */
    private JPanel buildClosePanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints g = gbc();

        g.gridy = 0;
        JLabel warn = new JLabel("⚠ 销户后不可恢复，请谨慎操作！");
        warn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        warn.setForeground(ATMTheme.DANGER);
        p.add(warn, g);

        g.gridy = 1;
        p.add(new JLabel("当前余额：¥ "
                + String.format("%.2f", account.getBalance())), g);

        g.gridy = 2;
        p.add(new JLabel("请输入身份证号码："), g);
        JTextField idField = new JTextField(18);
        g.gridy = 3;
        p.add(idField, g);

        g.gridy = 4;
        p.add(new JLabel("请输入密码："), g);
        JPasswordField pwdField = new JPasswordField(18);
        g.gridy = 5;
        JPanel pwdPanel = new JPanel(new BorderLayout(0, 0));
        pwdPanel.setOpaque(false);
        pwdPanel.add(pwdField, BorderLayout.CENTER);
        pwdPanel.add(createEyeToggle(pwdField), BorderLayout.EAST);
        p.add(pwdPanel, g);

        ATMButton confirm = new ATMButton("确 认 销 户", ATMTheme.DANGER);
        g.gridy = 6;
        p.add(confirm, g);

        JLabel resultLabel = new JLabel(" ", SwingConstants.CENTER);
        resultLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        g.gridy = 7;
        p.add(resultLabel, g);

        confirm.addActionListener(e -> {
            String id  = idField.getText().trim();
            String pwd = new String(pwdField.getPassword());

            if (id.isEmpty() || pwd.isEmpty()) {
                resultLabel.setForeground(ATMTheme.DANGER);
                resultLabel.setText("身份证和密码不能为空！");
                return;
            }

            // 二次确认弹窗
            int opt = JOptionPane.showConfirmDialog(this,
                    "您确定要销户吗？\n余额将自动退还，此操作不可撤销！",
                    "最终确认", JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (opt != JOptionPane.YES_OPTION) {
                resultLabel.setForeground(ATMTheme.SUB_TEXT);
                resultLabel.setText("已取消。");
                return;
            }

            try {
                CloseAccountResult r = LoginFrame.BANK.closeAccount(
                        account.getAccountNumber(), pwd, id, true);

                // 销户成功 → 显示凭证 → 回到登录页
                JTextArea receipt = new JTextArea(r.toReceipt());
                receipt.setEditable(false);
                receipt.setFont(new Font("Monospaced", Font.PLAIN, 13));
                receipt.setBackground(Color.WHITE);
                receipt.setForeground(ATMTheme.TEXT);
                receipt.setCaretColor(ATMTheme.TEXT);
                JScrollPane sp = new JScrollPane(receipt);
                sp.setPreferredSize(new Dimension(420, 200));
                JOptionPane.showMessageDialog(this, sp,
                        "销户成功", JOptionPane.INFORMATION_MESSAGE);

                // 直接回到登录页（不再回主菜单）
                new LoginFrame().setVisible(true);
                if (parent != null) parent.dispose();
                this.dispose();

            } catch (CloseAccountException ce) {
                resultLabel.setForeground(ATMTheme.DANGER);
                resultLabel.setText("失败：" + ce.getMessage());
            }
        });

        return p;
    }


    /* ═══════ 私有工具 ═══════ */
    private void goBack() {
        if (parent != null) parent.returnFromOperation();
        this.dispose();
    }

    private GridBagConstraints gbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets    = new Insets(6, 10, 6, 10);
        g.fill      = GridBagConstraints.HORIZONTAL;
        g.gridx     = 0;
        g.gridwidth = 1;
        g.weightx   = 1;
        return g;
    }

    private JButton createEyeToggle(JPasswordField field) {
        JButton btn = new JButton("\uD83D\uDC41");
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText("显示/隐藏密码");
        btn.addActionListener(e -> {
            if (field.getEchoChar() == 0) {
                field.setEchoChar('\u25CF');
                btn.setText("\uD83D\uDC41");
            } else {
                field.setEchoChar((char) 0);
                btn.setText("\u25C9");
            }
        });
        return btn;
    }

    private static class HistoryTableModel extends AbstractTableModel {
        private final String[] columns;
        private Object[][] data = new Object[0][0];

        HistoryTableModel(String[] columns) {
            this.columns = columns;
        }

        void setData(Object[][] data) {
            this.data = data;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() { return data.length; }

        @Override
        public int getColumnCount() { return columns.length; }

        @Override
        public String getColumnName(int col) { return columns[col]; }

        @Override
        public Object getValueAt(int row, int col) { return data[row][col]; }

        @Override
        public boolean isCellEditable(int row, int col) { return false; }
    }

    }
