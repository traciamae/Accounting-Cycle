package jframe;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.util.*;

public class PostingToTheLedger extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane, panelTables;
    private JScrollPane scrollPane;

    public static Map<String, ArrayList<Double>> debitMap = new LinkedHashMap<>();
    public static Map<String, ArrayList<Double>> creditMap = new LinkedHashMap<>();
    public static Map<String, String> balanceTypeMap = new LinkedHashMap<>();
    public static Map<String, String> balanceSideMap = new LinkedHashMap<>();
    public static Map<String, Double> balanceMap = new LinkedHashMap<>();

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                PostingToTheLedger frame = new PostingToTheLedger();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public PostingToTheLedger() {
        setTitle("Posting to the Ledger");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setResizable(true);

        contentPane = new JPanel(new BorderLayout(10, 10));
        contentPane.setBorder(new EmptyBorder(15, 15, 15, 15));
        contentPane.setBackground(new Color(240, 240, 240));
        setContentPane(contentPane);

        JLabel lblTitle = new JLabel("LEDGER (T-ACCOUNT)", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Rockwell", Font.BOLD, 28));
        lblTitle.setForeground(new Color(33, 33, 33));
        contentPane.add(lblTitle, BorderLayout.NORTH);

        panelTables = new JPanel();
        panelTables.setLayout(new BoxLayout(panelTables, BoxLayout.Y_AXIS));
        panelTables.setBackground(new Color(240, 240, 240));

        scrollPane = new JScrollPane(panelTables);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        contentPane.add(scrollPane, BorderLayout.CENTER);

        JButton btnBack = new JButton("Back");
        btnBack.setFont(new Font("Rockwell", Font.PLAIN, 16));
        btnBack.setBackground(Color.WHITE);
        btnBack.setBorder(new LineBorder(new Color(51, 102, 153), 2));
        btnBack.addActionListener(e -> {
            MainMenu main = new MainMenu();
            main.setVisible(true);
            dispose();
        });
        contentPane.add(btnBack, BorderLayout.SOUTH);

        showLedgerTables();
    }

    private String formatAmount(double value) {
        return String.format("%,.2f", value);
    }

    public static void postToLedger() {
        debitMap.clear();
        creditMap.clear();
        balanceTypeMap.clear();
        balanceSideMap.clear();
        balanceMap.clear();

        ArrayList<JournalizingTransactions.Transaction> allTransactions = new ArrayList<>();
        if (JournalizingTransactions.journal != null) {
            allTransactions.addAll(JournalizingTransactions.journal);
        }

        for (JournalizingTransactions.Transaction t : allTransactions) {
            // Ensure null-safe values
            double debitVal = t.debitAmount > 0 ? t.debitAmount : 0.0;
            double creditVal = t.creditAmount > 0 ? t.creditAmount : 0.0;

            // Add debit and credit values to their respective maps
            if (debitVal > 0)
                debitMap.computeIfAbsent(t.account, k -> new ArrayList<>()).add(debitVal);
            if (creditVal > 0)
                creditMap.computeIfAbsent(t.account, k -> new ArrayList<>()).add(creditVal);
        }

        for (String account : mergeAccounts()) {
            double totalDr = debitMap.getOrDefault(account, new ArrayList<>())
                    .stream().mapToDouble(Double::doubleValue).sum();
            double totalCr = creditMap.getOrDefault(account, new ArrayList<>())
                    .stream().mapToDouble(Double::doubleValue).sum();

            // Compute balance correctly
            double balance;
            String side;

            if (totalDr > totalCr) {
                balance = totalDr - totalCr;
                side = "Debit";
            } else if (totalCr > totalDr) {
                balance = totalCr - totalDr;
                side = "Credit";
            } else {
                balance = 0.0;
                side = "Balanced";
            }

            // Classify account type
            String type;
            String lower = account.toLowerCase();

            if (lower.contains("cash") || lower.contains("receivable") ||
                lower.contains("supplies") || lower.contains("equipment") ||
                lower.contains("asset") || lower.contains("inventory") ||
                lower.contains("prepaid")) {
                type = "Asset";
            } else if (lower.contains("payable") || lower.contains("loan") ||
                       lower.contains("note") || lower.contains("mortgage")) {
                type = "Liability";
            } else if (lower.contains("capital") || lower.contains("withdrawal") ||
                       lower.contains("equity")) {
                type = "Equity";
            } else if (lower.contains("revenue") || lower.contains("income") ||
                       lower.contains("sales")) {
                type = "Revenue";
            } else if (lower.contains("expense") || lower.contains("utilities") ||
                       lower.contains("rent") || lower.contains("supplies expense")) {
                type = "Expense";
            } else {
                type = "Unknown";
            }

            balanceMap.put(account, balance);
            balanceSideMap.put(account, side);
            balanceTypeMap.put(account, type);
        }
    }

    static Set<String> mergeAccounts() {
        Set<String> all = new LinkedHashSet<>();
        all.addAll(debitMap.keySet());
        all.addAll(creditMap.keySet());
        return all;
    }

    private void showLedgerTables() {
        postToLedger();
        panelTables.removeAll();

        for (String account : mergeAccounts()) {
            ArrayList<Double> dr = debitMap.getOrDefault(account, new ArrayList<>());
            ArrayList<Double> cr = creditMap.getOrDefault(account, new ArrayList<>());
            int rows = Math.max(dr.size(), cr.size());
            double totalDr = dr.stream().mapToDouble(Double::doubleValue).sum();
            double totalCr = cr.stream().mapToDouble(Double::doubleValue).sum();

            JPanel accountPanel = new JPanel(new BorderLayout(5, 5));
            accountPanel.setBackground(Color.WHITE);
            accountPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
                    new EmptyBorder(10, 10, 10, 10)
            ));

            JLabel lblAccount = new JLabel(account.toUpperCase(), SwingConstants.CENTER);
            lblAccount.setFont(new Font("Rockwell", Font.BOLD, 20));
            lblAccount.setForeground(new Color(50, 50, 50));
            accountPanel.add(lblAccount, BorderLayout.NORTH);

            DefaultTableModel model = new DefaultTableModel(new String[]{"Debit", "Credit"}, 0);
            JTable table = new JTable(model);
            table.setFont(new Font("Rockwell", Font.PLAIN, 14));
            table.setRowHeight(25);
            table.setEnabled(false);

            for (int i = 0; i < rows; i++) {
                String d = (i < dr.size()) ? formatAmount(dr.get(i)) : "";
                String c = (i < cr.size()) ? formatAmount(cr.get(i)) : "";
                model.addRow(new Object[]{d, c});
            }

            // Add totals
            model.addRow(new Object[]{"", ""});
            model.addRow(new Object[]{"Total: " + formatAmount(totalDr),
                    "Total: " + formatAmount(totalCr)});

            // Add balance line (shows which side and amount)
            model.addRow(new Object[]{
                    balanceSideMap.get(account).equals("Debit") ? 
                        "Balance (" + balanceSideMap.get(account) + "): " + formatAmount(balanceMap.get(account)) : "",
                    balanceSideMap.get(account).equals("Credit") ? 
                        "Balance (" + balanceSideMap.get(account) + "): " + formatAmount(balanceMap.get(account)) : ""
            });

            accountPanel.add(new JScrollPane(table), BorderLayout.CENTER);
            panelTables.add(accountPanel);
            panelTables.add(Box.createVerticalStrut(20));
        }

        panelTables.revalidate();
        panelTables.repaint();
    }
}