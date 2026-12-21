package com.softpos.main.floorplan.view;

import com.softpos.util.AppLogUtil;
import com.sun.net.httpserver.HttpServer;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.concurrent.Worker;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import javafx.scene.web.WebView;

/**
 * Plays an mp4 or shows a web page inside the ads area (JavaFX MediaPlayer / WebView).
 * Only ever loaded through reflection by AdvertisingPanel, so a missing JavaFX is not fatal.
 * Every JavaFX object is created and used on the JavaFX thread.
 */
public class AdsFxPlayer extends JFXPanel implements AdsFxApi {

    private StackPane root;
    private MediaPlayer player;
    private WebView web;
    private boolean paused;
    private HttpServer server; // serves the YouTube wrapper page, see youTubePage
    private static final Pattern YOUTUBE = Pattern.compile(
            "(?:youtube\\.com/(?:watch\\?(?:[^#]*&)?v=|embed/|shorts/|live/)|youtu\\.be/)([A-Za-z0-9_-]{11})");

    public AdsFxPlayer() {
        Platform.setImplicitExit(false); // closing a customer monitor must not stop the JavaFX runtime
        Platform.runLater(() -> {
            root = new StackPane();
            root.setStyle("-fx-background-color: black;");
            setScene(new Scene(root, Color.BLACK));
        });
    }

    @Override
    public void playVideo(File file, boolean mute, Runnable onEnd, Runnable onError) {
        Platform.runLater(() -> {
            release();
            try {
                Media media = new Media(file.toURI().toString());
                MediaPlayer p = new MediaPlayer(media);
                p.setMute(mute);
                p.setOnEndOfMedia(onEnd);
                p.setOnError(() -> {
                    AppLogUtil.warn(AdsFxPlayer.class, "cannot play " + file + ": " + p.getError());
                    onError.run();
                });
                MediaView view = new MediaView(p);
                view.setPreserveRatio(false); // stretch over the whole ads area, no black bars
                view.fitWidthProperty().bind(root.widthProperty());
                view.fitHeightProperty().bind(root.heightProperty());
                root.getChildren().setAll(view);
                player = p;
                if (!paused) {
                    p.play();
                }
            } catch (RuntimeException e) {
                AppLogUtil.warn(AdsFxPlayer.class, "cannot play " + file + ": " + e);
                onError.run();
            }
        });
    }

    @Override
    public void showUrl(String url, boolean mute, Runnable onError) {
        Platform.runLater(() -> {
            release();
            try {
                String target = youTubePage(url, mute);
                WebView w = new WebView();
                w.setContextMenuEnabled(false);
                ChangeListener<Worker.State> l = (obs, old, state) -> {
                    if (state == Worker.State.FAILED) {
                        AppLogUtil.warn(AdsFxPlayer.class, "cannot load " + url);
                        onError.run();
                    }
                };
                w.getEngine().getLoadWorker().stateProperty().addListener(l);
                w.getEngine().load(target);
                root.getChildren().setAll(w);
                web = w;
            } catch (RuntimeException e) {
                AppLogUtil.warn(AdsFxPlayer.class, "cannot open " + url + ": " + e);
                onError.run();
            }
        });
    }

    @Override
    public void pause() {
        Platform.runLater(() -> {
            paused = true;
            if (player != null) {
                player.pause();
            }
        });
    }

    @Override
    public void resume() {
        Platform.runLater(() -> {
            paused = false;
            if (player != null) {
                player.play();
            }
        });
    }

    @Override
    public void stop() {
        Platform.runLater(this::release);
    }

    /**
     * YouTube refuses to play (error 153) when the page embedding it sends no referrer, which is the case
     * for a page opened straight in the WebView. A YouTube link is therefore wrapped in a tiny page served
     * from 127.0.0.1, which gives the player a referrer. Any other URL is returned unchanged.
     */
    private String youTubePage(String url, boolean mute) {
        Matcher m = YOUTUBE.matcher(url);
        if (!m.find()) {
            return url;
        }
        String id = m.group(1);
        String html = "<!DOCTYPE html><html><head><meta charset=\"utf-8\"><style>"
                + "html,body{margin:0;height:100%;background:#000;overflow:hidden}iframe{border:0;width:100%;height:100%}"
                + "</style></head><body><iframe src=\"https://www.youtube.com/embed/" + id
                + "?autoplay=1&mute=" + (mute ? 1 : 0) + "&controls=0&rel=0&playsinline=1&loop=1&playlist=" + id
                + "\" allow=\"autoplay; encrypted-media\"></iframe></body></html>";
        byte[] body = html.getBytes(StandardCharsets.UTF_8);
        try {
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            server.createContext("/", ex -> {
                ex.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
                ex.sendResponseHeaders(200, body.length);
                try (OutputStream os = ex.getResponseBody()) {
                    os.write(body);
                }
            });
            server.start();
            return "http://localhost:" + server.getAddress().getPort() + "/";
        } catch (IOException e) {
            AppLogUtil.warn(AdsFxPlayer.class, "cannot start local page for YouTube: " + e);
            return url;
        }
    }

    /** JavaFX thread only. */
    private void release() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
        if (player != null) {
            player.setOnEndOfMedia(null);
            player.setOnError(null);
            player.dispose();
            player = null;
        }
        if (web != null) {
            web.getEngine().load(null);
            web = null;
        }
        if (root != null) {
            root.getChildren().clear();
        }
    }
}
