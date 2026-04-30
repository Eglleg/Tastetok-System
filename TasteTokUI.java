// This is the FACE of our TasteTok app!
// This file makes all the buttons, windows, and pretty pictures you see on the screen.
// It's like the artist who paints and draws everything you can click and look at.
// Think of it as the playground where you play with all the food stall toys!

// ==================== IMPORTS ====================
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

// ==================== BUSINESS LOGIC MODULE ====================
// Stall data, the shared database, and helper utilities are now defined in TasteTokLogic.java.

// ==================== CUSTOM AESTHETIC UI COMPONENTS ====================
// These are like making special LEGO bricks for our app
// We create our own buttons and labels that look extra pretty and fun!
// PillToggleButton: This is like a magical button that can be on or off
// It changes colors when you hover over it, like a light that glows when you wave your hand near it
class PillToggleButton extends JToggleButton {
    private Color accent; // The main color of this button
    private Color hoverBg; // The color when you hover over it (but we don't use it yet)
    private boolean isHovered = false; // True when mouse is over the button

    // This builds our special button with the text and color we want
    public PillToggleButton(String text, String hexAccent) {
        super(text);
        this.accent = Color.decode(hexAccent); // Turn color code like "#ff0000" into actual color
        this.hoverBg = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30); // Make it see-through
        
        // Make the button look special - no ugly borders or backgrounds
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setFont(new Font("SansSerif", Font.BOLD, 15)); // Big, bold letters
        setForeground(accent); // Text color matches the accent color
        setCursor(new Cursor(Cursor.HAND_CURSOR)); // Hand cursor when hovering
        setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16)); // Space around the text
        
        // Listen for mouse hovering - like noticing when someone waves near you
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { isHovered = true; updateTextColor(); }
            @Override
            public void mouseExited(MouseEvent e) { isHovered = false; updateTextColor(); }
        });
        
        // Listen for when the button gets clicked on/off
        addItemListener(e -> updateTextColor());
    }

    // This method changes the text color based on if we're selected or hovered
    private void updateTextColor() {
        if (isSelected()) setForeground(Color.WHITE); // White text when selected
        else setForeground(accent); // Accent color when not selected
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int radius = getHeight(); 
        
        if (isSelected()) g2.setColor(accent);
        else if (isHovered) g2.setColor(hoverBg);
        else g2.setColor(Color.decode("#fdfcf9"));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        
        if (isSelected()) {
            g2.setColor(accent);
            g2.setStroke(new BasicStroke(2));
        } else if (isHovered) {
            g2.setColor(accent);
            g2.setStroke(new BasicStroke(2));
        } else {
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 100)); 
            g2.setStroke(new BasicStroke(1));
        }
        g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, radius, radius);
        
        super.paintComponent(g);
        g2.dispose();
    }
}

// CategoryBadge: This is like a colorful sticker you put on things
// It shows categories like "Sweet" or "Spicy" with pretty rounded corners
class CategoryBadge extends JLabel {
    private Color bg; // The background color of our sticker
    
    // Make a new category sticker with text and color
    public CategoryBadge(String text, String hexColor) {
        super(text);
        Color base = Color.decode(hexColor); // Get the main color
        this.bg = new Color(base.getRed(), base.getGreen(), base.getBlue(), 40); // Make it see-through
        // Make the text color a bit darker so it's easy to read
        float[] hsb = Color.RGBtoHSB(base.getRed(), base.getGreen(), base.getBlue(), null);
        setForeground(Color.getHSBColor(hsb[0], hsb[1], Math.max(0.2f, hsb[2] - 0.2f)));
        setFont(new Font("SansSerif", Font.BOLD, 14)); // Bold text
        setBorder(BorderFactory.createEmptyBorder(6, 15, 6, 15)); // Space around text
        setOpaque(false); // Let the background show through
    }
    
    // This draws our rounded rectangle background
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // Smooth edges
        g2.setColor(bg); // Use our background color
        int radius = getHeight(); // Make corners as round as the height
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius); // Draw rounded rectangle
        super.paintComponent(g); // Draw the text on top
        g2.dispose(); // Clean up
    }
}

// RoundedImageLabel: This is like a fancy picture frame with rounded corners
// It shows images and makes sure they fit perfectly without getting squished
class RoundedImageLabel extends JLabel {
    private Image image; // The picture we want to show
    private int radius; // How round the corners should be

    // Create a new picture frame with an image and corner roundness
    public RoundedImageLabel(Image image, int radius) {
        this.image = image;
        this.radius = radius;
        setOpaque(false); // Let the background show through
    }

    // This draws the image with rounded corners and perfect sizing
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // Smooth edges

        if (image != null) {
            // Get the real size of our image
            int imgWidth = image.getWidth(this);
            int imgHeight = image.getHeight(this);
            if (imgWidth > 0 && imgHeight > 0) {
                // Figure out if the image is wider or taller than our frame
                double imgAspect = (double) imgWidth / imgHeight; // Width divided by height
                double containerAspect = (double) getWidth() / getHeight();
                
                int drawWidth, drawHeight, drawX, drawY; // Where and how big to draw
                
                if (imgAspect > containerAspect) {
                    // Image is wider - fit to width, center vertically
                    drawWidth = getWidth();
                    drawHeight = (int) (getWidth() / imgAspect);
                    drawX = 0;
                    drawY = (getHeight() - drawHeight) / 2;
                } else {
                    // Image is taller - fit to height, center horizontally
                    drawHeight = getHeight();
                    drawWidth = (int) (getHeight() * imgAspect);
                    drawX = (getWidth() - drawWidth) / 2;
                    drawY = 0;
                }
                
                // Only draw inside the rounded rectangle shape
                g2.setClip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));
                g2.drawImage(image, drawX, drawY, drawWidth, drawHeight, this);
                g2.setClip(null); // Remove the clipping
            } else {
                // If we can't get the image size, just draw a rounded rectangle
                g2.setClip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));
                g2.drawImage(image, 0, 0, getWidth(), getHeight(), this);
                g2.setClip(null);
            }
            
            g2.setColor(Color.decode("#e0dcd3"));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, radius, radius);
        } else {
            g2.setColor(Color.decode("#eeeeee"));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.setColor(Color.decode("#c0c0c0"));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, radius, radius);
            
            g2.setColor(Color.decode("#888888"));
            g2.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
            String text = "🍽️ No Image";
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(text)) / 2;
            int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
            g2.drawString(text, x, y);
        }
        g2.dispose();
    }
}

// ==================== MAIN APPLICATION CLASS ====================
// TasteTokUI: This is the main window of our app - like the big playground!
// It shows all the food stalls, lets you search and filter, and displays details.
// Think of it as the magical window where all the food stall fun happens!
public class TasteTokUI extends JFrame {
    // ==================== DATA & STATE ====================
    // These are like our toy boxes that hold all the information we need
    // We get them from TasteTokLogic so everyone can share the same toys
    private static List<Stall> db = TasteTokLogic.db; // All the food stalls
    private static List<Stall> recentlyViewed = TasteTokLogic.recentlyViewed; // Stalls you looked at
    private static LinkedList<String> recentSearchQueries = TasteTokLogic.recentSearchQueries; // Words you searched
    
    // --- SEARCH SYSTEM VARIABLES ---
    // These help with the search box - like a magic magnifying glass
    private JTextField searchField; // The box where you type what you want to find
    private JLabel searchErrorLabel; // Shows error messages if search goes wrong
    private JPanel searchBoxWrapper; // The container around the search box
    private JLabel clearSearchIcon; // The X button to clear your search
    private JPopupMenu searchDropdown; // The dropdown that shows recent searches
    private boolean hasSearchError = false; // True if there's a search problem
    
    // ==================== UI COMPONENTS ====================
    // These are all the visual parts of our app - like the pieces of our playground
    private JPanel gridWrapper; // Wraps around the stall grid
    private JPanel stallsPanel; // Shows all the stall cards in a grid
    
    // Filter buttons - like switches to show only certain types of food
    private PillToggleButton showFavoritesCheck; // Button to show only favorites
    private PillToggleButton savoryCheck, sweetCheck, spicyCheck, drinksCheck, riceMealsCheck; // Food type filters
    private PillToggleButton budgetCheck, midCheck, premiumCheck; // Price range filters
    private JLabel matchStatusLabel; // Shows how many stalls match your filters
    
    // Right side panels - like the side areas of our playground
    private JPanel rightContainer; // The big container on the right
    private JPanel recentlyViewedPanel; // Shows stalls you looked at recently
    private JPanel favoritesPanel; // Shows your favorite stalls
    
    // Center area - like the main playing field
    private JPanel centerCardPanel; // Can switch between different views
    private CardLayout centerCardLayout; // Controls which view is showing
    
    // Layout helpers - like arranging the furniture in a room
    private JPanel centerAndRightWrapper; // Wraps center and right together
    private JPanel rightCardWrapper; // Wraps the right side cards
    
    // Special items
    private Image appLogoImage; // The TasteTok logo picture
    private Stall currentDisplayedStall = null; // Which stall is currently showing details

    // ==================== COLOR SCHEME ====================
    // These are like choosing the colors for our playground
    private final Color bgColor = Color.decode("#fdefe2");        // Main background - creamy
    private final Color panelColor = Color.decode("#fdfcf9");    // Panel backgrounds - off-white
    private final Color hoverColor = Color.decode("#e0dcd3");    // Hover effects - light gray
    private final Color primaryButtonColor = Color.decode("#d66841"); // Main buttons - orange
    private final Color primaryAccent = Color.decode("#3a3e41"); // Text and borders - dark gray 
    private final Color actionColor = Color.decode("#d66841");   
    private final Color favoriteRedColor = Color.decode("#e74c3c"); 
    private final Color textColor = Color.decode("#3a3e41");      
    private final Color secondaryText = Color.decode("#6b6b6b"); 
    private final Color viewButtonTextColor = Color.decode("#ffffff");      

    // ==================== BUSINESS LOGIC LOCATION ====================
    // Shared stall data and utility helpers are now provided by TasteTokLogic.

    // ==================== BUSINESS LOGIC LOCATION ====================
    // Shared stall utilities are now provided by TasteTokLogic.

    // Small decorative horizontal separator used throughout the filter sidebar.
    // This creates a thin line separator - like drawing a line between different sections of our playground
    private JPanel createSeparator() {
        JPanel line = new JPanel();
        line.setBackground(Color.decode("#e6e2d8")); // Light gray color for the line
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2)); // As wide as possible, 2 pixels tall
        line.setPreferredSize(new Dimension(0, 2)); // Preferred size is also 2 pixels tall
        line.setAlignmentX(Component.LEFT_ALIGNMENT); // Align to the left
        return line; // Return the line panel
    }

    // This is like building our entire playground from scratch!
    // We create all the panels, buttons, and connect everything together
    public TasteTokUI() {
        // ===== MAIN WINDOW SETUP =====
        // Set up the basic window properties like a new toy house
        setTitle("TasteTok - Food Stall Finder"); // The name on the window
        setSize(1450, 900); // How big the window is (width x height)
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Close the whole app when window closes
        setLayout(new BorderLayout()); // Arrange things in north/south/east/west/center
        getContentPane().setBackground(bgColor); // Paint the background color

        appLogoImage = TasteTokLogic.loadLogoImage(); // Get our app's logo picture
        if (appLogoImage != null) setIconImage(appLogoImage); // Put logo in window title bar

        // --- Top Panel ---
        // This is like the roof/sign of our playground
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(bgColor); // Same color as main background
        topPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, hoverColor), // Thin line at bottom
            new EmptyBorder(20, 35, 20, 35) // Space around the edges
        ));
        
        // Brand area - like putting up our playground sign
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        brandPanel.setBackground(bgColor); // Match background

        if (appLogoImage != null) {
            // Make logo smaller and add it to the brand panel
            Image scaledImage = appLogoImage.getScaledInstance(50, 50, Image.SCALE_SMOOTH);
            brandPanel.add(new JLabel(new ImageIcon(scaledImage)));
        }

        // Add the "TasteTok" text next to the logo
        JLabel brandLabel = new JLabel("TasteTok");
        brandLabel.setFont(new Font("SansSerif", Font.BOLD, 40)); // Big, bold text
        brandLabel.setForeground(primaryAccent); // Dark color
        brandPanel.add(brandLabel);
        topPanel.add(brandPanel, BorderLayout.WEST); // Put brand on the left

        // --- SEARCH BAR AREA ---
        // This is like adding a treasure hunt box where kids can search for things
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        searchPanel.setBackground(bgColor); 
        
        searchErrorLabel = new JLabel("");
        searchErrorLabel.setForeground(favoriteRedColor);
        searchErrorLabel.setFont(new Font("SansSerif", Font.BOLD, 13)); 
        searchPanel.add(searchErrorLabel);
        
        searchBoxWrapper = new JPanel(new BorderLayout(5, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.decode("#fdf5ec")); 
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                if (hasSearchError) {
                    g2.setColor(favoriteRedColor);
                } else {
                    g2.setColor(Color.decode("#f2c9ab")); 
                }
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);
                g2.dispose();
            }
        };
        searchBoxWrapper.setOpaque(false);
        searchBoxWrapper.setPreferredSize(new Dimension(300, 36)); 
        
        JLabel magIcon = new JLabel("🔍");
        magIcon.setForeground(Color.decode("#333333"));
        magIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14)); 
        magIcon.setBorder(new EmptyBorder(0, 12, 0, 5)); 
        searchBoxWrapper.add(magIcon, BorderLayout.WEST);
        
        searchField = new JTextField();
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14)); 
        searchField.setForeground(Color.BLACK);
        searchField.setCaretColor(Color.BLACK);
        searchField.setOpaque(false); 
        searchField.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 10)); 
        
        clearSearchIcon = new JLabel("✖");
        clearSearchIcon.setForeground(Color.decode("#888888"));
        clearSearchIcon.setFont(new Font("SansSerif", Font.BOLD, 14));
        clearSearchIcon.setBorder(new EmptyBorder(0, 5, 0, 12));
        clearSearchIcon.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearSearchIcon.setVisible(false); 
        
        clearSearchIcon.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                searchField.setText("");
                searchField.requestFocus();
            }
            @Override
            public void mouseEntered(MouseEvent e) { clearSearchIcon.setForeground(Color.decode("#333333")); }
            @Override
            public void mouseExited(MouseEvent e) { clearSearchIcon.setForeground(Color.decode("#888888")); }
        });
        searchBoxWrapper.add(clearSearchIcon, BorderLayout.EAST);
        
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { checkAndSearch(); }
            public void removeUpdate(DocumentEvent e) { checkAndSearch(); }
            public void changedUpdate(DocumentEvent e) { checkAndSearch(); }
        });

        searchField.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (searchField.getText().trim().isEmpty()) {
                    showDefaultPopup(); 
                } else {
                    executeSearch(searchField.getText().trim().toLowerCase());
                }
            }
        });

        searchField.addActionListener(e -> {
            String query = searchField.getText().trim().toLowerCase();
            if (!query.isEmpty()) {
                recentSearchQueries.remove(query);
                recentSearchQueries.addFirst(query);
                if (recentSearchQueries.size() > 10) recentSearchQueries.removeLast(); 
            }
            searchDropdown.setVisible(false); 
            gridWrapper.requestFocusInWindow(); 
        });
        
        searchBoxWrapper.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchBoxWrapper);

        searchDropdown = new JPopupMenu();
        searchDropdown.setFocusable(false);
        searchDropdown.setBorder(BorderFactory.createLineBorder(Color.decode("#e0e0e0"), 1)); 
        searchDropdown.setBackground(Color.WHITE); 

        JButton toggleSideBtn = new JButton("◨ Hide Sidebar") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(primaryAccent);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight()); 
                super.paintComponent(g);
                g2.dispose();
            }
        };
        toggleSideBtn.setContentAreaFilled(false);
        toggleSideBtn.setForeground(viewButtonTextColor); 
        toggleSideBtn.setBorderPainted(false);
        toggleSideBtn.setFocusPainted(false);
        toggleSideBtn.setFont(new Font("SansSerif", Font.BOLD, 16)); 
        toggleSideBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleSideBtn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18)); 
        
        toggleSideBtn.addActionListener(e -> {
            boolean isCurrentlyVisible = rightCardWrapper.isVisible();
            if (isCurrentlyVisible) {
                rightCardWrapper.setVisible(false);
                toggleSideBtn.setText("◧ Show Sidebar");
            } else {
                rightCardWrapper.setVisible(true);
                toggleSideBtn.setText("◨ Hide Sidebar");
            }
            // Prevent center panel from resizing by keeping right wrapper size
            centerAndRightWrapper.revalidate();
            centerAndRightWrapper.repaint();
        });
        
        searchPanel.add(toggleSideBtn);
        topPanel.add(searchPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // --- Left Panel ---
        JPanel filterOuterWrapper = new JPanel(new BorderLayout());
        filterOuterWrapper.setBackground(bgColor);
        filterOuterWrapper.setPreferredSize(new Dimension(420, 0));
        filterOuterWrapper.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, hoverColor));

        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(new BoxLayout(filterPanel, BoxLayout.Y_AXIS));
        filterPanel.setBackground(bgColor);
        filterPanel.setBorder(new EmptyBorder(30, 30, 30, 25)); 
        
        JPanel filterHeaderPane = new JPanel(new BorderLayout());
        filterHeaderPane.setBackground(bgColor);
        filterHeaderPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterHeaderPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        
        JLabel filterTitle = new JLabel("🔍 Filters");
        filterTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        filterTitle.setForeground(primaryAccent);
        filterHeaderPane.add(filterTitle, BorderLayout.WEST);
        
        filterPanel.add(filterHeaderPane);
        filterPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        ItemListener liveFilterAction = e -> {
            filterStalls();
            centerCardLayout.show(centerCardPanel, "GRID_VIEW");
        };

        // QUICK VIEWS
        filterPanel.add(createSectionLabel("QUICK VIEWS"));
        filterPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        showFavoritesCheck = new PillToggleButton("❤️ Favorites Only", "#e74c3c"); 
        showFavoritesCheck.addItemListener(liveFilterAction);
        
        filterPanel.add(createFilterRow(showFavoritesCheck));
        filterPanel.add(Box.createRigidArea(new Dimension(0, 20))); 
        
        filterPanel.add(createSeparator());
        filterPanel.add(Box.createRigidArea(new Dimension(0, 20))); 

        // CRAVINGS
        filterPanel.add(createSectionLabel("CRAVINGS"));
        filterPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        savoryCheck = new PillToggleButton("🍗 Savory", TasteTokLogic.getCategoryHex("Savory"));
        sweetCheck = new PillToggleButton("🍬 Sweet", TasteTokLogic.getCategoryHex("Sweet"));
        spicyCheck = new PillToggleButton("🌶️ Spicy", TasteTokLogic.getCategoryHex("Spicy"));
        drinksCheck = new PillToggleButton("🧋 Drinks", TasteTokLogic.getCategoryHex("Drinks"));
        riceMealsCheck = new PillToggleButton("🍚 Rice Meals", TasteTokLogic.getCategoryHex("Rice Meals"));

        savoryCheck.addItemListener(liveFilterAction);
        sweetCheck.addItemListener(liveFilterAction);
        spicyCheck.addItemListener(liveFilterAction);
        drinksCheck.addItemListener(liveFilterAction);
        riceMealsCheck.addItemListener(liveFilterAction);

        filterPanel.add(createFilterRow(savoryCheck, sweetCheck, spicyCheck));
        filterPanel.add(createFilterRow(drinksCheck, riceMealsCheck));
        filterPanel.add(Box.createRigidArea(new Dimension(0, 20))); 
        
        filterPanel.add(createSeparator());
        filterPanel.add(Box.createRigidArea(new Dimension(0, 20))); 

        // PRICE RANGE
        filterPanel.add(createSectionLabel("PRICE RANGE"));
        filterPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        budgetCheck = new PillToggleButton("💰 Budget (B)", "#d6a13a");
        midCheck = new PillToggleButton("💳 Mid-range (M)", "#3498db");
        premiumCheck = new PillToggleButton("👑 Premium (P)", "#d35400");
        
        budgetCheck.addItemListener(liveFilterAction);
        midCheck.addItemListener(liveFilterAction);
        premiumCheck.addItemListener(liveFilterAction);

        filterPanel.add(createFilterRow(budgetCheck, midCheck));
        filterPanel.add(createFilterRow(premiumCheck));
        filterPanel.add(Box.createRigidArea(new Dimension(0, 35)));

        // RESET FILTERS BUTTON
        JButton resetFiltersBtn = new JButton("↺ Reset All Filters") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) g2.setColor(Color.decode("#fdece7"));
                else g2.setColor(panelColor);
                int radius = getHeight();
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius); 
                g2.setColor(actionColor);
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, radius, radius);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        resetFiltersBtn.setContentAreaFilled(false);
        resetFiltersBtn.setForeground(actionColor);
        resetFiltersBtn.setFont(new Font("SansSerif", Font.BOLD, 18));
        resetFiltersBtn.setFocusPainted(false);
        resetFiltersBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resetFiltersBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        resetFiltersBtn.setMaximumSize(new Dimension(360, 50)); 
        resetFiltersBtn.addActionListener(e -> resetAllFilters());
        
        filterPanel.add(resetFiltersBtn);
        filterPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // STATUS BADGE
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setColor(Color.decode("#fdf5ec"));
                int radius = 15; 
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                
                g2.setColor(Color.decode("#d6a13a")); 
                g2.setStroke(new BasicStroke(2)); 
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, radius, radius);
                
                super.paintComponent(g);
                g2.dispose();
            }
        };
        statusPanel.setOpaque(false);
        statusPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusPanel.setMaximumSize(new Dimension(380, 55));
        
        matchStatusLabel = new JLabel("<html><font color='" + hex(actionColor) + "'><b>" + db.size() + "</b></font> stalls match your cravings</html>");
        matchStatusLabel.setFont(new Font("SansSerif", Font.PLAIN, 16)); 
        matchStatusLabel.setForeground(secondaryText);
        statusPanel.add(matchStatusLabel);
        
        filterPanel.add(statusPanel);
        filterPanel.add(Box.createVerticalGlue());
        
        filterOuterWrapper.add(filterPanel, BorderLayout.CENTER);
        add(filterOuterWrapper, BorderLayout.WEST);

        // --- Center Panel ---
        centerCardLayout = new CardLayout();
        centerCardPanel = new JPanel(centerCardLayout);
        centerCardPanel.setBackground(bgColor);
        // Prevent center panel from resizing when sidebar is toggled
        centerCardPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        centerCardPanel.setMinimumSize(new Dimension(400, Integer.MAX_VALUE));

        gridWrapper = new JPanel(new BorderLayout()); 
        gridWrapper.setBackground(bgColor);

        stallsPanel = new JPanel();
        stallsPanel.setBackground(bgColor);

        JScrollPane gridScrollPane = new JScrollPane(gridWrapper);
        gridScrollPane.setBorder(null);
        gridScrollPane.setBackground(bgColor);
        gridScrollPane.getViewport().setBackground(bgColor);
        gridScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        gridScrollPane.getVerticalScrollBar().setUnitIncrement(30);
        gridScrollPane.getVerticalScrollBar().setValue(0);
        
        centerCardPanel.add(gridScrollPane, "GRID_VIEW");

        // --- Right Panel ---
        rightContainer = new JPanel(new GridLayout(2, 1, 0, 20)); 
        rightContainer.setBackground(bgColor); 
        
        recentlyViewedPanel = new JPanel();
        recentlyViewedPanel.setLayout(new BoxLayout(recentlyViewedPanel, BoxLayout.Y_AXIS));
        recentlyViewedPanel.setBackground(bgColor); 

        favoritesPanel = new JPanel();
        favoritesPanel.setLayout(new BoxLayout(favoritesPanel, BoxLayout.Y_AXIS));
        favoritesPanel.setBackground(bgColor); 

        rightContainer.add(createSidePanelWrapper("🕒 Recently Viewed", recentlyViewedPanel, () -> {
            recentlyViewed.clear();
            updateSideLists(recentlyViewed, recentlyViewedPanel, false);
        }));
        
        rightContainer.add(createSidePanelWrapper("💖 Favorites", favoritesPanel, () -> {
            for (Stall stall : db) stall.isFavorite = false;
            updateFavorites();
            filterStalls(); 
            if (currentDisplayedStall != null) showStallDetails(currentDisplayedStall);
        }));
        
        rightCardWrapper = new JPanel(new BorderLayout());
        rightCardWrapper.setBackground(bgColor); 
        rightCardWrapper.setPreferredSize(new Dimension(380, 0)); 
        rightCardWrapper.setBorder(new EmptyBorder(25, 20, 25, 25)); 
        rightCardWrapper.add(rightContainer, BorderLayout.CENTER);
        
        centerAndRightWrapper = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getMinimumSize() {
                return getPreferredSize();
            }
            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }
        };
        centerAndRightWrapper.add(centerCardPanel, BorderLayout.CENTER);
        centerAndRightWrapper.add(rightCardWrapper, BorderLayout.EAST);
        
        add(centerAndRightWrapper, BorderLayout.CENTER);

        displayStalls(db);
        updateFavorites();
    }
    
    // ==================== INDEPENDENT SEARCH LOGIC ====================

    // SearchResultItem: Represents one row inside the search dropdown with a stall or menu match.
    class SearchResultItem {
        String mainText;
        String subText;
        Stall stall;
        
        public SearchResultItem(String mainText, String subText, Stall stall) {
            this.mainText = mainText;
            this.subText = subText;
            this.stall = stall;
        }
    }

    // This checks what's in the search box and decides what to do - like a smart search helper!
    // If the box is empty, hide the dropdown. If there's text, start searching!
    private void checkAndSearch() {
        String query = searchField.getText().trim().toLowerCase(); // Get the search text, remove spaces, make lowercase
        clearSearchIcon.setVisible(!query.isEmpty()); // Show the X button only if there's text to clear
        
        if (query.isEmpty()) {
            searchDropdown.setVisible(false); // Hide the dropdown if nothing to search
        } else {
            executeSearch(query); // If there's text, do the search!
        }
    }

    // This is the main search engine - like a super smart detective that finds food stalls!
    // It takes what you typed and looks through all the stalls to find matches
    private void executeSearch(String query) {
        // First check if the search has weird characters (numbers or special symbols)
        if (query.matches(".*\\d.*") || (!query.matches("^[a-zA-Z\\s-]*$") && !query.isEmpty())) {
            searchErrorLabel.setText("Invalid characters! "); // Show error message
            hasSearchError = true; // Remember there's an error
            searchBoxWrapper.repaint(); // Redraw to show the error
            searchDropdown.setVisible(false); // Hide the dropdown
            return; // Stop here, don't search
        } 
        
        // If we get here, the search text is okay
        searchErrorLabel.setText(""); // Clear any error message
        hasSearchError = false; // No error anymore
        searchBoxWrapper.repaint(); // Redraw to hide the error

        // Clear the old search results and prepare for new ones
        searchDropdown.setVisible(false); 
        searchDropdown.removeAll();
        searchDropdown.setLayout(new BorderLayout());

        // This list will hold all the things we find
        List<SearchResultItem> results = new ArrayList<>();

        // Check if the search is about categories (like "sweet" or "spicy")
        boolean isDrinksCategory = query.contains("drink") || query.contains("beverage") || query.contains("drinks");
        boolean isSweetCategory = query.contains("sweet") || query.contains("dessert") || query.contains("desserts");
        boolean isSavoryCategory = query.contains("savory") || query.contains("umami") || query.contains("salty");
        boolean isSpicyCategory = query.contains("spicy") || query.contains("spice") || query.contains("heat") || query.contains("hot");
        boolean isRiceCategory = query.contains("rice") || query.contains("silog") || query.contains("meal");
        boolean isBudgetCategory = query.contains("budget") || query.contains("cheap") || query.contains("affordable");
        boolean isMidCategory = query.contains("mid") || query.contains("mid-range") || query.contains("midrange") || query.contains("moderate");
        boolean isPremiumCategory = query.contains("premium") || query.contains("expensive") || query.contains("high-end");
        
        // Check if searching for specific foods
        boolean isPorkSearch = query.contains("pork") || query.contains("meat");
        boolean isBeefSearch = query.contains("beef") || query.contains("meat");
        boolean isChickenSearch = query.contains("chicken") || query.contains("meat");
        boolean isProcessedSearch = query.contains("processed") || query.contains("hotdog") || query.contains("sausage") || query.contains("stuffed") || query.contains("meat");
        
        boolean isMealsCategory = query.contains("meal") || query.contains("meals");
        boolean isPastaNoodlesCategory = query.contains("pasta") || query.contains("noodle");
        boolean isStreetFoodCategory = query.contains("street food");
        boolean isSnacksCategory = query.contains("snack");
        boolean isDessertCategory = query.contains("desert") || query.contains("dessert");

        boolean isCategorySearch = isDrinksCategory || isSweetCategory || isSavoryCategory || isSpicyCategory || isRiceCategory || isBudgetCategory || isMidCategory || isPremiumCategory || isPorkSearch || isBeefSearch || isChickenSearch || isProcessedSearch || query.contains("meat") || isMealsCategory || isPastaNoodlesCategory || isStreetFoodCategory || isSnacksCategory || isDessertCategory;

        for (Stall stall : db) {
            if (stall.name.toLowerCase().contains(query) && !isCategorySearch) {
                String lowestPriceStr = stall.items.stream()
                    .map(item -> item.split("\\|")).filter(arr -> arr.length > 1)
                    .map(arr -> arr[1]).min(String::compareTo).orElse("0.00");
                int exactPrice = (int) Double.parseDouble(lowestPriceStr);
                
                String canteenLetter = stall.price.equals("B") ? "A" : (stall.price.equals("M") ? "B" : "C");
                results.add(new SearchResultItem(stall.name, "Canteen " + canteenLetter + " · Starts at ₱" + exactPrice, stall));
            }

            for (String itemData : stall.items) {
                String[] parts = itemData.split("\\|");
                String itemName = parts[0];
                String itemPrice = parts.length > 1 ? parts[1] : "0.00";
                int exactPrice = (int) Double.parseDouble(itemPrice);

                String lowerItem = itemName.toLowerCase();
                boolean isMatch = lowerItem.contains(query);

                if (isDrinksCategory) {
                    if (lowerItem.matches(".*\\btea\\b.*") || lowerItem.contains("coffee") || lowerItem.contains("shake") || lowerItem.contains("latte") || lowerItem.contains("lemonade")) isMatch = true;
                } else if (isSweetCategory) {
                    if (lowerItem.contains("cake") || lowerItem.contains("donut") || lowerItem.contains("pandan") || lowerItem.contains("sweet")) isMatch = true;
                } else if (isSavoryCategory) {
                    if (stall.categories.stream().map(String::toLowerCase).anyMatch(tag -> tag.equals("savory"))) isMatch = true;
                } else if (isSpicyCategory) {
                    if (lowerItem.contains("spicy") || lowerItem.contains("express") || lowerItem.contains("tteokbokki") || lowerItem.contains("ramen") || lowerItem.contains("pepper")) isMatch = true;
                } else if (isRiceCategory) {
                    if (lowerItem.contains("silog") || lowerItem.contains("rice") || lowerItem.contains("kimbap") || lowerItem.contains("adobo") || lowerItem.contains("sinigang")) isMatch = true;
                } else if (isBudgetCategory) {
                    if (exactPrice < 100) isMatch = true;
                } else if (isMidCategory) {
                    if (exactPrice >= 100 && exactPrice < 200) isMatch = true;
                } else if (isPremiumCategory) {
                    if (exactPrice >= 200) isMatch = true;
                }

                if (isPorkSearch) {
                    if (lowerItem.contains("pork") || lowerItem.contains("bagnet") || lowerItem.contains("adobo") || lowerItem.contains("express") || lowerItem.contains("tocilog") || lowerItem.contains("sinigang")) isMatch = true;
                }
                if (isBeefSearch) {
                    if (lowerItem.contains("beef") || lowerItem.contains("steak") || lowerItem.contains("tapsilog")) isMatch = true;
                }
                if (isChickenSearch) {
                    if (lowerItem.contains("chicken")) isMatch = true;
                }
                if (isProcessedSearch) {
                    if (lowerItem.contains("hotdog") || lowerItem.contains("corndog") || lowerItem.contains("dumpling") || lowerItem.contains("bolognese") || lowerItem.contains("carbonara")) isMatch = true;
                }

                if (isMealsCategory) {
                    if (lowerItem.contains("pork bbq silog") || lowerItem.contains("chicken inasal") || lowerItem.contains("bagnet") || lowerItem.contains("bicol express") || lowerItem.contains("pork adobo") || lowerItem.contains("sinigang") || lowerItem.contains("sizzling steak") || lowerItem.contains("tapsilog") || lowerItem.contains("tocilog") || lowerItem.contains("bangsilog") || lowerItem.contains("extra rice")) isMatch = true;
                }
                if (isPastaNoodlesCategory) {
                    if (lowerItem.contains("pancit canton") || lowerItem.contains("miki noodles") || lowerItem.contains("carbonara") || lowerItem.contains("beef mami") || lowerItem.contains("chicken ramen") || lowerItem.contains("seafood noodles") || lowerItem.contains("baked mac") || lowerItem.contains("bolognese")) isMatch = true;
                }
                if (isStreetFoodCategory || isSnacksCategory) {
                    if (lowerItem.contains("empanada") || lowerItem.contains("tteokbokki") || lowerItem.contains("corndog") || lowerItem.contains("kimbap") || lowerItem.contains("fish cake") || lowerItem.contains("dumpling") || lowerItem.contains("hotdog")) isMatch = true;
                }
                if (isDessertCategory || isSnacksCategory) {
                    if (lowerItem.contains("donut") || lowerItem.contains("cake") || lowerItem.contains("buko pandan")) isMatch = true;
                }

                if (isMatch) {
                    results.add(new SearchResultItem(itemName, stall.name + " · ₱" + exactPrice, stall));
                }
            }
        }

        int MAX_ROWS = 30; 
        int ROW_HEIGHT = 50; 
        List<SearchResultItem> limitedResults = results.stream().limit(MAX_ROWS).collect(Collectors.toList());

        JPanel listContainer = new JPanel();
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setBackground(Color.WHITE);

        if (limitedResults.isEmpty()) {
            JPanel emptyItem = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 15));
            emptyItem.setBackground(Color.WHITE);
            emptyItem.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.decode("#e0e0e0")));
            emptyItem.setPreferredSize(new Dimension(searchBoxWrapper.getWidth() - 20, ROW_HEIGHT));
            emptyItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, ROW_HEIGHT)); 
            
            JLabel emptyLbl = new JLabel("  No matching items or stalls...");
            emptyLbl.setFont(new Font("SansSerif", Font.ITALIC, 13));
            emptyLbl.setForeground(Color.GRAY);
            emptyItem.add(emptyLbl);
            
            listContainer.add(emptyItem);
        } else {
            for (int i = 0; i < limitedResults.size(); i++) {
                SearchResultItem res = limitedResults.get(i);
                
                JPanel itemPanel = new JPanel(new BorderLayout(12, 0));
                itemPanel.setBackground(Color.WHITE); 
                itemPanel.setPreferredSize(new Dimension(searchBoxWrapper.getWidth() - 20, ROW_HEIGHT));
                itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, ROW_HEIGHT)); 
                itemPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Color.decode("#e0e0e0")),
                    new EmptyBorder(5, 12, 5, 12) 
                ));

                String emoji = "🍽️"; 
                String checkName = res.mainText.toLowerCase();
                
                if (checkName.contains("steak") || checkName.contains("bbq") || checkName.contains("adobo") || checkName.contains("bagnet") || checkName.contains("corndog") || checkName.contains("hotdog") || checkName.contains("inasal")) emoji = "🍖";
                else if (checkName.matches(".*\\btea\\b.*") || checkName.contains("coffee") || checkName.contains("shake") || checkName.contains("latte") || checkName.contains("lemonade")) emoji = "🧋";
                else if (checkName.contains("cake") || checkName.contains("donut") || checkName.contains("pandan")) emoji = "🍩";
                else if (checkName.contains("spaghetti") || checkName.contains("carbonara") || checkName.contains("mac") || checkName.contains("noodles") || checkName.contains("mami") || checkName.contains("ramen") || checkName.contains("pancit")) emoji = "🍝";
                else if (checkName.contains("silog") || checkName.contains("rice") || checkName.contains("kimbap")) emoji = "🍚";
                else if (checkName.contains("dumplings") || checkName.contains("empanada")) emoji = "🥟";

                JLabel iconLbl = new JLabel(emoji);
                iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20)); 
                itemPanel.add(iconLbl, BorderLayout.WEST);

                JPanel textWrapper = new JPanel(new GridLayout(2, 1, 0, 2)); 
                textWrapper.setOpaque(false);

                JLabel nameLbl = new JLabel(res.mainText); 
                nameLbl.setFont(new Font("SansSerif", Font.BOLD, 14)); 
                nameLbl.setForeground(Color.decode("#333333")); 

                JLabel detailLbl = new JLabel(res.subText); 
                detailLbl.setFont(new Font("SansSerif", Font.PLAIN, 11)); 
                detailLbl.setForeground(Color.decode("#888888")); 

                textWrapper.add(nameLbl); 
                textWrapper.add(detailLbl);
                itemPanel.add(textWrapper, BorderLayout.CENTER);

                itemPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
                itemPanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        itemPanel.setBackground(Color.decode("#f0f0f0")); 
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        itemPanel.setBackground(Color.WHITE);
                    }
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (!recentSearchQueries.contains(query)) {
                            recentSearchQueries.addFirst(query);
                            if (recentSearchQueries.size() > 10) recentSearchQueries.removeLast();
                        }
                        searchField.setText(""); 
                        searchDropdown.setVisible(false); 
                        showStallDetails(res.stall); 
                    }
                });
                
                listContainer.add(itemPanel);
            }
        }

        JScrollPane scrollPane = new JScrollPane(listContainer);
        scrollPane.setBorder(null);
        scrollPane.setBackground(Color.WHITE);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        int visibleRows = Math.min(limitedResults.isEmpty() ? 1 : limitedResults.size(), 6);
        int popupHeight = visibleRows * ROW_HEIGHT;
        scrollPane.setPreferredSize(new Dimension(searchBoxWrapper.getWidth(), popupHeight));

        searchDropdown.add(scrollPane, BorderLayout.CENTER);
        
        searchDropdown.setPopupSize(searchBoxWrapper.getWidth(), popupHeight + 2);
        searchDropdown.show(searchBoxWrapper, 0, searchBoxWrapper.getHeight() + 5);
        searchField.requestFocus(); 
    }

    // This shows the "hint" dropdown when you click in the empty search box
    // Like showing you some popular searches and recent things you looked for
    private void showDefaultPopup() {
        searchDropdown.setVisible(false); // Hide it first while we build it
        searchDropdown.removeAll(); // Clear any old content
        searchDropdown.setLayout(new BorderLayout()); // Arrange content north/south/east/west/center

        // Create a container to hold all the hint items
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(Color.WHITE); 
        container.setBorder(new EmptyBorder(15, 15, 15, 15));

        // 1. Recent Searches Section
        if (!recentSearchQueries.isEmpty()) {
            JPanel titleRow = new JPanel(new BorderLayout());
            titleRow.setOpaque(false);
            titleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            
            JLabel recentTitle = new JLabel("Recent searches");
            recentTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
            recentTitle.setForeground(Color.decode("#202124"));
            
            JLabel clearAllLbl = new JLabel("Clear all");
            clearAllLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
            clearAllLbl.setForeground(Color.decode("#d66841"));
            clearAllLbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
            // FIXED: Pushed 20px away from the right edge to avoid scrollbar
            clearAllLbl.setBorder(new EmptyBorder(0, 0, 0, 20)); 
            
            clearAllLbl.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    // FIXED: Added confirmation warning
                    int confirm = JOptionPane.showConfirmDialog(TasteTokUI.this,
                        "Are you sure you want to clear your entire search history?",
                        "Clear Recent Searches",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                        
                    if (confirm == JOptionPane.YES_OPTION) {
                        recentSearchQueries.clear();
                    }
                    // Re-open popup so user doesn't lose their place
                    searchField.requestFocus();
                    showDefaultPopup(); 
                }
                @Override
                public void mouseEntered(MouseEvent e) { clearAllLbl.setText("<html><u>Clear all</u></html>"); }
                @Override
                public void mouseExited(MouseEvent e) { clearAllLbl.setText("Clear all"); }
            });

            titleRow.add(recentTitle, BorderLayout.WEST);
            titleRow.add(clearAllLbl, BorderLayout.EAST);
            
            container.add(titleRow);
            container.add(Box.createRigidArea(new Dimension(0, 15)));

            for (String recent : recentSearchQueries) {
                JPanel row = new JPanel(new BorderLayout());
                row.setOpaque(false);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
                row.setPreferredSize(new Dimension(searchBoxWrapper.getWidth() - 30, 40)); 
                row.setAlignmentX(Component.LEFT_ALIGNMENT);
                
                JLabel icon = new JLabel("🔍"); 
                icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 15));
                icon.setForeground(Color.decode("#70757a"));
                icon.setBorder(new EmptyBorder(0, 0, 0, 15));
                
                JLabel text = new JLabel(recent);
                text.setFont(new Font("SansSerif", Font.PLAIN, 15));
                text.setForeground(Color.decode("#3c4043"));
                
                JLabel removeIcon = new JLabel("×");
                removeIcon.setFont(new Font("SansSerif", Font.BOLD, 22));
                removeIcon.setForeground(Color.decode("#70757a"));
                removeIcon.setCursor(new Cursor(Cursor.HAND_CURSOR));
                // FIXED: Pushed 20px away from the right edge to avoid scrollbar
                removeIcon.setBorder(new EmptyBorder(0, 10, 0, 20)); 
                
                removeIcon.addMouseListener(new MouseAdapter() {
                    public void mousePressed(MouseEvent e) {
                        // FIXED: Added confirmation warning
                        int confirm = JOptionPane.showConfirmDialog(TasteTokUI.this,
                            "Remove '" + recent + "' from your recent searches?",
                            "Remove Search",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE);
                            
                        if (confirm == JOptionPane.YES_OPTION) {
                            recentSearchQueries.remove(recent);
                        }
                        searchField.requestFocus();
                        showDefaultPopup(); 
                        e.consume();
                    }
                    public void mouseEntered(MouseEvent e) { removeIcon.setForeground(Color.decode("#202124")); }
                    public void mouseExited(MouseEvent e) { removeIcon.setForeground(Color.decode("#70757a")); }
                });
                
                row.add(icon, BorderLayout.WEST);
                row.add(text, BorderLayout.CENTER);
                row.add(removeIcon, BorderLayout.EAST);
                
                row.addMouseListener(new MouseAdapter() {
                    public void mousePressed(MouseEvent e) {
                        searchField.setText(recent); 
                        searchField.requestFocus();
                    }
                    public void mouseEntered(MouseEvent e) { row.setBackground(Color.decode("#f8f9fa")); row.setOpaque(true); row.repaint(); }
                    public void mouseExited(MouseEvent e) { row.setOpaque(false); row.repaint(); }
                });
                row.setCursor(new Cursor(Cursor.HAND_CURSOR));
                
                container.add(row);
                container.add(Box.createRigidArea(new Dimension(0, 5)));
            }
            container.add(Box.createRigidArea(new Dimension(0, 25)));
        }

        // 2. Popular Searches Section
        JLabel popTitle = new JLabel("Popular searches");
        popTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        popTitle.setForeground(Color.decode("#202124"));
        popTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.add(popTitle);
        container.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel tagsWrapper = new JPanel();
        tagsWrapper.setLayout(new BoxLayout(tagsWrapper, BoxLayout.Y_AXIS));
        tagsWrapper.setOpaque(false);
        tagsWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6)); row1.setOpaque(false);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6)); row2.setOpaque(false);
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6)); row3.setOpaque(false);

        String[] popularTags = {"drinks", "meals", "meat", "sweets", "savory", "budget", "street food", "silog"};
        for (int i = 0; i < popularTags.length; i++) {
            if (i < 3) row1.add(createPillButton(popularTags[i]));
            else if (i < 6) row2.add(createPillButton(popularTags[i]));
            else row3.add(createPillButton(popularTags[i])); 
        }
        
        tagsWrapper.add(row1);
        tagsWrapper.add(row2);
        tagsWrapper.add(row3);
        container.add(tagsWrapper);

        JScrollPane scrollPane = new JScrollPane(container);
        scrollPane.setBorder(null);
        scrollPane.setBackground(Color.WHITE);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        searchDropdown.add(scrollPane, BorderLayout.CENTER);
        
        int preferredHeight = container.getPreferredSize().height;
        int finalHeight = Math.min(preferredHeight, 350); 
        
        searchDropdown.setPopupSize(searchBoxWrapper.getWidth(), finalHeight);
        searchDropdown.show(searchBoxWrapper, 0, searchBoxWrapper.getHeight() + 5);
    }

    // This creates a special clickable button shaped like a pill/capsule
    // Used for the search hint tags like "Sweet" or "Budget" that you can click to search
    private JButton createPillButton(String text) {
        // Create a custom button with rounded corners
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // Smooth edges
                if (getModel().isRollover()) g2.setColor(Color.decode("#f8f9fa")); 
                else g2.setColor(Color.WHITE);
                int r = getHeight(); 
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), r, r);
                g2.setColor(Color.decode("#dadce0")); 
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, r, r);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setForeground(Color.decode("#3c4043"));
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12)); 
        btn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            searchField.setText(text); 
            searchField.requestFocus();
        }); 
        return btn;
    }

    // ==================== FILTER MANAGEMENT METHODS ====================
    
    // This is like pressing a "reset" button on all the filters - it clears everything back to showing all stalls
    // Like starting fresh with no special filters turned on
    private void resetAllFilters() {
        searchField.setText(""); // Clear the search box
        showFavoritesCheck.setSelected(false); // Uncheck "show favorites only"
        savoryCheck.setSelected(false); // Uncheck savory filter
        sweetCheck.setSelected(false); // Uncheck sweet filter
        spicyCheck.setSelected(false);
        drinksCheck.setSelected(false);
        riceMealsCheck.setSelected(false);
        budgetCheck.setSelected(false);
        midCheck.setSelected(false);
        premiumCheck.setSelected(false);
        filterStalls();
        centerCardLayout.show(centerCardPanel, "GRID_VIEW");
    }

    // This helper arranges filter buttons in a nice row - like lining up toy cars side by side
    // Takes any number of toggle buttons and puts them in a horizontal line with spacing
    private JPanel createFilterRow(JToggleButton... buttons) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8)); // Left-aligned with 10px gaps
        row.setBackground(bgColor); // Same background as the rest of the app
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        for(JToggleButton btn : buttons) row.add(btn);
        return row;
    }
    
    // This creates a fancy heading label for sections - like writing section titles in BIG LETTERS
    // Used for the filter sidebar headings like "FOOD TYPE" or "PRICE RANGE"
    private JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text.toUpperCase()); // Convert to ALL CAPS
        lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        lbl.setForeground(Color.decode("#8a8a8a"));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    // This creates a complete sidebar section with title, content, and sometimes a clear button
    // Like making a little box with a label and contents, plus maybe a reset button
    // Used for the "Recently Viewed" and "Favorites" panels on the right side
    private JPanel createSidePanelWrapper(String title, JPanel contentPanel, Runnable clearAction) {
        JPanel wrapper = new JPanel(new BorderLayout()); // Arrange title on top, content in center
        wrapper.setBackground(bgColor); // Match the app background
        wrapper.setBorder(null); // No border around the wrapper
        
        // Create the title/header area
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(bgColor); 
        headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0)); 
        
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 22)); 
        titleLbl.setForeground(primaryAccent);
        headerPanel.add(titleLbl, BorderLayout.WEST);
        
        if (clearAction != null) {
            JButton clearBtn = new JButton("Clear All") {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (getModel().isRollover()) g2.setColor(favoriteRedColor.darker());
                    else g2.setColor(favoriteRedColor);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight()); 
                    super.paintComponent(g);
                    g2.dispose();
                }
            };
            clearBtn.setContentAreaFilled(false);
            clearBtn.setForeground(Color.WHITE);
            clearBtn.setBorderPainted(false);
            clearBtn.setFocusPainted(false);
            clearBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            clearBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
            clearBtn.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12)); 
            
            clearBtn.addActionListener(e -> {
                String safeTitle = title.replaceAll("[^a-zA-Z ]", "").trim();
                int result = JOptionPane.showConfirmDialog(
                    wrapper, 
                    "Are you sure you want to clear all items in " + safeTitle + "?", 
                    "Confirm Clear All", 
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
                );
                if (result == JOptionPane.YES_OPTION) {
                    clearAction.run();
                }
            });
            
            JPanel btnWrapper = new JPanel(new GridBagLayout());
            btnWrapper.setOpaque(false);
            btnWrapper.add(clearBtn);
            headerPanel.add(btnWrapper, BorderLayout.EAST);
        }
        
        wrapper.add(headerPanel, BorderLayout.NORTH);
        
        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setBorder(null); 
        scroll.setBackground(bgColor); 
        scroll.getViewport().setBackground(bgColor); 
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(25);
        wrapper.add(scroll, BorderLayout.CENTER);
        
        return wrapper;
    }

    // Convert a Color object to a CSS/HTML-compatible hex string.
    private String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    // Build the shared stall directory header used by both list and filtered views.
    // This creates the header that appears at the top of the stall grid
    // Like a sign that says "Stall Directory" with a count of how many stalls are showing
    private JPanel createDirectoryHeader(List<Stall> stalls) {
        JPanel directoryHeader = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(1050, super.getPreferredSize().height);
            }
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(1050, Integer.MAX_VALUE);
            }
        };
        directoryHeader.setBackground(bgColor); // Match app background
        directoryHeader.setBorder(new EmptyBorder(30, 30, 0, 30)); // Space around the header

        // Create the inner header with a bottom border line
        JPanel innerHeader = new JPanel(new BorderLayout());
        innerHeader.setOpaque(false); // Transparent background
        innerHeader.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, Color.decode("#e6e2d8")), // Thin gray line at bottom
            new EmptyBorder(0, 5, 15, 5) // Space inside
        ));

        // Left side - the title and icon
        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftHeader.setOpaque(false); // Transparent
        JLabel iconLbl = new JLabel("📋"); // Clipboard emoji
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28)); // Big emoji
        JLabel titleLbl = new JLabel("Stall Directory"); // The title text
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 28)); // Big, bold text
        titleLbl.setForeground(primaryAccent); // Dark color
        leftHeader.add(iconLbl);
        leftHeader.add(titleLbl);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        rightHeader.setOpaque(false);
        String countText = stalls.size() + (stalls.size() == 1 ? " STALL" : " STALLS");
        JLabel countBadge = new JLabel(countText, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(214, 104, 65, 25));
                int radius = getHeight();
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2.setColor(actionColor);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, radius, radius);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        countBadge.setFont(new Font("SansSerif", Font.BOLD, 15));
        countBadge.setForeground(actionColor);
        countBadge.setBorder(new EmptyBorder(6, 16, 6, 16));
        rightHeader.add(countBadge);

        innerHeader.add(leftHeader, BorderLayout.WEST);
        innerHeader.add(rightHeader, BorderLayout.EAST);
        directoryHeader.add(innerHeader, BorderLayout.CENTER);
        return directoryHeader;
    }

    // Create a card panel for a single stall entry in the main directory grid.
    // This creates a beautiful card for each food stall - like making a fancy trading card!
    // Shows the stall's picture, name, description, and has buttons to interact with it
    private JPanel createStallCard(Stall stall) {
        // Create a custom panel that draws itself with rounded corners and borders
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // Smooth edges
                g2.setColor(panelColor); // Fill with panel background color
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40); // Draw rounded rectangle fill
                g2.setColor(hoverColor); // Border color
                g2.setStroke(new BasicStroke(2)); // 2 pixel thick border
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 40, 40); // Draw rounded border
                g2.dispose(); // Clean up
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS)); // Stack elements vertically
        card.setOpaque(false); // Let the custom painting show through
        card.setBorder(new EmptyBorder(25, 25, 25, 25)); // Space inside the card

        // Set up the stall's image (or use logo if no image)
        RoundedImageLabel cardImagePlaceholder;
        if (stall.image != null) {
            cardImagePlaceholder = new RoundedImageLabel(stall.image, 30); // Use stall's image
        } else if (appLogoImage != null) {
            cardImagePlaceholder = new RoundedImageLabel(appLogoImage, 30); // Use app logo as fallback
        } else {
            cardImagePlaceholder = new RoundedImageLabel(null, 30);
        }
        cardImagePlaceholder.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        cardImagePlaceholder.setPreferredSize(new Dimension(400, 240));
        cardImagePlaceholder.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(cardImagePlaceholder);
        card.add(Box.createRigidArea(new Dimension(0, 20)));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(panelColor);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        headerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nameLabel = new JLabel((stall.isFavorite ? "♥ " : "") + stall.name);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        nameLabel.setForeground(stall.isFavorite ? favoriteRedColor : primaryAccent);
        headerPanel.add(nameLabel, BorderLayout.WEST);

        JLabel priceLabel = new JLabel(TasteTokLogic.getPriceText(stall.price));
        priceLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        priceLabel.setForeground(TasteTokLogic.getPriceColor(stall.price));
        headerPanel.add(priceLabel, BorderLayout.EAST);
        card.add(headerPanel);
        card.add(Box.createRigidArea(new Dimension(0, 12)));

        JTextArea descArea = new JTextArea(stall.desc + "\n\n⭐ Popular: " + stall.popular);
        descArea.setEditable(false);
        descArea.setWrapStyleWord(true);
        descArea.setLineWrap(true);
        descArea.setBackground(panelColor);
        descArea.setForeground(secondaryText);
        descArea.setFont(new Font("SansSerif", Font.PLAIN, 18));
        descArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        descArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(descArea);
        card.add(Box.createRigidArea(new Dimension(0, 15)));

        JPanel tagsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        tagsPanel.setBackground(panelColor);
        tagsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        for (String cat : stall.categories) {
            tagsPanel.add(new CategoryBadge(cat, TasteTokLogic.getCategoryHex(cat)));
        }
        card.add(tagsPanel);
        card.add(Box.createRigidArea(new Dimension(0, 25)));

        JButton viewButton = new JButton("View Details") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) g2.setColor(Color.decode("#c5552f"));
                else g2.setColor(primaryButtonColor);
                int radius = getHeight();
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        viewButton.setContentAreaFilled(false);
        viewButton.setForeground(viewButtonTextColor);
        viewButton.setBorderPainted(false);
        viewButton.setFocusPainted(false);
        viewButton.setFont(new Font("SansSerif", Font.BOLD, 18));
        viewButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        viewButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        viewButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewButton.addActionListener(e -> showStallDetails(stall));
        card.add(viewButton);

        return card;
    }

    // Create a friendly placeholder panel for when no stalls match the current filters.
    // This creates a friendly message when no stalls match the search/filters
    // Like showing a nice note saying "Sorry, we couldn't find anything" with a reset button
    private JPanel createNoResultsPanel() {
        stallsPanel.setLayout(new GridBagLayout()); // Center the message
        stallsPanel.setBorder(null); // No border

        // Create a big card to hold the "no results" message
        JPanel emptyCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // Smooth edges
                g2.setColor(panelColor); // Fill with panel color
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 60, 60); // Big rounded rectangle
                g2.setColor(hoverColor); // Border color
                g2.setStroke(new BasicStroke(2)); // Thick border
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 60, 60); // Draw border
                g2.dispose(); // Clean up
            }
        };
        emptyCard.setLayout(new BoxLayout(emptyCard, BoxLayout.Y_AXIS)); // Stack elements vertically
        emptyCard.setOpaque(false); // Custom painting shows through
        emptyCard.setBorder(new EmptyBorder(60, 90, 60, 90)); // Lots of space inside

        // Add a leaf emoji as a friendly icon
        JLabel iconLabel = new JLabel("🍃", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel mainText = new JLabel("No Cravings Found", SwingConstants.CENTER);
        mainText.setFont(new Font("SansSerif", Font.BOLD, 34));
        mainText.setForeground(primaryAccent);
        mainText.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subText = new JLabel("<html><div style='text-align: center;'>We couldn't find any stalls matching those specific filters.<br>Try adjusting your search or resetting your preferences.</div></html>", SwingConstants.CENTER);
        subText.setFont(new Font("SansSerif", Font.PLAIN, 18));
        subText.setForeground(secondaryText);
        subText.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton recoverBtn = new JButton("Reset All Filters") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) g2.setColor(Color.decode("#c5552f"));
                else g2.setColor(actionColor);
                int radius = getHeight();
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        recoverBtn.setContentAreaFilled(false);
        recoverBtn.setForeground(Color.WHITE);
        recoverBtn.setFont(new Font("SansSerif", Font.BOLD, 18));
        recoverBtn.setFocusPainted(false);
        recoverBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        recoverBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        recoverBtn.setMaximumSize(new Dimension(280, 50));
        recoverBtn.addActionListener(e -> resetAllFilters());

        emptyCard.add(iconLabel);
        emptyCard.add(Box.createRigidArea(new Dimension(0, 20)));
        emptyCard.add(mainText);
        emptyCard.add(Box.createRigidArea(new Dimension(0, 15)));
        emptyCard.add(subText);
        emptyCard.add(Box.createRigidArea(new Dimension(0, 40)));
        emptyCard.add(recoverBtn);

        stallsPanel.add(emptyCard);
        return stallsPanel;
    }

    // This is like arranging all the toy cars in the garage!
    // It takes a list of stalls and shows them as cards in a grid
    private void displayStalls(List<Stall> stalls) {
        // Clear out the old display first
        gridWrapper.removeAll();
        stallsPanel.removeAll();

        // Create a big panel to hold everything
        JPanel combinedPanel = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(1050, super.getPreferredSize().height);
            }
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(1050, super.getMaximumSize().height);
            }
        };
        combinedPanel.setBackground(bgColor);
        // Add a header that shows how many stalls we found
        combinedPanel.add(createDirectoryHeader(stalls), BorderLayout.NORTH);

        if (stalls.isEmpty()) {
            // If no stalls match, show a "no results" message
            combinedPanel.add(createNoResultsPanel(), BorderLayout.CENTER);
        } else {
            // Arrange stalls in a grid: unlimited rows, 2 columns, with space between
            stallsPanel.setLayout(new GridLayout(0, 2, 35, 35));
            stallsPanel.setBorder(new EmptyBorder(20, 30, 30, 30)); // Space around edges
            // Create a card for each stall and add it to the grid
            for (Stall stall : stalls) {
                stallsPanel.add(createStallCard(stall));
            }
            combinedPanel.add(stallsPanel, BorderLayout.CENTER);
        }

        // Put everything in the wrapper and refresh the display
        gridWrapper.add(combinedPanel, BorderLayout.NORTH);
        gridWrapper.revalidate(); // Tell Swing to recalculate layout
        gridWrapper.repaint(); // Tell Swing to redraw

        // Make sure the scroll bar goes to the top when we show new results
        SwingUtilities.invokeLater(() -> {
            JScrollPane scrollPane = null;
            // Find the scroll pane in our center panel
            for (Component c : centerCardPanel.getComponents()) {
                if (c instanceof JScrollPane) {
                    scrollPane = (JScrollPane) c;
                    break;
                }
            }
            if (scrollPane != null) {
                scrollPane.getVerticalScrollBar().setValue(0);
            }
        });
    }

    // Display the detail page for the selected stall, including menu and map access.
    // This shows the detailed view of a single stall - like opening a stall's full storybook!
    // Displays big picture, all menu items, location map, and action buttons
    private void showStallDetails(Stall stall) {
        currentDisplayedStall = stall; // Remember which stall we're showing
        // Add this stall to recently viewed (at the beginning), remove if already there
        recentlyViewed.removeIf(s -> s.id == stall.id); // Remove if already in list
        recentlyViewed.add(0, stall); // Add to front of list
        if (recentlyViewed.size() > 6) recentlyViewed.remove(recentlyViewed.size() - 1); // Keep only 6
        updateSideLists(recentlyViewed, recentlyViewedPanel, false); // Refresh the side panel
        updateFavorites(); // Update favorites display

        // Create the main panel for the detail view
        JPanel detailMainPanel = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(1050, super.getPreferredSize().height);
            }
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(1050, Integer.MAX_VALUE);
            }
        };
        detailMainPanel.setLayout(new BoxLayout(detailMainPanel, BoxLayout.Y_AXIS)); // Stack vertically
        detailMainPanel.setBackground(bgColor); // Match app background
        detailMainPanel.setBorder(new EmptyBorder(30, 45, 30, 45)); // Space around edges

        // Top bar with back button and favorite button
        JPanel topActionPane = new JPanel(new BorderLayout());
        topActionPane.setBackground(bgColor);
        topActionPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Create a custom back button with rounded corners
        JButton backBtn = new JButton("← BACK") {
             @Override
             protected void paintComponent(Graphics g) {
                 Graphics2D g2 = (Graphics2D) g.create();
                 g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                 if (getModel().isRollover()) g2.setColor(Color.decode("#202324"));
                 else g2.setColor(primaryAccent);
                 g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight()); 
                 super.paintComponent(g);
                 g2.dispose();
             }
        };
        backBtn.setContentAreaFilled(false); 
        backBtn.setForeground(viewButtonTextColor);
        backBtn.setBorderPainted(false);
        backBtn.setFocusPainted(false);
        backBtn.setFont(new Font("SansSerif", Font.BOLD, 18));
        backBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> {
            currentDisplayedStall = null; 
            centerCardLayout.show(centerCardPanel, "GRID_VIEW");
            
            updateSideLists(recentlyViewed, recentlyViewedPanel, false); 
            updateFavorites();
        });
        topActionPane.add(backBtn, BorderLayout.WEST);

        JButton favBtn = new JButton(stall.isFavorite ? "♥ SAVED TO FAVORITES" : "♡ ADD TO FAVORITES") {
             @Override
             protected void paintComponent(Graphics g) {
                 Graphics2D g2 = (Graphics2D) g.create();
                 g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                 Color base = stall.isFavorite ? favoriteRedColor : primaryAccent;
                 if (getModel().isRollover()) g2.setColor(base.darker());
                 else g2.setColor(base);
                 g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight()); 
                 super.paintComponent(g);
                 g2.dispose();
             }
        };
        favBtn.setContentAreaFilled(false);
        favBtn.setForeground(viewButtonTextColor);
        favBtn.setBorderPainted(false);
        favBtn.setFocusPainted(false);
        favBtn.setFont(new Font("SansSerif", Font.BOLD, 18));
        favBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        favBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        favBtn.addActionListener(e -> {
            stall.isFavorite = !stall.isFavorite; 
            updateFavorites(); 
            showStallDetails(stall); 
            filterStalls(); 
        });
        topActionPane.add(favBtn, BorderLayout.EAST);
        
        detailMainPanel.add(topActionPane);
        detailMainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        RoundedImageLabel imagePlaceholder;
        if (stall.image != null) {
            imagePlaceholder = new RoundedImageLabel(stall.image, 40); 
        } else if (appLogoImage != null) {
            imagePlaceholder = new RoundedImageLabel(appLogoImage, 40);
        } else {
            imagePlaceholder = new RoundedImageLabel(null, 40);
        }

        imagePlaceholder.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));
        imagePlaceholder.setPreferredSize(new Dimension(900, 350)); 
        imagePlaceholder.setAlignmentX(Component.LEFT_ALIGNMENT);

        detailMainPanel.add(imagePlaceholder);
        detailMainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JPanel headerPane = new JPanel(new BorderLayout());
        headerPane.setBackground(bgColor);
        headerPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        headerPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel titleLabel = new JLabel(stall.name);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 42)); 
        titleLabel.setForeground(primaryAccent);
        headerPane.add(titleLabel, BorderLayout.WEST);

        JLabel priceBadge = new JLabel("    " + TasteTokLogic.getPriceText(stall.price) + "    ") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TasteTokLogic.getPriceColor(stall.price));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight()); 
                super.paintComponent(g);
                g2.dispose();
            }
        };
        priceBadge.setFont(new Font("SansSerif", Font.BOLD, 26)); 
        priceBadge.setForeground(viewButtonTextColor);
        priceBadge.setOpaque(false); 
        headerPane.add(priceBadge, BorderLayout.EAST);
        
        detailMainPanel.add(headerPane);
        detailMainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JPanel tagsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tagsPanel.setBackground(bgColor);
        tagsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (String cat : stall.categories) {
            tagsPanel.add(new CategoryBadge(cat, TasteTokLogic.getCategoryHex(cat)));
        }
        detailMainPanel.add(tagsPanel);
        detailMainPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        JPanel mapPane = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        mapPane.setBackground(bgColor);
        mapPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JButton mapBtn = new JButton("📍 View Location Map") {
             @Override
             protected void paintComponent(Graphics g) {
                 Graphics2D g2 = (Graphics2D) g.create();
                 g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                 if (getModel().isRollover()) g2.setColor(Color.decode("#c5552f"));
                 else g2.setColor(primaryButtonColor);
                 g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight()); 
                 super.paintComponent(g);
                 g2.dispose();
             }
        };
        mapBtn.setContentAreaFilled(false);
        mapBtn.setForeground(Color.WHITE);
        mapBtn.setBorderPainted(false);
        mapBtn.setFocusPainted(false);
        mapBtn.setFont(new Font("SansSerif", Font.BOLD, 18));
        mapBtn.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22));
        mapBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        mapBtn.addActionListener(e -> showMapView(stall));
        
        mapPane.add(mapBtn);
        detailMainPanel.add(mapPane);
        detailMainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JTextArea descText = new JTextArea(stall.desc);
        descText.setEditable(false);
        descText.setLineWrap(true);
        descText.setWrapStyleWord(true);
        descText.setBackground(bgColor);
        descText.setForeground(textColor);
        descText.setFont(new Font("SansSerif", Font.PLAIN, 22)); 
        descText.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailMainPanel.add(descText);
        detailMainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JLabel popLabel = new JLabel("⭐ Crowd Favorite: " + stall.popular);
        popLabel.setFont(new Font("SansSerif", Font.BOLD, 22)); 
        popLabel.setForeground(actionColor); 
        popLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailMainPanel.add(popLabel);
        detailMainPanel.add(Box.createRigidArea(new Dimension(0, 35)));

        JLabel menuTitle = new JLabel("Full Menu");
        menuTitle.setFont(new Font("SansSerif", Font.BOLD, 28)); 
        menuTitle.setForeground(primaryAccent);
        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailMainPanel.add(menuTitle);
        detailMainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        JPanel menuPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(panelColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30); 
                g2.setColor(hoverColor);
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 30, 30);
                g2.dispose();
            }
        };
        menuPanel.setOpaque(false);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        menuPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (String itemData : stall.items) {
            String[] parts = itemData.split("\\|");
            String itemName = parts[0];
            String itemPrice = parts.length > 1 ? "₱ " + parts[1] : "";

            JPanel itemRow = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Color.decode("#cccccc")); 
                    Stroke dashed = new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{2, 8}, 0);
                    g2.setStroke(dashed);
                    int y = getHeight() - 10; 
                    g2.drawLine(0, y, getWidth(), y);
                    g2.dispose();
                }
            };
            itemRow.setOpaque(false);
            itemRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

            JLabel nameLbl = new JLabel(itemName + "  ");
            nameLbl.setForeground(textColor);
            nameLbl.setFont(new Font("SansSerif", Font.BOLD, 22)); 
            nameLbl.setOpaque(true);
            nameLbl.setBackground(panelColor); 

            JLabel priceLbl = new JLabel("  " + itemPrice);
            priceLbl.setForeground(TasteTokLogic.getPriceColor(stall.price)); 
            priceLbl.setFont(new Font("SansSerif", Font.BOLD, 22)); 
            priceLbl.setOpaque(true);
            priceLbl.setBackground(panelColor);

            itemRow.add(nameLbl, BorderLayout.WEST);
            itemRow.add(priceLbl, BorderLayout.EAST);

            menuPanel.add(itemRow);
            menuPanel.add(Box.createRigidArea(new Dimension(0, 18))); 
        }
        detailMainPanel.add(menuPanel);

        JScrollPane detailScroll = new JScrollPane(detailMainPanel);
        detailScroll.setBorder(null);
        detailScroll.setBackground(bgColor);
        detailScroll.getViewport().setBackground(bgColor);
        detailScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        detailScroll.getVerticalScrollBar().setUnitIncrement(30);
        detailScroll.setName("DETAIL_VIEW");

        for (Component c : centerCardPanel.getComponents()) {
            if ("DETAIL_VIEW".equals(c.getName())) centerCardPanel.remove(c);
        }

        centerCardPanel.add(detailScroll, "DETAIL_VIEW");
        centerCardLayout.show(centerCardPanel, "DETAIL_VIEW");
    }

    // Show a simplified campus map dialog highlighting the selected stall.
    private void showMapView(Stall targetStall) {
        JDialog mapDialog = new JDialog(this, "Location Map - " + targetStall.name, true); 
        mapDialog.setUndecorated(true);
        mapDialog.setSize(900, 700);
        mapDialog.setLocationRelativeTo(this); 
        mapDialog.getContentPane().setBackground(Color.WHITE);

        JPanel mapMainPanel = new JPanel(new BorderLayout(0, 20)); 
        mapMainPanel.setBackground(Color.WHITE);
        mapMainPanel.setBorder(new EmptyBorder(35, 35, 35, 35));

        JPanel topActionPane = new JPanel(new BorderLayout());
        topActionPane.setBackground(Color.WHITE);
        
        JLabel mapTitle = new JLabel("📍 Campus Map (Student Plaza)");
        mapTitle.setFont(new Font("SansSerif", Font.BOLD, 36));
        mapTitle.setForeground(primaryAccent);
        topActionPane.add(mapTitle, BorderLayout.WEST);

        JButton exitBtn = new JButton("✖ CLOSE") {
             @Override
             protected void paintComponent(Graphics g) {
                 Graphics2D g2 = (Graphics2D) g.create();
                 g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                 if (getModel().isRollover()) g2.setColor(Color.decode("#202324"));
                 else g2.setColor(primaryAccent);
                 g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight()); 
                 super.paintComponent(g);
                 g2.dispose();
             }
        };
        exitBtn.setContentAreaFilled(false);
        exitBtn.setForeground(viewButtonTextColor);
        exitBtn.setBorderPainted(false);
        exitBtn.setFocusPainted(false);
        exitBtn.setFont(new Font("SansSerif", Font.BOLD, 18));
        exitBtn.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        exitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        exitBtn.addActionListener(e -> mapDialog.dispose()); 
        topActionPane.add(exitBtn, BorderLayout.EAST);
        
        Point[] initialClick = new Point[1];
        topActionPane.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { initialClick[0] = e.getPoint(); }
        });
        topActionPane.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                if (initialClick[0] != null) {
                    int currentX = mapDialog.getLocation().x;
                    int currentY = mapDialog.getLocation().y;
                    int xMoved = e.getX() - initialClick[0].x;
                    int yMoved = e.getY() - initialClick[0].y;
                    mapDialog.setLocation(currentX + xMoved, currentY + yMoved);
                }
            }
        });
        topActionPane.setCursor(new Cursor(Cursor.MOVE_CURSOR));
        mapMainPanel.add(topActionPane, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(0, 2, 25, 25)); 
        gridPanel.setBackground(Color.WHITE);

        for (int i = 1; i <= 10; i++) { 
            final int currentId = i;
            Stall gridStall = db.stream().filter(s -> s.id == currentId).findFirst().orElse(null);
            
            JPanel cell = new JPanel(new BorderLayout()) {
                 @Override
                 protected void paintComponent(Graphics g) {
                     Graphics2D g2 = (Graphics2D) g.create();
                     g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                     g2.setColor(getBackground());
                     g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                     g2.setColor(currentId == targetStall.id ? actionColor : hoverColor);
                     g2.setStroke(new BasicStroke(currentId == targetStall.id ? 6 : 2));
                     g2.drawRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 30, 30);
                     g2.dispose();
                 }
            };
            cell.setOpaque(false);
            
            if (gridStall != null) {
                if (currentId == targetStall.id) {
                    cell.setBackground(Color.WHITE); 
                    String htmlText = "<html><div style='text-align: center; font-family: SansSerif; padding: 15px;'>"
                                    + "<span style='font-size: 20px; font-weight: bold; color: " + hex(actionColor) + ";'>📍 THE STALL IS HERE</span><br><br>"
                                    + "<b style='font-size: 30px; color: " + hex(textColor) + ";'>" + gridStall.name + "</b></div></html>";
                    cell.add(new JLabel(htmlText, SwingConstants.CENTER), BorderLayout.CENTER);
                } else {
                    cell.setBackground(Color.WHITE); 
                    String htmlText = "<html><div style='text-align: center; font-family: SansSerif; font-size: 22px; color: " + hex(textColor) + ";'>" + gridStall.name + "</div></html>";
                    cell.add(new JLabel(htmlText, SwingConstants.CENTER), BorderLayout.CENTER);
                    
                    cell.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    cell.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseEntered(MouseEvent e) { cell.setBackground(Color.decode("#f4f1ea")); cell.repaint(); }
                        @Override
                        public void mouseExited(MouseEvent e) { cell.setBackground(Color.WHITE); cell.repaint(); }
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            mapDialog.dispose(); 
                            showStallDetails(gridStall); 
                        }
                    });
                }
            } 
            gridPanel.add(cell);
        }
        
        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(Color.WHITE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(35);
        mapMainPanel.add(scrollPane, BorderLayout.CENTER);

        mapDialog.add(mapMainPanel);
        mapDialog.setVisible(true); 
    }

    // Refresh the favorites sidebar to show the current list of favorited stalls.
    // This updates the favorites panel - like refreshing your special toys collection!
    // Gets all stalls marked as favorites and shows them in the favorites sidebar
    private void updateFavorites() {
        List<Stall> favs = db.stream().filter(s -> s.isFavorite).collect(Collectors.toList()); // Get only favorites
        updateSideLists(favs, favoritesPanel, true); // Update the favorites panel
    }

    // Populate the given sidebar panel with stall cards for either recent views or favorites.
    // This refreshes the side panels (recently viewed and favorites) - like updating a shopping list!
    // Takes a list of stalls and creates small cards for each one in the target panel
    private void updateSideLists(List<Stall> list, JPanel targetPanel, boolean isFavorites) {
        targetPanel.removeAll(); // Clear the old content
        for (Stall stall : list) {
            
            // Get the main category color for this stall
            String mainCat = stall.categories.isEmpty() ? "Savory" : stall.categories.get(0);
            Color cardAccent = Color.decode(TasteTokLogic.getCategoryHex(mainCat)); // Get category color
            Color cardHoverBg = new Color(cardAccent.getRed(), cardAccent.getGreen(), cardAccent.getBlue(), 30); // Make it see-through
            
            // Check if this stall is currently being viewed in detail
            boolean isActive = (currentDisplayedStall != null && currentDisplayedStall.id == stall.id);

            // Create a small card for this stall
            JPanel historyItem = new JPanel(new BorderLayout(8, 0)) {
                @Override
                protected void paintComponent(Graphics g) {
                    boolean isHovered = Boolean.TRUE.equals(getClientProperty("hovered")); // Check if mouse is over
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // Smooth edges
                    
                    // Choose background color based on state
                    if (isActive || isHovered) g2.setColor(cardHoverBg); // Highlight if active or hovered
                    else g2.setColor(panelColor); // Normal background
                    
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25); // Draw rounded background 
                    
                    if (isActive || isHovered) {
                        g2.setColor(cardAccent); 
                        g2.setStroke(new BasicStroke(2)); 
                    } else {
                        g2.setColor(Color.decode("#dcdcdc")); 
                        g2.setStroke(new BasicStroke(1)); 
                    }
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 25, 25);
                    g2.dispose();
                }
            }; 
            
            historyItem.putClientProperty("hovered", false);
            historyItem.setOpaque(false);
            Dimension strictSize = new Dimension(320, 85); 
            historyItem.setPreferredSize(strictSize);
            historyItem.setMinimumSize(strictSize);
            historyItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 85)); 
            historyItem.setBorder(new EmptyBorder(12, 16, 12, 16)); 

            JPanel textPanel = new JPanel();
            textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
            textPanel.setOpaque(false);

            JLabel titleLbl = new JLabel(stall.name);
            titleLbl.setFont(new Font("SansSerif", Font.BOLD, 18)); 
            titleLbl.setForeground(Color.decode("#2c3e50")); 
            titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            
            JLabel popLbl = new JLabel(stall.popular);
            popLbl.setFont(new Font("SansSerif", Font.PLAIN, 14)); 
            popLbl.setForeground(Color.decode("#7f8c8d")); 
            popLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

            textPanel.add(titleLbl);
            textPanel.add(Box.createRigidArea(new Dimension(0, 5)));
            textPanel.add(popLbl);
            historyItem.add(textPanel, BorderLayout.CENTER);

            JButton removeBtn = new JButton("×");
            removeBtn.setContentAreaFilled(false);
            removeBtn.setFont(new Font("SansSerif", Font.BOLD, 24)); 
            removeBtn.setForeground(Color.decode("#b0b0b0")); 
            removeBtn.setBorderPainted(false);
            removeBtn.setFocusPainted(false);
            removeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            removeBtn.setBorder(new EmptyBorder(0, 5, 0, 5));
            
            removeBtn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { removeBtn.setForeground(favoriteRedColor); } 
                public void mouseExited(MouseEvent e) { removeBtn.setForeground(Color.decode("#b0b0b0")); }
            });

            removeBtn.addActionListener(e -> {
                String listName = isFavorites ? "Favorites" : "Recently Viewed";
                int result = JOptionPane.showConfirmDialog(
                    targetPanel,
                    "Remove '" + stall.name + "' from " + listName + "?",
                    "Confirm Removal",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
                );
                
                if (result == JOptionPane.YES_OPTION) {
                    if (isFavorites) {
                        stall.isFavorite = false; 
                        updateFavorites(); 
                        filterStalls(); 
                        if (currentDisplayedStall != null && currentDisplayedStall.id == stall.id) showStallDetails(stall); 
                    } else {
                        recentlyViewed.remove(stall);
                        updateSideLists(recentlyViewed, recentlyViewedPanel, false);
                    }
                }
            });

            JPanel btnWrapper = new JPanel(new GridBagLayout());
            btnWrapper.setOpaque(false);
            btnWrapper.add(removeBtn);
            historyItem.add(btnWrapper, BorderLayout.EAST);

            MouseAdapter cardHoverAdapter = new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { 
                    historyItem.putClientProperty("hovered", true); 
                    historyItem.repaint(); 
                }
                @Override
                public void mouseExited(MouseEvent e) { 
                    historyItem.putClientProperty("hovered", false); 
                    historyItem.repaint(); 
                }
                @Override
                public void mousePressed(MouseEvent e) {
                    showStallDetails(stall);
                }
            };
            
            historyItem.addMouseListener(cardHoverAdapter);
            textPanel.addMouseListener(cardHoverAdapter);
            titleLbl.addMouseListener(cardHoverAdapter);
            popLbl.addMouseListener(cardHoverAdapter);
            
            historyItem.setCursor(new Cursor(Cursor.HAND_CURSOR));
            textPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            titleLbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
            popLbl.setCursor(new Cursor(Cursor.HAND_CURSOR));

            JPanel spacingWrapper = new JPanel(new BorderLayout());
            spacingWrapper.setOpaque(false);
            spacingWrapper.setBorder(new EmptyBorder(0, 0, 15, 0)); 
            spacingWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100)); 
            spacingWrapper.add(historyItem, BorderLayout.CENTER);

            targetPanel.add(spacingWrapper);
        }
        
        targetPanel.add(Box.createVerticalGlue()); 
        targetPanel.revalidate();
        targetPanel.repaint();
    }

    // Apply active filters and update the stall grid accordingly.
    // This is the smart filter that decides which stalls to show - like a bouncer at a party!
    // Checks all the filter buttons and only lets through stalls that match ALL the criteria
    private void filterStalls() {
        boolean isFavsOnly = showFavoritesCheck.isSelected(); // Are we only showing favorites?

        // Collect which food types are selected
        List<String> selectedCravings = new ArrayList<>();
        if (savoryCheck.isSelected()) selectedCravings.add("Savory");
        if (sweetCheck.isSelected()) selectedCravings.add("Sweet");
        if (spicyCheck.isSelected()) selectedCravings.add("Spicy");
        if (drinksCheck.isSelected()) selectedCravings.add("Drinks");
        if (riceMealsCheck.isSelected()) selectedCravings.add("Rice Meals");

        // Collect which price ranges are selected
        List<String> selectedPrices = new ArrayList<>();
        if (budgetCheck.isSelected()) selectedPrices.add("B"); // Budget
        if (midCheck.isSelected()) selectedPrices.add("M"); // Medium
        if (premiumCheck.isSelected()) selectedPrices.add("P"); // Premium

        // Filter the stalls using fancy stream operations (like a smart filter machine)
        List<Stall> filtered = db.stream()
                .filter(stall -> !isFavsOnly || stall.isFavorite) // If favs-only is on, only favorites pass
                .filter(stall -> selectedCravings.isEmpty() || selectedCravings.stream().anyMatch(craving -> stall.categories.contains(craving))) // Must match at least one selected craving
                .filter(stall -> selectedPrices.isEmpty() || selectedPrices.contains(stall.price)) // Must match selected price range
                .sorted(Comparator.comparing((Stall stall) -> !stall.isFavorite).thenComparingInt(stall -> stall.id)) // Favorites first, then by ID
                .collect(Collectors.toList()); // Put results in a list

        if (matchStatusLabel != null) {
            matchStatusLabel.setText("<html><font color='" + hex(actionColor) + "'><b>" + filtered.size() + "</b></font> stalls match your cravings</html>");
        }

        displayStalls(filtered);
    }

    // This is where our app starts running - like pressing the "ON" button!
    // It sets up the app to look nice and then shows the main window
    public static void main(String[] args) {
        // If something goes wrong anywhere in the app, show a nice error message
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            JOptionPane.showMessageDialog(null, 
                "An unexpected error occurred in TasteTok.\n" + e.getMessage(), 
                "System Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace(); // Also print to console for developers
        });

        try {
            // Make the app look like it belongs on this computer (Windows/Mac/Linux style)
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            // Make the scroll bars match our color scheme
            UIManager.put("ScrollBar.thumb", new javax.swing.plaf.ColorUIResource(Color.decode("#d66841")));
            UIManager.put("ScrollBar.track", new javax.swing.plaf.ColorUIResource(Color.decode("#f4f1ea")));
            UIManager.put("ScrollBar.thumbDarkShadow", new javax.swing.plaf.ColorUIResource(Color.decode("#d66841")));
            UIManager.put("ScrollBar.thumbHighlight", new javax.swing.plaf.ColorUIResource(Color.decode("#e08660")));
            UIManager.put("ScrollBar.thumbShadow", new javax.swing.plaf.ColorUIResource(Color.decode("#b8552f")));
        } catch (Exception e) {
            e.printStackTrace(); // If look and feel fails, just print error
        }
        
        // Start the app on the special Swing thread (like the main road for UI updates)
        SwingUtilities.invokeLater(() -> new TasteTokUI().setVisible(true));
    }
}