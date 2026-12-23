package com.softpos.queue;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Full-screen "queue N is ready" card (material style) with a pulsing outline.
 * Call {@link #start} / {@link #stop} when shown / hidden.
 */
public class QueueCallPanel extends JPanel {

    private static final Color BG = new Color(0xE3F2FD);
    private static final Color BLUE = new Color(0x1565C0);
    private static final Color[] FLASH = {BLUE, new Color(0x29B6F6)};
    private static final Color TAG_BG = new Color(0xBBDEFB);
    private static final Color TAG_TEXT = new Color(0x0D47A1);

    private int queueNo;
    private String etdLabel = "";
    private int tick;
    private final Timer flash = new Timer(400, e -> {
        tick++;
        repaint();
    });

    public QueueCallPanel() {
        setBackground(BG);
        flash.setInitialDelay(0);
    }

    public void start(int no) {
        start(no, "");
    }

    /** etdLabel: order type shown under the number (Dine-In / Take Away / Delivery), "" for none. */
    public void start(int no, String etdLabel) {
        queueNo = no;
        this.etdLabel = etdLabel == null ? "" : etdLabel;
        tick = 0;
        flash.start();
        repaint();
    }

    public void stop() {
        flash.stop();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int margin = Math.max(16, Math.min(w, h) / 16);
        int x = margin;
        int y = margin;
        int cw = w - 2 * margin;
        int ch = h - 2 * margin;
        int arc = Math.max(24, Math.min(w, h) / 14);
        int edge = Math.max(6, Math.min(w, h) / 80);

        // the outline changes colour to catch the eye; the card sits inside it
        Material.card(g2, x, y, cw, ch, arc, FLASH[tick % 2], Math.max(10, margin / 2));
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(x + edge, y + edge, cw - 2 * edge, ch - 2 * edge, arc - edge, arc - edge);

        // blue header band, rounded at the top only
        int headH = ch * 24 / 100;
        Graphics2D head = (Graphics2D) g2.create();
        head.clipRect(x, y, cw, headH);
        head.setColor(BLUE);
        head.fillRoundRect(x + edge, y + edge, cw - 2 * edge, ch - 2 * edge, arc - edge, arc - edge);
        head.dispose();

        int textW = cw - 4 * edge;
        g2.setColor(Color.WHITE);
        text(g2, "เชิญรับอาหาร / Ready", w, y + headH / 2, textW, headH / 2);

        boolean tagged = !etdLabel.isEmpty();
        int body = ch - headH;
        g2.setColor(BLUE);
        text(g2, "คิว " + queueNo, w, y + headH + body * (tagged ? 40 : 50) / 100, textW, body / 2);
        if (tagged) {
            int pillH = body * 18 / 100;
            int pillW = Math.min(textW, cw * 46 / 100);
            int py = y + headH + body * 74 / 100;
            Material.card(g2, (w - pillW) / 2, py, pillW, pillH, pillH, TAG_BG, 8);
            g2.setColor(TAG_TEXT);
            text(g2, etdLabel, w, py + pillH / 2, pillW - pillH, pillH * 55 / 100);
        }
        g2.dispose();
    }

    /** Draws s centred on (w/2, midY), at size or smaller so that it is no wider than maxWidth. */
    private static void text(Graphics2D g2, String s, int w, int midY, int maxWidth, int size) {
        Font font = new Font("Tahoma", Font.BOLD, Math.max(10, size));
        int textW = g2.getFontMetrics(font).stringWidth(s);
        if (textW > maxWidth && maxWidth > 0) {
            font = font.deriveFont((float) Math.max(8, font.getSize() * maxWidth / textW));
        }
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        center(g2, s, w, midY + (fm.getAscent() - fm.getDescent()) / 2);
    }

    private static void center(Graphics2D g2, String s, int w, int baseline) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(s, (w - fm.stringWidth(s)) / 2, baseline);
    }
}
