package com.whatnotbot.giveaway;

import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;
import java.util.Locale;

/**
 * Records the three positions the bot taps when it cannot find a button by reading the
 * screen, step by step, over Whatnot.
 *
 * A panel says exactly what to tap and where it is. When you press Ready, the next tap
 * anywhere on the screen is caught - it does not reach Whatnot - and its exact position is
 * recorded, with what Whatnot shows under it. For the badge and the card's close arrow the
 * bot then presses that spot itself and checks the card opened or closed, so a position is
 * only kept once it is shown to work. The Enter button is only checked by its label: pressing
 * it would enter a giveaway.
 */
final class TapRecorder {
    private static final int BG = Color.parseColor("#F0161A22");
    private static final int GOOD = Color.parseColor("#4ADE80");
    private static final int BAD = Color.parseColor("#F87171");
    private static final int PLAIN = Color.parseColor("#E5E7EB");
    private static final int MUTED = Color.parseColor("#9CA3AF");

    private final GiveawayAccessibilityService service;
    private final WindowManager wm;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private LinearLayout panel;
    private TextView title;
    private TextView body;
    private TextView result;
    private LinearLayout buttons;
    private View catcher;
    private boolean panelAtTop;

    private Calibration.Target step;
    /** The last tap caught, kept for "Keep it anyway". */
    private Point caught;

    TapRecorder(GiveawayAccessibilityService service) {
        this.service = service;
        this.wm = (WindowManager) service.getSystemService("window");
    }

    boolean active() {
        return step != null || panel != null;
    }

    void start() {
        stop(false);
        service.logLine("Recording tap positions: started, screen " + Calibration.INSTANCE.getScreenW() + "x" + Calibration.INSTANCE.getScreenH());
        buildPanel();
        go(Calibration.Target.OPEN, null, 0);
    }

    void stop(boolean said) {
        hideCatcher();
        if (panel != null) {
            try {
                wm.removeView(panel);
            } catch (Exception ignored) {
            }
            panel = null;
        }
        if (step != null && said) {
            service.logLine("Recording tap positions: stopped by you at " + name(step));
        }
        step = null;
        Calibration.INSTANCE.setRecording(false, null);
    }

    // ---- The steps ----

    private static String name(Calibration.Target t) {
        switch (t) {
            case OPEN: return "the Giveaway badge";
            case ENTER: return "the Enter Giveaway button";
            default: return "the card's close arrow";
        }
    }

    private static int number(Calibration.Target t) {
        return t.ordinal() + 1;
    }

    /** What to do for [t], in plain words. */
    private static String howTo(Calibration.Target t) {
        switch (t) {
            case OPEN:
                return "1. In Whatnot, go to a live show that has a giveaway up: the small gift badge with a number, "
                    + "usually near the top left, under the host's name.\n"
                    + "2. Press Ready below.\n"
                    + "3. Tap that badge once.";
            case ENTER:
                return "The giveaway card is open at the top of the screen.\n"
                    + "1. Press Ready below.\n"
                    + "2. Tap its Enter Giveaway button once (if it already says You're in the Giveaway, tap that). "
                    + "Your tap is only recorded, so you are not entered by this.";
            default:
                return "The giveaway card is still open.\n"
                    + "1. Press Ready below.\n"
                    + "2. Tap the down-arrow or X that closes the card.";
        }
    }

    private String usedNow(Calibration.Target t) {
        Point p = Calibration.INSTANCE.point(t);
        switch (Calibration.INSTANCE.source(t)) {
            case MEASURED:
                return "The bot uses (" + p.x + ", " + p.y + "), recorded on this phone.";
            case OTHER_SCREEN:
                int w = Calibration.INSTANCE.recordedWidth(t);
                return "The recorded position is from another phone" + (w > 0 ? " (" + w + "x" + Calibration.INSTANCE.recordedHeight(t) + ")" : "")
                    + ", so the bot uses the built-in (" + p.x + ", " + p.y + ") instead.";
            default:
                return "Nothing recorded yet: the bot uses the built-in (" + p.x + ", " + p.y + ").";
        }
    }

    private void go(Calibration.Target t, String message, int color) {
        step = t;
        caught = null;
        Calibration.INSTANCE.setRecording(true, t);
        title.setText("Step " + number(t) + " of 3: " + name(t));
        body.setText(howTo(t) + "\n\n" + usedNow(t));
        say(message, color);
        setButtons(new String[]{"Ready", "Skip this step", "Stop"}, new Runnable[]{this::ready, this::skip, () -> stop(true)});
    }

    private void ready() {
        AccessibilityNodeInfo root = service.getRootInActiveWindow();
        CharSequence pkg = root != null ? root.getPackageName() : null;
        if (pkg == null || !service.isWhatnotPackage(pkg.toString())) {
            say("Whatnot is not on the screen. Open Whatnot, then press Ready.", BAD);
            return;
        }
        if (step != Calibration.Target.OPEN && !service.isCardOpen(root)) {
            say("The giveaway card is not open. Tap the Giveaway badge in Whatnot to open it, then press Ready.", BAD);
            return;
        }
        say("Now tap " + name(step) + ". This tap is caught by the bot and does not reach Whatnot.", PLAIN);
        setButtons(new String[]{"Cancel this tap"}, new Runnable[]{() -> {
            hideCatcher();
            go(step, null, 0);
        }});
        showCatcher();
    }

    private void skip() {
        service.logLine("Recording tap positions: skipped " + name(step));
        next("Skipped " + name(step) + ". The bot keeps using " + pointText(step) + ".", MUTED);
    }

    private void next(String message, int color) {
        Calibration.Target after = step.ordinal() + 1 < Calibration.Target.values().length ? Calibration.Target.values()[step.ordinal() + 1] : null;
        if (after == null) {
            finish(message, color);
        } else {
            go(after, message, color);
        }
    }

    private void finish(String message, int color) {
        step = null;
        Calibration.INSTANCE.setRecording(false, null);
        title.setText("Done");
        StringBuilder b = new StringBuilder("The bot taps these only when it cannot find the button by reading the screen:\n");
        for (Calibration.Target t : Calibration.Target.values()) {
            Point p = Calibration.INSTANCE.point(t);
            b.append("• ").append(name(t)).append(": (").append(p.x).append(", ").append(p.y).append(") ")
                .append(Calibration.INSTANCE.source(t) == Calibration.Source.MEASURED ? "recorded on this phone" : "built-in").append('\n');
        }
        body.setText(b.toString().trim());
        say(message, color);
        service.logLine("Recording tap positions: done - " + b.toString().replace('\n', ' '));
        setButtons(new String[]{"Close"}, new Runnable[]{() -> stop(false)});
    }

    private static String pointText(Calibration.Target t) {
        Point p = Calibration.INSTANCE.point(t);
        return "(" + p.x + ", " + p.y + ")";
    }

    // ---- A tap caught ----

    private void caught(int x, int y) {
        hideCatcher();
        caught = new Point(x, y);
        say("Caught your tap at (" + x + ", " + y + "), checking it...", PLAIN);
        setButtons(new String[]{}, new Runnable[]{});
        // The catcher must be gone before the screen is read or tapped.
        handler.postDelayed(() -> check(x, y), 350);
    }

    private void check(int x, int y) {
        if (step == null) {
            return;
        }
        AccessibilityNodeInfo root = service.getRootInActiveWindow();
        String under = root != null ? service.nodeLabelAt(root, x, y) : null;
        String on = under != null ? "on '" + under + "'" : "on nothing with a name";
        service.logLine("Recording tap positions: " + name(step) + " tapped at (" + x + ", " + y + ") " + on);
        switch (step) {
            case OPEN: {
                service.tapAt(x, y, "recording: the Giveaway badge");
                say("Tapped at (" + x + ", " + y + ") " + on + ". The bot is pressing it now to check the card opens...", PLAIN);
                handler.postDelayed(() -> {
                    AccessibilityNodeInfo r = service.getRootInActiveWindow();
                    if (r != null && service.isCardOpen(r)) {
                        keep(x, y, "✓ Giveaway badge: (" + x + ", " + y + ") " + on + ". The bot pressed it and the giveaway card opened.");
                    } else {
                        fail("✗ The bot pressed (" + x + ", " + y + ") " + on + " but no giveaway card opened. "
                            + "Check a giveaway badge is showing, then press Ready and tap right on the badge.");
                    }
                }, 1800);
                break;
            }
            case ENTER: {
                if (under != null && isEnterLabel(under)) {
                    keep(x, y, "✓ Enter Giveaway button: (" + x + ", " + y + ") " + on + ".");
                } else {
                    fail("✗ (" + x + ", " + y + ") is " + on + ", not the Enter Giveaway button. Press Ready and tap the button on the card.");
                }
                break;
            }
            default: {
                service.tapAt(x, y, "recording: the card's close arrow");
                say("Tapped at (" + x + ", " + y + ") " + on + ". The bot is pressing it now to check the card closes...", PLAIN);
                handler.postDelayed(() -> {
                    AccessibilityNodeInfo r = service.getRootInActiveWindow();
                    if (r != null && !service.isCardOpen(r)) {
                        keep(x, y, "✓ Close arrow: (" + x + ", " + y + ") " + on + ". The bot pressed it and the card closed.");
                    } else {
                        fail("✗ The bot pressed (" + x + ", " + y + ") " + on + " but the card is still open. Press Ready and tap the arrow or X that closes it.");
                    }
                }, 1500);
                break;
            }
        }
    }

    private static boolean isEnterLabel(String label) {
        String l = label.toLowerCase(Locale.ROOT);
        if (l.contains("enter")) return true;
        for (List<String> list : new List[]{GiveawayAccessibilityService.ENTER_LABELS, GiveawayAccessibilityService.ENTERED_LABELS}) {
            for (String s : list) {
                if (s.equalsIgnoreCase(label)) return true;
            }
        }
        return false;
    }

    private void keep(int x, int y, String message) {
        if (step == null) {
            return;
        }
        Calibration.INSTANCE.save(step, x, y);
        service.logLine("Recording tap positions: saved " + name(step) + " at (" + x + ", " + y + ")");
        next(message, GOOD);
    }

    private void fail(String message) {
        if (step == null) {
            return;
        }
        service.logLine("Recording tap positions: " + message);
        say(message, BAD);
        Point p = caught;
        setButtons(new String[]{"Ready (try again)", "Keep it anyway", "Skip this step", "Stop"}, new Runnable[]{
            this::ready,
            () -> {
                if (p != null) keep(p.x, p.y, "Kept (" + p.x + ", " + p.y + ") for " + name(step) + " as you asked.");
            },
            this::skip,
            () -> stop(true)
        });
    }

    // ---- The panel and the tap catcher ----

    private void buildPanel() {
        float dp = service.getResources().getDisplayMetrics().density;
        panel = new LinearLayout(service);
        panel.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (14 * dp);
        panel.setPadding(pad, pad, pad, pad);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(BG);
        bg.setCornerRadius(16 * dp);
        panel.setBackground(bg);

        LinearLayout head = new LinearLayout(service);
        head.setOrientation(LinearLayout.HORIZONTAL);
        title = text(16, PLAIN, true);
        head.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView move = text(13, MUTED, false);
        move.setText(panelAtTop ? "Move down" : "Move up");
        move.setPadding((int) (8 * dp), 0, 0, 0);
        move.setOnClickListener(v -> {
            panelAtTop = !panelAtTop;
            move.setText(panelAtTop ? "Move down" : "Move up");
            relayout();
        });
        head.addView(move);
        panel.addView(head);

        body = text(14, PLAIN, false);
        body.setPadding(0, (int) (6 * dp), 0, 0);
        panel.addView(body);
        result = text(14, PLAIN, true);
        result.setPadding(0, (int) (8 * dp), 0, 0);
        panel.addView(result);
        buttons = new LinearLayout(service);
        buttons.setOrientation(LinearLayout.VERTICAL);
        buttons.setPadding(0, (int) (8 * dp), 0, 0);
        panel.addView(buttons);
        wm.addView(panel, panelParams());
    }

    private TextView text(int sp, int color, boolean bold) {
        TextView t = new TextView(service);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(t.getTypeface(), android.graphics.Typeface.BOLD);
        return t;
    }

    private WindowManager.LayoutParams panelParams() {
        float dp = service.getResources().getDisplayMetrics().density;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT);
        lp.gravity = (panelAtTop ? Gravity.TOP : Gravity.BOTTOM) | Gravity.CENTER_HORIZONTAL;
        lp.y = (int) ((panelAtTop ? 40 : 56) * dp);
        lp.horizontalMargin = 0.03f;
        return lp;
    }

    private void relayout() {
        if (panel != null) {
            try {
                wm.updateViewLayout(panel, panelParams());
            } catch (Exception ignored) {
            }
        }
    }

    private void say(String message, int color) {
        if (result == null) return;
        result.setText(message == null ? "" : message);
        result.setTextColor(color == 0 ? PLAIN : color);
        result.setVisibility(message == null ? View.GONE : View.VISIBLE);
    }

    private void setButtons(String[] labels, Runnable[] actions) {
        buttons.removeAllViews();
        float dp = service.getResources().getDisplayMetrics().density;
        for (int i = 0; i < labels.length; i++) {
            Button b = new Button(service);
            b.setText(labels[i]);
            b.setAllCaps(false);
            b.setTextSize(15);
            final Runnable r = actions[i];
            b.setOnClickListener(v -> r.run());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (int) (44 * dp));
            lp.topMargin = (int) (4 * dp);
            buttons.addView(b, lp);
        }
    }

    private void showCatcher() {
        if (catcher != null) return;
        catcher = new View(service);
        catcher.setBackgroundColor(Color.parseColor("#22FFFFFF"));
        catcher.setOnTouchListener((v, e) -> {
            if (e.getActionMasked() == MotionEvent.ACTION_UP) {
                caught(Math.round(e.getRawX()), Math.round(e.getRawY()));
            }
            return true;
        });
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        wm.addView(catcher, lp);
        // The panel goes back on top of the catcher, so its buttons still work.
        try {
            wm.removeView(panel);
            wm.addView(panel, panelParams());
        } catch (Exception ignored) {
        }
    }

    private void hideCatcher() {
        if (catcher == null) return;
        try {
            wm.removeView(catcher);
        } catch (Exception ignored) {
        }
        catcher = null;
    }
}
