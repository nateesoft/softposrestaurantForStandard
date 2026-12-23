package com.softpos.queue;

import com.softpos.connection.database.ConfigFile;
import com.softpos.util.AppLogUtil;
import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.Mixer;

/**
 * Calls a queue number out loud, {@link #repeatCount} times. Language comes from connect.ini
 * "queueVoice" (default th). To add a language: add a phrase in {@link #phrase}
 * and optionally drop recorded clips in sounds/&lt;lang&gt;/ (see below).
 *
 * The order type is spoken first (Dine-In / Take Away / Delivery); connect.ini "queueAnnounceType,false" turns that off.
 *
 * Order of preference:
 * 1. recorded clips: sounds/&lt;lang&gt;/[etd_E|etd_T|etd_D.wav] + call.wav + n0..n9.wav (+ end.wav optional)
 * 2. OS text-to-speech (Windows SAPI via PowerShell, macOS "say")
 * 3. system beep
 */
public final class QueueAnnouncer {

    private static final int DEFAULT_REPEAT = 2;
    private static final int MAX_REPEAT = 10;

    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "queue-announcer");
        t.setDaemon(true);
        return t;
    });

    private static boolean warned = false;
    private static volatile int lastCalledNo = 0;

    /** The queue number called most recently by this program (0 = none yet). */
    static int lastCalledNo() {
        return lastCalledNo;
    }

    private QueueAnnouncer() {
    }

    public static String language() {
        String l = ConfigFile.getProperties("queueVoice");
        return l.isEmpty() ? "th" : l.toLowerCase();
    }

    public static void announce(int queueNo) {
        announce(queueNo, null, null);
    }

    /** How many times a queue is called: connect.ini "queueRepeat" (1-10, default 2). */
    static int repeatCount() {
        try {
            int n = Integer.parseInt(ConfigFile.getProperties("queueRepeat"));
            return Math.max(1, Math.min(MAX_REPEAT, n));
        } catch (NumberFormatException e) {
            return DEFAULT_REPEAT;
        }
    }

    /** Whether the order type is spoken before the queue number (default yes). */
    private static boolean announceType() {
        return !"false".equalsIgnoreCase(ConfigFile.getProperties("queueAnnounceType"));
    }

    /**
     * Calls the queue; etd is the order type code (E dine-in, T take away, D delivery, null/other = not spoken).
     * onDone runs on the announcer thread once all calls have finished (or failed).
     */
    public static void announce(int queueNo, String etd, Runnable onDone) {
        lastCalledNo = queueNo; // every call and re-call comes through here
        final String lang = language();
        final String type = announceType() && ("E".equals(etd) || "T".equals(etd) || "D".equals(etd)) ? etd : null;
        final int repeat = repeatCount();
        EXEC.submit(() -> {
          try {
            for (int i = 0; i < repeat; i++) {
                try {
                    if (!playClips(lang, queueNo, type) && !speak(lang, queueNo, type)) {
                        java.awt.Toolkit.getDefaultToolkit().beep();
                        Thread.sleep(700);
                    }
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                } catch (Exception e) {
                    AppLogUtil.log(QueueAnnouncer.class, "error", e);
                }
            }
          } finally {
            if (onDone != null) {
                onDone.run();
            }
          }
        });
    }

    static String phrase(String lang, int no, String etd) {
        String type = etdWords(lang, etd);
        switch (lang) {
            case "lo":
                return type + "ເຊີນ ຄິວ ເລກ " + no;
            case "en":
                return type + "Queue number " + no + ", please";
            case "th":
            default:
                return type + "ขอเชิญคิวหมายเลข " + no + " ค่ะ";
        }
    }

    /** Spoken order type with a trailing space, "" when none. */
    private static String etdWords(String lang, String etd) {
        if (etd == null) {
            return "";
        }
        switch (lang) {
            case "lo":
                return "E".equals(etd) ? "ກິນທີ່ຮ້ານ " : "T".equals(etd) ? "ເອົາກັບບ້ານ " : "ສົ່ງເຖິງເຮືອນ ";
            case "en":
                return "E".equals(etd) ? "Dine in. " : "T".equals(etd) ? "Take away. " : "Delivery. ";
            case "th":
            default:
                return "E".equals(etd) ? "ทานที่ร้าน " : "T".equals(etd) ? "สั่งกลับบ้าน " : "เดลิเวอรี่ ";
        }
    }

    private static String locale(String lang) {
        switch (lang) {
            case "lo":
                return "lo-LA";
            case "en":
                return "en-US";
            default:
                return "th-TH";
        }
    }

    private static boolean playClips(String lang, int no, String etd) throws Exception {
        File dir = new File("sounds", lang);
        File call = new File(dir, "call.wav");
        if (!call.isFile()) {
            return false;
        }
        java.util.List<File> files = new java.util.ArrayList<>();
        if (etd != null) { // order type first; skipped when its clip has not been recorded
            File type = new File(dir, "etd_" + etd + ".wav");
            if (type.isFile()) {
                files.add(type);
            }
        }
        files.add(call);
        java.util.List<String> names = clipNames(lang, no);
        if (names == null || !allExist(dir, names)) {
            names = digitClipNames(no); // number-style clips missing: read digit by digit
            if (!allExist(dir, names)) {
                return false;
            }
        }
        for (String name : names) {
            files.add(new File(dir, name + ".wav"));
        }
        File end = new File(dir, "end.wav");
        if (end.isFile()) {
            files.add(end);
        }
        for (File f : files) {
            playAndWait(f);
        }
        return true;
    }

    private static boolean allExist(File dir, java.util.List<String> names) {
        for (String n : names) {
            if (!new File(dir, n + ".wav").isFile()) {
                return false;
            }
        }
        return true;
    }

    private static java.util.List<String> digitClipNames(int no) {
        java.util.List<String> names = new java.util.ArrayList<>();
        for (char c : String.valueOf(no).toCharArray()) {
            names.add("n" + c);
        }
        return names;
    }

    /**
     * Clips to play for the number. connect.ini "queueSpeak,words" reads Thai numbers as a quantity
     * (125 = 1 hundred 2 ten 5) using n0..n9 + ten, yi, et, hundred, thousand; anything else reads digit by digit.
     */
    static java.util.List<String> clipNames(String lang, int no) {
        if (!"words".equalsIgnoreCase(ConfigFile.getProperties("queueSpeak")) || !"th".equals(lang)
                || no < 1 || no > 9999) {
            return digitClipNames(no);
        }
        java.util.List<String> n = new java.util.ArrayList<>();
        int th = no / 1000;
        int h = (no / 100) % 10;
        int t = (no / 10) % 10;
        int u = no % 10;
        if (th > 0) {
            n.add("n" + th);
            n.add("thousand");
        }
        if (h > 0) {
            n.add("n" + h);
            n.add("hundred");
        }
        if (t == 1) {
            n.add("ten");
        } else if (t == 2) {
            n.add("yi");
            n.add("ten");
        } else if (t >= 3) {
            n.add("n" + t);
            n.add("ten");
        }
        if (u == 1 && no > 10) {
            n.add("et");
        } else if (u > 0) {
            n.add("n" + u);
        }
        return n;
    }

    private static boolean listed = false;

    /**
     * Clip on the output device named in connect.ini "queueAudioDevice" (part of the device name, e.g.
     * SAMSUNG or HDMI, case-insensitive); the OS default device when not set or not found.
     * All devices are written to the log once, so the exact name can be copied from there.
     */
    private static Clip openClip() throws Exception {
        String want = ConfigFile.getProperties("queueAudioDevice").trim().toLowerCase();
        Mixer.Info chosen = null;
        StringBuilder all = new StringBuilder();
        for (Mixer.Info mi : AudioSystem.getMixerInfo()) {
            boolean canPlay = AudioSystem.getMixer(mi).isLineSupported(new javax.sound.sampled.DataLine.Info(Clip.class, null));
            if (!canPlay) {
                continue;
            }
            all.append("[").append(mi.getName()).append("] ");
            if (chosen == null && !want.isEmpty() && mi.getName().toLowerCase().contains(want)) {
                chosen = mi;
            }
        }
        if (!listed) {
            listed = true;
            AppLogUtil.info(QueueAnnouncer.class, "audio devices: " + all + "| queueAudioDevice='" + want
                    + "' -> " + (chosen == null ? "OS default" : chosen.getName()));
        }
        return chosen == null ? AudioSystem.getClip() : AudioSystem.getClip(chosen);
    }

    private static void playAndWait(File f) throws Exception {
        try (AudioInputStream in = AudioSystem.getAudioInputStream(f)) {
            Clip clip = openClip();
            java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
            clip.addLineListener(ev -> {
                if (ev.getType() == LineEvent.Type.STOP) {
                    done.countDown();
                }
            });
            clip.open(in);
            clip.start();
            done.await(15, java.util.concurrent.TimeUnit.SECONDS);
            clip.close();
        }
    }

    private static boolean speak(String lang, int no, String etd) throws Exception {
        String os = System.getProperty("os.name", "").toLowerCase();
        String text = phrase(lang, no, etd);
        ProcessBuilder pb;
        if (os.contains("win")) {
            // text is passed via environment so it is never parsed as script
            // exit 3 when no installed voice speaks this language: the caller then falls back to a beep
            String script = "Add-Type -AssemblyName System.Speech;"
                    + "$s=New-Object System.Speech.Synthesis.SpeechSynthesizer;"
                    + "$p=$env:QUEUE_LOCALE.Substring(0,2);"
                    + "$v=$s.GetInstalledVoices()|Where-Object{$_.Enabled -and $_.VoiceInfo.Culture.Name.StartsWith($p)}|Select-Object -First 1;"
                    + "if(-not $v){exit 3};"
                    + "$s.SelectVoice($v.VoiceInfo.Name);"
                    + "$s.Speak($env:QUEUE_TEXT)";
            pb = new ProcessBuilder("powershell", "-NoProfile", "-Command", script);
            pb.environment().put("QUEUE_LOCALE", locale(lang));
            pb.environment().put("QUEUE_TEXT", text);
        } else if (os.contains("mac")) {
            pb = new ProcessBuilder("say", "-v", "th".equals(lang) ? "Kanya" : "en".equals(lang) ? "Samantha" : "Alex", text);
        } else {
            return false;
        }
        pb.redirectErrorStream(true);
        Process p = pb.start();
        byte[] buf = new byte[256];
        while (p.getInputStream().read(buf) >= 0) {
            // drain output so the process cannot block
        }
        int code = p.waitFor();
        if (code != 0 && !warned) {
            warned = true;
            AppLogUtil.warn(QueueAnnouncer.class, "no text-to-speech voice for '" + lang
                    + "' (exit " + code + "); using beep. Put recorded clips in sounds/" + lang + "/ (see sounds/README.txt)");
        }
        return code == 0;
    }
}
