package src.finance.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ReportPanel extends JPanel{
   private final JButton backButton = new JButton("Back to dashboard");
   
   public ReportPanel(){
      setLayout(new BorderLayout(10,10));
      
      JLabel headTitle = new JLabel("Monthly Financial Summary", JLabel.CENTER);
      headTitle.setFont(new Font("SansSerif", Font.BOLD,60));
      add(headTitle,BorderLayout.NORTH);
      
      // Month selector
      JButton previousMonth = new JButton("Previous");
      JButton nextMonth = new JButton("Next");
      JLabel monthLabel = new JLabel("", JLabel.CENTER);

      java.time.YearMonth currentMonth = java.time.YearMonth.now();
      java.time.format.DateTimeFormatter monthFormat = java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy");

      monthLabel.setText(currentMonth.format(monthFormat));

      previousMonth.addActionListener(e -> {
      java.time.YearMonth selected = java.time.YearMonth.parse(monthLabel.getText(), monthFormat);
      monthLabel.setText(selected.minusMonths(1).format(monthFormat));
      });

      nextMonth.addActionListener(e -> {
      java.time.YearMonth selected = java.time.YearMonth.parse(monthLabel.getText(), monthFormat);
      monthLabel.setText(selected.plusMonths(1).format(monthFormat));
      });

      JPanel monthBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
      monthBar.add(previousMonth);
      monthBar.add(monthLabel);
      monthBar.add(nextMonth);

// Monthly totals
      JPanel totalsPanel = new JPanel(new GridLayout(0, 2, 24, 6));
      totalsPanel.setBorder(BorderFactory.createTitledBorder("Monthly totals"));

      String[] totals = {"Income", "Expenses", "Net"};
      for (String total : totals) {
         totalsPanel.add(new JLabel(total));
         totalsPanel.add(new JLabel("—", JLabel.RIGHT));
      }

// Expense categories
      JPanel categoriesPanel = new JPanel(new GridLayout(0, 2, 24, 6));
      categoriesPanel.setBorder(BorderFactory.createTitledBorder("Expenses by category"));

      String[] categories = {
          "Food", "Transportation", "Education", "Bills",
          "Entertainment", "Shopping", "Other Expenses"
      };

      for (String category : categories) {
         categoriesPanel.add(new JLabel(category));
         categoriesPanel.add(new JLabel("—", JLabel.RIGHT));
      }

      // Put all three sections between your heading and Back button
      JPanel reportBody = new JPanel(new BorderLayout(0, 12));
      reportBody.add(monthBar, BorderLayout.NORTH);
      reportBody.add(totalsPanel, BorderLayout.CENTER);
      reportBody.add(categoriesPanel, BorderLayout.SOUTH);

      JPanel middle = new JPanel(new FlowLayout(FlowLayout.CENTER));
      middle.add(reportBody);
      add(middle, BorderLayout.CENTER);
      
      
      JPanel returnSpace = new JPanel(new FlowLayout(FlowLayout.CENTER));
      returnSpace.add(backButton);
      add(returnSpace, BorderLayout.SOUTH);      
   }
   
   public JButton getBackButton(){
      return backButton;
   }
}