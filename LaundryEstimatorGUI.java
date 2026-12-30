import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

public class LaundryEstimatorGUI extends JFrame implements ActionListener {
    // Refreshing laundry color palette
    private static final Color PRIMARY_BLUE = new Color(0x4A90E2);
    private static final Color SECONDARY_TEAL = new Color(0x38B2AC);
    private static final Color BG_LIGHT_BLUE = new Color(0xF0F7FC);
    private static final Color CARD_BG = new Color(0xFFFFFF);
    private static final Color CARD_HEADER_BG = new Color(0xF4FAFE);
    private static final Color TEXT_NAVY = new Color(0x243B53);
    private static final Color TEXT_MUTED = new Color(0x486581);
    private static final Color ACCENT_CYAN = new Color(0xD9F0FA);
    private static final Color INPUT_BORDER = new Color(0xC6E2F5);
    private static final Color INFO_BG = new Color(0xE8F6FD);

    // Button colors
    private static final Color CLEAR_BG = new Color(0xF1F5F9);
    private static final Color CLEAR_HOVER = new Color(0xE2E8F0);
    private static final Color CLEAR_BORDER = new Color(0xCBD5E1);
    private static final Color EXIT_BG = new Color(0xFFF1F2);
    private static final Color EXIT_HOVER = new Color(0xFFE4E6);
    private static final Color EXIT_TEXT = new Color(0xC53030);
    private static final Color EXIT_BORDER = new Color(0xFECACA);

    private final BannerPanel bannerPanel;
    private final CustomerPanel customerPanel;
    private final PromoPanel promoPanel;
    private final PackagePanel packagePanel;
    private final WashServicePanel washServicePanel;
    private final LaundryAddOnPanel addOnPanel;
    private final LoadPanel loadPanel;
    private final TurnaroundPanel turnaroundPanel;
    private final DeliveryPanel deliveryPanel;

    private StyledButton calculateButton;
    private StyledButton clearButton;
    private StyledButton exitButton;

    // Auto-load calculation helpers (strictly managed inside Member 4's GUI)
    private JTextField loadsFieldRef;
    private JTextField weightFieldRef;
    private JLabel loadSuggestionLabel;
    private boolean isAutoUpdatingLoads = false;
    private boolean loadsManuallyEdited = false;

    public LaundryEstimatorGUI() {
        applySystemLookAndFeel();

        setTitle("Laundry Service Estimator");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmAndExit();
            }
        });

        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(BG_LIGHT_BLUE);
        setContentPane(rootPanel);

        // North: Gradient Laundry Banner
        bannerPanel = new BannerPanel();
        rootPanel.add(bannerPanel, BorderLayout.NORTH);

        // Main Workspace Area (West + Center)
        JPanel bodyPanel = new JPanel(new BorderLayout(16, 16));
        bodyPanel.setBackground(BG_LIGHT_BLUE);
        bodyPanel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // West Column: Customer Information, Promotion Code, and Pricing Info
        customerPanel = new CustomerPanel();
        promoPanel = new PromoPanel();
        styleExternalPanel(customerPanel, true);
        styleExternalPanel(promoPanel, true);

        JPanel westColumn = new JPanel();
        westColumn.setOpaque(false);
        westColumn.setLayout(new BoxLayout(westColumn, BoxLayout.Y_AXIS));

        CardPanel customerCard = new CardPanel("CUSTOMER INFORMATION", "5% Member Off", customerPanel, null);
        CardPanel promoCard = new CardPanel("PROMOTION CODE", "Optional", promoPanel, buildPromoHintsPanel());
        JPanel infoNoteCard = buildInfoNoteCard();

        customerCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        promoCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoNoteCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        westColumn.add(customerCard);
        westColumn.add(Box.createVerticalStrut(14));
        westColumn.add(promoCard);
        westColumn.add(Box.createVerticalStrut(14));
        westColumn.add(infoNoteCard);

        JPanel westWrapper = new JPanel(new BorderLayout());
        westWrapper.setOpaque(false);
        westWrapper.setPreferredSize(new Dimension(315, 0));
        westWrapper.add(westColumn, BorderLayout.NORTH);
        bodyPanel.add(westWrapper, BorderLayout.WEST);

        // Center Area: 2 Rows x 3 Columns of Service and Load Cards
        packagePanel = new PackagePanel();
        washServicePanel = new WashServicePanel();
        addOnPanel = new LaundryAddOnPanel();
        loadPanel = new LoadPanel();
        turnaroundPanel = new TurnaroundPanel();
        deliveryPanel = new DeliveryPanel();

        styleExternalPanel(packagePanel, false);
        styleExternalPanel(washServicePanel, false);
        styleExternalPanel(addOnPanel, false);
        styleExternalPanel(loadPanel, true);
        styleExternalPanel(turnaroundPanel, false);

        enhancePackagePanelPerks();
        JPanel loadFooter = buildLoadSuggestionFooter();
        setupAutoLoadCalculation();

        // Keep LoadPanel's input fields compact at the top of its card
        JPanel loadWrapper = new JPanel(new BorderLayout());
        loadWrapper.setOpaque(false);
        loadWrapper.add(loadPanel, BorderLayout.NORTH);

        CardPanel packageCard = new CardPanel("CHOOSE PACKAGE", null, packagePanel, null);
        CardPanel washCard = new CardPanel("WASH SERVICE", null, washServicePanel, null);
        CardPanel addOnCard = new CardPanel("ADD-ONS", null, addOnPanel, null);
        CardPanel loadCard = new CardPanel("LOAD DETAILS", null, loadWrapper, loadFooter);
        CardPanel turnaroundCard = new CardPanel("TURNAROUND", null, turnaroundPanel, null);
        CardPanel deliveryCard = new CardPanel("PICKUP & DELIVERY", null, deliveryPanel, null);

        JPanel centerGrid = new JPanel(new GridBagLayout());
        centerGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        // Row 1: Package, Wash Service, Add-Ons
        gbc.gridy = 0;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 0, 14, 14);
        gbc.gridx = 0;
        centerGrid.add(packageCard, gbc);
        gbc.gridx = 1;
        centerGrid.add(washCard, gbc);
        gbc.gridx = 2;
        gbc.insets = new Insets(0, 0, 14, 0);
        centerGrid.add(addOnCard, gbc);

        // Row 2: Load Details, Turnaround, Pickup & Delivery
        gbc.gridy = 1;
        gbc.weighty = 0.0;
        gbc.insets = new Insets(0, 0, 0, 14);
        gbc.gridx = 0;
        centerGrid.add(loadCard, gbc);
        gbc.gridx = 1;
        centerGrid.add(turnaroundCard, gbc);
        gbc.gridx = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        centerGrid.add(deliveryCard, gbc);

        bodyPanel.add(centerGrid, BorderLayout.CENTER);
        rootPanel.add(bodyPanel, BorderLayout.CENTER);

        // South: Clean White Action Footer
        rootPanel.add(buildButtonPanel(), BorderLayout.SOUTH);

        pack();
        Dimension packed = getSize();
        setSize(Math.max(packed.width + 24, 1180), Math.max(packed.height + 16, 600));
        setMinimumSize(new Dimension(1080, 560));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void enhancePackagePanelPerks() {
        for (Component comp : packagePanel.getComponents()) {
            if (comp instanceof JRadioButton) {
                JRadioButton rb = (JRadioButton) comp;
                String original = rb.getText();
                String perk = null;
                if (original.startsWith("Student")) {
                    perk = "10% student discount on load cost";
                } else if (original.startsWith("Weekly Bundle")) {
                    perk = "Every 4th load is free";
                } else if (original.startsWith("VIP")) {
                    perk = "Free delivery & no overweight fee";
                }
                if (perk != null) {
                    rb.setText("<html><span style='color:#243B53;'>" + original
                            + "</span><br><span style='color:#38B2AC; font-size:10px;'><b>Perk:</b> "
                            + perk + "</span></html>");
                    rb.setVerticalTextPosition(SwingConstants.TOP);
                }
            }
        }
    }

    private JPanel buildLoadSuggestionFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        loadSuggestionLabel = new JLabel("Enter weight to auto-fill loads (6 kg/load)");
        loadSuggestionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        loadSuggestionLabel.setForeground(TEXT_MUTED);
        loadSuggestionLabel.setOpaque(true);
        loadSuggestionLabel.setBackground(BG_LIGHT_BLUE);
        loadSuggestionLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_CYAN, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));

        footer.add(loadSuggestionLabel, BorderLayout.CENTER);
        return footer;
    }

    private void setupAutoLoadCalculation() {
        // Locate LoadPanel's two text fields (1st: loads, 2nd: weight) via Swing container API
        for (Component comp : loadPanel.getComponents()) {
            if (comp instanceof JTextField) {
                if (loadsFieldRef == null) {
                    loadsFieldRef = (JTextField) comp;
                } else if (weightFieldRef == null) {
                    weightFieldRef = (JTextField) comp;
                }
            }
        }

        if (loadsFieldRef != null) {
            loadsFieldRef.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    onLoadsEdited();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    onLoadsEdited();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    onLoadsEdited();
                }
            });
        }

        if (weightFieldRef != null) {
            weightFieldRef.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    updateAutoLoadsFromWeight();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    updateAutoLoadsFromWeight();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    updateAutoLoadsFromWeight();
                }
            });
        }

        // Recalculate suggested loads whenever the selected package changes
        for (Component comp : packagePanel.getComponents()) {
            if (comp instanceof JRadioButton) {
                ((JRadioButton) comp).addActionListener(e -> updateAutoLoadsFromWeight());
            }
        }
    }

    private void onLoadsEdited() {
        if (isAutoUpdatingLoads) {
            return;
        }
        String text = (loadsFieldRef == null) ? "" : loadsFieldRef.getText().trim();
        loadsManuallyEdited = !text.isEmpty();
        refreshLoadSuggestionHintOnly();
    }

    private void updateAutoLoadsFromWeight() {
        if (weightFieldRef == null || loadsFieldRef == null || loadSuggestionLabel == null) {
            return;
        }
        double kgPerLoad = packagePanel.getSelectedPackage().getKgPerLoad();
        String kgText = formatKg(kgPerLoad);
        String weightStr = weightFieldRef.getText().trim();

        if (weightStr.isEmpty()) {
            if (!loadsManuallyEdited) {
                setLoadsTextSilently("");
            }
            loadSuggestionLabel.setText("Enter weight to auto-fill loads (" + kgText + " kg/load)");
            return;
        }

        double weight;
        try {
            weight = Double.parseDouble(weightStr);
        } catch (NumberFormatException ex) {
            loadSuggestionLabel.setText("Enter a valid weight (" + kgText + " kg/load)");
            return;
        }

        if (Double.isNaN(weight) || Double.isInfinite(weight) || weight <= 0) {
            loadSuggestionLabel.setText("Weight must be > 0 kg (" + kgText + " kg/load)");
            return;
        }

        int suggestedLoads = Math.max(1, (int) Math.ceil(weight / kgPerLoad));
        if (!loadsManuallyEdited) {
            setLoadsTextSilently(String.valueOf(suggestedLoads));
            loadSuggestionLabel.setText("Auto-filled: " + suggestedLoads + " load(s) (" + kgText + " kg/load)");
        } else {
            refreshLoadSuggestionHintOnly();
        }
    }

    private void refreshLoadSuggestionHintOnly() {
        if (weightFieldRef == null || loadsFieldRef == null || loadSuggestionLabel == null) {
            return;
        }
        double kgPerLoad = packagePanel.getSelectedPackage().getKgPerLoad();
        String kgText = formatKg(kgPerLoad);
        String weightStr = weightFieldRef.getText().trim();
        if (weightStr.isEmpty()) {
            loadSuggestionLabel.setText("Enter weight to auto-fill loads (" + kgText + " kg/load)");
            return;
        }
        try {
            double weight = Double.parseDouble(weightStr);
            if (weight > 0 && !Double.isInfinite(weight)) {
                int suggestedLoads = Math.max(1, (int) Math.ceil(weight / kgPerLoad));
                String currentLoads = loadsFieldRef.getText().trim();
                if (currentLoads.equals(String.valueOf(suggestedLoads))) {
                    loadSuggestionLabel.setText("Auto-filled: " + suggestedLoads + " load(s) (" + kgText + " kg/load)");
                } else if (!currentLoads.isEmpty()) {
                    loadSuggestionLabel.setText("Custom: " + currentLoads + " load(s) | Suggested: " + suggestedLoads + " (" + kgText + " kg/load)");
                } else {
                    loadSuggestionLabel.setText("Suggested: " + suggestedLoads + " load(s) (" + kgText + " kg/load)");
                }
            }
        } catch (NumberFormatException ignored) {
            loadSuggestionLabel.setText("Enter a valid weight (" + kgText + " kg/load)");
        }
    }

    private void setLoadsTextSilently(String value) {
        isAutoUpdatingLoads = true;
        try {
            loadsFieldRef.setText(value);
        } finally {
            isAutoUpdatingLoads = false;
        }
    }

    private String formatKg(double kg) {
        if (kg == Math.floor(kg)) {
            return String.valueOf((int) kg);
        }
        return String.valueOf(kg);
    }

    private void applySystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back cleanly to default look and feel
        }
    }

    private void styleExternalPanel(JPanel panel, boolean compactTextInputs) {
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
        panel.setBackground(CARD_BG);
        panel.setOpaque(false);

        if (panel.getLayout() instanceof GridLayout) {
            GridLayout gl = (GridLayout) panel.getLayout();
            gl.setHgap(10);
            gl.setVgap(compactTextInputs ? 10 : 8);
        }

        styleComponentTree(panel, compactTextInputs);
    }

    private void styleComponentTree(Container container, boolean compactTextInputs) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof JLabel) {
                JLabel lbl = (JLabel) comp;
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setForeground(TEXT_MUTED);
            } else if (comp instanceof JRadioButton || comp instanceof JCheckBox) {
                AbstractButton btn = (AbstractButton) comp;
                btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                btn.setForeground(TEXT_NAVY);
                btn.setBackground(CARD_BG);
                btn.setOpaque(false);
                btn.setFocusPainted(false);
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            } else if (comp instanceof JTextField) {
                JTextField tf = (JTextField) comp;
                tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                tf.setForeground(TEXT_NAVY);
                tf.setBackground(Color.WHITE);
                tf.setCaretColor(PRIMARY_BLUE);
                tf.setBorder(createInputBorder(INPUT_BORDER));
                if (compactTextInputs) {
                    tf.setPreferredSize(new Dimension(130, 32));
                }
            } else if (comp instanceof Container) {
                styleComponentTree((Container) comp, compactTextInputs);
            }
        }
    }

    private Border createInputBorder(Color lineColor) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(lineColor, 1),
                BorderFactory.createEmptyBorder(5, 9, 5, 9)
        );
    }

    private JPanel buildPromoHintsPanel() {
        JPanel hints = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        hints.setOpaque(false);
        hints.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        hints.add(createAccentPill("WASH10 - 10% off"));
        hints.add(createAccentPill("FIRST5 - RM 5 off"));
        return hints;
    }

    private JLabel createAccentPill(String text) {
        JLabel pill = new JLabel(text);
        pill.setFont(new Font("Segoe UI", Font.BOLD, 11));
        pill.setForeground(TEXT_NAVY);
        pill.setOpaque(true);
        pill.setBackground(ACCENT_CYAN);
        pill.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        return pill;
    }

    private JPanel buildInfoNoteCard() {
        JPanel info = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INFO_BG);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
                g2.setColor(ACCENT_CYAN);
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
                g2.dispose();
            }
        };
        info.setOpaque(false);
        info.setBorder(BorderFactory.createEmptyBorder(11, 13, 11, 13));

        CircleBadge badge = new CircleBadge("i", PRIMARY_BLUE, Color.WHITE, 20);
        JPanel badgeWrap = new JPanel(new BorderLayout());
        badgeWrap.setOpaque(false);
        badgeWrap.add(badge, BorderLayout.NORTH);

        JLabel text = new JLabel(
                "<html><body style='width:225px; color:#334E68; font-family:Segoe UI; font-size:11px;'>"
                        + "All prices are in <b>RM</b>. <br>Member discount applies first, <br>followed by promo code, <br>then <b>6% tax</b>."
                        + "</body></html>"
        );

        info.add(badgeWrap, BorderLayout.WEST);
        info.add(text, BorderLayout.CENTER);
        return info;
    }

    private JPanel buildButtonPanel() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(CARD_BG);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ACCENT_CYAN),
                BorderFactory.createEmptyBorder(12, 22, 12, 22)
        ));

        JLabel helperLabel = new JLabel("Fill in your laundry details and click Calculate Estimate for an itemized receipt.");
        helperLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        helperLabel.setForeground(TEXT_MUTED);

        JPanel buttonGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonGroup.setOpaque(false);

        clearButton = StyledButton.neutral("Clear");
        exitButton = StyledButton.subtleRed("Exit");
        calculateButton = StyledButton.primary("Calculate Estimate");

        clearButton.addActionListener(new ClearButtonListener());
        exitButton.addActionListener(new ExitButtonListener());
        calculateButton.addActionListener(new CalcButtonListener());

        buttonGroup.add(clearButton);
        buttonGroup.add(exitButton);
        buttonGroup.add(calculateButton);

        footer.add(helperLabel, BorderLayout.WEST);
        footer.add(buttonGroup, BorderLayout.EAST);
        return footer;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == calculateButton) {
            calculateOrder();
        } else if (source == clearButton) {
            confirmAndClear();
        } else if (source == exitButton) {
            confirmAndExit();
        }
    }

    public void calculateOrder() {
        // Validate number of loads
        int loads;
        try {
            loads = loadPanel.getLoads();
        } catch (NumberFormatException ex) {
            showError("Invalid number of loads. Please enter whole numbers only.");
            return;
        }
        if (loads < 1) {
            showError("Number of loads must be at least 1.");
            return;
        }

        // Validate total weight
        double weight;
        try {
            weight = loadPanel.getWeight();
        } catch (NumberFormatException ex) {
            showError("Invalid total weight. Please enter numbers only.");
            return;
        }
        if (Double.isNaN(weight) || Double.isInfinite(weight) || weight <= 0) {
            showError("Total weight must be greater than 0 kg.");
            return;
        }

        // Validate pickup and delivery distance
        boolean hasDelivery = deliveryPanel.isDeliverySelected();
        double distance = 0.0;
        if (hasDelivery) {
            if (deliveryPanel.isDistanceEmpty()) {
                showError("Please enter the pickup and delivery distance in km.");
                return;
            }
            try {
                distance = deliveryPanel.getDistance();
            } catch (NumberFormatException ex) {
                showError("Invalid delivery distance. Please enter numbers only.");
                return;
            }
            if (Double.isNaN(distance) || Double.isInfinite(distance) || distance < 0) {
                showError("Delivery distance cannot be negative.");
                return;
            }
        }

        // Validate promo code
        String promoCode = promoPanel.getPromoCode();
        Discountable promoDiscount;
        try {
            promoDiscount = promoPanel.getPromoDiscount();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage() + "\nValid promo codes: WASH10, FIRST5 (or leave blank).");
            return;
        }

        // Gather remaining selections and create the order
        Customer customer = customerPanel.getCustomer();
        LaundryPackage selectedPackage = packagePanel.getSelectedPackage();
        String washServiceName = washServicePanel.getServiceName();
        double washServiceCost = washServicePanel.getServiceCost();
        String addOnsSummary = addOnPanel.getSelectedAddOnsSummary();
        double addOnCost = addOnPanel.getAddOnCost();
        String turnaroundType = turnaroundPanel.getTurnaroundType();
        double turnaroundCost = turnaroundPanel.getTurnaroundCost();

        LaundryOrder order = new LaundryOrder(
                customer,
                selectedPackage,
                loads,
                weight,
                washServiceName,
                washServiceCost,
                addOnsSummary,
                addOnCost,
                turnaroundType,
                turnaroundCost,
                hasDelivery,
                distance,
                promoCode,
                promoDiscount
        );

        showReceipt(order.formatReceipt(), buildPackagePerkNote(selectedPackage, loads));
    }

    private String buildPackagePerkNote(LaundryPackage selectedPackage, int loads) {
        if (selectedPackage instanceof StudentPackage) {
            return "Student Perk Applied: 10% student discount is already deducted from Loads Cost (separate from member & promo discounts).";
        }
        if (selectedPackage instanceof WeeklyBundlePackage) {
            int freeLoads = loads / 4;
            if (freeLoads > 0) {
                return "Weekly Bundle Perk Applied: " + freeLoads + " free load(s) included (every 4th load is free).";
            }
            int needed = 4 - (loads % 4);
            return "Weekly Bundle Info: Every 4th load is free (" + needed + " more load(s) to get 1 free load).";
        }
        if (selectedPackage instanceof VipPackage) {
            return "VIP Perk Applied: Free pickup & delivery and RM 0.00 overweight fee.";
        }
        return null;
    }

    public void confirmAndClear() {
        boolean confirmed = showConfirmDialog(
                "Confirm Clear",
                "Are you sure you want to clear all input information?",
                false
        );
        if (confirmed) {
            clearFields();
        }
    }

    public void clearFields() {
        isAutoUpdatingLoads = true;
        try {
            bannerPanel.reset();
            customerPanel.reset();
            promoPanel.reset();
            packagePanel.reset();
            washServicePanel.reset();
            addOnPanel.reset();
            loadPanel.reset();
            turnaroundPanel.reset();
            deliveryPanel.reset();
            loadsManuallyEdited = false;
        } finally {
            isAutoUpdatingLoads = false;
        }
        if (loadSuggestionLabel != null) {
            double kgPerLoad = packagePanel.getSelectedPackage().getKgPerLoad();
            loadSuggestionLabel.setText("Enter weight to auto-fill loads (" + formatKg(kgPerLoad) + " kg/load)");
        }
    }

    public void confirmAndExit() {
        boolean confirmed = showConfirmDialog(
                "Confirm Exit",
                "Are you sure you want to quit?",
                true
        );
        if (confirmed) {
            showGoodbyeDialog();
            exitApplication();
        }
    }

    public void exitApplication() {
        System.exit(0);
    }

    // ==================== CUSTOM STYLED DIALOGS ====================

    private void showReceipt(String receiptText, String packagePerkNote) {
        JDialog dialog = createBaseDialog("Laundry Service Estimate");
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG_LIGHT_BLUE);

        content.add(buildGradientDialogHeader("Laundry Service Estimate", "RECEIPT"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(BG_LIGHT_BLUE);
        body.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel receiptCard = new JPanel(new BorderLayout());
        receiptCard.setBackground(CARD_BG);
        receiptCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_CYAN, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JTextArea receiptArea = new JTextArea(receiptText);
        receiptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        receiptArea.setForeground(TEXT_NAVY);
        receiptArea.setBackground(CARD_BG);
        receiptArea.setEditable(false);
        receiptArea.setOpaque(true);
        receiptCard.add(receiptArea, BorderLayout.CENTER);

        JPanel centerStack = new JPanel(new BorderLayout(0, 10));
        centerStack.setOpaque(false);
        centerStack.add(receiptCard, BorderLayout.CENTER);

        if (packagePerkNote != null && !packagePerkNote.isEmpty()) {
            JPanel perkBanner = new JPanel(new BorderLayout(8, 0));
            perkBanner.setBackground(INFO_BG);
            perkBanner.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT_CYAN, 1),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            JPanel iconWrap = new JPanel(new BorderLayout());
            iconWrap.setOpaque(false);
            iconWrap.add(new CircleBadge("i", SECONDARY_TEAL, Color.WHITE, 18), BorderLayout.NORTH);

            JLabel perkLabel = new JLabel(toHtmlMessage(packagePerkNote, 285));
            perkLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            perkLabel.setForeground(TEXT_NAVY);

            perkBanner.add(iconWrap, BorderLayout.WEST);
            perkBanner.add(perkLabel, BorderLayout.CENTER);
            centerStack.add(perkBanner, BorderLayout.SOUTH);
        }

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        StyledButton okButton = StyledButton.primary("OK");
        okButton.addActionListener(e -> dialog.dispose());
        actions.add(okButton);

        body.add(centerStack, BorderLayout.CENTER);
        body.add(actions, BorderLayout.SOUTH);
        content.add(body, BorderLayout.CENTER);

        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(okButton);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showError(String message) {
        JDialog dialog = createBaseDialog("Input Error");
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(CARD_BG);

        content.add(buildSolidDialogHeader("Input Error", "!", EXIT_BG, EXIT_BORDER, EXIT_TEXT, Color.WHITE, new Color(0x9B2C2C)), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setBackground(CARD_BG);
        body.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel msgLabel = new JLabel(toHtmlMessage(message, 310));
        msgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        msgLabel.setForeground(TEXT_NAVY);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        StyledButton okButton = StyledButton.subtleRed("OK");
        okButton.addActionListener(e -> dialog.dispose());
        actions.add(okButton);

        body.add(msgLabel, BorderLayout.CENTER);
        body.add(actions, BorderLayout.SOUTH);
        content.add(body, BorderLayout.CENTER);

        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(okButton);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private boolean showConfirmDialog(String title, String message, boolean isExitStyle) {
        final boolean[] result = { false };
        JDialog dialog = createBaseDialog(title);
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(CARD_BG);

        if (isExitStyle) {
            content.add(buildSolidDialogHeader(title, "?", EXIT_BG, EXIT_BORDER, EXIT_HOVER, EXIT_TEXT, TEXT_NAVY), BorderLayout.NORTH);
        } else {
            content.add(buildSolidDialogHeader(title, "?", BG_LIGHT_BLUE, ACCENT_CYAN, ACCENT_CYAN, PRIMARY_BLUE, TEXT_NAVY), BorderLayout.NORTH);
        }

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setBackground(CARD_BG);
        body.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel msgLabel = new JLabel(toHtmlMessage(message, 310));
        msgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        msgLabel.setForeground(TEXT_NAVY);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        StyledButton noButton = StyledButton.neutral("No");
        StyledButton yesButton = isExitStyle ? StyledButton.subtleRed("Yes") : StyledButton.primary("Yes");

        noButton.addActionListener(e -> {
            result[0] = false;
            dialog.dispose();
        });
        yesButton.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });

        actions.add(noButton);
        actions.add(yesButton);

        body.add(msgLabel, BorderLayout.CENTER);
        body.add(actions, BorderLayout.SOUTH);
        content.add(body, BorderLayout.CENTER);

        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(noButton);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        return result[0];
    }

    private void showGoodbyeDialog() {
        JDialog dialog = createBaseDialog("Goodbye");
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(CARD_BG);

        content.add(buildGradientDialogHeader("Goodbye", "CHECK"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setBackground(CARD_BG);
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JLabel msgLabel = new JLabel(
                "<html><div style='text-align:center; width:290px;'>Thank you for using our Laundry Service Estimator</div></html>",
                SwingConstants.CENTER
        );
        msgLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        msgLabel.setForeground(TEXT_NAVY);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        actions.setOpaque(false);
        StyledButton okButton = StyledButton.primary("OK");
        okButton.addActionListener(e -> dialog.dispose());
        actions.add(okButton);

        body.add(msgLabel, BorderLayout.CENTER);
        body.add(actions, BorderLayout.SOUTH);
        content.add(body, BorderLayout.CENTER);

        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(okButton);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private JDialog createBaseDialog(String title) {
        JDialog dialog = new JDialog(this, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);
        return dialog;
    }

    private JPanel buildGradientDialogHeader(String title, String badgeGlyph) {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, PRIMARY_BLUE, getWidth(), getHeight(), SECONDARY_TEAL));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        header.add(new CircleBadge(badgeGlyph, new Color(255, 255, 255, 55), Color.WHITE, 26));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);
        header.add(titleLabel);

        return header;
    }

    private JPanel buildSolidDialogHeader(
            String title,
            String badgeGlyph,
            Color bg,
            Color bottomLine,
            Color badgeBg,
            Color badgeFg,
            Color titleFg
    ) {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        header.setBackground(bg);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, bottomLine),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        header.add(new CircleBadge(badgeGlyph, badgeBg, badgeFg, 26));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(titleFg);
        header.add(titleLabel);

        return header;
    }

    private String toHtmlMessage(String text, int widthPx) {
        String escaped = text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\n", "<br>");
        return "<html><body style='width:" + widthPx + "px;'>" + escaped + "</body></html>";
    }

    // ==================== BUTTON LISTENERS ====================

    private class CalcButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            calculateOrder();
        }
    }

    private class ClearButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            confirmAndClear();
        }
    }

    private class ExitButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            confirmAndExit();
        }
    }

    // ==================== CUSTOM UI HELPER COMPONENTS ====================

    private static class CardPanel extends JPanel {
        CardPanel(String title, String badgeText, JComponent bodyComponent, JComponent footerComponent) {
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(1, 1, 2, 1));

            // Card Header
            JPanel header = new JPanel(new BorderLayout(8, 0)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(CARD_HEADER_BG);
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight() + 10, 14, 14));
                    g2.setColor(ACCENT_CYAN);
                    g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                    g2.dispose();
                }
            };
            header.setOpaque(false);
            header.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));

            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
            titleLabel.setForeground(TEXT_NAVY);
            header.add(titleLabel, BorderLayout.WEST);

            if (badgeText != null && !badgeText.isEmpty()) {
                JLabel badge = new JLabel(badgeText);
                badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
                if ("Optional".equalsIgnoreCase(badgeText)) {
                    badge.setForeground(SECONDARY_TEAL);
                    badge.setOpaque(false);
                } else {
                    badge.setForeground(TEXT_NAVY);
                    badge.setOpaque(true);
                    badge.setBackground(ACCENT_CYAN);
                    badge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
                }
                header.add(badge, BorderLayout.EAST);
            }

            add(header, BorderLayout.NORTH);
            add(bodyComponent, BorderLayout.CENTER);
            if (footerComponent != null) {
                add(footerComponent, BorderLayout.SOUTH);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Subtle drop shadow
            g2.setColor(new Color(36, 59, 83, 14));
            g2.fill(new RoundRectangle2D.Double(1, 2, w - 2, h - 2, 16, 16));

            // White card body
            g2.setColor(CARD_BG);
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 2, 16, 16));

            // Soft cyan outline
            g2.setColor(ACCENT_CYAN);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 3, 16, 16));

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class CircleBadge extends JComponent {
        private final String glyph;
        private final Color bgColor;
        private final Color fgColor;
        private final int diameter;

        CircleBadge(String glyph, Color bgColor, Color fgColor, int diameter) {
            this.glyph = glyph;
            this.bgColor = bgColor;
            this.fgColor = fgColor;
            this.diameter = diameter;
            setPreferredSize(new Dimension(diameter, diameter));
            setMinimumSize(new Dimension(diameter, diameter));
            setMaximumSize(new Dimension(diameter, diameter));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setColor(bgColor);
            g2.fill(new Ellipse2D.Double(0, 0, diameter, diameter));

            g2.setColor(fgColor);
            if ("CHECK".equals(glyph)) {
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = diameter / 2;
                int cy = diameter / 2;
                g2.drawLine(cx - 5, cy, cx - 1, cy + 4);
                g2.drawLine(cx - 1, cy + 4, cx + 6, cy - 4);
            } else if ("RECEIPT".equals(glyph)) {
                g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int x = (diameter - 12) / 2;
                int y = (diameter - 14) / 2;
                g2.drawRoundRect(x, y, 12, 14, 2, 2);
                g2.drawLine(x + 3, y + 4, x + 9, y + 4);
                g2.drawLine(x + 3, y + 7, x + 9, y + 7);
                g2.drawLine(x + 3, y + 10, x + 7, y + 10);
            } else {
                g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(11, diameter / 2)));
                FontMetrics fm = g2.getFontMetrics();
                int tx = (diameter - fm.stringWidth(glyph)) / 2;
                int ty = ((diameter - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(glyph, tx, ty);
            }

            g2.dispose();
        }
    }

    private static class StyledButton extends JButton {
        private final boolean gradient;
        private final Color bgNormal;
        private final Color bgHover;
        private final Color borderColor;
        private boolean hovered = false;

        private StyledButton(String text, boolean gradient, Color bgNormal, Color bgHover, Color borderColor, Color fgColor) {
            super(text);
            this.gradient = gradient;
            this.bgNormal = bgNormal;
            this.bgHover = bgHover;
            this.borderColor = borderColor;

            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(fgColor);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        static StyledButton primary(String text) {
            return new StyledButton(text, true, PRIMARY_BLUE, SECONDARY_TEAL, null, Color.WHITE);
        }

        static StyledButton neutral(String text) {
            return new StyledButton(text, false, CLEAR_BG, CLEAR_HOVER, CLEAR_BORDER, TEXT_NAVY);
        }

        static StyledButton subtleRed(String text) {
            return new StyledButton(text, false, EXIT_BG, EXIT_HOVER, EXIT_BORDER, EXIT_TEXT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Shape shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, 12, 12);

            if (gradient) {
                Color start = hovered ? new Color(0x3D82D4) : PRIMARY_BLUE;
                Color end = hovered ? new Color(0x319F99) : SECONDARY_TEAL;
                g2.setPaint(new GradientPaint(0, 0, start, w, h, end));
                g2.fill(shape);
            } else {
                g2.setColor(hovered ? bgHover : bgNormal);
                g2.fill(shape);
                if (borderColor != null) {
                    g2.setColor(borderColor);
                    g2.setStroke(new BasicStroke(1.2f));
                    g2.draw(shape);
                }
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
