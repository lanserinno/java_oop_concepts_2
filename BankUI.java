import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BankUI extends JFrame {
    private JTextField depositField;
    private JComboBox<String> bankComboBox;
    private JLabel interestLabel;
    private JLabel totalLabel;
    private JLabel calculationLabel;
    private JButton calculateButton;
    
    public BankUI() {
        setTitle("Bank Interest Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(new JLabel("Deposit Amount (₱):"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        depositField = new JTextField(15);
        mainPanel.add(depositField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        mainPanel.add(new JLabel("Select Bank:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        bankComboBox = new JComboBox<>(new String[]{"SBI", "ICICI", "AXIS"});
        mainPanel.add(bankComboBox, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        calculateButton = new JButton("Calculate Interest");
        calculateButton.setFont(new Font("Arial", Font.BOLD, 14));
        calculateButton.setPreferredSize(new Dimension(200, 35));
        mainPanel.add(calculateButton, gbc);
        
        JPanel resultPanel = new JPanel(new GridBagLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder("Results"));
        GridBagConstraints resultGbc = new GridBagConstraints();
        resultGbc.insets = new Insets(10, 10, 10, 10);
        
        resultGbc.gridx = 0;
        resultGbc.gridy = 0;
        resultGbc.anchor = GridBagConstraints.WEST;
        resultPanel.add(new JLabel("Interest Amount (₱):"), resultGbc);
        
        resultGbc.gridx = 1;
        interestLabel = new JLabel("0.00");
        interestLabel.setFont(new Font("Arial", Font.BOLD, 14));
        interestLabel.setForeground(Color.BLUE);
        resultPanel.add(interestLabel, resultGbc);
        
        resultGbc.gridx = 0;
        resultGbc.gridy = 1;
        resultPanel.add(new JLabel("Total Amount (₱):"), resultGbc);
        
        resultGbc.gridx = 1;
        totalLabel = new JLabel("0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalLabel.setForeground(Color.GREEN.darker());
        resultPanel.add(totalLabel, resultGbc);
        
        resultGbc.gridx = 0;
        resultGbc.gridy = 2;
        resultGbc.gridwidth = 2;
        resultGbc.fill = GridBagConstraints.BOTH;
        resultGbc.anchor = GridBagConstraints.WEST;
        resultGbc.weightx = 1.0;
        calculationLabel = new JLabel("<html>Calculation: Not calculated yet</html>");
        calculationLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        calculationLabel.setForeground(Color.GRAY);
        calculationLabel.setVerticalAlignment(JLabel.TOP);
        // Set preferred width to allow text wrapping
        calculationLabel.setPreferredSize(new Dimension(400, 100));
        resultPanel.add(calculationLabel, resultGbc);
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        mainPanel.add(resultPanel, gbc);
        
        calculateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calculateInterest();
            }
        });
        
        depositField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calculateInterest();
            }
        });
        
        // Wrap main panel in scroll pane
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        add(scrollPane, BorderLayout.CENTER);
        setPreferredSize(new Dimension(500, 400));
        pack();
        setLocationRelativeTo(null);
        setResizable(true);
    }
    
    private void calculateInterest() {
        try {
            float depositAmount = Float.parseFloat(depositField.getText().trim());
            
            if (depositAmount <= 0) {
                JOptionPane.showMessageDialog(this, 
                    "Deposit amount must be greater than zero!", 
                    "Invalid Input", 
                    JOptionPane.ERROR_MESSAGE);
                interestLabel.setText("0.00");
                totalLabel.setText("0.00");
                calculationLabel.setText("<html>Calculation: Not calculated yet</html>");
                return;
            }
            
            String selectedBank = (String) bankComboBox.getSelectedItem();
            
            Bank bank = null;
            switch (selectedBank) {
                case "SBI":
                    bank = new SBI();
                    break;
                case "ICICI":
                    bank = new ICICI();
                    break;
                case "AXIS":
                    bank = new AXIS();
                    break;
            }
            
            float interestRate = bank.getRateOfInterest();
            
            float interest = (depositAmount * interestRate) / 100.0f;
            float totalAmount = depositAmount + interest;
            
            interestLabel.setText(String.format("%.2f", interest));
            totalLabel.setText(String.format("%.2f", totalAmount));
            
            // Display calculation breakdown
            String calculationText = String.format(
                "<html><b>Calculation Breakdown:</b><br>" +
                "Interest Rate: %.1f%%<br>" +
                "Formula: (Deposit Amount × Interest Rate) ÷ 100<br>" +
                "Calculation: (₱%.2f × %.1f%%) ÷ 100 = ₱%.2f</html>",
                interestRate, depositAmount, interestRate, interest
            );
            calculationLabel.setText(calculationText);
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid number for deposit amount!", 
                "Invalid Input", 
                JOptionPane.ERROR_MESSAGE);
            interestLabel.setText("0.00");
            totalLabel.setText("0.00");
            calculationLabel.setText("<html>Calculation: Not calculated yet</html>");
        }
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new BankUI().setVisible(true);
            }
        });
    }
}

