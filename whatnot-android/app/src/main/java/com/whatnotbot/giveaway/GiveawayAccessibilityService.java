package com.whatnotbot.giveaway;

import android.accessibilityservice.GestureDescription.Builder;
import android.accessibilityservice.GestureDescription.StrokeDescription;
import android.content.Context;
import android.content.SharedPreferences.Editor;
import android.content.pm.PackageManager;
import android.os.Build.VERSION;
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction;
import android.view.accessibility.AccessibilityNodeInfo.RangeInfo;
import java.util.Set;
import kotlin.Metadata;
import kotlin.jvm.internal.Ref.BooleanRef;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import com.whatnotbot.giveaway.BotLog;
import com.whatnotbot.giveaway.BotState;
import com.whatnotbot.giveaway.Calibration;
import com.whatnotbot.giveaway.FollowedHosts;
import com.whatnotbot.giveaway.FollowedRoute;
import com.whatnotbot.giveaway.FollowedStart;
import com.whatnotbot.giveaway.GiveawayAccessibilityService;
import com.whatnotbot.giveaway.Rotation;
import com.whatnotbot.giveaway.Streams;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;

public final class GiveawayAccessibilityService extends AccessibilityService {
    private static final long ABORT_COOLDOWN_MS = 10000;
    private static final long AFTER_BACK_MS = 1000;
    private static final long AWAY_GRACE_MS = 3000;
    private static final long AWAY_POLL_MS = 1000;
    private static final long BACK_LEFT_RETRY_MS = 6000;
    private static final long BACK_LEFT_WITHIN_MS = 3000;
    private static final float BOTTOM_BAR_TOP_FRACTION = 0.88f;
    private static final long BRING_BACK_RETRY_MS = 15000;
    public static final String BUILD_MARKER = "app-70";
    private static final long CARD_OPEN_TIMEOUT_MS = 5000;
    private static final float CARD_PANEL_FRACTION = 0.7f;
    private static final long CARD_POLL_INTERVAL_MS = 150;
    private static final int CARD_PROBES = 4;
    private static final int CARD_READ_ATTEMPTS = 20;
    private static final long CARD_REREAD_MS = 250;
    private static final int CLICKABLE_ANCESTOR_LIMIT = 4;
    private static final String CLOSE_DESC = "Close";
    private static final int ENDED_BANNER_MAX_TOP = 600;
    private static final String ENDED_POPUP_TEXT = "This show has ended";
    private static final int ENTER_LABEL_MAX_LENGTH = 32;
    private static final long ENTRY_POLL_MS = 250;
    private static final long ENTRY_TAKE_MS = 2500;
    private static final long FOLLOWED_FEED_SETTLE_MS = 2500;
    private static final long FOLLOWED_FEED_WAIT_MS = 12000;
    private static final long FOLLOWED_LOOK_MAX_MS = 180000;
    private static final long FOLLOWED_LOOK_ROOM_MS = 75000;
    private static final long FOLLOWED_PAGE_WAIT_MS = 8000;
    private static final long FOLLOWED_RECHECK_MS = 900000;
    private static final long FOLLOWED_RETRY_MS = 120000;
    private static final long FOLLOWED_SETTLE_MS = 1500;
    private static final int FOLLOWED_STALE_MAX = 4;
    private static final int FOLLOWED_SWIPES_MAX = 16;
    private static final int HEADER_MAX_BOTTOM = 170;
    private static final String HOME_LINK = "https://www.whatnot.com/";
    private static final String KEY_BADGE_LOOK_IN = "badge_look_in_v2";
    private static final String KEY_BADGE_LOOK_OUT = "badge_look_out_v2";
    private static final float MAX_BUTTON_HEIGHT_RATIO = 4.0f;
    private static final int MAX_ENTRY_TAPS = 2;
    private static final int MAX_OPEN_ATTEMPTS = 2;
    private static final float PAGE_SWIPE_FROM = 0.82f;
    private static final long PAGE_SWIPE_MS = 600;
    private static final float PAGE_SWIPE_TO = 0.26f;
    private static final long REPORT_EVERY_MS = 1800000;
    private static final long RESCAN_INTERVAL_MS = 180000;
    private static final long ROUTE_AWAY_MS = 1500;
    private static final long ROUTE_POLL_MS = 350;
    private static final long SCAN_INTERVAL_MS = 1000;
    private static final int SCROLLER_ANCESTOR_LIMIT = 14;
    private static final long SETTLE_AFTER_CARD_MS = 300;
    private static final long SETTLE_BEFORE_OPEN_MS = 150;
    private static final long SWIPE_MS = 300;
    private static final int TAB_PRESSES_MAX = 3;
    private static final String TAG = "GiveawayBot";
    private static final long TAP_DURATION_MS = 120;
    private static final int TITLE_MAX_BOTTOM = 310;
    private static final int TITLE_MIN_LENGTH = 8;
    private static final int TITLE_MIN_TOP = 150;
    private static final float TOP_PANEL_FRACTION = 0.5f;
    private static final long WATCH_POLL_MS = 1000;
    private static final String WHATNOT_PACKAGE = "com.whatnot.whatnot";
    private static final int WINNER_TEXT_MAX_LENGTH = 80;
    private static GiveawayAccessibilityService instance;
    private boolean awayByBack;
    private long awaySince;
    private long backLeftAt;
    private String badgeLookIn;
    private String badgeLookOut;
    private long botBackAt;
    private long bringBackAt;
    private int cardProbes;
    private int cardReads;
    private long cardWaitStarted;
    private long cooldownUntil;
    private boolean enteredThisRun;
    private boolean entryFailed;
    private int entryTaps;
    private boolean entryUnverified;
    private String firstTitle;
    private long firstTitleAt;
    private boolean followedDumped;
    private long followedLookedAt;
    private long hostsReviewedAt;
    private boolean isScanning;
    private AfterTap lastAfterTap;
    private long lastTapAt;
    private Look look;
    private String lookBeforeOpen;
    private boolean lookPageWhole;
    private int lookStale;
    private long lookStartedAt;
    private long lookStepAt;
    private int lookSwipeWay;
    private int lookSwipes;
    private int lookTabPresses;
    private int openAttempts;
    private boolean profileDumped;
    private boolean profilePressIgnored;
    private boolean profileStuckDumped;
    private long reportLoggedAt;
    private boolean whatnotAway;
    private String whatnotPackageSeen;

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final List<String> SWIPE_WAYS = CollectionsKt.listOf(new String[]{"the feed's scroll", "a swipe up the right side", "a swipe up the middle"});
    private static final List<String> TITLE_EXCLUSIONS = CollectionsKt.listOf(new String[]{"Enter Giveaway", "Follow Host", "Follow and Enter", "Terms & Conditions", "Make a purchase", "Entries", "Giveaway"});
    static final List<String> ENTER_LABELS = CollectionsKt.listOf(new String[]{"Enter Giveaway", "Follow Host & Enter Giveaway", "Follow Host and Enter Giveaway", "Follow and Enter", "Enter"});
    private static final Regex ENTER_WORD = new Regex("\\benter\\b", RegexOption.IGNORE_CASE);
    private static final Regex NOT_AN_ENTRY = new Regex("purchase|buy|shop|spend|pay|order", RegexOption.IGNORE_CASE);
    static final List<String> ENTERED_LABELS = CollectionsKt.listOf(new String[]{"You're in the Giveaway", "You’re in the Giveaway"});
    private static final List<String> UNSAFE_DISMISS_LABELS = CollectionsKt.listOf(new String[]{"Boost", "Shop", "Wallet", "Clip", "Share", "Terms & Conditions", "Terms and Conditions"});
    static final Regex WINNER_WORD = new Regex("\\bwon\\b|\\bwinner\\b", RegexOption.IGNORE_CASE);
    private static final Regex BADGE_WITH_COUNT = new Regex("giveaway\\s+\\d+\\s*(entries|spots)?");
    private static final Regex DIGITS = new Regex("\\d+");
    private static final Regex ENTRIES_WORD = new Regex("(?i)entries|entry");
    private static final Regex ENTRY_COUNT = new Regex("^(\\d+)(\\s*(entries|spots))?$", RegexOption.IGNORE_CASE);
    private static final Regex SHOW_ENDED = new Regex("(show|stream|live)\\s+(has\\s+)?ended", RegexOption.IGNORE_CASE);
    private static final List<String> INFO_PAGE_MARKERS = CollectionsKt.listOf(new String[]{"Seller Info", "Terms & Conditions", "Avg Ship Time"});
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final LinkedHashSet<String> lookFound = new LinkedHashSet<>();
    /** Live followed hosts passed over on this reading of the page: set aside by the bot. */
    private final LinkedHashSet<String> lookAside = new LinkedHashSet<>();
    private final List<String> lookGrid = new ArrayList();
    private FollowedStart lookStart = new FollowedStart();
    private EntryState lastEntryState = EntryState.UNKNOWN;
    private String cooldownReason = "";
    private final RotationEnv env = new RotationEnv() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$env$1
        @Override // com.whatnotbot.giveaway.RotationEnv
        public void log(String message) {
            Intrinsics.checkNotNullParameter(message, "message");
            GiveawayAccessibilityService.this.logLine(message);
        }

        @Override // com.whatnotbot.giveaway.RotationEnv
        public boolean openLink(String link) {
            FollowedRoute followedRoute;
            boolean openUrl;
            boolean z;
            FollowedRoute followedRoute2;
            AccessibilityNodeInfo it;
            Intrinsics.checkNotNullParameter(link, "link");
            String host = Streams.INSTANCE.profileName(link);
            if (Streams.INSTANCE.getFromFollowed() && host != null) {
                Iterable $this$any$iv = Streams.INSTANCE.getFollowed();
                if (!($this$any$iv instanceof Collection) || !((Collection) $this$any$iv).isEmpty()) {
                    Iterator it2 = $this$any$iv.iterator();
                    while (true) {
                        if (it2.hasNext()) {
                            Object element$iv = it2.next();
                            z = true;
                            if (StringsKt.equals((String) element$iv, host, true)) {
                                break;
                            }
                        } else {
                            z = false;
                            break;
                        }
                    }
                } else {
                    z = false;
                }
                if (z) {
                    followedRoute2 = GiveawayAccessibilityService.this.route;
                    it = GiveawayAccessibilityService.this.whatnotRoot();
                    return followedRoute2.start(host, it != null ? new GiveawayAccessibilityService.NodePage(GiveawayAccessibilityService.this, it) : null, SystemClock.elapsedRealtime());
                }
            }
            followedRoute = GiveawayAccessibilityService.this.route;
            followedRoute.stop(false);
            openUrl = GiveawayAccessibilityService.this.openUrl(link);
            return openUrl;
        }

        @Override // com.whatnotbot.giveaway.RotationEnv
        public void closeEndedPopup() {
            AccessibilityNodeInfo it = GiveawayAccessibilityService.this.getRootInActiveWindow();
            if (it != null) {
                GiveawayAccessibilityService.this.closeEndedPopup(it);
            }
        }

        @Override // com.whatnotbot.giveaway.RotationEnv
        public void pressBack() {
            GiveawayAccessibilityService.this.botBack();
        }

        @Override // com.whatnotbot.giveaway.RotationEnv
        public void startEntry() {
            GiveawayAccessibilityService.this.startSequence();
        }

        @Override // com.whatnotbot.giveaway.RotationEnv
        public void dumpScreen(String why) {
            Intrinsics.checkNotNullParameter(why, "why");
            AccessibilityNodeInfo it = GiveawayAccessibilityService.this.getRootInActiveWindow();
            if (it != null) {
                GiveawayAccessibilityService.this.dumpScreen(it, why);
            }
        }

        @Override // com.whatnotbot.giveaway.RotationEnv
        public void rememberSeller(String link, String seller) {
            Intrinsics.checkNotNullParameter(link, "link");
            Intrinsics.checkNotNullParameter(seller, "seller");
            Streams.INSTANCE.rememberSeller(link, seller);
        }

        @Override // com.whatnotbot.giveaway.RotationEnv
        public boolean openLiveShow(int attempt) {
            boolean openLiveShow;
            openLiveShow = GiveawayAccessibilityService.this.openLiveShow(attempt);
            return openLiveShow;
        }

        @Override // com.whatnotbot.giveaway.RotationEnv
        public boolean busy() {
            FollowedRoute followedRoute;
            followedRoute = GiveawayAccessibilityService.this.route;
            return followedRoute.getActive();
        }
    };
    private final FollowedRoute route = new FollowedRoute(new FollowedRoute.RouteHands() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$route$1
        @Override // com.whatnotbot.giveaway.FollowedRoute.RouteHands
        public void log(String message) {
            Intrinsics.checkNotNullParameter(message, "message");
            GiveawayAccessibilityService.this.logLine(message);
        }

        @Override // com.whatnotbot.giveaway.FollowedRoute.RouteHands
        public void pressBack() {
            GiveawayAccessibilityService.this.botBack();
        }

        @Override // com.whatnotbot.giveaway.FollowedRoute.RouteHands
        public boolean openHome() {
            boolean openUrl;
            openUrl = GiveawayAccessibilityService.this.openUrl("https://www.whatnot.com/");
            return openUrl;
        }

        @Override // com.whatnotbot.giveaway.FollowedRoute.RouteHands
        public boolean openProfile(String host) {
            boolean openUrl;
            Intrinsics.checkNotNullParameter(host, "host");
            openUrl = GiveawayAccessibilityService.this.openUrl(Streams.INSTANCE.profileLink(host));
            return openUrl;
        }

        @Override // com.whatnotbot.giveaway.FollowedRoute.RouteHands
        public void dump(String why) {
            Intrinsics.checkNotNullParameter(why, "why");
            AccessibilityNodeInfo it = GiveawayAccessibilityService.this.getRootInActiveWindow();
            if (it != null) {
                GiveawayAccessibilityService.this.dumpScreen(it, why);
            }
        }
    }, new Function0<List<String>>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$route$2
        @Override // kotlin.jvm.functions.Function0
        public final List<String> invoke() {
            return Streams.INSTANCE.getFollowed();
        }
    });
    private Rotation rotation = new Rotation(this.env);
    private final Regex showTimeLabel = new Regex("\\d{1,2}:\\d{2}\\s*[ap]\\.?\\s?m", RegexOption.IGNORE_CASE);
    final Regex liveTileLabel = new Regex("live\\s*[·•]\\s*[\\d.,]+\\s*[kKmM]?", RegexOption.IGNORE_CASE);
    private final Runnable heartbeat = new Runnable() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$heartbeat$1
        @Override // java.lang.Runnable
        public void run() {
            long delay;
            boolean z;
            Handler handler;
            try {
                delay = GiveawayAccessibilityService.this.tick();
            } catch (Exception e) {
                GiveawayAccessibilityService.this.logLine("Scan failed: " + e.getMessage());
                delay = 1000;
            }
            GiveawayAccessibilityService.this.pushHud();
            z = GiveawayAccessibilityService.this.isScanning;
            if (z) {
                handler = GiveawayAccessibilityService.this.handler;
                handler.postDelayed(this, delay);
            }
        }
    };

    private enum AfterTap {
        CLOSED,
        IN,
        ENTER,
        OPEN;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<AfterTap> getEntries() {
            return $ENTRIES;
        }
    }

    private enum EntryState {
        LIVE,
        SPENT,
        UNKNOWN;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<EntryState> getEntries() {
            return $ENTRIES;
        }
    }

    private enum Look {
        OPEN,
        TAB,
        ENTER,
        FEED;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<Look> getEntries() {
            return $ENTRIES;
        }
    }

    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;
        public static final /* synthetic */ int[] $EnumSwitchMapping$1;
        public static final /* synthetic */ int[] $EnumSwitchMapping$2;
        public static final /* synthetic */ int[] $EnumSwitchMapping$3;
        public static final /* synthetic */ int[] $EnumSwitchMapping$4;

        static {
            int[] iArr = new int[Calibration.Target.values().length];
            try {
                iArr[Calibration.Target.OPEN.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[Calibration.Target.ENTER.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[Calibration.Target.DISMISS.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $EnumSwitchMapping$0 = iArr;
            int[] iArr2 = new int[BotState.Phase.values().length];
            try {
                iArr2[BotState.Phase.IDLE.ordinal()] = 1;
            } catch (NoSuchFieldError e4) {
            }
            try {
                iArr2[BotState.Phase.ENTERING.ordinal()] = 2;
            } catch (NoSuchFieldError e5) {
            }
            try {
                iArr2[BotState.Phase.COOLDOWN.ordinal()] = 3;
            } catch (NoSuchFieldError e6) {
            }
            try {
                iArr2[BotState.Phase.WATCHING.ordinal()] = 4;
            } catch (NoSuchFieldError e7) {
            }
            $EnumSwitchMapping$1 = iArr2;
            int[] iArr3 = new int[Look.values().length];
            try {
                iArr3[Look.OPEN.ordinal()] = 1;
            } catch (NoSuchFieldError e8) {
            }
            try {
                iArr3[Look.TAB.ordinal()] = 2;
            } catch (NoSuchFieldError e9) {
            }
            try {
                iArr3[Look.ENTER.ordinal()] = 3;
            } catch (NoSuchFieldError e10) {
            }
            try {
                iArr3[Look.FEED.ordinal()] = 4;
            } catch (NoSuchFieldError e11) {
            }
            $EnumSwitchMapping$2 = iArr3;
            int[] iArr4 = new int[FollowedStart.Act.values().length];
            try {
                iArr4[FollowedStart.Act.WAIT.ordinal()] = 1;
            } catch (NoSuchFieldError e12) {
            }
            try {
                iArr4[FollowedStart.Act.OPEN_HOME.ordinal()] = 2;
            } catch (NoSuchFieldError e13) {
            }
            try {
                iArr4[FollowedStart.Act.BACK_OUT_OF_STREAM.ordinal()] = 3;
            } catch (NoSuchFieldError e14) {
            }
            try {
                iArr4[FollowedStart.Act.PRESS_TAB.ordinal()] = 4;
            } catch (NoSuchFieldError e15) {
            }
            try {
                iArr4[FollowedStart.Act.PRESS_HOME.ordinal()] = 5;
            } catch (NoSuchFieldError e16) {
            }
            try {
                iArr4[FollowedStart.Act.BACK.ordinal()] = 6;
            } catch (NoSuchFieldError e17) {
            }
            try {
                iArr4[FollowedStart.Act.NO_WHATNOT.ordinal()] = 7;
            } catch (NoSuchFieldError e18) {
            }
            try {
                iArr4[FollowedStart.Act.NO_TAB.ordinal()] = 8;
            } catch (NoSuchFieldError e19) {
            }
            $EnumSwitchMapping$3 = iArr4;
            int[] iArr5 = new int[EntryState.values().length];
            try {
                iArr5[EntryState.UNKNOWN.ordinal()] = 1;
            } catch (NoSuchFieldError e20) {
            }
            try {
                iArr5[EntryState.SPENT.ordinal()] = 2;
            } catch (NoSuchFieldError e21) {
            }
            try {
                iArr5[EntryState.LIVE.ordinal()] = 3;
            } catch (NoSuchFieldError e22) {
            }
            $EnumSwitchMapping$4 = iArr5;
        }
    }

    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final GiveawayAccessibilityService getInstance() {
            return GiveawayAccessibilityService.instance;
        }
    }

    private static final class EntryTarget {
        private final AccessibilityNodeInfo button;
        private final Rect labelBounds;
        private final EntryState state;

        public EntryTarget(EntryState state, AccessibilityNodeInfo button, Rect labelBounds) {
            Intrinsics.checkNotNullParameter(state, "state");
            this.state = state;
            this.button = button;
            this.labelBounds = labelBounds;
        }

        public /* synthetic */ EntryTarget(EntryState entryState, AccessibilityNodeInfo accessibilityNodeInfo, Rect rect, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this(entryState, accessibilityNodeInfo, (i & 4) != 0 ? null : rect);
        }

        public final EntryState getState() {
            return this.state;
        }

        public final AccessibilityNodeInfo getButton() {
            return this.button;
        }

        public final Rect getLabelBounds() {
            return this.labelBounds;
        }
    }

    /* renamed from: getWhatnotOffScreen, reason: from getter */
    public final boolean getWhatnotAway() {
        return this.whatnotAway;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void botBack() {
        this.botBackAt = SystemClock.elapsedRealtime();
        performGlobalAction(1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code restructure failed: missing block: B:10:0x001c, code lost:
    
        if (r0 == null) goto L13;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final boolean openUrl(String var1) {
       String var4;
       label33: {
          AccessibilityNodeInfo var3 = this.getRootInActiveWindow();
          if (var3 != null) {
             CharSequence var6 = var3.getPackageName();
             if (var6 != null) {
                String var7 = var6.toString();
                if (var7 != null) {
                   if (!this.isWhatnotPackage(var7)) {
                      var7 = null;
                   }

                   var4 = var7;
                   if (var7 != null) {
                      break label33;
                   }
                }
             }
          }

          var4 = this.whatnotPackage(var1);
       }

       Intent var8 = new Intent("android.intent.action.VIEW", Uri.parse(var1)).addFlags(268435456);
       Intrinsics.checkNotNullExpressionValue(var8, "addFlags(...)");
       if (var4 != null) {
          var8.setPackage(var4);
       }

       try {
          this.startActivity(var8);
       } catch (ActivityNotFoundException var5) {
          String var9 = var5.getMessage();
          this.logLine("Could not open " + var1 + ": " + var9);
          return false;
       }

       return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean openLiveShow(int attempt) {
        AccessibilityNodeInfo tile;
        Rect it;
        if (attempt >= 2 && !this.profilePressIgnored) {
            this.profilePressIgnored = true;
            logLine("Pressing the live show on a profile did nothing - tapping it from now on");
        }
        int tap = this.profilePressIgnored ? attempt + 1 : attempt;
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null || (tile = liveTile(root)) == null) {
            return false;
        }
        if (attempt >= 3 && !this.profileStuckDumped) {
            this.profileStuckDumped = true;
            dumpScreen(root, "profile live show pressed and tapped, still not open");
        }
        Rect label = new Rect();
        tile.getBoundsInScreen(label);
        AccessibilityNodeInfo node = tile;
        AccessibilityNodeInfo accessibilityNodeInfo = null;
        int level = 0;
        while (true) {
            if (node == null || level > 6) {
                break;
            }
            if (node.isVisibleToUser() && node.isEnabled() && node.isClickable()) {
                accessibilityNodeInfo = node;
                break;
            }
            node = node.getParent();
            level++;
        }
        if (tap <= 1 && accessibilityNodeInfo != null && accessibilityNodeInfo.performAction(16)) {
            Rect bounds = new Rect();
            accessibilityNodeInfo.getBoundsInScreen(bounds);
            logLine("Pressed the live show on the profile via ACTION_CLICK on " + bounds);
            return true;
        }
        if (accessibilityNodeInfo != null) {
            AccessibilityNodeInfo c = accessibilityNodeInfo;
            it = new Rect();
            c.getBoundsInScreen(it);
        } else {
            it = null;
        }
        Rect bounds2 = it;
        if (tap % 2 == 0 || bounds2 == null) {
            tapAt(label.centerX(), label.centerY(), "live show on profile (its Live label)");
        } else {
            int bottom = Math.min(bounds2.bottom, (int) (getResources().getDisplayMetrics().heightPixels * BOTTOM_BAR_TOP_FRACTION));
            tapAt(bounds2.centerX(), (bounds2.top + Math.max(bounds2.top, bottom)) / 2, "live show on profile (its card)");
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    final class NodePage implements FollowedRoute.PageLook {

        /* renamed from: chat$delegate, reason: from kotlin metadata */
        private final Lazy chat;

        /* renamed from: labelList$delegate, reason: from kotlin metadata */
        private final Lazy labelList;

        /* renamed from: nodes$delegate, reason: from kotlin metadata */
        private final Lazy nodes;
        private final AccessibilityNodeInfo root;

        /* renamed from: tab$delegate, reason: from kotlin metadata */
        private final Lazy tab;
        final /* synthetic */ GiveawayAccessibilityService this$0;

        public NodePage(GiveawayAccessibilityService this$0, AccessibilityNodeInfo root) {
            Intrinsics.checkNotNullParameter(root, "root");
            this.this$0 = this$0;
            this.root = root;
            final GiveawayAccessibilityService giveawayAccessibilityService = this.this$0;
            this.chat = LazyKt.lazy(new Function0<Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$NodePage$chat$2
                
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // kotlin.jvm.functions.Function0
                public final Boolean invoke() {
                    AccessibilityNodeInfo accessibilityNodeInfo;
                    boolean hasChatBox;
                    GiveawayAccessibilityService giveawayAccessibilityService2 = GiveawayAccessibilityService.this;
                    accessibilityNodeInfo = NodePage.this.root;
                    hasChatBox = giveawayAccessibilityService2.hasChatBox(accessibilityNodeInfo);
                    return Boolean.valueOf(hasChatBox);
                }
            });
            final GiveawayAccessibilityService giveawayAccessibilityService2 = this.this$0;
            this.tab = LazyKt.lazy(new Function0<AccessibilityNodeInfo>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$NodePage$tab$2
                
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // kotlin.jvm.functions.Function0
                public final AccessibilityNodeInfo invoke() {
                    AccessibilityNodeInfo accessibilityNodeInfo;
                    AccessibilityNodeInfo labelled;
                    GiveawayAccessibilityService giveawayAccessibilityService3 = GiveawayAccessibilityService.this;
                    accessibilityNodeInfo = NodePage.this.root;
                    labelled = giveawayAccessibilityService3.labelled(accessibilityNodeInfo, "Followed Hosts");
                    return labelled;
                }
            });
            final GiveawayAccessibilityService giveawayAccessibilityService3 = this.this$0;
            this.nodes = LazyKt.lazy(new Function0<List<AccessibilityNodeInfo>>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$NodePage$nodes$2
                
                @Override // kotlin.jvm.functions.Function0
                public final List<AccessibilityNodeInfo> invoke() {
                    AccessibilityNodeInfo accessibilityNodeInfo;
                    List found = new ArrayList();
                    GiveawayAccessibilityService giveawayAccessibilityService4 = GiveawayAccessibilityService.this;
                    accessibilityNodeInfo = NodePage.this.root;
                    giveawayAccessibilityService4.findNodes(accessibilityNodeInfo, found, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$NodePage$nodes$2$1$1
                        @Override // kotlin.jvm.functions.Function1
                        public final Boolean invoke(AccessibilityNodeInfo it) {
                            Intrinsics.checkNotNullParameter(it, "it");
                            boolean z = false;
                            if (it.isVisibleToUser()) {
                                CharSequence text = it.getText();
                                if (text == null) {
                                    text = it.getContentDescription();
                                }
                                if (!(text == null || StringsKt.isBlank(text))) {
                                    z = true;
                                }
                            }
                            return Boolean.valueOf(z);
                        }
                    });
                    return found;
                }
            });
            this.labelList = LazyKt.lazy(new Function0<List<? extends FollowedHosts.Label>>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$NodePage$labelList$2
                @Override // kotlin.jvm.functions.Function0
                public final List<? extends FollowedHosts.Label> invoke() {
                    Iterable nodes;
                    nodes = GiveawayAccessibilityService.NodePage.this.getNodes();
                    Iterable $this$map$iv = nodes;
                    Collection destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                    for (Object item$iv$iv : $this$map$iv) {
                        AccessibilityNodeInfo node = (AccessibilityNodeInfo) item$iv$iv;
                        Rect b = new Rect();
                        node.getBoundsInScreen(b);
                        CharSequence text = node.getText();
                        if (text == null) {
                            text = node.getContentDescription();
                        }
                        destination$iv$iv.add(new FollowedHosts.Label(text.toString(), b.left, b.top, b.right, b.bottom));
                        $this$map$iv = $this$map$iv;
                    }
                    return (List) destination$iv$iv;
                }
            });
        }

        private final boolean getChat() {
            return ((Boolean) this.chat.getValue()).booleanValue();
        }

        private final AccessibilityNodeInfo getTab() {
            return (AccessibilityNodeInfo) this.tab.getValue();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final List<AccessibilityNodeInfo> getNodes() {
            return (List) this.nodes.getValue();
        }

        private final List<FollowedHosts.Label> getLabelList() {
            return (List) this.labelList.getValue();
        }

        @Override // com.whatnotbot.giveaway.FollowedRoute.PageLook
        public boolean chatBox() {
            return getChat();
        }

        @Override // com.whatnotbot.giveaway.FollowedRoute.PageLook
        public String streamHost() {
            return FollowedHosts.INSTANCE.hostFromHeader(this.this$0.readHeader(this.root));
        }

        @Override // com.whatnotbot.giveaway.FollowedRoute.PageLook
        public boolean tabShown() {
            return getTab() != null;
        }

        @Override // com.whatnotbot.giveaway.FollowedRoute.PageLook
        public List<FollowedHosts.Label> labels() {
            return getLabelList();
        }

        @Override // com.whatnotbot.giveaway.FollowedRoute.PageLook
        public int getWidth() {
            return this.this$0.getResources().getDisplayMetrics().widthPixels;
        }

        @Override // com.whatnotbot.giveaway.FollowedRoute.PageLook
        public int getHeight() {
            return this.this$0.getResources().getDisplayMetrics().heightPixels;
        }

        @Override // com.whatnotbot.giveaway.FollowedRoute.PageLook
        public void pressTab() {
            AccessibilityNodeInfo it = getTab();
            if (it != null) {
                this.this$0.clickNode(it, "Followed Hosts");
            }
        }

        @Override // com.whatnotbot.giveaway.FollowedRoute.PageLook
        public void pressShow(int label, boolean tap) {
            AccessibilityNodeInfo node = (AccessibilityNodeInfo) CollectionsKt.getOrNull(getNodes(), label);
            if (node == null) {
                return;
            }
            if (!tap) {
                this.this$0.clickNode(node, "live show on Followed Hosts");
                return;
            }
            Rect mark = new Rect();
            node.getBoundsInScreen(mark);
            AccessibilityNodeInfo card = node;
            for (int level = 0; card != null && level <= 6 && !card.isClickable(); level++) {
                card = card.getParent();
            }
            Rect picture = null;
            if (card != null) {
                AccessibilityNodeInfo accessibilityNodeInfo = card.isClickable() ? card : null;
                if (accessibilityNodeInfo != null) {
                    AccessibilityNodeInfo c = accessibilityNodeInfo;
                    Rect it = new Rect();
                    c.getBoundsInScreen(it);
                    picture = it;
                }
            }
            int bar = (int) (this.this$0.getResources().getDisplayMetrics().heightPixels * GiveawayAccessibilityService.BOTTOM_BAR_TOP_FRACTION);
            int bottom = Math.min(picture != null ? picture.bottom : mark.bottom, bar);
            if (picture == null || bottom - picture.top < mark.height() * 3) {
                this.this$0.tapAt(mark.centerX(), mark.centerY(), "live show on Followed Hosts (its Live label)");
            } else {
                this.this$0.tapAt(picture.centerX(), (picture.top + bottom) / 2, "live show on Followed Hosts (its picture)");
            }
        }

        @Override // com.whatnotbot.giveaway.FollowedRoute.PageLook
        public Boolean canScroll(boolean down) {
            if (this.this$0.verticalScroller(this.root, down) != null) {
                return true;
            }
            return this.this$0.verticalScroller(this.root, down ^ true) != null ? false : null;
        }

        @Override // com.whatnotbot.giveaway.FollowedRoute.PageLook
        public void scroll(boolean down, int way) {
            this.this$0.scrollPage(this.root, down, way);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void scrollPage(AccessibilityNodeInfo root, boolean down, int way) {
        if (way == 0) {
            AccessibilityNodeInfo scroller = verticalScroller(root, down);
            if (scroller == null) {
                logLine("Nothing on this page scrolls " + (down ? "down" : "up"));
                return;
            }
            int action = down ? android.R.id.accessibilityActionScrollDown : android.R.id.accessibilityActionScrollUp;
            if (!scroller.performAction(action)) {
                logLine("The list refused to scroll " + (down ? "down" : "up"));
                return;
            }
            return;
        }
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        float x = metrics.widthPixels * 0.5f;
        float h = metrics.heightPixels;
        // Each swipe covers more of the screen (PAGE_SWIPE_FROM..PAGE_SWIPE_TO) so a host far down a
        // long Followed Hosts list is reached in fewer steps. Overshoot is self-correcting: the
        // route reverses direction when it scrolls past the target.
        float from = h * (down ? PAGE_SWIPE_FROM : PAGE_SWIPE_TO);
        float to = h * (down ? PAGE_SWIPE_TO : PAGE_SWIPE_FROM);
        Path $this$scrollPage_u24lambda_u245 = new Path();
        $this$scrollPage_u24lambda_u245.moveTo(x, from);
        $this$scrollPage_u24lambda_u245.lineTo(x, to);
        GestureDescription gesture = new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription($this$scrollPage_u24lambda_u245, 0L, PAGE_SWIPE_MS)).build();
        if (!botGesture(gesture, new AccessibilityService.GestureResultCallback() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$scrollPage$callback$1
            @Override // android.accessibilityservice.AccessibilityService.GestureResultCallback
            public void onCancelled(GestureDescription gestureDescription) {
                GiveawayAccessibilityService.this.logLine("The swipe to move the page was cancelled by the system");
            }
        })) {
            logLine("The swipe to move the page was refused by dispatchGesture");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final AccessibilityNodeInfo verticalScroller(AccessibilityNodeInfo root, boolean down) {
        Object maxElem$iv;
        final int wanted = down ? android.R.id.accessibilityActionScrollDown : android.R.id.accessibilityActionScrollUp;
        List marks = new ArrayList();
        findNodes(root, marks, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$verticalScroller$1
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo node) {
                Object $this$any$iv;
                Intrinsics.checkNotNullParameter(node, "node");
                boolean z = false;
                if (node.isVisibleToUser()) {
                    Iterable $this$any$iv2 = CollectionsKt.listOfNotNull(new CharSequence[]{node.getText(), node.getContentDescription()});
                    if (!($this$any$iv2 instanceof Collection) || !((Collection) $this$any$iv2).isEmpty()) {
                        Iterator it = $this$any$iv2.iterator();
                        while (true) {
                            if (it.hasNext()) {
                                Object element$iv = it.next();
                                CharSequence it2 = (CharSequence) element$iv;
                                if (FollowedHosts.INSTANCE.isLive(it2.toString())) {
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
                        z = true;
                    }
                }
                return Boolean.valueOf(z);
            }
        });
        for (AccessibilityNodeInfo mark : (Iterable<AccessibilityNodeInfo>) marks) {
            AccessibilityNodeInfo node = mark.getParent();
            for (int level = 0; node != null && level < 14; level++) {
                if (verticalScroller$scrollsThatWay(wanted, node)) {
                    return node;
                }
                node = node.getParent();
            }
        }
        List scrollers = new ArrayList();
        findNodes(root, scrollers, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$verticalScroller$2
            
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo it) {
                boolean z;
                boolean verticalScroller$scrollsThatWay;
                Intrinsics.checkNotNullParameter(it, "it");
                if (it.isVisibleToUser()) {
                    verticalScroller$scrollsThatWay = GiveawayAccessibilityService.verticalScroller$scrollsThatWay(wanted, it);
                    if (verticalScroller$scrollsThatWay) {
                        z = true;
                        return Boolean.valueOf(z);
                    }
                }
                z = false;
                return Boolean.valueOf(z);
            }
        });
        List $this$maxByOrNull$iv = scrollers;
        Iterator iterator$iv = $this$maxByOrNull$iv.iterator();
        if (iterator$iv.hasNext()) {
            maxElem$iv = iterator$iv.next();
            if (iterator$iv.hasNext()) {
                AccessibilityNodeInfo node2 = (AccessibilityNodeInfo) maxElem$iv;
                Rect it = new Rect();
                node2.getBoundsInScreen(it);
                int maxValue$iv = it.width() * it.height();
                do {
                    Object e$iv = iterator$iv.next();
                    AccessibilityNodeInfo node3 = (AccessibilityNodeInfo) e$iv;
                    Rect it2 = new Rect();
                    node3.getBoundsInScreen(it2);
                    int v$iv = it2.width() * it2.height();
                    if (maxValue$iv < v$iv) {
                        maxElem$iv = e$iv;
                        maxValue$iv = v$iv;
                    }
                } while (iterator$iv.hasNext());
            }
        } else {
            maxElem$iv = null;
        }
        return (AccessibilityNodeInfo) maxElem$iv;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean verticalScroller$scrollsThatWay(int wanted, AccessibilityNodeInfo node) {
        Object $this$any$iv;
        if (!node.isScrollable()) {
            return false;
        }
        Iterable actionList = node.getActionList();
        Intrinsics.checkNotNullExpressionValue(actionList, "getActionList(...)");
        Iterable $this$any$iv2 = actionList;
        if (!($this$any$iv2 instanceof Collection) || !((Collection) $this$any$iv2).isEmpty()) {
            Iterator it = $this$any$iv2.iterator();
            while (true) {
                if (it.hasNext()) {
                    Object element$iv = it.next();
                    AccessibilityNodeInfo.AccessibilityAction it2 = (AccessibilityNodeInfo.AccessibilityAction) element$iv;
                    Object it3 = it2.getId() == wanted ? (Object) 1 : null;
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
        return $this$any$iv != null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    final class NodeScreen implements Screen {

        /* renamed from: badgeRead$delegate, reason: from kotlin metadata */
        private final Lazy badgeRead;

        /* renamed from: chat$delegate, reason: from kotlin metadata */
        private final Lazy chat;

        /* renamed from: endedShown$delegate, reason: from kotlin metadata */
        private final Lazy endedShown;

        /* renamed from: headerText$delegate, reason: from kotlin metadata */
        private final Lazy headerText;
        private final AccessibilityNodeInfo root;
        final /* synthetic */ GiveawayAccessibilityService this$0;

        public NodeScreen(GiveawayAccessibilityService this$0, AccessibilityNodeInfo root) {
            Intrinsics.checkNotNullParameter(root, "root");
            this.this$0 = this$0;
            this.root = root;
            final GiveawayAccessibilityService giveawayAccessibilityService = this.this$0;
            this.chat = LazyKt.lazy(new Function0<Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$NodeScreen$chat$2
                
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // kotlin.jvm.functions.Function0
                public final Boolean invoke() {
                    AccessibilityNodeInfo accessibilityNodeInfo;
                    boolean hasChatBox;
                    GiveawayAccessibilityService giveawayAccessibilityService2 = GiveawayAccessibilityService.this;
                    accessibilityNodeInfo = NodeScreen.this.root;
                    hasChatBox = giveawayAccessibilityService2.hasChatBox(accessibilityNodeInfo);
                    return Boolean.valueOf(hasChatBox);
                }
            });
            final GiveawayAccessibilityService giveawayAccessibilityService2 = this.this$0;
            this.endedShown = LazyKt.lazy(new Function0<Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$NodeScreen$endedShown$2
                
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // kotlin.jvm.functions.Function0
                public final Boolean invoke() {
                    AccessibilityNodeInfo accessibilityNodeInfo;
                    boolean showEnded;
                    GiveawayAccessibilityService giveawayAccessibilityService3 = GiveawayAccessibilityService.this;
                    accessibilityNodeInfo = NodeScreen.this.root;
                    showEnded = giveawayAccessibilityService3.showEnded(accessibilityNodeInfo);
                    return Boolean.valueOf(showEnded);
                }
            });
            final GiveawayAccessibilityService giveawayAccessibilityService3 = this.this$0;
            this.headerText = LazyKt.lazy(new Function0<String>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$NodeScreen$headerText$2
                
                @Override // kotlin.jvm.functions.Function0
                public final String invoke() {
                    AccessibilityNodeInfo accessibilityNodeInfo;
                    GiveawayAccessibilityService giveawayAccessibilityService4 = GiveawayAccessibilityService.this;
                    accessibilityNodeInfo = NodeScreen.this.root;
                    return giveawayAccessibilityService4.readHeader(accessibilityNodeInfo);
                }
            });
            final GiveawayAccessibilityService giveawayAccessibilityService4 = this.this$0;
            this.badgeRead = LazyKt.lazy(new Function0<BadgeReading>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$NodeScreen$badgeRead$2
                
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // kotlin.jvm.functions.Function0
                public final BadgeReading invoke() {
                    AccessibilityNodeInfo accessibilityNodeInfo;
                    BadgeReading readBadge;
                    GiveawayAccessibilityService giveawayAccessibilityService5 = GiveawayAccessibilityService.this;
                    accessibilityNodeInfo = NodeScreen.this.root;
                    readBadge = giveawayAccessibilityService5.readBadge(accessibilityNodeInfo);
                    return readBadge;
                }
            });
        }

        private final boolean getChat() {
            return ((Boolean) this.chat.getValue()).booleanValue();
        }

        private final boolean getEndedShown() {
            return ((Boolean) this.endedShown.getValue()).booleanValue();
        }

        private final String getHeaderText() {
            return (String) this.headerText.getValue();
        }

        private final BadgeReading getBadgeRead() {
            return (BadgeReading) this.badgeRead.getValue();
        }

        @Override // com.whatnotbot.giveaway.Screen
        public boolean chatBox() {
            return getChat();
        }

        @Override // com.whatnotbot.giveaway.Screen
        public boolean ended() {
            return getEndedShown();
        }

        @Override // com.whatnotbot.giveaway.Screen
        public boolean infoPage() {
            return this.this$0.isInfoPage(this.root);
        }

        @Override // com.whatnotbot.giveaway.Screen
        public String header() {
            return getHeaderText();
        }

        @Override // com.whatnotbot.giveaway.Screen
        public BadgeReading badge() {
            return getBadgeRead();
        }

        @Override // com.whatnotbot.giveaway.Screen
        public String strayGiveawayLabels() {
            return this.this$0.strayGiveawayLabels(this.root);
        }

        @Override // com.whatnotbot.giveaway.Screen
        public List<String> winnerTexts() {
            return this.this$0.winnerTexts(this.root);
        }

        @Override // com.whatnotbot.giveaway.Screen
        public Boolean badgeSaysIn() {
            return this.this$0.badgeSaysIn(this.this$0.badgeLook(this.root));
        }

        @Override // com.whatnotbot.giveaway.Screen
        public ProfileView profile() {
            return this.this$0.profilePage(this.root);
        }

        @Override // com.whatnotbot.giveaway.Screen
        public boolean showsName(String name) {
            Intrinsics.checkNotNullParameter(name, "name");
            return this.this$0.hasLabel(this.root, name);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean hasLabel(AccessibilityNodeInfo root, final String name) {
        List found = new ArrayList();
        findNodes(root, found, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$hasLabel$1
            
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo node) {
                Object $this$any$iv;
                Intrinsics.checkNotNullParameter(node, "node");
                boolean z = false;
                if (node.isVisibleToUser()) {
                    Iterable $this$any$iv2 = CollectionsKt.listOfNotNull(new CharSequence[]{node.getText(), node.getContentDescription()});
                    String str = name;
                    if (!($this$any$iv2 instanceof Collection) || !((Collection) $this$any$iv2).isEmpty()) {
                        Iterator it = $this$any$iv2.iterator();
                        while (true) {
                            if (it.hasNext()) {
                                Object element$iv = it.next();
                                CharSequence it2 = (CharSequence) element$iv;
                                if (StringsKt.equals(StringsKt.trim((CharSequence) it2.toString()).toString(), str, true)) {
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
                        z = true;
                    }
                }
                return Boolean.valueOf(z);
            }
        });
        return !found.isEmpty();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:35:0x0103 A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:36:0x0104  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final ProfileView profilePage(AccessibilityNodeInfo var1) {
       if (this.hasChatBox(var1)) {
          return null;
       } else {
          List var9 = new ArrayList();
          this.findNodes(var1, var9, GiveawayAccessibilityService$profilePage$1.INSTANCE);
          Iterable var8 = var9;
          Collection var11 = new ArrayList(CollectionsKt.collectionSizeOrDefault(var8, 10));

          for (AccessibilityNodeInfo var13 : (Iterable<AccessibilityNodeInfo>) var8) {
             CharSequence var10 = var13.getText();
             CharSequence var19 = var10;
             if (var10 == null) {
                var19 = var13.getContentDescription();
             }

             var11.add(StringsKt.trim(var19.toString()).toString());
          }

          List var20 = (List)var11;
          Iterable var29 = var20;
          boolean var3 = var29 instanceof Collection;
          boolean var5 = false;
          boolean var2;
          if (var3 && ((Collection)var29).isEmpty()) {
             var2 = false;
          } else {
             Iterator var30 = var29.iterator();

             while (true) {
                if (!var30.hasNext()) {
                   var2 = false;
                   break;
                }

                if (StringsKt.equals((String)var30.next(), "Shows", true)) {
                   var2 = true;
                   break;
                }
             }
          }

          label130: {
             if (var2) {
                var29 = var20;
                if (var29 instanceof Collection && ((Collection)var29).isEmpty()) {
                   var2 = false;
                } else {
                   Iterator var32 = var29.iterator();

                   while (true) {
                      if (!var32.hasNext()) {
                         var2 = false;
                         break;
                      }

                      if (StringsKt.equals((String)var32.next(), "Reviews", true)) {
                         var2 = true;
                         break;
                      }
                   }
                }

                if (var2) {
                   var8 = var20;
                   if (var8 instanceof Collection && ((Collection)var8).isEmpty()) {
                      var2 = false;
                   } else {
                      Iterator var22 = var8.iterator();

                      while (true) {
                         if (!var22.hasNext()) {
                            var2 = false;
                            break;
                         }

                         if (StringsKt.contains((String)var22.next(), "Followers", true)) {
                            var2 = true;
                            break;
                         }
                      }
                   }

                   if (var2) {
                      var2 = true;
                      break label130;
                   }
                }
             }

             var2 = false;
          }

          if (!var2) {
             return null;
          } else {
             if (this.liveTile(var1) != null) {
                var3 = true;
             } else {
                var3 = false;
             }

             boolean var4 = var5;
             if (!var3) {
                var4 = var5;
                if (this.profileLoading(var1)) {
                   var4 = true;
                }
             }

             if (!var3 && !var4 && !this.profileDumped) {
                this.profileDumped = true;
                this.dumpScreen(var1, "profile with no live show found");
             }

             for (Object var35 : var9) {
                AccessibilityNodeInfo var39 = (AccessibilityNodeInfo)var35;
                CharSequence var33 = var39.getText();
                CharSequence var23 = var33;
                if (var33 == null) {
                   var23 = var39.getContentDescription();
                }

                if (StringsKt.equals(StringsKt.trim(var23.toString()).toString(), "Shows", true)) {
                   AccessibilityNodeInfo var24 = (AccessibilityNodeInfo)var35;
                   List var14;
                   if (!var3 && !var4) {
                      var14 = this.showDates(var1, var24);
                   } else {
                      var14 = CollectionsKt.emptyList();
                   }

                   long var6 = System.currentTimeMillis();
                   var8 = var14;
                   Collection var34 = new ArrayList();

                   for (String var38 : (Iterable<String>) var8) {
                      Long var27 = ShowTimes.startsIn$default(ShowTimes.INSTANCE, var38, var6, null, 4, null);
                      ListedShow var28;
                      if (var27 != null) {
                         var28 = new ListedShow(var38, var27.longValue());
                      } else {
                         var28 = null;
                      }

                      if (var28 != null) {
                         var34.add(var28);
                      }
                   }

                   List var26 = (List)var34;
                   return new ProfileView(var3, var4, var14.isEmpty() ^ true, var26);
                }
             }

             throw new NoSuchElementException("Collection contains no element matching the predicate.");
          }
       }
    }

    private final List<String> showDates(AccessibilityNodeInfo root, AccessibilityNodeInfo tab) {
        String obj;
        Rect it = new Rect();
        tab.getBoundsInScreen(it);
        final int below = it.bottom;
        List dates = new ArrayList();
        findNodes(root, dates, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$showDates$1
            
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo node) {
                String text;
                Regex regex;
                Intrinsics.checkNotNullParameter(node, "node");
                CharSequence text2 = node.getText();
                boolean z = false;
                if (text2 == null || (text = text2.toString()) == null) {
                    return false;
                }
                if (node.isVisibleToUser()) {
                    regex = GiveawayAccessibilityService.this.showTimeLabel;
                    if (regex.containsMatchIn(text)) {
                        Rect it2 = new Rect();
                        node.getBoundsInScreen(it2);
                        if (it2.top >= below) {
                            z = true;
                        }
                    }
                }
                return Boolean.valueOf(z);
            }
        });
        List $this$mapNotNull$iv = dates;
        Collection destination$iv$iv = new ArrayList();
        for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
            CharSequence text = ((AccessibilityNodeInfo) element$iv$iv$iv).getText();
            String obj2 = (text == null || (obj = text.toString()) == null) ? null : StringsKt.trim((CharSequence) obj).toString();
            if (obj2 != null) {
                destination$iv$iv.add(obj2);
            }
        }
        return (List) destination$iv$iv;
    }

    private final boolean profileLoading(AccessibilityNodeInfo var1) {
       List var2 = new ArrayList();
       this.findNodes(var1, var2, GiveawayAccessibilityService$profileLoading$1.INSTANCE);
       return var2.isEmpty() ^ true;
    }

    private final AccessibilityNodeInfo liveTile(AccessibilityNodeInfo var1) {
       List var2 = new ArrayList();
       this.findNodes(var1, var2, new GiveawayAccessibilityService$liveTile$1(this));
       AccessibilityNodeInfo var3 = (AccessibilityNodeInfo) CollectionsKt.firstOrNull(var2);
       if (var3 != null) {
          return var3;
       } else {
          this.findNodes(var1, var2, GiveawayAccessibilityService$liveTile$3.INSTANCE);
          var3 = (AccessibilityNodeInfo) CollectionsKt.firstOrNull(var2);
          if (var3 != null) {
             return var3;
          } else {
             List var5 = new ArrayList();
             this.findNodes(var1, var5, GiveawayAccessibilityService$liveTile$5.INSTANCE);
             Iterable var10 = var5;
             Collection var6 = new ArrayList(CollectionsKt.collectionSizeOrDefault(var10, 10));

             for (AccessibilityNodeInfo var9 : (Iterable<AccessibilityNodeInfo>) var10) {
                Rect var8 = new Rect();
                var9.getBoundsInScreen(var8);
                CharSequence var4 = var9.getText();
                CharSequence var16 = var4;
                if (var4 == null) {
                   var16 = var9.getContentDescription();
                }

                var6.add(new FollowedHosts.Label(var16.toString(), var8.left, var8.top, var8.right, var8.bottom));
             }

             var2 = (List)var6;
             DisplayMetrics var11 = this.getResources().getDisplayMetrics();
             Integer var12 = (Integer) CollectionsKt.firstOrNull(FollowedHosts.INSTANCE.liveMarks(var2, var11.widthPixels, var11.heightPixels));
             if (var12 != null) {
                var1 = (AccessibilityNodeInfo)var5.get(var12.intValue());
             } else {
                var1 = null;
             }

             return var1;
          }
       }
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        instance = this;
        BotState.INSTANCE.init(this);
        Calibration.INSTANCE.init(this);
        Streams.INSTANCE.init(this);
        StreamStats.INSTANCE.init(this);
        HostBook.INSTANCE.init(this);
        SharedPreferences it = prefs();
        this.badgeLookIn = it.getString(KEY_BADGE_LOOK_IN, null);
        this.badgeLookOut = it.getString(KEY_BADGE_LOOK_OUT, null);
        Log.d(TAG, "Accessibility service created (" + BUILD_MARKER + ")");
    }

    @Override // android.app.Service
    public void onDestroy() {
        if (this.recorder != null) {
            this.recorder.stop(false);
        }
        stopScanning();
        logLine("Service disconnected - Android stopped the bot's accessibility service, or the app was updated");
        instance = null;
        super.onDestroy();
    }

    @Override // android.accessibilityservice.AccessibilityService
    protected void onServiceConnected() {
        super.onServiceConnected();
        BotState.INSTANCE.init(this);
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        BotLog.INSTANCE.session(this, "Bot service connected");
        logLine("Service connected (" + BUILD_MARKER + "), screen " + metrics.widthPixels + "x" + metrics.heightPixels + ", host name read above " + topPx(171) + " px, card title " + topPx(150) + "-" + topPx(310) + " px, bot active: " + BotState.INSTANCE.isActive());
        if (BotState.INSTANCE.isActive()) {
            startScanning();
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:38:0x009f, code lost:
    
        if (r5 == null) goto L43;
     */
    @Override // android.accessibilityservice.AccessibilityService
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void onAccessibilityEvent(AccessibilityEvent var1) {
        // Tap positions are recorded by the TapRecorder's own tap catcher, not from click events.
    }

    private TapRecorder recorder;

    /** Starts recording the tap positions, guided by a panel over Whatnot. */
    public final void startRecorder() {
        if (this.recorder == null) {
            this.recorder = new TapRecorder(this);
        }
        this.recorder.start();
        pushHud();
    }

    public final void stopRecorder() {
        if (this.recorder != null) {
            this.recorder.stop(true);
        }
        pushHud();
    }

    private final void announceCalibration(Calibration.Target captured) {
        String message;
        Calibration.Target next = Calibration.INSTANCE.getNextTarget();
        if (next == null) {
            message = getString(R.string.calibrate_done);
        } else {
            message = getString(R.string.calibrate_captured_next, new Object[]{getString(promptFor(captured)), getString(promptFor(next))});
        }
        Intrinsics.checkNotNull(message);
        Toast.makeText(this, message, 1).show();
    }

    private final int promptFor(Calibration.Target target) {
        switch (WhenMappings.$EnumSwitchMapping$0[target.ordinal()]) {
            case 1:
                return R.string.calibrate_target_open;
            case 2:
                return R.string.calibrate_target_enter;
            case 3:
                return R.string.calibrate_target_dismiss;
            default:
                throw new NoWhenBranchMatchedException();
        }
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onInterrupt() {
        logLine("Accessibility service interrupted");
    }

    public final void startScanning() {
        String started;
        if (this.isScanning) {
            return;
        }
        this.isScanning = true;
        BotState.setPhase$default(BotState.INSTANCE, BotState.Phase.WATCHING, null, 2, null);
        this.handler.post(this.heartbeat);
        this.look = null;
        this.followedLookedAt = 0L;
        this.reportLoggedAt = 0L;
        if (Streams.INSTANCE.getFromFollowed()) {
            this.rotation.setMode(BotState.INSTANCE.getMode());
            started = "Started in " + BotState.INSTANCE.getMode().getLabel() + " mode: reading Followed Hosts for the first " + Streams.INSTANCE.getFollowedCount() + " hosts live";
        } else if (Streams.INSTANCE.getRotating()) {
            this.rotation.setMode(BotState.INSTANCE.getMode());
            started = this.rotation.start(Streams.INSTANCE.getEntries(), new GiveawayAccessibilityService$startScanning$started$1(Streams.INSTANCE));
        } else {
            started = "Started scanning";
        }
        BotLog.INSTANCE.session(this, started);
        logLine(started);
        this.hostsReviewedAt = 0L;
        if (!HostBook.INSTANCE.getAuto()) {
            return;
        }
        logLine("Hosts: managed by the bot - up to " + HostBook.INSTANCE.targetActive() + " rotating, weak ones dropped and replaced" + (Streams.INSTANCE.getFromFollowed() ? " from the live hosts on Followed Hosts" : ""));
    }

    private final void reviewHosts() {
        if (!HostBook.INSTANCE.getAuto()) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (this.hostsReviewedAt == 0 || now - this.hostsReviewedAt >= 30000) {
            this.hostsReviewedAt = now;
            Iterable $this$forEach$iv = HostBook.INSTANCE.reviewNow(this.rotation.busyLinks(now), new GiveawayAccessibilityService$reviewHosts$1(this));
            for (Object element$iv : $this$forEach$iv) {
                String it = (String) element$iv;
                logLine(it);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final String hostName(String link) {
        Object element$iv;
        String name;
        Iterable $this$firstOrNull$iv = Streams.INSTANCE.getAllEntries();
        Iterator it = $this$firstOrNull$iv.iterator();
        while (true) {
            if (it.hasNext()) {
                element$iv = it.next();
                Streams.Entry it2 = (Streams.Entry) element$iv;
                if (Intrinsics.areEqual(it2.getLink(), link)) {
                    break;
                }
            } else {
                element$iv = null;
                break;
            }
        }
        Streams.Entry entry = (Streams.Entry) element$iv;
        if (entry != null && (name = entry.getName()) != null) {
            return name;
        }
        String sellerFor = Streams.INSTANCE.sellerFor(link);
        return sellerFor == null ? link : sellerFor;
    }

    public final String hostReport() {
        return HostBook.INSTANCE.reportNow(new GiveawayAccessibilityService$hostReport$1(this));
    }

    private final void saveHostReport() {
        if (Streams.INSTANCE.getPool().isEmpty()) {
            return;
        }
        String name = BotLog.INSTANCE.saveTextToDownloads(this, "giveaway-bot-hosts", hostReport());
        logLine(name != null ? "Host report saved to Downloads: " + name : "Host report could not be saved to Downloads");
    }

    public final String runReport() {
        if (Streams.INSTANCE.getRotating() && (!this.rotation.getSlots().isEmpty())) {
            return this.rotation.getStats().report();
        }
        return null;
    }

    private final void logReport(String why) {
        String it = runReport();
        if (it != null) {
            BotLog.INSTANCE.append(this, "Run report (" + why + "):\n" + it, BotLog.Kind.INFO);
        }
        this.reportLoggedAt = SystemClock.elapsedRealtime();
    }

    public final void stopScanning() {
        if (this.isScanning) {
            logReport("stopped");
            if (Streams.INSTANCE.getRotating()) {
                saveHostReport();
            }
        }
        this.isScanning = false;
        this.rotation.entryAbandoned();
        this.route.stop(false);
        this.look = null;
        BotState.setPhase$default(BotState.INSTANCE, BotState.Phase.IDLE, null, 2, null);
        BotState.setHud$default(BotState.INSTANCE, CollectionsKt.emptyList(), null, null, 6, null);
        this.handler.removeCallbacksAndMessages(null);
        logLine("Stopped scanning");
    }

    public final BotState.Phase getCurrentState() {
        return BotState.INSTANCE.getPhase();
    }

    public final void resetRotation() {
        this.rotation.entryAbandoned();
        this.route.stop(false);
        this.rotation = new Rotation(this.env);
        this.rotation.setMode(BotState.INSTANCE.getMode());
        this.profileDumped = false;
        this.cardProbes = 0;
        this.profileStuckDumped = false;
        this.followedDumped = false;
        this.look = null;
        this.bringBackAt = 0L;
        this.followedLookedAt = 0L;
        if (this.isScanning && Streams.INSTANCE.getRotating() && !Streams.INSTANCE.getFromFollowed()) {
            String started = this.rotation.start(Streams.INSTANCE.getEntries(), new GiveawayAccessibilityService$resetRotation$started$1(Streams.INSTANCE));
            BotLog.INSTANCE.session(this, "Reset by you - " + started);
            logLine(started);
        }
        pushHud();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final long tick() {
        if (!BotState.INSTANCE.isActive() || Calibration.INSTANCE.getCapturing() || BotState.INSTANCE.getPhase() == BotState.Phase.ENTERING) {
            return 1000L;
        }
        if (Streams.INSTANCE.getFromFollowed()) {
            Long followedTick = followedTick();
            if (followedTick != null) {
                long it = followedTick.longValue();
                return it;
            }
        } else {
            this.followedLookedAt = 0L;
        }
        if (Streams.INSTANCE.getRotating()) {
            return rotationTick();
        }
        switch (WhenMappings.$EnumSwitchMapping$1[BotState.INSTANCE.getPhase().ordinal()]) {
            case 1:
            case 2:
                return 1000L;
            case 3:
                long remaining = this.cooldownUntil - SystemClock.elapsedRealtime();
                if (remaining > 0) {
                    return Math.min(remaining, 1000L);
                }
                BotState.setPhase$default(BotState.INSTANCE, BotState.Phase.WATCHING, null, 2, null);
                return 0L;
            case 4:
                return check();
            default:
                throw new NoWhenBranchMatchedException();
        }
    }

    private final long check() {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) {
            return 1000L;
        }
        noteForeground(root);
        if (this.whatnotAway) {
            return 1000L;
        }
        if (hasGiveawayBadge(root)) {
            startSequence();
            return 1000L;
        }
        beginCooldown(Rotation.LATE_SHOW_RECHECK_MS, "no giveaway up");
        return Rotation.LATE_SHOW_RECHECK_MS;
    }

    private final void beginCooldown(long duration, String reason) {
        this.cooldownUntil = SystemClock.elapsedRealtime() + duration;
        this.cooldownReason = reason;
        BotState.INSTANCE.setWaiting(System.currentTimeMillis() + duration);
        logLine("Next check in " + (duration / 1000) + "s (" + reason + ")");
    }

    private final Long followedTick() {
        String why;
        boolean z;
        if (this.look != null) {
            return Long.valueOf(lookTick());
        }
        long now = SystemClock.elapsedRealtime();
        long since = now - this.followedLookedAt;
        boolean z2 = true;
        if (this.followedLookedAt != 0) {
            if (Streams.INSTANCE.getRotating()) {
                z = since >= 900000 && (this.rotation.offlineCount() > 0 || Streams.INSTANCE.getFollowed().size() < Streams.INSTANCE.getFollowedCount()) && this.rotation.freeFor(now) >= FOLLOWED_LOOK_ROOM_MS && !this.whatnotAway;
            } else {
                z = since >= FOLLOWED_RETRY_MS;
            }
            if (!z) {
                z2 = false;
            }
        }
        boolean due = z2;
        if (due) {
            if (this.followedLookedAt == 0) {
                why = "to pick the hosts to rotate";
            } else if (Streams.INSTANCE.getRotating()) {
                why = this.rotation.offlineCount() > 0 ? this.rotation.offlineCount() + " of the hosts are offline, to swap in live ones" : "only " + Streams.INSTANCE.getFollowed().size() + " hosts were found last time, looking for more";
            } else {
                why = "fewer than two were live last time";
            }
            beginLook(why);
            return 1000L;
        }
        if (!Streams.INSTANCE.getRotating()) {
            long minutes = RangesKt.coerceAtLeast(((FOLLOWED_RETRY_MS - since) / 60000) + 1, 1L);
            BotState botState = BotState.INSTANCE;
            String string = getString(R.string.followed_none_live, new Object[]{Long.valueOf(minutes)});
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            botState.setDetail(string);
            return 1000L;
        }
        return null;
    }

    private final void beginLook(String why) {
        long now = SystemClock.elapsedRealtime();
        this.look = Look.OPEN;
        this.lookStartedAt = now;
        this.lookStepAt = now;
        this.lookFound.clear();
        this.lookAside.clear();
        this.lookGrid.clear();
        this.lookSwipes = 0;
        this.lookStale = 0;
        this.lookStart = new FollowedStart();
        this.lookTabPresses = 0;
        this.lookPageWhole = false;
        this.rotation.entryAbandoned();
        this.route.stop(false);
        logLine("Reading Followed Hosts - " + why);
        BotState botState = BotState.INSTANCE;
        String string = getString(R.string.followed_reading);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        botState.setDetail(string);
    }

    private final long lookTick() {
        long now = SystemClock.elapsedRealtime();
        if (now - this.lookStartedAt > Rotation.LATE_SHOW_RECHECK_MS) {
            return finishLook(this.lookFound.size() + this.lookGrid.size() < 2 ? "it took over 3 minutes" : null);
        }
        long step = now - this.lookStepAt;
        Look look = this.look;
        switch (look == null ? -1 : WhenMappings.$EnumSwitchMapping$2[look.ordinal()]) {
            case 1:
                lookAct(this.lookStart.begin(lookSeen(), now), now);
                this.look = Look.TAB;
                this.lookStepAt = now;
                return 1000L;
            case 2:
                Long lookAct = lookAct(this.lookStart.step(lookSeen(), now), now);
                if (lookAct != null) {
                    long it = lookAct.longValue();
                    return it;
                }
                return 1000L;
            case 3:
                if (step >= FollowedStart.SETTLE_MS) {
                    AccessibilityNodeInfo root = whatnotRoot();
                    if (root == null) {
                        if (step >= 8000) {
                            logLine("Whatnot left the screen while Followed Hosts was opening - opening it again");
                            this.look = Look.OPEN;
                            this.lookStepAt = now;
                        }
                        return 1000L;
                    }
                    AccessibilityNodeInfo tab = labelled(root, "Followed Hosts");
                    if (tab != null && otherTabShowing(tab) && this.lookTabPresses < 3) {
                        this.lookTabPresses++;
                        logLine("Another tab is the one showing, not Followed Hosts - pressing Followed Hosts again");
                        clickNode(tab, "Followed Hosts");
                        this.lookStepAt = now;
                        return 1000L;
                    }
                    if (!this.followedDumped) {
                        this.followedDumped = true;
                        dumpScreen(root, "Followed Hosts page");
                    }
                    DisplayMetrics metrics = getResources().getDisplayMetrics();
                    List pageLabels = screenLabels(root);
                    List grid = FollowedHosts.INSTANCE.liveHosts(pageLabels, metrics.widthPixels, metrics.heightPixels);
                    this.lookGrid.addAll(grid);
                    this.lookPageWhole = (grid.isEmpty() ^ true) && (FollowedHosts.INSTANCE.comingHosts(pageLabels, metrics.widthPixels, metrics.heightPixels).isEmpty() ^ true);
                    AccessibilityNodeInfo first = firstLiveTile(root);
                    if (first == null) {
                        if (step < 8000) {
                            return 1000L;
                        }
                        logLine("Followed Hosts open, but no show on it to tap");
                        return finishLook(this.lookGrid.isEmpty() ? null : "no live show to open on the page");
                    }
                    if (grid.isEmpty() && tab != null && this.lookTabPresses < 3) {
                        this.lookTabPresses++;
                        logLine("The live shows on screen have no host named over them, as Followed Hosts' do - pressing Followed Hosts again");
                        clickNode(tab, "Followed Hosts");
                        this.lookStepAt = now;
                        return 1000L;
                    }
                    Rect bounds = new Rect();
                    first.getBoundsInScreen(bounds);
                    logLine("Followed Hosts open, showing " + (grid.isEmpty() ? "no host by name" : CollectionsKt.joinToString(grid, ", ", "", "", -1, "...", null)) + " - tapping the first live show, " + bounds);
                    clickNode(first, "first live show on Followed Hosts");
                    this.look = Look.FEED;
                    this.lookStepAt = now;
                    return 1000L;
                }
                return 1000L;
            case 4:
                if (step >= FollowedRoute.BACK_WAIT_MS) {
                    AccessibilityNodeInfo root2 = whatnotRoot();
                    if (root2 == null) {
                        if (step < 12000) {
                            return 1000L;
                        }
                        return finishLook(this.lookFound.size() < 2 ? "Whatnot left the screen while its streams were being read" : null);
                    }
                    String host = FollowedHosts.INSTANCE.hostFromHeader(readHeader(root2));
                    if (host == null && step < 12000) {
                        return 1000L;
                    }
                    if (host != null && HostBook.INSTANCE.getAuto() && HostBook.INSTANCE.benched(Streams.INSTANCE.profileLink(host))
                            && !this.lookFound.contains(host) && this.lookAside.add(host)) {
                        logLine("Followed Hosts: " + host + " is live but set aside by the bot (" + HostBook.INSTANCE.get(Streams.INSTANCE.profileLink(host)).getBenchWhy() + "), skipping it");
                        this.lookStale = 0;
                    } else if (host == null || HostBook.INSTANCE.getAuto() && HostBook.INSTANCE.benched(Streams.INSTANCE.profileLink(host)) || !this.lookFound.add(host)) {
                        this.lookStale++;
                        this.lookSwipeWay = (this.lookSwipeWay + 1) % SWIPE_WAYS.size();
                    } else {
                        this.lookStale = 0;
                        if (this.lookSwipes > 0) {
                            logLine("Followed Hosts: swiped to the next stream by " + ((Object) SWIPE_WAYS.get(this.lookSwipeWay)));
                        }
                        logLine("Followed Hosts: " + this.lookFound.size() + ". " + host + " is live");
                    }
                    if (host == null) {
                        String readHeader = readHeader(root2);
                        if (readHeader == null) {
                            readHeader = "nothing";
                        }
                        logLine("Followed Hosts: could not read the host of this stream (top shows '" + readHeader + "')");
                    } else if (this.lookStale > 0) {
                        logLine("Followed Hosts: still " + host + " after the swipe");
                    }
                    if (host != null && this.lookStale == 0 && !this.lookAside.contains(host) && Streams.INSTANCE.getRotating()
                            && hasGiveawayBadge(root2) && !this.rotation.isIn(Streams.INSTANCE.profileLink(host))) {
                        // Looking for more hosts can wait: a giveaway the bot is not in is up right here.
                        List<String> keep = hostsWithNew(Streams.INSTANCE.getFollowed(), this.lookFound, host, Streams.INSTANCE.getFollowedCount());
                        if (keep != null) {
                            logLine("Followed Hosts: " + host + " has a giveaway up that the bot is not in - stopping the reading here to enter it");
                            this.lookFound.clear();
                            this.lookFound.addAll(keep);
                            this.lookPageWhole = false;
                            long wait = finishLook(null);
                            this.followedLookedAt = now - (900000 - LOOK_RESUME_MS);
                            return wait;
                        }
                    }
                    if (this.lookFound.size() >= Streams.INSTANCE.getFollowedCount() || this.lookStale >= 4) {
                        return finishLook(null);
                    }
                    if (this.lookSwipes >= Streams.INSTANCE.getFollowedCount() * 2 + 4) {
                        return finishLook(null);
                    }
                    this.lookSwipes++;
                    swipeToNextStream(root2, this.lookSwipeWay);
                    this.lookStepAt = now;
                    return 1000L;
                }
                return 1000L;
            default:
                return 1000L;
        }
    }

    /** How long after stopping a reading of Followed Hosts for a giveaway the next one may begin. */
    private static final long LOOK_RESUME_MS = 300000;

    /**
     * The hosts to go on with when a reading stops at [here]: all the ones already rotating, then
     * [here], then others found, up to [max]. Null when there is no room for [here].
     */
    static List<String> hostsWithNew(List<String> before, java.util.Collection<String> found, String here, int max) {
        java.util.LinkedHashMap<String, String> keep = new java.util.LinkedHashMap<>();
        for (String h : before) keep.putIfAbsent(h.toLowerCase(java.util.Locale.ROOT), h);
        String key = here.toLowerCase(java.util.Locale.ROOT);
        if (!keep.containsKey(key) && keep.size() >= max) return null;
        keep.putIfAbsent(key, here);
        for (String h : found) {
            if (keep.size() >= max) break;
            keep.putIfAbsent(h.toLowerCase(java.util.Locale.ROOT), h);
        }
        return new ArrayList<>(keep.values());
    }

    private final FollowedStart.Seen lookSeen() {
        AccessibilityNodeInfo root = whatnotRoot();
        if (root == null) {
            return new FollowedStart.Seen(false, false, false, false, 14, null);
        }
        return new FollowedStart.Seen(true, labelled(root, "Followed Hosts") != null, labelled(root, "Home") != null, hasChatBox(root));
    }

    private final Long lookAct(FollowedStart.Act act, long now) {
        AccessibilityNodeInfo tab;
        AccessibilityNodeInfo it;
        long front = this.lookStart.frontFor(now) / 1000;
        switch (WhenMappings.$EnumSwitchMapping$3[act.ordinal()]) {
            case 1:
            default:
                return null;
            case 2:
                if (this.lookStart.getOpens() > 1) {
                    logLine("Whatnot's Followed Hosts tab is not up yet - opening Whatnot's home again");
                }
                openHomeForLook();
                return null;
            case 3:
                logLine("Reading Followed Hosts: Back out of this stream first");
                performGlobalAction(1);
                return null;
            case 4:
                AccessibilityNodeInfo root = whatnotRoot();
                if (root != null && (tab = labelled(root, "Followed Hosts")) != null) {
                    clickNode(tab, "Followed Hosts");
                    this.lookTabPresses = 1;
                    this.look = Look.ENTER;
                    this.lookStepAt = now;
                    return null;
                }
                return null;
            case 5:
                AccessibilityNodeInfo root2 = whatnotRoot();
                if (root2 != null && (it = labelled(root2, "Home")) != null) {
                    clickNode(it, "Home");
                    return null;
                }
                return null;
            case 6:
                logLine("Whatnot is up without its Followed Hosts tab after " + front + "s - pressing Back");
                performGlobalAction(1);
                return null;
            case 7:
                return Long.valueOf(finishLook("Whatnot did not come to the front"));
            case 8:
                AccessibilityNodeInfo it2 = whatnotRoot();
                if (it2 != null) {
                    dumpScreen(it2, "Followed Hosts tab not found");
                }
                return Long.valueOf(finishLook("the Followed Hosts tab was not on screen"));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final AccessibilityNodeInfo whatnotRoot() {
        String str;
        AccessibilityNodeInfo it = getRootInActiveWindow();
        if (it != null) {
            CharSequence packageName = it.getPackageName();
            if (packageName == null || (str = packageName.toString()) == null) {
                str = "";
            }
            if (isWhatnotPackage(str)) {
                return it;
            }
        }
        return null;
    }

    static /* synthetic */ boolean pickedIn$default(GiveawayAccessibilityService giveawayAccessibilityService, AccessibilityNodeInfo accessibilityNodeInfo, int i, int i2, Object obj) {
        if ((i2 & 2) != 0) {
            i = 0;
        }
        return giveawayAccessibilityService.pickedIn(accessibilityNodeInfo, i);
    }

    private final boolean pickedIn(AccessibilityNodeInfo node, int depth) {
        if (node.isSelected()) {
            return true;
        }
        if (depth >= 3) {
            return false;
        }
        int childCount = node.getChildCount();
        for (int i = 0; i < childCount; i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null && pickedIn(child, depth + 1)) {
                return true;
            }
        }
        return false;
    }

    private final boolean otherTabShowing(AccessibilityNodeInfo tab) {
        AccessibilityNodeInfo row;
        AccessibilityNodeInfo mine = tab;
        for (int level = 0; mine != null && !mine.isClickable() && level < 4; level++) {
            mine = mine.getParent();
        }
        if (mine != null) {
            AccessibilityNodeInfo it = mine;
            AccessibilityNodeInfo cell = it.isClickable() ? mine : null;
            if (cell == null || pickedIn$default(this, cell, 0, 2, null) || (row = cell.getParent()) == null) {
                return false;
            }
            int childCount = row.getChildCount();
            for (int i = 0; i < childCount; i++) {
                AccessibilityNodeInfo other = row.getChild(i);
                if (other != null && !Intrinsics.areEqual(other, cell) && pickedIn$default(this, other, 0, 2, null)) {
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    private final void openHomeForLook() {
        Intent it;
        if (openUrl(HOME_LINK)) {
            return;
        }
        String str = this.whatnotPackageSeen;
        if (str == null) {
            str = whatnotPackage(HOME_LINK);
        }
        if (str != null) {
            String pkg = str;
            Intent launchIntentForPackage = getPackageManager().getLaunchIntentForPackage(pkg);
            if (launchIntentForPackage == null || (it = launchIntentForPackage.addFlags(268435456)) == null) {
                return;
            }
            startActivity(it);
        }
    }

    private final long finishLook(String failed) {
        List hosts;
        boolean z;
        this.look = null;
        this.followedLookedAt = SystemClock.elapsedRealtime();
        if (this.lookFound.isEmpty() && (!this.lookGrid.isEmpty())) {
            logLine("Followed Hosts: no stream could be read after opening the first, so taking the " + this.lookGrid.size() + " live on the page");
        }
        List hosts2 = CollectionsKt.take(this.lookFound.isEmpty() ^ true ? CollectionsKt.toList(this.lookFound) : this.lookGrid, Streams.INSTANCE.getFollowedCount());
        if (failed != null && Streams.INSTANCE.getRotating()) {
            logLine("Could not read Followed Hosts - " + failed + ". Keeping the hosts found last time: " + CollectionsKt.joinToString(Streams.INSTANCE.getFollowed(), ", ", "", "", -1, "...", null));
        } else if (failed != null) {
            logLine("Could not read Followed Hosts - " + failed + ". Trying again in 2 minutes");
        } else if (hosts2.size() < 2) {
            Streams.INSTANCE.setFollowed(hosts2);
            logLine("Followed Hosts: " + (hosts2.isEmpty() ? "no host" : "only " + ((Object) hosts2.get(0))) + " live - looking again in 2 minutes");
        } else {
            List before = Streams.INSTANCE.getFollowed();
            Streams.INSTANCE.setFollowed(hosts2);
            List added = CollectionsKt.minus((Iterable) hosts2, (Iterable) CollectionsKt.toSet(before));
            String news = ((before.isEmpty() ^ true) && (added.isEmpty() ^ true)) ? " (new: " + CollectionsKt.joinToString(added, ", ", "", "", -1, "...", null) + ")" : "";
            logLine("Followed Hosts live: " + CollectionsKt.joinToString(hosts2, ", ", "", "", -1, "...", null) + news);
            this.route.forget();
            Iterable onPage = CollectionsKt.toList(this.lookGrid);
            List $this$filter$iv = hosts2;
            Collection destination$iv$iv = new ArrayList();
            for (Object element$iv$iv : $this$filter$iv) {
                String h = (String) element$iv$iv;
                Iterable $this$none$iv = onPage;
                if (($this$none$iv instanceof Collection) && ((Collection) $this$none$iv).isEmpty()) {
                    hosts = hosts2;
                    z = true;
                } else {
                    Iterator it = $this$none$iv.iterator();
                    while (true) {
                        if (!it.hasNext()) {
                            hosts = hosts2;
                            z = true;
                            break;
                        }
                        Object element$iv = it.next();
                        Iterator it2 = it;
                        String it3 = (String) element$iv;
                        hosts = hosts2;
                        if (StringsKt.equals(it3, h, true)) {
                            z = false;
                            break;
                        }
                        it = it2;
                        hosts2 = hosts;
                    }
                }
                if (z) {
                    destination$iv$iv.add(element$iv$iv);
                }
                hosts2 = hosts;
            }
            List others = (List) destination$iv$iv;
            if (this.lookPageWhole && (!others.isEmpty())) {
                this.route.notOnPage(others, SystemClock.elapsedRealtime());
                logLine("On the Followed Hosts page itself: " + CollectionsKt.joinToString(onPage, ", ", "", "", -1, "...", null) + ". The rest came after them in the streams and have no show on the page - opened from their profiles: " + CollectionsKt.joinToString(others, ", ", "", "", -1, "...", null));
            }
        }
        if (!Streams.INSTANCE.getRotating()) {
            return 1000L;
        }
        // Start in the mode the user chose. Without this the rotation kept its built-in default
        // (Original), logged "Started rotating ... in Original mode", and one tick later switched to
        // the saved mode with "Switched to ... mode by you" - a switch the user never made.
        this.rotation.setMode(BotState.INSTANCE.getMode());
        logLine(this.rotation.start(Streams.INSTANCE.getEntries(), new GiveawayAccessibilityService$finishLook$1(Streams.INSTANCE)));
        return 1000L;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Rect firstLiveTile$bounds(AccessibilityNodeInfo node) {
        Rect it = new Rect();
        node.getBoundsInScreen(it);
        return it;
    }

    private final AccessibilityNodeInfo firstLiveTile(AccessibilityNodeInfo root) {
        Comparator order = ComparisonsKt.compareBy(new Function1<AccessibilityNodeInfo, Comparable<?>>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$firstLiveTile$order$1
            @Override // kotlin.jvm.functions.Function1
            public final Comparable<?> invoke(AccessibilityNodeInfo it) {
                Rect firstLiveTile$bounds;
                Intrinsics.checkNotNullParameter(it, "it");
                firstLiveTile$bounds = GiveawayAccessibilityService.firstLiveTile$bounds(it);
                return Integer.valueOf(firstLiveTile$bounds.top / GiveawayAccessibilityService.this.sizePx(40));
            }
        }, new Function1<AccessibilityNodeInfo, Comparable<?>>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$firstLiveTile$order$2
            @Override // kotlin.jvm.functions.Function1
            public final Comparable<?> invoke(AccessibilityNodeInfo it) {
                Rect firstLiveTile$bounds;
                Intrinsics.checkNotNullParameter(it, "it");
                firstLiveTile$bounds = GiveawayAccessibilityService.firstLiveTile$bounds(it);
                return Integer.valueOf(firstLiveTile$bounds.left);
            }
        });
        AccessibilityNodeInfo it = labelled(root, "Followed Hosts");
        final int tabBottom = it != null ? firstLiveTile$bounds(it).bottom : 0;
        List live = new ArrayList();
        findNodes(root, live, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$firstLiveTile$1
            
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo node) {
                Rect firstLiveTile$bounds;
                Object $this$any$iv;
                Intrinsics.checkNotNullParameter(node, "node");
                boolean z = false;
                if (node.isVisibleToUser()) {
                    firstLiveTile$bounds = GiveawayAccessibilityService.firstLiveTile$bounds(node);
                    if (firstLiveTile$bounds.top > tabBottom) {
                        Iterable $this$any$iv2 = CollectionsKt.listOfNotNull(new CharSequence[]{node.getText(), node.getContentDescription()});
                        if (!($this$any$iv2 instanceof Collection) || !((Collection) $this$any$iv2).isEmpty()) {
                            Iterator it2 = $this$any$iv2.iterator();
                            while (true) {
                                if (it2.hasNext()) {
                                    Object element$iv = it2.next();
                                    CharSequence it3 = (CharSequence) element$iv;
                                    if (FollowedHosts.INSTANCE.hasLive(it3.toString())) {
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
                            z = true;
                        }
                    }
                }
                return Boolean.valueOf(z);
            }
        });
        AccessibilityNodeInfo it2 = (AccessibilityNodeInfo) CollectionsKt.minWithOrNull(live, order);
        if (it2 != null) {
            return it2;
        }
        final DisplayMetrics metrics = getResources().getDisplayMetrics();
        List named = new ArrayList();
        findNodes(root, named, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$firstLiveTile$3
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo it3) {
                Intrinsics.checkNotNullParameter(it3, "it");
                boolean z = false;
                if (it3.isVisibleToUser()) {
                    CharSequence text = it3.getText();
                    if (text == null) {
                        text = it3.getContentDescription();
                    }
                    if (!(text == null || StringsKt.isBlank(text))) {
                        z = true;
                    }
                }
                return Boolean.valueOf(z);
            }
        });
        List $this$map$iv = named;
        int $i$f$map = 0;
        Collection destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
        for (Object item$iv$iv : $this$map$iv) {
            AccessibilityNodeInfo node = (AccessibilityNodeInfo) item$iv$iv;
            Rect b = firstLiveTile$bounds(node);
            CharSequence text = node.getText();
            if (text == null) {
                text = node.getContentDescription();
            }
            String obj = text.toString();
            int i = b.left;
            List live2 = live;
            int i2 = b.top;

            int i3 = b.right;
            int $i$f$map2 = $i$f$map;
            int $i$f$map3 = b.bottom;
            destination$iv$iv.add(new FollowedHosts.Label(obj, i, i2, i3, $i$f$map3));
            live = live2;
            $i$f$map = $i$f$map2;
        }
        List marks = (List) destination$iv$iv;
        Iterable $this$map$iv3 = FollowedHosts.INSTANCE.liveMarks(marks, metrics.widthPixels, metrics.heightPixels);
        Collection destination$iv$iv2 = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv3, 10));
        for (Object item$iv$iv2 : $this$map$iv3) {
            destination$iv$iv2.add(named.get(((Number) item$iv$iv2).intValue()));
        }
        Iterable $this$filter$iv = (List) destination$iv$iv2;
        Collection destination$iv$iv3 = new ArrayList();
        for (Object element$iv$iv : $this$filter$iv) {
            List marks2 = marks;
            if (firstLiveTile$bounds((AccessibilityNodeInfo) element$iv$iv).top > tabBottom) {
                destination$iv$iv3.add(element$iv$iv);
            }
            marks = marks2;
        }
        AccessibilityNodeInfo it3 = (AccessibilityNodeInfo) CollectionsKt.minWithOrNull((List) destination$iv$iv3, order);
        if (it3 != null) {
            return it3;
        }
        List cards = new ArrayList();
        findNodes(root, cards, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$firstLiveTile$7
            
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo node2) {
                Rect b2;
                Intrinsics.checkNotNullParameter(node2, "node");
                b2 = GiveawayAccessibilityService.firstLiveTile$bounds(node2);
                return Boolean.valueOf(node2.isVisibleToUser() && node2.isClickable() && b2.top > tabBottom && b2.width() >= (metrics.widthPixels * 3) / 10 && b2.height() >= metrics.heightPixels / 5);
            }
        });
        return (AccessibilityNodeInfo) CollectionsKt.minWithOrNull(cards, order);
    }

    private final List<FollowedHosts.Label> screenLabels(AccessibilityNodeInfo root) {
        List nodes = new ArrayList();
        findNodes(root, nodes, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$screenLabels$1
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo node) {
                Intrinsics.checkNotNullParameter(node, "node");
                boolean z = false;
                if (node.isVisibleToUser()) {
                    CharSequence text = node.getText();
                    if (text == null) {
                        text = node.getContentDescription();
                    }
                    if (!(text == null || StringsKt.isBlank(text))) {
                        z = true;
                    }
                }
                return Boolean.valueOf(z);
            }
        });
        List $this$map$iv = nodes;
        Collection destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
        for (Object item$iv$iv : $this$map$iv) {
            AccessibilityNodeInfo node = (AccessibilityNodeInfo) item$iv$iv;
            Rect b = new Rect();
            node.getBoundsInScreen(b);
            CharSequence text = node.getText();
            if (text == null) {
                text = node.getContentDescription();
            }
            destination$iv$iv.add(new FollowedHosts.Label(text.toString(), b.left, b.top, b.right, b.bottom));
            nodes = nodes;
            $this$map$iv = $this$map$iv;
        }
        return (List) destination$iv$iv;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final AccessibilityNodeInfo labelled(AccessibilityNodeInfo root, final String name) {
        List found = new ArrayList();
        findNodes(root, found, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$labelled$1
            
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo node) {
                Object $this$any$iv;
                Intrinsics.checkNotNullParameter(node, "node");
                boolean z = false;
                if (node.isVisibleToUser()) {
                    Iterable $this$any$iv2 = CollectionsKt.listOfNotNull(new CharSequence[]{node.getText(), node.getContentDescription()});
                    String str = name;
                    if (!($this$any$iv2 instanceof Collection) || !((Collection) $this$any$iv2).isEmpty()) {
                        Iterator it = $this$any$iv2.iterator();
                        while (true) {
                            if (it.hasNext()) {
                                Object element$iv = it.next();
                                CharSequence it2 = (CharSequence) element$iv;
                                if (StringsKt.equals(StringsKt.trim((CharSequence) it2.toString()).toString(), str, true)) {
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
                        z = true;
                    }
                }
                return Boolean.valueOf(z);
            }
        });
        return (AccessibilityNodeInfo) CollectionsKt.firstOrNull(found);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void clickNode(AccessibilityNodeInfo node, String label) {
        AccessibilityNodeInfo current = node;
        for (int level = 0; current != null && level <= 6; level++) {
            if (current.isVisibleToUser() && current.isEnabled() && current.isClickable() && current.performAction(16)) {
                logLine("Pressed '" + label + "'");
                return;
            }
            current = current.getParent();
        }
        Rect bounds = new Rect();
        node.getBoundsInScreen(bounds);
        tapAt(bounds.centerX(), bounds.centerY(), label);
    }

    private final void swipeToNextStream(AccessibilityNodeInfo root, int way) {
        Float valueOf;
        float f;
        Object maxElem$iv;
        if (way == 0) {
            List scrollables = new ArrayList();
            findNodes(root, scrollables, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$swipeToNextStream$1
                @Override // kotlin.jvm.functions.Function1
                public final Boolean invoke(AccessibilityNodeInfo it) {
                    Intrinsics.checkNotNullParameter(it, "it");
                    return Boolean.valueOf(it.isVisibleToUser() && it.isScrollable());
                }
            });
            List $this$maxByOrNull$iv = scrollables;
            Iterator iterator$iv = $this$maxByOrNull$iv.iterator();
            if (iterator$iv.hasNext()) {
                maxElem$iv = iterator$iv.next();
                if (iterator$iv.hasNext()) {
                    AccessibilityNodeInfo node = (AccessibilityNodeInfo) maxElem$iv;
                    Rect it = new Rect();
                    node.getBoundsInScreen(it);
                    int maxValue$iv = it.width() * it.height();
                    do {
                        Object e$iv = iterator$iv.next();
                        AccessibilityNodeInfo node2 = (AccessibilityNodeInfo) e$iv;
                        Rect it2 = new Rect();
                        node2.getBoundsInScreen(it2);
                        int v$iv = it2.width() * it2.height();
                        if (maxValue$iv < v$iv) {
                            maxElem$iv = e$iv;
                            maxValue$iv = v$iv;
                        }
                    } while (iterator$iv.hasNext());
                }
            } else {
                maxElem$iv = null;
            }
            AccessibilityNodeInfo feed = (AccessibilityNodeInfo) maxElem$iv;
            if (feed != null && feed.performAction(4096)) {
                return;
            }
        }
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        float x = metrics.widthPixels * (way == 2 ? 0.5f : 0.85f);
        if (way == 2) {
            valueOf = Float.valueOf(0.5f);
            f = 0.1f;
        } else {
            valueOf = Float.valueOf(CARD_PANEL_FRACTION);
            f = 0.2f;
        }
        Pair pair = TuplesKt.to(valueOf, Float.valueOf(f));
        float from = ((Number) pair.component1()).floatValue();
        float to = ((Number) pair.component2()).floatValue();
        Path $this$swipeToNextStream_u24lambda_u2456 = new Path();
        $this$swipeToNextStream_u24lambda_u2456.moveTo(x, metrics.heightPixels * from);
        $this$swipeToNextStream_u24lambda_u2456.lineTo(x, metrics.heightPixels * to);
        GestureDescription gesture = new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription($this$swipeToNextStream_u24lambda_u2456, 0L, 300L)).build();
        if (botGesture(gesture, null)) {
            return;
        }
        logLine("A scroll was refused by dispatchGesture");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void startSequence() {
        BotState.setPhase$default(BotState.INSTANCE, BotState.Phase.ENTERING, null, 2, null);
        this.openAttempts = 0;
        this.enteredThisRun = false;
        this.entryFailed = false;
        this.entryTaps = 0;
        this.lastTapAt = 0L;
        this.lastAfterTap = null;
        this.entryUnverified = false;
        this.firstTitle = null;
        this.firstTitleAt = 0L;
        this.lastEntryState = EntryState.UNKNOWN;
        AccessibilityNodeInfo it = getRootInActiveWindow();
        this.lookBeforeOpen = it != null ? badgeLook(it) : null;
        logLine("Giveaway badge seen, starting sequence");
        this.handler.postDelayed(new Runnable() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                GiveawayAccessibilityService.startSequence$lambda$58(GiveawayAccessibilityService.this);
            }
        }, 150L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startSequence$lambda$58(GiveawayAccessibilityService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.openStep();
    }

    private final void openStep() {
        if (stillRunning()) {
            this.openAttempts++;
            AccessibilityNodeInfo root = getRootInActiveWindow();
            boolean clicked = root != null && clickBadge(root);
            if (!clicked) {
                if (root != null && hasChatBox(root)) {
                    logLine("No clickable badge node, falling back to the coordinate");
                    tapAt(Calibration.Target.OPEN, "open card (attempt " + this.openAttempts + ")");
                } else {
                    logLine("No badge to tap and not on the stream, not tapping blind");
                }
            }
            this.cardWaitStarted = SystemClock.elapsedRealtime();
            this.cardReads = 0;
            this.handler.postDelayed(new Runnable() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$$ExternalSyntheticLambda8
                @Override // java.lang.Runnable
                public final void run() {
                    GiveawayAccessibilityService.openStep$lambda$59(GiveawayAccessibilityService.this);
                }
            }, 150L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void openStep$lambda$59(GiveawayAccessibilityService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.awaitCard();
    }

    private final void awaitCard() {
        if (stillRunning()) {
            long waited = SystemClock.elapsedRealtime() - this.cardWaitStarted;
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root != null && isCardOpen(root)) {
                logLine("Card open after " + waited + "ms");
                if (this.cardProbes < 4) {
                    this.cardProbes++;
                    probeScreen(root, "giveaway card open, look " + this.cardProbes + " of 4");
                }
                this.handler.postDelayed(new Runnable() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        GiveawayAccessibilityService.awaitCard$lambda$60(GiveawayAccessibilityService.this);
                    }
                }, 300L);
                return;
            }
            if (root != null && waited >= 600 && isInfoPage(root) && !hasChatBox(root)) {
                logLine("The badge opened the giveaway's item page, not the entry card - it can't be entered from the stream, going Back and moving on");
                botBack();
                this.handler.postDelayed(() -> {
                    if (stillRunning()) {
                        endSequence$default(this, false, 10000L, "can't be entered", true, false, false, 48, null);
                        this.rotation.markCantEnter();
                    }
                }, 900L);
                return;
            }
            if (waited >= 5000) {
                if (this.openAttempts < 2) {
                    logLine("No card after " + waited + "ms, tapping the badge again");
                    openStep();
                    return;
                }
                logLine("No card after " + this.openAttempts + " attempts, abandoning this sequence");
                if (root != null) {
                    dumpScreen(root, "card never opened");
                }
                endSequence$default(this, false, 10000L, "no card", true, false, false, 48, null);
                return;
            }
            this.handler.postDelayed(new Runnable() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    GiveawayAccessibilityService.awaitCard$lambda$62(GiveawayAccessibilityService.this);
                }
            }, 150L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void awaitCard$lambda$60(GiveawayAccessibilityService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.enterStep();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void awaitCard$lambda$62(GiveawayAccessibilityService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.awaitCard();
    }

    private final void enterStep() {
        String title;
        EntryTarget target;
        String str;
        if (stillRunning()) {
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root == null || (title = cardTitle(root)) == null) {
                title = "title unknown";
            }
            if (root == null || (target = entryTarget(root)) == null) {
                target = new EntryTarget(EntryState.UNKNOWN, null, null, 4, null);
            }
            EntryState state = target.getState();
            if (state == EntryState.UNKNOWN) {
                this.cardReads++;
                if (this.cardReads < 20) {
                    this.handler.postDelayed(new Runnable() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$$ExternalSyntheticLambda5
                        @Override // java.lang.Runnable
                        public final void run() {
                            GiveawayAccessibilityService.enterStep$lambda$65(GiveawayAccessibilityService.this);
                        }
                    }, 250L);
                    return;
                }
            }
            this.lastEntryState = state;
            if (this.firstTitle == null && root != null) {
                this.firstTitle = cardTitle(root);
                this.firstTitleAt = SystemClock.elapsedRealtime();
            }
            if (state == EntryState.LIVE) {
                learnBadgeLook(false, this.lookBeforeOpen);
            }
            if (state == EntryState.SPENT) {
                learnBadgeLook(true, this.lookBeforeOpen);
            }
            switch (WhenMappings.$EnumSwitchMapping$4[state.ordinal()]) {
                case 1:
                    if (root == null || (str = cardTexts(root)) == null) {
                        str = "nothing readable";
                    }
                    logLine("Card is open but has no entry button, not tapping. On the card: " + str);
                    if (root != null) {
                        dumpScreen(root, "no entry button on the card");
                    }
                    this.enteredThisRun = false;
                    if (root != null && !hasChatBox(root) && isInfoPage(root)) {
                        logLine("That was the giveaway's info page, not its card - pressing Back");
                        performGlobalAction(1);
                        this.handler.postDelayed(new Runnable() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$$ExternalSyntheticLambda6
                            @Override // java.lang.Runnable
                            public final void run() {
                                GiveawayAccessibilityService.enterStep$lambda$68(GiveawayAccessibilityService.this);
                            }
                        }, 1000L);
                        break;
                    } else {
                        dismissStep$default(this, null, 1, null);
                        break;
                    }
                case 2:
                    logLine("Already in '" + title + "' - the card says you're in, skipping the tap");
                    this.enteredThisRun = false;
                    dismissStep$default(this, null, 1, null);
                    break;
                case 3:
                    tapEnter(target, title);
                    this.handler.postDelayed(new Runnable() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$$ExternalSyntheticLambda7
                        @Override // java.lang.Runnable
                        public final void run() {
                            GiveawayAccessibilityService.enterStep$lambda$69(GiveawayAccessibilityService.this);
                        }
                    }, 250L);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void enterStep$lambda$65(GiveawayAccessibilityService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.enterStep();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void enterStep$lambda$68(GiveawayAccessibilityService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        dismissStep$default(this$0, null, 1, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void enterStep$lambda$69(GiveawayAccessibilityService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.afterTapStep();
    }

    private final void tapEnter(EntryTarget target, String title) {
        AccessibilityNodeInfo button = target.getButton();
        Rect buttonBounds = new Rect();
        if (button != null) {
            button.getBoundsInScreen(buttonBounds);
        }
        this.entryTaps++;
        this.lastTapAt = SystemClock.elapsedRealtime();
        this.lastAfterTap = null;
        boolean clicked = button != null && button.performAction(16);
        Rect label = target.getLabelBounds();
        if (clicked) {
            logLine("Tapped Enter on '" + title + "' via ACTION_CLICK on button " + buttonBounds);
        } else if (label != null && !label.isEmpty()) {
            logLine("No pressable button around Enter on '" + title + "', tapping the label " + label);
            tapAt(label.centerX(), label.centerY(), "enter giveaway (label)");
        } else {
            logLine("Button click failed on '" + title + "', falling back to the coordinate");
            tapAt(Calibration.Target.ENTER, "enter giveaway");
        }
        this.enteredThisRun = true;
    }

    private final void afterTapStep() {
        AfterTap seen;
        if (stillRunning()) {
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root == null || (seen = cardAfterTap(root)) == null) {
                seen = AfterTap.OPEN;
            }
            boolean twice = seen == this.lastAfterTap;
            this.lastAfterTap = seen;
            long sinceTap = SystemClock.elapsedRealtime() - this.lastTapAt;
            if (seen == AfterTap.CLOSED && (twice || sinceTap >= 5000)) {
                logLine("Entered: the card closed itself after the tap");
                incrementGiveawayCount();
                dismissStep(false);
            } else if (seen == AfterTap.IN && (twice || sinceTap >= 5000)) {
                logLine("Entered: the card says you're in");
                incrementGiveawayCount();
                dismissStep$default(this, null, 1, null);
            } else if (sinceTap >= FollowedRoute.BACK_WAIT_MS && seen != AfterTap.CLOSED && seen != AfterTap.IN) {
                tapDidNotTake(root);
            } else {
                this.handler.postDelayed(new Runnable() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        GiveawayAccessibilityService.afterTapStep$lambda$71(GiveawayAccessibilityService.this);
                    }
                }, 250L);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void afterTapStep$lambda$71(GiveawayAccessibilityService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.afterTapStep();
    }

    private final void tapDidNotTake(AccessibilityNodeInfo root) {
        EntryTarget target = root != null ? entryTarget(root) : null;
        if ((target != null ? target.getState() : null) == EntryState.LIVE && this.entryTaps < 2) {
            logLine("Entry did not take: the card still offers it - tapping Enter again");
            String cardTitle = cardTitle(root);
            if (cardTitle == null) {
                cardTitle = "title unknown";
            }
            tapEnter(target, cardTitle);
            this.handler.postDelayed(new Runnable() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    GiveawayAccessibilityService.tapDidNotTake$lambda$73(GiveawayAccessibilityService.this);
                }
            }, 250L);
            return;
        }
        EntryState state = target != null ? target.getState() : null;
        switch (state == null ? -1 : WhenMappings.$EnumSwitchMapping$4[state.ordinal()]) {
            case 2:
                logLine("Entered: the card says you're in");
                incrementGiveawayCount();
                break;
            case 3:
                logLine("Entry did not take after " + this.entryTaps + " taps: the card still offers it");
                this.enteredThisRun = false;
                this.entryFailed = true;
                break;
            default:
                countUnverified("it shows neither Enter nor you're in");
                break;
        }
        dismissStep$default(this, null, 1, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void tapDidNotTake$lambda$73(GiveawayAccessibilityService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.afterTapStep();
    }

    private final void countUnverified(String why) {
        logLine("Could not read the entry off the card (" + why + ") - counting it, and looking at the card on the next visit");
        this.entryUnverified = true;
        incrementGiveawayCount();
    }

    private final GiveawayAccessibilityService.AfterTap cardAfterTap(AccessibilityNodeInfo var1) {
       BooleanRef var2 = new BooleanRef();
       BooleanRef var4 = new BooleanRef();
       BooleanRef var3 = new BooleanRef();
       this.findNodes(var1, new ArrayList<>(), new GiveawayAccessibilityService$cardAfterTap$1(this, var2, var4, var3));
       GiveawayAccessibilityService.AfterTap var5;
       if (var2.element) {
          var5 = GiveawayAccessibilityService.AfterTap.IN;
       } else if (var4.element) {
          var5 = GiveawayAccessibilityService.AfterTap.ENTER;
       } else if (var3.element) {
          var5 = GiveawayAccessibilityService.AfterTap.OPEN;
       } else {
          var5 = GiveawayAccessibilityService.AfterTap.CLOSED;
       }

       return var5;
    }

    static /* synthetic */ void dismissStep$default(GiveawayAccessibilityService giveawayAccessibilityService, Boolean bool, int i, Object obj) {
        if ((i & 1) != 0) {
            bool = null;
        }
        giveawayAccessibilityService.dismissStep(bool);
    }

    private final void dismissStep(Boolean cardOpen) {
        boolean open;
        String reason;
        if (stillRunning()) {
            if (cardOpen != null) {
                open = cardOpen.booleanValue();
            } else {
                AccessibilityNodeInfo it = getRootInActiveWindow();
                Boolean valueOf = it != null ? Boolean.valueOf(isCardOpen(it)) : null;
                open = valueOf != null ? valueOf.booleanValue() : false;
            }
            if (open) {
                dismissCard();
            } else if (cardOpen == null) {
                logLine("Card is not open, skipping the collapse tap");
            }
            boolean inGiveaway = this.enteredThisRun || this.lastEntryState == EntryState.SPENT;
            long wait = this.entryFailed ? 10000L : Rotation.LATE_SHOW_RECHECK_MS;
            if (this.enteredThisRun) {
                reason = "entered";
            } else if (this.entryFailed) {
                reason = "entry did not take";
            } else {
                reason = this.lastEntryState == EntryState.SPENT ? "already in" : "card unreadable";
            }
            endSequence$default(this, inGiveaway, wait, reason, false, false, false, 56, null);
        }
    }

    private final void dismissCard() {
        Object $this$any$iv;
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null || !clickClose(root)) {
            Point point = Calibration.INSTANCE.point(Calibration.Target.DISMISS);
            String label = root != null ? nodeLabelAt(root, point.x, point.y) : null;
            if (label != null) {
                Iterable $this$any$iv2 = UNSAFE_DISMISS_LABELS;
                if (!($this$any$iv2 instanceof Collection) || !((Collection) $this$any$iv2).isEmpty()) {
                    Iterator it = $this$any$iv2.iterator();
                    while (true) {
                        if (it.hasNext()) {
                            Object element$iv = it.next();
                            if (StringsKt.equals(label, (String) element$iv, true)) {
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
                    logLine("No Close node and the coordinate is on '" + label + "', leaving it alone");
                    return;
                }
            }
            AccessibilityNodeInfo it2 = getRootInActiveWindow();
            if (it2 != null && isCardOpen(it2)) {
                int w = getResources().getDisplayMetrics().widthPixels;
                int h = getResources().getDisplayMetrics().heightPixels;
                if (point.x < 0 || point.y < 0 || point.x >= w || point.y >= h) {
                    logLine("No Close node and the saved dismiss spot (" + point.x + "," + point.y + ") is off this " + w + "x" + h + " screen - leaving the card open, it closes when the bot moves on");
                    return;
                }
                logLine("No Close node, falling back to the collapse coordinate");
                tapAt(Calibration.Target.DISMISS, "dismiss card");
            }
        }
    }

    static /* synthetic */ void endSequence$default(GiveawayAccessibilityService giveawayAccessibilityService, boolean z, long j, String str, boolean z2, boolean z3, boolean z4, int i, Object obj) {
        giveawayAccessibilityService.endSequence(z, j, str, (i & 8) != 0 ? false : z2, (i & 16) != 0 ? !z : z3, (i & 32) != 0 ? false : z4);
    }

    private final void endSequence(boolean inGiveaway, long singleStreamWait, String reason, boolean failed, boolean blocked, boolean interrupted) {
        CardState card;
        if (!Streams.INSTANCE.getRotating()) {
            beginCooldown(singleStreamWait, reason);
            return;
        }
        switch (WhenMappings.$EnumSwitchMapping$4[this.lastEntryState.ordinal()]) {
            case 1:
                card = CardState.UNKNOWN;
                break;
            case 2:
                card = CardState.SPENT;
                break;
            case 3:
                card = CardState.LIVE;
                break;
            default:
                throw new NoWhenBranchMatchedException();
        }
        this.rotation.entryFinished(new EntryResult(inGiveaway, card, failed, interrupted, blocked, this.entryFailed, this.entryUnverified, this.firstTitle, this.firstTitleAt), SystemClock.elapsedRealtime());
        logLine("Sequence finished (" + reason + "), back to rotation");
        BotState.setPhase$default(BotState.INSTANCE, BotState.Phase.WATCHING, null, 2, null);
    }

    private final boolean stillRunning() {
        CharSequence packageName;
        if (!this.isScanning || !BotState.INSTANCE.isActive() || BotState.INSTANCE.getPhase() != BotState.Phase.ENTERING) {
            logLine("Sequence abandoned, bot no longer running");
            return false;
        }
        AccessibilityNodeInfo rootInActiveWindow = getRootInActiveWindow();
        String pkg = (rootInActiveWindow == null || (packageName = rootInActiveWindow.getPackageName()) == null) ? null : packageName.toString();
        if (pkg != null && isWhatnotPackage(pkg) && !whatnotInMiniPlayer()) {
            return true;
        }
        logLine(whatnotInMiniPlayer() ? "Sequence abandoned, Whatnot went to the mini player" : "Sequence abandoned, foreground is '" + pkg + "' not Whatnot");
        endSequence(false, 10000L, "left the stream", true, false, true);
        return false;
    }

    private final boolean clickBadge(AccessibilityNodeInfo root) {
        List badges = new ArrayList();
        findNodes(root, badges, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$clickBadge$1
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo it) {
                boolean isGiveawayBadge;
                Intrinsics.checkNotNullParameter(it, "it");
                isGiveawayBadge = GiveawayAccessibilityService.this.isGiveawayBadge(it);
                return Boolean.valueOf(isGiveawayBadge);
            }
        });
        for (AccessibilityNodeInfo badge : (Iterable<AccessibilityNodeInfo>) badges) {
            AccessibilityNodeInfo accessibilityNodeInfo = badge;
            for (int level = 0; accessibilityNodeInfo != null && level <= 4; level++) {
                Rect bounds = new Rect();
                accessibilityNodeInfo.getBoundsInScreen(bounds);
                boolean small = bounds.width() < getResources().getDisplayMetrics().widthPixels / 2;
                if (accessibilityNodeInfo.isVisibleToUser() && accessibilityNodeInfo.isEnabled() && accessibilityNodeInfo.isClickable() && small && accessibilityNodeInfo.performAction(16)) {
                    logLine("Opened card via ACTION_CLICK on badge " + bounds + " (attempt " + this.openAttempts + ")");
                    return true;
                }
                accessibilityNodeInfo = accessibilityNodeInfo.getParent();
            }
        }
        return false;
    }

    private final boolean clickClose(AccessibilityNodeInfo var1) {
       List var2 = new ArrayList();
       this.findNodes(var1, var2, new GiveawayAccessibilityService$clickClose$1(this));
       AccessibilityNodeInfo hit = (AccessibilityNodeInfo) CollectionsKt.firstOrNull(var2);
       if (hit != null) {
          if (!hit.performAction(16)) {
             return false;
          }
          this.logLine("Closed the card via its Close control");
          return true;
       }
       // No node labelled "Close". Some giveaway cards (e.g. the Whatnot Gift Card layout) render
       // the close control as an unlabelled Button in the same spot. Fall back to geometry: a
       // small clickable node in the card's top-right corner, where the X sits on every layout
       // seen. The width guard rejects the full-width promo banner; the top band (below ~0.085 and
       // above ~0.22 of the screen) rejects the stream's own "Leave" button higher up.
       final int w = getResources().getDisplayMetrics().widthPixels;
       final int h = getResources().getDisplayMetrics().heightPixels;
       List corner = new ArrayList();
       this.findNodes(var1, corner, new Function1<AccessibilityNodeInfo, Boolean>() {
          @Override
          public final Boolean invoke(AccessibilityNodeInfo node) {
             if (!node.isVisibleToUser() || !node.isClickable()) {
                return false;
             }
             Rect b = new Rect();
             node.getBoundsInScreen(b);
             boolean ok = ((float) b.centerX()) > ((float) w) * 0.82f
                && ((float) b.top) > ((float) h) * 0.085f
                && ((float) b.top) < ((float) h) * 0.22f
                && ((float) (b.right - b.left)) < ((float) w) * 0.25f;
             return Boolean.valueOf(ok);
          }
       });
       AccessibilityNodeInfo cornerHit = (AccessibilityNodeInfo) CollectionsKt.firstOrNull(corner);
       if (cornerHit == null || !cornerHit.performAction(16)) {
          return false;
       }
       this.logLine("Closed the card via its corner X (no 'Close' label on this card)");
       return true;
    }

    private final boolean clickContinueInApp(AccessibilityNodeInfo root) {
        List found = new ArrayList();
        findNodes(root, found, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$clickContinueInApp$1
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo node) {
                String obj;
                String obj2;
                Intrinsics.checkNotNullParameter(node, "node");
                boolean z = false;
                if (node.isVisibleToUser()) {
                    CharSequence text = node.getText();
                    if (text == null) {
                        text = node.getContentDescription();
                    }
                    if ((text == null || (obj = text.toString()) == null || (obj2 = StringsKt.trim((CharSequence) obj).toString()) == null || !StringsKt.equals(obj2, "Continue in app", true)) ? false : true) {
                        z = true;
                    }
                }
                return Boolean.valueOf(z);
            }
        });
        AccessibilityNodeInfo node = (AccessibilityNodeInfo) CollectionsKt.firstOrNull(found);
        if (node == null) {
            return false;
        }
        for (int level = 0; node != null && level <= 4; level++) {
            if (node.isClickable() && node.performAction(16)) {
                logLine("The link opened in a browser - pressed its Continue in app");
                return true;
            }
            node = node.getParent();
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void closeEndedPopup(AccessibilityNodeInfo root) {
        List found = new ArrayList();
        findNodes(root, found, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$closeEndedPopup$1
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo node) {
                boolean z;
                String obj;
                Intrinsics.checkNotNullParameter(node, "node");
                if (node.isVisibleToUser()) {
                    CharSequence text = node.getText();
                    if (Intrinsics.areEqual((text == null || (obj = text.toString()) == null) ? null : StringsKt.trim((CharSequence) obj).toString(), "OK")) {
                        z = true;
                        return Boolean.valueOf(z);
                    }
                }
                z = false;
                return Boolean.valueOf(z);
            }
        });
        for (AccessibilityNodeInfo ok : (Iterable<AccessibilityNodeInfo>) found) {
            AccessibilityNodeInfo node = ok;
            for (int level = 0; node != null && level <= 4; level++) {
                if (node.isClickable() && node.performAction(16)) {
                    logLine("Closed the 'This show has ended' pop-up");
                    return;
                }
                node = node.getParent();
            }
        }
    }

    /** Time for the floating board to start letting touches through before a gesture lands. */
    private static final long BOARD_CLEAR_MS = 120;

    /** Dispatches a tap or swipe of the bot's, with the floating board out of its way. */
    private boolean botGesture(final GestureDescription gesture, final AccessibilityService.GestureResultCallback callback) {
        OverlayService.letBotTouchThrough(BOARD_CLEAR_MS + gesture.getStroke(0).getDuration());
        this.handler.postDelayed(() -> {
            if (!dispatchGesture(gesture, callback, null)) {
                logLine("A tap or swipe was refused by dispatchGesture");
            }
        }, BOARD_CLEAR_MS);
        return true;
    }

    private final void tapAt(Calibration.Target target, String label) {
        Point point = Calibration.INSTANCE.point(target);
        tapAt(point.x, point.y, label);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void tapAt(int x, int y, final String label) {
        String over;
        AccessibilityNodeInfo it = getRootInActiveWindow();
        if (it == null || (over = nodeLabelAt(it, x, y)) == null) {
            over = "nothing named";
        }
        logLine("Tap '" + label + "' at (" + x + ", " + y + ") over: " + over);
        Path $this$tapAt_u24lambda_u2480 = new Path();
        $this$tapAt_u24lambda_u2480.moveTo(x, y);
        GestureDescription gesture = new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription($this$tapAt_u24lambda_u2480, 0L, TAP_DURATION_MS)).build();
        if (!botGesture(gesture, new AccessibilityService.GestureResultCallback() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$tapAt$callback$1
            @Override // android.accessibilityservice.AccessibilityService.GestureResultCallback
            public void onCancelled(GestureDescription gestureDescription) {
                GiveawayAccessibilityService.this.logLine("Tap '" + label + "' was cancelled by the system");
            }
        })) {
            logLine("Tap '" + label + "' was refused by dispatchGesture");
        }
    }

    final boolean isCardOpen(AccessibilityNodeInfo var1) {
       List var2 = new ArrayList();
       this.findNodes(var1, var2, new GiveawayAccessibilityService$isCardOpen$1(this));
       return var2.isEmpty() ^ true;
    }

    private final GiveawayAccessibilityService.EntryTarget entryTarget(AccessibilityNodeInfo var1) {
       List var3 = new ArrayList();
       this.findNodes(var1, var3, new GiveawayAccessibilityService$entryTarget$1(this));
       List var4 = new ArrayList();
       this.findNodes(var1, var4, new GiveawayAccessibilityService$entryTarget$2(this));
       if (var4.isEmpty() ^ true) {
          return new GiveawayAccessibilityService.EntryTarget(GiveawayAccessibilityService.EntryState.SPENT, null, null, 4, null);
       } else if (var3.isEmpty()) {
          return new GiveawayAccessibilityService.EntryTarget(GiveawayAccessibilityService.EntryState.UNKNOWN, null, null, 4, null);
       } else {
          for (AccessibilityNodeInfo var7 : (Iterable<AccessibilityNodeInfo>) var3) {
             Rect var12 = new Rect();
             var7.getBoundsInScreen(var12);

             for (int var2 = 0; var7 != null && var2 <= 4; var2++) {
                if (var7.isVisibleToUser() && var7.isEnabled() && var7.isClickable()) {
                   Rect var6 = new Rect();
                   var7.getBoundsInScreen(var6);
                   if (var12.height() <= 0 || (float)var6.height() <= (float)var12.height() * 4.0F) {
                      return new GiveawayAccessibilityService.EntryTarget(GiveawayAccessibilityService.EntryState.LIVE, var7, null, 4, null);
                   }
                }

                var7 = var7.getParent();
             }
          }

          Object var8;
          Iterator var10 = var3.iterator();

          do {
             if (!var10.hasNext()) {
                var8 = null;
                break;
             }

             var8 = var10.next();
          } while (!this.inTopPanel((AccessibilityNodeInfo)var8));

          AccessibilityNodeInfo var13 = (AccessibilityNodeInfo)var8;
          if (var13 == null) {
             return new GiveawayAccessibilityService.EntryTarget(GiveawayAccessibilityService.EntryState.UNKNOWN, null, null, 4, null);
          } else {
             GiveawayAccessibilityService.EntryState var11 = GiveawayAccessibilityService.EntryState.LIVE;
             Rect var9 = new Rect();
             var13.getBoundsInScreen(var9);
             Unit var14 = Unit.INSTANCE;
             return new GiveawayAccessibilityService.EntryTarget(var11, null, var9);
          }
       }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean isEnterLabel(String label) {
        Object $this$any$iv;
        if (label.length() == 0) {
            return false;
        }
        Iterable $this$any$iv2 = ENTER_LABELS;
        if (!($this$any$iv2 instanceof Collection) || !((Collection) $this$any$iv2).isEmpty()) {
            Iterator it = $this$any$iv2.iterator();
            while (true) {
                if (it.hasNext()) {
                    Object element$iv = it.next();
                    String it2 = (String) element$iv;
                    if (StringsKt.equals(label, it2, true)) {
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
            return true;
        }
        return label.length() <= 32 && ENTER_WORD.containsMatchIn(label) && !NOT_AN_ENTRY.containsMatchIn(label);
    }

    private final String cardTitle(AccessibilityNodeInfo root) {
        Object it$iv$iv;
        String obj;
        List found = new ArrayList();
        findNodes(root, found, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$cardTitle$1
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo node) {
                CharSequence text;
                String obj2;
                String text2;
                Iterable iterable;
                Object $this$any$iv;
                Intrinsics.checkNotNullParameter(node, "node");
                boolean z = false;
                if (!node.isVisibleToUser() || (text = node.getText()) == null || (obj2 = text.toString()) == null || (text2 = StringsKt.trim((CharSequence) obj2).toString()) == null || text2.length() < 8) {
                    return false;
                }
                iterable = GiveawayAccessibilityService.TITLE_EXCLUSIONS;
                Iterable $this$any$iv2 = iterable;
                if (!($this$any$iv2 instanceof Collection) || !((Collection) $this$any$iv2).isEmpty()) {
                    Iterator it = $this$any$iv2.iterator();
                    while (true) {
                        if (it.hasNext()) {
                            Object element$iv = it.next();
                            String it2 = (String) element$iv;
                            if (StringsKt.equals(text2, it2, true)) {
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
                    return false;
                }
                Rect bounds = new Rect();
                node.getBoundsInScreen(bounds);
                if (bounds.top >= GiveawayAccessibilityService.this.topPx(150) && bounds.bottom <= GiveawayAccessibilityService.this.topPx(310)) {
                    z = true;
                }
                return Boolean.valueOf(z);
            }
        });
        List $this$mapNotNull$iv = found;
        Collection destination$iv$iv = new ArrayList();
        Iterator it = $this$mapNotNull$iv.iterator();
        while (true) {
            it$iv$iv = null;
            if (!it.hasNext()) {
                break;
            }
            Object element$iv$iv$iv = it.next();
            AccessibilityNodeInfo it2 = (AccessibilityNodeInfo) element$iv$iv$iv;
            CharSequence text = it2.getText();
            if (text != null && (obj = text.toString()) != null) {
                it$iv$iv = StringsKt.trim((CharSequence) obj).toString();
            }
            if (it$iv$iv != null) {
                destination$iv$iv.add(it$iv$iv);
            }
        }
        Iterable $this$maxByOrNull$iv = (List) destination$iv$iv;
        Iterator iterator$iv = $this$maxByOrNull$iv.iterator();
        if (iterator$iv.hasNext()) {
            it$iv$iv = iterator$iv.next();
            if (iterator$iv.hasNext()) {
                String it3 = (String) it$iv$iv;
                int maxValue$iv = it3.length();
                do {
                    Object e$iv = iterator$iv.next();
                    String it4 = (String) e$iv;
                    int v$iv = it4.length();
                    if (maxValue$iv < v$iv) {
                        maxValue$iv = v$iv;
                        it$iv$iv = e$iv;
                    }
                } while (iterator$iv.hasNext());
            }
        }
        if (it$iv$iv == null) {
            // Nothing in the usual title band. Some layouts (e.g. the Whatnot Gift Card card) sit a
            // promo banner on top and push the title far down. Fall back to anchoring on the card's
            // "Giveaway" badge, which is always directly below the title.
            return cardTitleAboveGiveaway(root);
        }
        return (String) it$iv$iv;
    }

    /** The title read as the longest text just above the card's "Giveaway" badge, wherever it sits. */
    private final String cardTitleAboveGiveaway(AccessibilityNodeInfo root) {
        List anchors = new ArrayList();
        findNodes(root, anchors, new Function1<AccessibilityNodeInfo, Boolean>() {
            @Override
            public final Boolean invoke(AccessibilityNodeInfo node) {
                CharSequence d = node.getContentDescription();
                return Boolean.valueOf(node.isVisibleToUser() && d != null && StringsKt.equals(d.toString(), "Giveaway", true));
            }
        });
        AccessibilityNodeInfo anchor = (AccessibilityNodeInfo) CollectionsKt.firstOrNull(anchors);
        if (anchor == null) {
            return null;
        }
        Rect ab = new Rect();
        anchor.getBoundsInScreen(ab);
        final int rowTop = ab.top;
        final int gap = sizePx(130);
        List cands = new ArrayList();
        findNodes(root, cands, new Function1<AccessibilityNodeInfo, Boolean>() {
            @Override
            public final Boolean invoke(AccessibilityNodeInfo node) {
                CharSequence t;
                String s;
                if (!node.isVisibleToUser() || (t = node.getText()) == null) {
                    return false;
                }
                s = StringsKt.trim((CharSequence) t.toString()).toString();
                if (s.length() < 8) {
                    return false;
                }
                for (String ex : GiveawayAccessibilityService.TITLE_EXCLUSIONS) {
                    if (StringsKt.equals(s, ex, true)) {
                        return false;
                    }
                }
                Rect b = new Rect();
                node.getBoundsInScreen(b);
                return Boolean.valueOf(b.bottom <= rowTop && b.bottom >= rowTop - gap);
            }
        });
        String best = null;
        for (Object o : cands) {
            CharSequence t = ((AccessibilityNodeInfo) o).getText();
            if (t == null) {
                continue;
            }
            String s = StringsKt.trim((CharSequence) t.toString()).toString();
            if (best == null || s.length() > best.length()) {
                best = s;
            }
        }
        return best;
    }

    private final String cardTexts(AccessibilityNodeInfo var1) {
       List var2 = new ArrayList();
       this.findNodes(var1, var2, new GiveawayAccessibilityService$cardTexts$1(this));
       return CollectionsKt.joinToString(CollectionsKt.take(var2, 30), " | ", "", "", -1, "...", GiveawayAccessibilityService$cardTexts$2.INSTANCE);
    }

    private final boolean hasGiveawayBadge(AccessibilityNodeInfo root) {
        List found = new ArrayList();
        findNodes(root, found, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$hasGiveawayBadge$1
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo it) {
                boolean isGiveawayBadge;
                Intrinsics.checkNotNullParameter(it, "it");
                isGiveawayBadge = GiveawayAccessibilityService.this.isGiveawayBadge(it);
                return Boolean.valueOf(isGiveawayBadge);
            }
        });
        return !found.isEmpty();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code restructure failed: missing block: B:12:0x0032, code lost:
    
        if (r0 == null) goto L13;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    final boolean isGiveawayBadge(AccessibilityNodeInfo var1) {
       boolean var3 = var1.isVisibleToUser();
       boolean var4 = false;
       if (!var3) {
          return false;
       } else {
          String var7;
          String var12;
          label50: {
             CharSequence var5 = var1.getText();
             var7 = "";
             if (var5 != null) {
                var12 = var5.toString();
                if (var12 != null) {
                   var12 = StringsKt.trim(var12).toString();
                   if (var12 != null) {
                      Locale var6 = Locale.ROOT;
                      Intrinsics.checkNotNullExpressionValue(var6, "ROOT");
                      String var13 = var12.toLowerCase(var6);
                      Intrinsics.checkNotNullExpressionValue(var13, "toLowerCase(...)");
                      var12 = var13;
                      if (var13 != null) {
                         break label50;
                      }
                   }
                }
             }

             var12 = "";
          }

          CharSequence var8 = var1.getContentDescription();
          String var14 = var7;
          if (var8 != null) {
             String var16 = var8.toString();
             var14 = var7;
             if (var16 != null) {
                String var17 = StringsKt.trim(var16).toString();
                var14 = var7;
                if (var17 != null) {
                   Locale var15 = Locale.ROOT;
                   Intrinsics.checkNotNullExpressionValue(var15, "ROOT");
                   var14 = var17.toLowerCase(var15);
                   Intrinsics.checkNotNullExpressionValue(var14, "toLowerCase(...)");
                   if (var14 == null) {
                      var14 = var7;
                   }
                }
             }
          }

          boolean var2;
          if (!Intrinsics.areEqual(var12, "giveaway")
             && !Intrinsics.areEqual(var14, "giveaway")
             && !BADGE_WITH_COUNT.matches(var12)
             && !BADGE_WITH_COUNT.matches(var14)) {
             var2 = false;
          } else {
             var2 = true;
          }

          var3 = var4;
          if (var2) {
             var3 = var4;
             if (this.inTopPanel(var1)) {
                var3 = var4;
                if (this.inRightHalf(var1)) {
                   var3 = true;
                }
             }
          }

          return var3;
       }
    }

    /* JADX INFO: Access modifiers changed from: private */
    private final BadgeReading readBadge(AccessibilityNodeInfo var1) {
       List var5 = new ArrayList();
       this.findNodes(var1, var5, new GiveawayAccessibilityService$readBadge$1(this));
       boolean var2 = var5.isEmpty();
       MatchResult var3 = null;
       AccessibilityNodeInfo var4 = null;
       if (var2) {
          return new BadgeReading(false, null);
       } else {
          for (AccessibilityNodeInfo var19 : (Iterable<AccessibilityNodeInfo>) var5) {
             CharSequence var6 = var19.getText();
             if (var6 != null) {
                String var21 = var6.toString();
                if (var21 != null) {
                   String var7 = StringsKt.trim(var21).toString();
                   if (var7 != null) {
                      Regex var22 = BADGE_WITH_COUNT;
                      Locale var8 = Locale.ROOT;
                      Intrinsics.checkNotNullExpressionValue(var8, "ROOT");
                      String var23 = var7.toLowerCase(var8);
                      Intrinsics.checkNotNullExpressionValue(var23, "toLowerCase(...)");
                      if (var22.matches(var23)) {
                         var3 = DIGITS.find(var7, 0);
                         Integer var12 = null;
                         if (var3 != null) {
                            String var14 = var3.getValue();
                            var12 = null;
                            if (var14 != null) {
                               var12 = StringsKt.toIntOrNull(var14);
                            }
                         }

                         return new BadgeReading(true, var12);
                      }

                      if (StringsKt.equals(var7, "Giveaway", true)) {
                         AccessibilityNodeInfo var20 = var19.getParent();
                         if (var20 != null && var20.isClickable()) {
                            List var10 = new ArrayList();
                            this.findNodes(var20, var10, GiveawayAccessibilityService$readBadge$2.INSTANCE);
                            var4 = (AccessibilityNodeInfo) CollectionsKt.firstOrNull(var10);
                            Integer var11 = null;
                            if (var4 != null) {
                               CharSequence var16 = var4.getText();
                               var11 = null;
                               if (var16 != null) {
                                  String var17 = var16.toString();
                                  var11 = null;
                                  if (var17 != null) {
                                     String var18 = StringsKt.trim(var17).toString();
                                     var11 = null;
                                     if (var18 != null) {
                                        var11 = StringsKt.toIntOrNull(var18);
                                     }
                                  }
                               }
                            }

                            return new BadgeReading(true, var11);
                         }
                      }
                   }
                }
             }
          }

          return new BadgeReading(true, null);
       }
    }

    private final AccessibilityNodeInfo badgeNode(AccessibilityNodeInfo root) {
        AccessibilityNodeInfo parent;
        String obj;
        String obj2;
        List badges = new ArrayList();
        findNodes(root, badges, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$badgeNode$1
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo it) {
                boolean isGiveawayBadge;
                Intrinsics.checkNotNullParameter(it, "it");
                isGiveawayBadge = GiveawayAccessibilityService.this.isGiveawayBadge(it);
                return Boolean.valueOf(isGiveawayBadge);
            }
        });
        for (AccessibilityNodeInfo badge : (Iterable<AccessibilityNodeInfo>) badges) {
            CharSequence text = badge.getText();
            boolean z = false;
            if (text != null && (obj = text.toString()) != null && (obj2 = StringsKt.trim((CharSequence) obj).toString()) != null && StringsKt.equals(obj2, "Giveaway", true)) {
                z = true;
            }
            if (z && (parent = badge.getParent()) != null && parent.isClickable()) {
                return parent;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final String badgeLook(AccessibilityNodeInfo root) {
        AccessibilityNodeInfo badge = badgeNode(root);
        if (badge == null) {
            return null;
        }
        List parts = new ArrayList();
        badgeLook$walk(parts, badge, 0);
        String it = CollectionsKt.joinToString(parts, ",", "", "", -1, "...", null);
        if (it.length() > 0) {
            return it;
        }
        return null;
    }

    private static final void badgeLook$walk(List<String> list, AccessibilityNodeInfo node, int depth) {
        String cls;
        String str;
        String desc;
        String obj;
        String obj2;
        String obj3;
        int childCount = node.getChildCount();
        for (int i = 0; i < childCount; i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                CharSequence className = child.getClassName();
                if (className == null || (obj3 = className.toString()) == null || (cls = StringsKt.substringAfterLast(obj3, '.', obj3)) == null) {
                    cls = "?";
                }
                Regex regex = ENTRIES_WORD;
                Regex regex2 = DIGITS;
                CharSequence text = child.getText();
                String str2 = "";
                if (text == null || (obj2 = text.toString()) == null || (str = StringsKt.trim((CharSequence) obj2).toString()) == null) {
                    str = "";
                }
                String text2 = regex.replace(regex2.replace(str, "#"), "E");
                CharSequence contentDescription = child.getContentDescription();
                if (contentDescription == null || (obj = contentDescription.toString()) == null || (desc = StringsKt.trim((CharSequence) obj).toString()) == null) {
                    desc = "";
                }
                if (text2.length() == 0) {
                    Rect b = new Rect();
                    child.getBoundsInScreen(b);
                    str2 = b.width() + "x" + b.height();
                }
                String size = str2;
                list.add(depth + ":" + cls + ":" + text2 + ":" + desc + ":" + size);
                badgeLook$walk(list, child, depth + 1);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Boolean badgeSaysIn(String look) {
        String outLook;
        String inLook = this.badgeLookIn;
        if (inLook == null || (outLook = this.badgeLookOut) == null || look == null || Intrinsics.areEqual(inLook, outLook)) {
            return null;
        }
        if (Intrinsics.areEqual(look, inLook)) {
            return true;
        }
        return Intrinsics.areEqual(look, outLook) ? false : null;
    }

    private final void learnBadgeLook(boolean entered, String look) {
        String verdict;
        if (look == null) {
            return;
        }
        if (Intrinsics.areEqual(entered ? this.badgeLookIn : this.badgeLookOut, look)) {
            return;
        }
        if (entered) {
            this.badgeLookIn = look;
        } else {
            this.badgeLookOut = look;
        }
        prefs().edit().putString(entered ? KEY_BADGE_LOOK_IN : KEY_BADGE_LOOK_OUT, look).apply();
        String inLook = this.badgeLookIn;
        String outLook = this.badgeLookOut;
        if (inLook != null && outLook != null) {
            verdict = Intrinsics.areEqual(inLook, outLook) ? " - same both ways, the card stays the check" : " - the tick can now be read from the badge";
        } else {
            verdict = "";
        }
        logLine("Badge " + (entered ? "when in" : "before entering") + " a giveaway: [" + look + "]" + verdict);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean hasChatBox(AccessibilityNodeInfo root) {
        final Rect it = new Rect();
        root.getBoundsInScreen(it);
        List found = new ArrayList();
        findNodes(root, found, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$hasChatBox$1
            
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo node) {
                String obj;
                Intrinsics.checkNotNullParameter(node, "node");
                boolean z = false;
                if (!node.isVisibleToUser()) {
                    return false;
                }
                String words = CollectionsKt.joinToString(CollectionsKt.listOfNotNull(new CharSequence[]{node.getText(), node.getHintText(), node.getContentDescription()}), " ", "", "", -1, "...", null);
                if (StringsKt.contains((CharSequence) words, (CharSequence) "say something", true)) {
                    return true;
                }
                if (StringsKt.contains((CharSequence) words, (CharSequence) "search", true)) {
                    return false;
                }
                Rect bounds = new Rect();
                node.getBoundsInScreen(bounds);
                CharSequence className = node.getClassName();
                if (((className == null || (obj = className.toString()) == null || !StringsKt.endsWith(obj, "EditText", false)) ? false : true) && bounds.centerY() > it.centerY()) {
                    z = true;
                }
                return Boolean.valueOf(z);
            }
        });
        return !found.isEmpty();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final String readHeader(AccessibilityNodeInfo root) {
        List found = new ArrayList();
        findNodes(root, found, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$readHeader$1
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo node) {
                String obj;
                CharSequence text;
                Object $this$all$iv;
                Intrinsics.checkNotNullParameter(node, "node");
                CharSequence text2 = node.getText();
                boolean z = false;
                if (text2 == null || (obj = text2.toString()) == null || (text = StringsKt.trim((CharSequence) obj).toString()) == null) {
                    return false;
                }
                if (!(text.length() == 0)) {
                    CharSequence $this$all$iv2 = text;
                    int i = 0;
                    while (true) {
                        if (i >= $this$all$iv2.length()) {
                            $this$all$iv = 1;
                            break;
                        }
                        char element$iv = $this$all$iv2.charAt(i);
                        if (!Character.isDigit(element$iv)) {
                            $this$all$iv = null;
                            break;
                        }
                        i++;
                    }
                    if ($this$all$iv == null) {
                        Rect bounds = new Rect();
                        node.getBoundsInScreen(bounds);
                        if (node.isVisibleToUser()) {
                            int i2 = bounds.bottom;
                            if (1 <= i2 && i2 < GiveawayAccessibilityService.this.topPx(171)) {
                                z = true;
                            }
                        }
                        return Boolean.valueOf(z);
                    }
                }
                return false;
            }
        });
        String it = CollectionsKt.joinToString(found, "|", "", "", -1, "...", new Function1<AccessibilityNodeInfo, CharSequence>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$readHeader$2
            @Override // kotlin.jvm.functions.Function1
            public final CharSequence invoke(AccessibilityNodeInfo it2) {
                Intrinsics.checkNotNullParameter(it2, "it");
                return StringsKt.trim((CharSequence) it2.getText().toString()).toString();
            }
        });
        if (it.length() > 0) {
            return it;
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean showEnded(AccessibilityNodeInfo root) {
        List found = new ArrayList();
        findNodes(root, found, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$showEnded$1
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo node) {
                Regex regex;
                Intrinsics.checkNotNullParameter(node, "node");
                if (!node.isVisibleToUser()) {
                    return false;
                }
                String words = StringsKt.trim((CharSequence) CollectionsKt.joinToString(CollectionsKt.listOfNotNull(new CharSequence[]{node.getText(), node.getContentDescription()}), " ", "", "", -1, "...", null)).toString();
                if (StringsKt.equals(words, "This show has ended", true)) {
                    return true;
                }
                regex = GiveawayAccessibilityService.SHOW_ENDED;
                if (!regex.containsMatchIn(words)) {
                    return false;
                }
                Rect it = new Rect();
                node.getBoundsInScreen(it);
                return Boolean.valueOf(it.top < GiveawayAccessibilityService.this.topPx(600));
            }
        });
        return !found.isEmpty();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean isInfoPage(AccessibilityNodeInfo root) {
        List found = new ArrayList();
        findNodes(root, found, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$isInfoPage$1
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo node) {
                Iterable iterable;
                Object $this$any$iv;
                String obj;
                Intrinsics.checkNotNullParameter(node, "node");
                boolean z = false;
                if (node.isVisibleToUser()) {
                    iterable = GiveawayAccessibilityService.INFO_PAGE_MARKERS;
                    Iterable $this$any$iv2 = iterable;
                    if (!($this$any$iv2 instanceof Collection) || !((Collection) $this$any$iv2).isEmpty()) {
                        Iterator it = $this$any$iv2.iterator();
                        while (true) {
                            if (it.hasNext()) {
                                Object element$iv = it.next();
                                String it2 = (String) element$iv;
                                CharSequence text = node.getText();
                                if (StringsKt.equals((text == null || (obj = text.toString()) == null) ? null : StringsKt.trim((CharSequence) obj).toString(), it2, true)) {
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
                        z = true;
                    }
                }
                return Boolean.valueOf(z);
            }
        });
        return !found.isEmpty();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code restructure failed: missing block: B:11:0x0075, code lost:
    
        r5.add(kotlin.text.StringsKt.trim((java.lang.CharSequence) r15.toString()).toString());
        r0 = r16;
        r1 = r18;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final List<String> winnerTexts(AccessibilityNodeInfo var1) {
       List var2 = new ArrayList();
       this.findNodes(var1, var2, GiveawayAccessibilityService$winnerTexts$1.INSTANCE);
       Iterable var8 = CollectionsKt.take(var2, 5);
       Collection var4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(var8, 10));

       label22:
       for (AccessibilityNodeInfo var5 : (Iterable<AccessibilityNodeInfo>) var8) {
          for (Object var7 : CollectionsKt.listOfNotNull(new CharSequence[]{var5.getText(), var5.getContentDescription()})) {
             CharSequence var6 = (CharSequence)var7;
             if (WINNER_WORD.containsMatchIn(var6)) {
                var4.add(StringsKt.trim(var7.toString()).toString());
                continue label22;
             }
          }

          throw new NoSuchElementException("Collection contains no element matching the predicate.");
       }

       return (List<String>)var4;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final String strayGiveawayLabels(AccessibilityNodeInfo root) {
        List found = new ArrayList();
        findNodes(root, found, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$strayGiveawayLabels$1
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo node) {
                Object $this$any$iv;
                Intrinsics.checkNotNullParameter(node, "node");
                boolean z = false;
                if (node.isVisibleToUser()) {
                    Iterable $this$any$iv2 = CollectionsKt.listOfNotNull(new CharSequence[]{node.getText(), node.getContentDescription()});
                    if (!($this$any$iv2 instanceof Collection) || !((Collection) $this$any$iv2).isEmpty()) {
                        Iterator it = $this$any$iv2.iterator();
                        while (true) {
                            if (it.hasNext()) {
                                Object element$iv = it.next();
                                CharSequence it2 = (CharSequence) element$iv;
                                if (StringsKt.contains(it2, (CharSequence) "giveaway", true)) {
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
                        z = true;
                    }
                }
                return Boolean.valueOf(z);
            }
        });
        if (found.isEmpty()) {
            return null;
        }
        return CollectionsKt.joinToString(CollectionsKt.take(found, 5), " | ", "", "", -1, "...", new Function1<AccessibilityNodeInfo, CharSequence>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$strayGiveawayLabels$2
            @Override // kotlin.jvm.functions.Function1
            public final CharSequence invoke(AccessibilityNodeInfo node) {
                Intrinsics.checkNotNullParameter(node, "node");
                Rect bounds = new Rect();
                node.getBoundsInScreen(bounds);
                Iterable $this$first$iv = CollectionsKt.listOfNotNull(new CharSequence[]{node.getText(), node.getContentDescription()});
                for (Object element$iv : $this$first$iv) {
                    CharSequence it = (CharSequence) element$iv;
                    if (StringsKt.contains(it, (CharSequence) "giveaway", true)) {
                        CharSequence label = (CharSequence) element$iv;
                        return "'" + StringsKt.take(StringsKt.trim((CharSequence) label.toString()).toString(), 30) + "' " + bounds;
                    }
                }
                throw new NoSuchElementException("Collection contains no element matching the predicate.");
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean inTopPanel(AccessibilityNodeInfo node) {
        Rect bounds = new Rect();
        node.getBoundsInScreen(bounds);
        return ((float) bounds.bottom) <= ((float) getResources().getDisplayMetrics().heightPixels) * 0.5f;
    }

    private final boolean inRightHalf(AccessibilityNodeInfo node) {
        Rect bounds = new Rect();
        node.getBoundsInScreen(bounds);
        return bounds.centerX() > getResources().getDisplayMetrics().widthPixels / 2;
    }

    /**
     * A size measured on the 720-pixel-wide phone the bot was built on, on this screen: Whatnot
     * lays out in dp, so its sizes grow with the screen's width.
     */
    final int sizePx(int onOldPhone) {
        return Math.max(1, Math.round(onOldPhone * getResources().getDisplayMetrics().widthPixels / 720f));
    }

    /**
     * A distance from the top of the screen measured on that phone, on this screen: scaled like
     * [sizePx], plus however much taller this phone's status bar is. A 1080-wide phone with a
     * tall status bar put the host's name 50 pixels lower than scaling alone said, so the bot
     * could not read whose stream it was on.
     */
    final int topPx(int onOldPhone) {
        float scale = getResources().getDisplayMetrics().widthPixels / 720f;
        int extra = 0;
        int id = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (id > 0) {
            extra = Math.max(0, getResources().getDimensionPixelSize(id) - Math.round(OLD_STATUS_BAR_PX * scale));
        }
        return Math.round(onOldPhone * scale) + extra;
    }

    /** The status bar of the phone the pixel sizes above were measured on. */
    private static final int OLD_STATUS_BAR_PX = 48;

    final boolean isWhatnotPackage(String pkg) {
        return !Intrinsics.areEqual(pkg, getPackageName()) && (Intrinsics.areEqual(pkg, WHATNOT_PACKAGE) || StringsKt.contains((CharSequence) pkg, (CharSequence) "whatnot", true));
    }

    private final SharedPreferences prefs() {
        SharedPreferences sharedPreferences = getSharedPreferences(MainActivity.PREFS_NAME, 0);
        Intrinsics.checkNotNullExpressionValue(sharedPreferences, "getSharedPreferences(...)");
        return sharedPreferences;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void pushHud() {
        List lines;
        long now = SystemClock.elapsedRealtime();
        BotState.HudBoard board = (BotState.INSTANCE.isActive() && !Calibration.INSTANCE.getCapturing() && Streams.INSTANCE.getRotating()) ? this.rotation.board(now) : null;
        BotState.HudBoard shown = this.whatnotAway ? null : board;
        if (!BotState.INSTANCE.isActive()) {
            lines = CollectionsKt.emptyList();
        } else if (shown != null) {
            lines = CollectionsKt.emptyList();
        } else if (Calibration.INSTANCE.getCapturing()) {
            lines = CollectionsKt.listOf(new BotState.HudLine[]{row("RECORDING TAP POSITIONS", BotState.Tone.ACTIVE, true), row$default(this, "Bot paused: follow the panel", BotState.Tone.PLAIN, false, 4, null)});
        } else if (this.whatnotAway) {
            lines = CollectionsKt.listOf(new BotState.HudLine[]{row("WHATNOT NOT OPEN", BotState.Tone.WARN, true), row$default(this, "Waiting, nothing tapped", BotState.Tone.MUTED, false, 4, null)});
        } else {
            lines = Streams.INSTANCE.getRotating() ? this.rotation.scoreboard(now, BotState.INSTANCE.getGiveawaysEntered()) : singleStreamHud(now);
        }
        BotState.INSTANCE.setHud(lines, shown, board);
    }

    private final List<BotState.HudLine> singleStreamHud(long now) {
        BotState.HudLine status;
        switch (WhenMappings.$EnumSwitchMapping$1[BotState.INSTANCE.getPhase().ordinal()]) {
            case 2:
                status = row("ENTERING", BotState.Tone.ACTIVE, true);
                break;
            case 3:
                status = row(StringsKt.padEnd("NEXT CHECK", 23, ' ') + StringsKt.padStart(Rotation.INSTANCE.clock(this.cooldownUntil - now), 5, ' '), BotState.Tone.INFO, true);
                break;
            default:
                status = row("WATCHING", BotState.Tone.INFO, true);
                break;
        }
        return CollectionsKt.listOf(new BotState.HudLine[]{status, row$default(this, "ENTERED " + BotState.INSTANCE.getGiveawaysEntered(), BotState.Tone.PLAIN, false, 4, null)});
    }

    private final BotState.HudLine row(String text, BotState.Tone tone, boolean bold) {
        return new BotState.HudLine(StringsKt.padEnd(StringsKt.take(text, 28), 28, ' '), tone, bold, false, 8, null);
    }

    static /* synthetic */ BotState.HudLine row$default(GiveawayAccessibilityService giveawayAccessibilityService, String str, BotState.Tone tone, boolean z, int i, Object obj) {
        if ((i & 4) != 0) {
            z = false;
        }
        return giveawayAccessibilityService.row(str, tone, z);
    }

    private final void noteForeground(AccessibilityNodeInfo root) {
        String pkg;
        String str;
        CharSequence packageName = root.getPackageName();
        if (packageName == null || (pkg = packageName.toString()) == null) {
            pkg = "";
        }
        if (isWhatnotPackage(pkg)) {
            this.whatnotPackageSeen = pkg;
        }
        boolean away = true;
        boolean mini = whatnotInMiniPlayer() && !(this.route.getActive() && isWhatnotPackage(pkg) && fillsScreen(root));
        if (isWhatnotPackage(pkg) && !mini) {
            away = false;
        }
        if (away != this.whatnotAway) {
            BotLog botLog = BotLog.INSTANCE;
            GiveawayAccessibilityService giveawayAccessibilityService = this;
            if (away && mini) {
                str = "Whatnot went to the mini player - the bot waits and taps nothing until it is full screen again";
            } else {
                str = away ? "Whatnot left the screen (now showing " + appName(pkg) + ") - the bot waits and taps nothing until it is back" : "Whatnot is back on screen - carrying on";
            }
            botLog.append(giveawayAccessibilityService, str, BotLog.Kind.USER);
        }
        if (away && !this.whatnotAway) {
            this.awaySince = SystemClock.elapsedRealtime();
        }
        if (!away) {
            this.awaySince = 0L;
            this.awayByBack = false;
        }
        this.whatnotAway = away;
    }

    private final boolean fillsScreen(AccessibilityNodeInfo root) {
        Rect bounds = new Rect();
        root.getBoundsInScreen(bounds);
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        return bounds.width() >= (metrics.widthPixels * 9) / 10 && bounds.height() >= (metrics.heightPixels * 6) / 10;
    }

    private final String whatnotPackage(String link) {
        Object element$iv;
        String it = this.whatnotPackageSeen;
        if (it != null) {
            return it;
        }
        String found = null;
        try {
            Iterable queryIntentActivities = getPackageManager().queryIntentActivities(new Intent("android.intent.action.VIEW", Uri.parse(link)), 0);
            Intrinsics.checkNotNullExpressionValue(queryIntentActivities, "queryIntentActivities(...)");
            Iterable $this$map$iv = queryIntentActivities;
            Collection destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
            for (Object item$iv$iv : $this$map$iv) {
                destination$iv$iv.add(((ResolveInfo) item$iv$iv).activityInfo.packageName);
            }
            Iterable $this$firstOrNull$iv = (List) destination$iv$iv;
            Iterator it2 = $this$firstOrNull$iv.iterator();
            while (true) {
                if (it2.hasNext()) {
                    element$iv = it2.next();
                    String it3 = (String) element$iv;
                    Intrinsics.checkNotNull(it3);
                    if (isWhatnotPackage(it3)) {
                        break;
                    }
                } else {
                    element$iv = null;
                    break;
                }
            }
            found = (String) element$iv;
        } catch (Exception e) {
        }
        if (found != null) {
            this.whatnotPackageSeen = found;
        }
        return found;
    }

    /* JADX WARN: Removed duplicated region for block: B:33:0x005f A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:35:? A[LOOP:0: B:16:0x0027->B:35:?, LOOP_END, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final boolean whatnotInMiniPlayer() {
        if (Build.VERSION.SDK_INT < 26) return false;
        try {
            for (AccessibilityWindowInfo w : getWindows()) {
                if (!w.isInPictureInPictureMode()) continue;
                AccessibilityNodeInfo r = w.getRoot();
                CharSequence pkg = r != null ? r.getPackageName() : null;
                if (pkg != null && isWhatnotPackage(pkg.toString())) return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private final String appName(String pkg) {
        if (pkg.length() == 0) {
            return "another screen";
        }
        if (Intrinsics.areEqual(pkg, getPackageName())) {
            return "the bot's own app";
        }
        try {
            return getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg, 0)).toString();
        } catch (Exception e) {
            return pkg;
        }
    }

    private final long rotationTick() {
        Rotation.Slot target;
        reviewHosts();
        if (!this.rotation.matches(Streams.INSTANCE.getEntries())) {
            logLine("Stream list changed, keeping what is known about streams still on");
            this.rotation.sync(Streams.INSTANCE.getEntries(), new GiveawayAccessibilityService$rotationTick$1(Streams.INSTANCE));
        }
        if (BotState.INSTANCE.getPhase() != BotState.Phase.WATCHING) {
            BotState.setPhase$default(BotState.INSTANCE, BotState.Phase.WATCHING, null, 2, null);
        }
        if (this.rotation.getEntering()) {
            this.rotation.entryAbandoned();
        }
        String it = this.rotation.switchMode(BotState.INSTANCE.getMode());
        if (it != null) {
            logLine(it);
        }
        this.rotation.setExactNames(Streams.INSTANCE.getFromFollowed());
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) {
            return 1000L;
        }
        noteForeground(root);
        boolean z = false;
        if (this.whatnotAway) {
            long now = SystemClock.elapsedRealtime();
            this.rotation.navigationInterrupted(now);
            if (this.rotation.getNavigatingTo() != null && clickContinueInApp(root)) {
                return 1000L;
            }
            if (this.botBackAt != 0) {
                long j = this.awaySince - this.botBackAt;
                if (0 <= j && j < 3001) {
                    z = true;
                }
                if (z) {
                    this.awayByBack = true;
                }
            }
            if (this.awayByBack && this.rotation.getNavigatingTo() != null && now - this.awaySince >= FollowedStart.SETTLE_MS && now - this.backLeftAt >= 6000) {
                this.backLeftAt = now;
                if (this.route.getActive()) {
                    this.route.offScreen(now);
                } else {
                    this.rotation.backLeftWhatnot(now);
                }
                return 1000L;
            }
            if (now - this.awaySince >= 3000 && now - this.bringBackAt >= 15000 && (target = this.rotation.rollDueWhileAway(now)) != null) {
                this.bringBackAt = now;
                this.rotation.bringBack(target, now);
                return 1000L;
            }
            BotState botState = BotState.INSTANCE;
            String string = getString(R.string.rotation_away);
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            botState.setDetail(string);
            return 1000L;
        }
        long now2 = SystemClock.elapsedRealtime();
        if (this.reportLoggedAt == 0) {
            this.reportLoggedAt = now2;
        }
        if (now2 - this.reportLoggedAt >= 1800000) {
            logReport("every 30 minutes");
        }
        if (this.route.getActive()) {
            if (this.rotation.getNavigatingTo() == null) {
                this.route.stop(false);
            } else {
                this.route.tick(new NodePage(this, root), now2);
            }
        }
        Rotation.Slot opening = this.rotation.getNavigatingTo();
        this.rotation.tick(new NodeScreen(this, root), now2);
        if (this.route.getActive() && this.rotation.getNavigatingTo() == null) {
            this.route.stop(opening != null && this.rotation.getCurrent() == opening);
        }
        BotState.INSTANCE.setDetail(this.rotation.detail(now2));
        if (BotState.INSTANCE.getPhase() != BotState.Phase.ENTERING && (this.route.getActive() || this.rotation.wantsFastTicks(now2))) {
            return ROUTE_POLL_MS;
        }
        return 1000L;
    }

    final String nodeLabelAt(AccessibilityNodeInfo root, final int x, final int y) {
        String obj;
        String obj2;
        String best = null;
        List matches = new ArrayList();
        findNodes(root, matches, new Function1<AccessibilityNodeInfo, Boolean>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$nodeLabelAt$1
            
            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(AccessibilityNodeInfo node) {
                Intrinsics.checkNotNullParameter(node, "node");
                if (!node.isVisibleToUser()) {
                    return false;
                }
                Rect bounds = new Rect();
                node.getBoundsInScreen(bounds);
                return Boolean.valueOf(bounds.contains(x, y));
            }
        });
        for (AccessibilityNodeInfo node : (Iterable<AccessibilityNodeInfo>) matches) {
            CharSequence text = node.getText();
            String desc = null;
            String text2 = (text == null || (obj2 = text.toString()) == null) ? null : StringsKt.trim((CharSequence) obj2).toString();
            CharSequence contentDescription = node.getContentDescription();
            if (contentDescription != null && (obj = contentDescription.toString()) != null) {
                desc = StringsKt.trim((CharSequence) obj).toString();
            }
            String str = text2;
            String label = str == null || str.length() == 0 ? desc : text2;
            String str2 = label;
            if (!(str2 == null || str2.length() == 0)) {
                best = label;
            }
        }
        return best;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean isLowerCardLabel(String label) {
        return StringsKt.contains((CharSequence) label, (CharSequence) "giveaway", true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean inCardPanel(AccessibilityNodeInfo node) {
        Rect bounds = new Rect();
        node.getBoundsInScreen(bounds);
        return ((float) bounds.bottom) <= ((float) getResources().getDisplayMetrics().heightPixels) * CARD_PANEL_FRACTION;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void findNodes(AccessibilityNodeInfo node, List<AccessibilityNodeInfo> results, Function1<? super AccessibilityNodeInfo, Boolean> predicate) {
        if (predicate.invoke(node).booleanValue()) {
            results.add(node);
        }
        int childCount = node.getChildCount();
        for (int i = 0; i < childCount; i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                findNodes(child, results, predicate);
            }
        }
    }

    private final void incrementGiveawayCount() {
        int total = BotState.INSTANCE.recordEntry();
        Rotation.Slot it = this.rotation.getCurrent();
        if (it != null) {
            if (!Streams.INSTANCE.getRotating()) {
                it = null;
            }
            if (it != null) {
                StreamStats.INSTANCE.recordEntry(it.getLink());
            }
        }
        logLine("Giveaway entered. Total: " + total);
        BotState.INSTANCE.setPhase(BotState.INSTANCE.getPhase(), "Entered! Total: " + total);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void logLine(String message) {
        BotLog.append$default(BotLog.INSTANCE, this, message, null, 4, null);
    }

    private final void probeScreen(AccessibilityNodeInfo root, String why) {
        StringBuilder sb = new StringBuilder("--- probe (" + why + ") ---\n");
        probeNode(root, 0, sb, new int[]{260});
        String sb2 = sb.toString();
        Intrinsics.checkNotNullExpressionValue(sb2, "toString(...)");
        logLine(sb2);
    }

    private final void probeNode(final AccessibilityNodeInfo node, int depth, StringBuilder sb, int[] budget) {
        String cls;
        String obj;
        Iterable keySet;
        String it;
        String it2;
        CharSequence hintText;
        String it3;
        CharSequence stateDescription;
        String it4;
        String it5;
        String it6;
        if (budget[0] <= 0) {
            return;
        }
        List parts = new ArrayList();
        CharSequence text = node.getText();
        if (text != null && (it6 = text.toString()) != null) {
            if (!(it6.length() > 0)) {
                it6 = null;
            }
            if (it6 != null) {
                parts.add("text='" + StringsKt.take(it6, 50) + "'");
            }
        }
        CharSequence contentDescription = node.getContentDescription();
        if (contentDescription != null && (it5 = contentDescription.toString()) != null) {
            if (!(it5.length() > 0)) {
                it5 = null;
            }
            if (it5 != null) {
                parts.add("desc='" + StringsKt.take(it5, 50) + "'");
            }
        }
        if (Build.VERSION.SDK_INT >= 30 && (stateDescription = node.getStateDescription()) != null && (it4 = stateDescription.toString()) != null) {
            if (!(it4.length() > 0)) {
                it4 = null;
            }
            if (it4 != null) {
                parts.add("state='" + StringsKt.take(it4, 50) + "'");
            }
        }
        AccessibilityNodeInfo.RangeInfo it7 = node.getRangeInfo();
        if (it7 != null) {
            parts.add("range=" + it7.getCurrent() + " of " + it7.getMin() + ".." + it7.getMax());
        }
        String it8 = node.getViewIdResourceName();
        if (it8 != null) {
            if (!(it8.length() > 0)) {
                it8 = null;
            }
            if (it8 != null) {
                parts.add("id=" + it8);
            }
        }
        if (Build.VERSION.SDK_INT >= 26 && (hintText = node.getHintText()) != null && (it3 = hintText.toString()) != null) {
            if (!(it3.length() > 0)) {
                it3 = null;
            }
            if (it3 != null) {
                parts.add("hint='" + StringsKt.take(it3, 40) + "'");
            }
        }
        if (Build.VERSION.SDK_INT >= 28) {
            CharSequence tooltipText = node.getTooltipText();
            if (tooltipText != null && (it2 = tooltipText.toString()) != null) {
                if (!(it2.length() > 0)) {
                    it2 = null;
                }
                if (it2 != null) {
                    parts.add("tip='" + StringsKt.take(it2, 40) + "'");
                }
            }
            CharSequence paneTitle = node.getPaneTitle();
            if (paneTitle != null && (it = paneTitle.toString()) != null) {
                if (!(it.length() > 0)) {
                    it = null;
                }
                if (it != null) {
                    parts.add("pane='" + StringsKt.take(it, 40) + "'");
                }
            }
        }
        Bundle extras = node.getExtras();
        if (extras != null && (keySet = extras.keySet()) != null) {
            Iterable $this$filter$iv = keySet;
            Collection destination$iv$iv = new ArrayList();
            for (Object element$iv$iv : $this$filter$iv) {
                Intrinsics.checkNotNull((String) element$iv$iv);
                Iterable $this$filter$iv2 = $this$filter$iv;
                if (!StringsKt.startsWith((String) element$iv$iv, "androidx.", false)) {
                    destination$iv$iv.add(element$iv$iv);
                }
                $this$filter$iv = $this$filter$iv2;
            }
            List keys = (List) destination$iv$iv;
            if (!(!keys.isEmpty())) {
                keys = null;
            }
            if (keys != null) {
                parts.add("extras=" + CollectionsKt.joinToString(keys, ",", "", "", -1, "...", new Function1<String, CharSequence>() { // from class: com.whatnotbot.giveaway.GiveawayAccessibilityService$probeNode$18$1
                    
                    @Override // kotlin.jvm.functions.Function1
                    public final CharSequence invoke(String it9) {
                        return it9 + ":" + StringsKt.take(String.valueOf(node.getExtras().get(it9)), 30);
                    }
                }));
            }
        }
        CharSequence className = node.getClassName();
        if (className == null || (obj = className.toString()) == null || (cls = StringsKt.substringAfterLast(obj, '.', obj)) == null) {
            cls = "?";
        }
        if ((!parts.isEmpty()) || StringsKt.contains((CharSequence) cls, (CharSequence) "Progress", true) || StringsKt.contains((CharSequence) cls, (CharSequence) "Seek", true)) {
            budget[0] = budget[0] - 1;
            Rect bounds = new Rect();
            node.getBoundsInScreen(bounds);
            sb.append(StringsKt.repeat(" ", RangesKt.coerceAtMost(depth, 10))).append(cls).append(' ').append(CollectionsKt.joinToString(parts, " ", "", "", -1, "...", null)).append(' ').append(bounds).append("\n");
        }
        int childCount = node.getChildCount();
        for (int i = 0; i < childCount; i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                probeNode(child, depth + 1, sb, budget);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void dumpScreen(AccessibilityNodeInfo root, String why) {
        StringBuilder sb = new StringBuilder("--- node dump (" + why + ") ---\n");
        dumpNode(root, 0, sb, new int[]{ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION});
        String sb2 = sb.toString();
        Intrinsics.checkNotNullExpressionValue(sb2, "toString(...)");
        logLine(sb2);
    }

    /* JADX WARN: Code restructure failed: missing block: B:28:0x005b, code lost:
    
        if (r11.isScrollable() == false) goto L47;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final void dumpNode(AccessibilityNodeInfo var1, int var2, StringBuilder var3, int[] var4) {
       boolean var6 = false;
       if (var4[0] > 0) {
          String var10;
          String var18;
          label78: {
             var4[0]--;
             CharSequence var7 = var1.getText();
             var10 = "";
             if (var7 != null) {
                var18 = var7.toString();
                if (var18 != null) {
                   String var8 = StringsKt.take(var18, 40);
                   var18 = var8;
                   if (var8 != null) {
                      break label78;
                   }
                }
             }

             var18 = "";
          }

          String var24;
          label72: {
             CharSequence var22 = var1.getContentDescription();
             if (var22 != null) {
                var24 = var22.toString();
                if (var24 != null) {
                   String var9 = StringsKt.take(var24, 40);
                   var24 = var9;
                   if (var9 != null) {
                      break label72;
                   }
                }
             }

             var24 = "";
          }

          boolean var5;
          if (var18.length() > 0) {
             var5 = true;
          } else {
             var5 = false;
          }

          label82: {
             if (!var5) {
                var5 = var6;
                if (var24.length() > 0) {
                   var5 = true;
                }

                if (!var5 && !var1.isClickable() && !var1.isScrollable()) {
                   break label82;
                }
             }

             Rect var12;
             StringBuilder var13;
             String var29;
             label57: {
                var12 = new Rect();
                var1.getBoundsInScreen(var12);
                var13 = var3.append(StringsKt.repeat(" ", RangesKt.coerceAtMost(var2, 10)));
                CharSequence var27 = var1.getClassName();
                if (var27 != null) {
                   var29 = var27.toString();
                   if (var29 != null) {
                      String var11 = StringsKt.substringAfterLast(var29, '.', var29);
                      var29 = var11;
                      if (var11 != null) {
                         break label57;
                      }
                   }
                }

                var29 = "?";
             }

             StringBuilder var25 = var13.append(var29)
                .append(" text='")
                .append(var18)
                .append("'")
                .append(" desc='")
                .append(var24)
                .append("'")
                .append(" clickable=")
                .append(var1.isClickable());
             if (var1.isSelected()) {
                var18 = " picked";
             } else {
                var18 = "";
             }

             StringBuilder var26 = var25.append(var18);
             var18 = var10;
             if (var1.isScrollable()) {
                var18 = " scrolls";
             }

             var26.append(var18).append(" ").append(var12).append("\n");
          }

          for (int ci = 0, var16 = var1.getChildCount(); ci < var16; ci++) {
             AccessibilityNodeInfo var21 = var1.getChild(ci);
             if (var21 != null) {
                this.dumpNode(var21, var2 + 1, var3, var4);
             }
          }
       }
    }
}
