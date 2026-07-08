package ui;

import model.*;
import model.ActivityLogEntry.Action;
import tracker.HospitalBedTracker;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

/**
 * Professional Hospital Dashboard — Premium Light Theme
 *
 * Features:
 *   - Clean medical-grade light color palette
 *   - SVG-style drawn icons throughout
 *   - Multi-row wrapping bed grid layout
 *   - Professional sidebar with ward health bars
 *   - Smooth hover transitions
 *   - Professional activity log with timeline styling
 *   - Clean, clinical typography
 */
public class HospitalGUI extends JFrame {

    // ── Premium Light Medical Color Palette ──────────────
    static final Color BG_MAIN        = new Color(244, 246, 251);
    static final Color BG_CARD        = new Color(255, 255, 255);
    static final Color BG_SIDEBAR     = new Color(250, 251, 254);
    static final Color BG_HEADER      = new Color(255, 255, 255);
    static final Color BG_INPUT       = new Color(241, 243, 248);
    static final Color BG_HOVER       = new Color(237, 240, 248);
    static final Color BORDER         = new Color(220, 225, 235);
    static final Color BORDER_SUBTLE  = new Color(230, 233, 240);
    static final Color TEXT_PRIMARY   = new Color(25, 30, 45);
    static final Color TEXT_SECONDARY = new Color(90, 100, 120);
    static final Color TEXT_MUTED     = new Color(140, 150, 170);
    static final Color TEXT_DIM       = new Color(175, 182, 195);

    // Accent colors — medical-grade palette
    static final Color BLUE       = new Color(55, 120, 250);
    static final Color BLUE_SOFT  = new Color(55, 120, 250, 15);
    static final Color GREEN      = new Color(34, 180, 130);
    static final Color GREEN_SOFT = new Color(34, 180, 130, 12);
    static final Color RED        = new Color(235, 68, 82);
    static final Color RED_SOFT   = new Color(235, 68, 82, 10);
    static final Color YELLOW     = new Color(230, 170, 30);
    static final Color YELLOW_SOFT= new Color(230, 170, 30, 12);
    static final Color PURPLE     = new Color(140, 100, 240);
    static final Color CYAN       = new Color(30, 185, 210);
    static final Color ORANGE     = new Color(230, 115, 40);
    static final Color PINK       = new Color(210, 80, 150);
    static final Color TEAL       = new Color(30, 170, 155);

    // Gradient pairs
    static final Color GRAD_BLUE_1  = new Color(55, 120, 250);
    static final Color GRAD_BLUE_2  = new Color(90, 155, 255);

    // Shadow/elevation
    static final Color SHADOW = new Color(0, 0, 0, 12);

    // ── Fonts — Clean medical typography ─────────────────
    static final Font F_TITLE    = new Font("Segoe UI", Font.BOLD, 22);
    static final Font F_SECTION  = new Font("Segoe UI Semibold", Font.PLAIN, 16);
    static final Font F_BODY     = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font F_SMALL    = new Font("Segoe UI", Font.PLAIN, 11);
    static final Font F_TINY     = new Font("Segoe UI", Font.PLAIN, 10);
    static final Font F_STAT_NUM = new Font("Segoe UI", Font.BOLD, 28);
    static final Font F_STAT_LBL = new Font("Segoe UI", Font.PLAIN, 9);
    static final Font F_BTN      = new Font("Segoe UI Semibold", Font.PLAIN, 12);
    static final Font F_BED_ID   = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    static final Font F_MONO     = new Font("Consolas", Font.PLAIN, 11);
    static final Font F_WARD     = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font F_WARD_SEL = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    static final Font F_LOGO     = new Font("Segoe UI", Font.BOLD, 19);
    static final Font F_LOGO_SUB = new Font("Segoe UI", Font.PLAIN, 10);
    static final Font F_BADGE    = new Font("Segoe UI Semibold", Font.PLAIN, 9);
    static final Font F_SECTION_HDR = new Font("Segoe UI", Font.BOLD, 10);

    // ── State ───────────────────────────────────────────
    private final HospitalBedTracker tracker;
    private String selectedWard = null;
    private String searchQuery = "";

    // ── UI Components ───────────────────────────────────
    private JPanel sidebarContent;
    private JPanel bedGridPanel;
    private JPanel activityPanel;
    private JLabel wardTitle;
    private JLabel wardSubtitle;
    private JTextField searchField;

    // Stat labels
    private JLabel statTotal, statFree, statOcc, statRes, statRate, statWards;

    public HospitalGUI() {
        tracker = new HospitalBedTracker();
        seedDemoData();
        buildUI();
    }

    // ══════════════════════════════════════════════════════
    //  WRAP LAYOUT — Makes bed cards flow into multiple rows
    // ══════════════════════════════════════════════════════

    /**
     * A FlowLayout subclass that wraps components to the next row
     * and correctly reports preferred size for JScrollPane.
     */
    static class WrapLayout extends FlowLayout {
        public WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension minimum = layoutSize(target, false);
            minimum.width -= (getHgap() + 1);
            return minimum;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                Container container = target;

                if (targetWidth == 0) {
                    // Use parent viewport width if available
                    if (container.getParent() instanceof JViewport) {
                        targetWidth = container.getParent().getWidth();
                    }
                }

                if (targetWidth == 0) {
                    targetWidth = Integer.MAX_VALUE;
                }

                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int horizontalInsetsAndGap = insets.left + insets.right + (hgap * 2);
                int maxWidth = targetWidth - horizontalInsetsAndGap;

                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;

                int nmembers = target.getComponentCount();

                for (int i = 0; i < nmembers; i++) {
                    Component m = target.getComponent(i);
                    if (m.isVisible()) {
                        Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();

                        if (rowWidth + d.width > maxWidth) {
                            addRow(dim, rowWidth, rowHeight);
                            rowWidth = 0;
                            rowHeight = 0;
                        }

                        if (rowWidth != 0) {
                            rowWidth += hgap;
                        }

                        rowWidth += d.width;
                        rowHeight = Math.max(rowHeight, d.height);
                    }
                }

                addRow(dim, rowWidth, rowHeight);

                dim.width += horizontalInsetsAndGap;
                dim.height += insets.top + insets.bottom + vgap * 2;

                // Ensure minimum height
                Container scrollPane = SwingUtilities.getAncestorOfClass(JScrollPane.class, target);
                if (scrollPane != null && target.isValid()) {
                    int visibleHeight = scrollPane.getSize().height;
                    if (visibleHeight > dim.height) {
                        dim.height = visibleHeight;
                    }
                }

                return dim;
            }
        }

        private void addRow(Dimension dim, int rowWidth, int rowHeight) {
            dim.width = Math.max(dim.width, rowWidth);
            if (dim.height > 0) {
                dim.height += getVgap();
            }
            dim.height += rowHeight;
        }
    }

    // ══════════════════════════════════════════════════════
    //  SVG-STYLE ICON DRAWING UTILITIES
    // ══════════════════════════════════════════════════════

    /** Draws a hospital/medical cross icon */
    private static void drawMedicalCross(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = x + size / 2, cy = y + size / 2;
        int r = size / 3;
        g2.drawLine(cx, cy - r, cx, cy + r);
        g2.drawLine(cx - r, cy, cx + r, cy);
    }

    /** Draws a heartbeat/pulse icon */
    private static void drawHeartbeat(Graphics2D g2, int x, int y, int w, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cy = y + 6;
        int[] xPts = {x, x + w/6, x + w/4, x + w*3/8, x + w/2, x + w*5/8, x + w*3/4, x + w};
        int[] yPts = {cy, cy, cy - 5, cy + 6, cy - 8, cy + 4, cy, cy};
        for (int i = 0; i < xPts.length - 1; i++) {
            g2.drawLine(xPts[i], yPts[i], xPts[i + 1], yPts[i + 1]);
        }
    }

    /** Draws a bed icon */
    private static void drawBedIcon(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int bx = x + 2, by = y + size/3, bw = size - 4, bh = size/3;
        g2.drawRect(bx, by, bw, bh);
        g2.drawLine(bx, by, bx, y + 2);
        g2.drawLine(bx + 2, by + bh, bx + 2, by + bh + 3);
        g2.drawLine(bx + bw - 2, by + bh, bx + bw - 2, by + bh + 3);
        g2.fillRoundRect(bx + 1, by + 2, bw/4, bh - 4, 3, 3);
    }

    /** Draws a user/patient icon */
    private static void drawUserIcon(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = x + size / 2, headR = size / 5;
        g2.drawOval(cx - headR, y + 2, headR * 2, headR * 2);
        g2.drawArc(cx - size/3, y + headR * 2 + 2, size*2/3, size/2, 0, 180);
    }

    /** Draws a shield/check icon */
    private static void drawShieldCheck(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = x + size/2;
        GeneralPath shield = new GeneralPath();
        shield.moveTo(cx, y + 1);
        shield.lineTo(x + size - 2, y + size/4);
        shield.lineTo(x + size - 2, y + size/2);
        shield.curveTo(x + size - 2, y + size*3/4, cx, y + size - 1, cx, y + size - 1);
        shield.curveTo(cx, y + size - 1, x + 2, y + size*3/4, x + 2, y + size/2);
        shield.lineTo(x + 2, y + size/4);
        shield.closePath();
        g2.draw(shield);
        g2.drawLine(cx - 3, y + size/2, cx - 1, y + size/2 + 3);
        g2.drawLine(cx - 1, y + size/2 + 3, cx + 4, y + size/2 - 3);
    }

    /** Draws a clock icon */
    private static void drawClockIcon(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = x + size/2, cy = y + size/2, r = size/2 - 2;
        g2.drawOval(cx - r, cy - r, r * 2, r * 2);
        g2.drawLine(cx, cy, cx, cy - r + 3);
        g2.drawLine(cx, cy, cx + r - 4, cy);
    }

    /** Draws a ward/building icon */
    private static void drawWardIcon(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawRect(x + 2, y + size/4, size - 4, size*3/4 - 2);
        g2.drawLine(x, y + size/4, x + size/2, y + 1);
        g2.drawLine(x + size/2, y + 1, x + size, y + size/4);
        g2.drawRect(x + size/2 - 2, y + size*2/3, 4, size/4);
        int cx = x + size/2;
        g2.drawLine(cx, y + size/3 + 1, cx, y + size/2 + 1);
        g2.drawLine(cx - 3, y + size/3 + 4, cx + 3, y + size/3 + 4);
    }

    /** Draws a search/magnifier icon */
    private static void drawSearchIcon(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int r = size/3;
        g2.drawOval(x + 2, y + 2, r * 2, r * 2);
        g2.drawLine(x + 2 + (int)(r * 1.7), y + 2 + (int)(r * 1.7), x + size - 2, y + size - 2);
    }

    /** Draws a plus icon */
    private static void drawPlusIcon(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = x + size/2, cy = y + size/2, r = size/3;
        g2.drawLine(cx - r, cy, cx + r, cy);
        g2.drawLine(cx, cy - r, cx, cy + r);
    }

    /** Draws an admit icon */
    private static void drawAdmitIcon(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cy = y + size/2;
        g2.drawLine(x + 2, cy, x + size - 4, cy);
        g2.drawLine(x + size - 7, cy - 3, x + size - 4, cy);
        g2.drawLine(x + size - 7, cy + 3, x + size - 4, cy);
        g2.drawLine(x + size - 2, y + 2, x + size - 2, y + size - 2);
    }

    /** Draws a lightning/auto icon */
    private static void drawAutoIcon(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = x + size/2;
        GeneralPath bolt = new GeneralPath();
        bolt.moveTo(cx + 2, y + 1);
        bolt.lineTo(cx - 3, y + size/2 + 1);
        bolt.lineTo(cx, y + size/2 + 1);
        bolt.lineTo(cx - 2, y + size - 1);
        bolt.lineTo(cx + 3, y + size/2 - 1);
        bolt.lineTo(cx, y + size/2 - 1);
        bolt.closePath();
        g2.draw(bolt);
    }

    /** Draws a reserve/bookmark icon */
    private static void drawReserveIcon(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        GeneralPath bm = new GeneralPath();
        bm.moveTo(x + 3, y + 1);
        bm.lineTo(x + size - 3, y + 1);
        bm.lineTo(x + size - 3, y + size - 1);
        bm.lineTo(x + size/2, y + size - 5);
        bm.lineTo(x + 3, y + size - 1);
        bm.closePath();
        g2.draw(bm);
    }

    /** Draws a discharge icon */
    private static void drawDischargeIcon(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cy = y + size/2;
        g2.drawLine(x + size - 2, cy, x + 4, cy);
        g2.drawLine(x + 7, cy - 3, x + 4, cy);
        g2.drawLine(x + 7, cy + 3, x + 4, cy);
        g2.drawLine(x + 2, y + 2, x + 2, y + size - 2);
    }

    /** Draws a transfer icon */
    private static void drawTransferIcon(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cy1 = y + size/3, cy2 = y + size*2/3;
        g2.drawLine(x + 2, cy1, x + size - 4, cy1);
        g2.drawLine(x + size - 7, cy1 - 2, x + size - 4, cy1);
        g2.drawLine(x + size - 7, cy1 + 2, x + size - 4, cy1);
        g2.drawLine(x + size - 2, cy2, x + 4, cy2);
        g2.drawLine(x + 7, cy2 - 2, x + 4, cy2);
        g2.drawLine(x + 7, cy2 + 2, x + 4, cy2);
    }

    /** Draws a clipboard/log icon */
    private static void drawLogIcon(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawRoundRect(x + 2, y + 3, size - 4, size - 5, 3, 3);
        g2.drawRoundRect(x + size/3, y + 1, size/3, 4, 2, 2);
        g2.drawLine(x + 5, y + size/3 + 2, x + size - 5, y + size/3 + 2);
        g2.drawLine(x + 5, y + size/2 + 1, x + size - 5, y + size/2 + 1);
        g2.drawLine(x + 5, y + size*2/3, x + size - 7, y + size*2/3);
    }

    // ══════════════════════════════════════════════════════
    //  BUILD UI
    // ══════════════════════════════════════════════════════

    private void buildUI() {
        setTitle("Hospital Bed Occupancy Tracker \u2014 PS-78");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1024, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_MAIN);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);
        add(buildCenter(), BorderLayout.CENTER);

        if (!tracker.getWardNames().isEmpty()) {
            selectedWard = tracker.getWardNames().iterator().next();
        }
        refreshAll();
    }

    // ══════════════════════════════════════════════════════
    //  HEADER — Clean white header with blue accents
    // ══════════════════════════════════════════════════════

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Clean white header
                g2.setColor(BG_HEADER);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Bottom shadow line
                g2.setColor(BORDER);
                g2.fillRect(0, getHeight() - 1, getWidth(), 1);
                // Bottom accent gradient
                GradientPaint accent = new GradientPaint(0, getHeight() - 3, GRAD_BLUE_1,
                        getWidth(), getHeight() - 3, new Color(34, 180, 130, 120));
                g2.setPaint(accent);
                g2.fillRect(0, getHeight() - 3, getWidth(), 2);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(14, 24, 16, 24));

        // Left: Logo
        JPanel logoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Blue circle background for medical cross
                g2.setColor(new Color(BLUE.getRed(), BLUE.getGreen(), BLUE.getBlue(), 15));
                g2.fillOval(0, 4, 26, 26);
                drawMedicalCross(g2, 3, 7, 20, BLUE);
                g2.dispose();
            }
        };
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.setOpaque(false);

        JLabel logo = new JLabel("    Hospital Bed Management");
        logo.setFont(F_LOGO);
        logo.setForeground(TEXT_PRIMARY);
        logoPanel.add(logo);

        JLabel sub = new JLabel("    Real-time Bed Occupancy Dashboard  \u2022  Collections Framework (Map, List, Set)");
        sub.setFont(F_LOGO_SUB);
        sub.setForeground(TEXT_MUTED);
        logoPanel.add(sub);

        header.add(logoPanel, BorderLayout.WEST);

        // Right: Stat cards
        JPanel stats = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        stats.setOpaque(false);

        statWards = new JLabel("0");
        statTotal = new JLabel("0");
        statFree  = new JLabel("0");
        statOcc   = new JLabel("0");
        statRes   = new JLabel("0");
        statRate  = new JLabel("0%");

        stats.add(buildStatCard("Wards",    statWards, CYAN,   "ward"));
        stats.add(buildStatCard("Total",    statTotal, BLUE,   "bed"));
        stats.add(buildStatCard("Free",     statFree,  GREEN,  "shield"));
        stats.add(buildStatCard("Occupied", statOcc,   RED,    "user"));
        stats.add(buildStatCard("Reserved", statRes,   YELLOW, "clock"));
        stats.add(buildStatCard("Rate",     statRate,  PURPLE, "heartbeat"));

        header.add(stats, BorderLayout.EAST);
        return header;
    }

    private JPanel buildStatCard(String label, JLabel valLabel, Color accent, String iconType) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // White card with subtle shadow
                g2.setColor(SHADOW);
                g2.fill(new RoundRectangle2D.Float(1, 2, getWidth() - 1, getHeight() - 1, 12, 12));
                g2.setColor(BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 2, 12, 12));
                // Border
                g2.setColor(BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 3, 12, 12));
                // Top accent bar
                g2.setColor(accent);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, 2.5f, 6, 6));
                // Watermark icon
                Color iconColor = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 25);
                switch (iconType) {
                    case "ward" -> drawWardIcon(g2, getWidth() - 22, 10, 14, iconColor);
                    case "bed" -> drawBedIcon(g2, getWidth() - 22, 10, 14, iconColor);
                    case "shield" -> drawShieldCheck(g2, getWidth() - 22, 10, 14, iconColor);
                    case "user" -> drawUserIcon(g2, getWidth() - 22, 10, 14, iconColor);
                    case "clock" -> drawClockIcon(g2, getWidth() - 22, 10, 14, iconColor);
                    case "heartbeat" -> drawHeartbeat(g2, getWidth() - 28, 14, 22, iconColor);
                }
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(10, 14, 8, 14));
        card.setPreferredSize(new Dimension(92, 64));

        valLabel.setFont(F_STAT_NUM);
        valLabel.setForeground(accent);
        valLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lbl = new JLabel(label.toUpperCase());
        lbl.setFont(F_STAT_LBL);
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(valLabel);
        card.add(Box.createVerticalStrut(2));
        card.add(lbl);
        return card;
    }

    // ══════════════════════════════════════════════════════
    //  SIDEBAR — Clean light sidebar
    // ══════════════════════════════════════════════════════

    private JScrollPane buildSidebar() {
        sidebarContent = new JPanel();
        sidebarContent.setLayout(new BoxLayout(sidebarContent, BoxLayout.Y_AXIS));
        sidebarContent.setBackground(BG_SIDEBAR);
        sidebarContent.setBorder(new EmptyBorder(16, 14, 14, 14));

        // Search field with icon
        JPanel searchWrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_INPUT);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 10, 10));
                drawSearchIcon(g2, 8, 8, 14, TEXT_MUTED);
                g2.dispose();
            }
        };
        searchWrapper.setOpaque(false);
        searchWrapper.setMaximumSize(new Dimension(210, 34));
        searchWrapper.setPreferredSize(new Dimension(210, 34));
        searchWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        searchField = new JTextField();
        searchField.setOpaque(false);
        searchField.setForeground(TEXT_PRIMARY);
        searchField.setCaretColor(TEXT_PRIMARY);
        searchField.setFont(F_SMALL);
        searchField.setBorder(new EmptyBorder(7, 28, 7, 10));

        searchField.setText("Search patients...");
        searchField.setForeground(TEXT_MUTED);
        searchField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (searchField.getForeground().equals(TEXT_MUTED)) {
                    searchField.setText("");
                    searchField.setForeground(TEXT_PRIMARY);
                }
            }
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("Search patients...");
                    searchField.setForeground(TEXT_MUTED);
                    searchQuery = "";
                }
            }
        });
        searchField.addActionListener(e -> {
            searchQuery = searchField.getText().trim();
            if (!searchQuery.isEmpty() && !searchField.getForeground().equals(TEXT_MUTED)) {
                showSearchResults(searchQuery);
            }
        });

        searchWrapper.add(searchField, BorderLayout.CENTER);
        sidebarContent.add(searchWrapper);
        sidebarContent.add(Box.createVerticalStrut(18));

        // Section header
        JLabel hdr = new JLabel("  WARD NAVIGATION");
        hdr.setFont(F_SECTION_HDR);
        hdr.setForeground(TEXT_DIM);
        hdr.setAlignmentX(Component.LEFT_ALIGNMENT);
        hdr.setMaximumSize(new Dimension(210, 18));
        sidebarContent.add(hdr);
        sidebarContent.add(Box.createVerticalStrut(8));

        // Add ward button
        JButton addBtn = makeIconButton("Add Ward", BLUE, "plus");
        addBtn.setMaximumSize(new Dimension(210, 36));
        addBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        addBtn.addActionListener(e -> showAddWardDialog());
        sidebarContent.add(addBtn);
        sidebarContent.add(Box.createVerticalStrut(10));

        JScrollPane scroll = new JScrollPane(sidebarContent);
        scroll.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER));
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setPreferredSize(new Dimension(240, 0));
        scroll.getViewport().setBackground(BG_SIDEBAR);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        styleScrollBar(scroll.getVerticalScrollBar());
        return scroll;
    }

    private void styleScrollBar(JScrollBar scrollBar) {
        scrollBar.setPreferredSize(new Dimension(6, 0));
        scrollBar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(185, 192, 208);
                this.trackColor = BG_SIDEBAR;
            }
            @Override
            protected JButton createDecreaseButton(int orientation) { return zeroBtn(); }
            @Override
            protected JButton createIncreaseButton(int orientation) { return zeroBtn(); }
            private JButton zeroBtn() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                b.setMinimumSize(new Dimension(0, 0));
                b.setMaximumSize(new Dimension(0, 0));
                return b;
            }
            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(thumbColor);
                g2.fill(new RoundRectangle2D.Float(r.x + 1, r.y, r.width - 2, r.height, 6, 6));
                g2.dispose();
            }
            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(trackColor);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
        });
    }

    private void refreshSidebar() {
        while (sidebarContent.getComponentCount() > 6) {
            sidebarContent.remove(6);
        }

        for (String wName : tracker.getWardNames()) {
            Ward w = tracker.getWard(wName);
            boolean sel = wName.equals(selectedWard);
            sidebarContent.add(buildWardItem(w, sel));
        }

        sidebarContent.add(Box.createVerticalGlue());
        sidebarContent.revalidate();
        sidebarContent.repaint();
    }

    private JPanel buildWardItem(Ward ward, boolean selected) {
        double rate = ward.getOccupancyRate();
        Color rateColor = rate >= 80 ? RED : rate >= 50 ? YELLOW : GREEN;
        String wardType = ward.getWardType();

        Color typeColor = switch (wardType) {
            case "ICU" -> RED;
            case "Emergency" -> ORANGE;
            case "Pediatrics" -> CYAN;
            case "Maternity" -> PINK;
            case "Surgery" -> PURPLE;
            default -> BLUE;
        };

        JPanel item = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (selected) {
                    // Selected light blue background
                    g2.setColor(new Color(BLUE.getRed(), BLUE.getGreen(), BLUE.getBlue(), 12));
                    g2.fill(new RoundRectangle2D.Float(3, 0, getWidth() - 6, getHeight(), 10, 10));
                    // White card overlay
                    g2.setColor(new Color(255, 255, 255, 180));
                    g2.fill(new RoundRectangle2D.Float(3, 0, getWidth() - 6, getHeight(), 10, 10));
                    // Left accent bar
                    g2.setColor(BLUE);
                    g2.fill(new RoundRectangle2D.Float(0, 6, 3, getHeight() - 12, 4, 4));
                    // Border
                    g2.setColor(new Color(BLUE.getRed(), BLUE.getGreen(), BLUE.getBlue(), 40));
                    g2.setStroke(new BasicStroke(1f));
                    g2.draw(new RoundRectangle2D.Float(3.5f, 0.5f, getWidth() - 7, getHeight() - 1, 10, 10));
                }
                drawWardIcon(g2, 10, getHeight() / 2 - 8, 16, selected ? BLUE : typeColor);
                g2.dispose();
            }
        };
        item.setOpaque(false);
        item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
        item.setBorder(new EmptyBorder(10, 32, 10, 10));
        item.setMaximumSize(new Dimension(210, 72));
        item.setPreferredSize(new Dimension(210, 72));
        item.setMinimumSize(new Dimension(210, 72));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Row 1: Name + type badge
        JPanel row1 = new JPanel(new BorderLayout());
        row1.setOpaque(false);
        row1.setMaximumSize(new Dimension(180, 20));
        row1.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel name = new JLabel(ward.getWardName());
        name.setFont(selected ? F_WARD_SEL : F_WARD);
        name.setForeground(selected ? BLUE : TEXT_PRIMARY);

        JLabel typeBadge = new JLabel(wardType) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(typeColor.getRed(), typeColor.getGreen(), typeColor.getBlue(), 18));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        typeBadge.setFont(F_BADGE);
        typeBadge.setForeground(typeColor);
        typeBadge.setBorder(new EmptyBorder(2, 6, 2, 6));
        typeBadge.setOpaque(false);

        row1.add(name, BorderLayout.WEST);
        row1.add(typeBadge, BorderLayout.EAST);
        item.add(row1);
        item.add(Box.createVerticalStrut(4));

        // Row 2: Bed count
        JLabel info = new JLabel(ward.getFreeCount() + " free  \u2022  " + ward.getTotalBeds() + " total");
        info.setFont(F_TINY);
        info.setForeground(TEXT_SECONDARY);
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.add(info);
        item.add(Box.createVerticalStrut(6));

        // Row 3: Progress bar
        JPanel bar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(220, 225, 235));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), 5, 5, 5));
                int fillWidth = (int) (getWidth() * rate / 100.0);
                if (fillWidth > 0) {
                    g2.setColor(rateColor);
                    g2.fill(new RoundRectangle2D.Float(0, 0, fillWidth, 5, 5, 5));
                }
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(175, 5));
        bar.setMaximumSize(new Dimension(175, 5));
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.add(bar);

        item.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                selectedWard = ward.getWardName();
                refreshAll();
            }
        });

        return item;
    }

    // ══════════════════════════════════════════════════════
    //  CENTER PANEL
    // ══════════════════════════════════════════════════════

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 0));
        center.setBackground(BG_MAIN);

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(BG_MAIN);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(14, 24, 12, 24));

        // Left: ward title
        JPanel titleGroup = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                drawBedIcon(g2, 0, 4, 20, BLUE);
                g2.dispose();
            }
        };
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.setOpaque(false);

        wardTitle = new JLabel("  Select a Ward");
        wardTitle.setFont(F_SECTION);
        wardTitle.setForeground(TEXT_PRIMARY);

        wardSubtitle = new JLabel("  ");
        wardSubtitle.setFont(F_TINY);
        wardSubtitle.setForeground(TEXT_SECONDARY);

        titleGroup.add(wardTitle);
        titleGroup.add(Box.createVerticalStrut(2));
        titleGroup.add(wardSubtitle);

        topBar.add(titleGroup, BorderLayout.WEST);

        // Right: action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        JButton admitBtn     = makeIconButton("Admit",     GREEN,  "admit");
        JButton autoBtn      = makeIconButton("Auto",      PURPLE, "auto");
        JButton reserveBtn   = makeIconButton("Reserve",   YELLOW, "reserve");
        JButton dischargeBtn = makeIconButton("Discharge", RED,    "discharge");
        JButton transferBtn  = makeIconButton("Transfer",  CYAN,   "transfer");

        admitBtn.addActionListener(e -> showAdmitDialog());
        autoBtn.addActionListener(e -> showAutoAdmitDialog());
        reserveBtn.addActionListener(e -> showReserveDialog());
        dischargeBtn.addActionListener(e -> showDischargeDialog());
        transferBtn.addActionListener(e -> showTransferDialog());

        actions.add(admitBtn);
        actions.add(autoBtn);
        actions.add(reserveBtn);
        actions.add(dischargeBtn);
        actions.add(transferBtn);

        topBar.add(actions, BorderLayout.EAST);
        center.add(topBar, BorderLayout.NORTH);

        // Split: bed grid + activity log
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setBackground(BG_MAIN);
        split.setBorder(null);
        split.setDividerSize(6);
        split.setDividerLocation(440);
        split.setResizeWeight(0.75);
        split.setContinuousLayout(true);

        // Bed grid with WrapLayout
        bedGridPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 12, 12));
        bedGridPanel.setBackground(BG_MAIN);
        bedGridPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JScrollPane gridScroll = new JScrollPane(bedGridPanel);
        gridScroll.setBorder(null);
        gridScroll.getViewport().setBackground(BG_MAIN);
        gridScroll.getVerticalScrollBar().setUnitIncrement(16);
        styleScrollBar(gridScroll.getVerticalScrollBar());
        // Re-layout on viewport resize to make WrapLayout work
        gridScroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                SwingUtilities.invokeLater(() -> {
                    bedGridPanel.revalidate();
                    bedGridPanel.repaint();
                });
            }
        });
        split.setTopComponent(gridScroll);

        // Activity log
        split.setBottomComponent(buildActivityLog());

        center.add(split, BorderLayout.CENTER);

        // Bottom: Legend
        center.add(buildLegendBar(), BorderLayout.SOUTH);

        return center;
    }

    // ── Bed Grid ─────────────────────────────────────────

    private void refreshBedGrid() {
        bedGridPanel.removeAll();

        if (selectedWard == null || tracker.getWard(selectedWard) == null) {
            wardTitle.setText("  Select a Ward");
            wardSubtitle.setText("  ");
            bedGridPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
            JLabel empty = new JLabel("\u2190 Choose a ward from the sidebar to view beds");
            empty.setForeground(TEXT_MUTED);
            empty.setFont(F_BODY);
            bedGridPanel.add(empty);
            bedGridPanel.revalidate();
            bedGridPanel.repaint();
            return;
        }

        Ward ward = tracker.getWard(selectedWard);
        wardTitle.setText("  " + selectedWard + " Ward");
        wardSubtitle.setText(String.format("  Type: %s   \u2022   Total: %d   \u2022   Free: %d   \u2022   Occupied: %d   \u2022   Reserved: %d   \u2022   Rate: %.1f%%",
                ward.getWardType(), ward.getTotalBeds(), ward.getFreeCount(),
                ward.getOccupiedCount(), ward.getReservedCount(), ward.getOccupancyRate()));

        // Use WrapLayout so bed cards flow into multiple rows
        bedGridPanel.setLayout(new WrapLayout(FlowLayout.LEFT, 12, 12));
        bedGridPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        for (Bed bed : ward.getBeds().values()) {
            bedGridPanel.add(buildBedCard(bed));
        }

        bedGridPanel.revalidate();
        bedGridPanel.repaint();
    }

    private JPanel buildBedCard(Bed bed) {
        Color cardBg, cardBorder, accent;
        String statusText;

        switch (bed.getStatus()) {
            case FREE -> {
                cardBg = new Color(240, 253, 248);
                cardBorder = new Color(190, 235, 218);
                accent = GREEN;
                statusText = "Available";
            }
            case RESERVED -> {
                cardBg = new Color(255, 251, 240);
                cardBorder = new Color(240, 220, 170);
                accent = YELLOW;
                statusText = "Reserved";
            }
            case OCCUPIED -> {
                cardBg = new Color(255, 243, 244);
                cardBorder = new Color(240, 195, 200);
                accent = RED;
                statusText = "Occupied";
            }
            default -> {
                cardBg = BG_CARD; cardBorder = BORDER; accent = TEXT_MUTED;
                statusText = "?";
            }
        }

        final Color hoverBg = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 18);
        final boolean[] hovered = {false};

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Shadow
                g2.setColor(new Color(0, 0, 0, hovered[0] ? 16 : 8));
                g2.fill(new RoundRectangle2D.Float(2, 3, getWidth() - 3, getHeight() - 2, 14, 14));
                // Card background
                g2.setColor(hovered[0] ? new Color(
                    Math.min(255, cardBg.getRed() - 5),
                    Math.min(255, cardBg.getGreen() - 5),
                    Math.min(255, cardBg.getBlue() - 3)) : cardBg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 2, getHeight() - 3, 14, 14));
                // Border
                g2.setColor(hovered[0] ? accent : cardBorder);
                g2.setStroke(new BasicStroke(hovered[0] ? 1.5f : 1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 3, getHeight() - 4, 14, 14));

                // Status indicator top right
                if (bed.getStatus() == BedStatus.OCCUPIED) {
                    g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30));
                    g2.fillOval(getWidth() - 24, 10, 12, 12);
                    g2.setColor(accent);
                    g2.fillOval(getWidth() - 21, 13, 6, 6);
                } else if (bed.getStatus() == BedStatus.RESERVED) {
                    drawClockIcon(g2, getWidth() - 24, 10, 12, accent);
                } else {
                    drawShieldCheck(g2, getWidth() - 24, 10, 12, accent);
                }

                // Watermark bed icon
                Color wmColor = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 12);
                drawBedIcon(g2, getWidth() - 40, getHeight() - 28, 28, wmColor);

                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(12, 14, 14, 14));
        card.setPreferredSize(new Dimension(160, 105));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Bed ID
        JLabel idLbl = new JLabel(bed.getBedId());
        idLbl.setFont(F_BED_ID);
        idLbl.setForeground(TEXT_PRIMARY);
        idLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Status text
        JLabel statusLbl = new JLabel(statusText);
        statusLbl.setFont(F_TINY);
        statusLbl.setForeground(accent);
        statusLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Patient info
        String patInfo = "\u2014";
        if (bed.getPatient() != null) {
            patInfo = bed.getPatient().getName();
        }
        JLabel patLbl = new JLabel(patInfo);
        patLbl.setFont(F_SMALL);
        patLbl.setForeground(TEXT_SECONDARY);
        patLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Patient ID
        String pid = bed.getPatient() != null ? bed.getPatient().getPatientId() : "";
        JLabel pidLbl = new JLabel(pid);
        pidLbl.setFont(F_TINY);
        pidLbl.setForeground(TEXT_MUTED);
        pidLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(idLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(statusLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(patLbl);
        card.add(pidLbl);

        card.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showBedActions(bed); }
            public void mouseEntered(MouseEvent e) { hovered[0] = true;  card.repaint(); }
            public void mouseExited(MouseEvent e)  { hovered[0] = false; card.repaint(); }
        });

        return card;
    }

    // ── Activity Log Panel ───────────────────────────────

    private JPanel buildActivityLog() {
        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(BG_CARD);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(BORDER);
                g2.fillRect(0, 0, getWidth(), 1);
                g2.dispose();
            }
        };
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(10, 20, 8, 20));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                drawLogIcon(g2, 0, 1, 14, TEXT_SECONDARY);
                g2.dispose();
            }
        };
        titleRow.setOpaque(false);
        titleRow.setBorder(new EmptyBorder(0, 0, 8, 0));

        JLabel title = new JLabel("  Activity Log");
        title.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        title.setForeground(TEXT_PRIMARY);
        titleRow.add(title);
        wrapper.add(titleRow, BorderLayout.NORTH);

        activityPanel = new JPanel();
        activityPanel.setLayout(new BoxLayout(activityPanel, BoxLayout.Y_AXIS));
        activityPanel.setBackground(BG_CARD);

        JScrollPane scroll = new JScrollPane(activityPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_CARD);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        styleScrollBar(scroll.getVerticalScrollBar());
        wrapper.add(scroll, BorderLayout.CENTER);

        return wrapper;
    }

    private void refreshActivityLog() {
        activityPanel.removeAll();
        List<ActivityLogEntry> recent = tracker.getRecentActivity(50);

        for (int i = recent.size() - 1; i >= 0; i--) {
            ActivityLogEntry entry = recent.get(i);
            activityPanel.add(buildLogEntry(entry));
        }

        if (recent.isEmpty()) {
            JLabel empty = new JLabel("  No activity yet.");
            empty.setFont(F_SMALL);
            empty.setForeground(TEXT_MUTED);
            activityPanel.add(empty);
        }

        activityPanel.revalidate();
        activityPanel.repaint();
    }

    private JPanel buildLogEntry(ActivityLogEntry entry) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(4, 0, 4, 0));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        Color dotColor = switch (entry.getAction()) {
            case ADMIT          -> GREEN;
            case DISCHARGE      -> RED;
            case RESERVE        -> YELLOW;
            case TRANSFER       -> CYAN;
            case CANCEL_RESERVE -> ORANGE;
            case ADD_WARD       -> BLUE;
            case REMOVE_WARD    -> PINK;
        };

        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(dotColor.getRed(), dotColor.getGreen(), dotColor.getBlue(), 25));
                g2.fillOval(1, 3, 12, 12);
                g2.setColor(dotColor);
                g2.fillOval(4, 6, 6, 6);
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(14, 18));

        JLabel time = new JLabel(entry.getFormattedTime());
        time.setFont(F_MONO);
        time.setForeground(TEXT_MUTED);
        time.setPreferredSize(new Dimension(62, 18));

        JLabel action = new JLabel(entry.getAction().getLabel());
        action.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 11));
        action.setForeground(dotColor);
        action.setPreferredSize(new Dimension(130, 18));

        JLabel detail = new JLabel(entry.getDetails());
        detail.setFont(F_SMALL);
        detail.setForeground(TEXT_SECONDARY);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        left.setOpaque(false);
        left.add(dot);
        left.add(time);
        left.add(action);

        row.add(left, BorderLayout.WEST);
        row.add(detail, BorderLayout.CENTER);

        return row;
    }

    // ── Legend Bar ────────────────────────────────────────

    private JPanel buildLegendBar() {
        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(BG_CARD);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(BORDER);
                g2.fillRect(0, 0, getWidth(), 1);
                g2.dispose();
            }
        };
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(8, 24, 8, 24));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        bar.setOpaque(false);

        bar.add(legendDot(GREEN,  "Available"));
        bar.add(legendDot(YELLOW, "Reserved"));
        bar.add(legendDot(RED,    "Occupied"));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setOpaque(false);
        JLabel hint = new JLabel("Click any bed card for quick actions");
        hint.setFont(F_TINY);
        hint.setForeground(TEXT_DIM);
        right.add(hint);

        wrapper.add(bar, BorderLayout.WEST);
        wrapper.add(right, BorderLayout.EAST);
        return wrapper;
    }

    private JPanel legendDot(Color color, String label) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        JPanel circle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
                g2.fillOval(0, 2, 14, 14);
                g2.setColor(color);
                g2.fillOval(3, 5, 8, 8);
                g2.dispose();
            }
        };
        circle.setOpaque(false);
        circle.setPreferredSize(new Dimension(14, 18));
        JLabel lbl = new JLabel(label);
        lbl.setFont(F_SMALL);
        lbl.setForeground(TEXT_SECONDARY);
        p.add(circle);
        p.add(lbl);
        return p;
    }

    // ══════════════════════════════════════════════════════
    //  BUTTON FACTORY
    // ══════════════════════════════════════════════════════

    private JButton makeIconButton(String text, Color accent, String iconType) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg;
                if (getModel().isPressed())       bg = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40);
                else if (getModel().isRollover()) bg = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 25);
                else                              bg = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 12);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                // Border
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(),
                        getModel().isRollover() ? 50 : 30));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 10, 10));
                // Icon
                int iconX = 10, iconY = getHeight()/2 - 6;
                switch (iconType) {
                    case "admit"     -> drawAdmitIcon(g2, iconX, iconY, 12, accent);
                    case "auto"      -> drawAutoIcon(g2, iconX, iconY, 12, accent);
                    case "reserve"   -> drawReserveIcon(g2, iconX, iconY, 12, accent);
                    case "discharge" -> drawDischargeIcon(g2, iconX, iconY, 12, accent);
                    case "transfer"  -> drawTransferIcon(g2, iconX, iconY, 12, accent);
                    case "plus"      -> drawPlusIcon(g2, iconX, iconY, 12, accent);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(F_BTN);
        btn.setForeground(TEXT_PRIMARY);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 26, 8, 14));
        return btn;
    }

    // ══════════════════════════════════════════════════════
    //  DIALOGS
    // ══════════════════════════════════════════════════════

    private JTextField styledField(int cols) {
        JTextField f = new JTextField(cols);
        f.setBackground(BG_INPUT);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(TEXT_PRIMARY);
        f.setFont(F_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(8, 10, 8, 10)
        ));
        return f;
    }

    private JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(BG_INPUT);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(F_BODY);
        return cb;
    }

    private JLabel dialogLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT_PRIMARY);
        l.setFont(F_BODY);
        return l;
    }

    private JPanel dialogPanel(int rows) {
        JPanel p = new JPanel(new GridLayout(rows, 2, 12, 10));
        p.setBackground(BG_CARD);
        p.setBorder(new EmptyBorder(14, 14, 14, 14));
        return p;
    }

    // ── Add Ward ─────────────────────────────────────────

    private void showAddWardDialog() {
        JPanel p = dialogPanel(3);
        JTextField nameF = styledField(12);
        String[] types = {"General", "ICU", "Emergency", "Pediatrics", "Maternity", "Surgery", "Oncology"};
        JComboBox<String> typeF = styledCombo(types);
        JTextField bedsF = styledField(5);

        p.add(dialogLabel("Ward Name:"));   p.add(nameF);
        p.add(dialogLabel("Ward Type:"));   p.add(typeF);
        p.add(dialogLabel("Number of Beds:")); p.add(bedsF);

        int r = JOptionPane.showConfirmDialog(this, p, "Add New Ward",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r == JOptionPane.OK_OPTION) {
            String name = nameF.getText().trim();
            String type = (String) typeF.getSelectedItem();
            String bedsStr = bedsF.getText().trim();
            if (name.isEmpty() || bedsStr.isEmpty()) { showMsg("Error", "Fill all fields.", RED); return; }
            try {
                int n = Integer.parseInt(bedsStr);
                if (tracker.addWard(name, type, n)) {
                    selectedWard = name;
                    refreshAll();
                    showMsg("Success", "Ward '" + name + "' added with " + n + " beds.", GREEN);
                } else {
                    showMsg("Error", "Ward already exists or invalid count.", RED);
                }
            } catch (NumberFormatException ex) {
                showMsg("Error", "Invalid number.", RED);
            }
        }
    }

    private void showAdmitDialog() {
        if (selectedWard == null) { showMsg("Error", "Select a ward first.", RED); return; }

        JPanel p = dialogPanel(5);
        JTextField bedF  = styledField(10);
        JTextField nameF = styledField(12);
        JTextField ageF  = styledField(5);
        JComboBox<String> genderF = styledCombo(new String[]{"Male", "Female", "Other"});
        JTextField diagF = styledField(15);

        p.add(dialogLabel("Bed ID (e.g. " + selectedWard + "-1):"));  p.add(bedF);
        p.add(dialogLabel("Patient Name:"));   p.add(nameF);
        p.add(dialogLabel("Age:"));            p.add(ageF);
        p.add(dialogLabel("Gender:"));         p.add(genderF);
        p.add(dialogLabel("Diagnosis:"));      p.add(diagF);

        int r = JOptionPane.showConfirmDialog(this, p, "Admit Patient \u2014 " + selectedWard,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r == JOptionPane.OK_OPTION) {
            String bed = bedF.getText().trim(), name = nameF.getText().trim();
            if (bed.isEmpty() || name.isEmpty()) { showMsg("Error", "Fill required fields.", RED); return; }
            int age = 0;
            try { age = Integer.parseInt(ageF.getText().trim()); } catch (Exception ignored) {}
            String gender = (String) genderF.getSelectedItem();
            String diag = diagF.getText().trim();
            if (diag.isEmpty()) diag = "\u2014";

            Patient patient = new Patient(name, age, gender, "", diag);
            if (tracker.admitPatient(selectedWard, bed, patient)) {
                refreshAll();
                showMsg("Success", "Patient '" + name + "' admitted to " + bed, GREEN);
            } else {
                showMsg("Error", "Cannot admit \u2014 bed may be occupied or not found.", RED);
            }
        }
    }

    private void showAutoAdmitDialog() {
        if (selectedWard == null) { showMsg("Error", "Select a ward first.", RED); return; }

        JPanel p = dialogPanel(4);
        JTextField nameF = styledField(12);
        JTextField ageF  = styledField(5);
        JComboBox<String> genderF = styledCombo(new String[]{"Male", "Female", "Other"});
        JTextField diagF = styledField(15);

        p.add(dialogLabel("Patient Name:"));   p.add(nameF);
        p.add(dialogLabel("Age:"));            p.add(ageF);
        p.add(dialogLabel("Gender:"));         p.add(genderF);
        p.add(dialogLabel("Diagnosis:"));      p.add(diagF);

        int r = JOptionPane.showConfirmDialog(this, p, "Auto-Admit \u2014 " + selectedWard,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r == JOptionPane.OK_OPTION) {
            String name = nameF.getText().trim();
            if (name.isEmpty()) { showMsg("Error", "Enter patient name.", RED); return; }
            int age = 0;
            try { age = Integer.parseInt(ageF.getText().trim()); } catch (Exception ignored) {}
            String gender = (String) genderF.getSelectedItem();
            String diag = diagF.getText().trim();
            if (diag.isEmpty()) diag = "\u2014";

            Patient patient = new Patient(name, age, gender, "", diag);
            String bedId = tracker.admitPatientAuto(selectedWard, patient);
            if (bedId != null) {
                refreshAll();
                showMsg("Success", "'" + name + "' auto-assigned to bed " + bedId, GREEN);
            } else {
                showMsg("Error", "No free beds in " + selectedWard, RED);
            }
        }
    }

    private void showReserveDialog() {
        if (selectedWard == null) { showMsg("Error", "Select a ward first.", RED); return; }

        JPanel p = dialogPanel(2);
        JTextField bedF = styledField(10);
        JTextField nameF = styledField(12);

        p.add(dialogLabel("Bed ID:"));        p.add(bedF);
        p.add(dialogLabel("Patient Name:"));  p.add(nameF);

        int r = JOptionPane.showConfirmDialog(this, p, "Reserve Bed \u2014 " + selectedWard,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r == JOptionPane.OK_OPTION) {
            String bed = bedF.getText().trim(), name = nameF.getText().trim();
            if (bed.isEmpty() || name.isEmpty()) { showMsg("Error", "Fill all fields.", RED); return; }
            if (tracker.reserveBed(selectedWard, bed, name)) {
                refreshAll();
                showMsg("Success", "Bed " + bed + " reserved for '" + name + "'", GREEN);
            } else {
                showMsg("Error", "Cannot reserve \u2014 bed not free or not found.", RED);
            }
        }
    }

    private void showDischargeDialog() {
        if (selectedWard == null) { showMsg("Error", "Select a ward first.", RED); return; }

        JPanel p = dialogPanel(1);
        JTextField bedF = styledField(10);
        p.add(dialogLabel("Bed ID:"));  p.add(bedF);

        int r = JOptionPane.showConfirmDialog(this, p, "Discharge \u2014 " + selectedWard,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r == JOptionPane.OK_OPTION) {
            String bed = bedF.getText().trim();
            if (bed.isEmpty()) { showMsg("Error", "Enter bed ID.", RED); return; }
            if (tracker.dischargePatient(selectedWard, bed)) {
                refreshAll();
                showMsg("Success", "Patient discharged from " + bed, GREEN);
            } else {
                showMsg("Error", "Cannot discharge \u2014 bed is free or not found.", RED);
            }
        }
    }

    private void showTransferDialog() {
        JPanel p = dialogPanel(4);
        String[] wards = tracker.getWardNames().toArray(new String[0]);

        JComboBox<String> fromWard = styledCombo(wards);
        JTextField fromBed = styledField(10);
        JComboBox<String> toWard = styledCombo(wards);
        JTextField toBed = styledField(10);

        if (selectedWard != null) fromWard.setSelectedItem(selectedWard);

        p.add(dialogLabel("From Ward:"));  p.add(fromWard);
        p.add(dialogLabel("From Bed ID:")); p.add(fromBed);
        p.add(dialogLabel("To Ward:"));    p.add(toWard);
        p.add(dialogLabel("To Bed ID:"));  p.add(toBed);

        int r = JOptionPane.showConfirmDialog(this, p, "Transfer Patient",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r == JOptionPane.OK_OPTION) {
            String fw = (String) fromWard.getSelectedItem();
            String fb = fromBed.getText().trim();
            String tw = (String) toWard.getSelectedItem();
            String tb = toBed.getText().trim();
            if (fb.isEmpty() || tb.isEmpty()) { showMsg("Error", "Fill all fields.", RED); return; }
            if (tracker.transferPatient(fw, fb, tw, tb)) {
                refreshAll();
                showMsg("Success", "Patient transferred from " + fb + " to " + tb, GREEN);
            } else {
                showMsg("Error", "Transfer failed \u2014 check bed statuses.", RED);
            }
        }
    }

    // ── Bed Quick Actions ────────────────────────────────

    private void showBedActions(Bed bed) {
        StringBuilder msg = new StringBuilder();
        msg.append("Bed: ").append(bed.getBedId()).append("\n");
        msg.append("Status: ").append(bed.getStatus()).append("\n");
        if (bed.getPatient() != null) {
            Patient p = bed.getPatient();
            msg.append("\n\u2500\u2500\u2500 Patient Details \u2500\u2500\u2500\n");
            msg.append("Name: ").append(p.getName()).append("\n");
            msg.append("ID: ").append(p.getPatientId()).append("\n");
            msg.append("Age: ").append(p.getAge() > 0 ? p.getAge() : "\u2014").append("\n");
            msg.append("Gender: ").append(p.getGender()).append("\n");
            msg.append("Diagnosis: ").append(p.getDiagnosis()).append("\n");
            msg.append("Admitted: ").append(p.getFormattedAdmissionTime()).append("\n");
        }

        switch (bed.getStatus()) {
            case FREE -> {
                String[] opts = {"Admit Patient", "Reserve Bed", "Cancel"};
                int c = JOptionPane.showOptionDialog(this, msg.toString(), "Bed " + bed.getBedId(),
                        JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opts, opts[0]);
                if (c == 0) {
                    String name = JOptionPane.showInputDialog(this, "Patient name:");
                    if (name != null && !name.trim().isEmpty()) {
                        tracker.admitPatient(selectedWard, bed.getBedId(), name.trim());
                        refreshAll();
                    }
                } else if (c == 1) {
                    String name = JOptionPane.showInputDialog(this, "Reserve for patient:");
                    if (name != null && !name.trim().isEmpty()) {
                        tracker.reserveBed(selectedWard, bed.getBedId(), name.trim());
                        refreshAll();
                    }
                }
            }
            case RESERVED -> {
                String[] opts = {"Confirm Admission", "Cancel Reservation", "Close"};
                int c = JOptionPane.showOptionDialog(this, msg.toString(), "Bed " + bed.getBedId(),
                        JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, opts, opts[0]);
                if (c == 0) {
                    tracker.admitPatient(selectedWard, bed.getBedId(), bed.getPatient());
                    refreshAll();
                } else if (c == 1) {
                    tracker.dischargePatient(selectedWard, bed.getBedId());
                    refreshAll();
                }
            }
            case OCCUPIED -> {
                String[] opts = {"Discharge Patient", "Transfer Patient", "Close"};
                int c = JOptionPane.showOptionDialog(this, msg.toString(), "Bed " + bed.getBedId(),
                        JOptionPane.DEFAULT_OPTION, JOptionPane.ERROR_MESSAGE, null, opts, opts[0]);
                if (c == 0) {
                    tracker.dischargePatient(selectedWard, bed.getBedId());
                    refreshAll();
                } else if (c == 1) {
                    showTransferDialog();
                }
            }
        }
    }

    // ── Search Results ───────────────────────────────────

    private void showSearchResults(String query) {
        Map<String, List<Bed>> results = tracker.searchPatients(query);

        if (results.isEmpty()) {
            showMsg("Search", "No patients found matching '" + query + "'.", YELLOW);
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Search results for: '").append(query).append("'\n\n");

        for (Map.Entry<String, List<Bed>> entry : results.entrySet()) {
            sb.append("\u25B6 Ward: ").append(entry.getKey()).append("\n");
            for (Bed bed : entry.getValue()) {
                Patient p = bed.getPatient();
                sb.append("   Bed ").append(bed.getBedId())
                  .append(" \u2014 ").append(p.getName())
                  .append(" (").append(p.getPatientId()).append(")")
                  .append(" [").append(bed.getStatus()).append("]\n");
            }
            sb.append("\n");
        }

        JTextArea ta = new JTextArea(sb.toString());
        ta.setEditable(false);
        ta.setBackground(BG_CARD);
        ta.setForeground(TEXT_PRIMARY);
        ta.setFont(F_MONO);
        ta.setRows(12);
        ta.setColumns(45);

        JScrollPane sp = new JScrollPane(ta);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));

        JOptionPane.showMessageDialog(this, sp, "Patient Search Results", JOptionPane.INFORMATION_MESSAGE);
    }

    // ══════════════════════════════════════════════════════
    //  REFRESH ALL
    // ══════════════════════════════════════════════════════

    private void refreshAll() {
        refreshStats();
        refreshSidebar();
        refreshBedGrid();
        refreshActivityLog();
    }

    private void refreshStats() {
        statWards.setText(String.valueOf(tracker.getWardCount()));
        statTotal.setText(String.valueOf(tracker.getTotalBeds()));
        statFree.setText(String.valueOf(tracker.getTotalFree()));
        statOcc.setText(String.valueOf(tracker.getTotalOccupied()));
        statRes.setText(String.valueOf(tracker.getTotalReserved()));
        statRate.setText(String.format("%.0f%%", tracker.getOverallOccupancyRate()));
    }

    // ── Message Toast ────────────────────────────────────

    private void showMsg(String title, String msg, Color color) {
        JPanel p = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.setColor(color);
                g2.fill(new RoundRectangle2D.Float(0, 0, 3, getHeight(), 4, 4));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(12, 14, 12, 14));

        JPanel iconPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 20));
                g2.fillOval(0, 2, 24, 24);
                drawMedicalCross(g2, 2, 4, 20, color);
                g2.dispose();
            }
        };
        iconPanel.setOpaque(false);
        iconPanel.setPreferredSize(new Dimension(24, 28));

        JLabel lbl = new JLabel("<html><b style='color:" + colorToHex(color) + "'>" + title + "</b><br><span style='color:#5a6478'>" + msg + "</span></html>");
        lbl.setFont(F_BODY);
        lbl.setForeground(TEXT_PRIMARY);

        p.add(iconPanel, BorderLayout.WEST);
        p.add(lbl, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(this, p, title, JOptionPane.PLAIN_MESSAGE);
    }

    private String colorToHex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    // ══════════════════════════════════════════════════════
    //  DEMO DATA
    // ══════════════════════════════════════════════════════

    private void seedDemoData() {
        tracker.addWard("ICU", "ICU", 5);
        tracker.addWard("General", "General", 10);
        tracker.addWard("Pediatrics", "Pediatrics", 6);
        tracker.addWard("Maternity", "Maternity", 4);
        tracker.addWard("Emergency", "Emergency", 8);

        tracker.admitPatient("ICU", "ICU-1",
                new Patient("Rahul Sharma", 45, "Male", "9876543210", "Cardiac Arrest"));
        tracker.admitPatient("ICU", "ICU-2",
                new Patient("Priya Patel", 38, "Female", "9876543211", "Respiratory Failure"));
        tracker.admitPatient("ICU", "ICU-3",
                new Patient("Amit Singh", 62, "Male", "9876543212", "Post-Surgery (Bypass)"));

        tracker.admitPatient("General", "General-1",
                new Patient("Sunita Verma", 29, "Female", "9876543213", "Dengue Fever"));
        tracker.admitPatient("General", "General-4",
                new Patient("Rajesh Kumar", 55, "Male", "9876543214", "Fracture (Left Leg)"));
        tracker.admitPatient("General", "General-6",
                new Patient("Meena Iyer", 42, "Female", "9876543215", "Pneumonia"));

        tracker.admitPatientAuto("Pediatrics",
                new Patient("Baby Arjun", 2, "Male", "9876543216", "High Fever"));
        tracker.admitPatientAuto("Pediatrics",
                new Patient("Child Meera", 7, "Female", "9876543217", "Asthma Attack"));

        tracker.admitPatient("Maternity", "Maternity-1",
                new Patient("Lakshmi Devi", 26, "Female", "9876543218", "Normal Delivery"));

        tracker.admitPatient("Emergency", "Emergency-1",
                new Patient("Vikram Reddy", 33, "Male", "9876543219", "Road Accident"));
        tracker.admitPatient("Emergency", "Emergency-2",
                new Patient("Anita Desai", 48, "Female", "9876543220", "Burns (2nd Degree)"));

        tracker.reserveBed("ICU", "ICU-4", new Patient("Deepak Rao", 58, "Male", "", "Planned ICU Transfer"));
        tracker.reserveBed("General", "General-7", new Patient("Neha Gupta", 35, "Female", "", "Post-Op Recovery"));
        tracker.reserveBed("Emergency", "Emergency-5", new Patient("Karan Malhotra", 41, "Male", "", "Incoming Trauma"));
    }

    // ══════════════════════════════════════════════════════
    //  MAIN
    // ══════════════════════════════════════════════════════

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Light theme for dialogs
        UIManager.put("OptionPane.background", BG_CARD);
        UIManager.put("Panel.background", BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);

        SwingUtilities.invokeLater(() -> new HospitalGUI().setVisible(true));
    }
}
