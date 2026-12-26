// DSA Final Project: Clothes Store System (Java Swing GUI)
// Humaira | 25BSSW-053

import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class StoreSystem extends JFrame {

    static class Item {
        int id, price, qty;
        String name, type;
        Item next;

        Item(int id, String type, String name, int price, int qty) {
            this.id = id;
            this.type = type;
            this.name = name;
            this.price = price;
            this.qty = qty;
        }
    }

    static final int MAX = 20;

    // Linked list of items
    Item head = null;
    int nextId = 1;

    // Stack of deleted items (for undo)
    Item[] stack = new Item[MAX];
    int top = -1;

    // Circular queue of customers
    String[] queue = new String[MAX];
    int front = 0, count = 0;

    // Sales history (another linked list, newest first)
    static class Sale {
        String text;
        Sale next;

        Sale(String text, Sale next) {
            this.text = text;
            this.next = next;
        }
    }

    Sale sales = null;
    long totalSales = 0;

    // Colors
    static final Color DARK = new Color(30, 41, 59);
    static final Color BLUE = new Color(37, 99, 235);
    static final Color GREEN = new Color(22, 163, 74);
    static final Color RED = new Color(220, 38, 38);
    static final Color ORANGE = new Color(217, 119, 6);
    static final Color LIGHT = new Color(241, 245, 249);

    // GUI parts
    DefaultTableModel model = new DefaultTableModel(
            new String[] {"ID", "Category", "Name", "Price (Rs)", "Qty"}, 0) {
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    JTable table = new JTable(model);
    JComboBox<String> typeBox = new JComboBox<>(new String[] {"Women", "Men", "Kids"});
    JTextField nameField = new JTextField(14);
    JTextField priceField = new JTextField(7);
    JTextField qtyField = new JTextField(5);
    JTextField searchField = new JTextField(14);
    JTextField customerField = new JTextField(14);
    JTextField billQtyField = new JTextField("1", 4);
    JComboBox<String> productBox = new JComboBox<>();
    DefaultListModel<String> queueModel = new DefaultListModel<>();
    JTextArea receipt = new JTextArea("Receipt will appear here.");
    JTextArea history = new JTextArea("No sales yet.");
    JLabel itemsCard = new JLabel();
    JLabel stockCard = new JLabel();
    JLabel queueCard = new JLabel();
    JLabel salesCard = new JLabel();

    StoreSystem() {
        super("Clothes Store | Humaira 25BSSW-053");

        // Header with summary cards
        JLabel title = new JLabel("Clothes & Fashion Store", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.setOpaque(false);
        cards.add(card(itemsCard, BLUE));
        cards.add(card(stockCard, GREEN));
        cards.add(card(queueCard, ORANGE));
        cards.add(card(salesCard, RED));

        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setBackground(DARK);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        header.add(title, BorderLayout.NORTH);
        header.add(cards, BorderLayout.CENTER);

        // Inventory tab
        JPanel form = row("Add or update item", new JLabel("Category:"), typeBox,
                new JLabel("Name:"), nameField, new JLabel("Price:"), priceField,
                new JLabel("Qty:"), qtyField, button("Add", GREEN, this::addItem),
                button("Update Selected", BLUE, this::updateItem));

        JPanel tools = row("Manage", new JLabel("Search name:"), searchField,
                button("Search", BLUE, this::searchItem),
                button("Delete Selected", RED, this::deleteItem),
                button("Undo Delete", ORANGE, this::undoDelete),
                button("Sort by Price", DARK, this::sortByPrice));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.setSelectionBackground(new Color(191, 219, 254));
        table.setSelectionForeground(Color.BLACK);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.setDefaultRenderer(Object.class, center);

        // Clicking a row fills the form (for update)
        table.getSelectionModel().addListSelectionListener(e -> {
            Item t = selectedItem();
            if (t != null) {
                typeBox.setSelectedItem(t.type);
                nameField.setText(t.name);
                priceField.setText("" + t.price);
                qtyField.setText("" + t.qty);
            }
        });

        JPanel inventory = panel();
        inventory.add(form, BorderLayout.NORTH);
        inventory.add(new JScrollPane(table), BorderLayout.CENTER);
        inventory.add(tools, BorderLayout.SOUTH);

        // Billing tab
        JPanel join = row("1. Add customer", new JLabel("Name:"), customerField,
                button("Add to Queue", BLUE, this::addCustomer));
        JPanel bill = row("2. Bill the first customer", new JLabel("Item:"), productBox,
                new JLabel("Qty:"), billQtyField,
                button("Make Bill", GREEN, this::billCustomer));

        JPanel forms = new JPanel(new GridLayout(2, 1));
        forms.setOpaque(false);
        forms.add(join);
        forms.add(bill);

        receipt.setEditable(false);
        receipt.setFont(new Font("Monospaced", Font.PLAIN, 15));
        history.setEditable(false);
        history.setFont(new Font("Monospaced", Font.PLAIN, 14));

        JPanel lists = new JPanel(new GridLayout(1, 2, 12, 0));
        lists.setOpaque(false);
        lists.add(titled("Waiting queue (first is served first)", new JList<>(queueModel)));
        lists.add(titled("Receipt", receipt));

        JPanel billing = panel();
        billing.add(forms, BorderLayout.NORTH);
        billing.add(lists, BorderLayout.CENTER);

        // History tab
        JPanel past = panel();
        past.add(titled("Sales history (newest first)", history), BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabs.addTab("Home", homePage(tabs));
        tabs.addTab("Inventory", inventory);
        tabs.addTab("Billing", billing);
        tabs.addTab("Sales History", past);

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        addLast(new Item(nextId++, "Women", "Party Dress", 3500, 8));
        addLast(new Item(nextId++, "Men", "Shirt", 1200, 15));
        addLast(new Item(nextId++, "Women", "Gloves", 450, 20));
        addLast(new Item(nextId++, "Men", "Jeans", 1800, 12));
        addLast(new Item(nextId++, "Women", "Hat", 800, 6));
        addLast(new Item(nextId++, "Women", "Shoes", 2500, 9));
        addLast(new Item(nextId++, "Kids", "Hoodie", 1500, 7));
        refresh();

        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    // Home page: fashion.png as background (must be in the same folder)
    JPanel homePage(JTabbedPane tabs) {
        Image picture = new ImageIcon("C:\\Users\\Admin\\Documents\\dssa final project\\fashion.png").getImage();
        JPanel home = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int w = picture.getWidth(this), h = picture.getHeight(this);
                if (w <= 0 || h <= 0) return;
                // Repeat the picture side by side so it is not stretched
                int width = w * getHeight() / h;
                for (int x = (getWidth() % width - width) / 2; x < getWidth(); x += width) {
                    g.drawImage(picture, x, 0, width, getHeight(), this);
                }
            }
        };
        home.setBackground(new Color(252, 231, 243));

        JLabel welcome = new JLabel("Welcome to Clothes & Fashion Store");
        welcome.setFont(new Font("Serif", Font.BOLD, 30));
        welcome.setForeground(Color.WHITE);

        JPanel box = new JPanel(new GridLayout(0, 1, 0, 14));
        box.setBackground(DARK);
        box.setBorder(BorderFactory.createEmptyBorder(24, 36, 24, 36));
        box.add(welcome);
        box.add(button("Enter Store", GREEN, () -> tabs.setSelectedIndex(1)));
        home.add(box);
        return home;
    }

    JPanel panel() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(LIGHT);
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return p;
    }

    JLabel card(JLabel label, Color color) {
        label.setOpaque(true);
        label.setBackground(color);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));
        return label;
    }

    JScrollPane titled(String title, JComponent part) {
        JScrollPane s = new JScrollPane(part);
        s.setBorder(BorderFactory.createTitledBorder(title));
        return s;
    }

    JButton button(String text, Color color, Runnable action) {
        JButton b = new JButton(text);
        b.setUI(new BasicButtonUI());
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        return b;
    }

    JPanel row(String title, JComponent... parts) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.setOpaque(false);
        for (JComponent c : parts) p.add(c);
        return p;
    }

    void message(String text) {
        JOptionPane.showMessageDialog(this, text);
    }

    // Returns -1 if the text is not a valid number
    int number(JTextField field) {
        try {
            int n = Integer.parseInt(field.getText().trim());
            return n >= 0 ? n : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // Show the linked list in the table, dropdown and cards
    void refresh() {
        model.setRowCount(0);
        productBox.removeAllItems();
        int items = 0, stock = 0;
        for (Item t = head; t != null; t = t.next) {
            model.addRow(new Object[] {t.id, t.type, t.name, t.price, t.qty});
            productBox.addItem(t.id + " - " + t.name);
            items++;
            stock += t.qty;
        }
        itemsCard.setText("Products: " + items);
        stockCard.setText("Stock: " + stock);
        queueCard.setText("In queue: " + count);
        salesCard.setText("Sales: Rs " + totalSales);
    }

    // ---------- Linked List ----------
    void addLast(Item item) {
        item.next = null;
        if (head == null) {
            head = item;
            return;
        }
        Item t = head;
        while (t.next != null) t = t.next;
        t.next = item;
    }

    // Item of the selected table row (null if nothing is selected)
    Item selectedItem() {
        int row = table.getSelectedRow();
        if (row == -1) return null;
        int id = (int) model.getValueAt(row, 0);
        Item t = head;
        while (t != null && t.id != id) t = t.next;
        return t;
    }

    void addItem() {
        String name = nameField.getText().trim();
        int price = number(priceField);
        int qty = number(qtyField);
        if (name.isEmpty() || price < 0 || qty < 0) {
            message("Enter a name, a valid price and a quantity.");
            return;
        }
        addLast(new Item(nextId++, (String) typeBox.getSelectedItem(), name, price, qty));
        nameField.setText("");
        priceField.setText("");
        qtyField.setText("");
        refresh();
    }

    void updateItem() {
        Item item = selectedItem();
        String name = nameField.getText().trim();
        int price = number(priceField);
        int qty = number(qtyField);
        if (item == null || name.isEmpty() || price < 0 || qty < 0) {
            message("Select an item and enter valid details.");
            return;
        }
        item.type = (String) typeBox.getSelectedItem();
        item.name = name;
        item.price = price;
        item.qty = qty;
        refresh();
    }

    // ---------- Linear Search ----------
    void searchItem() {
        String key = searchField.getText().trim().toLowerCase();
        if (key.isEmpty()) {
            message("Enter a name to search.");
            return;
        }
        int row = 0;
        for (Item t = head; t != null; t = t.next, row++) {
            if (t.name.toLowerCase().contains(key)) {
                table.setRowSelectionInterval(row, row);
                table.scrollRectToVisible(table.getCellRect(row, 0, true));
                return;
            }
        }
        message("Item not found.");
    }

    // ---------- Delete (push on stack) ----------
    void deleteItem() {
        Item item = selectedItem();
        if (item == null) {
            message("Select an item in the table first.");
            return;
        }
        if (top == MAX - 1) {
            message("Undo stack is full, cannot delete.");
            return;
        }
        if (item == head) {
            head = head.next;
        } else {
            Item prev = head;
            while (prev.next != item) prev = prev.next;
            prev.next = item.next;
        }
        stack[++top] = item;
        refresh();
    }

    // ---------- Undo (pop from stack) ----------
    void undoDelete() {
        if (top == -1) {
            message("Nothing to undo.");
            return;
        }
        addLast(stack[top--]);
        refresh();
    }

    // ---------- Bubble Sort by price ----------
    void sortByPrice() {
        if (head == null) return;
        boolean swapped;
        do {
            swapped = false;
            Item prev = null, a = head;
            while (a.next != null) {
                Item b = a.next;
                if (a.price > b.price) {
                    // swap the two nodes
                    a.next = b.next;
                    b.next = a;
                    if (prev == null) head = b;
                    else prev.next = b;
                    prev = b;
                    swapped = true;
                } else {
                    prev = a;
                    a = b;
                }
            }
        } while (swapped);
        refresh();
    }

    // ---------- Queue ----------
    void showQueue() {
        queueModel.clear();
        for (int i = 0; i < count; i++) {
            queueModel.addElement((i + 1) + ".  " + queue[(front + i) % MAX]);
        }
        queueCard.setText("In queue: " + count);
    }

    void addCustomer() {
        String name = customerField.getText().trim();
        if (name.isEmpty()) {
            message("Enter customer name.");
            return;
        }
        if (count == MAX) {
            message("Queue is full.");
            return;
        }
        queue[(front + count) % MAX] = name;
        count++;
        customerField.setText("");
        showQueue();
    }

    void billCustomer() {
        if (count == 0) {
            message("No customer in queue.");
            return;
        }
        int index = productBox.getSelectedIndex();
        if (index == -1) {
            message("No item available.");
            return;
        }
        Item item = head;
        for (int i = 0; i < index; i++) item = item.next;
        int qty = number(billQtyField);
        if (qty < 1 || qty > item.qty) {
            message("Wrong quantity. Available: " + item.qty);
            return;
        }
        String customer = queue[front];
        front = (front + 1) % MAX;
        count--;
        item.qty -= qty;
        long total = (long) item.price * qty;
        totalSales += total;

        receipt.setText("===== STORE RECEIPT =====\n\n"
                + "Customer : " + customer + "\n"
                + "Item     : " + item.name + "\n"
                + "Price    : Rs " + item.price + "\n"
                + "Quantity : " + qty + "\n"
                + "-------------------------\n"
                + "TOTAL    : Rs " + total + "\n\n"
                + "Thank you!");

        sales = new Sale(customer + "  |  " + item.name + " x " + qty + "  |  Rs " + total, sales);
        String all = "";
        for (Sale s = sales; s != null; s = s.next) all += s.text + "\n";
        history.setText(all);

        refresh();
        showQueue();
        productBox.setSelectedIndex(index);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StoreSystem().setVisible(true));
    }
}
