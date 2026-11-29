package com.bas.ui.components;

import com.bas.config.AppColors;
import com.bas.model.Book;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.SwingConstants;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * "Book spotlight" card: shows a generated cover for the selected book and gently slides it in.
 */
public class BookPreviewPanel extends RoundedPanel {

    private final CoverCanvas cover = new CoverCanvas();
    private final JLabel lblTitle = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel lblAuthor = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel lblMeta = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel lblPrice = new JLabel(" ", SwingConstants.CENTER);

    public BookPreviewPanel() {
        super(new BorderLayout(0, 8));
        setBackgroundColor(AppColors.BEIGE_SURFACE_LIGHT);
        setBorderColor(AppColors.BEIGE_BORDER);
        setBorder(BorderFactory.createEmptyBorder(16, 14, 16, 14));
        setPreferredSize(new Dimension(224, 100));

        JLabel heading = new JLabel("BOOK SPOTLIGHT", SwingConstants.CENTER);
        heading.setFont(AppColors.FONT_SMALL_BOLD);
        heading.setForeground(AppColors.BEIGE_ACCENT_HOVER);
        add(heading, BorderLayout.NORTH);
        add(cover, BorderLayout.CENTER);

        JPanel text = new JPanel(new java.awt.GridLayout(4, 1, 0, 2));
        text.setOpaque(false);
        lblTitle.setFont(AppColors.FONT_HEADER.deriveFont(17f));
        lblTitle.setForeground(AppColors.TEXT_DARK);
        lblAuthor.setFont(AppColors.FONT_BODY);
        lblAuthor.setForeground(AppColors.TEXT_MUTED);
        lblMeta.setFont(AppColors.FONT_SMALL);
        lblMeta.setForeground(AppColors.TEXT_MUTED);
        lblPrice.setFont(AppColors.FONT_NUMBER.deriveFont(22f));
        lblPrice.setForeground(AppColors.BEIGE_PRIMARY);
        text.add(lblTitle);
        text.add(lblAuthor);
        text.add(lblMeta);
        text.add(lblPrice);
        add(text, BorderLayout.SOUTH);

        showBook(null);
    }

    public void showBook(Book b) {
        if (b == null) {
            lblTitle.setText("Select a book");
            lblAuthor.setText("to see its cover");
            lblMeta.setText(" ");
            lblPrice.setText(" ");
            cover.setImage(null, "Your next read", "", "");
            return;
        }
        lblTitle.setText(shorten(b.getTitle(), 26));
        lblAuthor.setText(shorten("by " + b.getAuthor(), 30));
        String stock = b.getStockQuantity() > 0 ? b.getStockQuantity() + " in stock" : "Out of stock";
        lblMeta.setText(shorten(b.getCategory() + "  •  " + stock, 34));
        lblPrice.setText(String.format("₹ %,.2f", b.getPrice()));
        cover.setImage(null, b.getTitle(), b.getAuthor(), b.getCategory());
    }

    private static String shorten(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    /** Draws the cover and animates a fade + upward slide each time it changes. */
    private static class CoverCanvas extends JPanel {
        private BufferedImage image;
        private float progress = 1f;
        private Timer timer;

        CoverCanvas() {
            setOpaque(false);
        }

        void setImage(BufferedImage unused, String title, String author, String category) {
            int w = 150;
            int h = 214;
            image = ImageFactory.bookCover(title, author, category, w, h);
            progress = 0f;
            if (timer != null) timer.stop();
            timer = new Timer(14, e -> {
                progress = Math.min(1f, progress + 0.07f);
                repaint();
                if (progress >= 1f) ((Timer) e.getSource()).stop();
            });
            timer.start();
        }

        /** Jumps to the end of the animation (for static renders). */
        void finish() {
            progress = 1f;
            if (timer != null) timer.stop();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            if (image == null) return;
            Graphics2D g = (Graphics2D) g0.create();
            ImageFactory.applyQuality(g);
            float e = 1f - (1f - progress) * (1f - progress) * (1f - progress);
            int x = (getWidth() - image.getWidth()) / 2;
            int y = (getHeight() - image.getHeight()) / 2 + (int) ((1f - e) * 16);
            g.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, e)));
            g.drawImage(image, x, y, null);
            g.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(160, 230);
        }
    }

    /** Finishes any running cover animation immediately (useful for screenshots/tests). */
    public void finishAnimation() {
        cover.finish();
    }
}
