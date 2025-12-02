import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class LogisticsSystem extends JFrame {
    private static final Color DARK_BG = new Color(15, 15, 26);
    private static final Color DARKER_BG = new Color(5, 5, 16);
    private static final Color PRIMARY_PURPLE = new Color(139, 92, 246);
    private static final Color LIGHT_PURPLE = new Color(167, 139, 250);
    private static final Color ACCENT_PURPLE = new Color(196, 181, 253);
    private static final Color GLASS_BG = new Color(139, 92, 246, 20);
    private static final Color GLASS_BORDER = new Color(139, 92, 246, 60);
    private static final Color TEXT_COLOR = new Color(232, 232, 240);
    
    private Database db;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}
        
        SwingUtilities.invokeLater(() -> {
            LogisticsSystem app = new LogisticsSystem();
            app.setVisible(true);
        });
    }
    
    public LogisticsSystem() {
        db = Database.getInstance();
        setTitle("Logistics Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1300, 800);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1100, 700));
        
        JPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new BorderLayout());
        
        JPanel sidebar = createSidebar();
        mainPanel.add(sidebar, BorderLayout.WEST);
        
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        contentPanel.add(createDashboardPanel(), "dashboard");
        contentPanel.add(createCustomerPanel(), "customers");
        contentPanel.add(createVehiclePanel(), "vehicles");
        contentPanel.add(createDriverPanel(), "drivers");
        contentPanel.add(createShipmentPanel(), "shipments");
        contentPanel.add(createDispatchPanel(), "dispatch");
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }
    
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(new Color(15, 15, 26, 250));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, GLASS_BORDER));
        
        JPanel logoPanel = new JPanel();
        logoPanel.setOpaque(false);
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));
        
        JLabel logo = new JLabel("LOGISTICS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel tagline = new JLabel("Management System");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tagline.setForeground(ACCENT_PURPLE);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        logoPanel.add(logo);
        logoPanel.add(Box.createVerticalStrut(5));
        logoPanel.add(tagline);
        sidebar.add(logoPanel);
        
        JSeparator sep = new JSeparator();
        sep.setForeground(GLASS_BORDER);
        sep.setMaximumSize(new Dimension(200, 1));
        sidebar.add(sep);
        sidebar.add(Box.createVerticalStrut(20));
        
        String[] menuItems = {"Dashboard", "Customers", "Vehicles", "Drivers", "Shipments", "Dispatch"};
        String[] cards = {"dashboard", "customers", "vehicles", "drivers", "shipments", "dispatch"};
        
        for (int i = 0; i < menuItems.length; i++) {
            final String card = cards[i];
            JButton btn = createNavButton(menuItems[i]);
            btn.addActionListener(e -> cardLayout.show(contentPanel, card));
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(5));
        }
        
        sidebar.add(Box.createVerticalGlue());
        
        JLabel version = new JLabel("Version 1.0");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        version.setForeground(new Color(ACCENT_PURPLE.getRed(), ACCENT_PURPLE.getGreen(), ACCENT_PURPLE.getBlue(), 128));
        version.setAlignmentX(Component.CENTER_ALIGNMENT);
        version.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        sidebar.add(version);
        
        return sidebar;
    }
    
    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(ACCENT_PURPLE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(200, 45));
        btn.setPreferredSize(new Dimension(200, 45));
        btn.setMinimumSize(new Dimension(200, 45));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setOpaque(true);
        btn.setBackground(DARK_BG);
        
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(PRIMARY_PURPLE);
                btn.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(DARK_BG);
                btn.setForeground(ACCENT_PURPLE);
            }
        });
        return btn;
    }
    
    private JPanel createDashboardPanel() {
        JPanel panel = new GlassPanel();
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        panel.add(title, BorderLayout.NORTH);
        
        JPanel statsPanel = new JPanel(new GridLayout(2, 4, 15, 15));
        statsPanel.setOpaque(false);
        
        Map<String, Integer> stats = db.getStatistics();
        statsPanel.add(createStatCard("Customers", stats.get("totalCustomers"), PRIMARY_PURPLE));
        statsPanel.add(createStatCard("Vehicles", stats.get("totalVehicles"), new Color(6, 182, 212)));
        statsPanel.add(createStatCard("Drivers", stats.get("totalDrivers"), new Color(16, 185, 129)));
        statsPanel.add(createStatCard("Shipments", stats.get("totalShipments"), new Color(245, 158, 11)));
        statsPanel.add(createStatCard("Pending", stats.get("pendingShipments"), new Color(239, 68, 68)));
        statsPanel.add(createStatCard("Processed", stats.get("processedShipments"), new Color(245, 158, 11)));
        statsPanel.add(createStatCard("In Transit", stats.get("inTransitShipments"), new Color(59, 130, 246)));
        statsPanel.add(createStatCard("Delivered", stats.get("deliveredShipments"), new Color(16, 185, 129)));
        
        panel.add(statsPanel, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createStatCard(String title, int value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(245, 243, 255));
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(color, 2, true),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel valueLabel = new JLabel(String.valueOf(value));
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(color);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(Box.createVerticalGlue());
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(titleLabel);
        card.add(Box.createVerticalGlue());
        
        return card;
    }
    
    private JPanel createCustomerPanel() {
        JPanel panel = new GlassPanel();
        panel.setLayout(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        JLabel title = new JLabel("Customer Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        toolbar.setOpaque(false);
        
        JButton addIndBtn = createStyledButton("Add Individual", true);
        JButton addCorpBtn = createStyledButton("Add Corporate", true);
        JButton deleteBtn = createStyledButton("Delete", false);
        
        toolbar.add(addIndBtn);
        toolbar.add(addCorpBtn);
        toolbar.add(deleteBtn);
        
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.WEST);
        header.add(toolbar, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Name", "Type", "Email", "Phone", "Details"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = createStyledTable(model);
        
        refreshCustomerTable(model);
        
        JScrollPane scroll = new JScrollPane(table);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createLineBorder(GLASS_BORDER));
        panel.add(scroll, BorderLayout.CENTER);
        
        addIndBtn.addActionListener(e -> {
            JTextField name = new JTextField();
            JTextField email = new JTextField();
            JTextField phone = new JTextField();
            JTextField address = new JTextField();
            JTextField nationalId = new JTextField();
            
            Object[] fields = {"Name:", name, "Email:", email, "Phone:", phone, "Address:", address, "National ID:", nationalId};
            int result = JOptionPane.showConfirmDialog(this, fields, "Add Individual Customer", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION && !name.getText().isEmpty()) {
                String id = db.generateCustomerId();
                IndividualCustomer c = new IndividualCustomer(id, name.getText(), email.getText(), phone.getText(), address.getText(), nationalId.getText());
                db.addCustomer(c);
                refreshCustomerTable(model);
                JOptionPane.showMessageDialog(this, "Customer added: " + id);
            }
        });
        
        addCorpBtn.addActionListener(e -> {
            JTextField name = new JTextField();
            JTextField email = new JTextField();
            JTextField phone = new JTextField();
            JTextField address = new JTextField();
            JTextField regNo = new JTextField();
            JTextField industry = new JTextField();
            
            Object[] fields = {"Company:", name, "Email:", email, "Phone:", phone, "Address:", address, "Reg No:", regNo, "Industry:", industry};
            int result = JOptionPane.showConfirmDialog(this, fields, "Add Corporate Customer", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION && !name.getText().isEmpty()) {
                String id = db.generateCustomerId();
                CorporateCustomer c = new CorporateCustomer(id, name.getText(), email.getText(), phone.getText(), address.getText(), regNo.getText(), industry.getText());
                db.addCustomer(c);
                refreshCustomerTable(model);
                JOptionPane.showMessageDialog(this, "Customer added: " + id);
            }
        });
        
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) model.getValueAt(row, 0);
                db.deleteCustomer(id);
                refreshCustomerTable(model);
            }
        });
        
        return panel;
    }
    
    private void refreshCustomerTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Customer c : db.getAllCustomers()) {
            model.addRow(new Object[]{c.getCustomerId(), c.getName(), c.getCustomerType(), c.getEmail(), c.getPhone(), c.getTypeSpecificInfo()});
        }
    }
    
    private JPanel createVehiclePanel() {
        JPanel panel = new GlassPanel();
        panel.setLayout(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        JLabel title = new JLabel("Vehicle Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        toolbar.setOpaque(false);
        
        JButton addLightBtn = createStyledButton("Add Light", true);
        JButton addContainerBtn = createStyledButton("Add Container", true);
        JButton addOpenBtn = createStyledButton("Add Open", true);
        JButton addRefrigBtn = createStyledButton("Add Refrigerated", true);
        JButton assignBtn = createStyledButton("Assign Driver", false);
        JButton deleteBtn = createStyledButton("Delete", false);
        
        toolbar.add(addLightBtn);
        toolbar.add(addContainerBtn);
        toolbar.add(addOpenBtn);
        toolbar.add(addRefrigBtn);
        toolbar.add(assignBtn);
        toolbar.add(deleteBtn);
        
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.WEST);
        header.add(toolbar, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Model", "Plate", "Type", "Max Load", "Driver", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = createStyledTable(model);
        
        refreshVehicleTable(model);
        
        JScrollPane scroll = new JScrollPane(table);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createLineBorder(GLASS_BORDER));
        panel.add(scroll, BorderLayout.CENTER);
        
        addLightBtn.addActionListener(e -> {
            JTextField modelF = new JTextField();
            JTextField plate = new JTextField();
            JSpinner maxLoad = new JSpinner(new SpinnerNumberModel(1000, 0, 10000, 100));
            JSpinner weight = new JSpinner(new SpinnerNumberModel(500, 0, 5000, 50));
            JSpinner length = new JSpinner(new SpinnerNumberModel(3.0, 0, 10, 0.5));
            JSpinner width = new JSpinner(new SpinnerNumberModel(2.0, 0, 5, 0.5));
            JSpinner height = new JSpinner(new SpinnerNumberModel(2.0, 0, 5, 0.5));
            
            Object[] fields = {"Model:", modelF, "Plate:", plate, "Max Load (kg):", maxLoad, "Max Weight:", weight, "Length (m):", length, "Width (m):", width, "Height (m):", height};
            if (JOptionPane.showConfirmDialog(this, fields, "Add Light Vehicle", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                String id = db.generateVehicleId();
                LightVehicle v = new LightVehicle(id, modelF.getText(), plate.getText(), (int)maxLoad.getValue(), (int)weight.getValue(), (double)length.getValue(), (double)width.getValue(), (double)height.getValue());
                db.addVehicle(v);
                refreshVehicleTable(model);
            }
        });
        
        addContainerBtn.addActionListener(e -> {
            JTextField modelF = new JTextField();
            JTextField plate = new JTextField();
            JSpinner maxLoad = new JSpinner(new SpinnerNumberModel(20000, 0, 50000, 1000));
            JComboBox<String> size = new JComboBox<>(new String[]{"20ft", "40ft", "45ft"});
            
            Object[] fields = {"Model:", modelF, "Plate:", plate, "Max Load (kg):", maxLoad, "Container Size:", size};
            if (JOptionPane.showConfirmDialog(this, fields, "Add Container Truck", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                String id = db.generateVehicleId();
                ContainerTruck v = new ContainerTruck(id, modelF.getText(), plate.getText(), (int)maxLoad.getValue(), 4, 12, (String)size.getSelectedItem(), true);
                db.addVehicle(v);
                refreshVehicleTable(model);
            }
        });
        
        addOpenBtn.addActionListener(e -> {
            JTextField modelF = new JTextField();
            JTextField plate = new JTextField();
            JSpinner maxLoad = new JSpinner(new SpinnerNumberModel(15000, 0, 50000, 1000));
            
            Object[] fields = {"Model:", modelF, "Plate:", plate, "Max Load (kg):", maxLoad};
            if (JOptionPane.showConfirmDialog(this, fields, "Add Open Truck", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                String id = db.generateVehicleId();
                OpenTruck v = new OpenTruck(id, modelF.getText(), plate.getText(), (int)maxLoad.getValue(), 3, 10, 8, 2.5, true);
                db.addVehicle(v);
                refreshVehicleTable(model);
            }
        });
        
        addRefrigBtn.addActionListener(e -> {
            JTextField modelF = new JTextField();
            JTextField plate = new JTextField();
            JSpinner maxLoad = new JSpinner(new SpinnerNumberModel(15000, 0, 30000, 1000));
            JSpinner minTemp = new JSpinner(new SpinnerNumberModel(-20, -40, 10, 1));
            JSpinner maxTemp = new JSpinner(new SpinnerNumberModel(5, -20, 25, 1));
            
            Object[] fields = {"Model:", modelF, "Plate:", plate, "Max Load (kg):", maxLoad, "Min Temp (°C):", minTemp, "Max Temp (°C):", maxTemp};
            if (JOptionPane.showConfirmDialog(this, fields, "Add Refrigerated Truck", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                String id = db.generateVehicleId();
                RefrigeratedTruck v = new RefrigeratedTruck(id, modelF.getText(), plate.getText(), (int)maxLoad.getValue(), 3, 12, (int)minTemp.getValue(), (int)maxTemp.getValue(), 50);
                db.addVehicle(v);
                refreshVehicleTable(model);
            }
        });
        
        assignBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a vehicle"); return; }
            String vId = (String) model.getValueAt(row, 0);
            List<Driver> avail = db.getAvailableDrivers();
            if (avail.isEmpty()) { JOptionPane.showMessageDialog(this, "No available drivers"); return; }
            Driver[] arr = avail.toArray(new Driver[0]);
            Driver sel = (Driver) JOptionPane.showInputDialog(this, "Select Driver:", "Assign Driver", JOptionPane.PLAIN_MESSAGE, null, arr, arr[0]);
            if (sel != null) {
                db.assignDriverToVehicle(sel.getDriverId(), vId);
                refreshVehicleTable(model);
            }
        });
        
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                db.deleteVehicle((String) model.getValueAt(row, 0));
                refreshVehicleTable(model);
            }
        });
        
        return panel;
    }
    
    private void refreshVehicleTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Vehicle v : db.getAllVehicles()) {
            Driver d = v.getAssignedDriverId() != null ? db.getDriver(v.getAssignedDriverId()) : null;
            model.addRow(new Object[]{v.getVehicleId(), v.getModel(), v.getLicensePlate(), v.getVehicleType(), v.getMaximumLoad() + " kg", d != null ? d.getName() : "Unassigned", v.isAvailable() ? "Available" : "In Use"});
        }
    }
    
    private JPanel createDriverPanel() {
        JPanel panel = new GlassPanel();
        panel.setLayout(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        JLabel title = new JLabel("Driver Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        toolbar.setOpaque(false);
        
        JButton addBtn = createStyledButton("Add Driver", true);
        JButton unassignBtn = createStyledButton("Unassign Vehicle", false);
        JButton deleteBtn = createStyledButton("Delete", false);
        
        toolbar.add(addBtn);
        toolbar.add(unassignBtn);
        toolbar.add(deleteBtn);
        
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.WEST);
        header.add(toolbar, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Name", "License", "Phone", "Email", "Vehicle", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = createStyledTable(model);
        
        refreshDriverTable(model);
        
        JScrollPane scroll = new JScrollPane(table);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createLineBorder(GLASS_BORDER));
        panel.add(scroll, BorderLayout.CENTER);
        
        addBtn.addActionListener(e -> {
            JTextField name = new JTextField();
            JTextField license = new JTextField();
            JTextField phone = new JTextField();
            JTextField email = new JTextField();
            
            Object[] fields = {"Name:", name, "License No:", license, "Phone:", phone, "Email:", email};
            if (JOptionPane.showConfirmDialog(this, fields, "Add Driver", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                String id = db.generateDriverId();
                Driver d = new Driver(id, name.getText(), license.getText(), phone.getText(), email.getText());
                db.addDriver(d);
                refreshDriverTable(model);
                JOptionPane.showMessageDialog(this, "Driver added: " + id);
            }
        });
        
        unassignBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                db.unassignDriverFromVehicle((String) model.getValueAt(row, 0));
                refreshDriverTable(model);
            }
        });
        
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                db.deleteDriver((String) model.getValueAt(row, 0));
                refreshDriverTable(model);
            }
        });
        
        return panel;
    }
    
    private void refreshDriverTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Driver d : db.getAllDrivers()) {
            Vehicle v = d.getAssignedVehicleId() != null ? db.getVehicle(d.getAssignedVehicleId()) : null;
            model.addRow(new Object[]{d.getDriverId(), d.getName(), d.getLicenseNumber(), d.getPhone(), d.getEmail(), v != null ? v.getLicensePlate() : "Unassigned", d.isAvailable() ? "Available" : "Assigned"});
        }
    }
    
    private JPanel createShipmentPanel() {
        JPanel panel = new GlassPanel();
        panel.setLayout(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        JLabel title = new JLabel("Shipment Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        toolbar.setOpaque(false);
        
        JButton addBtn = createStyledButton("New Shipment", true);
        JButton processBtn = createStyledButton("Process & Assign", true);
        JButton updateBtn = createStyledButton("Update Status", false);
        JButton deleteBtn = createStyledButton("Delete", false);
        
        toolbar.add(addBtn);
        toolbar.add(processBtn);
        toolbar.add(updateBtn);
        toolbar.add(deleteBtn);
        
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.WEST);
        header.add(toolbar, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Description", "Qty", "Pickup", "Delivery", "Customer", "Vehicle", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = createStyledTable(model);
        
        refreshShipmentTable(model);
        
        JScrollPane scroll = new JScrollPane(table);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createLineBorder(GLASS_BORDER));
        panel.add(scroll, BorderLayout.CENTER);
        
        addBtn.addActionListener(e -> {
            List<Customer> customers = db.getAllCustomers();
            if (customers.isEmpty()) { JOptionPane.showMessageDialog(this, "Add customers first"); return; }
            
            JComboBox<Customer> custBox = new JComboBox<>(customers.toArray(new Customer[0]));
            JTextField desc = new JTextField();
            JSpinner qty = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));
            JTextField pickup = new JTextField();
            JTextField delivery = new JTextField();
            
            Object[] fields = {"Customer:", custBox, "Description:", desc, "Quantity:", qty, "Pickup Location:", pickup, "Delivery Location:", delivery};
            if (JOptionPane.showConfirmDialog(this, fields, "New Shipment", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                Customer c = (Customer) custBox.getSelectedItem();
                String id = db.generateShipmentId();
                Shipment s = new Shipment(id, desc.getText(), (int)qty.getValue(), pickup.getText(), delivery.getText(), c.getCustomerId());
                db.addShipment(s);
                refreshShipmentTable(model);
                JOptionPane.showMessageDialog(this, "Shipment created: " + id);
            }
        });
        
        processBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a shipment"); return; }
            String sId = (String) model.getValueAt(row, 0);
            Shipment s = db.getShipment(sId);
            if (s.getStatus() != Shipment.Status.PENDING) { JOptionPane.showMessageDialog(this, "Only pending shipments can be processed"); return; }
            
            List<Vehicle> avail = db.getAvailableVehicles();
            if (avail.isEmpty()) { JOptionPane.showMessageDialog(this, "No vehicles available (ensure drivers are assigned)"); return; }
            
            Vehicle[] arr = avail.toArray(new Vehicle[0]);
            Vehicle sel = (Vehicle) JOptionPane.showInputDialog(this, "Assign Vehicle:", "Process Shipment", JOptionPane.PLAIN_MESSAGE, null, arr, arr[0]);
            if (sel != null) {
                db.processShipment(sId, sel.getVehicleId());
                refreshShipmentTable(model);
                JOptionPane.showMessageDialog(this, "Shipment processed and assigned to " + sel.getLicensePlate());
            }
        });
        
        updateBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a shipment"); return; }
            String sId = (String) model.getValueAt(row, 0);
            Shipment s = db.getShipment(sId);
            
            if (s.getStatus() == Shipment.Status.PENDING) {
                JOptionPane.showMessageDialog(this, "Use 'Process & Assign' for pending shipments");
            } else if (s.getStatus() == Shipment.Status.PROCESSED) {
                if (JOptionPane.showConfirmDialog(this, "Mark as In Transit?", "Update", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    db.updateShipmentStatus(sId, Shipment.Status.IN_TRANSIT);
                    refreshShipmentTable(model);
                }
            } else if (s.getStatus() == Shipment.Status.IN_TRANSIT) {
                if (JOptionPane.showConfirmDialog(this, "Mark as Delivered?", "Update", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    db.updateShipmentStatus(sId, Shipment.Status.DELIVERED);
                    refreshShipmentTable(model);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Shipment already delivered");
            }
        });
        
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                db.deleteShipment((String) model.getValueAt(row, 0));
                refreshShipmentTable(model);
            }
        });
        
        return panel;
    }
    
    private void refreshShipmentTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Shipment s : db.getAllShipments()) {
            Customer c = db.getCustomer(s.getCustomerId());
            Vehicle v = s.getVehicleId() != null ? db.getVehicle(s.getVehicleId()) : null;
            model.addRow(new Object[]{s.getShipmentId(), s.getDescription(), s.getQuantity(), s.getPickupLocation(), s.getDeliveryLocation(), c != null ? c.getName() : "N/A", v != null ? v.getLicensePlate() : "Not Assigned", s.getStatus().getDisplayName()});
        }
    }
    
    private JPanel createDispatchPanel() {
        JPanel panel = new GlassPanel();
        panel.setLayout(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        JLabel title = new JLabel("Dispatch Center");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        
        JLabel subtitle = new JLabel("Process pending shipments and assign vehicles");
        subtitle.setForeground(ACCENT_PURPLE);
        
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.add(title);
        header.add(subtitle);
        panel.add(header, BorderLayout.NORTH);
        
        JPanel tables = new JPanel(new GridLayout(1, 2, 15, 0));
        tables.setOpaque(false);
        
        String[] pendingCols = {"ID", "Description", "Customer", "Route"};
        DefaultTableModel pendingModel = new DefaultTableModel(pendingCols, 0);
        JTable pendingTable = createStyledTable(pendingModel);
        
        String[] vehicleCols = {"ID", "Model", "Plate", "Driver"};
        DefaultTableModel vehicleModel = new DefaultTableModel(vehicleCols, 0);
        JTable vehicleTable = createStyledTable(vehicleModel);
        
        Runnable refresh = () -> {
            pendingModel.setRowCount(0);
            for (Shipment s : db.getPendingShipments()) {
                Customer c = db.getCustomer(s.getCustomerId());
                pendingModel.addRow(new Object[]{s.getShipmentId(), s.getDescription(), c != null ? c.getName() : "N/A", s.getPickupLocation() + " → " + s.getDeliveryLocation()});
            }
            vehicleModel.setRowCount(0);
            for (Vehicle v : db.getAvailableVehicles()) {
                Driver d = db.getDriver(v.getAssignedDriverId());
                vehicleModel.addRow(new Object[]{v.getVehicleId(), v.getModel(), v.getLicensePlate(), d != null ? d.getName() : "N/A"});
            }
        };
        refresh.run();
        
        JPanel pendingPanel = new GlassPanel();
        pendingPanel.setLayout(new BorderLayout(10, 10));
        pendingPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel pendingTitle = new JLabel("Pending Shipments");
        pendingTitle.setForeground(ACCENT_PURPLE);
        pendingTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        pendingPanel.add(pendingTitle, BorderLayout.NORTH);
        JScrollPane pendingScroll = new JScrollPane(pendingTable);
        pendingScroll.setOpaque(false);
        pendingScroll.getViewport().setOpaque(false);
        pendingPanel.add(pendingScroll, BorderLayout.CENTER);
        
        JPanel vehiclePanel = new GlassPanel();
        vehiclePanel.setLayout(new BorderLayout(10, 10));
        vehiclePanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel vehicleTitle = new JLabel("Available Vehicles");
        vehicleTitle.setForeground(ACCENT_PURPLE);
        vehicleTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        vehiclePanel.add(vehicleTitle, BorderLayout.NORTH);
        JScrollPane vehicleScroll = new JScrollPane(vehicleTable);
        vehicleScroll.setOpaque(false);
        vehicleScroll.getViewport().setOpaque(false);
        vehiclePanel.add(vehicleScroll, BorderLayout.CENTER);
        
        tables.add(pendingPanel);
        tables.add(vehiclePanel);
        panel.add(tables, BorderLayout.CENTER);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setOpaque(false);
        JButton dispatchBtn = createStyledButton("Dispatch Selected", true);
        JButton refreshBtn = createStyledButton("Refresh", false);
        btnPanel.add(dispatchBtn);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);
        
        dispatchBtn.addActionListener(e -> {
            int pRow = pendingTable.getSelectedRow();
            int vRow = vehicleTable.getSelectedRow();
            if (pRow < 0 || vRow < 0) { JOptionPane.showMessageDialog(this, "Select a shipment AND a vehicle"); return; }
            
            String sId = (String) pendingModel.getValueAt(pRow, 0);
            String vId = (String) vehicleModel.getValueAt(vRow, 0);
            
            db.processShipment(sId, vId);
            refresh.run();
            JOptionPane.showMessageDialog(this, "Shipment dispatched successfully!");
        });
        
        refreshBtn.addActionListener(e -> refresh.run());
        
        return panel;
    }
    
    private JButton createStyledButton(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setOpaque(true);
        
        if (primary) {
            btn.setBackground(PRIMARY_PURPLE);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(new Color(220, 215, 240));
            btn.setForeground(new Color(80, 50, 150));
        }
        
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(primary ? LIGHT_PURPLE : new Color(200, 190, 230));
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(primary ? PRIMARY_PURPLE : new Color(220, 215, 240));
            }
        });
        
        return btn;
    }
    
    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setBackground(new Color(240, 238, 250));
        table.setForeground(Color.BLACK);
        table.setGridColor(new Color(200, 190, 220));
        table.setSelectionBackground(PRIMARY_PURPLE);
        table.setSelectionForeground(Color.WHITE);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setBackground(PRIMARY_PURPLE);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setShowGrid(true);
        return table;
    }
    
    class GradientPanel extends JPanel {
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            GradientPaint gp = new GradientPaint(0, 0, DARKER_BG, getWidth(), getHeight(), new Color(26, 10, 46));
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }
    
    class GlassPanel extends JPanel {
        GlassPanel() { setOpaque(false); }
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(GLASS_BG);
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            g2d.setColor(GLASS_BORDER);
            g2d.setStroke(new BasicStroke(1));
            g2d.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
            g2d.dispose();
        }
    }
}

abstract class Customer implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String customerId, name, email, phone, address;
    protected List<String> shipmentIds = new ArrayList<>();
    
    Customer(String customerId, String name, String email, String phone, String address) {
        this.customerId = customerId; this.name = name; this.email = email; this.phone = phone; this.address = address;
    }
    
    public String getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public List<String> getShipmentIds() { return shipmentIds; }
    public void addShipment(String id) { if (!shipmentIds.contains(id)) shipmentIds.add(id); }
    public void removeShipment(String id) { shipmentIds.remove(id); }
    public abstract String getCustomerType();
    public abstract String getTypeSpecificInfo();
    public String toString() { return name + " (" + customerId + ")"; }
}

class IndividualCustomer extends Customer {
    private static final long serialVersionUID = 1L;
    private String nationalId;
    
    IndividualCustomer(String id, String name, String email, String phone, String address, String nationalId) {
        super(id, name, email, phone, address); this.nationalId = nationalId;
    }
    
    public String getNationalId() { return nationalId; }
    public String getCustomerType() { return "Individual"; }
    public String getTypeSpecificInfo() { return "ID: " + nationalId; }
}

class CorporateCustomer extends Customer {
    private static final long serialVersionUID = 1L;
    private String registrationNumber, industry;
    private List<ContactPerson> contactPersonnel = new ArrayList<>();
    
    CorporateCustomer(String id, String name, String email, String phone, String address, String regNo, String industry) {
        super(id, name, email, phone, address); this.registrationNumber = regNo; this.industry = industry;
    }
    
    public String getRegistrationNumber() { return registrationNumber; }
    public String getIndustry() { return industry; }
    public List<ContactPerson> getContactPersonnel() { return contactPersonnel; }
    public void addContactPerson(ContactPerson p) { contactPersonnel.add(p); }
    public String getCustomerType() { return "Corporate"; }
    public String getTypeSpecificInfo() { return "Reg: " + registrationNumber + ", " + industry; }
}

class ContactPerson implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name, position, email, phone;
    ContactPerson(String name, String position, String email, String phone) {
        this.name = name; this.position = position; this.email = email; this.phone = phone;
    }
    public String getName() { return name; }
    public String getPosition() { return position; }
    public String toString() { return name + " (" + position + ")"; }
}

abstract class Vehicle implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String vehicleId, model, licensePlate, assignedDriverId;
    protected double maximumLoad;
    protected List<String> assignedShipmentIds = new ArrayList<>();
    protected boolean isAvailable = true;
    
    Vehicle(String vehicleId, String model, String licensePlate, double maximumLoad) {
        this.vehicleId = vehicleId; this.model = model; this.licensePlate = licensePlate; this.maximumLoad = maximumLoad;
    }
    
    public String getVehicleId() { return vehicleId; }
    public String getModel() { return model; }
    public String getLicensePlate() { return licensePlate; }
    public double getMaximumLoad() { return maximumLoad; }
    public String getAssignedDriverId() { return assignedDriverId; }
    public void setAssignedDriverId(String id) { assignedDriverId = id; }
    public boolean hasDriver() { return assignedDriverId != null; }
    public List<String> getAssignedShipmentIds() { return assignedShipmentIds; }
    public void addShipment(String id) { if (!assignedShipmentIds.contains(id)) assignedShipmentIds.add(id); }
    public void removeShipment(String id) { assignedShipmentIds.remove(id); }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean a) { isAvailable = a; }
    public abstract String getVehicleType();
    public String toString() { return model + " (" + licensePlate + ")"; }
}

class LightVehicle extends Vehicle {
    private static final long serialVersionUID = 1L;
    private double maxWeight, maxLength, maxWidth, maxHeight;
    
    LightVehicle(String id, String model, String plate, double maxLoad, double maxWeight, double maxLength, double maxWidth, double maxHeight) {
        super(id, model, plate, maxLoad);
        this.maxWeight = maxWeight; this.maxLength = maxLength; this.maxWidth = maxWidth; this.maxHeight = maxHeight;
    }
    
    public String getVehicleType() { return "Light Vehicle"; }
}

abstract class HeavyVehicle extends Vehicle {
    private static final long serialVersionUID = 1L;
    protected int numberOfAxles;
    protected double trailerLength;
    
    HeavyVehicle(String id, String model, String plate, double maxLoad, int axles, double trailerLength) {
        super(id, model, plate, maxLoad); this.numberOfAxles = axles; this.trailerLength = trailerLength;
    }
}

class ContainerTruck extends HeavyVehicle {
    private static final long serialVersionUID = 1L;
    private String containerSize;
    private boolean hasLiftGate;
    
    ContainerTruck(String id, String model, String plate, double maxLoad, int axles, double trailerLength, String containerSize, boolean hasLiftGate) {
        super(id, model, plate, maxLoad, axles, trailerLength);
        this.containerSize = containerSize; this.hasLiftGate = hasLiftGate;
    }
    
    public String getVehicleType() { return "Container Truck (" + containerSize + ")"; }
}

class OpenTruck extends HeavyVehicle {
    private static final long serialVersionUID = 1L;
    private double bedLength, bedWidth;
    private boolean hasSideRails;
    
    OpenTruck(String id, String model, String plate, double maxLoad, int axles, double trailerLength, double bedLength, double bedWidth, boolean hasSideRails) {
        super(id, model, plate, maxLoad, axles, trailerLength);
        this.bedLength = bedLength; this.bedWidth = bedWidth; this.hasSideRails = hasSideRails;
    }
    
    public String getVehicleType() { return "Open Truck"; }
}

class RefrigeratedTruck extends HeavyVehicle {
    private static final long serialVersionUID = 1L;
    private double minTemp, maxTemp, storageVolume;
    
    RefrigeratedTruck(String id, String model, String plate, double maxLoad, int axles, double trailerLength, double minTemp, double maxTemp, double storageVolume) {
        super(id, model, plate, maxLoad, axles, trailerLength);
        this.minTemp = minTemp; this.maxTemp = maxTemp; this.storageVolume = storageVolume;
    }
    
    public String getVehicleType() { return "Refrigerated (" + minTemp + "°C to " + maxTemp + "°C)"; }
}

class Driver implements Serializable {
    private static final long serialVersionUID = 1L;
    private String driverId, name, licenseNumber, phone, email, assignedVehicleId;
    private boolean isAvailable = true;
    
    Driver(String driverId, String name, String licenseNumber, String phone, String email) {
        this.driverId = driverId; this.name = name; this.licenseNumber = licenseNumber; this.phone = phone; this.email = email;
    }
    
    public String getDriverId() { return driverId; }
    public String getName() { return name; }
    public String getLicenseNumber() { return licenseNumber; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAssignedVehicleId() { return assignedVehicleId; }
    public void setAssignedVehicleId(String id) { assignedVehicleId = id; }
    public boolean hasVehicle() { return assignedVehicleId != null; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean a) { isAvailable = a; }
    public void assignToVehicle(String id) { assignedVehicleId = id; isAvailable = false; }
    public void unassignFromVehicle() { assignedVehicleId = null; isAvailable = true; }
    public String toString() { return name + " (" + driverId + ")"; }
}

class Shipment implements Serializable {
    private static final long serialVersionUID = 1L;
    
    enum Status {
        PENDING("Pending"), PROCESSED("Processed"), IN_TRANSIT("In Transit"), DELIVERED("Delivered");
        private String displayName;
        Status(String d) { displayName = d; }
        public String getDisplayName() { return displayName; }
    }
    
    private String shipmentId, description, pickupLocation, deliveryLocation, customerId, vehicleId;
    private int quantity;
    private Status status = Status.PENDING;
    private LocalDateTime createdAt = LocalDateTime.now(), updatedAt = LocalDateTime.now();
    
    Shipment(String shipmentId, String description, int quantity, String pickupLocation, String deliveryLocation, String customerId) {
        this.shipmentId = shipmentId; this.description = description; this.quantity = quantity;
        this.pickupLocation = pickupLocation; this.deliveryLocation = deliveryLocation; this.customerId = customerId;
    }
    
    public String getShipmentId() { return shipmentId; }
    public String getDescription() { return description; }
    public int getQuantity() { return quantity; }
    public String getPickupLocation() { return pickupLocation; }
    public String getDeliveryLocation() { return deliveryLocation; }
    public Status getStatus() { return status; }
    public void setStatus(Status s) { status = s; updatedAt = LocalDateTime.now(); }
    public String getCustomerId() { return customerId; }
    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String id) { vehicleId = id; updatedAt = LocalDateTime.now(); }
    
    public void processShipment(String vehicleId) {
        if (status == Status.PENDING) { this.vehicleId = vehicleId; status = Status.PROCESSED; updatedAt = LocalDateTime.now(); }
    }
    public void markInTransit() { if (status == Status.PROCESSED) { status = Status.IN_TRANSIT; updatedAt = LocalDateTime.now(); } }
    public void markDelivered() { if (status == Status.IN_TRANSIT) { status = Status.DELIVERED; updatedAt = LocalDateTime.now(); } }
}

class Database implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String FILE = "logistics_data.dat";
    private static Database instance;
    
    private Map<String, Customer> customers = new HashMap<>();
    private Map<String, Vehicle> vehicles = new HashMap<>();
    private Map<String, Driver> drivers = new HashMap<>();
    private Map<String, Shipment> shipments = new HashMap<>();
    private int customerCounter = 1000, vehicleCounter = 1000, driverCounter = 1000, shipmentCounter = 1000;
    
    private Database() {}
    
    public static synchronized Database getInstance() {
        if (instance == null) instance = load();
        return instance;
    }
    
    public String generateCustomerId() { return "CUS" + String.format("%04d", ++customerCounter); }
    public String generateVehicleId() { return "VEH" + String.format("%04d", ++vehicleCounter); }
    public String generateDriverId() { return "DRV" + String.format("%04d", ++driverCounter); }
    public String generateShipmentId() { return "SHP" + String.format("%04d", ++shipmentCounter); }
    
    public void addCustomer(Customer c) { customers.put(c.getCustomerId(), c); save(); }
    public void deleteCustomer(String id) { customers.remove(id); save(); }
    public Customer getCustomer(String id) { return customers.get(id); }
    public List<Customer> getAllCustomers() { return new ArrayList<>(customers.values()); }
    
    public void addVehicle(Vehicle v) { vehicles.put(v.getVehicleId(), v); save(); }
    public void deleteVehicle(String id) { vehicles.remove(id); save(); }
    public Vehicle getVehicle(String id) { return vehicles.get(id); }
    public List<Vehicle> getAllVehicles() { return new ArrayList<>(vehicles.values()); }
    public List<Vehicle> getAvailableVehicles() {
        List<Vehicle> result = new ArrayList<>();
        for (Vehicle v : vehicles.values()) if (v.isAvailable() && v.hasDriver()) result.add(v);
        return result;
    }
    
    public void addDriver(Driver d) { drivers.put(d.getDriverId(), d); save(); }
    public void deleteDriver(String id) { drivers.remove(id); save(); }
    public Driver getDriver(String id) { return drivers.get(id); }
    public List<Driver> getAllDrivers() { return new ArrayList<>(drivers.values()); }
    public List<Driver> getAvailableDrivers() {
        List<Driver> result = new ArrayList<>();
        for (Driver d : drivers.values()) if (d.isAvailable()) result.add(d);
        return result;
    }
    
    public void addShipment(Shipment s) {
        shipments.put(s.getShipmentId(), s);
        Customer c = customers.get(s.getCustomerId());
        if (c != null) c.addShipment(s.getShipmentId());
        save();
    }
    public void deleteShipment(String id) { shipments.remove(id); save(); }
    public Shipment getShipment(String id) { return shipments.get(id); }
    public List<Shipment> getAllShipments() { return new ArrayList<>(shipments.values()); }
    public List<Shipment> getPendingShipments() {
        List<Shipment> result = new ArrayList<>();
        for (Shipment s : shipments.values()) if (s.getStatus() == Shipment.Status.PENDING) result.add(s);
        return result;
    }
    
    public void processShipment(String shipmentId, String vehicleId) {
        Shipment s = shipments.get(shipmentId);
        Vehicle v = vehicles.get(vehicleId);
        if (s != null && v != null) { s.processShipment(vehicleId); v.addShipment(shipmentId); save(); }
    }
    
    public void updateShipmentStatus(String id, Shipment.Status status) {
        Shipment s = shipments.get(id);
        if (s != null) {
            if (status == Shipment.Status.IN_TRANSIT) s.markInTransit();
            else if (status == Shipment.Status.DELIVERED) { s.markDelivered(); Vehicle v = vehicles.get(s.getVehicleId()); if (v != null) v.removeShipment(id); }
            save();
        }
    }
    
    public void assignDriverToVehicle(String driverId, String vehicleId) {
        Driver d = drivers.get(driverId);
        Vehicle v = vehicles.get(vehicleId);
        if (d != null && v != null) {
            if (d.hasVehicle()) { Vehicle old = vehicles.get(d.getAssignedVehicleId()); if (old != null) old.setAssignedDriverId(null); }
            if (v.hasDriver()) { Driver old = drivers.get(v.getAssignedDriverId()); if (old != null) old.unassignFromVehicle(); }
            d.assignToVehicle(vehicleId);
            v.setAssignedDriverId(driverId);
            save();
        }
    }
    
    public void unassignDriverFromVehicle(String driverId) {
        Driver d = drivers.get(driverId);
        if (d != null && d.hasVehicle()) {
            Vehicle v = vehicles.get(d.getAssignedVehicleId());
            if (v != null) v.setAssignedDriverId(null);
            d.unassignFromVehicle();
            save();
        }
    }
    
    public Map<String, Integer> getStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("totalCustomers", customers.size());
        stats.put("totalVehicles", vehicles.size());
        stats.put("totalDrivers", drivers.size());
        stats.put("totalShipments", shipments.size());
        int pending = 0, processed = 0, inTransit = 0, delivered = 0;
        for (Shipment s : shipments.values()) {
            switch (s.getStatus()) {
                case PENDING: pending++; break;
                case PROCESSED: processed++; break;
                case IN_TRANSIT: inTransit++; break;
                case DELIVERED: delivered++; break;
            }
        }
        stats.put("pendingShipments", pending);
        stats.put("processedShipments", processed);
        stats.put("inTransitShipments", inTransit);
        stats.put("deliveredShipments", delivered);
        return stats;
    }
    
    public void save() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE))) {
            out.writeObject(this);
        } catch (IOException e) { System.err.println("Save error: " + e.getMessage()); }
    }
    
    private static Database load() {
        File f = new File(FILE);
        if (f.exists()) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
                return (Database) in.readObject();
            } catch (Exception e) { System.err.println("Load error: " + e.getMessage()); }
        }
        return new Database();
    }
}
