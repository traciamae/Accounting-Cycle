package jframe;

import java.awt.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.LineBorder;

public class PreparationOfFinancialStatement extends JFrame {

    private JPanel contentPane;
    private JTable tableAssets, tableLiabilities, tableIncome;

    public PreparationOfFinancialStatement(JFrame mainMenu) {
        setTitle("Financial Statements");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 1200, 700);

        contentPane = new JPanel(new BorderLayout(0, 10));
        contentPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setContentPane(contentPane);

        JLabel lblTitle = new JLabel("STATEMENT OF FINANCIAL POSITION AND INCOME STATEMENT");
        lblTitle.setFont(new Font("Rockwell", Font.BOLD, 22));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(lblTitle, BorderLayout.NORTH);

        JPanel panelCenter = new JPanel(new GridLayout(2, 1, 0, 10));
        contentPane.add(panelCenter, BorderLayout.CENTER);

        JPanel panelBalanceSheet = new JPanel(new GridLayout(1, 2, 10, 0));
        panelBalanceSheet.setBorder(new TitledBorder("Balance Sheet"));

        DefaultTableModel modelAssets = new DefaultTableModel(new String[]{"ASSETS", "Amount"}, 0);
        DefaultTableModel modelLE = new DefaultTableModel(new String[]{"LIABILITIES & OWNER'S EQUITY", "Amount"}, 0);

        Map<String, Double> balances = PostingToTheLedger.balanceMap;
        Map<String, String> types = PostingToTheLedger.balanceTypeMap;

        // ✅ Safety check to avoid freeze / NullPointer
        if (balances == null || balances.isEmpty() || types == null) {
            JOptionPane.showMessageDialog(this,
                    "No ledger balances found. Please post to ledger first.",
                    "Missing Data",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        double totalCurrentAssets = 0;
        double totalNonCurrentAssets = 0;
        double totalCurrentLiabilities = 0;
        double totalNonCurrentLiabilities = 0;
        double capital = 0; 
        double withdrawals = 0;
        double additionalInvestments = 0;
        double totalRevenue = 0;
        double totalExpenses = 0;

        // ✅ Classify values correctly
        for (String account : balances.keySet()) {
            double amount = balances.get(account);
            String type = types.get(account);

            if (type == null) continue;

            if (type.equalsIgnoreCase("Asset")) {
                if (account.toLowerCase().contains("cash") ||
                    account.toLowerCase().contains("supplies") ||
                    account.toLowerCase().contains("inventory") ||
                    account.toLowerCase().contains("prepaid") ||
                    account.toLowerCase().contains("receivable")) {
                    totalCurrentAssets += amount;
                } else {
                    totalNonCurrentAssets += amount;
                }
            } else if (type.equalsIgnoreCase("Liability")) {
                if (account.toLowerCase().contains("loan") ||
                    account.toLowerCase().contains("mortgage") ||
                    account.toLowerCase().contains("note")) {
                    totalNonCurrentLiabilities += amount;
                } else {
                    totalCurrentLiabilities += amount;
                }
            } else if (type.equalsIgnoreCase("Equity")) {
                if (account.toLowerCase().contains("capital")) {
                    capital += amount;
                } else if (account.toLowerCase().contains("drawing") || account.toLowerCase().contains("withdrawal")) {
                    withdrawals += amount;
                } else if (account.toLowerCase().contains("investment")) {
                    additionalInvestments += amount;
                }
            } else if (type.equalsIgnoreCase("Revenue")) {
                totalRevenue += amount;
            } else if (type.equalsIgnoreCase("Expense")) {
                totalExpenses += amount;
            }
        }

        double totalAssets = totalCurrentAssets + totalNonCurrentAssets;
        double netIncome = totalRevenue - totalExpenses;

        // ✅ TRUE EQUITY (not forced)
        double trueEquity = (capital + additionalInvestments) + netIncome - withdrawals;

        // ✅ TRUE Liabilities & Equity
        double totalLiabilities = totalCurrentLiabilities + totalNonCurrentLiabilities;
        double totalLiabilitiesAndEquity = totalLiabilities + trueEquity;

        // --- Build Assets Table ---
        modelAssets.addRow(new Object[]{"CURRENT ASSETS", ""});
        for (String account : balances.keySet()) {
            if (types.get(account) != null && types.get(account).equalsIgnoreCase("Asset")) {
                if (account.toLowerCase().contains("cash") ||
                    account.toLowerCase().contains("supplies") ||
                    account.toLowerCase().contains("inventory") ||
                    account.toLowerCase().contains("prepaid") ||
                    account.toLowerCase().contains("receivable")) {
                    modelAssets.addRow(new Object[]{account, balances.get(account)});
                }
            }
        }
        modelAssets.addRow(new Object[]{"Total Current Assets", totalCurrentAssets});
        modelAssets.addRow(new Object[]{"", ""});

        modelAssets.addRow(new Object[]{"NON-CURRENT ASSETS", ""});
        for (String account : balances.keySet()) {
            if (types.get(account) != null && types.get(account).equalsIgnoreCase("Asset")) {
                if (!(account.toLowerCase().contains("cash") ||
                      account.toLowerCase().contains("supplies") ||
                      account.toLowerCase().contains("inventory") ||
                      account.toLowerCase().contains("prepaid") ||
                      account.toLowerCase().contains("receivable"))) {
                    modelAssets.addRow(new Object[]{account, balances.get(account)});
                }
            }
        }
        modelAssets.addRow(new Object[]{"Total Non-current Assets", totalNonCurrentAssets});
        modelAssets.addRow(new Object[]{"", ""});
        modelAssets.addRow(new Object[]{"TOTAL ASSETS", totalAssets});

        // --- Build Liabilities & Equity Table ---
        modelLE.addRow(new Object[]{"CURRENT LIABILITIES", ""});
        for (String account : balances.keySet()) {
            if (types.get(account) != null && types.get(account).equalsIgnoreCase("Liability")) {
                if (!(account.toLowerCase().contains("loan") ||
                      account.toLowerCase().contains("mortgage") ||
                      account.toLowerCase().contains("note"))) {
                    modelLE.addRow(new Object[]{account, balances.get(account)});
                }
            }
        }
        modelLE.addRow(new Object[]{"Total Current Liabilities", totalCurrentLiabilities});
        modelLE.addRow(new Object[]{"", ""});

        modelLE.addRow(new Object[]{"NON-CURRENT LIABILITIES", ""});
        for (String account : balances.keySet()) {
            if (types.get(account) != null && types.get(account).equalsIgnoreCase("Liability")) {
                if (account.toLowerCase().contains("loan") ||
                    account.toLowerCase().contains("mortgage") ||
                    account.toLowerCase().contains("note")) {
                    modelLE.addRow(new Object[]{account, balances.get(account)});
                }
            }
        }
        modelLE.addRow(new Object[]{"Total Non-current Liabilities", totalNonCurrentLiabilities});
        modelLE.addRow(new Object[]{"", ""});

        modelLE.addRow(new Object[]{"OWNER'S EQUITY", ""});
        modelLE.addRow(new Object[]{"Capital", capital});
        modelLE.addRow(new Object[]{"Additional Investment", additionalInvestments});
        modelLE.addRow(new Object[]{"Net Income", netIncome});
        modelLE.addRow(new Object[]{"Less: Withdrawals", withdrawals});
        modelLE.addRow(new Object[]{"Total Owner's Equity", trueEquity});
        modelLE.addRow(new Object[]{"", ""});
        modelLE.addRow(new Object[]{"TOTAL LIABILITIES AND OWNER'S EQUITY", totalLiabilitiesAndEquity});

        tableAssets = new JTable(modelAssets);
        tableAssets.setEnabled(false);
        tableLiabilities = new JTable(modelLE);
        tableLiabilities.setEnabled(false);

        panelBalanceSheet.add(new JScrollPane(tableAssets));
        panelBalanceSheet.add(new JScrollPane(tableLiabilities));
        panelCenter.add(panelBalanceSheet);

        // --- Income Statement ---
        JPanel panelIncome = new JPanel(new BorderLayout());
        panelIncome.setBorder(new TitledBorder("Income Statement"));

        DefaultTableModel modelIncome = new DefaultTableModel(new String[]{"Particulars", "Amount"}, 0);

        modelIncome.addRow(new Object[]{"REVENUE", ""});
        for (String account : balances.keySet()) {
            if (types.get(account) != null && types.get(account).equalsIgnoreCase("Revenue")) {
                modelIncome.addRow(new Object[]{account, balances.get(account)});
            }
        }
        modelIncome.addRow(new Object[]{"Total Revenue", totalRevenue});
        modelIncome.addRow(new Object[]{"", ""});

        modelIncome.addRow(new Object[]{"LESS: EXPENSES", ""});
        for (String account : balances.keySet()) {
            if (types.get(account) != null && types.get(account).equalsIgnoreCase("Expense")) {
                modelIncome.addRow(new Object[]{account, balances.get(account)});
            }
        }
        modelIncome.addRow(new Object[]{"Total Expenses", totalExpenses});
        modelIncome.addRow(new Object[]{"", ""});
        modelIncome.addRow(new Object[]{"NET INCOME", netIncome});

        tableIncome = new JTable(modelIncome);
        tableIncome.setEnabled(false);
        panelIncome.add(new JScrollPane(tableIncome), BorderLayout.CENTER);
        panelCenter.add(panelIncome);

        JButton btnBack = new JButton("Back");
        btnBack.setBorder(new LineBorder(new Color(51, 102, 153), 2));
        btnBack.setFont(new Font("Rockwell", Font.PLAIN, 16));
        btnBack.setBackground(Color.WHITE);
        btnBack.addActionListener(e -> {
            mainMenu.setVisible(true);
            this.dispose();
        });
        contentPane.add(btnBack, BorderLayout.SOUTH);

        // ✅ Show Window
        setLocationRelativeTo(null);
        setVisible(true);
    }
}