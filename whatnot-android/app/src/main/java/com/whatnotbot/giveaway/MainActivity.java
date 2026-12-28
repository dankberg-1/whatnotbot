package com.whatnotbot.giveaway;

import android.content.Context;
import android.os.Parcelable;
import android.os.Build.VERSION;
import android.view.ViewGroup;
import kotlin.Metadata;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.text.Editable;
import android.text.format.DateFormat;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.whatnotbot.giveaway.BotLog;
import com.whatnotbot.giveaway.BotState;
import com.whatnotbot.giveaway.Rotation;
import com.whatnotbot.giveaway.StreamStats;
import com.whatnotbot.giveaway.Streams;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlinx.coroutines.DebugKt;
import kotlinx.coroutines.debug.internal.DebugCoroutineInfoImplKt;

public final class MainActivity extends AppCompatActivity {
    private static final int BEST_STREAMS_MAX = 8;
    private static final int BEST_STREAMS_MIN = 7;
    private static final int BEST_USERNAMES_MAX = 25;
    private static final int BEST_USERNAMES_MIN = 12;
    public static final String KEY_GIVEAWAY_COUNT = "giveaway_count";
    public static final String PREFS_NAME = "WhatnotBotPrefs";
    private static final int RECENT_LINES = 5;
    private static final int RECENT_LINE_MAX = 110;
    private static final int REQUEST_NOTIFICATIONS = 1001;
    private static final long TICK_MS = 1000;
    private EditText addStreamInput;
    private TextInputLayout addStreamLayout;
    private TextView boardLegend;
    private HudBoardView boardView;
    private Button btnEditStreams;
    private MaterialButton btnEndRun;
    private MaterialButton btnStartStop;
    private MaterialSwitch hostAuto;
    private TextView hostAutoLine;
    private ChipGroup modeGroup;
    private TextView modeLine;
    private TextView recentLog;
    private View root;
    private TextView rotationSummary;
    private View rowAccessibility;
    private View rowBattery;
    private View rowCalibrate;
    private View rowNotif;
    private View rowOverlay;
    private ChipGroup runForGroup;
    private View setupCard;
    private TextView setupSummary;
    private TextView setupTitle;
    private ChipGroup sourceGroup;
    private TextView sourceLine;
    private TextView statEntered;
    private TextView statRate;
    private TextView statRolls;
    private TextView statTime;
    private TextView statusDetail;
    private TextView statusPill;
    private TextView statusText;
    private TextView streamCount;
    private View streamEditor;
    private EditText streamLinks;
    private LinearLayout streamList;
    private int ticks;
    private MaterialToolbar toolbar;
    private TextView totalsLine;
    private static final List<Pair<Integer, Integer>> RUN_FOR = CollectionsKt.listOf(new Pair[]{TuplesKt.to(Integer.valueOf(R.id.runForever), 0), TuplesKt.to(Integer.valueOf(R.id.run2h), 2), TuplesKt.to(Integer.valueOf(R.id.run4h), 4), TuplesKt.to(Integer.valueOf(R.id.run8h), 8)});
    private static final List<Pair<Integer, Rotation.Mode>> MODES = CollectionsKt.listOf(new Pair[]{TuplesKt.to(Integer.valueOf(R.id.modeOriginal), Rotation.Mode.ORIGINAL), TuplesKt.to(Integer.valueOf(R.id.modeFast), Rotation.Mode.FAST_FURIOUS)});
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Function0<Unit> botListener = new Function0<Unit>() { // from class: com.whatnotbot.giveaway.MainActivity$botListener$1
        @Override // kotlin.jvm.functions.Function0
        public /* bridge */ /* synthetic */ Unit invoke() {
            invoke2();
            return Unit.INSTANCE;
        }

        /* renamed from: invoke, reason: avoid collision after fix types in other method */
        public final void invoke2() {
            MainActivity.this.refreshStatus();
        }
    };
    private final Function0<Unit> hudListener = new Function0<Unit>() { // from class: com.whatnotbot.giveaway.MainActivity$hudListener$1
        @Override // kotlin.jvm.functions.Function0
        public /* bridge */ /* synthetic */ Unit invoke() {
            invoke2();
            return Unit.INSTANCE;
        }

        /* renamed from: invoke, reason: avoid collision after fix types in other method */
        public final void invoke2() {
            HudBoardView hudBoardView;
            hudBoardView = MainActivity.this.boardView;
            if (hudBoardView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("boardView");
                hudBoardView = null;
            }
            hudBoardView.setBoard(BotState.INSTANCE.getAppBoard());
            MainActivity.this.refreshBoardVisibility();
        }
    };
    private final Runnable ticker = new Runnable() { // from class: com.whatnotbot.giveaway.MainActivity$ticker$1
        @Override // java.lang.Runnable
        public void run() {
            int i;
            Handler handler;
            MainActivity.this.refreshStatus();
            MainActivity mainActivity = MainActivity.this;
            i = mainActivity.ticks;
            mainActivity.ticks = i + 1;
            if (i % 3 == 0) {
                MainActivity.this.refreshRecentLog();
            }
            handler = MainActivity.this.handler;
            handler.postDelayed(this, 1000L);
        }
    };

    private enum State {
        SETUP,
        NOT_CONNECTED,
        STOPPED,
        PAUSED,
        RUNNING;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<State> getEntries() {
            return $ENTRIES;
        }
    }

    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;
        public static final /* synthetic */ int[] $EnumSwitchMapping$1;
        public static final /* synthetic */ int[] $EnumSwitchMapping$2;

        static {
            int[] iArr = new int[Rotation.Mode.values().length];
            try {
                iArr[Rotation.Mode.ORIGINAL.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[Rotation.Mode.FAST_FURIOUS.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            $EnumSwitchMapping$0 = iArr;
            int[] iArr2 = new int[State.values().length];
            try {
                iArr2[State.SETUP.ordinal()] = 1;
            } catch (NoSuchFieldError e3) {
            }
            try {
                iArr2[State.NOT_CONNECTED.ordinal()] = 2;
            } catch (NoSuchFieldError e4) {
            }
            try {
                iArr2[State.STOPPED.ordinal()] = 3;
            } catch (NoSuchFieldError e5) {
            }
            try {
                iArr2[State.PAUSED.ordinal()] = 4;
            } catch (NoSuchFieldError e6) {
            }
            try {
                iArr2[State.RUNNING.ordinal()] = 5;
            } catch (NoSuchFieldError e7) {
            }
            $EnumSwitchMapping$1 = iArr2;
            int[] iArr3 = new int[Streams.AddResult.values().length];
            try {
                iArr3[Streams.AddResult.ADDED.ordinal()] = 1;
            } catch (NoSuchFieldError e8) {
            }
            try {
                iArr3[Streams.AddResult.DUPLICATE.ordinal()] = 2;
            } catch (NoSuchFieldError e9) {
            }
            try {
                iArr3[Streams.AddResult.FULL.ordinal()] = 3;
            } catch (NoSuchFieldError e10) {
            }
            try {
                iArr3[Streams.AddResult.INVALID.ordinal()] = 4;
            } catch (NoSuchFieldError e11) {
            }
            $EnumSwitchMapping$2 = iArr3;
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        BotState.INSTANCE.init(this);
        Calibration.INSTANCE.init(this);
        Streams.INSTANCE.init(this);
        StreamStats.INSTANCE.init(this);
        HostBook.INSTANCE.init(this);
        initViews();
        setupClickListeners();
        requestNotificationPermission();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        BotState.INSTANCE.addListener(this.botListener);
        BotState.INSTANCE.addHudListener(this.hudListener);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        BotState.INSTANCE.removeListener(this.botListener);
        BotState.INSTANCE.removeHudListener(this.hudListener);
        super.onStop();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        refreshSetup();
        refreshStatus();
        refreshStreams();
        refreshRecentLog();
        HudBoardView hudBoardView = this.boardView;
        if (hudBoardView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("boardView");
            hudBoardView = null;
        }
        hudBoardView.setBoard(BotState.INSTANCE.getAppBoard());
        refreshBoardVisibility();
        this.handler.removeCallbacks(this.ticker);
        this.handler.postDelayed(this.ticker, TICK_MS);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        this.handler.removeCallbacks(this.ticker);
        super.onPause();
    }

    private final void initViews() {
        Object element$iv;
        View findViewById = findViewById(R.id.root);
        Intrinsics.checkNotNullExpressionValue(findViewById, "findViewById(...)");
        this.root = findViewById;
        View findViewById2 = findViewById(R.id.toolbar);
        Intrinsics.checkNotNullExpressionValue(findViewById2, "findViewById(...)");
        this.toolbar = (MaterialToolbar) findViewById2;
        View findViewById3 = findViewById(R.id.setupCard);
        Intrinsics.checkNotNullExpressionValue(findViewById3, "findViewById(...)");
        this.setupCard = findViewById3;
        View findViewById4 = findViewById(R.id.setupTitle);
        Intrinsics.checkNotNullExpressionValue(findViewById4, "findViewById(...)");
        this.setupTitle = (TextView) findViewById4;
        View findViewById5 = findViewById(R.id.setupSummary);
        Intrinsics.checkNotNullExpressionValue(findViewById5, "findViewById(...)");
        this.setupSummary = (TextView) findViewById5;
        View findViewById6 = findViewById(R.id.rowAccessibility);
        Intrinsics.checkNotNullExpressionValue(findViewById6, "findViewById(...)");
        this.rowAccessibility = findViewById6;
        View findViewById7 = findViewById(R.id.rowOverlay);
        Intrinsics.checkNotNullExpressionValue(findViewById7, "findViewById(...)");
        this.rowOverlay = findViewById7;
        View findViewById8 = findViewById(R.id.rowNotif);
        Intrinsics.checkNotNullExpressionValue(findViewById8, "findViewById(...)");
        this.rowNotif = findViewById8;
        View findViewById9 = findViewById(R.id.rowBattery);
        Intrinsics.checkNotNullExpressionValue(findViewById9, "findViewById(...)");
        this.rowBattery = findViewById9;
        View findViewById10 = findViewById(R.id.rowCalibrate);
        Intrinsics.checkNotNullExpressionValue(findViewById10, "findViewById(...)");
        this.rowCalibrate = findViewById10;
        View findViewById11 = findViewById(R.id.statusPill);
        Intrinsics.checkNotNullExpressionValue(findViewById11, "findViewById(...)");
        this.statusPill = (TextView) findViewById11;
        View findViewById12 = findViewById(R.id.statusText);
        Intrinsics.checkNotNullExpressionValue(findViewById12, "findViewById(...)");
        this.statusText = (TextView) findViewById12;
        View findViewById13 = findViewById(R.id.statusDetail);
        Intrinsics.checkNotNullExpressionValue(findViewById13, "findViewById(...)");
        this.statusDetail = (TextView) findViewById13;
        View findViewById14 = findViewById(R.id.boardView);
        Intrinsics.checkNotNullExpressionValue(findViewById14, "findViewById(...)");
        this.boardView = (HudBoardView) findViewById14;
        View findViewById15 = findViewById(R.id.boardLegend);
        Intrinsics.checkNotNullExpressionValue(findViewById15, "findViewById(...)");
        this.boardLegend = (TextView) findViewById15;
        View findViewById16 = findViewById(R.id.btnStartStop);
        Intrinsics.checkNotNullExpressionValue(findViewById16, "findViewById(...)");
        this.btnStartStop = (MaterialButton) findViewById16;
        View findViewById17 = findViewById(R.id.btnEndRun);
        Intrinsics.checkNotNullExpressionValue(findViewById17, "findViewById(...)");
        this.btnEndRun = (MaterialButton) findViewById17;
        View findViewById18 = findViewById(R.id.runForGroup);
        Intrinsics.checkNotNullExpressionValue(findViewById18, "findViewById(...)");
        this.runForGroup = (ChipGroup) findViewById18;
        View findViewById19 = findViewById(R.id.modeGroup);
        Intrinsics.checkNotNullExpressionValue(findViewById19, "findViewById(...)");
        this.modeGroup = (ChipGroup) findViewById19;
        View findViewById20 = findViewById(R.id.modeLine);
        Intrinsics.checkNotNullExpressionValue(findViewById20, "findViewById(...)");
        this.modeLine = (TextView) findViewById20;
        View findViewById21 = findViewById(R.id.sourceGroup);
        Intrinsics.checkNotNullExpressionValue(findViewById21, "findViewById(...)");
        this.sourceGroup = (ChipGroup) findViewById21;
        View findViewById22 = findViewById(R.id.sourceLine);
        Intrinsics.checkNotNullExpressionValue(findViewById22, "findViewById(...)");
        this.sourceLine = (TextView) findViewById22;
        View findViewById23 = findViewById(R.id.statTime);
        Intrinsics.checkNotNullExpressionValue(findViewById23, "findViewById(...)");
        this.statTime = (TextView) findViewById23;
        View findViewById24 = findViewById(R.id.statEntered);
        Intrinsics.checkNotNullExpressionValue(findViewById24, "findViewById(...)");
        this.statEntered = (TextView) findViewById24;
        View findViewById25 = findViewById(R.id.statRolls);
        Intrinsics.checkNotNullExpressionValue(findViewById25, "findViewById(...)");
        this.statRolls = (TextView) findViewById25;
        View findViewById26 = findViewById(R.id.statRate);
        Intrinsics.checkNotNullExpressionValue(findViewById26, "findViewById(...)");
        this.statRate = (TextView) findViewById26;
        View findViewById27 = findViewById(R.id.totalsLine);
        Intrinsics.checkNotNullExpressionValue(findViewById27, "findViewById(...)");
        this.totalsLine = (TextView) findViewById27;
        View findViewById28 = findViewById(R.id.streamCount);
        Intrinsics.checkNotNullExpressionValue(findViewById28, "findViewById(...)");
        this.streamCount = (TextView) findViewById28;
        View findViewById29 = findViewById(R.id.rotationSummary);
        Intrinsics.checkNotNullExpressionValue(findViewById29, "findViewById(...)");
        this.rotationSummary = (TextView) findViewById29;
        View findViewById30 = findViewById(R.id.hostAuto);
        Intrinsics.checkNotNullExpressionValue(findViewById30, "findViewById(...)");
        this.hostAuto = (MaterialSwitch) findViewById30;
        View findViewById31 = findViewById(R.id.hostAutoLine);
        Intrinsics.checkNotNullExpressionValue(findViewById31, "findViewById(...)");
        this.hostAutoLine = (TextView) findViewById31;
        MaterialSwitch materialSwitch = this.hostAuto;
        ChipGroup chipGroup = null;
        if (materialSwitch == null) {
            Intrinsics.throwUninitializedPropertyAccessException("hostAuto");
            materialSwitch = null;
        }
        materialSwitch.setChecked(HostBook.INSTANCE.getAuto());
        refreshHostAutoLine();
        View findViewById32 = findViewById(R.id.addStreamLayout);
        Intrinsics.checkNotNullExpressionValue(findViewById32, "findViewById(...)");
        this.addStreamLayout = (TextInputLayout) findViewById32;
        View findViewById33 = findViewById(R.id.addStreamInput);
        Intrinsics.checkNotNullExpressionValue(findViewById33, "findViewById(...)");
        this.addStreamInput = (EditText) findViewById33;
        View findViewById34 = findViewById(R.id.streamList);
        Intrinsics.checkNotNullExpressionValue(findViewById34, "findViewById(...)");
        this.streamList = (LinearLayout) findViewById34;
        View findViewById35 = findViewById(R.id.btnEditStreams);
        Intrinsics.checkNotNullExpressionValue(findViewById35, "findViewById(...)");
        this.btnEditStreams = (Button) findViewById35;
        View findViewById36 = findViewById(R.id.streamEditor);
        Intrinsics.checkNotNullExpressionValue(findViewById36, "findViewById(...)");
        this.streamEditor = findViewById36;
        View findViewById37 = findViewById(R.id.streamLinks);
        Intrinsics.checkNotNullExpressionValue(findViewById37, "findViewById(...)");
        this.streamLinks = (EditText) findViewById37;
        View findViewById38 = findViewById(R.id.recentLog);
        Intrinsics.checkNotNullExpressionValue(findViewById38, "findViewById(...)");
        this.recentLog = (TextView) findViewById38;
        MaterialToolbar materialToolbar = this.toolbar;
        if (materialToolbar == null) {
            Intrinsics.throwUninitializedPropertyAccessException("toolbar");
            materialToolbar = null;
        }
        materialToolbar.setSubtitle(getString(R.string.build_line, new Object[]{GiveawayAccessibilityService.BUILD_MARKER}));
        int hours = BotState.INSTANCE.getRunForHours();
        ChipGroup chipGroup2 = this.runForGroup;
        if (chipGroup2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("runForGroup");
            chipGroup2 = null;
        }
        Iterable $this$firstOrNull$iv = RUN_FOR;
        Iterator it = $this$firstOrNull$iv.iterator();
        while (true) {
            if (it.hasNext()) {
                element$iv = it.next();
                Pair it2 = (Pair) element$iv;
                Object it3 = ((Number) it2.getSecond()).intValue() == hours ? (Object) 1 : null;
                if (it3 != null) {
                    break;
                }
            } else {
                element$iv = null;
                break;
            }
        }
        Pair pair = (Pair) element$iv;
        chipGroup2.check(pair != null ? ((Number) pair.getFirst()).intValue() : R.id.runForever);
        Rotation.Mode mode = BotState.INSTANCE.getMode();
        ChipGroup chipGroup3 = this.modeGroup;
        if (chipGroup3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("modeGroup");
            chipGroup3 = null;
        }
        Iterable $this$first$iv = MODES;
        for (Object element$iv2 : $this$first$iv) {
            Pair it4 = (Pair) element$iv2;
            Object it5 = it4.getSecond() == mode ? (Object) 1 : null;
            if (it5 != null) {
                chipGroup3.check(((Number) ((Pair) element$iv2).getFirst()).intValue());
                refreshModeLine();
                ChipGroup chipGroup4 = this.sourceGroup;
                if (chipGroup4 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("sourceGroup");
                } else {
                    chipGroup = chipGroup4;
                }
                chipGroup.check(Streams.INSTANCE.getFromFollowed() ? R.id.sourceFollowed : R.id.sourceList);
                refreshSourceLine();
                return;
            }
        }
        throw new NoSuchElementException("Collection contains no element matching the predicate.");
    }

    private final void refreshHostAutoLine() {
        TextView textView = this.hostAutoLine;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("hostAutoLine");
            textView = null;
        }
        textView.setText(HostBook.INSTANCE.getAuto() ? getString(R.string.hosts_auto_on, new Object[]{Integer.valueOf(HostBook.INSTANCE.targetActive())}) : getString(R.string.hosts_auto_off));
    }

    private final void showHosts() {
        GiveawayAccessibilityService companion = GiveawayAccessibilityService.INSTANCE.getInstance();
        String fromService = companion != null ? companion.hostReport() : null;
        final String text;
        if (fromService != null) {
            text = fromService;
        } else {
            text = HostBook.INSTANCE.reportNow(link -> {
                for (Streams.Entry e : Streams.INSTANCE.getAllEntries()) {
                    if (Intrinsics.areEqual(e.getLink(), link) && e.getName() != null) return e.getName();
                }
                String seller = Streams.INSTANCE.sellerFor(link);
                return seller == null ? link : seller;
            });
        }
        new MaterialAlertDialogBuilder(this).setTitle(R.string.hosts_title).setMessage((CharSequence) text).setPositiveButton(R.string.hosts_save, new DialogInterface.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda16
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.showHosts$lambda$4(MainActivity.this, text, dialogInterface, i);
            }
        }).setNeutralButton(R.string.hosts_clear, new DialogInterface.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda17
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.confirmClearHosts();
            }
        }).setNegativeButton(R.string.close, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showHosts$lambda$4(MainActivity this$0, String text, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(text, "$text");
        String name = BotLog.INSTANCE.saveTextToDownloads(this$0, "giveaway-bot-hosts", text);
        Toast.makeText(this$0, name != null ? this$0.getString(R.string.hosts_saved, new Object[]{name}) : this$0.getString(R.string.hosts_save_failed), 1).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void confirmClearHosts() {
        new MaterialAlertDialogBuilder(this).setTitle(R.string.hosts_clear_title).setMessage(R.string.hosts_clear_confirm).setPositiveButton(R.string.hosts_clear_do, new DialogInterface.OnClickListener() {
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.clearHosts();
            }
        }).setNegativeButton(R.string.close, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void clearHosts() {
        StreamStats.INSTANCE.clear();
        HostBook.INSTANCE.clear();
        // On Followed Hosts the report lists the roster the bot remembered from the page, not the
        // learned stats - so forget it too, or the hosts linger as empty NEW rows. In list mode the
        // roster is the user's own typed sellers, which Clear report must not delete.
        if (Streams.INSTANCE.getFromFollowed()) {
            Streams.INSTANCE.setFollowed(CollectionsKt.emptyList());
        }
        GiveawayAccessibilityService companion = GiveawayAccessibilityService.INSTANCE.getInstance();
        if (companion != null) {
            companion.resetRotation();
        }
        BotLog.INSTANCE.append(this, "Cleared the host report (app screen): every host forgotten, including repost times" + (Streams.INSTANCE.getFromFollowed() ? "; Followed Hosts roster re-read on the next run" : ""), BotLog.Kind.USER);
        refreshSetup();
        refreshStreams();
        refreshRecentLog();
        refreshStatus();
        Toast.makeText(this, R.string.hosts_cleared, 1).show();
    }

    private final void refreshSourceLine() {
        TextView textView = this.sourceLine;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sourceLine");
            textView = null;
        }
        textView.setText(Streams.INSTANCE.getFromFollowed() ? R.string.source_followed_line : R.string.source_list_line);
    }

    private final void refreshModeLine() {
        int i;
        TextView textView = this.modeLine;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("modeLine");
            textView = null;
        }
        switch (WhenMappings.$EnumSwitchMapping$0[BotState.INSTANCE.getMode().ordinal()]) {
            case 1:
                i = R.string.mode_original_line;
                break;
            case 2:
                i = R.string.mode_fast_line;
                break;
            default:
                throw new NoWhenBranchMatchedException();
        }
        textView.setText(i);
    }

    private final void setupClickListeners() {
        MaterialSwitch materialSwitch = this.hostAuto;
        Button button = null;
        if (materialSwitch == null) {
            Intrinsics.throwUninitializedPropertyAccessException("hostAuto");
            materialSwitch = null;
        }
        materialSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda11
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                MainActivity.setupClickListeners$lambda$5(MainActivity.this, compoundButton, z);
            }
        });
        MaterialToolbar materialToolbar = this.toolbar;
        if (materialToolbar == null) {
            Intrinsics.throwUninitializedPropertyAccessException("toolbar");
            materialToolbar = null;
        }
        materialToolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda28
            @Override // androidx.appcompat.widget.Toolbar.OnMenuItemClickListener
            public final boolean onMenuItemClick(MenuItem menuItem) {
                boolean z;
                z = MainActivity.setupClickListeners$lambda$6(MainActivity.this, menuItem);
                return z;
            }
        });
        ((Button) findViewById(R.id.btnAccessibility)).setOnClickListener(new View.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.setupClickListeners$lambda$7(MainActivity.this, view);
            }
        });
        ((Button) findViewById(R.id.btnOverlay)).setOnClickListener(new View.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.setupClickListeners$lambda$8(MainActivity.this, view);
            }
        });
        ((Button) findViewById(R.id.btnNotif)).setOnClickListener(new View.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.setupClickListeners$lambda$9(MainActivity.this, view);
            }
        });
        ((Button) findViewById(R.id.btnBattery)).setOnClickListener(new View.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.setupClickListeners$lambda$10(MainActivity.this, view);
            }
        });
        ((Button) findViewById(R.id.btnCalibrate)).setOnClickListener(new View.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.setupClickListeners$lambda$11(MainActivity.this, view);
            }
        });
        MaterialButton materialButton = this.btnStartStop;
        if (materialButton == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnStartStop");
            materialButton = null;
        }
        materialButton.setOnClickListener(new View.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.setupClickListeners$lambda$12(MainActivity.this, view);
            }
        });
        MaterialButton materialButton2 = this.btnEndRun;
        if (materialButton2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnEndRun");
            materialButton2 = null;
        }
        materialButton2.setOnClickListener(new View.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.setupClickListeners$lambda$13(MainActivity.this, view);
            }
        });
        ChipGroup chipGroup = this.runForGroup;
        if (chipGroup == null) {
            Intrinsics.throwUninitializedPropertyAccessException("runForGroup");
            chipGroup = null;
        }
        chipGroup.setOnCheckedStateChangeListener(new ChipGroup.OnCheckedStateChangeListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda8
            @Override // com.google.android.material.chip.ChipGroup.OnCheckedStateChangeListener
            public final void onCheckedChanged(ChipGroup chipGroup2, List list) {
                MainActivity.setupClickListeners$lambda$15(MainActivity.this, chipGroup2, list);
            }
        });
        ChipGroup chipGroup2 = this.modeGroup;
        if (chipGroup2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("modeGroup");
            chipGroup2 = null;
        }
        chipGroup2.setOnCheckedStateChangeListener(new ChipGroup.OnCheckedStateChangeListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda21
            @Override // com.google.android.material.chip.ChipGroup.OnCheckedStateChangeListener
            public final void onCheckedChanged(ChipGroup chipGroup3, List list) {
                MainActivity.setupClickListeners$lambda$17(MainActivity.this, chipGroup3, list);
            }
        });
        ChipGroup chipGroup3 = this.sourceGroup;
        if (chipGroup3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sourceGroup");
            chipGroup3 = null;
        }
        chipGroup3.setOnCheckedStateChangeListener(new ChipGroup.OnCheckedStateChangeListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda22
            @Override // com.google.android.material.chip.ChipGroup.OnCheckedStateChangeListener
            public final void onCheckedChanged(ChipGroup chipGroup4, List list) {
                MainActivity.setupClickListeners$lambda$18(MainActivity.this, chipGroup4, list);
            }
        });
        ((Button) findViewById(R.id.btnAddStream)).setOnClickListener(new View.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda23
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.setupClickListeners$lambda$19(MainActivity.this, view);
            }
        });
        EditText editText = this.addStreamInput;
        if (editText == null) {
            Intrinsics.throwUninitializedPropertyAccessException("addStreamInput");
            editText = null;
        }
        editText.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda24
            @Override // android.widget.TextView.OnEditorActionListener
            public final boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                boolean z;
                z = MainActivity.setupClickListeners$lambda$20(MainActivity.this, textView, i, keyEvent);
                return z;
            }
        });
        Button button2 = this.btnEditStreams;
        if (button2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnEditStreams");
        } else {
            button = button2;
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda25
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.setupClickListeners$lambda$21(MainActivity.this, view);
            }
        });
        ((Button) findViewById(R.id.btnSaveStreams)).setOnClickListener(new View.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda26
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.setupClickListeners$lambda$22(MainActivity.this, view);
            }
        });
        ((Button) findViewById(R.id.btnFullLog)).setOnClickListener(new View.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda27
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.setupClickListeners$lambda$23(MainActivity.this, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupClickListeners$lambda$5(MainActivity this$0, CompoundButton compoundButton, boolean on) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (on == HostBook.INSTANCE.getAuto()) {
            return;
        }
        HostBook.INSTANCE.setAuto(on);
        this$0.refreshHostAutoLine();
        this$0.refreshStreams();
        BotLog.INSTANCE.append(this$0, on ? "Hosts: managed by the bot (set by you)" : "Hosts: every host switched on rotates (set by you)", BotLog.Kind.USER);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean setupClickListeners$lambda$6(MainActivity this$0, MenuItem item) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        int itemId = item.getItemId();
        if (itemId != R.id.menu_report) {
            if (itemId != R.id.menu_hosts) {
                if (itemId != R.id.menu_log) {
                    if (itemId != R.id.menu_calibrate) {
                        if (itemId != R.id.menu_reset) {
                            if (itemId != R.id.menu_help) {
                                return false;
                            }
                            this$0.showHelp();
                            return true;
                        }
                        this$0.confirmReset();
                        return true;
                    }
                    this$0.openCalibration();
                    return true;
                }
                this$0.showLog();
                return true;
            }
            this$0.showHosts();
            return true;
        }
        this$0.showReport();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupClickListeners$lambda$7(MainActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.startActivity(new Intent("android.settings.ACCESSIBILITY_SETTINGS"));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupClickListeners$lambda$8(MainActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.openOverlaySettings();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupClickListeners$lambda$9(MainActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.fixNotifications();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupClickListeners$lambda$10(MainActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.fixBattery();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupClickListeners$lambda$11(MainActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.openCalibration();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupClickListeners$lambda$12(MainActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (this$0.paused()) {
            this$0.resume();
        } else {
            this$0.toggleService();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupClickListeners$lambda$13(MainActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.endPausedRun();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupClickListeners$lambda$15(MainActivity this$0, ChipGroup chipGroup, List ids) {
        Object element$iv;
        int hours;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chipGroup, "<anonymous parameter 0>");
        Intrinsics.checkNotNullParameter(ids, "ids");
        Iterable $this$firstOrNull$iv = RUN_FOR;
        Iterator it = $this$firstOrNull$iv.iterator();
        while (true) {
            if (!it.hasNext()) {
                element$iv = null;
                break;
            }
            element$iv = it.next();
            Pair it2 = (Pair) element$iv;
            int intValue = ((Number) it2.getFirst()).intValue();
            Integer num = (Integer) CollectionsKt.firstOrNull(ids);
            if (num != null && intValue == num.intValue()) {
                break;
            }
        }
        Pair pair = (Pair) element$iv;
        if (pair == null || (hours = ((Number) pair.getSecond()).intValue()) == BotState.INSTANCE.getRunForHours()) {
            return;
        }
        BotState.INSTANCE.setRunForHours(hours);
        BotLog.INSTANCE.append(this$0, hours == 0 ? "Run for: until you stop it (set by you)" : "Run for: " + hours + "h (set by you)", BotLog.Kind.USER);
        this$0.refreshStatus();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupClickListeners$lambda$17(MainActivity this$0, ChipGroup chipGroup, List ids) {
        Object element$iv;
        Rotation.Mode mode;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chipGroup, "<anonymous parameter 0>");
        Intrinsics.checkNotNullParameter(ids, "ids");
        Iterable $this$firstOrNull$iv = MODES;
        Iterator it = $this$firstOrNull$iv.iterator();
        while (true) {
            if (!it.hasNext()) {
                element$iv = null;
                break;
            }
            element$iv = it.next();
            Pair it2 = (Pair) element$iv;
            int intValue = ((Number) it2.getFirst()).intValue();
            Integer num = (Integer) CollectionsKt.firstOrNull(ids);
            if (num != null && intValue == num.intValue()) {
                break;
            }
        }
        Pair pair = (Pair) element$iv;
        if (pair == null || (mode = (Rotation.Mode) pair.getSecond()) == null || mode == BotState.INSTANCE.getMode()) {
            return;
        }
        BotState.INSTANCE.setMode(mode);
        this$0.refreshModeLine();
        this$0.refreshHostAutoLine();
        this$0.refreshStatus();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupClickListeners$lambda$18(MainActivity this$0, ChipGroup chipGroup, List ids) {
        boolean followed;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(chipGroup, "<anonymous parameter 0>");
        Intrinsics.checkNotNullParameter(ids, "ids");
        Integer num = (Integer) CollectionsKt.firstOrNull(ids);
        int i = R.id.sourceFollowed;
        if (num != null && num.intValue() == i) {
            followed = true;
        } else {
            int i2 = R.id.sourceList;
            if (num == null || num.intValue() != i2) {
                return;
            } else {
                followed = false;
            }
        }
        if (followed == Streams.INSTANCE.getFromFollowed()) {
            return;
        }
        Streams.INSTANCE.setFromFollowed(followed);
        BotLog.INSTANCE.append(this$0, followed ? "Streams: the first " + Streams.INSTANCE.getFollowedCount() + " live on Followed Hosts (set by you)" : "Streams: your list (set by you)", BotLog.Kind.USER);
        this$0.refreshSourceLine();
        this$0.refreshStatus();
        this$0.refreshStreams();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupClickListeners$lambda$19(MainActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.addStream();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean setupClickListeners$lambda$20(MainActivity this$0, TextView textView, int action, KeyEvent keyEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (action != 6) {
            return false;
        }
        this$0.addStream();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupClickListeners$lambda$21(MainActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        View view = this$0.streamEditor;
        if (view == null) {
            Intrinsics.throwUninitializedPropertyAccessException("streamEditor");
            view = null;
        }
        this$0.showEditor(view.getVisibility() != 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupClickListeners$lambda$22(MainActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.saveStreams();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void setupClickListeners$lambda$23(MainActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.showLog();
    }

    private final boolean paused() {
        return (BotState.INSTANCE.isActive() || OverlayService.INSTANCE.getInstance() == null) ? false : true;
    }

    private final State state() {
        if (isAccessibilityServiceEnabled() && Settings.canDrawOverlays(this)) {
            return GiveawayAccessibilityService.INSTANCE.getInstance() == null ? State.NOT_CONNECTED : BotState.INSTANCE.isActive() ? State.RUNNING : paused() ? State.PAUSED : State.STOPPED;
        }
        return State.SETUP;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void refreshStatus() {
        Pair pair;
        String string;
        String str;
        String detail;
        int i;
        State state = state();
        switch (WhenMappings.$EnumSwitchMapping$1[state.ordinal()]) {
            case 1:
                pair = TuplesKt.to(Integer.valueOf(R.string.pill_setup), Integer.valueOf(R.color.whatnot_primary));
                break;
            case 2:
                pair = TuplesKt.to(Integer.valueOf(R.string.pill_not_connected), Integer.valueOf(R.color.status_warn));
                break;
            case 3:
                pair = TuplesKt.to(Integer.valueOf(R.string.pill_stopped), Integer.valueOf(R.color.status_stopped));
                break;
            case 4:
                pair = TuplesKt.to(Integer.valueOf(R.string.pill_paused), Integer.valueOf(R.color.status_warn));
                break;
            case 5:
                pair = TuplesKt.to(Integer.valueOf(R.string.pill_running), Integer.valueOf(R.color.success_green));
                break;
            default:
                throw new NoWhenBranchMatchedException();
        }
        int pill = ((Number) pair.component1()).intValue();
        int pillColor = ((Number) pair.component2()).intValue();
        TextView textView = this.statusPill;
        MaterialButton materialButton = null;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("statusPill");
            textView = null;
        }
        textView.setText(pill);
        TextView textView2 = this.statusPill;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("statusPill");
            textView2 = null;
        }
        textView2.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, pillColor)));
        BotState.HudBoard board = BotState.INSTANCE.getAppBoard();
        TextView textView3 = this.statusText;
        if (textView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("statusText");
            textView3 = null;
        }
        boolean z = true;
        switch (WhenMappings.$EnumSwitchMapping$1[state.ordinal()]) {
            case 1:
                str = getString(R.string.status_line_setup);
                break;
            case 2:
                str = getString(R.string.status_line_not_connected);
                break;
            case 3:
                str = getString(R.string.status_line_stopped);
                break;
            case 4:
                str = getString(R.string.status_line_paused);
                break;
            case 5:
                if (board != null) {
                    string = runLine();
                } else {
                    if (BotState.INSTANCE.getDetail().length() > 0) {
                        string = BotState.INSTANCE.getDetail();
                    } else {
                        string = getString(R.string.status_line_watching);
                        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                    }
                }
                str = string;
                break;
            default:
                throw new NoWhenBranchMatchedException();
        }
        textView3.setText(str);
        if (state == State.NOT_CONNECTED) {
            detail = getString(R.string.status_detail_not_connected);
        } else {
            if (state == State.RUNNING) {
                GiveawayAccessibilityService companion = GiveawayAccessibilityService.INSTANCE.getInstance();
                if (companion != null && companion.getWhatnotAway()) {
                    detail = getString(R.string.status_detail_away);
                }
            }
            detail = (state != State.RUNNING || Streams.INSTANCE.getRotating() || Streams.INSTANCE.getFromFollowed()) ? null : getString(R.string.status_detail_single);
        }
        TextView textView4 = this.statusDetail;
        if (textView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("statusDetail");
            textView4 = null;
        }
        textView4.setText(detail != null ? detail : "");
        TextView textView5 = this.statusDetail;
        if (textView5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("statusDetail");
            textView5 = null;
        }
        textView5.setVisibility(detail != null ? 0 : 8);
        boolean running = BotState.INSTANCE.isActive();
        boolean paused = state == State.PAUSED;
        MaterialButton materialButton2 = this.btnStartStop;
        if (materialButton2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnStartStop");
            materialButton2 = null;
        }
        if (running) {
            i = R.string.stop_bot;
        } else {
            i = paused ? R.string.resume_bot : R.string.start_bot;
        }
        materialButton2.setText(getString(i));
        MaterialButton materialButton3 = this.btnEndRun;
        if (materialButton3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnEndRun");
            materialButton3 = null;
        }
        materialButton3.setVisibility(paused ? 0 : 8);
        MaterialButton materialButton4 = this.btnStartStop;
        if (materialButton4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnStartStop");
            materialButton4 = null;
        }
        materialButton4.setIconResource(running ? R.drawable.ic_stop : R.drawable.ic_play);
        MaterialButton materialButton5 = this.btnStartStop;
        if (materialButton5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnStartStop");
            materialButton5 = null;
        }
        materialButton5.setBackgroundTintList(ContextCompat.getColorStateList(this, running ? R.color.whatnot_primary : R.color.success_green));
        MaterialButton materialButton6 = this.btnStartStop;
        if (materialButton6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnStartStop");
            materialButton6 = null;
        }
        if (!running && !paused && state != State.STOPPED) {
            z = false;
        }
        materialButton6.setEnabled(z);
        MaterialButton materialButton7 = this.btnStartStop;
        if (materialButton7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnStartStop");
            materialButton7 = null;
        }
        MaterialButton materialButton8 = this.btnStartStop;
        if (materialButton8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnStartStop");
        } else {
            materialButton = materialButton8;
        }
        materialButton7.setAlpha(materialButton.isEnabled() ? 1.0f : 0.5f);
        refreshSession();
        refreshBoardVisibility();
    }

    private final String runLine() {
        String streams = getString(R.string.status_line_rotating, new Object[]{Integer.valueOf(Streams.INSTANCE.getEntries().size())}) + " · " + BotState.INSTANCE.getMode().getLabel();
        long stopAt = BotState.INSTANCE.getStopAt();
        if (stopAt <= 0) {
            return streams;
        }
        return streams + " · " + getString(R.string.status_stops_at, new Object[]{clockTime(stopAt)});
    }

    private final String clockTime(long at) {
        String format = DateFormat.getTimeFormat(this).format(new Date(at));
        Intrinsics.checkNotNullExpressionValue(format, "format(...)");
        return format;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void refreshBoardVisibility() {
        HudBoardView hudBoardView = this.boardView;
        HudBoardView hudBoardView2 = null;
        if (hudBoardView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("boardView");
            hudBoardView = null;
        }
        hudBoardView.setVisibility((!BotState.INSTANCE.isActive() || BotState.INSTANCE.getAppBoard() == null) ? 8 : 0);
        TextView textView = this.boardLegend;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("boardLegend");
            textView = null;
        }
        HudBoardView hudBoardView3 = this.boardView;
        if (hudBoardView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("boardView");
        } else {
            hudBoardView2 = hudBoardView3;
        }
        textView.setVisibility(hudBoardView2.getVisibility());
    }

    private final void refreshSession() {
        String str = "–";
        long start = BotState.INSTANCE.getSessionStartedAt();
        Long valueOf = Long.valueOf(BotState.INSTANCE.getSessionEndedAt());
        long it = valueOf.longValue();
        boolean z = it > 0;
        TextView textView = null;
        if (!z) {
            valueOf = null;
        }
        long end = valueOf != null ? valueOf.longValue() : System.currentTimeMillis();
        long elapsed = start > 0 ? RangesKt.coerceAtLeast(end - start, 0L) : 0L;
        int rolls = BotState.INSTANCE.getSessionRolls();
        TextView textView2 = this.statTime;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("statTime");
            textView2 = null;
        }
        textView2.setText(start > 0 ? duration(elapsed) : "–");
        TextView textView3 = this.statEntered;
        if (textView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("statEntered");
            textView3 = null;
        }
        textView3.setText(start > 0 ? String.valueOf(BotState.INSTANCE.getSessionEntered()) : "–");
        TextView textView4 = this.statRolls;
        if (textView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("statRolls");
            textView4 = null;
        }
        textView4.setText(start > 0 ? String.valueOf(rolls) : "–");
        TextView textView5 = this.statRate;
        if (textView5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("statRate");
            textView5 = null;
        }
        if (elapsed >= 600000) {
            String format = String.format("%.1f", Arrays.copyOf(new Object[]{Double.valueOf((rolls * 3600000.0d) / elapsed)}, 1));
            Intrinsics.checkNotNullExpressionValue(format, "format(...)");
            str = format;
        }
        textView5.setText(str);
        TextView textView6 = this.totalsLine;
        if (textView6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("totalsLine");
        } else {
            textView = textView6;
        }
        textView.setText(getString(R.string.totals_line, new Object[]{Integer.valueOf(BotState.INSTANCE.getGiveawaysEntered()), Integer.valueOf(StreamStats.INSTANCE.totalRollsAttended())}));
    }

    private final String duration(long ms) {
        StringBuilder append;
        long minutes = ms / 60000;
        if (minutes >= 60) {
            long j = 60;
            append = new StringBuilder().append(minutes / j).append("h ").append(minutes % j);
        } else {
            append = new StringBuilder().append(minutes);
        }
        return append.append("m").toString();
    }

    private final void refreshSetup() {
        int count$iv;
        int count$iv2;
        boolean accessibility = isAccessibilityServiceEnabled();
        boolean overlay = Settings.canDrawOverlays(this);
        boolean notifications = NotificationManagerCompat.from(this).areNotificationsEnabled();
        boolean battery = batteryUnrestricted();
        boolean taps = Calibration.INSTANCE.isCalibrated();
        View view = this.rowAccessibility;
        TextView textView = null;
        if (view == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rowAccessibility");
            view = null;
        }
        view.setVisibility(accessibility ? 8 : 0);
        View view2 = this.rowOverlay;
        if (view2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rowOverlay");
            view2 = null;
        }
        view2.setVisibility(overlay ? 8 : 0);
        View view3 = this.rowNotif;
        if (view3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rowNotif");
            view3 = null;
        }
        view3.setVisibility(notifications ? 8 : 0);
        View view4 = this.rowBattery;
        if (view4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rowBattery");
            view4 = null;
        }
        view4.setVisibility(battery ? 8 : 0);
        View view5 = this.rowCalibrate;
        if (view5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rowCalibrate");
            view5 = null;
        }
        view5.setVisibility(taps ? 8 : 0);
        Iterable $this$count$iv = CollectionsKt.listOf(new Boolean[]{Boolean.valueOf(accessibility), Boolean.valueOf(overlay)});
        if (($this$count$iv instanceof Collection) && ((Collection) $this$count$iv).isEmpty()) {
            count$iv = 0;
        } else {
            count$iv = 0;
            for (Object element$iv : $this$count$iv) {
                boolean it = ((Boolean) element$iv).booleanValue();
                if ((!it) && (count$iv = count$iv + 1) < 0) {
                    CollectionsKt.throwCountOverflow();
                }
            }
        }
        int required = count$iv;
        Iterable $this$count$iv2 = CollectionsKt.listOf(new Boolean[]{Boolean.valueOf(notifications), Boolean.valueOf(battery), Boolean.valueOf(taps)});
        if (($this$count$iv2 instanceof Collection) && ((Collection) $this$count$iv2).isEmpty()) {
            count$iv2 = 0;
        } else {
            count$iv2 = 0;
            for (Object element$iv2 : $this$count$iv2) {
                boolean it2 = ((Boolean) element$iv2).booleanValue();
                if ((!it2) && (count$iv2 = count$iv2 + 1) < 0) {
                    CollectionsKt.throwCountOverflow();
                }
            }
        }
        int recommended = count$iv2;
        View view6 = this.setupCard;
        if (view6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("setupCard");
            view6 = null;
        }
        view6.setVisibility(required + recommended > 0 ? 0 : 8);
        if (required > 0) {
            TextView textView2 = this.setupTitle;
            if (textView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("setupTitle");
                textView2 = null;
            }
            textView2.setText(R.string.setup_title);
            TextView textView3 = this.setupSummary;
            if (textView3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("setupSummary");
            } else {
                textView = textView3;
            }
            textView.setText(getResources().getQuantityString(R.plurals.setup_required, required, Integer.valueOf(required)));
            return;
        }
        TextView textView4 = this.setupTitle;
        if (textView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("setupTitle");
            textView4 = null;
        }
        textView4.setText(R.string.setup_title_recommended);
        TextView textView5 = this.setupSummary;
        if (textView5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("setupSummary");
        } else {
            textView = textView5;
        }
        textView.setText(R.string.setup_recommended);
    }

    private final boolean batteryUnrestricted() {
        Object systemService = getSystemService("power");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.os.PowerManager");
        return ((PowerManager) systemService).isIgnoringBatteryOptimizations(getPackageName());
    }

    private final void fixBattery() {
        try {
            startActivity(new Intent("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS", Uri.parse("package:" + getPackageName())));
        } catch (Exception e) {
            startActivity(new Intent("android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"));
        }
    }

    private final void fixNotifications() {
        boolean granted = Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(this, "android.permission.POST_NOTIFICATIONS") == 0;
        if (!granted && Build.VERSION.SDK_INT >= 33 && shouldShowRequestPermissionRationale("android.permission.POST_NOTIFICATIONS")) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1001);
        } else {
            startActivity(new Intent("android.settings.APP_NOTIFICATION_SETTINGS").putExtra("android.provider.extra.APP_PACKAGE", getPackageName()));
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        Intrinsics.checkNotNullParameter(permissions, "permissions");
        Intrinsics.checkNotNullParameter(grantResults, "grantResults");
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        refreshSetup();
    }

    private final void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT < 33) {
            return;
        }
        boolean granted = ContextCompat.checkSelfPermission(this, "android.permission.POST_NOTIFICATIONS") == 0;
        if (!granted) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1001);
        }
    }

    private final boolean isAccessibilityServiceEnabled() {
        Object systemService = getSystemService("accessibility");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.accessibility.AccessibilityManager");
        AccessibilityManager manager = (AccessibilityManager) systemService;
        Iterable enabledAccessibilityServiceList = manager.getEnabledAccessibilityServiceList(-1);
        Intrinsics.checkNotNullExpressionValue(enabledAccessibilityServiceList, "getEnabledAccessibilityServiceList(...)");
        Iterable $this$any$iv = enabledAccessibilityServiceList;
        if (($this$any$iv instanceof Collection) && ((Collection) $this$any$iv).isEmpty()) {
            return false;
        }
        for (Object element$iv : $this$any$iv) {
            AccessibilityServiceInfo it = (AccessibilityServiceInfo) element$iv;
            String id = it.getId();
            Intrinsics.checkNotNullExpressionValue(id, "getId(...)");
            String packageName = getPackageName();
            Intrinsics.checkNotNullExpressionValue(packageName, "getPackageName(...)");
            if (StringsKt.contains((CharSequence) id, (CharSequence) packageName, false)) {
                return true;
            }
        }
        return false;
    }

    private final void openOverlaySettings() {
        startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + getPackageName())));
    }

    private final void openCalibration() {
        startActivity(new Intent(this, (Class<?>) CalibrationActivity.class));
    }

    private final void toggleService() {
        boolean starting = !BotState.INSTANCE.isActive();
        if (starting && !Streams.INSTANCE.getFromFollowed() && Streams.INSTANCE.getEntries().size() < 2) {
            Toast.makeText(this, R.string.status_detail_single, 1).show();
        }
        BotLog.INSTANCE.append(this, starting ? "Started by you (app screen)" : "Stopped by you (app screen)", BotLog.Kind.USER);
        if (starting) {
            BotState.INSTANCE.setActive(true, true);
            Intent intent = new Intent(this, (Class<?>) OverlayService.class);
            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(intent);
            } else {
                startService(intent);
            }
            openWhatnot();
        } else {
            BotState.INSTANCE.setActive(false, true);
            stopService(new Intent(this, (Class<?>) OverlayService.class));
        }
        refreshStatus();
    }

    private final void resume() {
        BotLog.INSTANCE.append(this, "Resumed by you (app screen)", BotLog.Kind.USER);
        BotState.setActive$default(BotState.INSTANCE, true, false, 2, null);
        GiveawayAccessibilityService companion = GiveawayAccessibilityService.INSTANCE.getInstance();
        if (companion != null) {
            companion.startScanning();
        }
        openWhatnot();
        refreshStatus();
    }

    private final void endPausedRun() {
        BotLog.INSTANCE.append(this, "Stopped by you (app screen, while paused)", BotLog.Kind.USER);
        BotState.INSTANCE.endSession();
        stopService(new Intent(this, (Class<?>) OverlayService.class));
        View view = this.root;
        if (view == null) {
            Intrinsics.throwUninitializedPropertyAccessException("root");
            view = null;
        }
        view.postDelayed(new Runnable() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda10
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.endPausedRun$lambda$28(MainActivity.this);
            }
        }, 300L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void endPausedRun$lambda$28(MainActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.refreshStatus();
    }

    /* JADX WARN: Removed duplicated region for block: B:15:0x0088 A[EDGE_INSN: B:15:0x0088->B:16:0x0088 BREAK  A[LOOP:1: B:7:0x0059->B:25:?], SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:25:? A[LOOP:1: B:7:0x0059->B:25:?, LOOP_END, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final void openWhatnot() {
        Intent main = new Intent("android.intent.action.MAIN").addCategory("android.intent.category.LAUNCHER");
        String found = null;
        for (ResolveInfo info : getPackageManager().queryIntentActivities(main, 0)) {
            String pkg = info.activityInfo.packageName;
            if (!Intrinsics.areEqual(pkg, getPackageName()) && pkg != null && StringsKt.contains(pkg, "whatnot", true)) {
                found = pkg;
                break;
            }
        }
        if (found != null) {
            Intent launch = getPackageManager().getLaunchIntentForPackage(found);
            if (launch != null) startActivity(launch);
        }
    }

    private final void addStream() {
        String str;
        String obj;
        EditText editText = this.addStreamInput;
        EditText editText2 = null;
        TextInputLayout textInputLayout = null;
        TextInputLayout textInputLayout2 = null;
        TextInputLayout textInputLayout3 = null;
        if (editText == null) {
            Intrinsics.throwUninitializedPropertyAccessException("addStreamInput");
            editText = null;
        }
        Editable text = editText.getText();
        if (text == null || (obj = text.toString()) == null || (str = StringsKt.trim((CharSequence) obj).toString()) == null) {
            str = "";
        }
        if (str.length() == 0) {
        }
        switch (WhenMappings.$EnumSwitchMapping$2[Streams.INSTANCE.add(str).ordinal()]) {
            case 1:
                TextInputLayout textInputLayout4 = this.addStreamLayout;
                if (textInputLayout4 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("addStreamLayout");
                    textInputLayout4 = null;
                }
                textInputLayout4.setError(null);
                EditText editText3 = this.addStreamInput;
                if (editText3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("addStreamInput");
                } else {
                    editText2 = editText3;
                }
                editText2.setText("");
                refreshStreams();
                break;
            case 2:
                TextInputLayout textInputLayout5 = this.addStreamLayout;
                if (textInputLayout5 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("addStreamLayout");
                } else {
                    textInputLayout3 = textInputLayout5;
                }
                textInputLayout3.setError(getString(R.string.rotation_add_duplicate));
                break;
            case 3:
                TextInputLayout textInputLayout6 = this.addStreamLayout;
                if (textInputLayout6 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("addStreamLayout");
                } else {
                    textInputLayout2 = textInputLayout6;
                }
                textInputLayout2.setError(getString(R.string.rotation_add_full, new Object[]{30}));
                break;
            case 4:
                TextInputLayout textInputLayout7 = this.addStreamLayout;
                if (textInputLayout7 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("addStreamLayout");
                } else {
                    textInputLayout = textInputLayout7;
                }
                textInputLayout.setError(getString(R.string.rotation_add_invalid));
                break;
        }
    }

    private final void showEditor(boolean show) {
        View view = this.streamEditor;
        EditText editText = null;
        if (view == null) {
            Intrinsics.throwUninitializedPropertyAccessException("streamEditor");
            view = null;
        }
        view.setVisibility(show ? 0 : 8);
        Button button = this.btnEditStreams;
        if (button == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnEditStreams");
            button = null;
        }
        button.setText(show ? R.string.rotation_edit_close : R.string.rotation_edit);
        if (show) {
            EditText editText2 = this.streamLinks;
            if (editText2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("streamLinks");
            } else {
                editText = editText2;
            }
            editText.setText(Streams.INSTANCE.getRawText());
        }
    }

    private final void saveStreams() {
        Streams streams = Streams.INSTANCE;
        EditText editText = this.streamLinks;
        if (editText == null) {
            Intrinsics.throwUninitializedPropertyAccessException("streamLinks");
            editText = null;
        }
        int count = streams.save(editText.getText().toString());
        Toast.makeText(this, getString(R.string.rotation_saved, new Object[]{Integer.valueOf(count)}), 0).show();
        showEditor(false);
        hideKeyboard();
        refreshStreams();
    }

    private final void hideKeyboard() {
        Object systemService = getSystemService("input_method");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.inputmethod.InputMethodManager");
        InputMethodManager inputMethodManager = (InputMethodManager) systemService;
        View view = this.root;
        if (view == null) {
            Intrinsics.throwUninitializedPropertyAccessException("root");
            view = null;
        }
        inputMethodManager.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:50:0x01ba  */
    /* JADX WARN: Removed duplicated region for block: B:53:0x01e7  */
    /* JADX WARN: Removed duplicated region for block: B:56:0x01f8  */
    /* JADX WARN: Removed duplicated region for block: B:59:0x0222  */
    /* JADX WARN: Removed duplicated region for block: B:62:0x0226 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:63:0x01fb  */
    /* JADX WARN: Removed duplicated region for block: B:64:0x01ea  */
    /* JADX WARN: Removed duplicated region for block: B:65:0x01bd  */
    /* JADX WARN: Type inference failed for: r8v2 */
    /* JADX WARN: Type inference failed for: r8v3, types: [boolean] */
    /* JADX WARN: Type inference failed for: r8v8 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final void refreshStreams() {
        List<Streams.Entry> all = Streams.INSTANCE.getAllEntries();
        List<Streams.Entry> on = Streams.INSTANCE.getListEntries();
        streamCount.setText(all.isEmpty() ? "" : getString(R.string.rotation_count, on.size(), all.size()));
        rotationSummary.setText(streamTip(on));
        CharSequence tip = rotationSummary.getText();
        rotationSummary.setVisibility(tip == null || tip.length() == 0 ? View.GONE : View.VISIBLE);
        streamList.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Streams.Entry e : all) {
            View row = inflater.inflate(R.layout.item_stream, streamList, false);
            boolean enabled = Streams.INSTANCE.isEnabled(e.getLink());
            String username = Streams.INSTANCE.profileName(e.getLink());
            String shown = e.getName();
            if (shown == null) shown = Streams.INSTANCE.sellerFor(e.getLink());
            if (shown == null) shown = getString(R.string.rotation_unnamed);
            ((TextView) row.findViewById(R.id.streamName)).setText(shown);
            String waiting = HostBook.INSTANCE.getAuto() && enabled && !HostBook.INSTANCE.benched(e.getLink())
                && !HostBook.INSTANCE.active().isEmpty() && !HostBook.INSTANCE.active().contains(e.getLink())
                ? " · " + getString(R.string.hosts_waiting) : "";
            ((TextView) row.findViewById(R.id.streamInfo)).setText(CollectionsKt.joinToString(
                CollectionsKt.listOfNotNull(new String[]{
                    getString(username != null ? R.string.rotation_profile : R.string.rotation_link),
                    HostBook.INSTANCE.listLine(e.getLink()) + waiting,
                    statsLine(e.getLink())
                }), " · ", "", "", -1, "...", null));
            row.setAlpha(enabled ? 1.0f : 0.5f);
            MaterialSwitch toggle = (MaterialSwitch) row.findViewById(R.id.streamOn);
            toggle.setChecked(enabled);
            toggle.setOnCheckedChangeListener((button, checked) -> refreshStreams$lambda$34$lambda$33(e, this, button, checked));
            ImageButton star = (ImageButton) row.findViewById(R.id.streamStar);
            star.setImageResource(e.getStarred() ? R.drawable.ic_star : R.drawable.ic_star_outline);
            star.setImageTintList(ContextCompat.getColorStateList(this, e.getStarred() ? R.color.hud_star : R.color.text_muted));
            star.setOnClickListener(v -> refreshStreams$lambda$36$lambda$35(e, this, v));
            ((ImageButton) row.findViewById(R.id.streamRemove)).setOnClickListener(v -> refreshStreams$lambda$38(row, e, this, v));
            streamList.addView(row);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void refreshStreams$lambda$34$lambda$33(Streams.Entry e, final MainActivity this$0, CompoundButton compoundButton, boolean checked) {
        Intrinsics.checkNotNullParameter(e, "$e");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Streams.INSTANCE.setEnabled(e.getLink(), checked);
        LinearLayout linearLayout = this$0.streamList;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("streamList");
            linearLayout = null;
        }
        linearLayout.post(new Runnable() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda9
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.refreshStreams$lambda$34$lambda$33$lambda$32(this$0);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void refreshStreams$lambda$34$lambda$33$lambda$32(MainActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.refreshStreams();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void refreshStreams$lambda$36$lambda$35(Streams.Entry e, MainActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(e, "$e");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Streams.INSTANCE.setStarred(e.getLink(), !e.getStarred());
        this$0.refreshStreams();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void refreshStreams$lambda$38(View $row, Streams.Entry e, final MainActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(e, "$e");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        final String before = Streams.INSTANCE.getRawText();
        CharSequence name = ((TextView) $row.findViewById(R.id.streamName)).getText();
        Streams.INSTANCE.remove(e.getLink());
        this$0.refreshStreams();
        View view = this$0.root;
        if (view == null) {
            Intrinsics.throwUninitializedPropertyAccessException("root");
            view = null;
        }
        Snackbar.make(view, this$0.getString(R.string.rotation_removed, new Object[]{name}), 0).setAction(R.string.undo, new View.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MainActivity.refreshStreams$lambda$38$lambda$37(before, this$0, view2);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void refreshStreams$lambda$38$lambda$37(String before, MainActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(before, "$before");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Streams.INSTANCE.restore(before);
        this$0.refreshStreams();
    }

    private final String streamTip(List<Streams.Entry> on) {
        Object $this$any$iv;
        if (Streams.INSTANCE.getAllEntries().isEmpty()) {
            String string = getString(R.string.rotation_empty);
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            return string;
        }
        if (on.size() < 2) {
            String string2 = getString(R.string.rotation_off);
            Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
            return string2;
        }
        List<Streams.Entry> $this$any$iv2 = on;
        boolean z = true;
        if (!($this$any$iv2 instanceof Collection) || !$this$any$iv2.isEmpty()) {
            Iterator it = $this$any$iv2.iterator();
            while (true) {
                if (it.hasNext()) {
                    Object element$iv = it.next();
                    Streams.Entry it2 = (Streams.Entry) element$iv;
                    Object it3 = Streams.INSTANCE.profileName(it2.getLink()) == null ? (Object) 1 : null;
                    if (it3 != null) {
                        $this$any$iv = 1;
                        break;
                    }
                } else {
                    $this$any$iv = null;
                    break;
                }
            }
        } else {
            $this$any$iv = null;
        }
        if ($this$any$iv != null) {
            String string3 = getString(R.string.rotation_tip_links);
            Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
            return string3;
        }
        List<Streams.Entry> $this$all$iv = on;
        if (!($this$all$iv instanceof Collection) || !$this$all$iv.isEmpty()) {
            Iterator it4 = $this$all$iv.iterator();
            while (true) {
                if (!it4.hasNext()) {
                    break;
                }
                Object element$iv2 = it4.next();
                Streams.Entry it5 = (Streams.Entry) element$iv2;
                Object it6 = Streams.INSTANCE.profileName(it5.getLink()) != null ? (Object) 1 : null;
                if (it6 == null) {
                    z = false;
                    break;
                }
            }
        }
        if (z) {
            if (on.size() < 12) {
                String string4 = getString(R.string.rotation_tip_few_usernames);
                Intrinsics.checkNotNullExpressionValue(string4, "getString(...)");
                return string4;
            }
            if (on.size() <= 25) {
                return "";
            }
            String string5 = getString(R.string.rotation_tip_many_usernames);
            Intrinsics.checkNotNullExpressionValue(string5, "getString(...)");
            return string5;
        }
        if (on.size() < 7) {
            String string6 = getString(R.string.rotation_tip_few);
            Intrinsics.checkNotNullExpressionValue(string6, "getString(...)");
            return string6;
        }
        if (on.size() <= 8) {
            return "";
        }
        String string7 = getString(R.string.rotation_tip_many);
        Intrinsics.checkNotNullExpressionValue(string7, "getString(...)");
        return string7;
    }

    private final String statsLine(String link) {
        StreamStats.Stats s = StreamStats.INSTANCE.get(link);
        List parts = new ArrayList();
        if (s.getRollsAttended() > 0) {
            String string = getString(R.string.stats_rolls, new Object[]{Integer.valueOf(s.getRollsAttended())});
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            parts.add(string);
        }
        Integer averageEntrants = s.getAverageEntrants();
        if (averageEntrants != null) {
            int it = averageEntrants.intValue();
            String string2 = getString(R.string.stats_entrants, new Object[]{Integer.valueOf(it)});
            Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
            parts.add(string2);
        }
        Long typicalRepostMs = s.getTypicalRepostMs();
        if (typicalRepostMs != null) {
            long it2 = typicalRepostMs.longValue();
            String string3 = getString(R.string.stats_repost, new Object[]{Long.valueOf(it2 / 1000)});
            Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
            parts.add(string3);
        }
        if (s.getTypicalRepostMs() == null && s.getNoReposts() > 0) {
            String string4 = getString(R.string.stats_no_repost, new Object[]{Integer.valueOf(s.getNoReposts())});
            Intrinsics.checkNotNullExpressionValue(string4, "getString(...)");
            parts.add(string4);
        }
        List list = parts.isEmpty() ^ true ? parts : null;
        if (list != null) {
            return CollectionsKt.joinToString(list, " · ", "", "", -1, "...", null);
        }
        return null;
    }

    private final void confirmReset() {
        String[] items = {getString(R.string.reset_item_learned), getString(R.string.reset_item_counts), getString(R.string.reset_item_log), getString(R.string.reset_item_streams), getString(R.string.reset_item_taps)};
        final boolean[] picked = {true, true, true, false, false};
        new MaterialAlertDialogBuilder(this).setTitle(R.string.reset_dialog_title).setMultiChoiceItems((CharSequence[]) items, picked, new DialogInterface.OnMultiChoiceClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda12
            @Override // android.content.DialogInterface.OnMultiChoiceClickListener
            public final void onClick(DialogInterface dialogInterface, int i, boolean z) {
                MainActivity.confirmReset$lambda$44(picked, dialogInterface, i, z);
            }
        }).setPositiveButton(R.string.reset_confirm, new DialogInterface.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda13
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.confirmReset$lambda$45(MainActivity.this, picked, dialogInterface, i);
            }
        }).setNegativeButton(android.R.string.cancel, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void confirmReset$lambda$44(boolean[] picked, DialogInterface dialogInterface, int which, boolean checked) {
        Intrinsics.checkNotNullParameter(picked, "$picked");
        picked[which] = checked;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void confirmReset$lambda$45(MainActivity this$0, boolean[] picked, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(picked, "$picked");
        this$0.reset(picked[0], picked[1], picked[2], picked[3], picked[4]);
    }

    private final void reset(boolean learned, boolean counts, boolean log, boolean streams, boolean taps) {
        GiveawayAccessibilityService companion;
        if (!learned && !counts && !log && !streams && !taps) {
            Toast.makeText(this, R.string.reset_nothing, 0).show();
            return;
        }
        if (log) {
            BotLog.INSTANCE.clear(this);
        }
        if (streams) {
            Streams.INSTANCE.clear();
        }
        if (taps) {
            Calibration.INSTANCE.reset();
        }
        if (learned) {
            StreamStats.INSTANCE.clear();
            HostBook.INSTANCE.clear();
        }
        if (counts) {
            BotState.INSTANCE.resetCounts();
        }
        if ((learned || streams) && (companion = GiveawayAccessibilityService.INSTANCE.getInstance()) != null) {
            companion.resetRotation();
        }
        String[] strArr = new String[5];
        View view = null;
        strArr[0] = learned ? "stream timers and stats" : null;
        strArr[1] = counts ? "counts" : null;
        strArr[2] = log ? "log" : null;
        strArr[3] = streams ? "stream list" : null;
        strArr[4] = taps ? "tap positions" : null;
        String what = CollectionsKt.joinToString(CollectionsKt.listOfNotNull((Object[]) strArr), ", ", "", "", -1, "...", null);
        BotLog.INSTANCE.append(this, "Reset by you (app screen): " + what, BotLog.Kind.USER);
        refreshSetup();
        refreshStreams();
        refreshRecentLog();
        refreshStatus();
        String after = getString(BotState.INSTANCE.isActive() ? R.string.reset_done_running : R.string.reset_done_stopped);
        Intrinsics.checkNotNullExpressionValue(after, "getString(...)");
        View view2 = this.root;
        if (view2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("root");
        } else {
            view = view2;
        }
        Snackbar.make(view, getString(R.string.reset_done, new Object[]{after}), 0).show();
    }

    private final void showHelp() {
        new MaterialAlertDialogBuilder(this).setTitle(R.string.instructions_title).setMessage(R.string.instructions).setPositiveButton(android.R.string.ok, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void refreshRecentLog() {
        TextView textView;
        Iterable $this$filter$iv = StringsKt.lines(BotLog.INSTANCE.tail(this));
        Collection destination$iv$iv = new ArrayList();
        Iterator it = $this$filter$iv.iterator();
        while (true) {
            textView = null;
            if (!it.hasNext()) {
                break;
            }
            Object element$iv$iv = it.next();
            String it2 = (String) element$iv$iv;
            if ((!(StringsKt.isBlank(it2) ^ true) || StringsKt.startsWith(it2, " ", false) || StringsKt.startsWith(it2, "=====", false) || StringsKt.startsWith(it2, "---", false)) ? false : true) {
                destination$iv$iv.add(element$iv$iv);
            }
        }
        Iterable $this$map$iv = CollectionsKt.takeLast((List) destination$iv$iv, 5);
        Collection destination$iv$iv2 = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
        for (Object item$iv$iv : $this$map$iv) {
            String it3 = (String) item$iv$iv;
            if (it3.length() > RECENT_LINE_MAX) {
                it3 = StringsKt.take(it3, AppCompatDelegate.FEATURE_SUPPORT_ACTION_BAR_OVERLAY) + "…";
            }
            destination$iv$iv2.add(it3);
        }
        List lines = (List) destination$iv$iv2;
        TextView textView2 = this.recentLog;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("recentLog");
        } else {
            textView = textView2;
        }
        textView.setText(lines.isEmpty() ? getString(R.string.log_recent_empty) : CollectionsKt.joinToString(lines, "\n", "", "", -1, "...", null));
    }

    private final void showReport() {
        GiveawayAccessibilityService companion = GiveawayAccessibilityService.INSTANCE.getInstance();
        String report = companion != null ? companion.runReport() : null;
        new MaterialAlertDialogBuilder(this).setTitle(R.string.report_title).setMessage((CharSequence) (report == null ? getString(R.string.report_none) : report + getString(R.string.report_footer))).setNegativeButton(R.string.close, (DialogInterface.OnClickListener) null).show();
    }

    private final void showLog() {
        String log = BotLog.INSTANCE.tail(this);
        if (log.length() == 0) {
            Toast.makeText(this, R.string.log_empty, 0).show();
        } else {
            new MaterialAlertDialogBuilder(this).setTitle(R.string.log_title).setMessage((CharSequence) log).setPositiveButton(R.string.log_share, new DialogInterface.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda14
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    MainActivity.showLog$lambda$53(MainActivity.this, dialogInterface, i);
                }
            }).setNeutralButton(R.string.log_save, new DialogInterface.OnClickListener() { // from class: com.whatnotbot.giveaway.MainActivity$$ExternalSyntheticLambda15
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    MainActivity.showLog$lambda$54(MainActivity.this, dialogInterface, i);
                }
            }).setNegativeButton(R.string.close, (DialogInterface.OnClickListener) null).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showLog$lambda$53(MainActivity this$0, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.shareLog();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showLog$lambda$54(MainActivity this$0, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.saveLog();
    }

    private final void saveLog() {
        String name = BotLog.INSTANCE.saveToDownloads(this);
        if (name != null) {
            Toast.makeText(this, getString(R.string.log_saved, new Object[]{name}), 1).show();
        } else {
            Toast.makeText(this, R.string.log_save_failed, 1).show();
            shareLog();
        }
    }

    private final void shareLog() {
        File file = BotLog.INSTANCE.file(this);
        if (file == null || !file.exists() || file.length() == 0) {
            Toast.makeText(this, R.string.log_empty, 0).show();
            return;
        }
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
        Intent intent = new Intent("android.intent.action.SEND");
        intent.setType("text/plain");
        intent.putExtra("android.intent.extra.STREAM", uri);
        intent.putExtra("android.intent.extra.SUBJECT", getString(R.string.log_title));
        intent.addFlags(1);
        startActivity(Intent.createChooser(intent, getString(R.string.log_share)));
    }
}
