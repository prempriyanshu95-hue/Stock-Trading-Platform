import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

class Stock {
    private String symbol;
    private double price;

    public Stock(String symbol, double price) {
        this.symbol = symbol;
        this.price = price;
    }

    public String getSymbol() {
        return symbol;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}

class Portfolio {
    private double balance;
    private Map<String, Integer> holdings;

    public Portfolio(double balance) {
        this.balance = balance;
        this.holdings = new HashMap<>();
    }

    public double getBalance() {
        return balance;
    }

    public Map<String, Integer> getHoldings() {
        return holdings;
    }

    public void buyStock(String symbol, double price, int quantity) {
        double cost = price * quantity;
        if (balance >= cost) {
            balance -= cost;
            holdings.put(symbol, holdings.getOrDefault(symbol, 0) + quantity);
        }
    }

    public void sellStock(String symbol, double price, int quantity) {
        if (holdings.containsKey(symbol) && holdings.get(symbol) >= quantity) {
            balance += price * quantity;
            int newQuantity = holdings.get(symbol) - quantity;
            if (newQuantity == 0) {
                holdings.remove(symbol);
            } else {
                holdings.put(symbol, newQuantity);
            }
        }
    }

    public double getPortfolioValue(Map<String, Stock> marketData) {
        double value = 0.0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            if (marketData.containsKey(entry.getKey())) {
                value += marketData.get(entry.getKey()).getPrice() * entry.getValue();
            }
        }
        return value;
    }
}

public class StockTradingPlatform extends JFrame {

    private Map<String, Stock> market;
    private Portfolio portfolio;
    private DefaultTableModel marketModel;
    private JTextArea portfolioArea;
    private JLabel balanceLabel;
    private JLabel totalValueLabel;
    private JComboBox<String> stockSelector;
    private JTextField quantityInput;

    public StockTradingPlatform() {
        market = new HashMap<>();
        market.put("AAPL", new Stock("AAPL", 150.0));
        market.put("GOOGL", new Stock("GOOGL", 2800.0));
        market.put("AMZN", new Stock("AMZN", 3400.0));
        market.put("TSLA", new Stock("TSLA", 700.0));
        market.put("MSFT", new Stock("MSFT", 300.0));

        portfolio = new Portfolio(10000.00);

        setTitle("Stock Trading Platform");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel marketPanel = new JPanel(new BorderLayout());
        marketPanel.setBorder(BorderFactory.createTitledBorder("Market Data"));

        String[] columns = {"Symbol", "Price"};
        marketModel = new DefaultTableModel(columns, 0);
        JTable marketTable = new JTable(marketModel);
        marketPanel.add(new JScrollPane(marketTable), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh Market Prices");
        marketPanel.add(refreshButton, BorderLayout.SOUTH);

        add(marketPanel, BorderLayout.WEST);

        JPanel portfolioPanel = new JPanel(new BorderLayout());
        portfolioPanel.setBorder(BorderFactory.createTitledBorder("My Portfolio"));

        portfolioArea = new JTextArea();
        portfolioArea.setEditable(false);
        portfolioPanel.add(new JScrollPane(portfolioArea), BorderLayout.CENTER);

        JPanel statsPanel = new JPanel(new GridLayout(2, 1));
        balanceLabel = new JLabel("Cash Balance: $10000.00");
        totalValueLabel = new JLabel("Total Portfolio Value: $0.00");
        statsPanel.add(balanceLabel);
        statsPanel.add(totalValueLabel);

        portfolioPanel.add(statsPanel, BorderLayout.SOUTH);

        add(portfolioPanel, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();
        controlPanel.setBorder(BorderFactory.createTitledBorder("Trade Operations"));

        stockSelector = new JComboBox<>();
        for (String symbol : market.keySet()) {
            stockSelector.addItem(symbol);
        }

        quantityInput = new JTextField(5);
        JButton buyButton = new JButton("Buy");
        JButton sellButton = new JButton("Sell");

        controlPanel.add(new JLabel("Stock:"));
        controlPanel.add(stockSelector);
        controlPanel.add(new JLabel("Quantity:"));
        controlPanel.add(quantityInput);
        controlPanel.add(buyButton);
        controlPanel.add(sellButton);

        add(controlPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> updateMarketPrices());

        buyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleTrade(true);
            }
        });

        sellButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleTrade(false);
            }
        });

        updateMarketTable();
        updatePortfolioDisplay();
        setVisible(true);
    }

    private void updateMarketPrices() {
        Random random = new Random();
        for (Stock stock : market.values()) {
            double change = (random.nextDouble() - 0.5) * 10;
            double newPrice = Math.max(1.0, stock.getPrice() + change);
            stock.setPrice(newPrice);
        }
        updateMarketTable();
        updatePortfolioDisplay();
    }

    private void updateMarketTable() {
        marketModel.setRowCount(0);
        for (Stock stock : market.values()) {
            marketModel.addRow(new Object[]{stock.getSymbol(), String.format("%.2f", stock.getPrice())});
        }
    }

    private void handleTrade(boolean isBuy) {
        try {
            String symbol = (String) stockSelector.getSelectedItem();
            int quantity = Integer.parseInt(quantityInput.getText());
            Stock stock = market.get(symbol);

            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be positive.");
                return;
            }

            if (isBuy) {
                if (portfolio.getBalance() >= stock.getPrice() * quantity) {
                    portfolio.buyStock(symbol, stock.getPrice(), quantity);
                } else {
                    JOptionPane.showMessageDialog(this, "Insufficient funds.");
                }
            } else {
                if (portfolio.getHoldings().getOrDefault(symbol, 0) >= quantity) {
                    portfolio.sellStock(symbol, stock.getPrice(), quantity);
                } else {
                    JOptionPane.showMessageDialog(this, "Insufficient stocks to sell.");
                }
            }
            updatePortfolioDisplay();
            quantityInput.setText("");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid quantity.");
        }
    }

    private void updatePortfolioDisplay() {
        StringBuilder sb = new StringBuilder();
        Map<String, Integer> holdings = portfolio.getHoldings();

        sb.append("Symbol\tQty\tCurrent Value\n");
        sb.append("------------------------------------------\n");

        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            String symbol = entry.getKey();
            int qty = entry.getValue();
            double currentPrice = market.get(symbol).getPrice();
            double value = qty * currentPrice;
            sb.append(String.format("%s\t%d\t$%.2f\n", symbol, qty, value));
        }

        portfolioArea.setText(sb.toString());
        balanceLabel.setText(String.format("Cash Balance: $%.2f", portfolio.getBalance()));

        double totalVal = portfolio.getBalance() + portfolio.getPortfolioValue(market);
        totalValueLabel.setText(String.format("Total Portfolio Value: $%.2f", totalVal));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StockTradingPlatform());
    }
}