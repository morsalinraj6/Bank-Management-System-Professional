package bank.ui;

import bank.entity.Customer;
import bank.entity.Transaction;
import bank.service.BankService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

public class CustomerDashboard extends JFrame {
    private final Customer customer;
    private JLabel balanceLabel;
    private DefaultTableModel model;
    private CardLayout cardLayout;
    private JPanel pages;

    public CustomerDashboard(Customer customer) {
        this.customer = customer;
        setTitle("Bank Management System • Customer Dashboard");
        setSize(1080, 700);
        setMinimumSize(new Dimension(920, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(sidebar(), BorderLayout.WEST);
        add(content(), BorderLayout.CENTER);
        refreshData();
    }

    private JPanel sidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UITheme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(28, 22, 28, 22));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("BMS  Bank Management");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(42));

        JButton overview = navButton("▣   Overview");
        overview.addActionListener(e -> showPage("overview"));
        JButton transactions = navButton("↔   Transactions");
        transactions.addActionListener(e -> showPage("transactions"));
        JButton profile = navButton("⚙   Profile");
        profile.addActionListener(e -> showPage("profile"));

        sidebar.add(overview);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(transactions);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(profile);
        sidebar.add(Box.createVerticalGlue());

        JLabel accountLabel = new JLabel("ACCOUNT");
        accountLabel.setFont(UITheme.FONT_LABEL);
        accountLabel.setForeground(new Color(0x94A3B8));
        accountLabel.setAlignmentX(LEFT_ALIGNMENT);
        JLabel accountId = new JLabel(customer.getAccountId());
        accountId.setFont(UITheme.FONT_SUBTITLE);
        accountId.setForeground(Color.WHITE);
        accountId.setAlignmentX(LEFT_ALIGNMENT);

        JButton logout = UITheme.dangerButton("Sign Out");
        logout.setAlignmentX(LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        logout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        sidebar.add(accountLabel);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(accountId);
        sidebar.add(Box.createVerticalStrut(18));
        sidebar.add(logout);
        return sidebar;
    }

    private JButton navButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UITheme.FONT_BUTTON);
        button.setForeground(new Color(0xE2E8F0));
        button.setBackground(UITheme.SIDEBAR);
        button.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { button.setBackground(new Color(0x312E81)); }
            public void mouseExited(java.awt.event.MouseEvent e) { button.setBackground(UITheme.SIDEBAR); }
        });
        return button;
    }

    private JPanel content() {
        JPanel root = new JPanel(new BorderLayout(0, 22));
        root.setBackground(UITheme.BG);
        root.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));
        root.add(header(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        pages = new JPanel(cardLayout);
        pages.setOpaque(false);
        pages.add(overviewPage(), "overview");
        pages.add(transactionsPage(), "transactions");
        pages.add(profilePage(), "profile");
        root.add(pages, BorderLayout.CENTER);
        return root;
    }

    private JPanel header() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Good to see you, " + customer.getName());
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT);
        left.add(title);
        left.add(Box.createVerticalStrut(5));
        left.add(UITheme.muted("Manage your account from the Bank Management System."));

        JLabel avatar = new JLabel(initials(), SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(UITheme.PRIMARY_SOFT);
        avatar.setForeground(UITheme.PRIMARY);
        avatar.setFont(UITheme.FONT_SECTION);
        avatar.setPreferredSize(new Dimension(46, 46));
        header.add(left, BorderLayout.WEST);
        header.add(avatar, BorderLayout.EAST);
        return header;
    }

    private JPanel overviewPage() {
        JPanel page = new JPanel(new BorderLayout(0, 22));
        page.setOpaque(false);
        page.add(summary(), BorderLayout.NORTH);
        page.add(history(), BorderLayout.CENTER);
        return page;
    }

    private JPanel transactionsPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 14));
        JLabel title = new JLabel("All Transactions");
        title.setFont(UITheme.FONT_SECTION);
        card.add(title, BorderLayout.NORTH);
        JTable table = new JTable(model = createTransactionModel());
        UITheme.styleTable(table);
        card.add(UITheme.scroll(table), BorderLayout.CENTER);
        page.add(card);
        return page;
    }

    private JPanel profilePage() {
        JPanel page = new JPanel(new GridBagLayout());
        page.setOpaque(false);
        JPanel card = UITheme.card();
        card.setPreferredSize(new Dimension(560, 320));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Profile Information");
        title.setFont(UITheme.FONT_SECTION);
        title.setAlignmentX(LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(24));
        card.add(profileLine("Name", customer.getName()));
        card.add(Box.createVerticalStrut(12));
        card.add(profileLine("Email", customer.getEmail()));
        card.add(Box.createVerticalStrut(12));
        card.add(profileLine("Username", customer.getUsername()));
        card.add(Box.createVerticalStrut(12));
        card.add(profileLine("Account ID", customer.getAccountId()));
        card.add(Box.createVerticalGlue());
        JButton edit = UITheme.primaryButton("Edit Profile");
        edit.setAlignmentX(LEFT_ALIGNMENT);
        edit.addActionListener(e -> {
            new EditProfileDialog(this, customer).setVisible(true);
            refreshData();
        });
        card.add(edit);
        page.add(card);
        return page;
    }

    private JPanel profileLine(String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        JLabel left = new JLabel(label);
        left.setFont(UITheme.FONT_LABEL);
        left.setForeground(UITheme.MUTED);
        JLabel right = new JLabel(value);
        right.setFont(UITheme.FONT_SUBTITLE);
        right.setForeground(UITheme.TEXT);
        row.add(left, BorderLayout.WEST);
        row.add(right, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        row.setAlignmentX(LEFT_ALIGNMENT);
        return row;
    }

    private JPanel summary() {
        JPanel row = new JPanel(new GridLayout(1, 2, 20, 0));
        row.setOpaque(false);
        JPanel balance = new UITheme.RoundedPanel(22, UITheme.PRIMARY);
        balance.setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));
        balance.setLayout(new BorderLayout());
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel caption = new JLabel("AVAILABLE BALANCE");
        caption.setFont(UITheme.FONT_LABEL);
        caption.setForeground(new Color(0xC7D2FE));
        balanceLabel = new JLabel();
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 34));
        balanceLabel.setForeground(Color.WHITE);
        JLabel account = new JLabel("Account • " + customer.getAccountId());
        account.setFont(UITheme.FONT_SUBTITLE);
        account.setForeground(new Color(0xE0E7FF));
        info.add(caption);
        info.add(Box.createVerticalStrut(10));
        info.add(balanceLabel);
        info.add(Box.createVerticalStrut(12));
        info.add(account);
        balance.add(info);

        JPanel actions = UITheme.card();
        actions.setLayout(new BorderLayout(0, 15));
        JLabel actionTitle = new JLabel("Quick Actions");
        actionTitle.setFont(UITheme.FONT_SECTION);
        JPanel buttons = new JPanel(new GridLayout(2, 2, 10, 10));
        buttons.setOpaque(false);
        JButton deposit = UITheme.successButton("+ Deposit");
        JButton withdraw = UITheme.secondaryButton("− Withdraw");
        JButton transfer = UITheme.primaryButton("↗ Transfer");
        JButton profile = UITheme.secondaryButton("Edit Profile");
        deposit.addActionListener(e -> promptAmount("Deposit", amount -> { BankService.deposit(customer, amount); refreshData(); }));
        withdraw.addActionListener(e -> promptAmount("Withdraw", amount -> { BankService.withdraw(customer, amount); refreshData(); }));
        transfer.addActionListener(e -> { new TransferDialog(this, customer).setVisible(true); refreshData(); });
        profile.addActionListener(e -> { new EditProfileDialog(this, customer).setVisible(true); refreshData(); });
        buttons.add(deposit);
        buttons.add(withdraw);
        buttons.add(transfer);
        buttons.add(profile);
        actions.add(actionTitle, BorderLayout.NORTH);
        actions.add(buttons, BorderLayout.CENTER);
        row.add(balance);
        row.add(actions);
        return row;
    }

    private JPanel history() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 14));
        JLabel title = new JLabel("Recent Transactions");
        title.setFont(UITheme.FONT_SECTION);
        DefaultTableModel recentModel = createTransactionModel();
        JTable table = new JTable(recentModel);
        table.putClientProperty("recentModel", recentModel);
        UITheme.styleTable(table);
        card.putClientProperty("recentTable", table);
        card.add(title, BorderLayout.NORTH);
        card.add(UITheme.scroll(table), BorderLayout.CENTER);
        return card;
    }

    private DefaultTableModel createTransactionModel() {
        return new DefaultTableModel(new Object[]{"DATE", "TYPE", "RELATED ACCOUNT", "AMOUNT", "BALANCE"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private void showPage(String page) {
        cardLayout.show(pages, page);
        refreshData();
    }

    private void refreshData() {
        if (balanceLabel != null) balanceLabel.setText(String.format("Tk %,.2f", customer.getBalance()));
        List<Transaction> transactions = BankService.customerTransactions(customer.getCustomerId());
        if (model != null) fillModel(model, transactions, Integer.MAX_VALUE);
        updateRecentModel(pages, transactions);
    }

    private void updateRecentModel(Container container, List<Transaction> transactions) {
        for (Component component : container.getComponents()) {
            if (component instanceof JPanel panel) {
                Object tableObject = panel.getClientProperty("recentTable");
                if (tableObject instanceof JTable table && table.getModel() instanceof DefaultTableModel recentModel) {
                    fillModel(recentModel, transactions, 8);
                }
                updateRecentModel(panel, transactions);
            }
        }
    }

    private void fillModel(DefaultTableModel target, List<Transaction> transactions, int limit) {
        target.setRowCount(0);
        int count = 0;
        for (Transaction transaction : transactions) {
            if (count++ >= limit) break;
            target.addRow(new Object[]{
                    transaction.getDateTime().toString().replace("T", " "),
                    transaction.getType(),
                    transaction.getRelatedAccountId() == null ? "—" : transaction.getRelatedAccountId(),
                    String.format("Tk %,.2f", transaction.getAmount()),
                    String.format("Tk %,.2f", transaction.getBalanceAfter())
            });
        }
    }

    private String initials() {
        String[] parts = customer.getName().trim().split("\\s+");
        return (parts[0].substring(0, 1) + (parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "")).toUpperCase();
    }

    private void promptAmount(String title, Consumer<Double> action) {
        String input = JOptionPane.showInputDialog(this, "Enter amount", title, JOptionPane.PLAIN_MESSAGE);
        if (input == null) return;
        try {
            action.accept(Double.parseDouble(input.trim()));
            JOptionPane.showMessageDialog(this, title + " completed successfully.");
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Enter a valid amount.", "Invalid amount", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Unable to continue", JOptionPane.ERROR_MESSAGE);
        }
    }
}
