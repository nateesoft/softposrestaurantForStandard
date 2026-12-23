package com.softpos.queue;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 * Customer-facing queue board: two rows, "Pending" (waiting) and "Ready" (Serve), each listing the
 * queue numbers in that status. A queue still in the retired Prepare status counts as waiting.
 * Clicking a number calls it (moves it to Ready); clicking one already in Ready calls it again.
 */
public class QueueBoardPanel extends JPanel {

    private static final Color BG = new Color(10, 15, 35);
    private static final String[] TITLES = {"รอคิว / Pending", "เชิญรับอาหาร / Ready"};
    private static final Color[] COLORS = {
        new Color(255, 190, 40), new Color(60, 200, 110)
    };
    private static final int READY = 1;
    private static final int COLUMNS = 3;
    private static final int LINES = 2;

    private final boolean compact;
    /** Where each queue number was drawn last, for clicks. */
    private final List<Rectangle> hitBoxes = new ArrayList<>();
    private final List<QueueService.Entry> hitEntries = new ArrayList<>();

    public QueueBoardPanel(boolean compact) {
        this.compact = compact;
        setBackground(BG);
        QueueMonitor.getInstance().addListener(this::repaint);
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                QueueService.Entry q = entryAt(e.getPoint());
                if (q != null) {
                    callQueue(q);
                }
            }
        });
        addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                setCursor(entryAt(e.getPoint()) != null ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });
    }

    private QueueService.Entry entryAt(Point p) {
        for (int i = 0; i < hitBoxes.size(); i++) {
            if (hitBoxes.get(i).contains(p)) {
                return hitEntries.get(i);
            }
        }
        return null;
    }

    /** Moves the queue to Ready and calls it (voice + call card); an already Ready queue is called again. */
    private void callQueue(QueueService.Entry q) {
        java.awt.Window owner = javax.swing.SwingUtilities.getWindowAncestor(this);
        QueueCallDialog.callReady(owner, q); // Swing thread: it shows the call card
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int pad = compact ? 12 : 30;
        int headH = compact ? 56 : 100;

        g2.setColor(new Color(255, 200, 50));
        g2.setFont(new Font("Tahoma", Font.BOLD, compact ? 30 : 56));
        String title = "คิวอาหาร (QUEUE)";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(title, (w - fm.stringWidth(title)) / 2, headH - (compact ? 16 : 30));

        List<QueueService.Entry> all = QueueMonitor.getInstance().getSnapshot();
        int rowH = (h - headH - pad) / TITLES.length;
        hitBoxes.clear();
        hitEntries.clear();
        for (int r = 0; r < TITLES.length; r++) {
            List<QueueService.Entry> nos = new ArrayList<>();
            for (QueueService.Entry e : all) {
                if ((r == READY) == QueueService.SERVE.equals(e.status)) {
                    nos.add(e);
                }
            }
            paintRow(g2, pad, headH + r * rowH, w - 2 * pad, rowH - pad / 2, r, nos);
        }
        g2.dispose();
    }

    private void paintRow(Graphics2D g2, int x, int y, int w, int h, int r, List<QueueService.Entry> nos) {
        Color c = COLORS[r];
        g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 40));
        g2.fillRoundRect(x, y, w, h, 24, 24);
        g2.setColor(c);
        g2.setStroke(new BasicStroke(r == READY ? 4f : 2f));
        g2.drawRoundRect(x, y, w, h, 24, 24);

        // fixed grid of large chips, so the numbers can be read from a distance
        int gap = compact ? 8 : 10;
        int availW = w - 24;
        int chipW = Math.max(1, (availW - (COLUMNS - 1) * gap) / COLUMNS);

        // the row title is as large as the queue numbers: share the height between it and the grid
        // (a title line is about 1.25 x its font size, a number is 0.72 x its chip)
        int estChipH = (int) ((h - 16 - (LINES - 1) * gap) / (LINES + 0.72 * 1.25));
        Font titleFont = fitFont(g2, "000", chipW - 8, Math.max(14, (int) (estChipH * 0.72)));
        for (String t : TITLES) { // both rows the same size, and never wider than the row
            titleFont = fitFont(g2, t, w - 32, titleFont.getSize());
        }
        g2.setFont(titleFont);
        FontMetrics hfm = g2.getFontMetrics();
        g2.drawString(TITLES[r], x + 16, y + 4 + hfm.getAscent());

        int top = y + 8 + hfm.getAscent() + hfm.getDescent();
        int availH = h - (top - y) - 8;
        int chipH = Math.max(1, (availH - (LINES - 1) * gap) / LINES);
        // number on top, order type (Dine-In / Take Away / Delivery) in small letters under it
        Font numFont = fitFont(g2, "000", chipW - 8, Math.max(14, (int) (chipH * 0.72)));
        Font tagFont = fitFont(g2, "TAKE AWAY", chipW - 8, Math.max(10, (int) (chipH * 0.18)));
        FontMetrics fm = g2.getFontMetrics(numFont);
        FontMetrics tfm = g2.getFontMetrics(tagFont);

        // beyond the grid the last chip shows "+n"
        int capacity = COLUMNS * LINES;
        List<QueueService.Entry> shown = nos;
        int hidden = 0;
        if (nos.size() > capacity) {
            // keep the oldest numbers visible (oldest first), summarise the rest
            shown = nos.subList(0, capacity - 1);
            hidden = nos.size() - shown.size();
        }
        int cx = x + 12;
        int cy = top;
        Color fill = r == READY ? c : new Color(c.getRed(), c.getGreen(), c.getBlue(), 200);
        for (int i = 0; i <= shown.size(); i++) {
            String text;
            String tag = null;
            if (i < shown.size()) {
                text = String.valueOf(shown.get(i).no);
                tag = shown.get(i).etdLabel().toUpperCase();
            } else if (hidden > 0) {
                text = "+" + hidden;
            } else {
                break;
            }
            cx = x + 12 + (i % COLUMNS) * (chipW + gap);
            cy = top + (i / COLUMNS) * (chipH + gap);
            if (i < shown.size()) {
                hitBoxes.add(new Rectangle(cx, cy, chipW, chipH));
                hitEntries.add(shown.get(i));
            }
            g2.setColor(fill);
            g2.fillRoundRect(cx, cy, chipW, chipH, 18, 18);
            g2.setColor(r == READY ? new Color(10, 40, 20) : BG);
            g2.setFont(numFont);
            if (tag == null) { // "+n": centred
                g2.drawString(text, cx + (chipW - fm.stringWidth(text)) / 2, cy + (chipH + fm.getAscent() - fm.getDescent()) / 2);
            } else {
                int tagH = tfm.getAscent() + 4;
                int numBase = cy + (chipH - tagH + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(text, cx + (chipW - fm.stringWidth(text)) / 2, numBase);
                g2.setFont(tagFont);
                g2.drawString(tag, cx + (chipW - tfm.stringWidth(tag)) / 2, cy + chipH - Math.max(4, chipH / 12));
            }
        }
    }

    /** The largest bold font up to maxSize in which sample is no wider than width. */
    private static Font fitFont(Graphics2D g2, String sample, int width, int maxSize) {
        Font font = new Font("Tahoma", Font.BOLD, maxSize);
        int textW = g2.getFontMetrics(font).stringWidth(sample);
        if (textW <= width) {
            return font;
        }
        return font.deriveFont((float) Math.max(8, maxSize * Math.max(0, width) / textW));
    }
}
