package com.softpos.main.floorplan.view;

import java.io.File;

/**
 * What AdvertisingPanel needs from the JavaFX player. Kept free of any JavaFX type so
 * AdvertisingPanel still loads on a JRE without JavaFX (it then falls back to the image slideshow).
 * Callbacks may arrive on the JavaFX thread: hop to the Swing thread before touching Swing.
 */
public interface AdsFxApi {

    /** Plays the video once; onEnd when it finishes, onError when it cannot be played. */
    void playVideo(File file, boolean mute, Runnable onEnd, Runnable onError);

    /** Opens a web page (a YouTube link is embedded and looped); onError when it fails to load. */
    void showUrl(String url, boolean mute, Runnable onError);

    void pause();

    void resume();

    /** Stops the video / page and frees it. */
    void stop();
}
