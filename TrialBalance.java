package jframe;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.util.Map;

public class TrialBalance extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTable table;
    private DefaultTableModel model;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                TrialBalance frame = new TrialBalance();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public TrialBalance() {
        setTitle("Trial Balance");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 1200, 700);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        contentPane.setLayout(new BorderLayout(10, 10));
        setContentPane(contentPane);

        JLabel lblTrialBalance = new JLabel("TRIAL BALANCE", SwingConstants.CENTER);
        lblTrialBalance.setFont(new Font("Rockwell", Font.BOLD, 28));
        contentPane.add(lblTrialBalance, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"Account Title", "Debit", "Credit"}, 0);
        table = new JTable(model);
        table.setFont(new Font("Rockwell", Font.PLAIN, 16));
        table.setRowHeight(28);
        JScrollPane scrollPane = new JScrollPane(table);
        contentPane.add(scrollPane, BorderLayout.CENTER);

        JButton btnBack = new JButton("Back");
        btnBack.setBackground(Color.WHITE);
        btnBack.setFont(new Font("Rockwell", Font.PLAIN, 16));
        btnBack.setBorder(new LineBorder(new Color(51, 102, 153), 2));
        btnBack.addActionListener(e -> {
            MainMenu menu = new MainMenu();
            menu.setVisible(true);
            dispose();
        });
        contentPane.add(btnBack, BorderLayout.SOUTH);

        updateTrialBalance();
    }

    /** Load data from PostingToTheLedger and populate the table */
    public void updateTrialBalance() {
        model.setRowCount(0);

        try {
            PostingToTheLedger.postToLedger();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating ledger.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Map<String, Double> balanceMap = PostingToTheLedger.balanceMap;
        Map<String, String> balanceSideMap = PostingToTheLedger.balanceSideMap;

        if (balanceMap == null || balanceSideMap == null) {
            JOptionPane.showMessageDialog(this, "Ledger data is not available.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double totalDebit = 0;
        double totalCredit = 0;

        String[] order = {
            "Cash", "Accounts Receivable", "Supplies", "Equipment",
            "Accounts Payable", "Owner’s Capital", "Service Revenue", "Rent Expense"
        };

        for (String acc : order) {
            if (balanceMap.containsKey(acc)) {
                double bal = balanceMap.get(acc);
                String side = balanceSideMap.get(acc);

                double dr = side.equalsIgnoreCase("Debit") ? bal : 0;
                double cr = side.equalsIgnoreCase("Credit") ? bal : 0;

                model.addRow(new Object[]{acc, formatAmount(dr), formatAmount(cr)});
                totalDebit += dr;
                totalCredit += cr;
            }
        }

        for (String acc : balanceMap.keySet()) {
            if (!contains(order, acc)) {
                double bal = balanceMap.get(acc);
                String side = balanceSideMap.get(acc);

                double dr = side.equalsIgnoreCase("Debit") ? bal : 0;
                double cr = side.equalsIgnoreCase("Credit") ? bal : 0;

                model.addRow(new Object[]{acc, formatAmount(dr), formatAmount(cr)});
                totalDebit += dr;
                totalCredit += cr;
            }
        }

        model.addRow(new Object[]{
            "TOTAL", formatAmount(totalDebit), formatAmount(totalCredit)
        });
    }

    private boolean contains(String[] arr, String value) {
        for (String s : arr) if (s.equalsIgnoreCase(value)) return true;
        return false;
    }

    private String formatAmount(double value) {
        return String.format("%,.2f", value);
    }
}