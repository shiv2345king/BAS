package com.bas.ui.components;

import com.bas.config.AppColors;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JScrollBar;
import javax.swing.JSpinner;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSpinnerUI;
import javax.swing.text.JTextComponent;
import java.awt.AWTEvent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Global look-and-feel polish: one consistent, modern style for every standard Swing control
 * (text fields, combo boxes, spinners, scrollbars, dialogs, tooltips, menus).
 */
public final class Theme {

    private Theme() {
    }

    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        FontUIResource body = new FontUIResource(AppColors.FONT_BODY);
        FontUIResource bold = new FontUIResource(AppColors.FONT_BODY_BOLD);
        for (String k : new String[]{"Label.font", "TextField.font", "PasswordField.font", "TextArea.font", "ComboBox.font",
                "Spinner.font", "Button.font", "CheckBox.font", "RadioButton.font", "Table.font", "List.font",
                "OptionPane.messageFont", "OptionPane.buttonFont", "ToolTip.font", "MenuItem.font", "PopupMenu.font",
                "FormattedTextField.font", "TextPane.font", "EditorPane.font", "TabbedPane.font", "Menu.font"}) {
            UIManager.put(k, body);
        }
        UIManager.put("TableHeader.font", bold);
        UIManager.put("TitledBorder.font", bold);

        UIManager.put("Panel.background", new ColorUIResource(AppColors.BEIGE_CANVAS));
        UIManager.put("OptionPane.background", new ColorUIResource(AppColors.BEIGE_CANVAS));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(AppColors.TEXT_DARK));
        UIManager.put("OptionPane.foreground", new ColorUIResource(AppColors.TEXT_DARK));
        UIManager.put("Label.foreground", new ColorUIResource(AppColors.TEXT_DARK));
        UIManager.put("TextField.background", new ColorUIResource(Color.WHITE));
        UIManager.put("TextField.foreground", new ColorUIResource(AppColors.TEXT_DARK));
        UIManager.put("TextField.caretForeground", new ColorUIResource(AppColors.BEIGE_PRIMARY));
        UIManager.put("TextField.selectionBackground", new ColorUIResource(AppColors.BEIGE_ACCENT));
        UIManager.put("TextField.selectionForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("PasswordField.background", new ColorUIResource(Color.WHITE));
        UIManager.put("TextArea.background", new ColorUIResource(Color.WHITE));
        UIManager.put("TextArea.selectionBackground", new ColorUIResource(AppColors.BEIGE_ACCENT));
        UIManager.put("TextArea.selectionForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("ComboBox.background", new ColorUIResource(Color.WHITE));
        UIManager.put("ComboBox.foreground", new ColorUIResource(AppColors.TEXT_DARK));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(AppColors.BEIGE_PRIMARY));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("List.selectionBackground", new ColorUIResource(AppColors.BEIGE_PRIMARY));
        UIManager.put("List.selectionForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("ScrollPane.background", new ColorUIResource(AppColors.BEIGE_CANVAS));
        UIManager.put("Viewport.background", new ColorUIResource(Color.WHITE));
        UIManager.put("Spinner.background", new ColorUIResource(Color.WHITE));
        UIManager.put("ToolTip.background", new ColorUIResource(AppColors.ESPRESSO_DARK));
        UIManager.put("ToolTip.foreground", new ColorUIResource(new Color(250, 241, 224)));
        UIManager.put("ToolTip.border", new BorderUIResource(BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        UIManager.put("PopupMenu.border", new BorderUIResource(BorderFactory.createLineBorder(AppColors.BEIGE_BORDER)));
        UIManager.put("PopupMenu.background", new ColorUIResource(Color.WHITE));
        UIManager.put("MenuItem.background", new ColorUIResource(Color.WHITE));
        UIManager.put("MenuItem.foreground", new ColorUIResource(AppColors.TEXT_DARK));
        UIManager.put("MenuItem.selectionBackground", new ColorUIResource(AppColors.BEIGE_SURFACE));
        UIManager.put("MenuItem.selectionForeground", new ColorUIResource(AppColors.TEXT_DARK));
        UIManager.put("MenuItem.border", new BorderUIResource(BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        UIManager.put("Button.focus", new ColorUIResource(new Color(0, 0, 0, 0)));
        UIManager.put("Table.focusCellHighlightBorder", new BorderUIResource(BorderFactory.createEmptyBorder()));
        UIManager.put("ScrollPane.border", new BorderUIResource(BorderFactory.createEmptyBorder()));

        Border field = new BorderUIResource(new FieldBorder());
        UIManager.put("TextField.border", field);
        UIManager.put("PasswordField.border", field);
        UIManager.put("FormattedTextField.border", field);
        UIManager.put("TextArea.border", new BorderUIResource(BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        UIManager.put("ComboBox.border", new BorderUIResource(new FieldBorder()));
        UIManager.put("Spinner.border", new BorderUIResource(new FieldBorder()));

        UIManager.put("ScrollBarUI", ModernScrollBarUI.class.getName());
        UIManager.put("ComboBoxUI", ModernComboBoxUI.class.getName());
        UIManager.put("SpinnerUI", ModernSpinnerUI.class.getName());

        // repaint text fields when focus changes so the accent ring animates in
        Toolkit.getDefaultToolkit().addAWTEventListener(ev -> {
            if (ev instanceof FocusEvent) {
                Component c = ((FocusEvent) ev).getComponent();
                if (c instanceof JTextComponent) {
                    Component repaintTarget = c.getParent() instanceof JSpinner.DefaultEditor ? SwingUtilities.getAncestorOfClass(JSpinner.class, c) : c;
                    if (repaintTarget != null) repaintTarget.repaint();
                    if (c.getParent() instanceof JComboBox) c.getParent().repaint();
                }
                if (c instanceof JComboBox) c.repaint();
            }
        }, AWTEvent.FOCUS_EVENT_MASK);
    }

    // ------------------------------------------------------------------------------------------

    /** Rounded 1px field border; thicker accent ring when focused. */
    public static class FieldBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            ImageFactory.applyQuality(g2);
            boolean focus = isFocused(c);
            g2.setColor(c.getParent() != null && c.getParent().getBackground() != null ? c.getParent().getBackground() : AppColors.BEIGE_CANVAS);
            g2.setStroke(new BasicStroke(3f));
            g2.draw(new RoundRectangle2D.Float(x - 1, y - 1, w + 2, h + 2, 14, 14));
            g2.setStroke(new BasicStroke(focus ? 2f : 1.2f));
            g2.setColor(focus ? AppColors.BEIGE_ACCENT : AppColors.BEIGE_BORDER);
            g2.draw(new RoundRectangle2D.Float(x + 0.8f, y + 0.8f, w - 1.8f, h - 1.8f, 11, 11));
            g2.dispose();
        }

        private static boolean isFocused(Component c) {
            if (c instanceof JTextComponent && c.hasFocus()) return true;
            if (c instanceof JComboBox) {
                JComboBox<?> cb = (JComboBox<?>) c;
                if (cb.hasFocus() || cb.isPopupVisible()) return true;
                for (Component k : cb.getComponents()) if (k.hasFocus()) return true;
            }
            if (c instanceof JSpinner) {
                for (Component k : ((JSpinner) c).getComponents()) {
                    if (k instanceof JSpinner.DefaultEditor && ((JSpinner.DefaultEditor) k).getTextField().hasFocus()) return true;
                }
            }
            return false;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            if (c instanceof JComboBox || c instanceof JSpinner) return new Insets(3, 6, 3, 3);
            return new Insets(8, 12, 8, 12);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            Insets i = getBorderInsets(c);
            insets.set(i.top, i.left, i.bottom, i.right);
            return insets;
        }
    }

    // ------------------------------------------------------------------------------------------

    public static class ModernScrollBarUI extends BasicScrollBarUI {
        private boolean hover;

        public static javax.swing.plaf.ComponentUI createUI(JComponent c) {
            return new ModernScrollBarUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            scrollbar.setOpaque(false);
        }

        @Override
        protected void installListeners() {
            super.installListeners();
            scrollbar.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    scrollbar.repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    scrollbar.repaint();
                }
            });
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return ((JScrollBar) c).getOrientation() == JScrollBar.VERTICAL ? new Dimension(12, 60) : new Dimension(60, 12);
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private JButton zeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            // transparent track
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            ImageFactory.applyQuality(g2);
            Color col = isDragging ? AppColors.BEIGE_PRIMARY : (hover ? AppColors.BEIGE_ACCENT : new Color(205, 186, 160));
            g2.setColor(col);
            boolean vertical = scrollbar.getOrientation() == JScrollBar.VERTICAL;
            int pad = 2;
            if (vertical) {
                g2.fillRoundRect(r.x + pad + 1, r.y + pad, r.width - pad * 2 - 2, r.height - pad * 2, 8, 8);
            } else {
                g2.fillRoundRect(r.x + pad, r.y + pad + 1, r.width - pad * 2, r.height - pad * 2 - 2, 8, 8);
            }
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------------------------------

    public static class ModernComboBoxUI extends BasicComboBoxUI {
        public static javax.swing.plaf.ComponentUI createUI(JComponent c) {
            return new ModernComboBoxUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            comboBox.setOpaque(false);
            comboBox.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean focus) {
                    super.getListCellRendererComponent(list, value, index, sel, focus);
                    setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
                    setFont(AppColors.FONT_BODY);
                    if (sel && index >= 0) {
                        setBackground(AppColors.BEIGE_PRIMARY);
                        setForeground(Color.WHITE);
                    } else {
                        setBackground(Color.WHITE);
                        setForeground(AppColors.TEXT_DARK);
                    }
                    return this;
                }
            });
        }

        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    ImageFactory.applyQuality(g2);
                    int cx = getWidth() / 2, cy = getHeight() / 2;
                    g2.setColor(getModel().isRollover() || comboBox.isPopupVisible() ? AppColors.BEIGE_PRIMARY : AppColors.TEXT_MUTED);
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    Path2D p = new Path2D.Double();
                    p.moveTo(cx - 4.5, cy - 2);
                    p.lineTo(cx, cy + 2.5);
                    p.lineTo(cx + 4.5, cy - 2);
                    g2.draw(p);
                    g2.dispose();
                }
            };
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            b.setRolloverEnabled(true);
            b.setPreferredSize(new Dimension(30, 30));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            // handled by paint()
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            ImageFactory.applyQuality(g2);
            g2.setColor(c.isEnabled() ? Color.WHITE : AppColors.BEIGE_SURFACE);
            g2.fill(new RoundRectangle2D.Float(1, 1, c.getWidth() - 2, c.getHeight() - 2, 12, 12));
            g2.dispose();
            super.paint(g, c);
        }

        @Override
        protected javax.swing.plaf.basic.ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox) {
                @Override
                protected void configurePopup() {
                    super.configurePopup();
                    setBorder(BorderFactory.createLineBorder(AppColors.BEIGE_BORDER));
                }

                @Override
                protected void configureList() {
                    super.configureList();
                    list.setFixedCellHeight(-1);
                }
            };
            return popup;
        }
    }

    // ------------------------------------------------------------------------------------------

    public static class ModernSpinnerUI extends BasicSpinnerUI {
        public static javax.swing.plaf.ComponentUI createUI(JComponent c) {
            return new ModernSpinnerUI();
        }

        @Override
        protected Component createNextButton() {
            JButton b = arrow(true);
            installNextButtonListeners(b);
            return b;
        }

        @Override
        protected Component createPreviousButton() {
            JButton b = arrow(false);
            installPreviousButtonListeners(b);
            return b;
        }

        private JButton arrow(boolean up) {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    ImageFactory.applyQuality(g2);
                    int cx = getWidth() / 2, cy = getHeight() / 2;
                    g2.setColor(getModel().isPressed() ? AppColors.BEIGE_PRIMARY : (getModel().isRollover() ? AppColors.BEIGE_ACCENT_HOVER : AppColors.TEXT_MUTED));
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    Path2D p = new Path2D.Double();
                    int d = up ? 1 : -1;
                    p.moveTo(cx - 3.5, cy + d * 1.5);
                    p.lineTo(cx, cy - d * 2);
                    p.lineTo(cx + 3.5, cy + d * 1.5);
                    g2.draw(p);
                    g2.dispose();
                }
            };
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            b.setRolloverEnabled(true);
            b.setPreferredSize(new Dimension(24, 14));
            return b;
        }
    }

    public static Border fieldBorder() {
        return new FieldBorder();
    }

    /** Small helper for components that want the same focus ring painting. */
    public static void styleButtonFlat(AbstractButton b) {
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
    }
}
