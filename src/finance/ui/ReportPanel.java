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
      
      JPanel returnSpace = new JPanel(new FlowLayout(FlowLayout.CENTER));
      returnSpace.add(backButton);
      add(returnSpace, BorderLayout.SOUTH);      
   }
   
   public JButton getBackButton(){
      return backButton;
   }
}