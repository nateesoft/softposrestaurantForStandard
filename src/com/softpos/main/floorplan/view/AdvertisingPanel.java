package com.softpos.main.floorplan.view;

import com.softpos.connection.database.ConfigFile;
import com.softpos.util.AppLogUtil;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;

public class AdvertisingPanel extends JPanel {

    /** One slideshow entry: an image (shown SLIDE_INTERVAL_MS) or an mp4 (played to the end). */
    private static final class Item {
        final BufferedImage img;
        final File video;

        Item(BufferedImage img, File video) {
            this.img = img;
            this.video = video;
        }
    }

    private final List<Item> items = new ArrayList<>();
    private int currentIndex = 0;
    private int gen = 0; // bumped on every change so late callbacks of an old video/page are ignored
    private Timer slideTimer;
    private Timer clockTimer;
    private Timer retryTimer;
    private final SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm:ss");
    private final SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM/yyyy");

    private JComponent fxComp; // JavaFX player (video / web), null when not used or JavaFX is missing
    private AdsFxApi fx;
    private String url = "";
    private boolean mute;
    private boolean webShown;

    private static final String ADS_FOLDER = "ads";
    private static final int SLIDE_INTERVAL_MS = 5000;
    private static final int WEB_RETRY_MS = 60000;

    public AdvertisingPanel() {
        setBackground(Color.BLACK);
        setLayout(new BorderLayout());
        loadItems();
        initFx();
        startTimers();
        // a hidden card (queue call on screen) must not keep playing sound
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && fx != null) {
                if (isShowing()) {
                    fx.resume();
                } else {
                    fx.pause();
                }
            }
        });
        startPlayback();
    }

    /**
     * connect.ini: adsUrl,https://... shows a web page instead of the slideshow;
     * adsMute,true silences the mp4 files. Read here (not ConfigFile) so a URL may contain commas.
     */
    private static String iniValue(String key) {
        try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(ConfigFile.FILE_CONFIG))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.startsWith(key + ",")) {
                    return line.substring(key.length() + 1).trim();
                }
            }
        } catch (IOException ignored) {
        }
        return "";
    }

    private void loadItems() {
        File folder = new File(ADS_FOLDER);
        if (!folder.exists() || !folder.isDirectory()) return;
        File[] files = folder.listFiles();
        if (files == null) return;
        Arrays.sort(files);
        for (File f : files) {
            String name = f.getName().toLowerCase();
            if (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")) {
                try {
                    BufferedImage img = ImageIO.read(f);
                    if (img != null) {
                        items.add(new Item(img, null));
                    }
                } catch (IOException ignored) {
                }
            } else if (name.endsWith(".mp4") || name.endsWith(".m4v")) {
                items.add(new Item(null, f));
            }
        }
    }

    private void initFx() {
        url = iniValue("adsUrl");
        mute = "true".equalsIgnoreCase(iniValue("adsMute"));
        boolean hasVideo = false;
        for (Item it : items) {
            hasVideo |= it.video != null;
        }
        if (url.isEmpty() && !hasVideo) {
            return;
        }
        try {
            Object p = Class.forName("com.softpos.main.floorplan.view.AdsFxPlayer").getDeclaredConstructor().newInstance();
            fx = (AdsFxApi) p;
            fxComp = (JComponent) p;
            fxComp.setVisible(false);
            add(fxComp, BorderLayout.CENTER);
        } catch (Throwable t) { // no JavaFX on this JRE: images only
            AppLogUtil.warn(AdvertisingPanel.class, "JavaFX not available, video/web ads skipped: " + t);
            fx = null;
            fxComp = null;
            url = "";
            for (int i = items.size() - 1; i >= 0; i--) {
                if (items.get(i).video != null) {
                    items.remove(i);
                }
            }
        }
    }

    private void startTimers() {
        // single shot, restarted for every entry: the next one follows after SLIDE_INTERVAL_MS
        slideTimer = new Timer(SLIDE_INTERVAL_MS, e -> next());
        slideTimer.setRepeats(false);

        retryTimer = new Timer(WEB_RETRY_MS, e -> showWeb());
        retryTimer.setRepeats(false);

        clockTimer = new Timer(1000, e -> repaint());
        clockTimer.start();
    }

    private void startPlayback() {
        if (!url.isEmpty() && fx != null) {
            showWeb();
        } else {
            showItem(0);
        }
    }

    private void showWeb() {
        slideTimer.stop();
        retryTimer.stop();
        final int g = ++gen;
        webShown = true;
        fxComp.setVisible(true);
        fx.showUrl(url, mute, () -> SwingUtilities.invokeLater(() -> {
            if (g != gen) return;
            // page could not load: show the slideshow and try the page again in a minute
            webShown = false;
            fx.stop();
            fxComp.setVisible(false);
            retryTimer.restart();
            showItem(0);
        }));
    }

    private void next() {
        showItem(currentIndex + 1);
    }

    private void showItem(int index) {
        slideTimer.stop();
        final int g = ++gen;
        if (items.isEmpty()) {
            repaint();
            return;
        }
        currentIndex = index % items.size();
        Item it = items.get(currentIndex);
        if (it.video == null) {
            if (fx != null) {
                fx.stop();
                fxComp.setVisible(false);
            }
            repaint();
            slideTimer.restart();
            return;
        }
        fxComp.setVisible(true);
        fx.playVideo(it.video, mute,
                () -> SwingUtilities.invokeLater(() -> {
                    if (g == gen) next();
                }),
                () -> SwingUtilities.invokeLater(() -> { // unplayable file: skip it after a short pause
                    if (g == gen) {
                        fxComp.setVisible(false);
                        slideTimer.restart();
                    }
                }));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        Item cur = items.isEmpty() ? null : items.get(currentIndex);
        if (cur != null && cur.img != null && !webShown) {
            drawSlide(g2, w, h, cur.img);
        } else if (items.isEmpty() && !webShown) {
            drawDefault(g2, w, h);
        }
        g2.dispose();
    }

    /** The clock goes on top of the JavaFX video / page too. */
    @Override
    protected void paintChildren(Graphics g) {
        super.paintChildren(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        drawClock(g2, getWidth(), getHeight());
        g2.dispose();
    }

    private void drawSlide(Graphics2D g2, int w, int h, BufferedImage img) {
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, w, h);
        double scale = Math.min((double) w / img.getWidth(), (double) h / img.getHeight());
        int iw = (int) (img.getWidth() * scale);
        int ih = (int) (img.getHeight() * scale);
        g2.drawImage(img, (w - iw) / 2, (h - ih) / 2, iw, ih, null);
    }

    private void drawDefault(Graphics2D g2, int w, int h) {
        // Same warm gradient theme as panelMain in FloorPlanDialog
        float[] fractions = {0.0f, 0.40f, 0.70f, 1.0f};
        Color[] colors = {
            new Color(20, 8, 2),
            new Color(65, 32, 9),
            new Color(45, 20, 5),
            new Color(28, 11, 3)
        };
        g2.setPaint(new LinearGradientPaint(0, 0, w, h, fractions, colors));
        g2.fillRect(0, 0, w, h);

        g2.setColor(new Color(255, 200, 50));
        g2.setFont(new Font("Tahoma", Font.BOLD, 72));
        String welcome = "ยินดีต้อนรับ";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(welcome, (w - fm.stringWidth(welcome)) / 2, h / 2 - 30);

        g2.setColor(new Color(255, 160, 40));
        g2.setFont(new Font("Tahoma", Font.PLAIN, 30));
        String sub = "Restaurant By SoftPOS";
        fm = g2.getFontMetrics();
        g2.drawString(sub, (w - fm.stringWidth(sub)) / 2, h / 2 + 30);

        g2.setColor(new Color(120, 80, 40));
        g2.setFont(new Font("Tahoma", Font.PLAIN, 14));
        String hint = "วางรูปภาพ (jpg/png) หรือวิดีโอ (mp4) ไว้ในโฟลเดอร์  \"ads\"  เพื่อแสดงเป็นโฆษณา";
        fm = g2.getFontMetrics();
        g2.drawString(hint, (w - fm.stringWidth(hint)) / 2, h - 40);
    }

    private void drawClock(Graphics2D g2, int w, int h) {
        Date now = new Date();
        String time = timeFmt.format(now);
        String date = dateFmt.format(now);

        int boxW = 220, boxH = 70;
        int bx = w - boxW - 20;
        int by = h - boxH - 20;

        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRoundRect(bx, by, boxW, boxH, 16, 16);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Tahoma", Font.BOLD, 32));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(time, bx + (boxW - fm.stringWidth(time)) / 2, by + 44);

        g2.setColor(new Color(200, 200, 200));
        g2.setFont(new Font("Tahoma", Font.PLAIN, 16));
        fm = g2.getFontMetrics();
        g2.drawString(date, bx + (boxW - fm.stringWidth(date)) / 2, by + 63);
    }

    public void stopTimers() {
        gen++;
        if (fx != null) fx.stop();
        if (slideTimer != null) slideTimer.stop();
        if (retryTimer != null) retryTimer.stop();
        if (clockTimer != null) clockTimer.stop();
    }
}
