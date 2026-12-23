package com.whatnotbot.giveaway;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Build.VERSION;
import android.view.WindowManager.LayoutParams;
import androidx.core.app.NotificationCompat.Builder;
import kotlin.Metadata;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.text.format.DateFormat;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import com.whatnotbot.giveaway.BotLog;
import com.whatnotbot.giveaway.BotState;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

public final class OverlayService extends Service {
    public static final String ACTION_STOP = "com.whatnotbot.giveaway.STOP";
    public static final String ACTION_TOGGLE = "com.whatnotbot.giveaway.TOGGLE";
    private static final String CHANNEL_ID = "WhatnotBotChannel";

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int DEFAULT_X = 10;
    private static final int DEFAULT_Y = 640;
    private static final float HEADLINE_SCALE = 1.2f;
    private static final long LONG_PRESS_MS = 500;
    private static final int NOTIFICATION_ID = 1001;
    private static final long RUN_LIMIT_CHECK_MS = 15000;
    private static final int SPAN = 33;
    private static final String TAG = "OverlayService";
    private static OverlayService instance;
    private HudBoardView hudBoard;
    private boolean hudCompact;
    private float initialTouchX;
    private float initialTouchY;
    private int initialX;
    private int initialY;
    private WindowManager.LayoutParams layoutParams;
    private ImageView overlayButton;
    private View overlayView;
    private String shownTitle;
    private View statusDot;
    private TextView statusLabel;
    private WindowManager windowManager;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Function0<Unit> botListener = new Function0<Unit>() { // from class: com.whatnotbot.giveaway.OverlayService$botListener$1
        @Override // kotlin.jvm.functions.Function0
        public /* bridge */ /* synthetic */ Unit invoke() {
            invoke2();
            return Unit.INSTANCE;
        }

        /* renamed from: invoke, reason: avoid collision after fix types in other method */
        public final void invoke2() {
            OverlayService.this.render();
            OverlayService.this.updateNotification();
        }
    };
    private final Function0<Unit> hudListener = new Function0<Unit>() { // from class: com.whatnotbot.giveaway.OverlayService$hudListener$1
        @Override // kotlin.jvm.functions.Function0
        public /* bridge */ /* synthetic */ Unit invoke() {
            invoke2();
            return Unit.INSTANCE;
        }

        /* renamed from: invoke, reason: avoid collision after fix types in other method */
        public final void invoke2() {
            String notificationTitle;
            String str;
            OverlayService.this.render();
            notificationTitle = OverlayService.this.notificationTitle();
            str = OverlayService.this.shownTitle;
            if (!Intrinsics.areEqual(notificationTitle, str)) {
                OverlayService.this.updateNotification();
            }
        }
    };
    private final Runnable runLimit = new Runnable() { // from class: com.whatnotbot.giveaway.OverlayService$runLimit$1
        @Override // java.lang.Runnable
        public void run() {
            Handler handler;
            long stopAt = BotState.INSTANCE.getStopAt();
            if (stopAt <= 0 || System.currentTimeMillis() < stopAt) {
                handler = OverlayService.this.handler;
                handler.postDelayed(this, HostBook.BEST_REPOST_MS);
            } else {
                OverlayService.this.endRun("Stopped by itself: the " + BotState.INSTANCE.getRunForHours() + "h run you set is over", BotLog.Kind.SYSTEM);
            }
        }
    };

    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[BotState.Tone.values().length];
            try {
                iArr[BotState.Tone.ALERT.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[BotState.Tone.ACTIVE.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[BotState.Tone.INFO.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                iArr[BotState.Tone.GOOD.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                iArr[BotState.Tone.WARN.ordinal()] = 5;
            } catch (NoSuchFieldError e5) {
            }
            try {
                iArr[BotState.Tone.MUTED.ordinal()] = 6;
            } catch (NoSuchFieldError e6) {
            }
            try {
                iArr[BotState.Tone.NEXT.ordinal()] = 7;
            } catch (NoSuchFieldError e7) {
            }
            try {
                iArr[BotState.Tone.PLAIN.ordinal()] = 8;
            } catch (NoSuchFieldError e8) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final OverlayService getInstance() {
            return OverlayService.instance;
        }
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        instance = this;
        BotState.INSTANCE.init(this);
        Object systemService = getSystemService("window");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.WindowManager");
        this.windowManager = (WindowManager) systemService;
        createNotificationChannel();
        startForeground(1001, buildNotification());
        createOverlay();
        BotState.INSTANCE.addListener(this.botListener);
        BotState.INSTANCE.addHudListener(this.hudListener);
        if (BotState.INSTANCE.isActive()) {
            startAccessibilityScanning();
        }
        render();
        this.handler.postDelayed(this.runLimit, 15000L);
        Log.d(TAG, "Overlay Service created");
    }

    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue
    java.lang.NullPointerException: Cannot invoke "java.util.List.iterator()" because the return value of "jadx.core.dex.visitors.regions.SwitchOverStringVisitor$SwitchData.getNewCases()" is null
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.restoreSwitchOverString(SwitchOverStringVisitor.java:109)
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.visitRegion(SwitchOverStringVisitor.java:66)
    	at jadx.core.dex.visitors.regions.DepthRegionTraversal.traverseIterativeStepInternal(DepthRegionTraversal.java:77)
    	at jadx.core.dex.visitors.regions.DepthRegionTraversal.traverseIterativeStepInternal(DepthRegionTraversal.java:82)
     */
    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : null;
        if (action != null) {
            switch (action.hashCode()) {
                case -1273564856:
                    if (action.equals(ACTION_STOP)) {
                        endRun("Stopped by you (notification)", BotLog.Kind.USER);
                        break;
                    }
                    break;
                case 193619738:
                    if (action.equals(ACTION_TOGGLE)) {
                        toggleBot("notification");
                        break;
                    }
                    break;
            }
            return 1;
        }
        return 1;
    }

    @Override // android.app.Service
    public void onTaskRemoved(Intent rootIntent) {
        if (!BotState.INSTANCE.isActive()) {
            endRun("Stopped: the app was closed while paused", BotLog.Kind.USER);
        }
        super.onTaskRemoved(rootIntent);
    }

    @Override // android.app.Service
    public void onDestroy() {
        BotState.INSTANCE.removeListener(this.botListener);
        BotState.INSTANCE.removeHudListener(this.hudListener);
        this.handler.removeCallbacksAndMessages(null);
        instance = null;
        removeOverlay();
        stopAccessibilityScanning();
        super.onDestroy();
        Log.d(TAG, "Overlay Service destroyed");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void endRun(String message, BotLog.Kind kind) {
        BotLog.INSTANCE.append(this, message, kind);
        BotState.INSTANCE.setActive(false, true);
        stopAccessibilityScanning();
        stopSelf();
    }

    /** How long the floating board lets touches through around one of the bot's own gestures. */
    private static final long BOT_TOUCH_MS = 700;
    private static volatile long botTouchUntil;

    /**
     * Called just before the bot taps or swipes: the floating board lets touches through until it
     * is over, so the bot cannot press it, pausing itself. [gestureMs] is how long the gesture takes.
     */
    static void letBotTouchThrough(long gestureMs) {
        botTouchUntil = android.os.SystemClock.uptimeMillis() + BOT_TOUCH_MS + gestureMs;
        final OverlayService service = instance;
        if (service != null) {
            service.setPassThrough(true);
            service.handler.postDelayed(service::render, BOT_TOUCH_MS + gestureMs + 20);
        }
    }

    private static boolean botTouching() {
        return android.os.SystemClock.uptimeMillis() < botTouchUntil;
    }

    private final void toggleBot(String from) {
        boolean active = !BotState.INSTANCE.isActive();
        BotLog.INSTANCE.append(this, (active ? "Resumed by you (" : "Paused by you (") + from + ")", BotLog.Kind.USER);
        BotState.setActive$default(BotState.INSTANCE, active, false, 2, null);
        if (active) {
            startAccessibilityScanning();
        } else {
            stopAccessibilityScanning();
        }
        render();
        updateNotification();
    }

    private final void startAccessibilityScanning() {
        GiveawayAccessibilityService companion = GiveawayAccessibilityService.INSTANCE.getInstance();
        if (companion != null) {
            companion.startScanning();
        }
    }

    private final void stopAccessibilityScanning() {
        GiveawayAccessibilityService companion = GiveawayAccessibilityService.INSTANCE.getInstance();
        if (companion != null) {
            companion.stopScanning();
        }
    }

    private final void createOverlay() {
        int type;
        Object systemService = getSystemService("layout_inflater");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.LayoutInflater");
        LayoutInflater inflater = (LayoutInflater) systemService;
        WindowManager windowManager = null;
        this.overlayView = inflater.inflate(R.layout.overlay_layout, (ViewGroup) null);
        View view = this.overlayView;
        this.overlayButton = view != null ? (ImageView) view.findViewById(R.id.overlayButton) : null;
        View view2 = this.overlayView;
        this.statusDot = view2 != null ? view2.findViewById(R.id.statusDot) : null;
        View view3 = this.overlayView;
        this.statusLabel = view3 != null ? (TextView) view3.findViewById(R.id.statusLabel) : null;
        View view4 = this.overlayView;
        this.hudBoard = view4 != null ? (HudBoardView) view4.findViewById(R.id.hudBoard) : null;
        if (Build.VERSION.SDK_INT >= 26) {
            type = 2038;
        } else {
            type = 2002;
        }
        final WindowManager.LayoutParams $this$createOverlay_u24lambda_u240 = new WindowManager.LayoutParams(-2, -2, type, 8, -3);
        $this$createOverlay_u24lambda_u240.gravity = 8388659;
        $this$createOverlay_u24lambda_u240.x = 10;
        $this$createOverlay_u24lambda_u240.y = DEFAULT_Y;
        this.layoutParams = $this$createOverlay_u24lambda_u240;
        View view5 = this.overlayView;
        if (view5 != null) {
            view5.setOnTouchListener(new View.OnTouchListener() { // from class: com.whatnotbot.giveaway.OverlayService$$ExternalSyntheticLambda0
                @Override // android.view.View.OnTouchListener
                public final boolean onTouch(View view6, MotionEvent motionEvent) {
                    boolean createOverlay$lambda$1;
                    createOverlay$lambda$1 = OverlayService.createOverlay$lambda$1(OverlayService.this, $this$createOverlay_u24lambda_u240, view6, motionEvent);
                    return createOverlay$lambda$1;
                }
            });
        }
        try {
            WindowManager windowManager2 = this.windowManager;
            if (windowManager2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("windowManager");
            } else {
                windowManager = windowManager2;
            }
            windowManager.addView(this.overlayView, $this$createOverlay_u24lambda_u240);
            Log.d(TAG, "Overlay created");
        } catch (Exception e) {
            Log.e(TAG, "Error creating overlay: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean createOverlay$lambda$1(OverlayService this$0, WindowManager.LayoutParams params, View view, MotionEvent event) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(params, "$params");
        if (botTouching()) {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                BotLog.INSTANCE.append(this$0, "The bot's own tap landed on the floating board - ignored, still running", BotLog.Kind.INFO);
            }
            return true;
        }
        switch (event.getAction()) {
            case 0:
                this$0.initialX = params.x;
                this$0.initialY = params.y;
                this$0.initialTouchX = event.getRawX();
                this$0.initialTouchY = event.getRawY();
                break;
            case 1:
                boolean moved = Math.abs(event.getRawX() - this$0.initialTouchX) >= 10.0f || Math.abs(event.getRawY() - this$0.initialTouchY) >= 10.0f;
                if (!moved) {
                    if (event.getEventTime() - event.getDownTime() >= 500) {
                        this$0.hudCompact = !this$0.hudCompact;
                        BotLog.INSTANCE.append(this$0, this$0.hudCompact ? "You shrank the HUD to its top line (long press)" : "You expanded the HUD (long press)", BotLog.Kind.USER);
                        this$0.render();
                    } else {
                        this$0.toggleBot("floating button");
                    }
                }
                break;
            case 2:
                params.x = this$0.initialX + ((int) (event.getRawX() - this$0.initialTouchX));
                params.y = this$0.initialY + ((int) (event.getRawY() - this$0.initialTouchY));
                WindowManager windowManager = this$0.windowManager;
                if (windowManager == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("windowManager");
                    windowManager = null;
                }
                windowManager.updateViewLayout(this$0.overlayView, params);
                break;
        }
        return true;
    }

    private final void removeOverlay() {
        try {
            View it = this.overlayView;
            if (it != null) {
                WindowManager windowManager = this.windowManager;
                if (windowManager == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("windowManager");
                    windowManager = null;
                }
                windowManager.removeView(it);
            }
            this.overlayView = null;
        } catch (Exception e) {
            Log.e(TAG, "Error removing overlay: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void render() {
        CharSequence string;
        boolean active = BotState.INSTANCE.isActive();
        BotState.Phase phase = BotState.INSTANCE.getPhase();
        View view = this.statusDot;
        if (view != null) {
            GradientDrawable $this$render_u24lambda_u243 = new GradientDrawable();
            $this$render_u24lambda_u243.setShape(1);
            $this$render_u24lambda_u243.setColor(Color.parseColor(active ? "#28A745" : "#DC3545"));
            $this$render_u24lambda_u243.setStroke(2, -1);
            view.setBackground($this$render_u24lambda_u243);
        }
        int count = BotState.INSTANCE.getGiveawaysEntered();
        BotState.HudBoard board = active ? BotState.INSTANCE.getBoard() : null;
        HudBoardView $this$render_u24lambda_u244 = this.hudBoard;
        if ($this$render_u24lambda_u244 != null) {
            $this$render_u24lambda_u244.setVisibility(board != null ? 0 : 8);
            $this$render_u24lambda_u244.setCompact(this.hudCompact);
            $this$render_u24lambda_u244.setBoard(board);
        }
        TextView textView = this.statusLabel;
        if (textView != null) {
            textView.setVisibility(board == null ? 0 : 8);
        }
        List lines = BotState.INSTANCE.getHud();
        TextView textView2 = this.statusLabel;
        if (textView2 != null) {
            if (active && (!lines.isEmpty())) {
                string = styleHud(this.hudCompact ? CollectionsKt.take(lines, 2) : lines);
            } else if (!active) {
                string = getString(R.string.overlay_paused);
            } else if (phase == BotState.Phase.ENTERING) {
                string = getString(R.string.overlay_entering);
            } else {
                if (BotState.INSTANCE.getDetail().length() > 0) {
                    string = BotState.INSTANCE.getDetail();
                } else {
                    string = phase == BotState.Phase.COOLDOWN ? getString(R.string.overlay_cooldown, new Object[]{nextCheckTime(), Integer.valueOf(count)}) : getString(R.string.overlay_watching, new Object[]{Integer.valueOf(count)});
                }
            }
            textView2.setText(string);
        }
        setPassThrough(botTouching() || active && phase == BotState.Phase.ENTERING);
    }

    private final void setPassThrough(boolean passThrough) {
        View view;
        int flags;
        WindowManager.LayoutParams params = this.layoutParams;
        if (params == null || (view = this.overlayView) == null) {
            return;
        }
        if (passThrough) {
            flags = params.flags | 16;
        } else {
            flags = params.flags & (-17);
        }
        if (flags == params.flags) {
            return;
        }
        params.flags = flags;
        try {
            WindowManager windowManager = this.windowManager;
            if (windowManager == null) {
                Intrinsics.throwUninitializedPropertyAccessException("windowManager");
                windowManager = null;
            }
            windowManager.updateViewLayout(view, params);
        } catch (Exception e) {
            Log.w(TAG, "Could not update overlay flags: " + e.getMessage());
        }
    }

    private final CharSequence styleHud(List<BotState.HudLine> lines) {
        OverlayService overlayService = this;
        SpannableStringBuilder text = new SpannableStringBuilder();
        List<BotState.HudLine> $this$forEachIndexed$iv = lines;
        int index$iv = 0;
        for (Object item$iv : $this$forEachIndexed$iv) {
            int index$iv2 = index$iv + 1;
            if (index$iv < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            BotState.HudLine line = (BotState.HudLine) item$iv;
            if (index$iv > 0) {
                text.append((CharSequence) "\n");
            }
            int start = text.length();
            text.append((CharSequence) line.getText());
            int end = text.length();
            text.setSpan(new ForegroundColorSpan(overlayService.toneColor(line.getTone())), start, end, 33);
            if (line.getBold()) {
                text.setSpan(new StyleSpan(1), start, end, 33);
            }
            if (line.getBig()) {
                text.setSpan(new RelativeSizeSpan(HEADLINE_SCALE), start, end, 33);
            }
            int star = StringsKt.indexOf((CharSequence) line.getText(), '*', 0, false);
            if (star >= 0) {
                text.setSpan(new ForegroundColorSpan(ContextCompat.getColor(overlayService, R.color.hud_star)), start + star, start + star + 1, 33);
            }
            overlayService = this;
            index$iv = index$iv2;
        }
        return text;
    }

    private final int toneColor(BotState.Tone tone) {
        int i;
        OverlayService overlayService = this;
        switch (WhenMappings.$EnumSwitchMapping$0[tone.ordinal()]) {
            case 1:
                i = R.color.hud_alert;
                break;
            case 2:
                i = R.color.hud_active;
                break;
            case 3:
                i = R.color.hud_info;
                break;
            case 4:
                i = R.color.hud_good;
                break;
            case 5:
                i = R.color.hud_warn;
                break;
            case 6:
                i = R.color.hud_muted;
                break;
            case 7:
                i = R.color.hud_next;
                break;
            case 8:
                i = R.color.white;
                break;
            default:
                throw new NoWhenBranchMatchedException();
        }
        return ContextCompat.getColor(overlayService, i);
    }

    private final String nextCheckTime() {
        String format = DateFormat.getTimeFormat(this).format(new Date(BotState.INSTANCE.getNextCheckAt()));
        Intrinsics.checkNotNullExpressionValue(format, "format(...)");
        return format;
    }

    private final void createNotificationChannel() {
        if (Build.VERSION.SDK_INT < 26) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID, getString(R.string.notification_channel_name), 2);
        channel.setDescription(getString(R.string.notification_channel_description));
        channel.setShowBadge(false);
        ((NotificationManager) getSystemService(NotificationManager.class)).createNotificationChannel(channel);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final String notificationTitle() {
        String doing;
        if (!BotState.INSTANCE.isActive()) {
            String string = getString(R.string.notification_paused_title);
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            return string;
        }
        BotState.HudBoard appBoard = BotState.INSTANCE.getAppBoard();
        if (appBoard == null || (doing = appBoard.getAction()) == null) {
            doing = BotState.INSTANCE.getDetail();
            if (!(doing.length() > 0)) {
                doing = null;
            }
            if (doing == null) {
                String string2 = getString(R.string.notification_running_title);
                Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
                return string2;
            }
        }
        Locale ROOT = Locale.ROOT;
        Intrinsics.checkNotNullExpressionValue(ROOT, "ROOT");
        String lower = doing.toLowerCase(ROOT);
        Intrinsics.checkNotNullExpressionValue(lower, "toLowerCase(...)");
        if (lower.length() == 0) {
            return lower;
        }
        String valueOf = String.valueOf(lower.charAt(0));
        Locale ROOT2 = Locale.ROOT;
        Intrinsics.checkNotNullExpressionValue(ROOT2, "ROOT");
        String upperCase = valueOf.toUpperCase(ROOT2);
        Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        String substring = lower.substring(1);
        Intrinsics.checkNotNullExpressionValue(substring, "substring(...)");
        return upperCase + substring;
    }

    private final String notificationText() {
        List parts = CollectionsKt.mutableListOf(getString(R.string.notification_counts, new Object[]{Integer.valueOf(BotState.INSTANCE.getSessionEntered()), Integer.valueOf(BotState.INSTANCE.getSessionRolls())}));
        Long valueOf = Long.valueOf(BotState.INSTANCE.getStopAt());
        long it = valueOf.longValue();
        if (!(it > 0)) {
            valueOf = null;
        }
        if (valueOf != null) {
            long it2 = valueOf.longValue();
            parts.add(getString(R.string.status_stops_at, new Object[]{DateFormat.getTimeFormat(this).format(new Date(it2))}));
        }
        return CollectionsKt.joinToString(parts, " · ", "", "", -1, "...", null);
    }

    private final Notification buildNotification() {
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, (Class<?>) MainActivity.class), 201326592);
        String toggle = getString(BotState.INSTANCE.isActive() ? R.string.action_pause : R.string.action_resume);
        Intrinsics.checkNotNullExpressionValue(toggle, "getString(...)");
        Notification build = new NotificationCompat.Builder(this, CHANNEL_ID).setContentTitle(notificationTitle()).setContentText(notificationText()).setSmallIcon(R.drawable.ic_gift).setContentIntent(open).addAction(R.drawable.ic_gift, toggle, buildNotification$serviceIntent(this, 201326592, 1, ACTION_TOGGLE)).addAction(R.drawable.ic_stop, getString(R.string.action_stop), buildNotification$serviceIntent(this, 201326592, 2, ACTION_STOP)).setOngoing(true).setOnlyAlertOnce(true).setPriority(-1).build();
        Intrinsics.checkNotNullExpressionValue(build, "build(...)");
        return build;
    }

    private static final PendingIntent buildNotification$serviceIntent(OverlayService this$0, int flags, int code, String action) {
        return PendingIntent.getService(this$0, code, new Intent(this$0, (Class<?>) OverlayService.class).setAction(action), flags);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updateNotification() {
        this.shownTitle = notificationTitle();
        try {
            NotificationManager notificationManager = (NotificationManager) getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.notify(1001, buildNotification());
            }
        } catch (Exception e) {
            Log.w(TAG, "Could not update notification: " + e.getMessage());
        }
    }
}
