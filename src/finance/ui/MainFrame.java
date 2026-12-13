package src.finance.ui;

import finance.service.TransactionService;
import src.finance.service.BudgetService;
import src.finance.service.ReportService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

<<<<<<< Updated upstream
public class MainFrame extends JFrame{
   public MainFrame(){
      super("PathFIT");
      setLayout(new GridLayout(3, 1, 2, 1));      
          
      JPanel titleText = new JPanel(new GridLayout(2, 1, 0, 1));
      JPanel buttonboxes = new JPanel(new GridLayout(3, 1, 0, 30));
      
      JLabel title = new JLabel("PATHFIN",JLabel.CENTER);
      title.setFont(new Font("SansSerif",Font.BOLD, 70));
      
      JLabel underTitle = new JLabel("Personal Finance and Expense Management System",JLabel.CENTER);
      underTitle.setFont(new Font("SansSerif",Font.BOLD, 30));
      
      titleText.add(title);
      titleText.add(underTitle);
      
      JButton transactionsButton = new JButton("Transactions");
      JButton budgetsButton = new JButton("Budgets");
      JButton reportsButton = new JButton("Reports");
      
      JButton[] buttons = {transactionsButton,budgetsButton,reportsButton};
      
      for(JButton button : buttons){
         button.setFont(new Font("SansSerif",Font.BOLD, 30));
         button.setPreferredSize(new Dimension(300,60));
         buttonboxes.add(button);
      }
      
      JPanel titleSpace = new JPanel(new FlowLayout(FlowLayout.CENTER));
      titleSpace.add(titleText);
      
      JPanel buttonSpace = new JPanel(new FlowLayout(FlowLayout.CENTER));
      buttonSpace.add(buttonboxes);
      
      
      Container mainBoard = getContentPane();
      TransactionService transactions = new TransactionService();
      ReportPanel report = new ReportPanel(new ReportService(transactions));
      BudgetPanel budget = new BudgetPanel(new BudgetService(transactions));
      
      transactionsButton.addActionListener(e -> {
         JOptionPane.showMessageDialog(this, "You clicked Transactions");
      });
      
      budgetsButton.addActionListener(e -> {
         setContentPane(budget);
         revalidate();
         repaint();
      });
      
     budget.getBackButton().addActionListener(e -> {
      setContentPane(mainBoard);
      revalidate();
      repaint();
     });
      
      reportsButton.addActionListener(e -> {
         report.refreshReport();
         setContentPane(report);
         revalidate();
         repaint();
      });
      
      report.getBackButton().addActionListener(e->{
         setContentPane(mainBoard);
         revalidate();
         repaint();
      });
      
      add(titleSpace);
      add(buttonSpace);
      setSize(1200,800);
      setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      setLocationRelativeTo(null);
   }
}
=======
import finance.service.TransactionService;
import src.finance.service.BudgetService;
import src.finance.service.ReportService;

public class MainFrame extends JFrame {

    public MainFrame() {

        super("PathFIN");

        setLayout(new GridLayout(3, 1, 2, 1));

        JPanel titleText = new JPanel(new GridLayout(2, 1, 0, 1));
        JPanel buttonboxes = new JPanel(new GridLayout(3, 1, 0, 30));

        JLabel title = new JLabel("PATHFIN", JLabel.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 70));

        JLabel underTitle = new JLabel(
            "Personal Finance and Expense Management System",
            JLabel.CENTER
        );

        underTitle.setFont(new Font("SansSerif", Font.BOLD, 30));

        titleText.add(title);
        titleText.add(underTitle);

        JButton transactionsButton = new JButton("Transactions");
        JButton budgetsButton = new JButton("Budgets");
        JButton reportsButton = new JButton("Reports");

        JButton[] buttons = {
            transactionsButton, budgetsButton, reportsButton
        };

        for (JButton button : buttons) {
            button.setFont(new Font("SansSerif", Font.BOLD, 30));
            button.setPreferredSize(new Dimension(300, 60));
            buttonboxes.add(button);
        }

        JPanel titleSpace = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titleSpace.add(titleText);

        JPanel buttonSpace = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonSpace.add(buttonboxes);

        // Main dashboard
        Container mainBoard = getContentPane();

        // Shared transaction service
        TransactionService transactionService = new TransactionService();

        // Panels
        ReportPanel report = new ReportPanel(new ReportService(transactionService));
        BudgetPanel budget = new BudgetPanel(new BudgetService(transactionService));
        TransactionPanel transaction = new TransactionPanel(transactionService);
        
        // Transactions button
        transactionsButton.addActionListener(e -> {

            transaction.refreshTable();

            setContentPane(transaction);
            revalidate();
            repaint();
        });
         
        // Back to dashboard from Transactions
        transaction.getBackButton().addActionListener(e -> {
            setContentPane(mainBoard);
            revalidate();
            repaint();
        }); 
        
        // Budgets button
        budgetsButton.addActionListener(e -> {
            setContentPane(budget);
            revalidate();
            repaint();
        });
         
        // Back to dashboard from Budget
        budget.getBackButton().addActionListener(e -> {
            setContentPane(mainBoard);
            revalidate();
            repaint();
        });
        
        // Reports button
        reportsButton.addActionListener(e -> {
            report.refreshReport();
            setContentPane(report);
            revalidate();
            repaint();
        });

        // Back to dashboard from Reports
        report.getBackButton().addActionListener(e -> {

            setContentPane(mainBoard);
            revalidate();
            repaint();
        });

        // Dashboard layout
        add(titleSpace);
        add(buttonSpace);

        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }
}
>>>>>>> Stashed changes
