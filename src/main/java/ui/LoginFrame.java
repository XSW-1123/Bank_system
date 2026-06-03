package ui;

import model.Account;
import service.Bank;
import thread.ClockThread;
import thread.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class LoginFrame extends JFrame {
    // todo 登陆页面

    public static final Bank BANK = new Bank();

    private JTextField     accountField;
    private JPasswordField passwordField;
    private JLabel         clockLabel;
    private ClockThread clockThread;
    private SessionManager sessionManager;

    public LoginFrame() {
        sessionManager = new SessionManager();
        sessionManager.touch();

        setTitle("ATM - 登录");
        setSize(440, 420);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setContentPane(new BackgroundPanel());
        setLayout(new GridBagLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (clockThread != null) clockThread.stop();
                dispose();
            }
        });

        /* ═══ 白色卡片容器 ═══ */
        RoundedPanel card = new RoundedPanel();
        card.setLayout(new BorderLayout(15, 15));
        card.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        card.setPreferredSize(new Dimension(380, 330));

        JLabel title = new JLabel("ATM 系统登录", SwingConstants.CENTER);
        title.setFont(ATMTheme.TITLE_FONT);
        title.setForeground(ATMTheme.TEXT);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        card.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 5, 6, 5);
        g.fill   = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0;
        form.add(new JLabel("账  号："), g);
        g.gridx = 1; g.weightx = 1;
        accountField = new JTextField(16);
        styleInput(accountField);
        form.add(accountField, g);

        g.gridx = 0; g.gridy = 1; g.weightx = 0;
        form.add(new JLabel("密  码："), g);
        g.gridx = 1; g.weightx = 1;
        passwordField = new JPasswordField(16);
        styleInput(passwordField);
        JPanel pwdPanel = new JPanel(new BorderLayout(0, 0));
        pwdPanel.setOpaque(false);
        pwdPanel.add(passwordField, BorderLayout.CENTER);
        pwdPanel.add(createEyeToggle(passwordField), BorderLayout.EAST);
        form.add(pwdPanel, g);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; g.weightx = 0;
        ATMButton loginBtn = new ATMButton("登    录", ATMTheme.PRIMARY);
        form.add(loginBtn, g);

        g.gridy = 3;
        ATMButton registerBtn = new ATMButton("开    户", ATMTheme.SUCCESS);
        form.add(registerBtn, g);

        card.add(form, BorderLayout.CENTER);

        clockLabel = new JLabel("", SwingConstants.CENTER);
        clockLabel.setFont(new Font("Consolas", Font.PLAIN, 13));
        clockLabel.setForeground(ATMTheme.SUB_TEXT);
        card.add(clockLabel, BorderLayout.SOUTH);
        clockThread = new ClockThread(clockLabel);
        clockThread.start();

        GridBagConstraints frameGbc = new GridBagConstraints();
        frameGbc.insets = new Insets(20, 20, 20, 20);
        add(card, frameGbc);

        /* ═══ 事件绑定 ═══ */
        loginBtn.addActionListener(e -> doLogin());
        registerBtn.addActionListener(e -> doRegister());

        // 回车键也能登录
        passwordField.addActionListener(e -> doLogin());
    }

    /* —————— 登录逻辑 —————— */
    private void doLogin() {
        if (sessionManager.isLocked()) {
            showMsg("登录锁定中，请稍后再试。");
            return;
        }

        String accNo = accountField.getText().trim();
        String pwd = new String(passwordField.getPassword());

        if (accNo.isEmpty() || pwd.isEmpty()) {
            showMsg("账号和密码不能为空！");
            return;
        }

        Account account = BANK.getAccount(accNo);
        if (account == null) {
            sessionManager.recordWrongAttempt();
            long wait = sessionManager.tryAcquire();
            if (wait > 0) showMsg("账户不存在，请等待 " + wait + " 秒后再试。");
            else showMsg("账户不存在，请检查账号或先开户。");
            return;
        }

        try {
            account.verifyPassword(pwd);
            sessionManager.recordSuccess();
        } catch (Exception ex) {
            sessionManager.recordWrongAttempt();
            long wait = sessionManager.tryAcquire();
            if (wait > 0) showMsg(ex.getMessage() + " 请等待 " + wait + " 秒后再试。");
            else showMsg(ex.getMessage());
            return;
        }

        sessionManager.touch();
        new MainMenuFrame(account, BANK).setVisible(true);
        this.dispose();
    }
    /* —————— 开户逻辑（弹出对话框） —————— */
    private void doRegister() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 5, 6, 5);
        g.fill   = GridBagConstraints.HORIZONTAL;

        JTextField nameField  = new JTextField(16);
        JTextField idField    = new JTextField(16);
        JPasswordField pwdF1  = new JPasswordField(16);
        JPasswordField pwdF2  = new JPasswordField(16);
        styleInput(nameField); styleInput(idField);
        styleInput(pwdF1); styleInput(pwdF2);

        g.gridx = 0; g.gridy = 0;
        panel.add(new JLabel("姓　　名："), g);
        g.gridx = 1; g.weightx = 1;
        panel.add(nameField, g);

        g.gridx = 0; g.gridy = 1; g.weightx = 0;
        panel.add(new JLabel("身份证号："), g);
        g.gridx = 1; g.weightx = 1;
        panel.add(idField, g);

        g.gridx = 0; g.gridy = 2; g.weightx = 0;
        panel.add(new JLabel("设置密码："), g);
        g.gridx = 1; g.weightx = 1;
        JPanel pwdPanel1 = new JPanel(new BorderLayout(0, 0));
        pwdPanel1.setOpaque(false);
        pwdPanel1.add(pwdF1, BorderLayout.CENTER);
        pwdPanel1.add(createEyeToggle(pwdF1), BorderLayout.EAST);
        panel.add(pwdPanel1, g);

        g.gridx = 0; g.gridy = 3; g.weightx = 0;
        panel.add(new JLabel("确认密码："), g);
        g.gridx = 1; g.weightx = 1;
        JPanel pwdPanel2 = new JPanel(new BorderLayout(0, 0));
        pwdPanel2.setOpaque(false);
        pwdPanel2.add(pwdF2, BorderLayout.CENTER);
        pwdPanel2.add(createEyeToggle(pwdF2), BorderLayout.EAST);
        panel.add(pwdPanel2, g);

        int opt = JOptionPane.showOptionDialog(this,
                panel, "开户",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                new String[]{"确认开户", "取消"},
                "确认开户");

        if (opt != 0) return;

        String name = nameField.getText().trim();
        String id   = idField.getText().trim();
        String p1   = new String(pwdF1.getPassword());
        String p2   = new String(pwdF2.getPassword());

        if (name.isEmpty() || id.isEmpty() || p1.isEmpty()) {
            showMsg("所有字段不能为空！");
            return;
        }
        if (!p1.equals(p2)) {
            showMsg("两次密码不一致！");
            return;
        }

        if (!id.matches("\\d{18}")) {
            showMsg("身份证号必须为18位数字！");
            return;
        }

        Account newAcc = BANK.openAccount(name, id, p1);
        JOptionPane.showMessageDialog(this,
                "开户成功！\n您的账号：" + newAcc.getAccountNumber()
                        + "\n请牢记账号和密码。",
                "开户成功", JOptionPane.INFORMATION_MESSAGE);

        accountField.setText(newAcc.getAccountNumber());
        passwordField.setText("");
        passwordField.requestFocus();
    }

    private void showMsg(String msg) {
            JOptionPane.showMessageDialog(this, msg);
        }

    private void styleInput(JTextField field) {

        field.setBackground(Color.WHITE);
        field.setForeground(ATMTheme.TEXT);
        field.setCaretColor(ATMTheme.TEXT);
        field.setFont(ATMTheme.NORMAL_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 210, 210)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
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

    /* —————— 程序总入口 —————— */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
