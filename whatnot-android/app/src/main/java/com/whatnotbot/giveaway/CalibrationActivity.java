package com.whatnotbot.giveaway;

import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Point;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;

/**
 * Tap positions: what the bot presses and swipes on this phone, where each fallback tap
 * lands and where that position came from, the last taps it made by position, and the
 * guided recorder for the three fallback positions.
 */
public final class CalibrationActivity extends AppCompatActivity {
    private static final String WHATNOT_PACKAGE = "com.whatnot.whatnot";
    private TextView instructions;
    private TextView targetOpen;
    private TextView targetEnter;
    private TextView targetDismiss;
    private TextView screenLine;
    private TextView pressList;
    private TextView recentTaps;
    private Button btnStart;

    private final Function0<Unit> calibrationListener = () -> {
        render();
        return Unit.INSTANCE;
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calibration);
        setTitle(getString(R.string.calibrate_title));
        ActionBar bar = getSupportActionBar();
        if (bar != null) bar.setDisplayHomeAsUpEnabled(true);
        Calibration.INSTANCE.init(this);
        instructions = findViewById(R.id.calibrationInstructions);
        targetOpen = findViewById(R.id.targetOpen);
        targetEnter = findViewById(R.id.targetEnter);
        targetDismiss = findViewById(R.id.targetDismiss);
        screenLine = findViewById(R.id.screenLine);
        pressList = findViewById(R.id.pressList);
        recentTaps = findViewById(R.id.recentTaps);
        btnStart = findViewById(R.id.btnStartCalibration);
        btnStart.setOnClickListener(v -> toggleRecording());
        ((Button) findViewById(R.id.btnOpenWhatnot)).setOnClickListener(v -> openWhatnot());
        ((Button) findViewById(R.id.btnResetCalibration)).setOnClickListener(v -> {
            Calibration.INSTANCE.reset();
            BotLog.append$default(BotLog.INSTANCE, this, "Tap positions: recorded positions forgotten (by you)", null, 4, null);
            Toast.makeText(this, R.string.calibrate_reset_done, Toast.LENGTH_LONG).show();
            render();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        Calibration.INSTANCE.addListener(calibrationListener);
        render();
    }

    @Override
    protected void onStop() {
        Calibration.INSTANCE.removeListener(calibrationListener);
        super.onStop();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void toggleRecording() {
        GiveawayAccessibilityService service = GiveawayAccessibilityService.INSTANCE.getInstance();
        if (service == null) {
            Toast.makeText(this, R.string.calibrate_needs_service, Toast.LENGTH_LONG).show();
            return;
        }
        if (Calibration.INSTANCE.getCapturing()) {
            service.stopRecorder();
        } else {
            service.startRecorder();
            openWhatnot();
        }
    }

    private void render() {
        Calibration c = Calibration.INSTANCE;
        Calibration.Target next = c.getNextTarget();
        if (c.getCapturing() && next != null) {
            instructions.setText(getString(R.string.calibrate_recording, next.ordinal() + 1, getString(promptFor(next))));
        } else {
            instructions.setText(c.isCalibrated() ? getString(R.string.calibrate_complete) : getString(R.string.calibrate_intro));
        }
        btnStart.setText(c.getCapturing() ? R.string.calibrate_cancel : R.string.calibrate_start);
        targetOpen.setText(targetLine(Calibration.Target.OPEN));
        targetEnter.setText(targetLine(Calibration.Target.ENTER));
        targetDismiss.setText(targetLine(Calibration.Target.DISMISS));
        screenLine.setText("This phone's screen: " + c.getScreenW() + " × " + c.getScreenH() + " pixels. Positions are (across, down) from the top left corner.");
        pressList.setText(pressList());
        recentTaps.setText(recentTaps());
    }

    private String targetLine(Calibration.Target t) {
        Calibration c = Calibration.INSTANCE;
        Point p = c.point(t);
        String what = getString(promptFor(t));
        what = Character.toUpperCase(what.charAt(0)) + what.substring(1);
        switch (c.source(t)) {
            case MEASURED:
                return "✓ " + what + ": (" + p.x + ", " + p.y + ") - recorded on this phone";
            case OTHER_SCREEN: {
                int w = c.recordedWidth(t);
                return "! " + what + ": (" + p.x + ", " + p.y + ") - built-in. The recorded one is from "
                    + (w > 0 ? "a " + w + " × " + c.recordedHeight(t) + " screen" : "an older version or another phone")
                    + " and is not used: record it again";
            }
            default:
                return "• " + what + ": (" + p.x + ", " + p.y + ") - built-in, scaled to this screen. Not recorded yet";
        }
    }

    /** Every press and swipe, with the exact positions on this screen. */
    private String pressList() {
        Calibration c = Calibration.INSTANCE;
        int w = c.getScreenW(), h = c.getScreenH();
        Point open = c.point(Calibration.Target.OPEN), enter = c.point(Calibration.Target.ENTER), close = c.point(Calibration.Target.DISMISS);
        List<String> l = new ArrayList<>();
        l.add("1. Open the giveaway card: finds the Giveaway badge on the screen and presses it. If it cannot find it, taps (" + open.x + ", " + open.y + ").");
        l.add("2. Enter the giveaway: finds Enter Giveaway on the card and presses it; if there is no button, taps its label. If neither is found, taps (" + enter.x + ", " + enter.y + ").");
        l.add("3. Close the card: finds Close on the card and presses it. If it cannot, taps (" + close.x + ", " + close.y + "), but never when that spot is a Buy or Bid button.");
        l.add("4. Leave a stream: presses Android's Back button. No position.");
        l.add("5. Open a seller's live show: taps the Live label, or the show's card, found on the seller's profile. Position read from the screen.");
        l.add("6. Open a host's show on Followed Hosts: taps the host's Live label or picture, found on the page. Position read from the screen.");
        l.add("7. Next stream while reading Followed Hosts: scrolls the feed; if that fails, swipes up the right side from ("
            + Math.round(w * 0.85f) + ", " + Math.round(h * 0.70f) + ") to (" + Math.round(w * 0.85f) + ", " + Math.round(h * 0.20f) + "), or up the middle from ("
            + Math.round(w * 0.5f) + ", " + Math.round(h * 0.5f) + ") to (" + Math.round(w * 0.5f) + ", " + Math.round(h * 0.10f) + ").");
        l.add("8. Move the Followed Hosts page: scrolls the list; if that fails, swipes from (" + Math.round(w * 0.5f) + ", " + Math.round(h * 0.72f)
            + ") to (" + Math.round(w * 0.5f) + ", " + Math.round(h * 0.38f) + ") to go down, the other way to go up.");
        l.add("\nOnly 1 to 3 use recorded positions, and only when reading the screen fails. Swipes are worked out from the screen size, so they need no recording.");
        return String.join("\n", l);
    }

    /** The bot's last taps by position, from the log: what it pressed, where, and what was there. */
    private String recentTaps() {
        String[] lines = BotLog.INSTANCE.tail(this).split("\n");
        List<String> taps = new ArrayList<>();
        for (String line : lines) {
            if (line.contains("] ") && (line.contains("Tap '") || line.contains("falling back to the") || line.contains("Recording tap positions:"))) {
                taps.add(line.length() > 160 ? line.substring(0, 159) + "…" : line);
            }
        }
        if (taps.isEmpty()) return "None yet. When the bot has to tap a position, each tap shows here: what it pressed, where, and what was under it.";
        return String.join("\n", taps.subList(Math.max(0, taps.size() - 10), taps.size()));
    }

    private int promptFor(Calibration.Target t) {
        switch (t) {
            case OPEN: return R.string.calibrate_target_open;
            case ENTER: return R.string.calibrate_target_enter;
            default: return R.string.calibrate_target_dismiss;
        }
    }

    private void openWhatnot() {
        Intent intent = getPackageManager().getLaunchIntentForPackage(WHATNOT_PACKAGE);
        if (intent == null) {
            Intent launcher = new Intent("android.intent.action.MAIN").addCategory("android.intent.category.LAUNCHER");
            for (ResolveInfo info : getPackageManager().queryIntentActivities(launcher, 0)) {
                String pkg = info.activityInfo.packageName;
                if (pkg != null && pkg.toLowerCase().contains("whatnot") && !pkg.equals(getPackageName())) {
                    intent = getPackageManager().getLaunchIntentForPackage(pkg);
                    break;
                }
            }
        }
        if (intent == null) {
            Toast.makeText(this, R.string.calibrate_open_manually, Toast.LENGTH_LONG).show();
            return;
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }
}
