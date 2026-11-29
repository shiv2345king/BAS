package com.bas.ui;

import com.bas.config.AppColors;
import com.bas.dao.UserDAO;
import com.bas.model.User;
import com.bas.ui.components.BookLogo;
import com.bas.ui.components.BrandArtPanel;
import com.bas.ui.components.FadeIn;
import com.bas.ui.components.Icons;
import com.bas.ui.components.ImageFactory;
import com.bas.ui.components.RoundedButton;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Main application login screen (DFD 0.1 Login + self-registration for all roles).
 * Animated brand scene on the left; modern sign-in card on the right.
 */
public class LoginFrame extends JFrame {

    private final InputField txtUsername = new InputField("user", "Enter your username", false);
    private final InputField txtPassword = new InputField("lock", "Enter your password", true);
    private final ErrorBanner errorBanner = new ErrorBanner();
    private final UserDAO userDAO = new UserDAO();
    private RoundedButton btnLogin;
    private ShakePanel cardHolder;
    private boolean busy = false;
    private String selectedRole = null;
    private final java.util.List<RoleCard> roleCards = new java.util.ArrayList<>();

    public LoginFrame() {
        super("Bookshop Automation Software (BAS) — Heritage Bookstore");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(Math.min(1240, java.awt.Toolkit.getDefaultToolkit().getScreenSize().width - 30),
                Math.min(790, java.awt.Toolkit.getDefaultToolkit().getScreenSize().height - 50));
        setMinimumSize(new Dimension(980, 700));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppColors.BEIGE_CANVAS);

        JPanel main = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.gridy = 0;
        g.weighty = 1;
        g.gridx = 0;
        g.weightx = 0.46;
        main.add(buildBrandPanel(), g);
        g.gridx = 1;
        g.weightx = 0.54;
        main.add(buildFormSide(), g);
        add(main, BorderLayout.CENTER);

        FadeIn.install(this, null);
        getRootPane().setDefaultButton(null);
    }

    // ------------------------------------------------------------------------------------------
    // LEFT: animated brand scene

    private JPanel buildBrandPanel() {
        BrandArtPanel art = new BrandArtPanel();
        art.setLayout(new GridBagLayout());
        art.setBorder(BorderFactory.createEmptyBorder(30, 44, 30 + BrandArtPanel.shelfHeight(), 44));
        art.setPreferredSize(new Dimension(520, 700));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.insets = new Insets(0, 0, 10, 0);
        art.add(new BookLogo(118), c);

        JLabel brand = new JLabel("H E R I T A G E   B O O K S T O R E", SwingConstants.CENTER);
        brand.setFont(AppColors.sans(600, 12f));
        brand.setForeground(AppColors.BEIGE_GOLD);
        c.gridy++;
        art.add(brand, c);

        JLabel title = new JLabel("Bookshop Automation", SwingConstants.CENTER);
        title.setFont(AppColors.serif(Font.BOLD, 46f));
        title.setForeground(Color.WHITE);
        c.gridy++;
        c.insets = new Insets(4, 0, 0, 0);
        art.add(title, c);

        JLabel sub = new JLabel("Software System  ·  BAS 2.0", SwingConstants.CENTER);
        sub.setFont(AppColors.serif(Font.ITALIC, 22f));
        sub.setForeground(AppColors.BEIGE_GOLD);
        c.gridy++;
        c.insets = new Insets(0, 0, 16, 0);
        art.add(sub, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 16, 0);
        art.add(new OrnamentDivider(), c);

        JLabel quote = new JLabel("<html><div style='text-align:center;width:340px'>\u201CA room without books is like a body without a soul.\u201D</div></html>", SwingConstants.CENTER);
        quote.setFont(AppColors.serif(Font.ITALIC, 21f));
        quote.setForeground(new Color(244, 232, 212));
        c.gridy++;
        c.insets = new Insets(0, 0, 4, 0);
        art.add(quote, c);

        JLabel author = new JLabel("— Marcus Tullius Cicero", SwingConstants.CENTER);
        author.setFont(AppColors.sans(400, 12.5f));
        author.setForeground(new Color(186, 160, 128));
        c.gridy++;
        c.insets = new Insets(0, 0, 18, 0);
        art.add(author, c);

        JLabel dept = new JLabel("<html><div style='text-align:center'>Department of Computer Science &amp; Engineering<br>ESC-591  ·  Software Engineering Lab</div></html>", SwingConstants.CENTER);
        dept.setFont(AppColors.sans(400, 12.5f));
        dept.setForeground(new Color(206, 186, 158));
        c.gridy++;
        c.insets = new Insets(0, 0, 0, 0);
        art.add(dept, c);
        return art;
    }

    // ------------------------------------------------------------------------------------------
    // RIGHT: sign-in card

    private JPanel buildFormSide() {
        JPanel side = new JPanel(new GridBagLayout());
        side.setBackground(AppColors.BEIGE_CANVAS);

        JPanel card = new JPanel();
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(34, 40, 28, 40));

        JLabel hello = new JLabel("Welcome back");
        hello.setFont(AppColors.serif(Font.BOLD, 40f));
        hello.setForeground(AppColors.TEXT_DARK);
        hello.setAlignmentX(LEFT_ALIGNMENT);
        card.add(hello);
        JLabel sub = new JLabel("Sign in to continue to your bookstore workspace");
        sub.setFont(AppColors.FONT_BODY);
        sub.setForeground(AppColors.TEXT_MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        card.add(sub);
        card.add(Box.createVerticalStrut(24));

        card.add(fieldLabel("USERNAME"));
        card.add(Box.createVerticalStrut(6));
        txtUsername.setAlignmentX(LEFT_ALIGNMENT);
        card.add(txtUsername);
        card.add(Box.createVerticalStrut(16));
        card.add(fieldLabel("PASSWORD"));
        card.add(Box.createVerticalStrut(6));
        txtPassword.setAlignmentX(LEFT_ALIGNMENT);
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(10));

        errorBanner.setAlignmentX(LEFT_ALIGNMENT);
        card.add(errorBanner);
        card.add(Box.createVerticalStrut(10));

        btnLogin = new RoundedButton("Sign In", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, Color.WHITE);
        btnLogin.setFont(AppColors.sans(600, 15.5f));
        btnLogin.setCornerRadius(14);
        btnLogin.setPreferredSize(new Dimension(400, 52));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        btnLogin.setAlignmentX(LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> handleLogin());
        card.add(btnLogin);
        ActionListener enter = e -> handleLogin();
        txtUsername.addActionListener(enter);
        txtPassword.addActionListener(enter);

        card.add(Box.createVerticalStrut(12));
        RoundedButton btnRegister = new RoundedButton("Create a new account", AppColors.BEIGE_CANVAS, AppColors.BEIGE_SURFACE, AppColors.BEIGE_PRIMARY);
        btnRegister.setBorderColor(AppColors.BEIGE_BORDER);
        btnRegister.setCornerRadius(14);
        btnRegister.setPreferredSize(new Dimension(400, 46));
        btnRegister.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnRegister.setAlignmentX(LEFT_ALIGNMENT);
        btnRegister.addActionListener(e -> new RegisterDialog(this).setVisible(true));
        card.add(btnRegister);

        card.add(Box.createVerticalStrut(22));
        JLabel demo = new JLabel("SELECT YOUR ROLE");
        demo.setFont(AppColors.sans(600, 11f));
        demo.setForeground(AppColors.TEXT_MUTED);
        demo.setAlignmentX(LEFT_ALIGNMENT);
        card.add(demo);
        card.add(Box.createVerticalStrut(10));

        JPanel grid = new JPanel(new GridLayout(2, 2, 12, 12));
        grid.setOpaque(false);
        grid.setAlignmentX(LEFT_ALIGNMENT);
        roleCards.add(new RoleCard("crown", "Shop Owner", "Insights & control", () -> chooseRole("SHOP_OWNER", 0)));
        roleCards.add(new RoleCard("cart", "Shopkeeper", "POS billing counter", () -> chooseRole("SHOPKEEPER", 1)));
        roleCards.add(new RoleCard("book", "Customer", "Browse & order books", () -> chooseRole("CUSTOMER", 2)));
        roleCards.add(new RoleCard("truck", "Vendor", "Supply & deliveries", () -> chooseRole("VENDOR", 3)));
        for (RoleCard rc : roleCards) grid.add(rc);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));
        card.add(grid);

        cardHolder = new ShakePanel(new BorderLayout());
        cardHolder.setOpaque(false);
        cardHolder.add(card, BorderLayout.CENTER);
        cardHolder.setPreferredSize(new Dimension(480, 700));
        cardHolder.setMinimumSize(new Dimension(440, 640));

        JPanel framed = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                ImageFactory.applyQuality(g);
                g.setColor(new Color(60, 40, 20, 14));
                g.fill(new RoundRectangle2D.Float(3, 8, getWidth() - 6, getHeight() - 6, 30, 30));
                g.setColor(Color.WHITE);
                g.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 4, 28, 28));
                g.setColor(AppColors.BEIGE_BORDER);
                g.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 4, 28, 28));
                g.dispose();
            }
        };
        framed.setOpaque(false);
        framed.add(cardHolder, BorderLayout.CENTER);

        GridBagConstraints gb = new GridBagConstraints();
        gb.insets = new Insets(24, 24, 24, 24);
        side.add(framed, gb);

        JLabel foot = new JLabel("© 2026 Heritage Bookstore  ·  Bookshop Automation System v2.0", SwingConstants.CENTER);
        foot.setFont(AppColors.FONT_SMALL);
        foot.setForeground(AppColors.TEXT_MUTED);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(side, BorderLayout.CENTER);
        foot.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        wrap.add(foot, BorderLayout.SOUTH);
        wrap.setBackground(AppColors.BEIGE_CANVAS);
        side.setOpaque(false);
        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(AppColors.BEIGE_CANVAS);
        bg.add(wrap, BorderLayout.CENTER);
        return bg;
    }

    private JLabel fieldLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(AppColors.sans(600, 11.5f));
        l.setForeground(AppColors.TEXT_MUTED);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    /** Picking a role only highlights it; the user still types their own username and password. */
    private void chooseRole(String roleKey, int index) {
        selectedRole = roleKey;
        for (int i = 0; i < roleCards.size(); i++) roleCards.get(i).setSelected(i == index);
        errorBanner.clear();
        txtUsername.focusField();
    }

    // ------------------------------------------------------------------------------------------
    // Login flow with loading state + shake on failure

    private void handleLogin() {
        if (busy) return;
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        if (selectedRole == null) {
            errorBanner.show("Please select your role first.");
            cardHolder.shake();
            return;
        }
        if (username.isEmpty() || password.isEmpty()) {
            errorBanner.show("Please enter both username and password.");
            cardHolder.shake();
            return;
        }
        busy = true;
        errorBanner.clear();
        btnLogin.setText("Signing in…");
        btnLogin.setEnabled(false);
        Timer t = new Timer(750, e -> {
            User user = userDAO.authenticate(username, password);
            if (user != null && !user.getRole().equalsIgnoreCase(selectedRole)) {
                busy = false;
                btnLogin.setText("Sign In");
                btnLogin.setEnabled(true);
                errorBanner.show("This account is not a " + selectedRole.replace('_', ' ').toLowerCase() + ". Select the right role.");
                cardHolder.shake();
            } else if (user != null) {
                openDashboard(user);
            } else {
                busy = false;
                btnLogin.setText("Sign In");
                btnLogin.setEnabled(true);
                errorBanner.show("Invalid username or password. Please try again.");
                cardHolder.shake();
            }
        });
        t.setRepeats(false);
        t.start();
    }

    private void openDashboard(User user) {
        dispose();
        switch (user.getRole().toUpperCase()) {
            case "SHOP_OWNER":
                new ShopOwnerDashboard(user).setVisible(true);
                break;
            case "SHOPKEEPER":
                new ShopkeeperDashboard(user).setVisible(true);
                break;
            case "CUSTOMER":
                new CustomerDashboard(user).setVisible(true);
                break;
            case "VENDOR":
                new VendorDashboard(user).setVisible(true);
                break;
            default:
                JOptionPane.showMessageDialog(this, "Unknown role: " + user.getRole(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------------------------------
    // Components

    /** Icon-prefixed rounded text input with focus ring, placeholder and (optional) show/hide toggle. */
    private static class InputField extends JPanel {
        private final JTextField field;
        private final String icon;
        private final boolean password;
        private boolean reveal = false;

        InputField(String icon, String placeholder, boolean password) {
            super(new BorderLayout());
            this.icon = icon;
            this.password = password;
            setOpaque(false);
            field = password ? new JPasswordField() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    paintPlaceholder(g, this, placeholder);
                }
            } : new JTextField() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    paintPlaceholder(g, this, placeholder);
                }
            };
            field.setBorder(BorderFactory.createEmptyBorder());
            field.setOpaque(false);
            field.setFont(AppColors.sans(500, 15f));
            field.setForeground(AppColors.TEXT_DARK);
            field.setCaretColor(AppColors.BEIGE_PRIMARY);
            if (password) ((JPasswordField) field).setEchoChar('•');
            field.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
            setBorder(BorderFactory.createEmptyBorder(0, 46, 0, password ? 46 : 14));
            add(field, BorderLayout.CENTER);
            setPreferredSize(new Dimension(400, 52));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
            if (password) {
                setCursor(Cursor.getDefaultCursor());
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (e.getX() > getWidth() - 46) {
                            reveal = !reveal;
                            ((JPasswordField) field).setEchoChar(reveal ? (char) 0 : '•');
                            repaint();
                        }
                    }
                });
            }
        }

        private static void paintPlaceholder(Graphics g, JTextField f, String text) {
            if (f.getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(166, 152, 138));
                g2.setFont(AppColors.sans(400, 15f));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(text, 0, (f.getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        }

        void focusField() {
            field.requestFocusInWindow();
        }

        String getText() {
            return password ? new String(((JPasswordField) field).getPassword()) : field.getText();
        }

        void setText(String s) {
            field.setText(s);
        }

        void addActionListener(ActionListener l) {
            field.addActionListener(l);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            ImageFactory.applyQuality(g);
            boolean focus = field.hasFocus();
            int w = getWidth(), h = getHeight();
            if (focus) {
                g.setColor(new Color(197, 148, 88, 55));
                g.setStroke(new BasicStroke(5f));
                g.draw(new RoundRectangle2D.Float(2.5f, 2.5f, w - 5, h - 5, 16, 16));
            }
            g.setColor(focus ? Color.WHITE : AppColors.BEIGE_SURFACE_LIGHT);
            g.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 14, 14));
            g.setStroke(new BasicStroke(focus ? 1.8f : 1.2f));
            g.setColor(focus ? AppColors.BEIGE_ACCENT : AppColors.BEIGE_BORDER);
            g.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 14, 14));
            Icons.paint((Graphics2D) g.create(), icon, 15, (h - 20) / 2f, 20, focus ? AppColors.BEIGE_ACCENT_HOVER : AppColors.TEXT_MUTED);
            if (password) {
                Icons.paint((Graphics2D) g.create(), reveal ? "eyeoff" : "eye", w - 36, (h - 20) / 2f, 20, AppColors.TEXT_MUTED);
            }
            g.dispose();
        }
    }

    /** Soft red message strip under the form; collapses to nothing when empty. */
    private static class ErrorBanner extends JComponent {
        private String message = "";
        private float alpha = 0f;
        private Timer timer;

        ErrorBanner() {
            setPreferredSize(new Dimension(400, 30));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        }

        void show(String msg) {
            message = msg;
            fadeTo(1f);
        }

        void clear() {
            fadeTo(0f);
        }

        private void fadeTo(float target) {
            if (timer != null) timer.stop();
            timer = new Timer(16, e -> {
                alpha += (target - alpha) * 0.3f;
                if (Math.abs(target - alpha) < 0.02f) {
                    alpha = target;
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            if (alpha <= 0.01f) return;
            Graphics2D g = (Graphics2D) g0.create();
            ImageFactory.applyQuality(g);
            g.setComposite(java.awt.AlphaComposite.SrcOver.derive(alpha));
            g.setColor(AppColors.DANGER_BG);
            g.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
            Icons.paint((Graphics2D) g.create(), "alert", 10, 6, 17, AppColors.DANGER_TERRACOTTA);
            g.setFont(AppColors.sans(500, 12.5f));
            g.setColor(AppColors.DANGER_TERRACOTTA);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(message, 36, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g.dispose();
        }
    }

    /** Clickable role tile used for one-click demo sign-in. */
    private static class RoleCard extends JComponent {
        private final String icon, title, subtitle;
        private boolean hover;
        private boolean selected;
        private float t = 0f;
        private final Timer anim;

        void setSelected(boolean v) {
            selected = v;
            repaint();
        }

        RoleCard(String icon, String title, String subtitle, Runnable action) {
            this.icon = icon;
            this.title = title;
            this.subtitle = subtitle;
            setPreferredSize(new Dimension(190, 74));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            anim = new Timer(14, e -> {
                t += hover ? 0.18f : -0.18f;
                if (t >= 1f || t <= 0f) {
                    t = Math.max(0f, Math.min(1f, t));
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    anim.start();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    anim.start();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    action.run();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            ImageFactory.applyQuality(g);
            int w = getWidth(), h = getHeight();
            int lift = Math.round(t * 2);
            g.translate(0, -lift);
            g.setColor(selected ? new Color(255, 244, 224) : blend(AppColors.BEIGE_SURFACE_LIGHT, new Color(255, 249, 238), t));
            g.fill(new RoundRectangle2D.Float(1, 2, w - 2, h - 5, 16, 16));
            g.setStroke(new BasicStroke(selected ? 2.2f : 1.2f));
            g.setColor(selected ? AppColors.BEIGE_ACCENT : blend(AppColors.BEIGE_BORDER, AppColors.BEIGE_ACCENT, t));
            g.draw(new RoundRectangle2D.Float(1.5f, 2.5f, w - 3, h - 6, 16, 16));
            if (selected) {
                g.setColor(AppColors.BEIGE_ACCENT);
                g.fill(new Ellipse2D.Float(w - 30, 10, 18, 18));
                Icons.paint((Graphics2D) g.create(), "check", w - 27, 13, 12, Color.WHITE);
            }
            Color tone = ImageFactory.paletteFor(title)[0];
            g.setColor(ImageFactory.withAlpha(tone, 28));
            g.fill(new Ellipse2D.Float(12, (h - 40) / 2f, 40, 40));
            Icons.paint((Graphics2D) g.create(), icon, 22, (h - 20) / 2f, 20, tone);
            g.setFont(AppColors.sans(600, 14f));
            g.setColor(AppColors.TEXT_DARK);
            g.drawString(title, 64, h / 2 - 2);
            g.setFont(AppColors.sans(400, 11.5f));
            g.setColor(AppColors.TEXT_MUTED);
            g.drawString(subtitle, 64, h / 2 + 15);
            g.dispose();
        }

        private static Color blend(Color a, Color b, float t) {
            return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t), (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                    (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
        }
    }

    /** Gold rule with a diamond in the middle. */
    private static class OrnamentDivider extends JComponent {
        OrnamentDivider() {
            setPreferredSize(new Dimension(220, 14));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            ImageFactory.applyQuality(g);
            int w = getWidth(), cx = w / 2, cy = getHeight() / 2;
            g.setPaint(new GradientPaint(cx - 100, 0, new Color(197, 148, 88, 0), cx - 12, 0, AppColors.BEIGE_ACCENT));
            g.fillRect(cx - 100, cy, 88, 1);
            g.setPaint(new GradientPaint(cx + 12, 0, AppColors.BEIGE_ACCENT, cx + 100, 0, new Color(197, 148, 88, 0)));
            g.fillRect(cx + 12, cy, 88, 1);
            g.setColor(AppColors.BEIGE_ACCENT);
            Path2D d = new Path2D.Float();
            d.moveTo(cx, cy - 5);
            d.lineTo(cx + 5, cy);
            d.lineTo(cx, cy + 5);
            d.lineTo(cx - 5, cy);
            d.closePath();
            g.fill(d);
            g.dispose();
        }
    }

    /** Panel that can wiggle left/right (used when sign-in fails). */
    private static class ShakePanel extends JPanel {
        private int dx = 0;

        ShakePanel(java.awt.LayoutManager lm) {
            super(lm);
        }

        void shake() {
            final int[] seq = {-10, 9, -8, 7, -5, 4, -2, 1, 0};
            final int[] i = {0};
            new Timer(32, e -> {
                dx = seq[i[0]++];
                repaint();
                if (i[0] >= seq.length) ((Timer) e.getSource()).stop();
            }).start();
        }

        @Override
        public void paint(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(dx, 0);
            super.paint(g2);
            g2.dispose();
        }
    }
}
