package jframe;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class MainMenu extends JFrame {
    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JButton btnJournal, btnLedger, btnTrialBalance, btnFinancialStatement, btnExit;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                MainMenu frame = new MainMenu();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public MainMenu() {
        setTitle("Main Menu - Accounting Cycle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setResizable(true);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(15, 15, 15, 15));
        contentPane.setBackground(new Color(240, 240, 240));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        JLabel lblTitle = new JLabel("MENU", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Rockwell", Font.BOLD, 36));
        lblTitle.setForeground(new Color(33, 33, 33));
        lblTitle.setBounds(249, 70, 700, 60);
        contentPane.add(lblTitle);

        btnJournal = new JButton("JOURNAL");
        btnJournal.setBounds(400, 160, 400, 60);
        btnJournal.setFont(new Font("Rockwell", Font.PLAIN, 18));
        btnJournal.setBorder(new LineBorder(new Color(51, 102, 153), 2));
        applyButtonStyle(btnJournal);
        contentPane.add(btnJournal);

        btnLedger = new JButton("LEDGER");
        btnLedger.setBounds(400, 250, 400, 60);
        btnLedger.setFont(new Font("Rockwell", Font.PLAIN, 18));
        btnLedger.setBorder(new LineBorder(new Color(51, 102, 153), 2));
        applyButtonStyle(btnLedger);
        contentPane.add(btnLedger);

        btnTrialBalance = new JButton("TRIAL BALANCE");
        btnTrialBalance.setBounds(400, 340, 400, 60);
        btnTrialBalance.setFont(new Font("Rockwell", Font.PLAIN, 18));
        btnTrialBalance.setBorder(new LineBorder(new Color(51, 102, 153), 2));
        applyButtonStyle(btnTrialBalance);
        contentPane.add(btnTrialBalance);

        btnFinancialStatement = new JButton("FINANCIAL STATEMENT");
        btnFinancialStatement.setBounds(400, 430, 400, 60);
        btnFinancialStatement.setFont(new Font("Rockwell", Font.PLAIN, 18));
        btnFinancialStatement.setBorder(new LineBorder(new Color(51, 102, 153), 2));
        applyButtonStyle(btnFinancialStatement);
        contentPane.add(btnFinancialStatement);

        btnExit = new JButton("EXIT");
        btnExit.setBounds(400, 520, 400, 60);
        btnExit.setFont(new Font("Rockwell", Font.PLAIN, 18));
        btnExit.setBorder(new LineBorder(new Color(51, 102, 153), 2));
        applyButtonStyle(btnExit);
        contentPane.add(btnExit);

        btnJournal.addActionListener(e -> {
            JournalizingTransactions journal = new JournalizingTransactions();
            journal.setVisible(true);
            this.dispose();
        });

        btnLedger.addActionListener(e -> {
            PostingToTheLedger ledger = new PostingToTheLedger();
            ledger.setVisible(true);
            this.dispose();
        });

        btnTrialBalance.addActionListener(e -> {
            TrialBalance trial = new TrialBalance();
            trial.setVisible(true);
            this.dispose();
        });

        btnFinancialStatement.addActionListener(e -> {
            PreparationOfFinancialStatement financial = new PreparationOfFinancialStatement(this);
            financial.setVisible(true);
            this.setVisible(false);
        });

        btnExit.addActionListener(e -> System.exit(0));
    }

    private void applyButtonStyle(JButton button) {
        button.setBackground(Color.WHITE);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(new Color(70, 130, 180));
                button.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(Color.WHITE);
                button.setForeground(Color.BLACK);
            }
        });
    }
}