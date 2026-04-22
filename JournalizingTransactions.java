package jframe;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.io.*;
import java.util.*;

public class JournalizingTransactions extends JFrame {
    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTable table;
    private JTextField textAmount;
    private JComboBox<String> cmbMonth, cmbDay, cmbAccount, cmbType;
    private DefaultTableModel model;

    public static java.util.List<Transaction> journal = new ArrayList<>();
    private static final String DATA_FILE = "journal_data.txt";
    private int editingRow = -1;

    public static class Transaction implements Serializable {
        String date;
        String account;
        double debitAmount;
        double creditAmount;

        public Transaction(String date, String account, double debit, double credit) {
            this.date = date;
            this.account = account;
            this.debitAmount = debit;
            this.creditAmount = credit;
        }

        @Override
        public String toString() {
            return date + "," + account + "," + debitAmount + "," + creditAmount;
        }

        public static Transaction fromString(String line) {
            String[] parts = line.split(",", -1);
            if (parts.length == 4) {
                try {
                    return new Transaction(
                        parts[0],
                        parts[1],
                        Double.parseDouble(parts[2]),
                        Double.parseDouble(parts[3])
                    );
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
            return null;
        }
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                loadData();
                JournalizingTransactions frame = new JournalizingTransactions();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public JournalizingTransactions() {
        setTitle("Journalizing Transactions");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setResizable(true);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(15, 15, 15, 15));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel lblTitle = new JLabel("JOURNAL ENTRY", SwingConstants.CENTER);
        lblTitle.setBounds(10, 49, 378, 40);
        lblTitle.setFont(new Font("Rockwell", Font.BOLD, 24));
        contentPane.add(lblTitle);

        JLabel lblDate = new JLabel("Date:");
        lblDate.setBounds(30, 99, 51, 25);
        lblDate.setFont(new Font("Rockwell", Font.PLAIN, 14));
        contentPane.add(lblDate);

        cmbMonth = new JComboBox<>(new String[]{
            " ", "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        });
        cmbMonth.setBounds(82, 99, 158, 25);
        cmbMonth.setFont(new Font("Rockwell", Font.PLAIN, 13));
        contentPane.add(cmbMonth);

        cmbDay = new JComboBox<>();
        cmbDay.setBounds(261, 99, 109, 25);
        cmbDay.setFont(new Font("Rockwell", Font.PLAIN, 13));
        cmbDay.addItem(" ");
        for (int i = 1; i <= 31; i++) {
            cmbDay.addItem(String.valueOf(i));
        }
        contentPane.add(cmbDay);

        JLabel lblAccount = new JLabel("Account Titles:");
        lblAccount.setBounds(30, 147, 120, 25);
        lblAccount.setFont(new Font("Rockwell", Font.PLAIN, 14));
        contentPane.add(lblAccount);

        cmbAccount = new JComboBox<>(new String[]{
            "Cash", "Accounts Receivable", "Inventory", "Prepaid Expenses", "Supplies",
            "Equipment", "Vehicles", "Machinery", "Accumulated Depreciation",
            "Furniture and Fixtures", "Accounts Payable", "Salaries Payable",
            "Unearned Revenue", "Owner’s Capital", "Drawings", "Common Stock",
            "Sales Revenue", "Service Revenue", "Rent Income", "Dividend Income",
            "Salaries Expense", "Rent Expense", "Utilities Expense", "Depreciation Expense",
            "Supplies Expense", "Advertising Expense", "Repairs & Maintenance",
            "Miscellaneous Expense", "Delivery Expense"
        });
        cmbAccount.setBounds(143, 147, 227, 25);
        cmbAccount.setFont(new Font("Rockwell", Font.PLAIN, 13));
        contentPane.add(cmbAccount);

        JLabel lblTypes = new JLabel("Type:");
        lblTypes.setBounds(30, 193, 51, 25);
        lblTypes.setFont(new Font("Rockwell", Font.PLAIN, 14));
        contentPane.add(lblTypes);

        cmbType = new JComboBox<>(new String[]{"Debit", "Credit"});
        cmbType.setBounds(82, 193, 80, 25);
        cmbType.setFont(new Font("Rockwell", Font.PLAIN, 13));
        contentPane.add(cmbType);

        JLabel lblAmount = new JLabel("Amount:");
        lblAmount.setBounds(189, 193, 62, 25);
        lblAmount.setFont(new Font("Rockwell", Font.PLAIN, 14));
        contentPane.add(lblAmount);

        textAmount = new JTextField();
        textAmount.setBounds(261, 194, 109, 25);
        contentPane.add(textAmount);

        JButton btnAdd = new JButton("Add");
        btnAdd.setBorder(new LineBorder(new Color(51, 102, 153), 2));
        btnAdd.setBounds(30, 239, 80, 30);
        contentPane.add(btnAdd);

        JButton btnEdit = new JButton("Edit");
        btnEdit.setBorder(new LineBorder(new Color(51, 102, 153), 2));
        btnEdit.setBounds(120, 239, 80, 30);
        contentPane.add(btnEdit);

        JButton btnDelete = new JButton("Delete");
        btnDelete.setBorder(new LineBorder(new Color(51, 102, 153), 2));
        btnDelete.setBounds(210, 239, 80, 30);
        contentPane.add(btnDelete);

        JButton btnDone = new JButton("Done");
        btnDone.setBorder(new LineBorder(new Color(51, 102, 153), 2));
        btnDone.setBounds(300, 239, 80, 30);
        contentPane.add(btnDone);

        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setBounds(398, 21, 766, 619);
        contentPane.add(scrollPane);

        model = new DefaultTableModel(
            new Object[][]{},
            new String[]{"Date", "Account Titles", "Debit", "Credit"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setFont(new Font("Rockwell", Font.PLAIN, 13));
        table.setRowHeight(25);
        scrollPane.setViewportView(table);

        for (Transaction t : journal) {
            if (t.debitAmount > 0)
                model.addRow(new Object[]{t.date, t.account, String.format("%.2f", t.debitAmount), ""});
            else
                model.addRow(new Object[]{t.date, " " + t.account, "", String.format("%.2f", t.creditAmount)});
        }

        btnAdd.addActionListener(e -> addTransaction());

        btnEdit.addActionListener(e -> {
            if (editingRow == -1) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) return;
                editingRow = selectedRow;
                String date = model.getValueAt(selectedRow, 0).toString();
                String account = model.getValueAt(selectedRow, 1).toString().trim();
                String debit = model.getValueAt(selectedRow, 2).toString();
                String credit = model.getValueAt(selectedRow, 3).toString();
                textAmount.setText(!debit.isEmpty() ? debit : credit);
                cmbAccount.setSelectedItem(account);
                cmbType.setSelectedItem(!debit.isEmpty() ? "Debit" : "Credit");
                for (int i = 1; i < cmbMonth.getItemCount(); i++) {
                    if (date.contains(cmbMonth.getItemAt(i))) {
                        cmbMonth.setSelectedItem(cmbMonth.getItemAt(i));
                        break;
                    }
                }
                for (int i = 1; i <= 31; i++) {
                    if (date.contains(String.valueOf(i))) {
                        cmbDay.setSelectedItem(String.valueOf(i));
                        break;
                    }
                }
                btnEdit.setText("Save");
            } else {
                saveEdit();
                btnEdit.setText("Edit");
            }
        });

        btnDelete.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow != -1) {
                model.removeRow(selectedRow);
                journal.remove(selectedRow);
                saveData();
            }
        });

        btnDone.addActionListener(e -> {
            saveData();
            MainMenu back = new MainMenu();
            back.setVisible(true);
            dispose();
        });
    }

    private void addTransaction() {
        String month = cmbMonth.getSelectedItem().toString();
        String day = cmbDay.getSelectedItem().toString();
        String account = cmbAccount.getSelectedItem().toString();
        String type = cmbType.getSelectedItem().toString();
        String amount = textAmount.getText().trim();

        if (amount.isEmpty() || account.isEmpty()) return;

        String date = "";
        if (!month.equals(" ") && !day.equals(" "))
            date = month + " " + day;
        else if (!month.equals(" "))
            date = month;
        else if (!day.equals(" "))
            date = "Day " + day;

        try {
            double amt = Double.parseDouble(amount);
            Transaction t;
            if (type.equals("Debit")) {
                model.addRow(new Object[]{date, account, String.format("%.2f", amt), ""});
                t = new Transaction(date, account, amt, 0.0);
            } else {
                model.addRow(new Object[]{date, " " + account, "", String.format("%.2f", amt)});
                t = new Transaction(date, account, 0.0, amt);
            }
            journal.add(t);
            saveData();
        } catch (NumberFormatException ignored) {
        }
        clearInputs();
    }

    private void saveEdit() {
        if (editingRow == -1) return;

        String month = cmbMonth.getSelectedItem().toString();
        String day = cmbDay.getSelectedItem().toString();
        String account = cmbAccount.getSelectedItem().toString();
        String type = cmbType.getSelectedItem().toString();
        String amount = textAmount.getText().trim();

        if (amount.isEmpty() || account.isEmpty()) return;

        String date = "";
        if (!month.equals(" ") && !day.equals(" "))
            date = month + " " + day;
        else if (!month.equals(" "))
            date = month;
        else if (!day.equals(" "))
            date = "Day " + day;

        try {
            double amt = Double.parseDouble(amount);
            Transaction t;
            if (type.equals("Debit")) {
                model.setValueAt(date, editingRow, 0);
                model.setValueAt(account, editingRow, 1);
                model.setValueAt(String.format("%.2f", amt), editingRow, 2);
                model.setValueAt("", editingRow, 3);
                t = new Transaction(date, account, amt, 0.0);
            } else {
                model.setValueAt(date, editingRow, 0);
                model.setValueAt(" " + account, editingRow, 1);
                model.setValueAt("", editingRow, 2);
                model.setValueAt(String.format("%.2f", amt), editingRow, 3);
                t = new Transaction(date, account, 0.0, amt);
            }
            journal.set(editingRow, t);
            saveData();
        } catch (NumberFormatException ignored) {
        }

        editingRow = -1;
        clearInputs();
    }

    private void clearInputs() {
        textAmount.setText("");
        cmbAccount.setSelectedIndex(0);
        cmbType.setSelectedIndex(0);
        cmbMonth.setSelectedIndex(0);
        cmbDay.setSelectedIndex(0);
    }

    private static void saveData() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (Transaction t : journal)
                pw.println(t.toString());
        } catch (IOException ignored) {
        }
    }

    private static void loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                Transaction t = Transaction.fromString(line);
                if (t != null) journal.add(t);
            }
        } catch (IOException ignored) {
        }
    }
}