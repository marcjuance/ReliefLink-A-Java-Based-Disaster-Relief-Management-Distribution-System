package relieflink.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.*;
import java.io.File;
import java.util.*;
import java.util.List;
import relieflink.model.*;
import relieflink.service.MasterlistConverter;
import relieflink.service.Store;

/** * ReliefLink: A Java-Based Disaster Relief Management Distribution System*/
public class ReliefLinkApp {
    public static final String APP_TITLE = "ReliefLink: A Java-Based Disaster Relief Management Distribution System";
    final Store store = Store.create();
    JFrame frame;

    // Browser navigation & state
    private final java.util.Stack<String> backStack = new java.util.Stack<>();
    private final java.util.Stack<String> forwardStack = new java.util.Stack<>();
    private static final String PORTAL_URL = "https://relieflink.local";
    private String currentUrl = PORTAL_URL + "/bulletin";
    private String activeTabId = "bulletin";

    // Browser Chrome Components
    private JTextField addressBar;
    private JButton backBtn, forwardBtn, reloadBtn, homeBtn;
    private JButton undoBtn, redoBtn;
    private JPanel tabStripPanel;
    private JPanel browserViewport;

    // Search state (Linear Search)
    private String searchKeyword = "";
    private String searchStatusFilter = "ALL";
    private String searchPurokFilter = "ALL";
    private boolean isCardView = true;

    // 60/30/10 palette: dominant ivory, secondary slate, restrained amber accent.
    final Color dominantBg = new Color(247, 249, 252);
    final Color secondaryBg = new Color(222, 231, 240);
    final Color accentColor = new Color(160, 95, 18);
    final Color accentSoft = new Color(248, 239, 222);
    final Color panelTint = new Color(235, 241, 247);
    final Color borderColor = new Color(199, 210, 221);
    final Color chromeBg = secondaryBg;
    final Color tabActiveBg = Color.WHITE;
    final Color tabInactiveBg = secondaryBg;
    final Color brandNavy = new Color(23, 47, 74);
    final Color brandGold = new Color(231, 187, 104);
    final Color surfaceBg = dominantBg;
    final Color textDark = new Color(30, 41, 59);
    final Color textMuted = new Color(100, 116, 139);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ReliefLinkApp().start());
    }

    private void start() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) break;
            }
        } catch (Exception ignored) {}

        UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", new Font("Segoe UI", Font.BOLD, 12));
        UIManager.put("ToolTip.font", new Font("Segoe UI", Font.PLAIN, 12));

        frame = new JFrame(APP_TITLE);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(800, 600));
        frame.setSize(1220, 820);
        frame.setLocationRelativeTo(null);

        buildBrowserWindow();
        frame.setVisible(true);

        navigateTo(PORTAL_URL + "/bulletin", false);
    }

    private void buildBrowserWindow() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(chromeBg);

        // 1. Browser Chrome
        JPanel topChrome = new JPanel(new BorderLayout());
        topChrome.setBackground(chromeBg);

        // Tab strip
        tabStripPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        tabStripPanel.setBackground(secondaryBg);
        tabStripPanel.setBorder(new EmptyBorder(4, 8, 0, 8));
        updateTabs();
        topChrome.add(tabStripPanel, BorderLayout.NORTH);

        // Navigation controls bar (Back, Forward, Refresh, Omnibox/URL, Undo/Redo)
        JPanel navBar = new JPanel(new BorderLayout(8, 0));
        navBar.setBackground(secondaryBg);
        navBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor),
                new EmptyBorder(6, 10, 6, 10)
        ));

        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        navButtons.setOpaque(false);

        backBtn = iconButton("◀", "Go Back");
        forwardBtn = iconButton("▶", "Go Forward");
        reloadBtn = iconButton("🔄", "Reload this page");
        homeBtn = iconButton("🏠", "Home (Barangay Bulletin)");

        backBtn.addActionListener(e -> goBack());
        forwardBtn.addActionListener(e -> goForward());
        reloadBtn.addActionListener(e -> reloadPage());
        homeBtn.addActionListener(e -> navigateTo(PORTAL_URL + "/bulletin", true));

        navButtons.add(backBtn);
        navButtons.add(forwardBtn);
        navButtons.add(reloadBtn);
        navButtons.add(homeBtn);
        navBar.add(navButtons, BorderLayout.WEST);

        // Address Bar / Omnibox
        JPanel addressContainer = new JPanel(new BorderLayout(6, 0));
        addressContainer.setBackground(secondaryBg);
        addressContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        JLabel lockLabel = new JLabel("🔒 Secure | ");
        lockLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lockLabel.setForeground(new Color(22, 101, 52));

        addressBar = new JTextField(currentUrl);
        addressBar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        addressBar.setBorder(null);
        addressBar.setOpaque(false);
        addressBar.setForeground(textDark);
        addressBar.addActionListener(e -> {
            String typed = addressBar.getText().trim();
            if (!typed.isEmpty()) {
                if (!typed.startsWith("http://") && !typed.startsWith("https://")) {
                    typed = "https://" + typed;
                }
                navigateTo(typed, true);
            }
        });

        JButton starBtn = new JButton("⭐");
        starBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        starBtn.setBorderPainted(false);
        starBtn.setContentAreaFilled(false);
        starBtn.setFocusPainted(false);
        starBtn.setToolTipText("Bookmark this portal");
        starBtn.addActionListener(e -> JOptionPane.showMessageDialog(frame, "Bookmarked: " + currentUrl, "Bookmarked", JOptionPane.INFORMATION_MESSAGE));

        addressContainer.add(lockLabel, BorderLayout.WEST);
        addressContainer.add(addressBar, BorderLayout.CENTER);
        addressContainer.add(starBtn, BorderLayout.EAST);
        navBar.add(addressContainer, BorderLayout.CENTER);

        // Right tools: Undo, Redo, and CSV/TSV importer
        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightBar.setOpaque(false);

        undoBtn = new JButton("↩️ Undo (" + store.undoStack.size() + ")");
        undoBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        undoBtn.setToolTipText("Undo last Admin status intervention (Stack LIFO)");
        undoBtn.setEnabled(store.undoStack.size() > 0);
        undoBtn.addActionListener(e -> handleUndo());
        rightBar.add(undoBtn);

        redoBtn = new JButton("↪️ Redo (" + store.redoStack.size() + ")");
        redoBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        redoBtn.setToolTipText("Redo last undone status action");
        redoBtn.setEnabled(store.redoStack.size() > 0);
        redoBtn.addActionListener(e -> handleRedo());
        rightBar.add(redoBtn);

        JButton masterlistImportBtn = new JButton("📁 Import CSV/TSV");
        styleAccentButton(masterlistImportBtn);
        masterlistImportBtn.setToolTipText("Import a CSV or TSV resident masterlist");
        masterlistImportBtn.addActionListener(e -> showMasterlistImportDialog());
        rightBar.add(masterlistImportBtn);

        navBar.add(rightBar, BorderLayout.EAST);
        topChrome.add(navBar, BorderLayout.CENTER);

        // Bookmarks Bar
        JPanel bookmarkBar = new JPanel(new BorderLayout());
        bookmarkBar.setBackground(dominantBg);
        bookmarkBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor));

        JPanel bookmarks = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        bookmarks.setOpaque(false);
        bookmarks.add(bookmarkLink("📢 Announcements", PORTAL_URL + "/bulletin"));
        bookmarks.add(bookmarkLink("🔍 Search Status", PORTAL_URL + "/search"));
        bookmarks.add(bookmarkLink("📋 Masterlist", PORTAL_URL + "/masterlist"));
        bookmarks.add(bookmarkLink("📜 Guidelines", PORTAL_URL + "/guidelines"));
        bookmarks.add(bookmarkLink("⚙️ Admin Center", PORTAL_URL + "/admin-status"));

        bookmarkBar.add(bookmarks, BorderLayout.WEST);
        topChrome.add(bookmarkBar, BorderLayout.SOUTH);

        root.add(topChrome, BorderLayout.NORTH);

        // 2. Viewport
        browserViewport = new JPanel(new BorderLayout());
        browserViewport.setBackground(surfaceBg);
        root.add(browserViewport, BorderLayout.CENTER);

        frame.setContentPane(root);
    }

    private void updateTabs() {
        tabStripPanel.removeAll();
        tabStripPanel.add(createTab("📢 Announcements", "bulletin", PORTAL_URL + "/bulletin"));
        tabStripPanel.add(createTab("🔍 Search Status", "search", PORTAL_URL + "/search"));
        tabStripPanel.add(createTab("📋 Masterlist", "masterlist", PORTAL_URL + "/masterlist"));
        tabStripPanel.add(createTab("📜 Guidelines", "guidelines", PORTAL_URL + "/guidelines"));
        tabStripPanel.revalidate();
        tabStripPanel.repaint();
    }

    private JPanel createTab(String label, String id, String url) {
        boolean isActive = activeTabId.equals(id);
        JPanel tab = new JPanel(new BorderLayout(6, 0));
        tab.setBackground(isActive ? tabActiveBg : tabInactiveBg);
        tab.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tab.setBorder(BorderFactory.createCompoundBorder(
                isActive
                        ? BorderFactory.createMatteBorder(2, 1, 0, 1, accentColor)
                        : BorderFactory.createLineBorder(borderColor, 1),
                new EmptyBorder(6, 14, 6, 14)
        ));

        JLabel text = new JLabel(label);
        text.setFont(new Font("Segoe UI", isActive ? Font.BOLD : Font.PLAIN, 12));
        text.setForeground(isActive ? brandNavy : textMuted);
        tab.add(text, BorderLayout.CENTER);

        tab.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                navigateTo(url, true);
            }
        });
        return tab;
    }

    private JButton bookmarkLink(String text, String url) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        b.setForeground(new Color(30, 41, 59));
        b.setContentAreaFilled(false);
        b.setBorder(new EmptyBorder(2, 6, 2, 6));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> navigateTo(url, true));
        return b;
    }

    private JButton iconButton(String symbol, String tooltip) {
        JButton b = new JButton(symbol);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setToolTipText(tooltip);
        b.setPreferredSize(new Dimension(32, 28));
        b.setFocusPainted(false);
        b.setBackground(Color.WHITE);
        b.setBorder(BorderFactory.createLineBorder(borderColor));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void styleAccentButton(JButton b) {
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(Color.WHITE);
        b.setBackground(accentColor);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(128, 75, 12)),
                new EmptyBorder(5, 12, 5, 12)
        ));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public void navigateTo(String url, boolean recordHistory) {
        if (recordHistory && currentUrl != null && !currentUrl.equals(url)) {
            backStack.push(currentUrl);
            forwardStack.clear();
        }
        currentUrl = url;
        addressBar.setText(url);
        backBtn.setEnabled(!backStack.isEmpty());
        forwardBtn.setEnabled(!forwardStack.isEmpty());
        updateUndoRedoButtons();

        String path = url.toLowerCase();
        if (path.contains("/search")) {
            activeTabId = "search";
            if (url.contains("?q=")) {
                int idx = url.indexOf("?q=");
                String query = url.substring(idx + 3);
                try {
                    searchKeyword = java.net.URLDecoder.decode(query, "UTF-8");
                } catch (Exception ex) {
                    searchKeyword = query;
                }
            }
            renderSearchPage();
        } else if (path.contains("/masterlist") || path.contains("/beneficiaries")) {
            activeTabId = "masterlist";
            renderMasterlistPage();
        } else if (path.contains("/guidelines") || path.contains("/faq")) {
            activeTabId = "guidelines";
            renderGuidelinesPage();
        } else if (path.contains("/admin-status")) {
            activeTabId = "masterlist";
            renderMasterlistPage();
            showAdminInterveneDialog(null);
        } else {
            activeTabId = "bulletin";
            renderBulletinPage();
        }

        updateTabs();
    }

    private void goBack() {
        if (!backStack.isEmpty()) {
            forwardStack.push(currentUrl);
            String previous = backStack.pop();
            navigateTo(previous, false);
        }
    }

    private void goForward() {
        if (!forwardStack.isEmpty()) {
            backStack.push(currentUrl);
            String next = forwardStack.pop();
            navigateTo(next, false);
        }
    }

    private void reloadPage() {
        navigateTo(currentUrl, false);
    }

    private void updateUndoRedoButtons() {
        if (undoBtn != null) {
            undoBtn.setText("↩️ Undo (" + store.undoStack.size() + ")");
            undoBtn.setEnabled(store.undoStack.size() > 0);
        }
        if (redoBtn != null) {
            redoBtn.setText("↪️ Redo (" + store.redoStack.size() + ")");
            redoBtn.setEnabled(store.redoStack.size() > 0);
        }
    }

    private void handleUndo() {
        StatusAction action = store.undoStatusChange();
        if (action != null) {
            JOptionPane.showMessageDialog(frame,
                    "Undo Successful!\n" + action.description()
                            + "\nReverted to: [" + action.oldStatus() + "]",
                    "Undo Status Change",
                    JOptionPane.INFORMATION_MESSAGE);
            reloadPage();
        }
    }

    private void handleRedo() {
        StatusAction action = store.redoStatusChange();
        if (action != null) {
            JOptionPane.showMessageDialog(frame,
                    "Redo Successful!\n" + action.description()
                            + "\nRestored to: [" + action.newStatus() + "]",
                    "Redo Status Change",
                    JOptionPane.INFORMATION_MESSAGE);
            reloadPage();
        }
    }

    // ==========================================
    // PAGE 1: 📢 BARANGAY BULLETIN & ANNOUNCEMENTS
    // ==========================================
    private void renderBulletinPage() {
        browserViewport.removeAll();

        JPanel page = new ScrollablePage();
        page.setBackground(surfaceBg);

        JPanel inner = page;
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(surfaceBg);
        inner.setMinimumSize(new Dimension(0, 0));
        inner.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        inner.setAlignmentX(Component.LEFT_ALIGNMENT);

        inner.add(createOfficialHeaderBanner());

        // Advisory Ribbon
        JPanel alertRibbon = new JPanel(new BorderLayout());
        alertRibbon.setBackground(new Color(254, 242, 242));
        alertRibbon.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(254, 202, 202)),
                new EmptyBorder(10, 24, 10, 24)
        ));
        alertRibbon.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        JLabel alertText = new JLabel("🚨 Relief Goods Distribution (Phase 2) is active at " + store.DISTRIBUTION_VENUE + ".");
        alertText.setFont(new Font("Segoe UI", Font.BOLD, 13));
        alertText.setForeground(new Color(153, 27, 27));
        alertRibbon.add(alertText, BorderLayout.CENTER);
        inner.add(alertRibbon);

        // Body content
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(surfaceBg);
        body.setBorder(new EmptyBorder(20, 28, 30, 28));
        body.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.setMinimumSize(new Dimension(0, 0));
        body.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // Quick Search Hero Box
        JPanel searchHero = new JPanel(new BorderLayout(0, 10));
        searchHero.setBackground(panelTint);
        searchHero.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1, true),
                new EmptyBorder(20, 24, 20, 24)
        ));
        searchHero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        JPanel heroTextPanel = new JPanel();
        heroTextPanel.setLayout(new BoxLayout(heroTextPanel, BoxLayout.Y_AXIS));
        heroTextPanel.setOpaque(false);

        JLabel heroTitle = new JLabel("🔍 Verify Your Relief Goods Status");
        heroTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heroTitle.setForeground(brandNavy);
        heroTextPanel.add(heroTitle);
        heroTextPanel.add(Box.createVerticalStrut(4));

        JLabel heroSubtitle = new JLabel("Search your name to check your assigned relief items, purok allocation, and distribution status.");
        heroSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        heroSubtitle.setForeground(textMuted);
        heroTextPanel.add(heroSubtitle);

        searchHero.add(heroTextPanel, BorderLayout.NORTH);

        JPanel heroInputRow = new JPanel(new BorderLayout(10, 0));
        heroInputRow.setOpaque(false);

        JTextField quickInput = new JTextField();
        quickInput.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        quickInput.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                new EmptyBorder(6, 10, 6, 10)
        ));

        JButton heroSearchBtn = new JButton("Search");
        styleAccentButton(heroSearchBtn);
        heroSearchBtn.setPreferredSize(new Dimension(100, 36));
        heroSearchBtn.addActionListener(e -> {
            String q = quickInput.getText().trim();
            navigateTo(PORTAL_URL + "/search" + (q.isEmpty() ? "" : "?q=" + q), true);
        });
        quickInput.addActionListener(e -> heroSearchBtn.doClick());

        heroInputRow.add(quickInput, BorderLayout.CENTER);
        heroInputRow.add(heroSearchBtn, BorderLayout.EAST);

        searchHero.add(heroInputRow, BorderLayout.CENTER);

        body.add(searchHero);
        body.add(Box.createVerticalStrut(18));

        // Statistics Chips
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 14, 14));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        int totalFamilies = store.families.size();
        int readyCount = 0;
        int claimedCount = 0;
        int scheduledCount = 0;

        for (Family f : store.families.traverse()) {
            if ("Ready for Claim".equalsIgnoreCase(f.status)) readyCount++;
            else if ("Claimed".equalsIgnoreCase(f.status)) claimedCount++;
            else if ("Scheduled".equalsIgnoreCase(f.status)) scheduledCount++;
        }

        statsRow.add(createStatCard("Masterlist", String.valueOf(totalFamilies), new Color(30, 41, 59), store.BARANGAY_NAME));
        statsRow.add(createStatCard("Ready for Pickup", String.valueOf(readyCount), new Color(22, 101, 52), "Allocated Packs"));
        statsRow.add(createStatCard("Claimed", String.valueOf(claimedCount), new Color(30, 64, 175), "Distributed"));
        statsRow.add(createStatCard("Scheduled", String.valueOf(scheduledCount), new Color(180, 83, 9), "Next Batch"));

        body.add(statsRow);
        body.add(Box.createVerticalStrut(22));

        // Announcements
        JLabel annTitle = new JLabel("📢 Official Advisories & Guidelines");
        annTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        annTitle.setForeground(brandNavy);
        annTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(annTitle);
        body.add(Box.createVerticalStrut(12));

        for (Announcement a : store.announcements.traverse()) {
            JPanel card = createAnnouncementCard(a);
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
            body.add(card);
            body.add(Box.createVerticalStrut(12));
        }

        inner.add(body);

        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        fitContentWidth(scroll, inner, body);
        browserViewport.add(scroll, BorderLayout.CENTER);
        browserViewport.revalidate();
        browserViewport.repaint();
    }

    private JPanel createStatCard(String title, String val, Color valColor, String subtitle) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(panelTint);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel titleLbl = new JLabel(title.toUpperCase());
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLbl.setForeground(textMuted);

        JLabel valLbl = new JLabel(val);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valLbl.setForeground(valColor);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subLbl.setForeground(new Color(148, 163, 184));

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valLbl, BorderLayout.CENTER);
        card.add(subLbl, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createAnnouncementCard(Announcement a) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(panelTint);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1, true),
                new EmptyBorder(16, 20, 16, 20)
        ));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel tag = new JLabel("  " + a.category + "  ");
        tag.setFont(new Font("Segoe UI", Font.BOLD, 10));
        tag.setOpaque(true);

        if ("URGENT".equalsIgnoreCase(a.urgency)) {
            tag.setBackground(new Color(254, 226, 226));
            tag.setForeground(new Color(185, 28, 28));
        } else if ("IMPORTANT".equalsIgnoreCase(a.urgency)) {
            tag.setBackground(new Color(219, 234, 254));
            tag.setForeground(new Color(29, 78, 216));
        } else if ("NOTICE".equalsIgnoreCase(a.urgency)) {
            tag.setBackground(new Color(254, 243, 199));
            tag.setForeground(new Color(180, 83, 9));
        } else {
            tag.setBackground(new Color(220, 252, 231));
            tag.setForeground(new Color(21, 128, 61));
        }

        JLabel dateLbl = new JLabel(a.date);
        dateLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLbl.setForeground(textMuted);

        topRow.add(tag, BorderLayout.WEST);
        topRow.add(dateLbl, BorderLayout.EAST);

        JLabel titleLbl = new JLabel(a.title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLbl.setForeground(textDark);

        JTextArea bodyArea = new JTextArea(a.content);
        bodyArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        bodyArea.setForeground(new Color(51, 65, 85));
        bodyArea.setLineWrap(true);
        bodyArea.setWrapStyleWord(true);
        bodyArea.setRows(Math.max(2, (a.content.length() + 114) / 115));
        bodyArea.setEditable(false);
        bodyArea.setOpaque(false);
        bodyArea.setBorder(new EmptyBorder(4, 0, 4, 0));

        card.add(topRow, BorderLayout.NORTH);

        JPanel mid = new JPanel(new BorderLayout(0, 6));
        mid.setOpaque(false);
        mid.add(titleLbl, BorderLayout.NORTH);
        mid.add(bodyArea, BorderLayout.CENTER);
        card.add(mid, BorderLayout.CENTER);

        return card;
    }

    // ========================================================
    // PAGE 2: 🔍 RESIDENT AYUDA SEARCH (LINEAR SEARCH IN ACTION)
    // ========================================================
    private void renderSearchPage() {
        browserViewport.removeAll();

        JPanel page = new ScrollablePage();
        page.setBackground(surfaceBg);

        JPanel inner = page;
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(surfaceBg);

        inner.add(createOfficialHeaderBanner());

        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(surfaceBg);
        container.setBorder(new EmptyBorder(20, 28, 30, 28));
        container.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.setMinimumSize(new Dimension(0, 0));
        container.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        container.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.setMinimumSize(new Dimension(0, 0));
        container.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // Search Control Panel
        JPanel searchBox = new JPanel(new BorderLayout(0, 14));
        searchBox.setBackground(panelTint);
        searchBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1, true),
                new EmptyBorder(20, 24, 20, 24)
        ));
        searchBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JPanel headerPart = new JPanel();
        headerPart.setLayout(new BoxLayout(headerPart, BoxLayout.Y_AXIS));
        headerPart.setOpaque(false);
        JLabel sTitle = new JLabel("🔍 Resident Relief Status Search");
        sTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sTitle.setForeground(brandNavy);

        JLabel sDesc = new JLabel("Search by name to view your assigned relief items and distribution status.");
        sDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sDesc.setForeground(textMuted);
        headerPart.add(sTitle);
        headerPart.add(Box.createVerticalStrut(4));
        headerPart.add(sDesc);
        searchBox.add(headerPart, BorderLayout.NORTH);

        // Keep all search controls on one compact, aligned row.
        JPanel inputsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        inputsRow.setOpaque(false);

        JLabel searchIcon = new JLabel("Name / ID:");
        searchIcon.setFont(new Font("Segoe UI", Font.BOLD, 12));
        searchIcon.setForeground(textDark);
        inputsRow.add(searchIcon);

        JTextField searchField = new JTextField(searchKeyword);
        searchField.setPreferredSize(new Dimension(138, 34));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                new EmptyBorder(4, 10, 4, 10)
        ));
        inputsRow.add(searchField);

        // Status filter
        JLabel statusLbl = new JLabel("Status:");
        statusLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusLbl.setForeground(textDark);
        inputsRow.add(statusLbl);

        JComboBox<String> statusCombo = new JComboBox<>(new String[]{
                "ALL STATUSES", "Ready for Claim", "Claimed", "Scheduled", "Pending Verification"
        });
        statusCombo.setPreferredSize(new Dimension(125, 34));
        statusCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusCombo.setSelectedItem(searchStatusFilter.equals("ALL") ? "ALL STATUSES" : searchStatusFilter);
        inputsRow.add(statusCombo);

        // Purok filter
        JLabel purokLbl = new JLabel("Purok:");
        purokLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        purokLbl.setForeground(textDark);
        inputsRow.add(purokLbl);

        String[] purokOptions = new String[store.barangayConfig.puroks().size() + 1];
        purokOptions[0] = "ALL PUROKS";
        for (int i = 0; i < store.barangayConfig.puroks().size(); i++) {
            purokOptions[i + 1] = store.barangayConfig.puroks().get(i);
        }
        JComboBox<String> purokCombo = new JComboBox<>(purokOptions);
        purokCombo.setPreferredSize(new Dimension(105, 34));
        purokCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        purokCombo.setSelectedItem(searchPurokFilter.equals("ALL") ? "ALL PUROKS" : searchPurokFilter);
        inputsRow.add(purokCombo);

        JButton executeSearch = new JButton("Search");
        styleAccentButton(executeSearch);
        executeSearch.setPreferredSize(new Dimension(70, 34));
        inputsRow.add(executeSearch);

        JButton resetBtn = new JButton("Reset");
        resetBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        resetBtn.setPreferredSize(new Dimension(52, 34));
        resetBtn.setBackground(secondaryBg);
        resetBtn.setBorder(BorderFactory.createLineBorder(borderColor));
        inputsRow.add(resetBtn);

        searchBox.add(inputsRow, BorderLayout.CENTER);
        container.add(searchBox);
        container.add(Box.createVerticalStrut(18));

        // EXECUTE LINEAR SEARCH ALGORITHM over SinglyLinkedList
        List<Family> results = store.linearSearchMultiCriteria(searchKeyword, searchStatusFilter, searchPurokFilter);

        // Results bar & view switch
        JPanel resultsBar = new JPanel(new BorderLayout());
        resultsBar.setOpaque(false);
        resultsBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        String resultText = "Search Result: " + results.size() + " record" + (results.size() == 1 ? "" : "s") + " found out of " + store.families.size() + " total residents";
        if (!searchKeyword.isBlank()) {
            resultText += " for \"" + searchKeyword + "\"";
        }
        JLabel resultCountLbl = new JLabel(resultText);
        resultCountLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        resultCountLbl.setForeground(brandNavy);
        resultsBar.add(resultCountLbl, BorderLayout.WEST);

        JPanel viewSwitch = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        viewSwitch.setOpaque(false);

        JButton cardViewBtn = new JButton("🃏 Card View");
        JButton tableViewBtn = new JButton("📊 Table View");

        styleToggleBtn(cardViewBtn, isCardView);
        styleToggleBtn(tableViewBtn, !isCardView);

        cardViewBtn.addActionListener(e -> { isCardView = true; renderSearchPage(); });
        tableViewBtn.addActionListener(e -> { isCardView = false; renderSearchPage(); });

        viewSwitch.add(cardViewBtn);
        viewSwitch.add(tableViewBtn);
        resultsBar.add(viewSwitch, BorderLayout.EAST);

        container.add(resultsBar);
        container.add(Box.createVerticalStrut(14));

        Runnable doSearch = () -> {
            searchKeyword = searchField.getText().trim();
            String selStatus = (String) statusCombo.getSelectedItem();
            searchStatusFilter = "ALL STATUSES".equals(selStatus) ? "ALL" : selStatus;
            String selPurok = (String) purokCombo.getSelectedItem();
            searchPurokFilter = "ALL PUROKS".equals(selPurok) ? "ALL" : selPurok;

            String queryUrl = PORTAL_URL + "/search" + (searchKeyword.isEmpty() ? "" : "?q=" + searchKeyword);
            currentUrl = queryUrl;
            addressBar.setText(queryUrl);
            renderSearchPage();
        };

        executeSearch.addActionListener(e -> doSearch.run());
        searchField.addActionListener(e -> doSearch.run());
        purokCombo.addActionListener(e -> doSearch.run());
        resetBtn.addActionListener(e -> {
            searchKeyword = "";
            searchStatusFilter = "ALL";
            searchPurokFilter = "ALL";
            currentUrl = PORTAL_URL + "/search";
            addressBar.setText(currentUrl);
            renderSearchPage();
        });

        // Results Display
        if (results.isEmpty()) {
            JPanel noResults = new JPanel(new BorderLayout(0, 10));
            noResults.setBackground(panelTint);
            noResults.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1, true),
                new EmptyBorder(35, 20, 35, 20)
            ));
            noResults.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
            JLabel emptyIcon = new JLabel("🔎 No Resident Found", SwingConstants.CENTER);
            emptyIcon.setFont(new Font("Segoe UI", Font.BOLD, 16));
            emptyIcon.setForeground(textDark);

            JLabel emptyHelp = new JLabel("<html><center>No beneficiary records match the query <b>\"" + searchKeyword + "\"</b> in " + store.BARANGAY_NAME + ".<br>"
                    + "You can import an updated CSV or TSV masterlist using the button at the top.</center></html>", SwingConstants.CENTER);
            emptyHelp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            emptyHelp.setForeground(textMuted);

            noResults.add(emptyIcon, BorderLayout.NORTH);
            noResults.add(emptyHelp, BorderLayout.CENTER);
            container.add(noResults);
        } else {
            if (isCardView) {
                for (Family f : results) {
                    JPanel card = createResidentCard(f);
                    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
                    container.add(card);
                    container.add(Box.createVerticalStrut(14));
                }
            } else {
                container.add(createResultsTable(results));
            }
        }

        inner.add(container);

        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        fitContentWidth(scroll, inner, container);
        browserViewport.add(scroll, BorderLayout.CENTER);
        browserViewport.revalidate();
        browserViewport.repaint();
    }

    private void styleToggleBtn(JButton btn, boolean active) {
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setFocusPainted(false);
        btn.setBackground(active ? accentColor : Color.WHITE);
        btn.setForeground(active ? Color.WHITE : textDark);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                new EmptyBorder(4, 12, 4, 12)
        ));
    }

    // High-visibility Resident Ayuda Record Card
    private JPanel createResidentCard(Family f) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(panelTint);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1, true),
                new EmptyBorder(18, 22, 18, 22)
        ));

        // Header: Name, Family ID, Household count, Status Pill
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel nameArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        nameArea.setOpaque(false);

        JLabel nameLbl = new JLabel(f.head);
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 17));
        nameLbl.setForeground(brandNavy);

        JLabel idBadge = new JLabel(" " + f.id + " ");
        idBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        idBadge.setOpaque(true);
        idBadge.setBackground(secondaryBg);
        idBadge.setForeground(new Color(71, 85, 105));
        idBadge.setBorder(BorderFactory.createLineBorder(borderColor));

        JLabel membersBadge = new JLabel(" 👨‍👩‍👧‍👦 " + f.members + " Members ");
        membersBadge.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        membersBadge.setOpaque(true);
        membersBadge.setBackground(secondaryBg);
        membersBadge.setForeground(new Color(71, 85, 105));

        nameArea.add(nameLbl);
        nameArea.add(idBadge);
        nameArea.add(membersBadge);

        JLabel statusPill = createStatusPill(f.status);

        top.add(nameArea, BorderLayout.WEST);
        top.add(statusPill, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        // Center Details
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        JPanel infoGrid = new JPanel(new GridLayout(1, 2, 14, 4));
        infoGrid.setOpaque(false);

        JLabel locLbl = new JLabel("📍 Location: " + f.barangay);
        locLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        locLbl.setForeground(textDark);

        JLabel centerLbl = new JLabel("🏢 Distribution Venue: " + f.center);
        centerLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        centerLbl.setForeground(textDark);

        infoGrid.add(locLbl);
        infoGrid.add(centerLbl);
        centerPanel.add(infoGrid);
        centerPanel.add(Box.createVerticalStrut(10));

        // High-Visibility ITEMS DUE Box
        JPanel itemsBox = new JPanel(new BorderLayout(8, 6));
        itemsBox.setBackground(panelTint);
        itemsBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1, true),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel itemsHeader = new JLabel("📦 ALLOCATED RELIEF GOODS / ITEMS DUE TO RECEIVE:");
        itemsHeader.setFont(new Font("Segoe UI", Font.BOLD, 12));
        itemsHeader.setForeground(brandNavy);

        JLabel itemsDesc = new JLabel("<html><font size='4' color='#0c4a6e'><b>" + f.needs + "</b></font></html>");
        itemsDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        itemsBox.add(itemsHeader, BorderLayout.NORTH);
        itemsBox.add(itemsDesc, BorderLayout.CENTER);
        centerPanel.add(itemsBox);
        centerPanel.add(Box.createVerticalStrut(8));

        // Schedule & claim date
        JPanel scheduleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        scheduleRow.setOpaque(false);

        JLabel schedLbl = new JLabel("📅 Claiming Schedule: " + f.schedule);
        schedLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        schedLbl.setForeground(textMuted);
        scheduleRow.add(schedLbl);

        if (f.isClaimed() && !f.claimedDate.isBlank()) {
            JLabel claimedTimestamp = new JLabel("•  Released on: " + f.claimedDate);
            claimedTimestamp.setFont(new Font("Segoe UI", Font.BOLD, 12));
            claimedTimestamp.setForeground(new Color(22, 101, 52));
            scheduleRow.add(claimedTimestamp);
        }

        centerPanel.add(scheduleRow);
        card.add(centerPanel, BorderLayout.CENTER);

        // Action Buttons: Admin Intervene, Voucher
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        // Admin Status Intervention Button
        JButton adminInterveneBtn = new JButton("⚙️ Update Status");
        adminInterveneBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        adminInterveneBtn.setBackground(accentSoft);
        adminInterveneBtn.setForeground(brandNavy);
        adminInterveneBtn.setFocusPainted(false);
        adminInterveneBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor),
                new EmptyBorder(5, 12, 5, 12)
        ));
        adminInterveneBtn.addActionListener(e -> showAdminInterveneDialog(f));
        actions.add(adminInterveneBtn);

        JButton voucherBtn = new JButton("📄 View Claim Voucher");
        voucherBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        voucherBtn.setBackground(Color.WHITE);
        voucherBtn.setForeground(textDark);
        voucherBtn.setFocusPainted(false);
        voucherBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                new EmptyBorder(5, 10, 5, 10)
        ));
        voucherBtn.addActionListener(e -> showClaimVoucherDialog(f));
        actions.add(voucherBtn);

        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JLabel createStatusPill(String status) {
        JLabel pill = new JLabel("  " + status.toUpperCase() + "  ");
        pill.setFont(new Font("Segoe UI", Font.BOLD, 11));
        pill.setOpaque(true);

        if ("Claimed".equalsIgnoreCase(status)) {
            pill.setBackground(new Color(219, 234, 254));
            pill.setForeground(new Color(30, 64, 175));
            pill.setBorder(BorderFactory.createLineBorder(new Color(191, 219, 254)));
        } else if ("Ready for Claim".equalsIgnoreCase(status)) {
            pill.setBackground(new Color(220, 252, 231));
            pill.setForeground(new Color(21, 128, 61));
            pill.setBorder(BorderFactory.createLineBorder(new Color(187, 247, 208)));
        } else if ("Scheduled".equalsIgnoreCase(status)) {
            pill.setBackground(new Color(254, 243, 199));
            pill.setForeground(new Color(180, 83, 9));
            pill.setBorder(BorderFactory.createLineBorder(new Color(253, 230, 138)));
        } else {
            pill.setBackground(new Color(255, 237, 213));
            pill.setForeground(new Color(194, 65, 12));
            pill.setBorder(BorderFactory.createLineBorder(new Color(254, 215, 170)));
        }
        return pill;
    }

    private JComponent createResultsTable(List<Family> families) {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID (HashTable Key)", "Family Head / Resident", "Members", "Purok / Location", "Distribution Venue", "Items Due / Package", "Status", "Schedule"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Family f : families) {
            model.addRow(new Object[]{f.id, f.head, f.members, f.barangay, f.center, f.needs, f.status, f.schedule});
        }

        JTable table = styleTable(new JTable(model));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] columnWidths = {130, 190, 90, 280, 270, 400, 150, 240};
        for (int column = 0; column < columnWidths.length; column++) {
            table.getColumnModel().getColumn(column).setPreferredWidth(columnWidths[column]);
        }
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0) {
                        String id = (String) table.getValueAt(row, 0);
                        // Instant O(1) lookup via HashTable
                        store.getResidentById(id).ifPresent(ReliefLinkApp.this::showAdminInterveneDialog);
                    }
                }
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setPreferredSize(new Dimension(100, 360));
        sp.setBorder(BorderFactory.createLineBorder(borderColor));
        return sp;
    }

    // ========================================================
    // PAGE 3: 📋 MASTER BENEFICIARY DIRECTORY
    // ========================================================
    private void renderMasterlistPage() {
        browserViewport.removeAll();

        JPanel page = new ScrollablePage();
        page.setBackground(surfaceBg);

        JPanel inner = new JPanel(new BorderLayout());
        inner.setBackground(surfaceBg);

        inner.add(createOfficialHeaderBanner(), BorderLayout.NORTH);

        JPanel container = new JPanel(new BorderLayout(0, 14));
        container.setBackground(surfaceBg);
        container.setBorder(new EmptyBorder(20, 28, 30, 28));
        container.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.setMinimumSize(new Dimension(0, 0));
        container.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // Toolbar Panel
        JPanel bar = new JPanel(new BorderLayout(8, 8));
        bar.setOpaque(false);

        JLabel title = new JLabel("📋 Masterlist Directory (" + store.families.size() + " Residents)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(brandNavy);
        bar.add(title, BorderLayout.NORTH);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        tools.setOpaque(false);

        JButton adminStatusBtn = new JButton("⚙️ Update Status");
        styleAccentButton(adminStatusBtn);

        JButton excelImportBtn = new JButton("📁 Import CSV/TSV");
        styleOutlineButton(excelImportBtn);

        JButton excelExportBtn = new JButton("💾 Export CSV");
        styleOutlineButton(excelExportBtn);

        JButton voucherBtn = new JButton("📄 View Voucher");
        styleOutlineButton(voucherBtn);

        JButton historyBtn = new JButton("📜 Status History");
        styleOutlineButton(historyBtn);

        tools.add(adminStatusBtn);
        tools.add(excelImportBtn);
        tools.add(excelExportBtn);
        tools.add(voucherBtn);
        tools.add(historyBtn);

        bar.add(tools, BorderLayout.CENTER);
        container.add(bar, BorderLayout.NORTH);

        // Masterlist Table
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Family Head / Resident", "Members", "Purok (" + store.barangayConfig.cityName() + ")", "Distribution Venue", "Items Due / Package", "Status", "Schedule", "Claimed Date"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Family f : store.families.traverse()) {
            model.addRow(new Object[]{f.id, f.head, f.members, f.barangay, f.center, f.needs, f.status, f.schedule, f.claimedDate.isEmpty() ? "Not Yet" : f.claimedDate});
        }

        JTable table = styleTable(new JTable(model));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] columnWidths = {90, 200, 90, 280, 280, 420, 150, 230, 180};
        for (int column = 0; column < columnWidths.length; column++) {
            table.getColumnModel().getColumn(column).setPreferredWidth(columnWidths[column]);
        }
        DefaultTableCellRenderer centeredCells = new DefaultTableCellRenderer();
        centeredCells.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centeredCells);
        table.getColumnModel().getColumn(2).setCellRenderer(centeredCells);

        adminStatusBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                showAdminInterveneDialog(null);
            } else {
                String id = (String) table.getValueAt(row, 0);
                store.getResidentById(id).ifPresent(this::showAdminInterveneDialog);
            }
        });

        excelImportBtn.addActionListener(e -> showMasterlistImportDialog());
        excelExportBtn.addActionListener(e -> exportMasterlistToCsv());

        voucherBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(frame, "Please select a resident to view their official voucher.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String id = (String) table.getValueAt(row, 0);
            store.getResidentById(id).ifPresent(this::showClaimVoucherDialog);
        });

        historyBtn.addActionListener(e -> showHistoryDialog());

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(borderColor));
        container.add(sp, BorderLayout.CENTER);

        inner.add(container, BorderLayout.CENTER);
        page.add(inner, BorderLayout.CENTER);

        browserViewport.add(page, BorderLayout.CENTER);
        browserViewport.revalidate();
        browserViewport.repaint();
    }

    private void styleOutlineButton(JButton b) {
        b.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        b.setBackground(Color.WHITE);
        b.setForeground(textDark);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                new EmptyBorder(5, 10, 5, 10)
        ));
    }

    private JTable styleTable(JTable t) {
        t.setRowHeight(32);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setGridColor(borderColor);
        t.setSelectionBackground(accentSoft);
        t.setSelectionForeground(brandNavy);
        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);

        JTableHeader h = t.getTableHeader();
        h.setFont(new Font("Segoe UI", Font.BOLD, 12));
        h.setBackground(secondaryBg);
        h.setForeground(brandNavy);
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 36));

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                if (col == 6 && value != null) {
                    String status = value.toString();
                    if ("Ready for Claim".equalsIgnoreCase(status)) {
                        c.setForeground(new Color(22, 101, 52));
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else if ("Claimed".equalsIgnoreCase(status)) {
                        c.setForeground(new Color(30, 64, 175));
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else if ("Scheduled".equalsIgnoreCase(status)) {
                        c.setForeground(new Color(180, 83, 9));
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else {
                        c.setForeground(new Color(194, 65, 12));
                    }
                } else if (!isSelected) {
                    c.setForeground(textDark);
                }
                return c;
            }
        });

        return t;
    }

    // ========================================================
    // PAGE 4: 📜 GUIDELINES & FAQS
    // ========================================================
    private void renderGuidelinesPage() {
        browserViewport.removeAll();

        JPanel page = new ScrollablePage();
        page.setBackground(surfaceBg);

        JPanel inner = page;
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(surfaceBg);
        inner.setMinimumSize(new Dimension(0, 0));
        inner.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        inner.add(createOfficialHeaderBanner());

        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(surfaceBg);
        container.setBorder(new EmptyBorder(20, 28, 30, 28));
        container.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.setMinimumSize(new Dimension(0, 0));
        container.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JLabel title = new JLabel("📜 Ayuda Guidelines & FAQ");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(brandNavy);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.add(title);
        container.add(Box.createVerticalStrut(16));

        JPanel faq1 = createFaqItem(
                "1. Who is qualified to receive relief assistance in " + store.BARANGAY_NAME + "?",
                "All registered heads of households in the " + store.BARANGAY_NAME + " masterlist residing in affected puroks. Priority distribution is designated for senior citizens, PWDs, and families with young infants."
        );
        faq1.setAlignmentX(Component.LEFT_ALIGNMENT);
        faq1.setMaximumSize(new Dimension(Integer.MAX_VALUE, faq1.getPreferredSize().height));
        container.add(faq1);
        container.add(Box.createVerticalStrut(12));

        JPanel faq2 = createFaqItem(
                "2. What are the requirements when claiming relief packs at " + store.DISTRIBUTION_VENUE + "?",
                "Beneficiaries must present at least one (1) valid government photo ID (PhilSys National ID, Voter's ID, Senior Citizen ID) or an official Barangay Residency Certificate issued by the Punong Barangay."
        );
        faq2.setAlignmentX(Component.LEFT_ALIGNMENT);
        faq2.setMaximumSize(new Dimension(Integer.MAX_VALUE, faq2.getPreferredSize().height));
        container.add(faq2);
        container.add(Box.createVerticalStrut(12));

        JPanel faq3 = createFaqItem(
                "3. How does the Admin Status Update and Undo/Redo System work?",
                "Barangay administrators can update any resident's status (e.g. from Scheduled to Ready for Claim, or marking as Claimed upon receiving goods). All actions are recorded on a Stack, allowing admins to Undo and Redo status adjustments at any time."
        );
        faq3.setAlignmentX(Component.LEFT_ALIGNMENT);
        faq3.setMaximumSize(new Dimension(Integer.MAX_VALUE, faq3.getPreferredSize().height));
        container.add(faq3);
        container.add(Box.createVerticalStrut(12));

        JPanel faq4 = createFaqItem(
                "4. How do I import a resident masterlist?",
                "Click the 'Import CSV/TSV' button in the toolbar and select a comma-separated CSV file or tab-separated TSV file. Rows with missing required fields, invalid member counts, or duplicate IDs are skipped and included in the import summary."
        );
        faq4.setAlignmentX(Component.LEFT_ALIGNMENT);
        faq4.setMaximumSize(new Dimension(Integer.MAX_VALUE, faq4.getPreferredSize().height));
        container.add(faq4);

        inner.add(container);

        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        fitContentWidth(scroll, inner, container);
        browserViewport.add(scroll, BorderLayout.CENTER);
        browserViewport.revalidate();
        browserViewport.repaint();
    }

    private static class ScrollablePage extends JPanel implements Scrollable {
        private ScrollablePage() {
            super(new BorderLayout());
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) { return 16; }
        @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(16, visibleRect.height - 16);
        }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private void fitContentWidth(JScrollPane scroll, JPanel inner, JPanel content) {
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        Runnable fit = () -> {
            int width = scroll.getViewport().getExtentSize().width;
            if (width <= 0) return;
            inner.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.setAlignmentX(Component.LEFT_ALIGNMENT);
            int innerHeight = Math.max(inner.getPreferredSize().height, inner.getHeight());
            inner.setPreferredSize(new Dimension(width, innerHeight));
            for (Component child : inner.getComponents()) {
                if (child instanceof JComponent component) {
                    component.setAlignmentX(Component.LEFT_ALIGNMENT);
                    component.setMaximumSize(new Dimension(width, component.getMaximumSize().height));
                }
                Dimension preferred = child.getPreferredSize();
                child.setPreferredSize(new Dimension(width, preferred.height));
            }
            int contentWidth = Math.max(0, width - content.getInsets().left - content.getInsets().right);
            int contentHeight = Math.max(content.getPreferredSize().height, content.getHeight());
            // The content panel's preferred size includes its insets. Keep its outer
            // width equal to the viewport so BoxLayout doesn't center a narrow column.
            content.setPreferredSize(new Dimension(width, contentHeight));
            for (Component child : content.getComponents()) {
                if (child instanceof JComponent component) {
                    component.setAlignmentX(Component.LEFT_ALIGNMENT);
                    component.setMaximumSize(new Dimension(contentWidth, component.getMaximumSize().height));
                }
                Dimension preferred = child.getPreferredSize();
                child.setPreferredSize(new Dimension(contentWidth, preferred.height));
            }
            inner.invalidate();
            content.invalidate();
            inner.revalidate();
            content.revalidate();
            scroll.getViewport().revalidate();
            scroll.repaint();
        };
        scroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent event) { fit.run(); }
        });
        SwingUtilities.invokeLater(fit);
    }

    private JPanel createFaqItem(String question, String answer) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(panelTint);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1, true),
                new EmptyBorder(16, 20, 16, 20)
        ));

        JLabel q = new JLabel(question);
        q.setFont(new Font("Segoe UI", Font.BOLD, 14));
        q.setForeground(brandNavy);

        JTextArea a = new JTextArea(answer);
        a.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        a.setForeground(new Color(51, 65, 85));
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setRows(Math.max(2, (answer.length() + 109) / 110));
        a.setEditable(false);
        a.setOpaque(false);

        card.add(q, BorderLayout.NORTH);
        card.add(a, BorderLayout.CENTER);
        return card;
    }

    // Official Web Page Header Banner
    private JPanel createOfficialHeaderBanner() {
        JPanel header = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, brandNavy, getWidth(), 0, new Color(28, 55, 96));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(brandGold);
                g2.fillRect(0, getHeight() - 4, getWidth(), 4);
                g2.dispose();
            }
        };
        header.setBorder(new EmptyBorder(16, 28, 20, 28));
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        // Circular Emblem
        JPanel seal = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int size = Math.min(getWidth(), getHeight()) - 4;
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;

                g2.setColor(brandGold);
                g2.fillOval(x, y, size, size);

                g2.setColor(brandNavy);
                g2.fillOval(x + 4, y + 4, size - 8, size - 8);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
                FontMetrics fm = g2.getFontMetrics();
                String txt = "🇵🇭";
                int tx = x + (size - fm.stringWidth(txt)) / 2;
                int ty = y + (size + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(txt, tx, ty);
                g2.dispose();
            }
        };
        seal.setPreferredSize(new Dimension(60, 60));
        seal.setOpaque(false);

        JPanel textPane = new JPanel(new GridLayout(0, 1, 0, 2));
        textPane.setOpaque(false);

        JLabel topSub = new JLabel("REPUBLIC OF THE PHILIPPINES  •  " + store.barangayConfig.cityName().toUpperCase(Locale.ROOT)
                + "  •  BARANGAY " + store.barangayConfig.barangayName().toUpperCase(Locale.ROOT));
        topSub.setFont(new Font("Segoe UI", Font.BOLD, 11));
        topSub.setForeground(brandGold);

        JLabel mainTitle = new JLabel("ReliefLink: A Java-Based Disaster Relief Management Distribution System");
        mainTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        mainTitle.setForeground(Color.WHITE);

        JLabel bottomSub = new JLabel("Official Disaster Relief Operations  •  " + store.DISTRIBUTION_VENUE + " Distribution Center");
        bottomSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        bottomSub.setForeground(new Color(220, 228, 236));

        textPane.add(topSub);
        textPane.add(mainTitle);
        textPane.add(bottomSub);

        header.add(seal, BorderLayout.WEST);
        header.add(textPane, BorderLayout.CENTER);
        return header;
    }

    // ==========================================
    // CSV / TSV MASTERLIST IMPORT DIALOG
    // ==========================================
    private void showMasterlistImportDialog() {
        JDialog dlg = new JDialog(frame, "📁 CSV / TSV Masterlist Importer", true);
        dlg.setSize(580, 420);
        dlg.setLocationRelativeTo(frame);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Import a Resident Masterlist");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(brandNavy);

        JLabel desc = new JLabel("<html>Supported formats: <b>CSV</b> and <b>TSV</b> text files. Required columns are beneficiary ID, resident name, and member count. Duplicate IDs and invalid rows are skipped.<br><br>"
                + "A sample CSV file <code>barangay_mansilingan_masterlist.csv</code> is included in your project folder.</html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        desc.setForeground(textMuted);

        JPanel header = new JPanel(new GridLayout(0, 1, 0, 6));
        header.setOpaque(false);
        header.add(title);
        header.add(desc);
        root.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(0, 1, 0, 10));
        center.setOpaque(false);

        JTextField filePathField = new JTextField(new File("barangay_mansilingan_masterlist.csv").getAbsolutePath());
        filePathField.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JButton browseBtn = new JButton("Browse File...");
        browseBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser(new File("."));
            fc.setDialogTitle("Select CSV or TSV Masterlist");
            fc.setFileFilter(new FileNameExtensionFilter("CSV and TSV files", "csv", "tsv"));
            if (fc.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                filePathField.setText(fc.getSelectedFile().getAbsolutePath());
            }
        });

        JPanel fileRow = new JPanel(new BorderLayout(8, 0));
        fileRow.setOpaque(false);
        fileRow.add(filePathField, BorderLayout.CENTER);
        fileRow.add(browseBtn, BorderLayout.EAST);

        JCheckBox replaceBox = new JCheckBox("Replace current dataset with converted masterlist", true);
        replaceBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        replaceBox.setOpaque(false);

        center.add(new JLabel("Select a CSV or TSV file:"));
        center.add(fileRow);
        center.add(replaceBox);
        root.add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);

        JButton convertBtn = new JButton("⚡ Import & Load Records");
        styleAccentButton(convertBtn);
        convertBtn.addActionListener(e -> {
            File f = new File(filePathField.getText().trim());
            if (!f.exists()) {
                JOptionPane.showMessageDialog(dlg, "Selected file does not exist: " + f.getName(), "File Not Found", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                MasterlistConverter.ConversionResult res = MasterlistConverter.convertFile(f, store.barangayConfig);
                if (res.records().isEmpty()) {
                    JOptionPane.showMessageDialog(dlg,
                            "Records imported: 0\nDuplicate IDs skipped: " + res.duplicateCount()
                                    + "\nInvalid or incomplete rows skipped: " + res.skippedCount() + "\n\n" + res.message(),
                            "Import Summary", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                Store.ImportSummary summary = store.importRecords(res.records(), replaceBox.isSelected());
                int totalDuplicatesSkipped = res.duplicateCount() + summary.duplicateSkippedCount();
                int totalInvalidSkipped = res.skippedCount() + summary.invalidSkippedCount();
                JOptionPane.showMessageDialog(dlg,
                        "Import Complete\n\n"
                                + "• Records imported: " + summary.importedCount() + "\n"
                                + "• Duplicate IDs skipped: " + totalDuplicatesSkipped + "\n"
                                + "• Invalid or incomplete rows skipped: " + totalInvalidSkipped + "\n"
                                + "• Storage: Linked List and Hash Table updated consistently.\n\n"
                                + res.message(),
                        "CSV / TSV Import Summary",
                        JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
                reloadPage();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Error converting file: " + ex.getMessage(), "Conversion Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelBtn = new JButton("Cancel");
        styleOutlineButton(cancelBtn);
        cancelBtn.addActionListener(e -> dlg.dispose());

        footer.add(convertBtn);
        footer.add(cancelBtn);
        root.add(footer, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private void exportMasterlistToCsv() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Export Resident Masterlist as CSV");
        fc.setFileFilter(new FileNameExtensionFilter("CSV files", "csv"));
        fc.setSelectedFile(new File("barangay_mansilingan_masterlist_export.csv"));
        if (fc.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
            try {
                File output = fc.getSelectedFile();
                if (!output.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
                    output = new File(output.getParentFile(), output.getName() + ".csv");
                }
                MasterlistConverter.exportToCsv(output, store.families.traverse());
                JOptionPane.showMessageDialog(frame, "Masterlist exported as a CSV file:\n" + output.getName(), "CSV Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Failed to export: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ==========================================
    // ADMIN STATUS INTERVENTION DIALOG (WITH UNDO/REDO)
    // ==========================================
    private void showAdminInterveneDialog(Family target) {
        JDialog dlg = new JDialog(frame, "⚙️ Update Resident Status", true);
        dlg.setSize(560, 500);
        dlg.setLocationRelativeTo(frame);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Update Resident Status");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(brandNavy);

        JLabel subtitle = new JLabel("<html><body style='width:440px'>Adjust status and relief goods allocation. Every change is recorded to the Undo/Redo Stack.</body></html>");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(textMuted);

        JPanel header = new JPanel(new GridLayout(0, 1, 0, 4));
        header.setOpaque(false);
        header.add(title);
        header.add(subtitle);
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
        form.setOpaque(false);

        // Keep the original ID as the lookup key while allowing the displayed ID and name to change.
        JTextField idField = new JTextField(target != null ? target.id : "");
        JTextField nameField = new JTextField(target != null ? target.head : "");
        final String[] selectedResidentId = {target != null ? target.id : null};

        if (target == null) {
            idField.addActionListener(e -> {
                String id = idField.getText().trim();
                Optional<Family> found = store.getResidentById(id);
                if (found.isPresent()) {
                    selectedResidentId[0] = found.get().id;
                    nameField.setText(found.get().head);
                } else {
                    selectedResidentId[0] = null;
                    nameField.setText("");
                    JOptionPane.showMessageDialog(dlg, "No beneficiary was found with ID " + id + ".", "Beneficiary Not Found", JOptionPane.WARNING_MESSAGE);
                }
            });
        }

        JComboBox<String> statusCombo = new JComboBox<>(new String[]{
                "Ready for Claim", "Claimed", "Scheduled", "Pending Verification"
        });
        if (target != null) statusCombo.setSelectedItem(target.status);

        JTextField needsField = new JTextField(target != null ? target.needs : "Standard Food Pack");
        JTextField remarksField = new JTextField("Verified by " + store.BARANGAY_NAME + " Admin");

        form.add(createFormField("Beneficiary ID (Hash Table Key)", idField));
        form.add(createFormField("Resident / Family Head Name", nameField));
        form.add(createFormField("New Status (Intervene)", statusCombo));
        form.add(createFormField("Allocated Items Due / Relief Package", needsField));
        form.add(createFormField("Admin Remarks / Reason", remarksField));

        root.add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);

        JButton saveBtn = new JButton("Apply Status Change");
        styleAccentButton(saveBtn);
        saveBtn.addActionListener(e -> {
            String newId = idField.getText().trim().toUpperCase(Locale.ROOT);
            String newName = nameField.getText().trim();
            String lookupId = target != null ? target.id
                    : (selectedResidentId[0] != null ? selectedResidentId[0] : newId);
            if (newId.isEmpty() || newName.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Beneficiary ID and name are required.", "Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String newStatus = (String) statusCombo.getSelectedItem();
            String newNeeds = needsField.getText().trim();
            String remarks = remarksField.getText().trim();

            boolean success = store.updateResidentDetailsByAdmin(
                    lookupId, newId, newName, newStatus, newNeeds, remarks);
            if (success) {
                JOptionPane.showMessageDialog(dlg,
                        "Beneficiary details and status updated successfully!\n"
                                + "The new ID is " + newId + ". The status action is available in Undo/Redo.",
                        "Beneficiary Updated",
                        JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
                reloadPage();
            } else {
                JOptionPane.showMessageDialog(dlg,
                        "Could not update beneficiary. Check that the original record exists and the new ID is not already assigned.",
                        "Update Not Applied", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelBtn = new JButton("Cancel");
        styleOutlineButton(cancelBtn);
        cancelBtn.addActionListener(e -> dlg.dispose());

        footer.add(saveBtn);
        footer.add(cancelBtn);
        root.add(footer, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private void showHistoryDialog() {
        JDialog dlg = new JDialog(frame, "📜 Complete Status Intervention History", true);
        dlg.setSize(900, 480);
        dlg.setLocationRelativeTo(frame);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("Status Intervention Events: " + store.statusHistory.size());
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(brandNavy);
        root.add(title, BorderLayout.NORTH);

        DefaultTableModel m = new DefaultTableModel(
                new String[]{"Time", "Operation", "ID", "Resident", "Status Change", "Claimed Date Change", "Remarks"}, 0);
        for (StatusHistoryEntry entry : store.statusHistory) {
            String claimedDateChange = printableDate(entry.oldClaimedDate()) + " → " + printableDate(entry.newClaimedDate());
            m.addRow(new Object[]{entry.timestamp(), entry.operation(), entry.residentId(), entry.residentName(),
                    entry.oldStatus() + " → " + entry.newStatus(), claimedDateChange, entry.remarks()});
        }
        JTable t = styleTable(new JTable(m));
        t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] historyWidths = {155, 120, 100, 180, 220, 270, 260};
        for (int column = 0; column < historyWidths.length; column++) {
            t.getColumnModel().getColumn(column).setPreferredWidth(historyWidths[column]);
        }
        root.add(new JScrollPane(t), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        JButton close = new JButton("Close");
        styleOutlineButton(close);
        close.addActionListener(e -> dlg.dispose());
        footer.add(close);
        root.add(footer, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private String printableDate(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    // Official Printable Claim Voucher Dialog
    private void showClaimVoucherDialog(Family f) {
        JDialog dlg = new JDialog(frame, "Official Beneficiary Claim Voucher - " + f.id, true);
        dlg.setSize(520, 580);
        dlg.setLocationRelativeTo(frame);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel voucherHeader = new JPanel(new GridLayout(0, 1, 0, 2));
        voucherHeader.setBackground(Color.WHITE);
        voucherHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, brandNavy));

        JLabel rep = new JLabel("REPUBLIC OF THE PHILIPPINES  •  " + store.barangayConfig.cityName().toUpperCase(Locale.ROOT), SwingConstants.CENTER);
        rep.setFont(new Font("Segoe UI", Font.BOLD, 11));
        rep.setForeground(textMuted);

        JLabel lgu = new JLabel(store.BARANGAY_NAME.toUpperCase(Locale.ROOT) + " DISASTER RELIEF OPERATION", SwingConstants.CENTER);
        lgu.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lgu.setForeground(brandNavy);

        JLabel vTitle = new JLabel("OFFICIAL RELIEF GOODS CLAIM VOUCHER", SwingConstants.CENTER);
        vTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        vTitle.setForeground(new Color(185, 28, 28));

        voucherHeader.add(rep);
        voucherHeader.add(lgu);
        voucherHeader.add(vTitle);
        JPanel body = new JPanel(new GridLayout(0, 1, 0, 8));
        body.setBackground(Color.WHITE);

        body.add(voucherField("VOUCHER NUMBER / ID", f.id));
        body.add(voucherField("RESIDENT / FAMILY HEAD", f.head));
        body.add(voucherField("HOUSEHOLD MEMBERS", f.members + " person(s)"));
        body.add(voucherField("LOCATION", f.barangay));
        body.add(voucherField("DISTRIBUTION VENUE", f.center));
        body.add(voucherField("CLAIMING SCHEDULE", f.schedule));

        JPanel itemsPanel = new JPanel(new BorderLayout(0, 4));
        itemsPanel.setBackground(panelTint);
        itemsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                new EmptyBorder(8, 10, 8, 10)
        ));
        JLabel itemsTitle = new JLabel("ALLOCATED ITEMS DUE TO RECEIVE:");
        itemsTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        itemsTitle.setForeground(brandNavy);
        JLabel itemsText = new JLabel("<html><b>" + f.needs + "</b></html>");
        itemsText.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        itemsPanel.add(itemsTitle, BorderLayout.NORTH);
        itemsPanel.add(itemsText, BorderLayout.CENTER);
        body.add(itemsPanel);

        body.add(voucherField("CURRENT STATUS", f.status.toUpperCase()));
        if (f.isClaimed() && !f.claimedDate.isBlank()) {
            body.add(voucherField("DATE & TIME CLAIMED", f.claimedDate));
        }

        // Simulated Barcode
        JPanel barcode = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Color.BLACK);
                int startX = 30;
                int h = getHeight() - 15;
                for (int i = 0; i < 48; i++) {
                    int w = ((i * 7 + 3) % 4 == 0) ? 3 : 1;
                    g2.fillRect(startX, 5, w, h);
                    startX += w + 2;
                }
                g2.setFont(new Font("Monospaced", Font.PLAIN, 10));
                g2.drawString("* " + f.id + " - " + f.head.toUpperCase() + " *", 70, getHeight() - 2);
                g2.dispose();
            }
        };
        barcode.setPreferredSize(new Dimension(300, 45));
        barcode.setBackground(Color.WHITE);
        body.add(barcode);

        JPanel voucherContent = new JPanel(new BorderLayout(0, 14));
        voucherContent.setBackground(Color.WHITE);
        voucherContent.add(voucherHeader, BorderLayout.NORTH);
        voucherContent.add(body, BorderLayout.CENTER);
        root.add(voucherContent, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setBackground(Color.WHITE);

        JButton printBtn = new JButton("🖨️ Print Claim Slip");
        styleAccentButton(printBtn);
        printBtn.addActionListener(e -> printVoucher(voucherContent, f.id, dlg));

        JButton closeBtn = new JButton("Close");
        styleOutlineButton(closeBtn);
        closeBtn.addActionListener(e -> dlg.dispose());

        footer.add(printBtn);
        footer.add(closeBtn);
        root.add(footer, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private void printVoucher(JComponent voucherContent, String voucherId, Component parent) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Relief Claim Voucher " + voucherId);
        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;
            int width = Math.max(voucherContent.getWidth(), voucherContent.getPreferredSize().width);
            int height = Math.max(voucherContent.getHeight(), voucherContent.getPreferredSize().height);
            if (width <= 0 || height <= 0) return Printable.NO_SUCH_PAGE;

            voucherContent.setSize(width, height);
            voucherContent.doLayout();
            Graphics2D page = (Graphics2D) graphics.create();
            double scale = Math.min(pageFormat.getImageableWidth() / width, pageFormat.getImageableHeight() / height);
            page.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            page.scale(scale, scale);
            voucherContent.printAll(page);
            page.dispose();
            return Printable.PAGE_EXISTS;
        });

        try {
            if (!job.printDialog()) return;
            job.print();
            JOptionPane.showMessageDialog(parent, "The claim voucher was sent to the selected printer.", "Print Job Submitted", JOptionPane.INFORMATION_MESSAGE);
        } catch (PrinterException | RuntimeException ex) {
            JOptionPane.showMessageDialog(parent,
                    "The claim voucher could not be printed. Check the selected printer and try again.\n\n" + ex.getMessage(),
                    "Printing Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel voucherField(String label, String value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        JLabel l = new JLabel(label + ": ");
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(textMuted);
        l.setPreferredSize(new Dimension(165, l.getPreferredSize().height));
        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        v.setForeground(textDark);
        p.add(l, BorderLayout.WEST);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    private JPanel createFormField(String label, Component comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(textDark);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }
}
