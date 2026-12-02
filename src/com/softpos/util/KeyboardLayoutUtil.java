package com.softpos.util;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.win32.StdCallLibrary;

/**
 * สลับ keyboard layout ของ Windows เป็นภาษาไทย (ไม่มีผลบน OS อื่น)
 */
public final class KeyboardLayoutUtil {

    private static final int WM_INPUTLANGCHANGEREQUEST = 0x0050;
    private static final String THAI_KLID = "0000041E";

    private interface User32 extends StdCallLibrary {

        User32 INSTANCE = Native.load("user32", User32.class);

        Pointer LoadKeyboardLayoutA(String pwszKLID, int flags);

        Pointer GetForegroundWindow();

        boolean PostMessageA(Pointer hWnd, int msg, long wParam, Pointer lParam);
    }

    private KeyboardLayoutUtil() {
    }

    public static void selectThai() {
        if (!System.getProperty("os.name", "").toLowerCase().contains("win")) {
            return;
        }
        try {
            User32 user32 = User32.INSTANCE;
            Pointer hkl = user32.LoadKeyboardLayoutA(THAI_KLID, 0);
            Pointer hwnd = user32.GetForegroundWindow();
            if (hkl != null && hwnd != null) {
                user32.PostMessageA(hwnd, WM_INPUTLANGCHANGEREQUEST, 0, hkl);
            }
        } catch (Throwable ignore) {
            // ไม่มี JNA หรือไม่มี Thai layout: ใช้ภาษาเดิมต่อไป
        }
    }
}
