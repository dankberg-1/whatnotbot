package com.whatnotbot.giveaway;

import kotlin.Metadata;
import com.whatnotbot.giveaway.BotState;
import com.whatnotbot.giveaway.Rotation;
import com.whatnotbot.giveaway.RunStats;
import com.whatnotbot.giveaway.StreamStats;
import com.whatnotbot.giveaway.Streams;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.LongRange;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

public final class Rotation {
    public static final long ABORT_COOLDOWN_MS = 10000;
    public static final int BLOCKED_TRIES_TO_MOVE_ON = 2;
    public static final long BOARD_SCALE_MS = 300000;
    public static final int COUNT_DIP_ALLOWED = 5;
    public static final long CURVE_ROLL_SEEN_MS = 3000;
    public static final long ENDED_RECHECK_MS = 3600000;
    public static final int ENTRY_FAILURES_BEFORE_BACKOFF = 3;
    public static final long ENTRY_FAILURE_BACKOFF_MS = 60000;
    public static final long EXACT_WINDOW_MS = 10000;
    public static final long FOREIGN_STREAM_RETURN_MS = 8000;
    public static final int FRESH_ON_ARRIVAL_MAX_ENTRIES = 1;
    public static final int FRESH_POST_MAX_ENTRIES = 5;
    public static final long FRESH_POST_SPAN_MS = 10000;
    public static final int HUD_ACTION_WIDTH = 19;
    public static final int HUD_NAME_WIDTH = 14;
    public static final int HUD_TIME_WIDTH = 9;
    public static final int HUD_WIDTH = 28;
    public static final long LATE_SHOW_WATCH_MS = 1800000;
    public static final long LINK_IGNORED_MS = 8000;
    public static final long LINK_RETRY_AFTER_BACK_MS = 2000;
    public static final long LISTED_SHOW_SLACK_MS = 60000;
    public static final int LOADS_REMEMBERED = 5;
    public static final long LOAD_ALLOWANCE_DEFAULT_MS = 6000;
    public static final long LOAD_ALLOWANCE_MAX_MS = 12000;
    public static final long LOAD_ALLOWANCE_MIN_MS = 4000;
    public static final int MAX_READINGS = 40;
    public static final int MAX_UNREADABLE_CHECKS = 2;
    public static final int MIN_COUNT_TO_COMPARE = 6;
    public static final int NO_REPOST_HABIT = 3;
    public static final long OFF_STREAM_BACK_MS = 3000;
    public static final long OFF_STREAM_RELOAD_MS = 9000;
    public static final int PLAN_SAMPLES = 40;
    public static final int POPUP_OK_TRIES = 2;
    public static final long POPUP_RETRY_MS = 2000;
    public static final int POST_RUSH_PER_S = 20;
    public static final int PROFILE_CLEAR_AFTER_TRIES = 2;
    public static final long PROFILE_CLEAR_STEP_MS = 1200;
    public static final long PROFILE_EXTRA_LOAD_MS = 10000;
    public static final long PROFILE_LISTED_SETTLE_MS = 2000;
    public static final long PROFILE_RECHECK_MS = 900000;
    public static final long PROFILE_SETTLE_MS = 4000;
    public static final long PROFILE_TAP_RETRY_MS = 3000;
    public static final int PROFILE_TAP_TRIES = 4;
    public static final long REPOST_WAIT_EXTRA_MS = 2000;
    public static final long REPOST_WAIT_MIN_MS = 8000;
    public static final long ROLL_ABSENT_MS = 3000;
    public static final long ROLL_AT_MS = 300000;
    public static final long ROLL_SLACK_MS = 30000;
    public static final long ROLL_TIME_MARGIN_MS = 2000;
    public static final long SETTLE_AFTER_SEQUENCE_MS = 4000;
    public static final long SHORT_ABSENCE_MS = 10000;
    public static final long STREAM_LOAD_TIMEOUT_MS = 20000;
    public static final long STREAM_SETTLE_MS = 3000;
    public static final long UNENTERED_POST_SPAN_MS = 3000;
    private boolean badgeHuntLogged;
    private Slot current;
    private boolean entering;
    private final RotationEnv env;
    private boolean exactNames;
    private long foreignSince;
    private long holdHereUntil;
    private long lastPresentTick;
    private boolean leaveFirst;
    private long loadAllowanceMs;
    private Mode mode;
    private long navBackAt;
    private long navClearAt;
    private int navClearStep;
    private boolean navCleared;
    private boolean navEndedCleared;
    private boolean navFromEnded;
    private String navFromHeader;
    private boolean navInterrupted;
    private int navLeaving;
    private boolean navLinkRetried;
    private long navLiveTapAt;
    private int navLiveTaps;
    private long navPopupTriedAt;
    private int navPopupTries;
    private long navProfileQuietSince;
    private long navStartedAt;
    private Slot navigatingTo;
    private boolean offStreamBackTried;
    private long offStreamSince;
    private long presentSince;
    private final ArrayDeque<Long> recentLoads;
    private long rollSeenAt;
    private List<Slot> slots;
    private RunStats stats;
    private boolean stuckProfileDumped;
    private long visitFirstBadgeAt;
    private long visitOpenedAt;
    private long visitPostedAfter;

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final long ENTRY_SEQUENCE_MS = 5000;
    private static long PRESENT_BEFORE_ROLL_MS = ENTRY_SEQUENCE_MS;
    private static long ROLL_PRESENCE_AFTER_MS = ENTRY_SEQUENCE_MS;
    private static long HOLD_AFTER_ROLL_MAX_MS = 20000;
    private static long REPOST_WAIT_MS = 30000;
    private static long FF_REPOST_WAIT_MS = 30000;
    private static long REPOST_WAIT_MAX_MS = 90000;
    private static double STAY_LOSS_MAX = 0.8d;
    private static double CHECK_RISK_MAX = 0.8d;
    private static long BADGE_RENDER_GRACE_MS = 3500;
    private static long NARROW_WINDOW_MS = 60000;
    private static long ARRIVED_NO_BADGE_MS = 4500;
    private static long RECHECK_AFTER_AWAY_MS = 20000;
    private static long CHECK_MS = 3500;
    /** Most of an entered roll's chance the bot gives up to wait for a repost where it is. */
    private static double REPOST_LOSS_MAX = 0.5d;
    /** Longest wait for a repost while a roll the bot is in elsewhere could go. */
    private static double REPOST_CONTESTED_MS = 20000.0d;
    /**
     * What a roll on a host whose repost time is not known yet is worth to the planner, relative to
     * a roll on a host with a known timer. Such a host's giveaway is only ever a wide window (the
     * bot never saw it posted), so its roll could land anywhere in minutes. Below 1 so the bot
     * grabs the near-certain roll on a timed host rather than sacrifice it to sit on an untimed
     * host's window - the untimed roll is still entered, just not chased. Staying to "learn" these
     * hosts (values above 1) was tested and lost rolls; de-prioritising them won them back.
     * Simulated over 64 hour-long runs per value: on the user's host mix it lifted rolls attended
     * from 39.5/h at 1.0 to about 41.3/h across 0.4-0.6, and fell off below 0.4 as the bot stopped
     * visiting untimed hosts enough to ever learn which become fast repost (BEST) hosts.
     */
    private static double UNTIMED_WORTH = 0.5d;
    /** Original: most of the entered rolls' chances it risks for a look at a stream between rolls. */
    private static double BETWEEN_RISK_MAX = 0.4d;
    /** Extra time before an exact roll, to check on arrival that the bot is still entered. */
    private static long VERIFY_LEAD_MS = 2000;
    /** Too close to an exact roll to open the card: it takes 1-3s. */
    private static long VERIFY_CUTOFF_MS = 3500;
    /** Soonest a stream counts as loaded once the header names the host it was opened for. */
    private static long NAMED_LOAD_MS = 1200;
    private static long GREY_STALE_MS = 90000;
    private static long GREY_HOME_MS = 20000;
    public static final long LATE_SHOW_RECHECK_MS = 180000;
    private static long QUIET_REVISIT_MS = LATE_SHOW_RECHECK_MS;
    private static long MIN_VISIT_MS = 45000;
    private static final Regex GIVEAWAY_NUMBER = new Regex("#\\s?(\\d{1,5})(?!.*#\\s?\\d)");

    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[Mode.values().length];
            try {
                iArr[Mode.ORIGINAL.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[Mode.FAST_FURIOUS.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    public Rotation(RotationEnv env) {
        Intrinsics.checkNotNullParameter(env, "env");
        this.env = env;
        this.mode = Mode.ORIGINAL;
        this.stats = new RunStats();
        this.slots = CollectionsKt.emptyList();
        this.navEndedCleared = true;
        this.recentLoads = new ArrayDeque<>();
        this.loadAllowanceMs = 6000L;
    }

    public enum Mode {
        ORIGINAL("Original"),
        FAST_FURIOUS("Fast & Furious");

        private final String label;
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<Mode> getEntries() {
            return $ENTRIES;
        }

        Mode(String label) {
            this.label = label;
        }

        public final String getLabel() {
            return this.label;
        }
    }

    public final Mode getMode() {
        return this.mode;
    }

    public final void setMode(Mode mode) {
        Intrinsics.checkNotNullParameter(mode, "<set-?>");
        this.mode = mode;
    }

    public static final /* data */ class Snapshot {
        private final long enteredAt;
        private final long postedAfter;
        private final long postedAt;
        private final long seenAt;

        
        public final long component1() {
            return this.postedAt;
        }

        
        public final long component2() {
            return this.postedAfter;
        }

        
        public final long component3() {
            return this.seenAt;
        }

        
        public final long component4() {
            return this.enteredAt;
        }

        public final Snapshot copy(long postedAt, long postedAfter, long seenAt, long enteredAt) {
            return new Snapshot(postedAt, postedAfter, seenAt, enteredAt);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Snapshot)) {
                return false;
            }
            Snapshot snapshot = (Snapshot) other;
            return this.postedAt == snapshot.postedAt && this.postedAfter == snapshot.postedAfter && this.seenAt == snapshot.seenAt && this.enteredAt == snapshot.enteredAt;
        }

        public int hashCode() {
            return (((((Long.hashCode(this.postedAt) * 31) + Long.hashCode(this.postedAfter)) * 31) + Long.hashCode(this.seenAt)) * 31) + Long.hashCode(this.enteredAt);
        }

        public String toString() {
            return "Snapshot(postedAt=" + this.postedAt + ", postedAfter=" + this.postedAfter + ", seenAt=" + this.seenAt + ", enteredAt=" + this.enteredAt + ")";
        }

        public Snapshot(long postedAt, long postedAfter, long seenAt, long enteredAt) {
            this.postedAt = postedAt;
            this.postedAfter = postedAfter;
            this.seenAt = seenAt;
            this.enteredAt = enteredAt;
        }

        public final long getEnteredAt() {
            return this.enteredAt;
        }

        public final long getPostedAfter() {
            return this.postedAfter;
        }

        public final long getPostedAt() {
            return this.postedAt;
        }

        public final long getSeenAt() {
            return this.seenAt;
        }
    }

    public final class Slot {
        private long absentSince;
        private Snapshot assumedRolled;
        private long assumedRolledBy;
        private boolean awayCheck;
        private boolean blindReading;
        private int blockedTries;
        private boolean clocked;
        private boolean covered;
        private int curveStep;
        private long endedAt;
        private boolean entered;
        private long enteredAt;
        private int entryFailures;
        private long gaveUpAt;
        private long goneAt;
        private Integer goneCount;
        private boolean goneEntered;
        private long goneEnteredAt;
        private long gonePostedAfter;
        private long gonePostedAt;
        private boolean goneSaved;
        private long goneSeenAt;
        private long goneSureAt;
        private String header;
        private boolean identityUnsure;
        private Integer lastCount;
        private String lastDecision;
        private long lastEmptyAt;
        private long lastObservedAt;
        private boolean lastPresent;
        private long lastPresentAt;
        private long lastVisitedAt;
        private final String link;
        private boolean listedLate;
        private String name;
        private long nextPostAfter;
        private int number;
        private long pendingDropAt;
        private long pendingDropFresh;
        private long pendingDropFrom;
        private RunStats.Known pendingKnown;
        private boolean pendingRoll;
        private long pendingRollAt;
        private Integer pendingRollEntrants;
        private long pendingWaitMs;
        private long postedAfter;
        private long postedAt;
        private long postedBy;
        private final String profile;
        private boolean quiet;
        private final List<Pair<Long, Integer>> readings;
        private long recheckAt;
        private long retryAfter;
        private long savedEnteredAt;
        private long savedPostedAfter;
        private long savedPostedAt;
        private long savedSeenAt;
        private long seenAt;
        private String seller;
        private long settleUntil;
        private boolean starred;
        private boolean suspect;
        final /* synthetic */ Rotation this$0;
        private String title;
        private long titleAt;
        private int unreadableChecks;
        private long unsureAfter;
        private long unsureSince;
        private boolean verifyEntry;
        private long winnerLoggedAt;

        public Slot(Rotation this$0, int number, String link, boolean starred, String name) {
            Intrinsics.checkNotNullParameter(link, "link");
            this.this$0 = this$0;
            this.number = number;
            this.link = link;
            this.starred = starred;
            this.name = name;
            this.profile = Streams.INSTANCE.profileName(this.link);
            this.curveStep = -1;
            this.readings = new ArrayList();
            this.pendingKnown = RunStats.Known.ANY;
            this.lastDecision = "";
        }

        public final String getLink() {
            return this.link;
        }

        public final String getName() {
            return this.name;
        }

        public final int getNumber() {
            return this.number;
        }

        public final boolean getStarred() {
            return this.starred;
        }

        public final void setName(String str) {
            this.name = str;
        }

        public final void setNumber(int i) {
            this.number = i;
        }

        public final void setStarred(boolean z) {
            this.starred = z;
        }

        public final String getSeller() {
            return this.seller;
        }

        public final void setSeller(String str) {
            this.seller = str;
        }

        public final String getProfile() {
            return this.profile;
        }

        public final long getEndedAt() {
            return this.endedAt;
        }

        public final void setEndedAt(long j) {
            this.endedAt = j;
        }

        public final long getRecheckAt() {
            return this.recheckAt;
        }

        public final void setRecheckAt(long j) {
            this.recheckAt = j;
        }

        public final boolean getListedLate() {
            return this.listedLate;
        }

        public final void setListedLate(boolean z) {
            this.listedLate = z;
        }

        public final long recheckDue() {
            if (this.recheckAt > 0) {
                return this.recheckAt;
            }
            return this.endedAt + (this.profile != null ? Rotation.PROFILE_RECHECK_MS : 3600000L);
        }

        public final boolean ended(long now) {
            return this.endedAt > 0 && now < recheckDue();
        }

        public final String getLabel() {
            String str = this.name;
            if (str != null) {
                return str;
            }
            String str2 = this.seller;
            if (str2 != null) {
                return str2;
            }
            return "S" + this.number;
        }

        public final String getTag() {
            String it = this.name;
            if (it == null) {
                it = this.seller;
            }
            if (it != null) {
                String it2 = this.number + " (" + it + ")";
                if (it2 != null) {
                    return it2;
                }
            }
            return String.valueOf(this.number);
        }

        public final long getPostedAt() {
            return this.postedAt;
        }

        public final void setPostedAt(long j) {
            this.postedAt = j;
        }

        public final long getPostedAfter() {
            return this.postedAfter;
        }

        public final void setPostedAfter(long j) {
            this.postedAfter = j;
        }

        public final long getSeenAt() {
            return this.seenAt;
        }

        public final void setSeenAt(long j) {
            this.seenAt = j;
        }

        public final long getPostedBy() {
            return this.postedBy;
        }

        public final void setPostedBy(long j) {
            this.postedBy = j;
        }

        public final boolean getClocked() {
            return this.clocked;
        }

        public final void setClocked(boolean z) {
            this.clocked = z;
        }

        public final int getCurveStep() {
            return this.curveStep;
        }

        public final void setCurveStep(int i) {
            this.curveStep = i;
        }

        public final List<Pair<Long, Integer>> getReadings() {
            return this.readings;
        }

        public final long getNextPostAfter() {
            return this.nextPostAfter;
        }

        public final void setNextPostAfter(long j) {
            this.nextPostAfter = j;
        }

        public final boolean getEntered() {
            return this.entered;
        }

        public final void setEntered(boolean z) {
            this.entered = z;
        }

        public final long getEnteredAt() {
            return this.enteredAt;
        }

        public final void setEnteredAt(long j) {
            this.enteredAt = j;
        }

        public final long getLastPresentAt() {
            return this.lastPresentAt;
        }

        public final void setLastPresentAt(long j) {
            this.lastPresentAt = j;
        }

        public final boolean getLastPresent() {
            return this.lastPresent;
        }

        public final void setLastPresent(boolean z) {
            this.lastPresent = z;
        }

        public final Integer getLastCount() {
            return this.lastCount;
        }

        public final void setLastCount(Integer num) {
            this.lastCount = num;
        }

        public final long getLastEmptyAt() {
            return this.lastEmptyAt;
        }

        public final void setLastEmptyAt(long j) {
            this.lastEmptyAt = j;
        }

        public final long getLastObservedAt() {
            return this.lastObservedAt;
        }

        public final void setLastObservedAt(long j) {
            this.lastObservedAt = j;
        }

        public final long getLastVisitedAt() {
            return this.lastVisitedAt;
        }

        public final void setLastVisitedAt(long j) {
            this.lastVisitedAt = j;
        }

        public final boolean getQuiet() {
            return this.quiet;
        }

        public final void setQuiet(boolean z) {
            this.quiet = z;
        }

        public final long getGaveUpAt() {
            return this.gaveUpAt;
        }

        public final void setGaveUpAt(long j) {
            this.gaveUpAt = j;
        }

        public final boolean getCovered() {
            return this.covered;
        }

        public final void setCovered(boolean z) {
            this.covered = z;
        }

        public final boolean getGoneSaved() {
            return this.goneSaved;
        }

        public final void setGoneSaved(boolean z) {
            this.goneSaved = z;
        }

        public final long getGoneAt() {
            return this.goneAt;
        }

        public final void setGoneAt(long j) {
            this.goneAt = j;
        }

        public final Integer getGoneCount() {
            return this.goneCount;
        }

        public final void setGoneCount(Integer num) {
            this.goneCount = num;
        }

        public final boolean getGoneEntered() {
            return this.goneEntered;
        }

        public final void setGoneEntered(boolean z) {
            this.goneEntered = z;
        }

        public final long getGonePostedAt() {
            return this.gonePostedAt;
        }

        public final void setGonePostedAt(long j) {
            this.gonePostedAt = j;
        }

        public final long getGonePostedAfter() {
            return this.gonePostedAfter;
        }

        public final void setGonePostedAfter(long j) {
            this.gonePostedAfter = j;
        }

        public final long getGoneSeenAt() {
            return this.goneSeenAt;
        }

        public final void setGoneSeenAt(long j) {
            this.goneSeenAt = j;
        }

        public final long getGoneEnteredAt() {
            return this.goneEnteredAt;
        }

        public final void setGoneEnteredAt(long j) {
            this.goneEnteredAt = j;
        }

        public final long getGoneSureAt() {
            return this.goneSureAt;
        }

        public final void setGoneSureAt(long j) {
            this.goneSureAt = j;
        }

        public final long getAbsentSince() {
            return this.absentSince;
        }

        public final void setAbsentSince(long j) {
            this.absentSince = j;
        }

        public final long getPendingDropAt() {
            return this.pendingDropAt;
        }

        public final void setPendingDropAt(long j) {
            this.pendingDropAt = j;
        }

        public final long getPendingDropFrom() {
            return this.pendingDropFrom;
        }

        public final void setPendingDropFrom(long j) {
            this.pendingDropFrom = j;
        }

        public final long getPendingDropFresh() {
            return this.pendingDropFresh;
        }

        public final void setPendingDropFresh(long j) {
            this.pendingDropFresh = j;
        }

        public final boolean getPendingRoll() {
            return this.pendingRoll;
        }

        public final void setPendingRoll(boolean z) {
            this.pendingRoll = z;
        }

        public final Integer getPendingRollEntrants() {
            return this.pendingRollEntrants;
        }

        public final void setPendingRollEntrants(Integer num) {
            this.pendingRollEntrants = num;
        }

        public final RunStats.Known getPendingKnown() {
            return this.pendingKnown;
        }

        public final void setPendingKnown(RunStats.Known known) {
            Intrinsics.checkNotNullParameter(known, "<set-?>");
            this.pendingKnown = known;
        }

        public final long getPendingRollAt() {
            return this.pendingRollAt;
        }

        public final void setPendingRollAt(long j) {
            this.pendingRollAt = j;
        }

        public final long getPendingWaitMs() {
            return this.pendingWaitMs;
        }

        public final void setPendingWaitMs(long j) {
            this.pendingWaitMs = j;
        }

        public final boolean getSuspect() {
            return this.suspect;
        }

        public final void setSuspect(boolean z) {
            this.suspect = z;
        }

        public final long getSavedPostedAt() {
            return this.savedPostedAt;
        }

        public final void setSavedPostedAt(long j) {
            this.savedPostedAt = j;
        }

        public final long getSavedPostedAfter() {
            return this.savedPostedAfter;
        }

        public final void setSavedPostedAfter(long j) {
            this.savedPostedAfter = j;
        }

        public final long getSavedSeenAt() {
            return this.savedSeenAt;
        }

        public final void setSavedSeenAt(long j) {
            this.savedSeenAt = j;
        }

        public final long getSavedEnteredAt() {
            return this.savedEnteredAt;
        }

        public final void setSavedEnteredAt(long j) {
            this.savedEnteredAt = j;
        }

        public final Snapshot getAssumedRolled() {
            return this.assumedRolled;
        }

        public final void setAssumedRolled(Snapshot snapshot) {
            this.assumedRolled = snapshot;
        }

        public final long getAssumedRolledBy() {
            return this.assumedRolledBy;
        }

        public final void setAssumedRolledBy(long j) {
            this.assumedRolledBy = j;
        }

        public final boolean getAwayCheck() {
            return this.awayCheck;
        }

        public final void setAwayCheck(boolean z) {
            this.awayCheck = z;
        }

        public final boolean getVerifyEntry() {
            return this.verifyEntry;
        }

        public final void setVerifyEntry(boolean z) {
            this.verifyEntry = z;
        }

        public final int getUnreadableChecks() {
            return this.unreadableChecks;
        }

        public final void setUnreadableChecks(int i) {
            this.unreadableChecks = i;
        }

        public final long getUnsureSince() {
            return this.unsureSince;
        }

        public final void setUnsureSince(long j) {
            this.unsureSince = j;
        }

        public final long getUnsureAfter() {
            return this.unsureAfter;
        }

        public final void setUnsureAfter(long j) {
            this.unsureAfter = j;
        }

        public final boolean getIdentityUnsure() {
            return this.identityUnsure;
        }

        public final void setIdentityUnsure(boolean z) {
            this.identityUnsure = z;
        }

        public final boolean getBlindReading() {
            return this.blindReading;
        }

        public final void setBlindReading(boolean z) {
            this.blindReading = z;
        }

        public final int getEntryFailures() {
            return this.entryFailures;
        }

        public final void setEntryFailures(int i) {
            this.entryFailures = i;
        }

        public final int getBlockedTries() {
            return this.blockedTries;
        }

        public final void setBlockedTries(int i) {
            this.blockedTries = i;
        }

        public final long getRetryAfter() {
            return this.retryAfter;
        }

        public final void setRetryAfter(long j) {
            this.retryAfter = j;
        }

        public final long getSettleUntil() {
            return this.settleUntil;
        }

        public final void setSettleUntil(long j) {
            this.settleUntil = j;
        }

        public final String getTitle() {
            return this.title;
        }

        public final void setTitle(String str) {
            this.title = str;
        }

        public final long getTitleAt() {
            return this.titleAt;
        }

        public final void setTitleAt(long j) {
            this.titleAt = j;
        }

        public final String getHeader() {
            return this.header;
        }

        public final void setHeader(String str) {
            this.header = str;
        }

        public final String getLastDecision() {
            return this.lastDecision;
        }

        public final void setLastDecision(String str) {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.lastDecision = str;
        }

        public final long getWinnerLoggedAt() {
            return this.winnerLoggedAt;
        }

        public final void setWinnerLoggedAt(long j) {
            this.winnerLoggedAt = j;
        }

        public final boolean inForBoard() {
            return this.entered || (this.awayCheck && this.suspect);
        }

        public final boolean cantEnter() {
            return this.lastPresent && !this.entered && this.blockedTries >= 2;
        }

        public final long goneRollFrom() {
            if (this.gonePostedAt > 0) {
                return this.gonePostedAt + 300000;
            }
            if (this.gonePostedAfter > 0) {
                return this.gonePostedAfter + 300000;
            }
            return 0L;
        }

        public final boolean exact() {
            if (this.postedAt > 0) {
                return true;
            }
            Long rollFrom = rollFrom();
            if (rollFrom == null) {
                return false;
            }
            long from = rollFrom.longValue();
            Long rollBy = rollBy();
            if (rollBy == null) {
                return false;
            }
            long by = rollBy.longValue();
            return by - from <= 10000;
        }

        public final Long rollFrom() {
            if (this.postedAt > 0) {
                return Long.valueOf(this.postedAt + 300000);
            }
            if (this.postedAfter > 0) {
                return Long.valueOf(this.postedAfter + 300000);
            }
            return null;
        }

        public final Long rollBy() {
            if (this.postedAt > 0) {
                return Long.valueOf(this.postedAt + 300000);
            }
            Long[] lArr = new Long[2];
            Long valueOf = Long.valueOf(this.seenAt);
            long it = valueOf.longValue();
            boolean z = false;
            if (!(it > 0)) {
                valueOf = null;
            }
            lArr[0] = valueOf;
            Long valueOf2 = Long.valueOf(this.enteredAt);
            long it2 = valueOf2.longValue();
            if (this.entered && it2 > 0) {
                z = true;
            }
            if (!z) {
                valueOf2 = null;
            }
            lArr[1] = valueOf2;
            Long l = minL(CollectionsKt.listOfNotNull(lArr));
            if (l == null) {
                return null;
            }
            long first = l.longValue();
            long latest = this.postedBy > 0 ? Math.min(first, this.postedBy) : first;
            return Long.valueOf(Math.max(latest, this.postedAfter) + 300000);
        }

        public final Long latestRollAt() {
            if (this.entered) {
                return rollBy();
            }
            return null;
        }

        public final long sureSighting() {
            return this.identityUnsure ? Math.max(this.goneSeenAt, this.seenAt) : this.lastPresentAt;
        }

        public final Long windowFrom() {
            Long rollBy = rollBy();
            if (rollBy == null) {
                return rollFrom();
            }
            long by = rollBy.longValue();
            Long valueOf = Long.valueOf(sureSighting());
            long it = valueOf.longValue();
            Long l = null;
            if (!(it > 0)) {
                valueOf = null;
            }
            if (valueOf != null) {
                long it2 = valueOf.longValue();
                l = Long.valueOf(Math.min(it2, by));
            }
            Long seen = l;
            return maxL((Iterable) CollectionsKt.listOfNotNull(new Long[]{rollFrom(), seen}));
        }

        public final Long leaveBy() {
            Long windowFrom;
            if (!this.entered || (windowFrom = windowFrom()) == null) {
                return null;
            }
            Rotation rotation = this.this$0;
            long it = windowFrom.longValue();
            long lead = exact() && this != rotation.current ? VERIFY_LEAD_MS : 0L;
            return Long.valueOf((it - Rotation.INSTANCE.getPRESENT_BEFORE_ROLL_MS()) - rotation.getLoadAllowanceMs() - lead);
        }

        public final boolean inUntimed(long now) {
            return this.entered && rollFrom() == null && (this.lastPresent || this.covered) && !ended(now);
        }

        public final boolean timed(long now) {
            if (leaveBy() != null) {
                Long rollBy = rollBy();
                if (now <= (rollBy != null ? rollBy.longValue() : 0L) + 30000) {
                    return true;
                }
            }
            return false;
        }

        public final Long activeLeaveBy(long now) {
            if (ended(now) || !timed(now)) {
                return null;
            }
            return leaveBy();
        }

        public final long busyUntil() {
            Long rollBy = rollBy();
            return (rollBy != null ? rollBy.longValue() : 0L) + Rotation.INSTANCE.getROLL_PRESENCE_AFTER_MS();
        }

        public final void clearGiveaway() {
            this.postedAt = 0L;
            this.postedAfter = 0L;
            this.seenAt = 0L;
            this.postedBy = 0L;
            this.clocked = false;
            this.curveStep = -1;
            this.readings.clear();
            this.entered = false;
            this.enteredAt = 0L;
            this.covered = false;
            this.suspect = false;
            this.awayCheck = false;
            this.identityUnsure = false;
            this.blockedTries = 0;
            this.title = null;
            this.titleAt = 0L;
        }
    }

    public final RunStats getStats() {
        return this.stats;
    }

    public final List<Slot> getSlots() {
        return this.slots;
    }

    public final Slot getCurrent() {
        return this.current;
    }

    public final Slot getNavigatingTo() {
        return this.navigatingTo;
    }

    public final boolean getExactNames() {
        return this.exactNames;
    }

    public final void setExactNames(boolean z) {
        this.exactNames = z;
    }

    public final boolean getEntering() {
        return this.entering;
    }

    /** Whether to look often: opening a stream, or just arrived on one. */
    public final boolean wantsFastTicks(long now) {
        return this.navigatingTo != null || this.current != null && now - this.presentSince < 6000;
    }

    public final long getPresentSince() {
        return this.presentSince;
    }

    public final Set<String> busyLinks(long now) {
        Iterable $this$filter$iv = this.slots;
        Collection destination$iv$iv = new ArrayList();
        for (Object element$iv$iv : $this$filter$iv) {
            Slot it = (Slot) element$iv$iv;
            if (it == this.current || it == this.navigatingTo || (it.getEntered() && !it.ended(now))) {
                destination$iv$iv.add(element$iv$iv);
            }
        }
        Iterable $this$map$iv = (List) destination$iv$iv;
        Collection destination$iv$iv2 = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
        for (Object item$iv$iv : $this$map$iv) {
            destination$iv$iv2.add(((Slot) item$iv$iv).getLink());
        }
        return CollectionsKt.toSet((List) destination$iv$iv2);
    }

    public final long getRollSeenAt() {
        return this.rollSeenAt;
    }

    public final boolean getLeaveFirst() {
        return this.leaveFirst;
    }

    public final long getLoadAllowanceMs() {
        return this.loadAllowanceMs;
    }

    public final void navigationInterrupted(long now) {
        if (this.navigatingTo != null) {
            this.navInterrupted = true;
            this.navStartedAt = now;
        }
        this.navProfileQuietSince = 0L;
    }

    private final void log(String message) {
        this.env.log(message);
    }

    public final void sync(List<Streams.Entry> entries, Function1<? super String, String> sellerFor) {
        Intrinsics.checkNotNullParameter(entries, "entries");
        Intrinsics.checkNotNullParameter(sellerFor, "sellerFor");
        Iterable $this$associateBy$iv = this.slots;
        int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16);
        Map destination$iv$iv = new LinkedHashMap(capacity$iv);
        for (Object element$iv$iv : $this$associateBy$iv) {
            Slot it = (Slot) element$iv$iv;
            destination$iv$iv.put(it.getLink(), element$iv$iv);
        }
        List<Streams.Entry> $this$mapIndexed$iv = entries;
        Collection destination$iv$iv2 = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$mapIndexed$iv, 10));
        int index$iv$iv = 0;
        Iterator it2 = $this$mapIndexed$iv.iterator();
        while (true) {
            if (!it2.hasNext()) {
                break;
            }
            Object item$iv$iv = it2.next();
            int index$iv$iv2 = index$iv$iv + 1;
            if (index$iv$iv < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            Streams.Entry e = (Streams.Entry) item$iv$iv;
            int i = index$iv$iv;
            Slot it3 = (Slot) destination$iv$iv.get(e.getLink());
            if (it3 == null) {
                it3 = new Slot(this, i + 1, e.getLink(), e.getStarred(), e.getName());
                it3.setSeller(sellerFor.invoke(e.getLink()));
            }
            Slot $this$sync_u24lambda_u246_u24lambda_u245 = it3;
            $this$sync_u24lambda_u246_u24lambda_u245.setNumber(i + 1);
            $this$sync_u24lambda_u246_u24lambda_u245.setStarred(e.getStarred());
            $this$sync_u24lambda_u246_u24lambda_u245.setName(e.getName());
            String it4 = $this$sync_u24lambda_u246_u24lambda_u245.getSeller();
            if ((it4 == null || Streams.INSTANCE.isSellerName(it4)) ? false : true) {
                $this$sync_u24lambda_u246_u24lambda_u245.setSeller(sellerFor.invoke(e.getLink()));
            }
            destination$iv$iv2.add(it3);
            index$iv$iv = index$iv$iv2;
        }
        this.slots = (List) destination$iv$iv2;
        if (this.current != null && !CollectionsKt.contains(this.slots, this.current)) {
            this.current = null;
            this.rollSeenAt = 0L;
        }
        if (this.navigatingTo != null && !CollectionsKt.contains(this.slots, this.navigatingTo)) {
            this.navigatingTo = null;
        }
        Iterable $this$filter$iv = this.slots;
        Collection destination$iv$iv3 = new ArrayList();
        for (Object element$iv$iv2 : $this$filter$iv) {
            Slot it5 = (Slot) element$iv$iv2;
            if (!destination$iv$iv.containsKey(it5.getLink())) {
                destination$iv$iv3.add(element$iv$iv2);
            }
        }
        List added = (List) destination$iv$iv3;
        if (!destination$iv$iv.isEmpty()) {
            Iterable $this$filter$iv2 = destination$iv$iv.values();
            Collection destination$iv$iv4 = new ArrayList();
            for (Object element$iv$iv3 : $this$filter$iv2) {
                Slot it6 = (Slot) element$iv$iv3;
                if (!this.slots.contains(it6)) {
                    destination$iv$iv4.add(element$iv$iv3);
                }
            }
            List removed = (List) destination$iv$iv4;
            if (!added.isEmpty()) {
                log("Streams added by you: " + CollectionsKt.joinToString(added, ", ", "", "", -1, "...", new Function1<Slot, CharSequence>() { // from class: com.whatnotbot.giveaway.Rotation$sync$2
                    @Override // kotlin.jvm.functions.Function1
                    public final CharSequence invoke(Rotation.Slot it7) {
                        Intrinsics.checkNotNullParameter(it7, "it");
                        return it7.getLabel();
                    }
                }));
            }
            if (!removed.isEmpty()) {
                log("Streams removed by you: " + CollectionsKt.joinToString(removed, ", ", "", "", -1, "...", new Function1<Slot, CharSequence>() { // from class: com.whatnotbot.giveaway.Rotation$sync$3
                    @Override // kotlin.jvm.functions.Function1
                    public final CharSequence invoke(Rotation.Slot it7) {
                        Intrinsics.checkNotNullParameter(it7, "it");
                        return it7.getLabel();
                    }
                }));
            }
        }
    }

    public final long freeFor(long now) {
        if (this.rollSeenAt != 0 || this.entering) {
            return 0L;
        }
        if (this.navigatingTo != null) {
            return 0L;
        }
        Iterable $this$mapNotNull$iv = this.slots;
        Collection destination$iv$iv = new ArrayList();
        for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
            Slot it = (Slot) element$iv$iv$iv;
            Long activeLeaveBy = it.activeLeaveBy(now);
            if (activeLeaveBy != null) {
                destination$iv$iv.add(activeLeaveBy);
            }
        }
        Long l = minL(destination$iv$iv);
        if (l == null) {
            return Long.MAX_VALUE;
        }
        long due = l.longValue();
        return Math.max(0L, due - now);
    }

    public final int offlineCount() {
        Iterable $this$count$iv = this.slots;
        if (($this$count$iv instanceof Collection) && ((Collection) $this$count$iv).isEmpty()) {
            return 0;
        }
        int count$iv = 0;
        for (Object element$iv : $this$count$iv) {
            Slot it = (Slot) element$iv;
            if ((it.getEndedAt() > 0) && (count$iv = count$iv + 1) < 0) {
                CollectionsKt.throwCountOverflow();
            }
        }
        return count$iv;
    }

    /** Whether the bot is in a giveaway on the stream at [link]. */
    public final boolean isIn(String link) {
        for (Slot s : this.slots) {
            if (StringsKt.equals(s.getLink(), link, true)) return s.getEntered();
        }
        return false;
    }

    public final boolean matches(List<Streams.Entry> entries) {
        Intrinsics.checkNotNullParameter(entries, "entries");
        Iterable $this$map$iv = this.slots;
        Collection destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
        for (Object item$iv$iv : $this$map$iv) {
            Slot it = (Slot) item$iv$iv;
            destination$iv$iv.add(new Streams.Entry(it.getLink(), it.getStarred(), it.getName()));
        }
        return Intrinsics.areEqual((List) destination$iv$iv, entries);
    }

    public final String start(List<Streams.Entry> entries, Function1<? super String, String> sellerFor) {
        Intrinsics.checkNotNullParameter(entries, "entries");
        Intrinsics.checkNotNullParameter(sellerFor, "sellerFor");
        boolean resuming = !this.slots.isEmpty();
        if (!resuming) {
            this.stats = new RunStats();
            HostBook.INSTANCE.startRun();
        }
        sync(entries, sellerFor);
        this.current = null;
        this.navigatingTo = null;
        this.rollSeenAt = 0L;
        this.entering = false;
        if (resuming) {
            return "Resumed rotating " + this.slots.size() + " streams in " + this.mode.getLabel() + " mode, timers kept";
        }
        return "Started rotating " + this.slots.size() + " streams in " + this.mode.getLabel() + " mode: " + modeLine();
    }

    private final String modeLine() {
        switch (WhenMappings.$EnumSwitchMapping$0[this.mode.ordinal()]) {
            case 1:
                return "each stream in turn, waiting out its roll and the repost that times the next before looking at the next stream";
            case 2:
                return "a first look at every stream, entering what is up, before sitting through any roll - and up to " + (FF_REPOST_WAIT_MS / 1000) + "s after each roll for the repost that times the next";
            default:
                throw new NoWhenBranchMatchedException();
        }
    }

    public final String switchMode(Mode to) {
        Intrinsics.checkNotNullParameter(to, "to");
        if (to == this.mode) {
            return null;
        }
        this.mode = to;
        return "Switched to " + to.getLabel() + " mode by you: " + modeLine();
    }

    /* JADX WARN: Removed duplicated region for block: B:107:0x0413  */
    /* JADX WARN: Removed duplicated region for block: B:109:0x0438  */
    /* JADX WARN: Removed duplicated region for block: B:111:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:126:0x02bd  */
    /* JADX WARN: Removed duplicated region for block: B:137:0x02e2  */
    /* JADX WARN: Removed duplicated region for block: B:141:0x0313  */
    /* JADX WARN: Removed duplicated region for block: B:150:0x0331  */
    /* JADX WARN: Removed duplicated region for block: B:154:0x0361  */
    /* JADX WARN: Removed duplicated region for block: B:155:0x037f  */
    /* JADX WARN: Removed duplicated region for block: B:191:0x0310  */
    /* JADX WARN: Removed duplicated region for block: B:193:0x01ab  */
    /* JADX WARN: Removed duplicated region for block: B:93:0x01a6  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public final void tick(Screen var1, long var2) {
       Intrinsics.checkNotNullParameter(var1, "screen");
       this.recordTime(var2);
       if (!this.entering) {
          // A roll missed on a stream the bot has not been back to is still a miss, and that stream needs a look.
          for (Rotation.Slot away : this.slots) {
             if (away != this.current && away != this.navigatingTo) this.expireIfPast(away, var2);
          }
          Rotation.Slot var6 = this.navigatingTo;
          if (var6 != null) {
             this.navigate(var6, var1, var2);
          } else {
             Rotation.Slot var8 = this.current;
             Rotation.Slot var7 = null;
             boolean var4 = false;
             if (var8 == null) {
                Iterator var40 = this.slots.iterator();

                do {
                   if (!var40.hasNext()) {
                      var6 = null;
                      break;
                   }

                   var6 = (Rotation.Slot)var40.next();
                   Rotation.Slot var46 = var6;
                   if (!var46.ended(var2) && this.onScreen(var46, var1)) {
                      var4 = true;
                   } else {
                      var4 = false;
                   }
                } while (!var4);

                var6 = var6;
                if (var6 != null) {
                   this.arrive(var6, var1, var2, false);
                } else {
                   var6 = var7;
                   if (this.firstRoll(null, var2) != null) {
                      var6 = this.greyCheck(null, var2);
                   }

                   if (var6 != null) {
                      this.log("Stream " + var6.getTag() + " has no timer, checking it before the next roll");
                   }

                   if (var6 == null) {
                      var6 = this.pickStart(var2);
                   }

                   if (var6 != null) {
                      this.goTo(var6, var1, var2);
                   }
                }
             } else if (var8.getEndedAt() > 0L && !var8.ended(var2)) {
                String var7s = var8.getTag();
                String var32;
                if (var8.getProfile() != null) {
                   var32 = "time to look for their show again";
                } else {
                   var32 = "an hour since the show ended, checking it again";
                }

                this.log("Stream " + var7s + ": " + var32);
                var8.setEndedAt(0L);
                var8.setRecheckAt(0L);
                this.goTo(var8, var1, var2);
             } else {
                if (!var8.ended(var2) && var1.ended()) {
                   this.markEnded(var8, var2);
                }

                if (!var8.ended(var2) && !var1.chatBox()) {
                   this.recoverToStream(var8, var1, var2);
                } else {
                   this.offStreamSince = 0L;
                   this.offStreamBackTried = false;
                   String var17 = this.shownSeller(var1);
                   String var7s = this.knownName(var8);
                   if (!var8.ended(var2) && var17 != null && var7s != null && !StringsKt.equals(var17, var7s, true)) {
                      if (this.foreignSince == 0L) {
                         this.foreignSince = var2;
                         String var11 = var8.getTag();
                         this.log(
                            "Stream "
                               + var11
                               + ": Whatnot is showing "
                               + var17
                               + " instead - switched by hand, or Whatnot moved on. Pause the bot to browse on your own"
                         );
                      } else if (var2 - this.foreignSince >= 8000L) {
                         this.foreignSince = 0L;
                         String var31 = var8.getTag();
                         this.log("Going back to stream " + var31);
                         this.goTo(var8, var1, var2);
                      }
                   } else {
                      this.foreignSince = 0L;
                      if (!var8.ended(var2)) {
                         this.observe(var8, var1, var2);
                      }

                      if (!this.entering) {
                         label249: {
                            var7 = this.chooseStream(var8, var2);
                            Long var18 = var8.activeLeaveBy(var2);
                            if (var18 != null) {
                               if (var2 >= var18.longValue()) {
                                  var4 = true;
                               }

                               if (var4) {
                                  var4 = true;
                                  break label249;
                               }
                            }

                            var4 = false;
                         }

                         if (var7 != var8) {
                            var6 = this.greyCheck(var8, var2);
                         } else {
                            var6 = null;
                         }

                         String var23;
                         if (var6 != null && var7 == var6 && this.mode == Rotation.Mode.FAST_FURIOUS && this.firstLook(var6)) {
                            String var44 = var6.getTag();
                            String var30;
                            if (var4) {
                               String var29 = this.describeWindow(var8, var2);
                               var30 = " (this one " + var29 + ")";
                            } else {
                               var30 = "";
                            }

                            var23 = "stream "
                               + var44
                               + " has no timer, a first look at it - Fast & Furious looks at every stream before sitting through a roll"
                               + var30;
                         } else if (var6 != null && var7 == var6 && var4) {
                            String var28 = var6.getTag();
                            String var43 = this.describeWindow(var8, var2);
                            var23 = "stream " + var28 + " has no timer, checking it and coming back for this roll (" + var43 + ")";
                         } else if (var6 != null && var7 == var6) {
                            String var27 = var6.getTag();
                            var23 = "stream " + var27 + " has no timer, checking it before the next roll";
                         } else if (var7 != var8 && var4) {
                            String var26 = var7.getTag();
                            String var42 = this.describeWindow(var7, var2);
                            String var10 = this.describeWindow(var8, var2);
                            var23 = "leaving for stream "
                               + var26
                               + " ("
                               + var42
                               + "): going there first catches more rolls than staying for this one ("
                               + var10
                               + ")";
                         } else {
                            label278: {
                               if (var7 != var8 && this.rollSeenAt != 0L) {
                                  boolean var14;
                                  label219: {
                                     Long var20 = var7.activeLeaveBy(var2);
                                     if (var20 != null) {
                                        if (var2 >= var20.longValue()) {
                                           var14 = true;
                                        } else {
                                           var14 = false;
                                        }

                                        if (var14) {
                                           var14 = true;
                                           break label219;
                                        }
                                     }

                                     var14 = false;
                                  }

                                  if (var14) {
                                     String var25 = var7.getTag();
                                     String var41 = this.describeWindow(var7, var2);
                                     var23 = "leaving for stream "
                                        + var25
                                        + " without waiting for the repost: its roll is due, and staying would likely miss it ("
                                        + var41
                                        + ")";
                                     break label278;
                                  }
                               }

                               if (var7 != var8) {
                                  boolean var16;
                                  label209: {
                                     Long var21 = var7.activeLeaveBy(var2);
                                     if (var21 != null) {
                                        if (var2 >= var21.longValue()) {
                                           var16 = true;
                                        } else {
                                           var16 = false;
                                        }

                                        if (var16) {
                                           var16 = true;
                                           break label209;
                                        }
                                     }

                                     var16 = false;
                                  }

                                  if (var16) {
                                     String var24 = var7.getTag();
                                     String var9 = this.describeWindow(var7, var2);
                                     var23 = "leaving for stream " + var24 + ": its roll is due (" + var9 + ")";
                                     break label278;
                                  }
                               }

                               if (var7 != var8) {
                                  String var22 = var7.getTag();
                                  var23 = "checked, no giveaway to wait for here - checking stream " + var22;
                               } else if (var4 && var8.exact()) {
                                  var23 = "staying for this stream's roll";
                               } else if (var4) {
                                  var23 = "waiting here for this stream's roll and its repost, which times the next one";
                               } else if (var8.getCovered() && var8.getEntered() && !var8.exact()) {
                                  if (this.unseenSinceArriving(var8)) {
                                     var23 = "no badge since arriving, looking a few seconds more";
                                  } else {
                                     var23 = "badge gone - covered or rolled, staying and still counted as in";
                                  }
                               } else if (this.rollSeenAt != 0L) {
                                  var23 = "waiting to see if a giveaway is reposted";
                               } else if (var8.getLastPresent() && var8.getLastPresentAt() >= this.presentSince && !var8.getEntered() && !var8.cantEnter()) {
                                  var23 = "giveaway up here, entering it";
                               } else if (!this.checkDone(var8, var2)) {
                                  var23 = "checking for a giveaway";
                               } else if (var8.leaveBy() != null) {
                                  var23 = "roll timed, no other stream needs a check before it";
                               } else {
                                  var23 = "every stream checked recently, watching this one";
                               }
                            }
                         }

                         if (!Intrinsics.areEqual(var23, var8.getLastDecision())) {
                            var8.setLastDecision(var23);
                            String var45 = var8.getTag();
                            this.log("Stream " + var45 + ": " + var23);
                         }

                         if (var7 != var8) {
                            this.goTo(var7, var1, var2);
                         }
                      }
                   }
                }
             }
          }
       }
    }

    private final void navigate(Slot target, Screen screen, long now) {
        ProfileView profileView;
        String str;
        Slot slot;
        boolean endedShown = screen.ended();
        long timeout = (target.getProfile() != null ? 10000L : 0L) + 20000;
        boolean tooLong = now - this.navStartedAt > timeout;
        if (!endedShown || this.navEndedCleared) {
            if (!endedShown && !this.navEndedCleared) {
                this.navEndedCleared = true;
                if (this.navPopupTries > 0) {
                    log("Pop-up gone, opening stream " + target.getTag() + " again");
                    this.navFromHeader = screen.header();
                    this.navStartedAt = now;
                    if (!this.env.openLink(target.getLink())) {
                        this.navigatingTo = null;
                        return;
                    }
                    return;
                }
            }
            if (endedShown && now - this.navStartedAt >= 3000) {
                markEnded(target, now);
                this.navigatingTo = null;
                this.current = null;
                return;
            }
            if (this.navLeaving != 0) {
                if (now - this.navClearAt < 1200) {
                    return;
                }
                if (this.navLeaving == 1 && !screen.chatBox() && screen.profile() != null) {
                    this.navLeaving = 2;
                    this.navClearAt = now;
                    this.env.pressBack();
                    return;
                } else {
                    this.navLeaving = 0;
                    this.navFromHeader = screen.header();
                    this.navStartedAt = now;
                    if (!this.env.openLink(target.getLink())) {
                        this.navigatingTo = null;
                        return;
                    }
                    return;
                }
            }
            if (this.navClearStep != 0) {
                if (now - this.navClearAt < 1200) {
                    return;
                }
                if (this.navClearStep == 1 && screen.chatBox()) {
                    this.navClearStep = 2;
                    this.navClearAt = now;
                    this.env.pressBack();
                    return;
                }
                this.navClearStep = 0;
                this.navLiveTaps = 0;
                this.navLiveTapAt = 0L;
                this.navProfileQuietSince = 0L;
                this.navFromHeader = screen.header();
                this.navStartedAt = now;
                this.navInterrupted = true;
                log("Opening stream " + target.getTag() + " again");
                if (!this.env.openLink(target.getLink())) {
                    this.navigatingTo = null;
                    return;
                }
                return;
            }
            if (this.navBackAt == 0 && !this.navLinkRetried && !this.env.busy() && linkIgnored(target, screen, now)) {
                this.navLinkRetried = true;
                this.navBackAt = now;
                log("Stream " + target.getTag() + ": Whatnot did not open the link - still on " + shownSeller(screen) + "'s stream after " + ((now - this.navStartedAt) / 1000) + "s. Pressing Back and opening it again");
                this.env.pressBack();
                return;
            }
            if (this.navBackAt != 0) {
                if (now - this.navBackAt < 2000) {
                    return;
                }
                this.navBackAt = 0L;
                this.navFromHeader = screen.header();
                this.navStartedAt = now;
                log("Opening stream " + target.getTag() + " again");
                if (!this.env.openLink(target.getLink())) {
                    this.navigatingTo = null;
                    return;
                }
                return;
            }
            if (target.getProfile() != null && !endedShown && !screen.chatBox() && !this.env.busy() && !othersProfile(target, screen)) {
                profileView = screen.profile();
            } else {
                profileView = null;
            }
            ProfileView page = profileView;
            if (page == null || page.getLive() || page.getLoading()) {
                this.navProfileQuietSince = 0L;
            } else if (this.navProfileQuietSince == 0) {
                this.navProfileQuietSince = now;
            }
            if (page == null) {
                str = "Stream ";
                slot = null;
            } else if (page.getLive()) {
                if (this.navLiveTaps >= 2 && !this.navCleared && now - this.navLiveTapAt >= 3000) {
                    this.navCleared = true;
                    this.navClearStep = 1;
                    this.navClearAt = now;
                    log("Stream " + target.getTag() + ": their live show will not open from the profile - Back out of the profile and the stream behind it, then their profile again");
                    if (!this.stuckProfileDumped) {
                        this.stuckProfileDumped = true;
                        this.env.dumpScreen("profile live show pressed and tapped, profile still up");
                    }
                    this.env.pressBack();
                    return;
                }
                if (this.navLiveTaps < 4 && now - this.navLiveTapAt >= 3000) {
                    this.navLiveTaps++;
                    this.navLiveTapAt = now;
                    if (!this.env.openLiveShow(this.navLiveTaps)) {
                        log("Stream " + target.getTag() + ": their live show is on the profile but could not be tapped");
                        str = "Stream ";
                        slot = null;
                    } else {
                        log("Stream " + target.getTag() + ": on the seller's profile, opening their live show" + (this.navLiveTaps > 1 ? " (try " + this.navLiveTaps + ")" : ""));
                        str = "Stream ";
                        slot = null;
                    }
                } else {
                    str = "Stream ";
                    slot = null;
                }
            } else if (this.navProfileQuietSince != 0) {
                str = "Stream ";
                slot = null;
                if (offlineShown(target, page, screen, now)) {
                    log(str + target.getTag() + ": not live right now, " + scheduleRecheck(target, page, now));
                    this.stats.offline();
                    HostBook.INSTANCE.offline(target.getLink());
                    target.setEndedAt(now);
                    target.clearGiveaway();
                    target.setLastPresent(false);
                    target.setLastVisitedAt(now);
                    target.setLastObservedAt(now);
                    this.navigatingTo = null;
                    this.current = null;
                    return;
                }
            } else {
                str = "Stream ";
                slot = null;
            }
            if (!endedShown && streamLoaded(target, screen, now)) {
                arrive$default(this, target, screen, now, false, 8, null);
                return;
            }
            if (tooLong) {
                log(str + target.getTag() + " did not load, skipping it for now");
                this.stats.loadFailed();
                this.env.dumpScreen("stream " + target.getTag() + " not loaded");
                target.setQuiet(true);
                target.setGaveUpAt(now);
                target.setLastVisitedAt(now);
                this.navigatingTo = slot;
                this.current = slot;
                return;
            }
            return;
        }
        if (now - this.navPopupTriedAt >= 2000) {
            this.navPopupTriedAt = now;
            this.navPopupTries++;
            if (this.navPopupTries <= 2) {
                log("The ended show's pop-up is still up, pressing OK again");
                this.env.closeEndedPopup();
            } else {
                log("The ended show's pop-up will not close with OK, pressing Back");
                this.env.pressBack();
            }
        }
        if (tooLong) {
            log("Could not get past the ended show's pop-up to open stream " + target.getTag());
            this.env.dumpScreen("ended pop-up stuck");
            this.navigatingTo = null;
            this.current = null;
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:220:0x0adb, code lost:
    
        if (r2 == null) goto L393;
     */
    /* JADX WARN: Code restructure failed: missing block: B:305:0x0573, code lost:
    
        if (r0 == null) goto L217;
     */
    /* JADX WARN: Code restructure failed: missing block: B:308:0x059e, code lost:
    
        if (r1 == null) goto L223;
     */
    /* JADX WARN: Code restructure failed: missing block: B:331:0x0506, code lost:
    
        if (r5 == null) goto L204;
     */
    /* JADX WARN: Code restructure failed: missing block: B:345:0x03a1, code lost:
    
        if (r2.intValue() >= r4.intValue()) goto L165;
     */
    /* JADX WARN: Code restructure failed: missing block: B:407:0x08d5, code lost:
    
        if (r1 == null) goto L342;
     */
    /* JADX WARN: Removed duplicated region for block: B:142:0x034c  */
    /* JADX WARN: Removed duplicated region for block: B:147:0x037e  */
    /* JADX WARN: Removed duplicated region for block: B:149:0x0383 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:152:0x038a A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:156:0x03b8  */
    /* JADX WARN: Removed duplicated region for block: B:160:0x03dc A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:233:0x0b6a  */
    /* JADX WARN: Removed duplicated region for block: B:248:0x0ba0  */
    /* JADX WARN: Removed duplicated region for block: B:300:0x0448  */
    /* JADX WARN: Removed duplicated region for block: B:304:0x054e  */
    /* JADX WARN: Removed duplicated region for block: B:307:0x057c  */
    /* JADX WARN: Removed duplicated region for block: B:311:0x05d0  */
    /* JADX WARN: Removed duplicated region for block: B:313:0x05d5  */
    /* JADX WARN: Removed duplicated region for block: B:315:0x05a1  */
    /* JADX WARN: Removed duplicated region for block: B:317:0x0576  */
    /* JADX WARN: Removed duplicated region for block: B:339:0x0541  */
    /* JADX WARN: Removed duplicated region for block: B:341:0x03d4  */
    /* JADX WARN: Removed duplicated region for block: B:343:0x0392 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:348:0x03b4  */
    /* JADX WARN: Removed duplicated region for block: B:351:0x0380  */
    /* JADX WARN: Removed duplicated region for block: B:353:0x036d  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final void observe(Rotation.Slot var1, Screen var2, long var3) {
       this.expireIfPast(var1, var3);
       if (var3 < var1.getSettleUntil()) {
          BadgeReading var21 = var2.badge();
          Integer var20 = var1.getLastCount();
          if (!var21.getPresent() || var21.getCount() == null || var20 == null || var21.getCount() >= var20 - INSTANCE.dipAllowed(var20)) {
             return;
          }
       }

       BadgeReading var74 = var2.badge();
       boolean var11 = var74.getPresent();
       boolean var5 = false;
       if (!var11) {
          if (var1.getAbsentSince() == 0L) {
             var1.setAbsentSince(var3);
          }

          long var70 = var3 - var1.getAbsentSince();
          if (var1.getLastPresentAt() >= this.presentSince || var3 - this.presentSince >= BADGE_RENDER_GRACE_MS) {
             var5 = true;
          }

          if (var70 >= 3000L && var1.getLastPresent() && var5) {
             this.badgeWentMissing(var1, var3);
          }

          if (var5 && !var1.getLastPresent() && !var1.getCovered()) {
             var1.setLastEmptyAt(var3);
          }

          if (var1.getCovered() && !var1.getLastPresent()) {
             List var107 = var2.winnerTexts();
             Object var78;
             Iterator var123 = var107.iterator();

             do {
                if (!var123.hasNext()) {
                   var78 = null;
                   break;
                }

                var78 = var123.next();
             } while (!StringsKt.contains((String)var78, "giveaway", true));

             String var79 = (String)var78;
             if (var79 != null) {
                this.rolled(var1, var1.getAbsentSince(), "winner shown ('" + var79 + "'), it rolled", true);
             } else if (var107.isEmpty() ^ true && var1.getWinnerLoggedAt() < var1.getAbsentSince()) {
                var1.setWinnerLoggedAt(var3);
                String var80 = var1.getTag();
                String var108 = CollectionsKt.joinToString(var107, " | ", "", "", -1, "...", null);
                this.log("Stream " + var80 + ": badge gone, on screen: " + var108);
             }
          }

          if (var1.getCovered() && !var1.getLastPresent() && this.unseenSinceArriving(var1) && var3 - this.presentSince >= ARRIVED_NO_BADGE_MS) {
             var1.setAssumedRolled(new Rotation.Snapshot(var1.getPostedAt(), var1.getPostedAfter(), var1.getSeenAt(), var1.getEnteredAt()));
             Long var81 = var1.rollBy();
             long var62;
             if (var81 != null) {
                var62 = var81;
             } else {
                var62 = 0L;
             }

             var1.setAssumedRolledBy(var62);
             rolled$default(this, var1, this.presentSince, "no badge since arriving", false, 8, null);
          }

          if (var1.getCovered() && !var1.getLastPresent()) {
             Long var82 = var1.rollBy();
             long var63;
             if (var82 != null) {
                var63 = var82;
             } else {
                var63 = 0L;
             }

             if (var3 >= var63 + 3000L) {
                if (var1.exact()) {
                   Long var83 = var1.rollBy();
                   if (var83 != null) {
                      var63 = var83;
                   } else {
                      var63 = 0L;
                   }
                } else {
                   long var73 = var1.getAbsentSince();
                   Long var84 = var1.rollFrom();
                   if (var84 != null) {
                      var63 = var84;
                   } else {
                      var63 = 0L;
                   }

                   var63 = Math.max(var73, var63);
                }

                rolled$default(this, var1, var63, "badge still gone after the latest it could roll, it rolled", false, 8, null);
             }
          }

          if (!this.badgeHuntLogged && this.nothingPostedYet(var1) && var3 - this.presentSince >= CHECK_MS) {
             this.badgeHuntLogged = true;
             String var25 = var2.strayGiveawayLabels();
             if (var25 != null) {
                String var85 = var1.getTag();
                this.log("Stream " + var85 + ": no badge read, but 'giveaway' is on screen: " + var25);
                Unit var26 = Unit.INSTANCE;
                Unit var27 = Unit.INSTANCE;
             }
          }

          if (var70 >= 3000L) {
             if (this.rollSeenAt != 0L && (!var1.getCovered() || !var1.getEntered()) && var3 - this.rollSeenAt >= this.repostWaitMs(var1) + 3000L) {
                String var28 = var1.getTag();
                long var66 = this.repostWaitMs(var1) / (long)1000;
                this.log("Stream " + var28 + ": nothing reposted within " + var66 + "s, moving on");
                this.commitRoll(var1);
                StreamStats.INSTANCE.recordNoRepost(var1.getLink());
                this.stats.repostMissed();
                var1.setQuiet(true);
                this.rollSeenAt = 0L;
             } else if (this.rollSeenAt == 0L) {
                var1.setQuiet(true);
             }
          }

          var1.setLastObservedAt(var3);
       } else {
          Integer var75 = var74.getCount();
          var11 = this.freshPost(var75);
          boolean var6;
          if (var1.getLastPresentAt() >= this.presentSince) {
             var6 = true;
          } else {
             var6 = false;
          }

          if (!var6) {
             this.visitFirstBadgeAt = var3;
          }

          long var12;
          long var68;
          var1.setAbsentSince(0L);
          var12 = 0L;
          label613:
          if (var6) {
             if (!var1.getLastPresent() && var1.getGoneSaved()) {
                var1.setGoneSaved(false);
                Integer var23 = var1.getGoneCount();
                var68 = var1.goneRollFrom();
                long var16 = var1.getGoneSureAt();
                boolean var10 = false;
                var16 = Math.max(var16, Math.max(var68, var1.getNextPostAfter()));
                if (var68 != 0L && var3 < var68 - 2000L) {
                   var5 = false;
                } else {
                   var5 = true;
                }

                boolean var7;
                if (var75 != null && var23 != null && var23 >= 6) {
                   var7 = true;
                } else {
                   var7 = false;
                }

                boolean var9;
                label596: {
                   if (var7) {
                      Intrinsics.checkNotNull(var75);
                      int var8 = var75;
                      Intrinsics.checkNotNull(var23);
                      if (var8 >= var23 - INSTANCE.dipAllowed(var23)) {
                         var9 = true;
                         break label596;
                      }
                   }

                   var9 = false;
                }

                boolean var45;
                if (var3 - var1.getGoneAt() <= 10000L) {
                   var45 = true;
                } else {
                   var45 = false;
                }

                if (var9 && var45) {
                   var45 = true;
                } else {
                   var45 = false;
                }

                label666: {
                   label583:
                   if (!var7 || var9) {
                      if (var11 && var23 != null) {
                         Intrinsics.checkNotNull(var75);
                         if (var75 < var23) {
                            break label583;
                         }
                      }

                      if (this.emptyBound(var1, var75, var3) <= var1.getGoneSureAt()) {
                         var9 = false;
                         break label666;
                      }
                   }

                   var9 = true;
                }

                label572: {
                   if (var7) {
                      if (INSTANCE.isCollapse(var75, var23)) {
                         var7 = true;
                         break label572;
                      }
                   }

                   var7 = false;
                }

                if (!var5 && var7) {
                   if (var1.getCovered() && var1.getGoneEntered()) {
                      var1.setPendingRoll(true);
                      var1.setPendingRollEntrants(var1.getGoneCount());
                   }

                   this.restoreGone(var1);
                   var12 = var1.getGoneSureAt();
                   String var91 = var1.getTag();
                   StringBuilder var112 = new StringBuilder();
                   var5 = true;
                   this.log(
                      var112.append("Stream ")
                         .append(var91)
                         .append(": badge back with ")
                         .append(var75)
                         .append(" entries (was ")
                         .append(var23)
                         .append(") - a new giveaway, so the last one rolled sooner than its window said")
                         .toString()
                   );
                } else if (!var5 || var45) {
                   String var24;
                   String var89;
                   label566: {
                      var24 = var1.getTag();
                      if (var75 != null) {
                                                  String var110 = " with " + var75.intValue() + " entries";
                         var89 = var110;
                         if (var110 != null) {
                            break label566;
                         }
                      }

                      var89 = "";
                   }

                   String var111;
                   label561: {
                      if (var23 != null) {
                                                  String var125 = " (was " + var23.intValue() + ")";
                         var111 = var125;
                         if (var125 != null) {
                            break label561;
                         }
                      }

                      var111 = "";
                   }

                   this.log("Stream " + var24 + ": badge back" + var89 + var111 + " - it was only covered, same giveaway");
                   this.restoreGone(var1);
                   Integer var90;
                   if (var75 == null) {
                      var90 = var1.getLastCount();
                   } else {
                      var90 = var75;
                   }

                   var1.setLastCount(var90);
                   var1.setPendingDropAt(0L);
                   var1.setPendingRoll(false);
                   this.rollSeenAt = 0L;
                   var5 = var10;
                } else if (var9) {
                   if (var1.getCovered() && var1.getGoneEntered()) {
                      var1.setPendingRoll(true);
                      var1.setPendingRollEntrants(var1.getGoneCount());
                   }

                   this.restoreGone(var1);
                   var12 = Math.max(var16, this.emptyBound(var1, var75, var3));
                   String var88 = var1.getTag();
                   this.log("Stream " + var88 + ": badge back with " + var75 + " entries (was " + var23 + ")");
                   var5 = true;
                } else {
                   this.restoreGone(var1);
                   this.rollSeenAt = 0L;
                   var1.setPendingRoll(false);
                   var1.setLastCount(var75);
                   if (var1.getEntered()) {
                      var1.setVerifyEntry(true);
                      var1.setUnsureAfter(var16);
                      var1.setUnsureSince(var3);
                   } else {
                      var1.setSeenAt(Math.max(var1.getSeenAt(), var3));
                      var1.setIdentityUnsure(true);
                   }

                   String var87;
                   String var124 = var1.getTag();
                   label550: {
                      if (var75 != null) {
                                                  String var22 = " with " + var75.intValue() + " entries";
                         var87 = var22;
                         if (var22 != null) {
                            break label550;
                         }
                      }

                      var87 = "";
                   }

                   String var109;
                   if (var1.getEntered()) {
                      var109 = "checking the card";
                   } else {
                      var109 = "keeping both possible";
                   }

                   this.log("Stream " + var124 + ": badge back" + var87 + " - same giveaway or a new one, " + var109);
                   var5 = var10;
                }
             } else {
                var5 = false;
             }

             Integer var92 = var1.getLastCount();
             boolean var42;
             if (var1.getPendingDropAt() != 0L && var75 != null && var92 != null && var75 < var92 - INSTANCE.dipAllowed(var92)) {
                var42 = true;
             } else {
                var42 = false;
             }

             boolean var47;
             if (var1.getBlindReading() && var75 != null && var92 != null && var75 < var92 - INSTANCE.dipAllowed(var92)) {
                var47 = true;
             } else {
                var47 = false;
             }

             if (var75 != null) {
                var1.setBlindReading(false);
             }

             if (!var5 && var75 != null && var92 != null && (INSTANCE.isCollapse(var75, var92) || var42 || var47)) {
                if (var75 * 4 <= var92 && var92 >= 24) {
                   var42 = true;
                } else {
                   var42 = false;
                }

                if (var1.getPendingDropAt() == 0L && var42) {
                   var12 = Math.max(this.lastSureSighting(var1), var1.getNextPostAfter());
                   String var114 = var1.getTag();
                   this.log("Stream " + var114 + ": entries " + var92 + " -> " + var75 + ", new giveaway");
                   var5 = true;
                   var68 = var3;
                   break label613;
                }

                if (var1.getPendingDropAt() != 0L) {
                   var12 = Math.max(var1.getPendingDropFrom(), Math.max(var1.getNextPostAfter(), var1.getPendingDropFresh()));
                   var68 = var1.getPendingDropAt();
                   String var113 = var1.getTag();
                   this.log("Stream " + var113 + ": entries " + var92 + " -> " + var75 + ", new giveaway");
                   var5 = true;
                   break label613;
                }

                var1.setPendingDropAt(var3);
                var1.setPendingDropFrom(this.lastSureSighting(var1));
                if (var11) {
                   var68 = this.freshBound(var1, var75, var3);
                } else {
                   var68 = 0L;
                }

                var1.setPendingDropFresh(var68);
             } else if (!var5 && var75 != null) {
                var1.setPendingDropAt(0L);
                var1.setLastCount(var75);
             }

             var68 = var3;
          } else {
             boolean var52 = false;
             var1.setGoneSaved(false);
             boolean var34;
             if (var1.getSeenAt() <= 0L && !var1.getEntered()) {
                var34 = false;
             } else {
                var34 = true;
             }

             Long var93 = var1.rollFrom();
             boolean var48;
             if (var34 && var93 != null && var3 < var93 - 2000L) {
                var48 = false;
             } else {
                var48 = true;
             }

             Integer var115 = var1.getLastCount();
             Integer var94 = var115;
             if (var115 == null) {
                var94 = var1.getGoneCount();
             }

             boolean var44;
             if (var75 != null && var94 != null && INSTANCE.isCollapse(var75, var94)) {
                var44 = true;
             } else {
                var44 = false;
             }

             if (!var48 && var44) {
                var12 = this.lastSureSighting(var1);
                var5 = true;
                var68 = var3;
             } else {
                label662: {
                   if (!var48) {
                      Integer var102;
                      if (var75 == null) {
                         var102 = var1.getLastCount();
                      } else {
                         var102 = var75;
                      }

                      var1.setLastCount(var102);
                   } else {
                      label647: {
                         if (!var34 && var1.getGoneSaved() && var1.getGoneEntered() && var75 != null) {
                            Integer gc = var1.getGoneCount();
                            if (gc != null && gc >= 6) {
                               if (var75 >= gc - INSTANCE.dipAllowed(gc)) {
                                  this.restoreGone(var1);
                                  var1.setLastCount(var75);
                                  String var101 = var1.getTag();
                                  var115 = var1.getGoneCount();
                                  this.log(
                                     "Stream "
                                        + var101
                                        + ": badge back with "
                                        + var75
                                        + " entries (was "
                                        + var115
                                        + ") - it was only covered, same giveaway, still in"
                                  );
                                  break label647;
                               }
                            }
                         }

                         if (!var34) {
                            HostBook.INSTANCE.giveaway(var1.getLink());
                            var1.setSeenAt(var3);
                            var68 = this.visitPostedAfter;
                            if (var11) {
                               var12 = this.freshBound(var1, var75, var3);
                            } else {
                               var12 = 0L;
                            }

                            String var126;
                            String var100;
                            label455: {
                               var1.setPostedAfter(Math.max(var68, Math.max(var12, this.emptyBound(var1, var75, var3))));
                               var1.setLastCount(var75);
                               var126 = var1.getTag();
                               if (var75 != null) {
                                                                    String var117 = " (" + var75.intValue() + " entries)";
                                  var100 = var117;
                                  if (var117 != null) {
                                     break label455;
                                  }
                               }

                               var100 = "";
                            }

                            String var118 = this.describeWindow(var1, var3);
                            this.log("Stream " + var126 + ": giveaway up" + var100 + " - " + var118);
                         } else {
                            if (var44 || var11 || !var1.getEntered() && this.emptyBound(var1, var75, var3) > var1.getLastPresentAt()) {
                               var12 = this.visitPostedAfter;
                               String var99 = " - ";
                               var12 = Math.max(var12, this.emptyBound(var1, var75, var3));
                               var5 = true;
                               var68 = var3;
                               break label662;
                            }

                            if (var1.getEntered()) {
                               var1.setVerifyEntry(true);
                               Integer var98;
                               if (var75 == null) {
                                  var98 = var1.getLastCount();
                               } else {
                                  var98 = var75;
                               }

                               var1.setLastCount(var98);
                            } else {
                               var1.setSeenAt(var3);
                               var1.setLastCount(var75);
                               var1.setBlockedTries(Math.min(var1.getBlockedTries(), 1));
                            }
                         }
                      }
                   }

                   var12 = 0L;
                   var68 = var3;
                   var5 = var52;
                }
             }
          }

          if (var5) {
             HostBook.INSTANCE.giveaway(var1.getLink());
             long var72 = var12;
             if (var11) {
                var72 = Math.max(var12, this.freshBound(var1, var75, var3));
             }

             this.holdHereUntil = 0L;
             if (this.rollSeenAt != 0L) {
                var12 = var3 - this.rollSeenAt;
                StreamStats.INSTANCE.recordRepost(var1.getLink(), var12);
                this.stats.repostSeen(var12);
                String var103 = var1.getTag();
                var12 /= (long)1000;
                this.log("Stream " + var103 + ": reposted " + var12 + "s after the roll");
             }

             if (var1.getEntered() && !var1.getPendingRoll()) {
                long var18 = this.presentSince;
                Long var104 = var1.rollFrom();
                if (var104 != null) {
                   var12 = var104;
                } else {
                   var12 = var1.getSeenAt();
                }

                if (var18 > var12 && !var6) {
                   missedRoll$default(this, var1, var3, null, 4, null);
                } else {
                   this.stats.attended(this.known(var1), var3, var3 - this.presentSince);
                   HostBook var120 = HostBook.INSTANCE;
                   String var105 = var1.getLink();
                   if (this.known(var1) == RunStats.Known.SURE) {
                      var11 = true;
                   } else {
                      var11 = false;
                   }

                   var120.attended(var105, var11);
                }
             }

             String var106;
             String var127;
             label434: {
                this.commitRoll(var1);
                var1.setSuspect(var1.getEntered());
                this.saveForSuspect(var1);
                var1.setIdentityUnsure(false);
                var1.setAwayCheck(false);
                var1.setUnsureSince(0L);
                var1.setTitle(null);
                var1.setPostedAt(0L);
                var1.setPostedAfter(var72);
                var1.setSeenAt(var68);
                var1.setPostedBy(0L);
                var1.setClocked(false);
                var1.setCurveStep(-1);
                var1.getReadings().clear();
                var1.setEntered(false);
                var1.setEnteredAt(0L);
                var1.setEntryFailures(0);
                var1.setBlockedTries(0);
                var1.setPendingDropAt(0L);
                var1.setLastCount(var75);
                this.rollSeenAt = 0L;
                var127 = var1.getTag();
                if (var75 != null) {
                                      String var121 = " (" + var75.intValue() + " entries)";
                   var106 = var121;
                   if (var121 != null) {
                      break label434;
                   }
                }

                var106 = "";
             }

             String var122 = this.describeWindow(var1, var3);
             this.log("Stream " + var127 + ": new giveaway" + var106 + " - " + var122);
          } else if (var1.getSeenAt() == 0L) {
             var1.setSeenAt(var3);
             var1.setPostedAfter(Math.max(var1.getPostedAfter(), var1.getNextPostAfter()));
          }

          boolean var38;

          boolean var39;

          label429: {
             var12 = 0L;
             var1.setCovered(false);
             this.countClock(var1, var75, var3);
             var1.setQuiet(false);
             var1.setLastPresent(true);
             var1.setLastPresentAt(var3);
             var1.setLastObservedAt(var3);
             if (var1.exact()) {
                label426: {
                   Long var76 = var1.windowFrom();
                   if (var76 != null) {
                      boolean var37;
                      if (var3 >= var76.longValue() - VERIFY_CUTOFF_MS) {
                         var37 = true;
                      } else {
                         var37 = false;
                      }

                      if (var37) {
                         var38 = true;
                         break label426;
                      }
                   }

                   var38 = false;
                }

                if (var38) {
                   Long var77 = var1.rollBy();
                   if (var77 != null) {
                      var12 = var77;
                   }

                   if (var3 <= var12 + ROLL_PRESENCE_AFTER_MS) {
                      var39 = true;
                      break label429;
                   }
                }
             }

             var39 = false;
          }

          if (var1.getVerifyEntry() && var3 >= var1.getRetryAfter() && (!var1.getEntered() || !var39)) {
             var1.setVerifyEntry(false);
             if (var1.getEntered()) {
                this.verifyStillIn(var1, var2);
             }
          }

          if (!var1.getEntered() && var3 >= var1.getRetryAfter() && (var1.getAwayCheck() || !var1.cantEnter() && !this.rollCallsAway(var1, var3))) {
             this.entering = true;
             this.env.startEntry();
          }
       }
    }

    private final void countClock(Slot here, Integer count, long now) {
        if (count == null || here.getIdentityUnsure()) {
            return;
        }
        if (here.getPostedAt() > 0) {
            long age = now - here.getPostedAt();
            int step = (int) (age / 20000);
            boolean narrower = 0 <= age && age < 300000;
            if (narrower && step != here.getCurveStep()) {
                here.setCurveStep(step);
                StreamStats.INSTANCE.recordCount(here.getLink(), age, count.intValue());
                return;
            }
            return;
        }
        Pair last = (Pair) CollectionsKt.lastOrNull((List) here.getReadings());
        if ((last == null || now - ((Number) last.getFirst()).longValue() >= 10000) && here.getReadings().size() < 40) {
            here.getReadings().add(TuplesKt.to(Long.valueOf(now), count));
        }
        if (here.getClocked() || here.getSeenAt() == 0) {
            return;
        }
        if (here.getSuspect()) {
            return;
        }
        here.setClocked(true);
        LongRange ages = StreamStats.INSTANCE.ageRange(here.getLink(), count.intValue());
        if (ages == null) {
            return;
        }
        long after = now - ages.getLast();
        long by = now - ages.getFirst();
        if (by >= here.getPostedAfter() && after <= here.getSeenAt()) {
            boolean narrower = !(after <= here.getPostedAfter() && by >= here.getSeenAt());
            if (narrower) {
                here.setPostedAfter(Math.max(here.getPostedAfter(), after));
                here.setPostedBy(by);
                long j = 1000;
                log("Stream " + here.getTag() + ": " + count + " entries - by this host's past giveaways, up " + (ages.getFirst() / j) + "-" + (ages.getLast() / j) + "s, so " + describeWindow(here, now));
            }
        }
    }

    private final void badgeWentMissing(Slot here, long now) {
        String str;
        boolean z = false;
        here.setLastPresent(false);
        here.setGoneSureAt(here.getPendingDropAt() != 0 ? Math.min(here.getPendingDropFrom(), lastSureSighting(here)) : lastSureSighting(here));
        here.setPendingDropAt(0L);
        here.setGoneSaved(true);
        here.setGoneAt(here.getAbsentSince());
        here.setGoneCount(here.getLastCount());
        here.setGoneEntered(here.getEntered());
        here.setGonePostedAt(here.getPostedAt());
        here.setGonePostedAfter(here.getPostedAfter());
        here.setGoneSeenAt(here.getSeenAt());
        here.setGoneEnteredAt(here.getEnteredAt());
        Long from = here.rollFrom();
        Long by = here.rollBy();
        boolean beforeRoll = from != null && here.getAbsentSince() < from.longValue() - 2000;
        if (!here.exact() && by != null && here.getAbsentSince() < by.longValue()) {
            z = true;
        }
        boolean maybeRolled = z;
        if (beforeRoll) {
            here.setCovered(true);
            String tag = here.getTag();
            Companion companion = INSTANCE;
            Intrinsics.checkNotNull(from);
            log("Stream " + tag + ": badge covered " + companion.clock(from.longValue() - now) + " before the earliest it can roll - not a roll" + (here.getEntered() ? ", still in" : ""));
            return;
        }
        if (maybeRolled) {
            here.setCovered(true);
            if (here.getLastPresentAt() >= this.presentSince) {
                this.rollSeenAt = here.getAbsentSince();
            }
            String tag2 = here.getTag();
            if (unseenSinceArriving(here)) {
                str = "no badge since arriving - it rolled while the bot was away, or it is covered. Looking " + INSTANCE.clock((this.presentSince + ARRIVED_NO_BADGE_MS) - now) + " more";
            } else if (here.getEntered()) {
                Companion companion2 = INSTANCE;
                Intrinsics.checkNotNull(by);
                str = "badge gone - covered or rolled, staying and still counted as in until it is back or " + companion2.clock(by.longValue() - now) + " has passed";
            } else {
                str = "badge gone - covered or rolled";
            }
            log("Stream " + tag2 + ": " + str);
            return;
        }
        rolled$default(this, here, here.getAbsentSince(), "badge gone at its roll time", false, 8, null);
    }

    private final boolean unseenSinceArriving(Slot here) {
        if (here.getLastPresentAt() < this.presentSince) {
            Long rollFrom = here.rollFrom();
            if ((rollFrom != null ? rollFrom.longValue() : 0L) <= this.presentSince) {
                return true;
            }
        }
        return false;
    }

    private final long lastSureSighting(Slot here) {
        return here.sureSighting();
    }

    private final void restoreGone(Slot here) {
        here.setEntered(here.getGoneEntered());
        here.setPostedAt(here.getGonePostedAt());
        here.setPostedAfter(here.getGonePostedAfter());
        here.setSeenAt(here.getGoneSeenAt());
        here.setEnteredAt(here.getGoneEnteredAt());
    }

    private final void saveForSuspect(Slot here) {
        here.setSavedPostedAt(here.getPostedAt());
        here.setSavedPostedAfter(here.getPostedAfter());
        here.setSavedSeenAt(here.getSeenAt());
        here.setSavedEnteredAt(here.getEnteredAt());
    }

    private final void restoreSuspect(Slot here) {
        here.setPostedAt(here.getSavedPostedAt());
        here.setPostedAfter(here.getSavedPostedAfter());
        here.setSeenAt(here.getSavedSeenAt());
        if (here.getSavedEnteredAt() > 0) {
            here.setEnteredAt(here.getSavedEnteredAt());
        }
    }

    private final void expireIfPast(Slot here, long now) {
        Long rollBy;
        if (here.getCovered() || (rollBy = here.rollBy()) == null) {
            return;
        }
        long by = rollBy.longValue();
        if (now <= 30000 + by) {
            return;
        }
        if (here.getSeenAt() == 0 && here.getPostedAt() == 0 && !here.getEntered()) {
            return;
        }
        Long rollFrom = here.rollFrom();
        long after = Math.max(rollFrom != null ? rollFrom.longValue() : 0L, Math.max(here.getSeenAt(), here.getPostedAt()));
        if (here.getEntered()) {
            missedRoll$default(this, here, now, null, 4, null);
        }
        log("Stream " + here.getTag() + ": its giveaway has rolled by now" + (here.getEntered() ? " (roll not seen)" : ""));
        here.clearGiveaway();
        here.setNextPostAfter(Math.max(here.getNextPostAfter(), after));
        here.setLastCount(null);
    }

    static /* synthetic */ void rolled$default(Rotation rotation, Slot slot, long j, String str, boolean z, int i, Object obj) {
        if ((i & 8) != 0) {
            z = false;
        }
        rotation.rolled(slot, j, str, z);
    }

    private final void rolled(Slot here, long at, String why, boolean certain) {
        long after;
        boolean watched = here.getLastPresentAt() >= this.presentSince;
        long lastUp = here.getLastPresentAt();
        Long rollFrom = here.rollFrom();
        long opened = rollFrom != null ? rollFrom.longValue() : 0L;
        long after2 = Math.max(lastUp, certain ? Math.min(opened, at) : opened);
        Long rollBy = here.rollBy();
        long heldTill = (rollBy != null ? rollBy.longValue() : 0L) + ROLL_PRESENCE_AFTER_MS;
        if (watched && here.getGoneEntered() && !certain && heldTill - at <= HOLD_AFTER_ROLL_MAX_MS) {
            this.holdHereUntil = Math.max(this.holdHereUntil, heldTill);
        }
        if (watched) {
            here.setPendingKnown(known(here));
            here.setPendingRollAt(at);
            here.setPendingWaitMs(at - this.presentSince);
            after = after2;
        } else if (here.getEntered()) {
            after = after2;
            missedRoll$default(this, here, at, null, 4, null);
        } else {
            after = after2;
        }
        Long valueOf = Long.valueOf(here.getAbsentSince());
        long it = valueOf.longValue();
        if (!(it > lastUp)) {
            valueOf = null;
        }
        long goneAt = valueOf != null ? valueOf.longValue() : at;
        if (watched && goneAt - lastUp <= 3000 && !here.getIdentityUnsure() && !here.getSuspect()) {
            if (!here.getReadings().isEmpty()) {
                long postedAt = ((lastUp + goneAt) / 2) - 300000;
                StreamStats streamStats = StreamStats.INSTANCE;
                String link = here.getLink();
                Iterable $this$map$iv = here.getReadings();
                Collection destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                Iterable $this$mapTo$iv$iv = $this$map$iv;
                for (Object item$iv$iv : $this$mapTo$iv$iv) {
                    Pair pair = (Pair) item$iv$iv;
                    long t = ((Number) pair.component1()).longValue();
                    int count = ((Number) pair.component2()).intValue();
                    destination$iv$iv.add(TuplesKt.to(Long.valueOf(t - postedAt), Integer.valueOf(count)));
                    postedAt = postedAt;
                    $this$mapTo$iv$iv = $this$mapTo$iv$iv;
                }
                streamStats.recordCounts(link, (List) destination$iv$iv);
            }
        }
        here.clearGiveaway();
        here.setNextPostAfter(Math.max(here.getNextPostAfter(), after));
        if (!watched) {
            log("Stream " + here.getTag() + ": no badge here - its giveaway rolled while the bot was away");
            return;
        }
        this.rollSeenAt = at;
        if (here.getGoneEntered()) {
            here.setPendingRoll(true);
            here.setPendingRollEntrants(here.getGoneCount());
        }
        log("Stream " + here.getTag() + ": " + why);
    }

    private final boolean freshPost(Integer count) {
        return count != null && count.intValue() <= 5;
    }

    private final long freshBound(Slot here, Integer count, long now) {
        boolean drawn = here.getLastPresentAt() >= this.presentSince || now - this.presentSince >= BADGE_RENDER_GRACE_MS;
        if (drawn && count != null && count.intValue() == 0) {
            return now - 3000;
        }
        if (!drawn) {
            if ((count != null ? count.intValue() : Integer.MAX_VALUE) > 1) {
                return this.visitOpenedAt - 10000;
            }
        }
        return now - 10000;
    }

    private final long emptyBound(Slot here, Integer count, long now) {
        long at = here.getLastEmptyAt();
        if (at == 0) {
            return 0L;
        }
        if (at >= this.presentSince && count != null && count.intValue() > 5 + ((20 * (now - at)) / 1000)) {
            return 0L;
        }
        return at;
    }

    private final boolean nothingPostedYet(Slot slot) {
        return !slot.getLastPresent() && slot.getLastPresentAt() < this.presentSince;
    }

    private final String shownSeller(Screen screen) {
        List parts;
        String header = screen.header();
        if (header == null || (parts = StringsKt.split((CharSequence) header, new char[]{'|'}, false, 0)) == null || parts.size() < 2 || !new Regex("\\d(\\.\\d)?").matches(StringsKt.trim((CharSequence) parts.get(1)).toString())) {
            return null;
        }
        String it = StringsKt.trim((CharSequence) parts.get(0)).toString();
        if (Streams.INSTANCE.isSellerName(it)) {
            return it;
        }
        return null;
    }

    private final String knownName(Slot slot) {
        String profile = this.exactNames ? slot.getProfile() : null;
        if (profile != null) {
            return profile;
        }
        String seller = slot.getSeller();
        return seller == null ? slot.getProfile() : seller;
    }

    private final boolean onScreen(Slot slot, Screen screen) {
        String header;
        String substringBefore$default;
        String shown;
        String seller = knownName(slot);
        if (seller == null || !screen.chatBox() || screen.ended() || (header = screen.header()) == null || (substringBefore$default = StringsKt.substringBefore(header, '|', header)) == null || (shown = StringsKt.trim((CharSequence) substringBefore$default).toString()) == null) {
            return false;
        }
        return StringsKt.equals(shown, seller, true);
    }

    private final void verifyStillIn(Slot here, Screen screen) {
        boolean z;
        Boolean badgeSaysIn = screen.badgeSaysIn();
        if (!Intrinsics.areEqual((Object) badgeSaysIn, (Object) true)) {
            if (Intrinsics.areEqual((Object) badgeSaysIn, (Object) false)) {
                log("Stream " + here.getTag() + ": badge shows no tick - a new giveaway, entering it");
                Long rollFrom = here.rollFrom();
                newGiveawaySinceLastVisit(here, rollFrom != null ? rollFrom.longValue() : 0L);
                return;
            }
            if (badgeSaysIn == null) {
                log("Stream " + here.getTag() + ": checking the card that the bot is still in");
                if (here.getUnsureSince() < this.presentSince) {
                    long j = this.visitPostedAfter;
                    Long rollFrom2 = here.rollFrom();
                    here.setUnsureAfter(Math.max(j, rollFrom2 != null ? rollFrom2.longValue() : 0L));
                    Long valueOf = Long.valueOf(here.getLastObservedAt());
                    long it = valueOf.longValue();
                    if (it >= this.presentSince) {
                        z = true;
                    } else {
                        z = false;
                    }
                    if (!z) {
                        valueOf = null;
                    }
                    here.setUnsureSince(valueOf != null ? valueOf.longValue() : this.visitFirstBadgeAt);
                }
                here.setSuspect(true);
                here.setAwayCheck(true);
                saveForSuspect(here);
                here.setEntered(false);
                return;
            }
            return;
        }
        log("Stream " + here.getTag() + ": badge shows the tick, still in - card left shut");
    }

    private final void newGiveawaySinceLastVisit(Slot here, long oldRollFrom) {
        long longValue;
        boolean checking = here.getUnsureSince() >= this.presentSince;
        here.setEntered(false);
        here.setEnteredAt(0L);
        here.setPostedAt(0L);
        here.setPostedAfter(Math.max(checking ? here.getUnsureAfter() : this.visitPostedAfter, oldRollFrom));
        if (checking) {
            longValue = here.getUnsureSince();
        } else {
            Long valueOf = Long.valueOf(this.visitFirstBadgeAt);
            long it = valueOf.longValue();
            if (!(it >= this.presentSince)) {
                valueOf = null;
            }
            longValue = valueOf != null ? valueOf.longValue() : here.getLastPresentAt();
        }
        here.setSeenAt(longValue);
        here.setPostedBy(0L);
        here.setClocked(false);
        here.setCurveStep(-1);
        here.getReadings().clear();
        here.setEntryFailures(0);
        here.setTitle(null);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r11v1 */
    /* JADX WARN: Type inference failed for: r11v2, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r11v3 */
    /* Code decompiled incorrectly (type) */
    public final void entryFinished(EntryResult var1, long var2) {
       Intrinsics.checkNotNullParameter(var1, "result");
       this.entering = false;
       Rotation.Slot var12 = this.current;
       if (var12 != null) {
          String var10 = var1.getTitle();
          if (var10 != null) {
             var10 = INSTANCE.giveawayNumber(var10);
          } else {
             var10 = null;
          }

          String var13 = var12.getTitle();
          if (var10 != null && var13 != null && !Intrinsics.areEqual(var10, var13) && !var12.getSuspect()) {
             String var11 = var12.getTag();
             this.log("Stream " + var11 + ": the card now says #" + var10 + ", not #" + var13 + " - a new giveaway");
             long var8 = var12.getTitleAt();
             Long var31 = var12.rollFrom();
             long var6;
             if (var31 != null) {
                var6 = var31;
             } else {
                var6 = 0L;
             }

             var6 = Math.max(var8, Math.max(var6, var12.getNextPostAfter()));
             boolean var5 = var12.getEntered();
             var12.clearGiveaway();
             var12.setPostedAfter(var6);
             Long var32 = var1.getReadAt();
             var6 = var32.longValue();
             boolean var4;
             if (var6 > 0L) {
                var4 = true;
             } else {
                var4 = false;
             }

             if (!var4) {
                var32 = null;
             }

             if (var32 != null) {
                var6 = var32;
             } else {
                var6 = var2;
             }

             var12.setSeenAt(var6);
             if (var5 && var1.getFirstCard() == CardState.SPENT) {
                var12.setEntered(true);
             }
          }

          if (var10 != null) {
             if (!Intrinsics.areEqual(var12.getTitle(), var10)) {
                Long var33 = var1.getReadAt();
                long var20 = var33.longValue();
                boolean var14;
                if (var20 > 0L) {
                   var14 = true;
                } else {
                   var14 = false;
                }

                if (!var14) {
                   var33 = null;
                }

                if (var33 != null) {
                   var20 = var33;
                } else {
                   var20 = var2;
                }

                var12.setTitleAt(var20);
             }

             var12.setTitle(var10);
          }

          if (var12.getAwayCheck()) {
             this.stats.cardChecked();
          }

          long savedFrom = var12.getSavedPostedAt() > 0L ? 300000L + var12.getSavedPostedAt()
             : var12.getSavedPostedAfter() > 0L ? 300000L + var12.getSavedPostedAfter() : 0L;
          boolean beforeItsRoll = var12.getAwayCheck() && var1.getFirstCard() == CardState.LIVE && var2 < savedFrom - 2000L;
          boolean otherNumber = var10 != null && var13 != null && !Intrinsics.areEqual(var10, var13);
          if (beforeItsRoll && !otherNumber) {
             // It cannot have rolled yet, so this is the giveaway the bot entered: only the entry is gone.
             this.restoreSuspect(var12);
             this.log("Stream " + var12.getTag() + ": the entry was lost while the bot was away - same giveaway, "
                + (var1.getInGiveaway() ? "entered again" : "not in it yet") + ", timer kept; " + this.describeWindow(var12, var2));
          } else if (beforeItsRoll) {
             long before = var12.getSavedPostedAt() > 0L ? var12.getSavedPostedAt() : var12.getSavedPostedAfter();
             this.newGiveawaySinceLastVisit(var12, 0L);
             var12.setPostedAfter(before);
             var12.setTitle(var10);
             this.log("Stream " + var12.getTag() + ": giveaway #" + var13 + " ended early, #" + var10 + " is up now - "
                + this.describeWindow(var12, var2));
          } else if (var12.getAwayCheck() && var1.getFirstCard() == CardState.LIVE) {
             missedRoll$default(this, var12, var2, null, 4, null);
             long var22;
             if (var12.getSavedPostedAt() > 0L) {
                var22 = 300000L + var12.getSavedPostedAt();
             } else if (var12.getSavedPostedAfter() > 0L) {
                var22 = 300000L + var12.getSavedPostedAfter();
             } else {
                var22 = 0L;
             }

             this.newGiveawaySinceLastVisit(var12, var22);
             var10 = var12.getTag();
             String var34 = this.describeWindow(var12, var2);
             this.log("Stream " + var10 + ": a new giveaway since the bot was here - " + var34);
          }

          Rotation.Snapshot var25 = var12.getAssumedRolled();
          if (var25 != null) {
             if (!var12.getEntered() && var1.getFirstCard() == CardState.SPENT && var2 <= var12.getAssumedRolledBy()) {
                var12.setPostedAt(var25.getPostedAt());
                var12.setPostedAfter(var25.getPostedAfter());
                var12.setSeenAt(var25.getSeenAt());
                var12.setEnteredAt(var25.getEnteredAt());
                var12.setEntered(true);
                var12.setIdentityUnsure(false);
                String var35 = var12.getTag();
                var10 = this.describeWindow(var12, var2);
                this.log("Stream " + var35 + ": the card says already in - it was covered, not rolled; " + var10);
             }

             if (var1.getFirstCard() != CardState.UNKNOWN) {
                var12.setAssumedRolled(null);
             }
          }

          if (var1.getFirstCard() == CardState.SPENT && !var12.getEntered() && !var12.getSuspect() && !var12.getAwayCheck()) {
             var10 = var12.getTag();
             this.log(
                "Stream "
                   + var10
                   + ": You were already in this giveaway, but the bot has no record of entering it: entered by hand, or before the bot restarted"
             );
          }

          if (var1.getInGiveaway() && var1.getFirstCard() == CardState.LIVE) {
             this.stats.entered();
             HostBook.INSTANCE.entered(var12.getLink());
          }

          if (var1.getEntryFailed()) {
             this.stats.entryFailed();
          }

          if (var1.getInGiveaway()) {
             if (!var12.getEntered()) {
                var12.setEnteredAt(var2);
             }

             var12.setEntered(true);
             var12.setEntryFailures(0);
             var12.setBlockedTries(0);
             if (var12.getSeenAt() == 0L) {
                var12.setSeenAt(var2);
             }
          } else if (!var1.getInterrupted()) {
             var12.setRetryAfter(var2 + 10000L);
          }

          if (var1.getFailed() && !var1.getInterrupted()) {
             var12.setRetryAfter(var2 + 10000L);
          }

          if (var1.getBlocked() && (!var12.getAwayCheck() || var1.getFirstCard() == CardState.LIVE)) {
             var12.setBlockedTries(var12.getBlockedTries() + 1);
             if (var12.getBlockedTries() == 2) {
                HostBook.INSTANCE.blocked(var12.getLink());
             }
          }

          if (var1.getEntryFailed()) {
             var12.setEntryFailures(var12.getEntryFailures() + 1);
             if (var12.getEntryFailures() >= 3) {
                var10 = var12.getTag();
                int var15 = var12.getEntryFailures();
                this.log("Stream " + var10 + ": " + var15 + " entries in a row did not take, retrying in a minute");
                var12.setRetryAfter(60000L + var2);
             }
          }

          if (var12.getSuspect() && var1.getFirstCard() == CardState.SPENT) {
             this.restoreSuspect(var12);
             var12.setIdentityUnsure(false);
             var10 = var12.getTag();
             this.log("Stream " + var10 + ": still the same giveaway, already in");
          } else if (var12.getAwayCheck() && var1.getFirstCard() == CardState.UNKNOWN) {
             var12.setEntered(true);
             this.restoreSuspect(var12);
             var12.setIdentityUnsure(true);
             if (!var1.getInterrupted()) {
                var12.setUnreadableChecks(var12.getUnreadableChecks() + 1);
             }

             boolean var16;
             if (var12.getUnreadableChecks() < 2) {
                var16 = true;
             } else {
                var16 = false;
             }

             var12.setVerifyEntry(var16);
             String var36 = var12.getTag();
             if (var1.getInterrupted()) {
                var10 = "card check cut short - Whatnot left the screen. Still counting as in, checking again once it is back";
             } else if (var12.getVerifyEntry()) {
                var10 = "could not read the card, still counting as in - looking again shortly";
             } else {
                var10 = "could not read the card again, still counting as in - not opening it again this visit";
             }

             this.log("Stream " + var36 + ": " + var10);
          }

          if (var1.getFirstCard() != CardState.UNKNOWN) {
             var12.setUnreadableChecks(0);
          }

          var12.setSuspect(false);
          var12.setAwayCheck(false);
          var12.setUnsureSince(0L);
          if (var1.getUnverified()) {
             var12.setVerifyEntry(true);
          }

          var12.setSettleUntil(4000L + var2);
          var12.setBlindReading(true);
          var12.setPendingDropAt(0L);
          var12.setAbsentSince(0L);
          var12.setLastPresent(true);
       }
    }

    /** The badge here opens an item page instead of the entry card: no more tries on this giveaway. */
    public final void markCantEnter() {
        Slot here = this.current;
        if (here == null) return;
        if (here.getBlockedTries() < 2) {
            here.setBlockedTries(2);
            HostBook.INSTANCE.blocked(here.getLink());
        }
        here.setLastPresent(true);
    }

    public final void entryAbandoned() {
        this.entering = false;
    }

    private final void markEnded(Slot slot, long now) {
        String str;
        String tag = slot.getTag();
        if (slot.getProfile() != null) {
            str = "for a new one in " + INSTANCE.hours(PROFILE_RECHECK_MS);
        } else {
            str = "it again in 1 hour";
        }
        log("Stream " + tag + ": show has ended, checking " + str);
        HostBook.INSTANCE.offline(slot.getLink());
        slot.setEndedAt(now);
        slot.setRecheckAt(0L);
        slot.setListedLate(false);
        slot.clearGiveaway();
        slot.setLastPresent(false);
        slot.setLastVisitedAt(now);
        if (slot == this.current) {
            this.rollSeenAt = 0L;
        }
    }

    /** A host that reposts within this long after a roll keeps its timer chain going. */
    public static final long CHAIN_REPOST_MS = 15000L;

    /**
     * What catching this stream's roll is worth to the planner. A roll on a host that reposts
     * within [CHAIN_REPOST_MS] counts double: being there for it also catches the repost, which
     * times that host's next roll to the second - so missing it costs the next timer too.
     * Simulated over 80 paired hour-long runs in each of 12 setups it never lost rolls, and on
     * fast-reposting hosts it added 0.9-1.7 rolls an hour.
     */
    private final double worth(Slot slot) {
        double base = slot.getStarred() ? 1000.0d : 1.0d;
        StreamStats.Stats stats = StreamStats.INSTANCE.get(slot.getLink());
        Long typical = stats.getTypicalRepostMs();
        if (typical != null && typical.longValue() <= CHAIN_REPOST_MS) {
            return base * 2.0d;
        }
        // A host with no known timer only ever shows a wide window, so its roll is uncertain in
        // time: worth less than a timed host's near-certain roll, so the bot does not leave a sure
        // roll to sit on it. Still entered when convenient, just not chased. Once it is judged a
        // non-reposter it is an ordinary (not extra-penalised) roll.
        // Exception: if this host has a sure roll RIGHT NOW (seen posted, so exact()), that roll IS
        // timed - value it at full worth so the bot does not wander off and miss it just because it
        // has not yet learned the host's typical repost (needs NO_REPOST_HABIT reposts).
        if (typical == null && stats.getNoReposts() < NO_REPOST_HABIT && !slot.exact()) {
            return base * UNTIMED_WORTH;
        }
        return base;
    }

    public final long repostWaitMs(Slot slot) {
        Intrinsics.checkNotNullParameter(slot, "slot");
        StreamStats.Stats stats = StreamStats.INSTANCE.get(slot.getLink());
        Long typicalRepostMs = stats.getTypicalRepostMs();
        if (typicalRepostMs != null) {
            long it = typicalRepostMs.longValue();
            return RangesKt.coerceIn(((5 * it) / 4) + 2000, 8000L, REPOST_WAIT_MAX_MS);
        }
        if (!stats.getRepostDelays().isEmpty() || stats.getNoReposts() < 3) {
            return this.mode == Mode.FAST_FURIOUS ? FF_REPOST_WAIT_MS : REPOST_WAIT_MS;
        }
        return 8000L;
    }

    private final RunStats.Known known(Slot slot) {
        Long rollFrom = slot.rollFrom();
        if (rollFrom == null) {
            return RunStats.Known.ANY;
        }
        long from = rollFrom.longValue();
        if (slot.exact()) {
            return RunStats.Known.SURE;
        }
        Long rollBy = slot.rollBy();
        return (rollBy != null ? rollBy.longValue() : from) - from <= NARROW_WINDOW_MS ? RunStats.Known.TIMED : RunStats.Known.WINDOW;
    }

    static /* synthetic */ void missedRoll$default(Rotation rotation, Slot slot, long j, String str, int i, Object obj) {
        if ((i & 4) != 0) {
            str = null;
        }
        rotation.missedRoll(slot, j, str);
    }

    private final void missedRoll(Slot slot, long now, String why) {
        Long from = slot.rollFrom();
        if (slot == this.current && this.navigatingTo == null && from != null && this.presentSince <= from.longValue()) {
            this.stats.attended(known(slot), from.longValue(), from.longValue() - this.presentSince);
            HostBook.INSTANCE.attended(slot.getLink(), known(slot) == RunStats.Known.SURE);
            return;
        }
        Long rollBy = slot.rollBy();
        long at = rollBy != null ? rollBy.longValue() : now;
        RunStats.Known known = known(slot);
        String reason = why == null ? this.stats.clashed(at) ? "at another roll" : "elsewhere" : why;
        this.stats.missed(known, slot.getLabel(), reason);
        HostBook.INSTANCE.missed(slot.getLink());
        log("Stream " + slot.getTag() + ": missed its roll - " + known.getLabel() + ", the bot was " + reason);
    }

    private final void recordTime(long now) {
        int count$iv;
        int count$iv2;
        if (this.slots.isEmpty()) {
            return;
        }
        Slot on = this.current;
        if (on != null && this.navigatingTo == null) {
            HostBook.INSTANCE.present(on.getLink(), RangesKt.coerceIn(now - this.lastPresentTick, 0L, ENTRY_SEQUENCE_MS));
        }
        this.lastPresentTick = now;
        String doing = new Regex("^LEAVING FOR .*").replace(new Regex("^(GOING TO|OPENING) .*").replace(StringsKt.substringBefore(boardAction(now).getLabel(), " ·", boardAction(now).getLabel()), "MOVING"), "IDLE, LEAVING SOON");
        Iterable $this$filter$iv = this.slots;
        Collection destination$iv$iv = new ArrayList();
        Iterator it = $this$filter$iv.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            Object element$iv$iv = it.next();
            Slot it2 = (Slot) element$iv$iv;
            if (it2.getEntered() && it2.timed(now) && !it2.ended(now)) {
                destination$iv$iv.add(element$iv$iv);
            }
        }
        List inRolls = (List) destination$iv$iv;
        RunStats runStats = this.stats;
        List $this$count$iv = inRolls;
        if (($this$count$iv instanceof Collection) && $this$count$iv.isEmpty()) {
            count$iv = 0;
        } else {
            count$iv = 0;
            for (Object element$iv : $this$count$iv) {
                if (((Slot) element$iv).exact() && (count$iv = count$iv + 1) < 0) {
                    CollectionsKt.throwCountOverflow();
                }
            }
        }
        List $this$count$iv2 = inRolls;
        if (($this$count$iv2 instanceof Collection) && $this$count$iv2.isEmpty()) {
            count$iv2 = 0;
        } else {
            count$iv2 = 0;
            for (Object element$iv2 : $this$count$iv2) {
                Slot it3 = (Slot) element$iv2;
                if (((it3.exact() || !narrowWindow(it3, now)) ? null : 1) != null && (count$iv2 = count$iv2 + 1) < 0) {
                    CollectionsKt.throwCountOverflow();
                }
            }
        }
        runStats.tick(now, doing, count$iv, count$iv2, inRolls.size());
    }

    private final void commitRoll(Slot slot) {
        if (slot.getPendingRoll()) {
            slot.setPendingRoll(false);
            StreamStats.INSTANCE.recordRoll(slot.getLink(), slot.getPendingRollEntrants());
            RunStats runStats = this.stats;
            RunStats.Known pendingKnown = slot.getPendingKnown();
            Long valueOf = Long.valueOf(slot.getPendingRollAt());
            long it = valueOf.longValue();
            if (!(it > 0)) {
                valueOf = null;
            }
            runStats.attended(pendingKnown, valueOf != null ? valueOf.longValue() : 0L, slot.getPendingWaitMs());
            HostBook.INSTANCE.attended(slot.getLink(), slot.getPendingKnown() == RunStats.Known.SURE);
            slot.setPendingRollAt(0L);
            int attended = StreamStats.INSTANCE.get(slot.getLink()).getRollsAttended();
            log("Stream " + slot.getTag() + ": roll attended while in it (#" + attended + " on this stream)");
        }
    }

    private final String describeWindow(Slot slot, long now) {
        Long from = slot.rollFrom();
        Long by = slot.rollBy();
        if (by == null) {
            return "roll time unknown";
        }
        if (slot.exact()) {
            return "rolls in " + INSTANCE.clock((from != null ? from.longValue() : by.longValue()) - now);
        }
        if (from == null || from.longValue() <= now) {
            return "could roll any moment, by " + INSTANCE.clock(by.longValue() - now) + " at the latest";
        }
        if (by.longValue() - from.longValue() <= NARROW_WINDOW_MS) {
            long mid = (from.longValue() + by.longValue()) / 2;
            return "rolls in about " + INSTANCE.clock(mid - now) + " (window " + INSTANCE.clock(by.longValue() - from.longValue()) + ")";
        }
        return "rolls between " + INSTANCE.clock(from.longValue() - now) + " and " + INSTANCE.clock(by.longValue() - now) + " from now";
    }

    public final Slot chooseStream(Slot here, long now) {
        Slot patrolStop;
        Intrinsics.checkNotNullParameter(here, "here");
        if (now < this.holdHereUntil) {
            return here;
        }
        Slot first = firstRoll(here, now);
        if (first == null) {
            return ((this.rollSeenAt == 0 || now - this.rollSeenAt >= repostWaitMs(here) + 3000) && checkDone(here, now) && (patrolStop = patrolStop(here, now)) != null) ? patrolStop : here;
        }
        Slot it = greyCheck(here, now);
        if (it != null) {
            return it;
        }
        if (first != here && !finishHereFirst(here, first, now)) {
            return first;
        }
        return here;
    }

    public final boolean checkDone(Slot here, long now) {
        Intrinsics.checkNotNullParameter(here, "here");
        if (here.ended(now)) {
            return true;
        }
        return (!here.getLastPresent() || here.getLastPresentAt() < this.presentSince) ? now - this.presentSince >= CHECK_MS : here.getEntered() || here.cantEnter() || here.getRetryAfter() - now > 10000;
    }

    private final long repostRemaining(Slot here, long now) {
        if (this.rollSeenAt == 0) {
            return 0L;
        }
        return Math.max(0L, ((this.rollSeenAt + repostWaitMs(here)) + 3000) - now);
    }

    private final long checkRemaining(Slot here, long now) {
        if (checkDone(here, now)) {
            return 0L;
        }
        if (here.getLastPresent() && here.getLastPresentAt() >= this.presentSince) {
            return Math.max(0L, here.getRetryAfter() - now) + ENTRY_SEQUENCE_MS;
        }
        return Math.max(0L, (this.presentSince + CHECK_MS) - now);
    }

    private final boolean rollCallsAway(Slot here, long now) {
        Slot first = firstRoll(here, now);
        if (first == null || first == here) {
            return false;
        }
        RollWindow window = rollWindow(first, now);
        double lost = window.from(getLoadAllowanceMs() + now) - window.from((ENTRY_SEQUENCE_MS + now) + getLoadAllowanceMs());
        return worth(first) * lost >= STAY_LOSS_MAX;
    }

    private final boolean finishHereFirst(Slot here, Slot target, long now) {
        long repost = repostRemaining(here, now);
        if (repost > 0) {
            repost = Math.min(repost, Math.max(0L, this.rollSeenAt + (long) REPOST_CONTESTED_MS - now));
        }
        long wait = Math.max(checkRemaining(here, now), repost);
        if (wait == 0) {
            return false;
        }
        RollWindow window = rollWindow(target, now);
        double lost = window.from(getLoadAllowanceMs() + now) - window.from((now + wait) + getLoadAllowanceMs());
        boolean repostOnly = checkRemaining(here, now) == 0;
        return worth(target) * lost < (repostOnly ? REPOST_LOSS_MAX : STAY_LOSS_MAX);
    }

    private final Slot patrolStop(Slot here, long now) {
        Iterable $this$mapNotNull$iv = this.slots;
        Collection destination$iv$iv = new ArrayList();
        for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
            Slot it = (Slot) element$iv$iv$iv;
            Long activeLeaveBy = it.activeLeaveBy(now);
            if (activeLeaveBy != null) {
                destination$iv$iv.add(activeLeaveBy);
            }
        }
        Long dueAt = minL(destination$iv$iv);
        Object minElem$iv = null;
        if (dueAt != null && dueAt.longValue() - now < this.loadAllowanceMs + CHECK_MS) {
            return null;
        }
        Iterable $this$minByOrNull$iv = patrolCandidates(here, now);
        Iterator iterator$iv = $this$minByOrNull$iv.iterator();
        if (iterator$iv.hasNext()) {
            minElem$iv = iterator$iv.next();
            if (iterator$iv.hasNext()) {
                Slot it2 = (Slot) minElem$iv;
                long minValue$iv = it2.getLastObservedAt();
                do {
                    Object e$iv = iterator$iv.next();
                    Slot it3 = (Slot) e$iv;
                    long v$iv = it3.getLastObservedAt();
                    if (minValue$iv > v$iv) {
                        minElem$iv = e$iv;
                        minValue$iv = v$iv;
                    }
                } while (iterator$iv.hasNext());
            }
        }
        return (Slot) minElem$iv;
    }

    /* JADX WARN: Removed duplicated region for block: B:106:0x01bd  */
    /* JADX WARN: Removed duplicated region for block: B:108:0x01c0 A[ORIG_RETURN, RETURN] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public final Rotation.Slot greyCheck(Rotation.Slot var1, long var2) {
       // Original mode waits out the stream's roll before looking at the next: never leave a
       // roll that could come any second to peek elsewhere. Fast & Furious keeps peeking.
       Long hereDue = var1 != null ? var1.activeLeaveBy(var2) : null;
       if (this.mode == Rotation.Mode.ORIGINAL && hereDue != null && (BETWEEN_RISK_MAX < 0 || var2 >= hereDue.longValue())) {
          return null;
       }
       // Between rolls: nothing can roll here yet, so the next stream in line may get its look first.
       double riskMax = this.mode == Rotation.Mode.ORIGINAL && hereDue != null ? BETWEEN_RISK_MAX : CHECK_RISK_MAX;
       if (var1 == null || this.checkDone(var1, var2) && this.repostRemaining(var1, var2) <= 0L) {
          boolean var4;
          if (var1 != null && var1.activeLeaveBy(var2) != null && var2 - this.presentSince < GREY_HOME_MS) {
             var4 = false;
          } else {
             var4 = true;
          }

          Iterable var13 = this.patrolCandidates(var1, var2);
          Collection var12 = new ArrayList();

          for (Object var15 : var13) {
             Rotation.Slot var14 = (Rotation.Slot)var15;
             boolean var5;
             if (var14.getEntered() || var14.getLastObservedAt() != 0L && (!var4 || var2 - var14.getLastObservedAt() < GREY_STALE_MS)) {
                var5 = false;
             } else {
                var5 = true;
             }

             if (var5) {
                var12.add(var15);
             }
          }

          List var36 = (List)var12;
          Rotation.Slot var25 = null;
          if (this.mode == Rotation.Mode.FAST_FURIOUS) {
             for (Object o : var36) {
                if (this.firstLook((Rotation.Slot) o)) {
                   var25 = (Rotation.Slot) o;
                   break;
                }
             }
          }
          if (var25 == null) {
             // the one looked at longest ago; the first of equals wins
             for (Object o : var36) {
                Rotation.Slot c = (Rotation.Slot) o;
                if (var25 == null || c.getLastObservedAt() < var25.getLastObservedAt()) var25 = c;
             }
             if (var25 == null) {
                return null;
             }
          }

          Rotation.Slot var38 = this.firstRoll(var1, var2);
          long var22 = this.travelMs();
          var22 = var2 + var22 + CHECK_MS + 5000L + var22;
          Iterable var43 = this.slots;
          Collection var32 = new ArrayList();

          for (Object var43__e : var43) {
             Rotation.Slot var17 = (Rotation.Slot)var43__e;
             if (var17 == var25 || var17.activeLeaveBy(var2) == null || var17 != var38 && !this.narrowWindow(var17, var2)) {
                var4 = false;
             } else {
                var4 = true;
             }

             if (var4) {
                var32.add(var43__e);
             }
          }

          List var33 = (List)var32;
          if (greyCheck$lost(this, var2, var1, var22, var33) <= riskMax) {
             return var25;
          } else {
             label93: {
                if (this.mode == Rotation.Mode.FAST_FURIOUS && this.firstLook(var25)) {
                   Iterable var39 = var33;
                   Collection var34 = new ArrayList();

                   for (Object var45 : var39) {
                      if (((Rotation.Slot)var45).rollFrom() != null) {
                         var4 = true;
                      } else {
                         var4 = false;
                      }

                      if (var4) {
                         var34.add(var45);
                      }
                   }

                   List var35 = (List)var34;
                   if (greyCheck$lost(this, var2, var1, var22, var35) <= 0.0) {
                      var4 = true;
                      break label93;
                   }
                }

                var4 = false;
             }

             if (!var4) {
                var25 = null;
             }

             return var25;
          }
       } else {
          return null;
       }
    }

    private static final double greyCheck$lost(Rotation this$0, long $now, Slot $here, long back, List<Slot> list) {
        double d = 0.0d;
        for (Slot slot : list) {
            RollWindow window = this$0.rollWindow(slot, $now);
            d += this$0.worth(slot) * (window.from((slot == $here ? 0L : this$0.getLoadAllowanceMs()) + $now) - window.from(back));
        }
        return d;
    }

    private final boolean firstLook(Slot slot) {
        return slot.getLastObservedAt() == 0 && slot.getLastVisitedAt() == 0;
    }

    private final boolean narrowWindow(Slot slot, long now) {
        RollWindow window = rollWindow(slot, now);
        return window.getHi() - window.getLo() <= NARROW_WINDOW_MS;
    }

    private final List<Slot> patrolCandidates(Slot here, long now) {
        Iterable $this$filter$iv = this.slots;
        Collection destination$iv$iv = new ArrayList();
        for (Object element$iv$iv : $this$filter$iv) {
            Slot slot = (Slot) element$iv$iv;
            if ((slot == here || slot.ended(now) || now - slot.getGaveUpAt() < QUIET_REVISIT_MS || (slot.getEntered() && slot.timed(now)) || blockedUntilItRolls(slot, now)) ? false : true) {
                destination$iv$iv.add(element$iv$iv);
            }
        }
        return (List) destination$iv$iv;
    }

    private final boolean blockedUntilItRolls(Slot slot, long now) {
        if (slot.cantEnter()) {
            Long rollBy = slot.rollBy();
            if ((rollBy != null ? rollBy.longValue() : 0L) + 30000 > now) {
                return true;
            }
        }
        return false;
    }

    /* JADX WARN: Removed duplicated region for block: B:16:0x0054 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:20:0x0018 A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final Rotation.Slot firstRoll(Rotation.Slot var1, long var2) {
       Iterable var12 = this.slots;
       Collection var11 = new ArrayList();

       for (Object var12__e : var12) {
          boolean var9;
          Rotation.Slot var15;
          boolean var16;
          label66: {
             var15 = (Rotation.Slot)var12__e;
             Long var13 = var15.activeLeaveBy(var2);
             var9 = true;
             if (var13 != null) {
                if (var2 >= var13.longValue()) {
                   var16 = true;
                } else {
                   var16 = false;
                }

                if (var16) {
                   var16 = true;
                   break label66;
                }
             }

             var16 = false;
          }

          label60: {
             if (var16) {
                var16 = var9;
                if (var15 == var1) {
                   break label60;
                }

                if (this.firstCatch(var15, var1, var2) > 0.0) {
                   var16 = var9;
                   break label60;
                }
             }

             var16 = false;
          }

          if (var16) {
             var11.add(var12__e);
          }
       }

       List var22 = (List)var11;
       boolean var10 = var22.isEmpty();
       Object var18 = null;
       if (var10) {
          return null;
       } else {
          double best = 0.0;
          for (Object o : var22) {
             double v = planValue$default(this, (Rotation.Slot) o, var22, var1, var2, 0L, 16, null);
             if (var18 == null || best < v) {
                var18 = o;
                best = v;
             }
          }

          Intrinsics.checkNotNull(var18);
          var18 = (Rotation.Slot)var18;
          return (Rotation.Slot)(var1 != null
                && var22.contains(var1)
                && planValue$default(this, var1, var22, var1, var2, 0L, 16, null)
                   >= planValue$default(this, (Rotation.Slot)var18, var22, var1, var2, 0L, 16, null)
             ? var1
             : var18);
       }
    }

    private static final class RollWindow {
        private final long hi;
        private final long lo;

        public RollWindow(long lo, long hi) {
            this.lo = lo;
            this.hi = hi;
        }

        public final long getHi() {
            return this.hi;
        }

        public final long getLo() {
            return this.lo;
        }

        public final double from(long t) {
            if (t <= this.lo) {
                return 1.0d;
            }
            if (t > this.hi) {
                return 0.0d;
            }
            return ((double) (this.hi - t)) / ((double) (this.hi - this.lo));
        }

        public final List<Long> samples(int n) {
            if (this.hi - this.lo < 1000) {
                return CollectionsKt.listOf(Long.valueOf(this.lo));
            }
            ArrayList arrayList = new ArrayList(n);
            for (int i = 0; i < n; i++) {
                int it = i;
                arrayList.add(Long.valueOf(this.lo + ((long) (((this.hi - this.lo) * (it + 0.5d)) / n))));
            }
            return arrayList;
        }
    }

    private final RollWindow rollWindow(Slot slot, long now) {
        Long rollBy = slot.rollBy();
        long by = rollBy != null ? rollBy.longValue() : now;
        Long windowFrom = slot.windowFrom();
        long lo = Math.max(now, windowFrom != null ? windowFrom.longValue() : now);
        return new RollWindow(Math.min(lo, Math.max(by, now)), Math.max(by, now));
    }

    private final long travelMs() {
        return this.loadAllowanceMs + PRESENT_BEFORE_ROLL_MS;
    }

    private final double firstCatch(Slot slot, Slot here, long now) {
        return rollWindow(slot, now).from((slot == here ? 0L : getLoadAllowanceMs()) + now);
    }


    static /* synthetic */ double planValue$default(Rotation rotation, Slot slot, List list, Slot slot2, long j, long j2, int i, Object obj) {
        return rotation.planValue(slot, list, slot2, j, (i & 16) != 0 ? j : j2);
    }

    private final double planValue(Slot first, List<Slot> open, Slot here, long now, long freeAt) {
        Double valueOf;
        long j = now;
        long travel = getLoadAllowanceMs();
        long arrive = freeAt + (first == here ? 0L : travel);
        RollWindow window = rollWindow(first, j);
        double catchFirst = window.from(arrive);
        List<Slot> $this$filter$iv = open;
        Collection destination$iv$iv = new ArrayList();
        for (Object element$iv$iv : $this$filter$iv) {
            Slot it = (Slot) element$iv$iv;
            if (it != first) {
                destination$iv$iv.add(element$iv$iv);
            }
        }
        Iterator it2 = ((List) destination$iv$iv).iterator();
        if (it2.hasNext()) {
            Slot second = (Slot) it2.next();
            int i = 0;
            RollWindow next = rollWindow(second, j);
            List times = window.samples(40);
            double worth = worth(second);
            Iterator it3 = times.iterator();
            double d = 0.0d;
            while (it3.hasNext()) {
                long r = ((Number) it3.next()).longValue();
                long free = r >= arrive ? r + ROLL_PRESENCE_AFTER_MS : arrive;
                d += next.from(free + travel);
                i = i;
            }
            double size = (worth * d) / times.size();
            while (it2.hasNext()) {
                Slot second2 = (Slot) it2.next();
                RollWindow next2 = rollWindow(second2, j);
                List times2 = window.samples(40);
                double worth2 = worth(second2);
                Iterator it4 = times2.iterator();
                double d2 = 0.0d;
                while (it4.hasNext()) {
                    long r2 = ((Number) it4.next()).longValue();
                    long free2 = r2 >= arrive ? r2 + ROLL_PRESENCE_AFTER_MS : arrive;
                    d2 += next2.from(free2 + travel);
                    times2 = times2;
                }
                size = Math.max(size, (worth2 * d2) / times2.size());
                j = now;
            }
            valueOf = Double.valueOf(size);
        } else {
            valueOf = null;
        }
        double after = valueOf != null ? valueOf.doubleValue() : 0.0d;
        return (worth(first) * catchFirst) + after;
    }

    private final void recoverToStream(Slot here, Screen screen, long now) {
        if (this.offStreamSince == 0) {
            this.offStreamSince = now;
        }
        long off = now - this.offStreamSince;
        if (off >= 3000 && !this.offStreamBackTried && screen.infoPage()) {
            this.offStreamBackTried = true;
            log("Stream " + here.getTag() + ": an info page is open over the stream, pressing Back");
            this.env.pressBack();
            return;
        }
        if (off >= OFF_STREAM_RELOAD_MS && !rollAtStake(here, now)) {
            log("Stream " + here.getTag() + ": not on the stream for " + (off / 1000) + "s, reopening it");
            this.offStreamSince = 0L;
            this.offStreamBackTried = false;
            goTo(here, screen, now);
        }
    }

    private final boolean rollAtStake(Slot here, long now) {
        Long leaveBy = here.activeLeaveBy(now);
        return (leaveBy != null && now >= leaveBy.longValue()) || this.rollSeenAt != 0;
    }

    private final Slot pickStart(long now) {
        Object minElem$iv;
        Object obj = null;
        Slot it = firstRoll(null, now);
        if (it != null) {
            return it;
        }
        Iterable $this$filter$iv = this.slots;
        Collection destination$iv$iv = new ArrayList();
        for (Object element$iv$iv : $this$filter$iv) {
            if (true ^ ((Slot) element$iv$iv).ended(now)) {
                destination$iv$iv.add(element$iv$iv);
            }
        }
        List live = (List) destination$iv$iv;
        List $this$filter$iv2 = live;
        Collection destination$iv$iv2 = new ArrayList();
        Iterator it2 = $this$filter$iv2.iterator();
        while (true) {
            if (!it2.hasNext()) {
                break;
            }
            Object element$iv$iv2 = it2.next();
            if (((Slot) element$iv$iv2).activeLeaveBy(now) != null) {
                destination$iv$iv2.add(element$iv$iv2);
            }
        }
        Iterable $this$minByOrNull$iv = (List) destination$iv$iv2;
        Iterator iterator$iv = $this$minByOrNull$iv.iterator();
        if (iterator$iv.hasNext()) {
            minElem$iv = iterator$iv.next();
            if (iterator$iv.hasNext()) {
                Long activeLeaveBy = ((Slot) minElem$iv).activeLeaveBy(now);
                Intrinsics.checkNotNull(activeLeaveBy);
                long minValue$iv = activeLeaveBy.longValue();
                do {
                    Object e$iv = iterator$iv.next();
                    Long activeLeaveBy2 = ((Slot) e$iv).activeLeaveBy(now);
                    Intrinsics.checkNotNull(activeLeaveBy2);
                    long v$iv = activeLeaveBy2.longValue();
                    if (minValue$iv > v$iv) {
                        minElem$iv = e$iv;
                        minValue$iv = v$iv;
                    }
                } while (iterator$iv.hasNext());
            }
        } else {
            minElem$iv = null;
        }
        Slot due = (Slot) minElem$iv;
        Long dueAt = due != null ? due.activeLeaveBy(now) : null;
        if (due != null && dueAt != null && dueAt.longValue() - now < MIN_VISIT_MS) {
            return due;
        }
        List $this$firstOrNull$iv = live;
        Iterator it3 = $this$firstOrNull$iv.iterator();
        while (true) {
            if (!it3.hasNext()) {
                break;
            }
            Object element$iv = it3.next();
            Slot it4 = (Slot) element$iv;
            if (((it4.timed(now) || now - it4.getGaveUpAt() < QUIET_REVISIT_MS) ? null : 1) != null) {
                obj = element$iv;
                break;
            }
        }
        Slot slot = (Slot) obj;
        return slot == null ? due == null ? (Slot) CollectionsKt.firstOrNull(live) : due : slot;
    }

    public final Slot rollDueWhileAway(long now) {
        if (this.navigatingTo != null) {
            return null;
        }
        return firstRoll(this.current, now);
    }

    public final void bringBack(Slot target, long now) {
        Intrinsics.checkNotNullParameter(target, "target");
        Slot it = this.current;
        if (it != null) {
            commitRoll(it);
        }
        this.navFromHeader = null;
        this.navStartedAt = now;
        this.navigatingTo = target;
        this.rollSeenAt = 0L;
        this.holdHereUntil = 0L;
        this.foreignSince = 0L;
        this.navFromEnded = false;
        this.navEndedCleared = true;
        this.navPopupTries = 0;
        this.navLiveTaps = 0;
        this.navLiveTapAt = 0L;
        this.navProfileQuietSince = 0L;
        this.navBackAt = 0L;
        this.navLinkRetried = false;
        this.navCleared = false;
        this.navClearStep = 0;
        this.navLeaving = 0;
        this.navInterrupted = true;
        log("Stream " + target.getTag() + ": its roll is due (" + describeWindow(target, now) + ") - bringing Whatnot back to it");
        if (!this.env.openLink(target.getLink())) {
            this.navigatingTo = null;
        }
    }

    public final void backLeftWhatnot(long now) {
        Slot target = this.navigatingTo;
        if (target == null) {
            return;
        }
        this.navLeaving = 0;
        this.navClearStep = 0;
        this.navBackAt = 0L;
        this.navFromHeader = null;
        this.navStartedAt = now;
        this.navInterrupted = true;
        log("Back left Whatnot - opening stream " + target.getTag() + " again");
        if (!this.env.openLink(target.getLink())) {
            this.navigatingTo = null;
        }
    }

    private final void goTo(Slot target, Screen screen, long now) {
        Slot it = this.current;
        if (it != null) {
            commitRoll(it);
        }
        this.navFromHeader = screen.header();
        this.navStartedAt = now;
        this.navigatingTo = target;
        this.rollSeenAt = 0L;
        this.holdHereUntil = 0L;
        this.foreignSince = 0L;
        log("Going to stream " + target.getTag());
        this.navInterrupted = false;
        this.navLiveTaps = 0;
        this.navLiveTapAt = 0L;
        this.navProfileQuietSince = 0L;
        this.navBackAt = 0L;
        this.navLinkRetried = false;
        this.navCleared = false;
        this.navClearStep = 0;
        this.navLeaving = 0;
        boolean ended = screen.ended();
        this.navFromEnded = ended;
        this.navEndedCleared = !ended;
        this.navPopupTries = 0;
        this.navPopupTriedAt = now;
        if (ended) {
            this.env.closeEndedPopup();
        }
        if (this.leaveFirst && target.getProfile() != null && !ended && screen.chatBox()) {
            this.navLeaving = 1;
            this.navClearAt = now;
            this.env.pressBack();
        } else if (!this.env.openLink(target.getLink())) {
            log("Whatnot could not open the link for stream " + target.getTag());
            target.setQuiet(true);
            target.setGaveUpAt(now);
            target.setLastVisitedAt(now);
            this.navigatingTo = null;
        }
    }

    private final String scheduleRecheck(Slot target, ProfileView page, long now) {
        Object minElem$iv;
        target.setRecheckAt(0L);
        target.setListedLate(false);
        Iterable $this$filter$iv = page.getShows();
        Collection destination$iv$iv = new ArrayList();
        Iterator it = $this$filter$iv.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            Object element$iv$iv = it.next();
            ListedShow it2 = (ListedShow) element$iv$iv;
            if (it2.getInMs() > -1800000) {
                destination$iv$iv.add(element$iv$iv);
            }
        }
        Iterable $this$minByOrNull$iv = (List) destination$iv$iv;
        Iterator iterator$iv = $this$minByOrNull$iv.iterator();
        if (iterator$iv.hasNext()) {
            minElem$iv = iterator$iv.next();
            if (iterator$iv.hasNext()) {
                ListedShow it3 = (ListedShow) minElem$iv;
                long minValue$iv = it3.getInMs();
                do {
                    Object e$iv = iterator$iv.next();
                    ListedShow it4 = (ListedShow) e$iv;
                    long v$iv = it4.getInMs();
                    if (minValue$iv > v$iv) {
                        minElem$iv = e$iv;
                        minValue$iv = v$iv;
                    }
                } while (iterator$iv.hasNext());
            }
        } else {
            minElem$iv = null;
        }
        ListedShow next = (ListedShow) minElem$iv;
        if (next == null) {
            return "looking again in " + INSTANCE.hours(PROFILE_RECHECK_MS);
        }
        long at = next.getInMs() <= 0 ? now + LATE_SHOW_RECHECK_MS : now + next.getInMs() + 60000;
        if (at - now >= PROFILE_RECHECK_MS) {
            return "looking again in " + INSTANCE.hours(PROFILE_RECHECK_MS) + " - next show listed for " + next.getLabel();
        }
        target.setRecheckAt(at);
        target.setListedLate(next.getInMs() <= 0);
        if (target.getListedLate()) {
            return "their show listed for " + next.getLabel() + " has not started yet - looking again in " + INSTANCE.clock(at - now);
        }
        return "next show listed for " + next.getLabel() + " - looking again then";
    }

    private final boolean offlineShown(Slot target, ProfileView page, Screen screen, long now) {
        long quiet = now - this.navProfileQuietSince;
        long elapsed = now - this.navStartedAt;
        if (page.getListed()) {
            String it = target.getProfile();
            if (it != null && screen.showsName(it)) {
                return quiet >= 2000 && elapsed >= 3000;
            }
        }
        return quiet >= 4000 && elapsed >= 7000;
    }

    private final boolean streamLoaded(Slot target, Screen screen, long now) {
        long elapsed = now - this.navStartedAt;
        if (elapsed < NAMED_LOAD_MS || !screen.chatBox()) {
            return false;
        }
        if (elapsed < 3000) {
            String shown = shownSeller(screen);
            String wanted = knownName(target);
            if (shown == null || wanted == null || !StringsKt.equals(shown, wanted, true)) {
                return false;
            }
        }
        if (this.exactNames && otherSeller(target, screen)) {
            return false;
        }
        String header = screen.header();
        if (Intrinsics.areEqual(header, this.navFromHeader)) {
            return elapsed >= OFF_STREAM_RELOAD_MS && !otherSeller(target, screen);
        }
        return true;
    }

    /* JADX WARN: Removed duplicated region for block: B:27:0x004e A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:30:? A[LOOP:0: B:14:0x0026->B:30:?, LOOP_END, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final boolean othersProfile(Rotation.Slot var1, Screen var2) {
       String var5 = var1.getProfile();
       boolean var4 = false;
       if (var5 == null) {
          return false;
       } else if (var2.showsName(var5)) {
          return false;
       } else {
          Iterable var8 = this.slots;
          if (!(var8 instanceof Collection) || !((Collection)var8).isEmpty()) {
             for (Rotation.Slot var6 : (Iterable<Rotation.Slot>) var8) {
                boolean var7;
                label37: {
                   if (var6 != var1) {
                      String var10 = var6.getProfile();
                      if (var10 != null && var2.showsName(var10)) {
                         var7 = true;
                      } else {
                         var7 = false;
                      }

                      if (var7) {
                         var7 = true;
                         break label37;
                      }
                   }

                   var7 = false;
                }

                if (var7) {
                   var4 = true;
                   break;
                }
             }
          }

          return var4;
       }
    }

    private final boolean otherSeller(Slot target, Screen screen) {
        String seller;
        String shown = shownSeller(screen);
        if (shown == null || (seller = knownName(target)) == null) {
            return false;
        }
        return true ^ StringsKt.equals(shown, seller, true);
    }

    private final boolean linkIgnored(Slot target, Screen screen, long now) {
        if (now - this.navStartedAt < 8000 || this.navFromHeader == null || !screen.chatBox() || !Intrinsics.areEqual(screen.header(), this.navFromHeader)) {
            return false;
        }
        return otherSeller(target, screen);
    }

    static /* synthetic */ void arrive$default(Rotation rotation, Slot slot, Screen screen, long j, boolean z, int i, Object obj) {
        if ((i & 8) != 0) {
            z = true;
        }
        rotation.arrive(slot, screen, j, z);
    }

    /* JADX WARN: Removed duplicated region for block: B:41:0x00f1  */
    /* JADX WARN: Removed duplicated region for block: B:44:0x0107  */
    /* JADX WARN: Removed duplicated region for block: B:47:0x0111  */
    /* JADX WARN: Removed duplicated region for block: B:59:0x017a  */
    /* JADX WARN: Removed duplicated region for block: B:61:0x017d  */
    /* JADX WARN: Removed duplicated region for block: B:64:0x0192  */
    /* JADX WARN: Removed duplicated region for block: B:71:0x01b1  */
    /* JADX WARN: Removed duplicated region for block: B:82:0x0223  */
    /* JADX WARN: Removed duplicated region for block: B:86:0x0270  */
    /* JADX WARN: Removed duplicated region for block: B:93:0x0127  */
    /* JADX WARN: Removed duplicated region for block: B:94:0x010a  */
    /* JADX WARN: Removed duplicated region for block: B:95:0x00fe  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final void arrive(Rotation.Slot var1, Screen var2, long var3, boolean var5) {
       long var13 = var3 - this.navStartedAt;
       if (var5 && !this.navInterrupted) {
          this.recentLoads.addLast(var13);
          this.stats.loaded(var13);

          while (this.recentLoads.size() > 5) {
             this.recentLoads.removeFirst();
          }

          Long var19 = maxL(this.recentLoads);
          long var9;
          if (var19 != null) {
             var9 = var19;
          } else {
             var9 = 6000L;
          }

          this.loadAllowanceMs = RangesKt.coerceIn(var9 + 1000L, 4000L, 12000L);
       }

       if (var5 && this.navCleared && !this.leaveFirst) {
          this.leaveFirst = true;
          String var38 = var1.getTag();
          this.log(
             "Stream "
                + var38
                + ": their live show opened once the stream behind the profile was left - from now on the bot leaves a stream before opening the next seller's profile"
          );
       }

       this.navCleared = false;
       this.navigatingTo = null;
       this.current = var1;
       this.presentSince = var3;
       HostBook.INSTANCE.live(var1.getLink());
       long var34;
       if (var5) {
          var34 = this.navStartedAt;
       } else {
          var34 = var3 - this.loadAllowanceMs;
       }

       this.visitOpenedAt = var34;
       var1.setEndedAt(0L);
       var1.setRecheckAt(0L);
       var1.setListedLate(false);
       var1.setUnreadableChecks(0);
       this.visitFirstBadgeAt = 0L;
       this.badgeHuntLogged = false;
       this.rollSeenAt = 0L;
       var1.setLastVisitedAt(var3);
       boolean var8;
       if (!var1.getLastPresent() && !var1.getCovered()) {
          var8 = false;
       } else {
          var8 = true;
       }

       boolean var31;
       label118: {
          if (!var1.getIdentityUnsure()) {
             Long var39 = var1.rollBy();
             if (var39 != null) {
                var34 = var39.longValue();
                if (var1.getLastPresentAt() <= var34) {
                   var31 = true;
                } else {
                   var31 = false;
                }
             } else {
                var31 = true;
             }

             if (var31) {
                var31 = true;
                break label118;
             }
          }

          var31 = false;
       }

       if (var1.getPendingDropAt() != 0L) {
          var34 = Math.min(var1.getPendingDropFrom(), var1.getLastPresentAt());
       } else {
          var34 = var1.getLastPresentAt();
       }

       if (!var31) {
          var34 = 0L;
       }

       long var37;
       if (var8) {
          Long var40 = var1.rollFrom();
          if (var40 != null) {
             var37 = var40;
          } else {
             var37 = 0L;
          }

          var37 = Math.max(var37, var1.getSeenAt());
       } else {
          var37 = 0L;
       }

       long var15 = var1.getNextPostAfter();
       long var17 = var1.getLastEmptyAt();
       this.visitPostedAfter = ComparisonsKt.maxOf(var34, new long[]{var37, var15, var17});
       var1.setGoneSaved(false);
       var1.setAbsentSince(0L);
       var1.setPendingDropAt(0L);
       var1.setHeader(var2.header());
       String var23 = var1.getHeader();
       if (var23 != null) {
          String var24 = StringsKt.substringBefore(var23, '|', var23);
          if (var24 != null) {
             String var25 = StringsKt.trim(var24).toString();
             if (var25 != null) {
                if (!Streams.INSTANCE.isSellerName(var25)) {
                   var25 = null;
                }

                if (var25 != null) {
                   var1.setSeller(var25);
                   this.env.rememberSeller(var1.getLink(), var25);
                }
             }
          }
       }

       label108: {
          Long var26 = var1.rollFrom();
          if (var26 != null) {
             if (var3 < var26.longValue() - 2000L) {
                var31 = true;
             } else {
                var31 = false;
             }

             if (var31) {
                var31 = true;
                break label108;
             }
          }

          var31 = false;
       }

       if (var1.getEntered() && (var1.exact() || var31)) {
          // The roll time is known, but not that the bot is still in: Whatnot can drop an entry
          // while the stream is left, and a host can end a giveaway early.
          if (var3 - var1.getLastObservedAt() > RECHECK_AFTER_AWAY_MS) {
             var1.setVerifyEntry(true);
          }
       } else if (var1.getEntered() && var3 - var1.getLastObservedAt() > RECHECK_AFTER_AWAY_MS) {
          Long var27 = var1.latestRollAt();
          if (var27 != null && var3 > var27 + 30000L) {
             missedRoll$default(this, var1, var3, null, 4, null);
             String var28 = var1.getTag();
             this.log("Stream " + var28 + ": its giveaway has rolled since the bot was here, any giveaway up now is a new one");
             var1.clearGiveaway();
             var1.setNextPostAfter(Math.max(var1.getNextPostAfter(), this.visitPostedAfter));
             var1.setEntryFailures(0);
          } else {
             var1.setVerifyEntry(true);
          }
       }

       String var21;
       if (var5) {
          String var20 = var1.getTag();
          float var6 = (float)var13 / 1000.0F;
          var3 = (PRESENT_BEFORE_ROLL_MS + this.loadAllowanceMs) / (long)1000;
          String var29 = String.format("loaded in %.1fs, now leaving %ds before rolls", Arrays.copyOf(new Object[]{var6, var3}, 2));
          Intrinsics.checkNotNullExpressionValue(var29, "format(...)");
          var21 = "On stream " + var20 + ", " + var29;
       } else {
          String var22 = var1.getTag();
          var21 = "Already on stream " + var22 + ", carrying on here without reopening it";
       }

       this.log(var21);
    }

    static /* synthetic */ BotState.HudLine row$default(Rotation rotation, String str, BotState.Tone tone, boolean z, int i, Object obj) {
        if ((i & 4) != 0) {
            z = false;
        }
        return rotation.row(str, tone, z);
    }

    private final BotState.HudLine row(String text, BotState.Tone tone, boolean bold) {
        return new BotState.HudLine(StringsKt.padEnd(StringsKt.take(text, 28), 28, ' '), tone, bold, false, 8, null);
    }

    private final BotState.HudLine actionRow(String action, String time, BotState.Tone tone) {
        return row(StringsKt.padEnd(StringsKt.take(action, 19), 19, ' ') + StringsKt.padStart(time, 9, ' '), tone, true);
    }

    public final List<BotState.HudLine> scoreboard(long now, int entriesTotal) {
        List lines = CollectionsKt.mutableListOf(action(now), nextRollRow(now), row$default(this, StringsKt.repeat("─", 28), BotState.Tone.MUTED, false, 4, null));
        Slot slot = this.current;
        Object it = this.navigatingTo == null ? (Object) 1 : null;
        if (it == null) {
            slot = null;
        }
        Slot here = slot;
        Iterator<Slot> it2 = this.slots.iterator();
        while (it2.hasNext()) {
            Slot slot2 = it2.next();
            Triple<String, String, BotState.Tone> slotScore = slotScore(slot2, now);
            String dot = slotScore.component1();
            String time = slotScore.component2();
            BotState.Tone tone = slotScore.component3();
            String mark = (slot2 == here || slot2 == this.navigatingTo) ? ">" : " ";
            String star = slot2.getStarred() ? "*" : "";
            String str = StringsKt.take(slot2.getLabel(), 14 - star.length()) + star;
            Iterator<Slot> it3 = it2;
            String name = StringsKt.padEnd(str, 14, ' ');
            lines.add(row(mark + " " + dot + " " + name + " " + StringsKt.padStart(time, 9, ' '), tone, slot2 == here || slot2 == this.navigatingTo));
            it2 = it3;
        }
        int i = 0;
        for (Slot it4 : this.slots) {
            i += StreamStats.INSTANCE.get(it4.getLink()).getRollsAttended();
        }
        int rolls = i;
        lines.add(row$default(this, StringsKt.repeat("─", 28), BotState.Tone.MUTED, false, 4, null));
        lines.add(row$default(this, StringsKt.padEnd("ENTERED " + entriesTotal, 19, ' ') + StringsKt.padStart("ROLLS " + rolls, 9, ' '), BotState.Tone.PLAIN, false, 4, null));
        return lines;
    }

    /* JADX WARN: Removed duplicated region for block: B:50:0x00c9  */
    /* JADX WARN: Removed duplicated region for block: B:68:0x010a  */
    /* JADX WARN: Removed duplicated region for block: B:74:0x0120  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public final BotState.HudLine action(long var1) {
       Rotation.Slot var4 = this.navigatingTo;
       Rotation.Slot var5 = this.current;
       if (this.slots.isEmpty() ^ true) {
          Iterable var6 = this.slots;
          boolean var3;
          if (var6 instanceof Collection && ((Collection)var6).isEmpty()) {
             var3 = true;
          } else {
             Iterator var19 = var6.iterator();

             while (true) {
                if (!var19.hasNext()) {
                   var3 = true;
                   break;
                }

                if (!((Rotation.Slot)var19.next()).ended(var1)) {
                   var3 = false;
                   break;
                }
             }
          }

          if (var3) {
             return this.actionRow("ALL SHOWS ENDED", "", BotState.Tone.WARN);
          }
       }

       if (var4 != null) {
          String var18 = var4.getLabel();
          return this.actionRow("OPENING " + var18, "", BotState.Tone.ACTIVE);
       } else if (var5 == null) {
          return this.actionRow("STARTING", "", BotState.Tone.INFO);
       } else if (this.entering) {
          return this.actionRow("ENTERING GIVEAWAY", "", BotState.Tone.ACTIVE);
       } else if (var5.ended(var1)) {
          return this.actionRow("SHOW ENDED", "", BotState.Tone.WARN);
       } else {
          if (var5.getCovered() && var5.getEntered() && !var5.exact()) {
             boolean var10;
             label136: {
                Long var20 = var5.rollFrom();
                if (var20 != null) {
                   if (var1 < var20.longValue() - 2000L) {
                      var10 = true;
                   } else {
                      var10 = false;
                   }

                   if (var10) {
                      var10 = true;
                      break label136;
                   }
                }

                var10 = false;
             }

             if (!var10) {
                return this.actionRow("ROLLED OR COVERED", this.rollTime(var5, var1), BotState.Tone.WARN);
             }
          }

          if (var5.getCovered() && var5.getEntered()) {
             return this.actionRow("BADGE COVERED, IN", this.rollTime(var5, var1), BotState.Tone.WARN);
          } else {
             boolean var12;
             label129: {
                Long var21 = var5.activeLeaveBy(var1);
                if (var21 != null) {
                   if (var1 >= var21.longValue()) {
                      var12 = true;
                   } else {
                      var12 = false;
                   }

                   if (var12) {
                      var12 = true;
                      break label129;
                   }
                }

                var12 = false;
             }

             if (var12) {
                String var17;
                if (var5.exact()) {
                   var17 = "ROLL IN";
                } else {
                   var17 = "ROLL WINDOW";
                }

                return this.actionRow(var17, this.rollTime(var5, var1), BotState.Tone.ALERT);
             } else if (this.rollSeenAt != 0L) {
                return this.actionRow("WAITING FOR REPOST", INSTANCE.clock(this.rollSeenAt + this.repostWaitMs(var5) + 3000L - var1), BotState.Tone.ACTIVE);
             } else if (var5.getLastPresent() && !var5.getEntered() && var1 < var5.getRetryAfter()) {
                return this.actionRow("RETRYING ENTRY", INSTANCE.clock(var5.getRetryAfter() - var1), BotState.Tone.WARN);
             } else if (!this.checkDone(var5, var1)) {
                return this.actionRow("CHECKING FOR POST", INSTANCE.clock(this.checkRemaining(var5, var1)), BotState.Tone.INFO);
             } else {
                Iterable var7 = this.slots;
                Collection var22 = new ArrayList();

                for (Object var7__e : var7) {
                   if ((Rotation.Slot)var7__e != var5) {
                      var12 = true;
                   } else {
                      var12 = false;
                   }

                   if (var12) {
                      var22.add(var7__e);
                   }
                }

                List var23 = (List)var22;
                var7 = var23;
                var22 = new ArrayList();
                Iterator var28 = var7.iterator();

                while (var28.hasNext()) {
                   Long var29 = ((Rotation.Slot)var28.next()).activeLeaveBy(var1);
                   if (var29 != null) {
                      var22.add(var29);
                   }
                }

                List var14 = (List)var22;
                Long var25 = minL(var14);
                Long var15 = var5.activeLeaveBy(var1);
                BotState.HudLine var16;
                if (var25 == null || var15 != null && var25 >= var15) {
                   if (var15 != null) {
                      var16 = this.actionRow("WAITING FOR ROLL", this.rollTime(var5, var1), BotState.Tone.INFO);
                   } else {
                      var16 = this.actionRow("WATCHING", "", BotState.Tone.INFO);
                   }
                } else {
                   var16 = this.actionRow("WATCHING, LEAVING IN", INSTANCE.clock(var25 - var1), BotState.Tone.INFO);
                }

                return var16;
             }
          }
       }
    }

    public final BotState.HudBoard board(long now) {
        BoardAction action = boardAction(now);
        Slot slot = this.current;
        if (!(this.navigatingTo == null)) {
            slot = null;
        }
        Slot here = slot;
        Pair<String, BotState.Tone> nextRollElsewhere = nextRollElsewhere(now);
        String next = nextRollElsewhere.component1();
        BotState.Tone nextTone = nextRollElsewhere.component2();
        Slot lookNext = nextLook(now);
        String waiting = waitingNote(now);
        String label = action.getLabel();
        String clock = action.getClock();
        if (clock == null) {
            Long leftMs = action.getLeftMs();
            clock = leftMs != null ? INSTANCE.clock(leftMs.longValue()) : null;
            if (clock == null) {
                clock = "";
            }
        }
        String str = clock;
        Long leftMs2 = action.getLeftMs();
        Float valueOf = leftMs2 != null ? Float.valueOf(share(leftMs2.longValue(), action.getTotalMs())) : null;
        BotState.Tone tone = action.getTone();
        Iterable $this$map$iv = this.slots;
        Collection destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
        Collection destination$iv$iv2 = destination$iv$iv;
        for (Object item$iv$iv : $this$map$iv) {
            Slot it = (Slot) item$iv$iv;
            Collection destination$iv$iv3 = destination$iv$iv2;
            destination$iv$iv3.add(boardRow(it, now, it == here || it == this.navigatingTo, it == here, lookNext, waiting));
            destination$iv$iv2 = destination$iv$iv3;
        }
        return new BotState.HudBoard(label, str, valueOf, tone, (List) destination$iv$iv2, action.getDetail(), next, nextTone);
    }

    private static final /* data */ class BoardAction {
        private final String clock;
        private final String detail;
        private final String label;
        private final Long leftMs;
        private final BotState.Tone tone;
        private final long totalMs;

        public static /* synthetic */ BoardAction copy$default(BoardAction boardAction, String str, Long l, long j, BotState.Tone tone, String str2, String str3, int i, Object obj) {
            if ((i & 1) != 0) {
                str = boardAction.label;
            }
            if ((i & 2) != 0) {
                l = boardAction.leftMs;
            }
            Long l2 = l;
            if ((i & 4) != 0) {
                j = boardAction.totalMs;
            }
            long j2 = j;
            if ((i & 8) != 0) {
                tone = boardAction.tone;
            }
            BotState.Tone tone2 = tone;
            if ((i & 16) != 0) {
                str2 = boardAction.detail;
            }
            String str4 = str2;
            if ((i & 32) != 0) {
                str3 = boardAction.clock;
            }
            return boardAction.copy(str, l2, j2, tone2, str4, str3);
        }

        
        public final String component1() {
            return this.label;
        }

        
        public final Long component2() {
            return this.leftMs;
        }

        
        public final long component3() {
            return this.totalMs;
        }

        
        public final BotState.Tone component4() {
            return this.tone;
        }

        
        public final String component5() {
            return this.detail;
        }

        
        public final String component6() {
            return this.clock;
        }

        public final BoardAction copy(String label, Long leftMs, long totalMs, BotState.Tone tone, String detail, String clock) {
            Intrinsics.checkNotNullParameter(label, "label");
            Intrinsics.checkNotNullParameter(tone, "tone");
            Intrinsics.checkNotNullParameter(detail, "detail");
            return new BoardAction(label, leftMs, totalMs, tone, detail, clock);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof BoardAction)) {
                return false;
            }
            BoardAction boardAction = (BoardAction) other;
            return Intrinsics.areEqual(this.label, boardAction.label) && Intrinsics.areEqual(this.leftMs, boardAction.leftMs) && this.totalMs == boardAction.totalMs && this.tone == boardAction.tone && Intrinsics.areEqual(this.detail, boardAction.detail) && Intrinsics.areEqual(this.clock, boardAction.clock);
        }

        public int hashCode() {
            return (((((((((this.label.hashCode() * 31) + (this.leftMs == null ? 0 : this.leftMs.hashCode())) * 31) + Long.hashCode(this.totalMs)) * 31) + this.tone.hashCode()) * 31) + this.detail.hashCode()) * 31) + (this.clock != null ? this.clock.hashCode() : 0);
        }

        public String toString() {
            return "BoardAction(label=" + this.label + ", leftMs=" + this.leftMs + ", totalMs=" + this.totalMs + ", tone=" + this.tone + ", detail=" + this.detail + ", clock=" + this.clock + ")";
        }

        public BoardAction(String label, Long leftMs, long totalMs, BotState.Tone tone, String detail, String clock) {
            Intrinsics.checkNotNullParameter(label, "label");
            Intrinsics.checkNotNullParameter(tone, "tone");
            Intrinsics.checkNotNullParameter(detail, "detail");
            this.label = label;
            this.leftMs = leftMs;
            this.totalMs = totalMs;
            this.tone = tone;
            this.detail = detail;
            this.clock = clock;
        }

        /* JADX WARN: Illegal instructions before constructor call */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
        */
        public /* synthetic */ BoardAction(String str, Long l, long j, BotState.Tone tone, String str2, String str3, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this(str, l, j, tone, str2, (i & 32) != 0 ? null : str3);
        }

        public final String getLabel() {
            return this.label;
        }

        public final Long getLeftMs() {
            return this.leftMs;
        }

        public final long getTotalMs() {
            return this.totalMs;
        }

        public final BotState.Tone getTone() {
            return this.tone;
        }

        public final String getDetail() {
            return this.detail;
        }

        public final String getClock() {
            return this.clock;
        }
    }

    private final float share(long leftMs, long totalMs) {
        return RangesKt.coerceIn((float) leftMs / (float) RangesKt.coerceAtLeast(totalMs, 1L), 0.0f, 1.0f);
    }

    /* JADX WARN: Code restructure failed: missing block: B:84:0x01a4, code lost:
    
        if ((r21 >= r10 ? 1 : 0) == 1) goto L76;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final Rotation.BoardAction boardAction(long var1) {
       Rotation.Slot var9 = this.navigatingTo;
       Rotation.Slot var8 = this.current;
       boolean var7 = this.slots.isEmpty();
       boolean var4 = true;
       if (var7 ^ true) {
          Iterable var10 = this.slots;
          boolean var3;
          if (var10 instanceof Collection && ((Collection)var10).isEmpty()) {
             var3 = true;
          } else {
             Iterator var39 = var10.iterator();

             while (true) {
                if (!var39.hasNext()) {
                   var3 = true;
                   break;
                }

                if (!((Rotation.Slot)var39.next()).ended(var1)) {
                   var3 = false;
                   break;
                }
             }
          }

          if (var3) {
             return new Rotation.BoardAction(
                "NO STREAM IS LIVE", null, 1L, BotState.Tone.MUTED, "Every stream is offline. Each is looked at again later", null, 32, null
             );
          }
       }

       if (var9 != null) {
          return this.goingAction(var9, var1);
       } else {
          if (var8 == null) {
             Iterable var29 = this.slots;
             boolean var14;
             if (var29 instanceof Collection && ((Collection)var29).isEmpty()) {
                var14 = true;
             } else {
                label143: {
                   Iterator var30 = var29.iterator();

                   while (var30.hasNext()) {
                      if (((Rotation.Slot)var30.next()).getLastObservedAt() > 0L) {
                         var14 = true;
                      } else {
                         var14 = false;
                      }

                      if (var14) {
                         var14 = false;
                         break label143;
                      }
                   }

                   var14 = true;
                }
             }

             if (var14) {
                BotState.Tone var38 = BotState.Tone.ACTIVE;
                Rotation.Mode var27 = this.mode;
                String var28;
                switch (Rotation.WhenMappings.$EnumSwitchMapping$0[var27.ordinal()]) {
                   case 1:
                      var28 = "Original: each stream in list order, waiting out its roll";
                      break;
                   case 2:
                      var28 = "Fast & Furious: a first look at every stream, then the rolls";
                      break;
                   default:
                      throw new NoWhenBranchMatchedException();
                }

                return new Rotation.BoardAction("STARTING", null, 1L, var38, var28, null, 32, null);
             }
          }

          Rotation.BoardAction var19;
          if (var8 == null) {
             var19 = new Rotation.BoardAction("CHOOSING NEXT STREAM", null, 1L, BotState.Tone.ACTIVE, "Deciding where to go", null, 32, null);
          } else if (this.entering && var8.getAwayCheck()) {
             String var26 = boardAction$name(var8);
             var19 = new Rotation.BoardAction(
                "CHECKING ENTRY · " + var26, null, 1L, BotState.Tone.ACTIVE, "Back after time away: making sure the bot is still entered", null, 32, null
             );
          } else if (this.entering) {
             String var20 = boardAction$name(var8);
             var19 = new Rotation.BoardAction(
                "ENTERING GIVEAWAY · " + var20, null, 1L, BotState.Tone.ACTIVE, "Opening the giveaway card and tapping Enter", null, 32, null
             );
          } else if (var8.ended(var1)) {
             String var21 = boardAction$name(var8);
             var19 = new Rotation.BoardAction(
                "OFFLINE · " + var21, null, 1L, BotState.Tone.MUTED, "Their show is over. Moving on to the next stream", null, 32, null
             );
          } else if (var8.getCovered() && var8.getEntered()) {
             var19 = this.coveredAction(var8, var1);
          } else {
             boolean var16;
             label94: {
                Long var31 = var8.activeLeaveBy(var1);
                if (var31 != null) {
                   if (var1 >= var31.longValue()) {
                      var16 = true;
                   } else {
                      var16 = false;
                   }

                   if (var16) {
                      var16 = var4;
                      break label94;
                   }
                }

                var16 = false;
             }

             if (var16) {
                var19 = this.rollAction(var8, var1, "Staying here for it");
             } else if (this.rollSeenAt != 0L) {
                var1 = this.repostRemaining(var8, var1);
                String var32 = boardAction$name(var8);
                String var33 = "WAITING FOR NEXT POST · " + var32;
                long var5 = this.repostWaitMs(var8);
                BotState.Tone var40 = BotState.Tone.ACTIVE;
                String var22 = INSTANCE.clock(var1);
                var19 = new Rotation.BoardAction(
                   var33, var1, var5 + 3000L, var40, "It just rolled. Staying " + var22 + " to see the next one posted", null, 32, null
                );
             } else if (var8.getLastPresent() && !var8.getEntered() && var1 < var8.getRetryAfter()) {
                String var36 = boardAction$name(var8);
                String var37 = "ENTRY FAILED · " + var36;
                long var18 = var8.getRetryAfter();
                BotState.Tone var42 = BotState.Tone.ACTIVE;
                String var25 = INSTANCE.clock(var8.getRetryAfter() - var1);
                var19 = new Rotation.BoardAction(var37, var18 - var1, 10000L, var42, "Enter did not register. Trying again in " + var25, null, 32, null);
             } else if (!this.checkDone(var8, var1)) {
                var1 = this.checkRemaining(var8, var1);
                String var34 = boardAction$name(var8);
                String var35 = "LOOKING FOR GIVEAWAY · " + var34;
                long var17 = CHECK_MS;
                BotState.Tone var41 = BotState.Tone.ACTIVE;
                String var24;
                if (var8.getLastPresent() && var8.getLastPresentAt() >= this.presentSince) {
                   var24 = "A giveaway is showing. Entering it";
                } else {
                   String var23 = INSTANCE.clock(var1);
                   var24 = "None showing yet. Moves on in " + var23 + " if none appears";
                }

                var19 = new Rotation.BoardAction(var35, var1, var17, var41, var24, null, 32, null);
             } else {
                var19 = this.idleAction(var8, var1);
             }
          }

          return var19;
       }
    }

    private static final String boardAction$name(Slot slot) {
        String upperCase = slot.getLabel().toUpperCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        return upperCase;
    }

    private final BoardAction goingAction(Slot target, long now) {
        String upperCase = target.getLabel().toUpperCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        String label = "OPENING " + upperCase;
        if (target == this.current) {
            return new BoardAction(label, null, 1L, BotState.Tone.ACTIVE, "Opening it again", null, 32, null);
        }
        if (target.getEntered() && target.timed(now)) {
            return new BoardAction(label, null, 1L, BotState.Tone.ACTIVE, "To be there for its roll: " + rollWords(target, now), null, 32, null);
        }
        if (target.getLastPresent() && !target.getEntered()) {
            return new BoardAction(label, null, 1L, BotState.Tone.ACTIVE, "To enter the giveaway showing there", null, 32, null);
        }
        if (target.getLastObservedAt() == 0) {
            return new BoardAction(label, null, 1L, BotState.Tone.ACTIVE, "First look at this stream", null, 32, null);
        }
        if (target.getProfile() != null && target.getEndedAt() > 0) {
            return new BoardAction(label, null, 1L, BotState.Tone.ACTIVE, "Was offline. Looking for a live show", null, 32, null);
        }
        return new BoardAction(label, null, 1L, BotState.Tone.ACTIVE, "To look for a giveaway. Last looked " + longClock(now - target.getLastObservedAt()) + " ago", null, 32, null);
    }

    private final BoardAction coveredAction(Slot here, long now) {
        String name = here.getLabel().toUpperCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(name, "toUpperCase(...)");
        Long rollBy = here.rollBy();
        long by = rollBy != null ? rollBy.longValue() : now;
        Long rollFrom = here.rollFrom();
        boolean z = false;
        if (rollFrom != null) {
            long it = rollFrom.longValue();
            if ((now < it - 2000 ? 1 : 0) == 1) {
                z = true;
            }
        }
        boolean cannotHaveRolled = z;
        if (unseenSinceArriving(here)) {
            long left = Math.max(0L, (this.presentSince + ARRIVED_NO_BADGE_MS) - now);
            return new BoardAction("GIVEAWAY NOT SHOWING · " + name, Long.valueOf(left), ARRIVED_NO_BADGE_MS, BotState.Tone.ACTIVE, "Rolled while the bot was away, or hidden. Looking " + INSTANCE.clock(left) + " more", null, 32, null);
        }
        if (!cannotHaveRolled) {
            return new BoardAction("GIVEAWAY GONE · " + name, Long.valueOf(Math.max(0L, by - now)), 300000L, BotState.Tone.ACTIVE, "Rolled, or hidden by a break spot. Staying " + INSTANCE.clock(by - now) + " more", null, 32, null);
        }
        return new BoardAction("GIVEAWAY HIDDEN · " + name, null, 1L, here.exact() ? BotState.Tone.GOOD : BotState.Tone.WARN, "Hidden by a break spot. Can't have rolled yet", boardClock(here, now));
    }

    private final BoardAction rollAction(Slot here, long now, String then) {
        String name = here.getLabel().toUpperCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(name, "toUpperCase(...)");
        Long from = here.windowFrom();
        Long rollBy = here.rollBy();
        long by = rollBy != null ? rollBy.longValue() : now;
        boolean ahead = from != null && from.longValue() > now;
        if (by <= now || (here.exact() && !ahead)) {
            return new BoardAction("ROLLING NOW · " + name, null, 1L, BotState.Tone.ALERT, "The draw is due this second. Staying for it", "NOW");
        }
        if (here.exact()) {
            String str = "WAITING FOR ROLL · " + name;
            Intrinsics.checkNotNull(from);
            return new BoardAction(str, Long.valueOf(from.longValue() - now), 300000L, BotState.Tone.GOOD, "Rolls in " + INSTANCE.clock(from.longValue() - now) + ", exact time known. " + then, null, 32, null);
        }
        if (ahead) {
            String str2 = "WAITING FOR ROLL · " + name;
            Long valueOf = Long.valueOf(by - now);
            BotState.Tone tone = BotState.Tone.WARN;
            Companion companion = INSTANCE;
            Intrinsics.checkNotNull(from);
            return new BoardAction(str2, valueOf, 300000L, tone, "Rolls between " + companion.clock(from.longValue() - now) + " and " + INSTANCE.clock(by - now) + " from now. Time not exact", boardClock(here, now));
        }
        return new BoardAction("WAITING FOR ROLL · " + name, Long.valueOf(by - now), 300000L, BotState.Tone.WARN, "Any second now, " + INSTANCE.clock(by - now) + " at most. Time not exact", boardClock(here, now));
    }

    private final BoardAction idleAction(Slot here, long now) {
        Object minElem$iv;
        Iterable $this$filter$iv = this.slots;
        Collection destination$iv$iv = new ArrayList();
        for (Object element$iv$iv : $this$filter$iv) {
            Slot it = (Slot) element$iv$iv;
            if ((it == here || it.activeLeaveBy(now) == null) ? false : true) {
                destination$iv$iv.add(element$iv$iv);
            }
        }
        Iterable $this$minByOrNull$iv = (List) destination$iv$iv;
        Iterator iterator$iv = $this$minByOrNull$iv.iterator();
        if (iterator$iv.hasNext()) {
            minElem$iv = iterator$iv.next();
            if (iterator$iv.hasNext()) {
                Slot it2 = (Slot) minElem$iv;
                Long activeLeaveBy = it2.activeLeaveBy(now);
                Intrinsics.checkNotNull(activeLeaveBy);
                long minValue$iv = activeLeaveBy.longValue();
                do {
                    Object e$iv = iterator$iv.next();
                    Slot it3 = (Slot) e$iv;
                    Long activeLeaveBy2 = it3.activeLeaveBy(now);
                    Intrinsics.checkNotNull(activeLeaveBy2);
                    long v$iv = activeLeaveBy2.longValue();
                    if (minValue$iv > v$iv) {
                        minElem$iv = e$iv;
                        minValue$iv = v$iv;
                    }
                } while (iterator$iv.hasNext());
            }
        } else {
            minElem$iv = null;
        }
        Slot other = (Slot) minElem$iv;
        Long leave = other != null ? other.activeLeaveBy(now) : null;
        Long own = here.activeLeaveBy(now);
        if (other != null && leave != null && (own == null || leave.longValue() < own.longValue())) {
            String upperCase = other.getLabel().toUpperCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
            return new BoardAction("LEAVING FOR " + upperCase + " IN", Long.valueOf(leave.longValue() - now), 300000L, BotState.Tone.INFO, "Its roll: " + rollWords(other, now) + ". Idle here till then", null, 32, null);
        }
        if (own != null) {
            return rollAction(here, now, "Nothing else to do first");
        }
        String upperCase2 = here.getLabel().toUpperCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(upperCase2, "toUpperCase(...)");
        return new BoardAction("IDLE · " + upperCase2, null, 1L, BotState.Tone.MUTED, "No roll to wait for. Every stream looked at recently", null, 32, null);
    }

    private final String boardClock(Slot slot, long now) {
        Long rollBy = slot.rollBy();
        if (rollBy == null) {
            return "";
        }
        long by = rollBy.longValue();
        Long from = slot.windowFrom();
        boolean ahead = from != null && from.longValue() > now;
        if (by <= now || (slot.exact() && !ahead)) {
            return "NOW";
        }
        if (slot.exact()) {
            Companion companion = INSTANCE;
            Intrinsics.checkNotNull(from);
            return companion.clock(from.longValue() - now);
        }
        if (!ahead) {
            return "≤" + INSTANCE.clock(by - now);
        }
        Companion companion2 = INSTANCE;
        Intrinsics.checkNotNull(from);
        return companion2.clock(from.longValue() - now) + "–" + INSTANCE.clock(by - now);
    }

    private final String rollWords(Slot slot, long now) {
        Long rollBy = slot.rollBy();
        if (rollBy == null) {
            return "time unknown";
        }
        long by = rollBy.longValue();
        Long from = slot.windowFrom();
        boolean ahead = from != null && from.longValue() > now;
        if (by <= now || (slot.exact() && !ahead)) {
            return "now";
        }
        if (slot.exact()) {
            Companion companion = INSTANCE;
            Intrinsics.checkNotNull(from);
            return "in " + companion.clock(from.longValue() - now) + " (exact)";
        }
        if (!ahead) {
            return "any second, " + INSTANCE.clock(by - now) + " at most";
        }
        Companion companion2 = INSTANCE;
        Intrinsics.checkNotNull(from);
        return "between " + companion2.clock(from.longValue() - now) + " and " + INSTANCE.clock(by - now);
    }

    private final String longClock(long ms) {
        if (ms < 3600000) {
            return INSTANCE.clock(ms);
        }
        return (ms / 3600000) + "h " + ((ms % 3600000) / 60000) + "m";
    }

    /* JADX WARN: Code restructure failed: missing block: B:17:0x004d, code lost:
    
        if (r20 <= ((r15 != null ? r15.longValue() : 0) + com.whatnotbot.giveaway.Rotation.ROLL_PRESENCE_AFTER_MS)) goto L22;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final Pair<String, BotState.Tone> nextRollElsewhere(long var1) {
       Rotation.Slot var8 = this.navigatingTo;
       Rotation.Slot var7 = var8;
       if (var8 == null) {
          var7 = this.current;
       }

       Iterable var9 = this.slots;
       Collection var14 = new ArrayList();
       Iterator var10 = var9.iterator();

       while (true) {
          boolean var4 = var10.hasNext();
          boolean var3 = true;
          if (!var4) {
             List var12 = (List)var14;
             var8 = (Rotation.Slot) CollectionsKt.minWithOrNull(
                var12, ComparisonsKt.compareBy(new Function1[]{new Rotation$nextRollElsewhere$next$2(var1), Rotation$nextRollElsewhere$next$3.INSTANCE})
             );
             if (var8 == null) {
                return TuplesKt.to("NEXT ELSEWHERE: no roll entered", BotState.Tone.MUTED);
             }

             BotState.Tone var13;
             if (Intrinsics.areEqual(this.boardClock(var8, var1), "NOW")) {
                var13 = BotState.Tone.ALERT;
             } else if (var8.exact()) {
                var13 = BotState.Tone.GOOD;
             } else {
                var13 = BotState.Tone.WARN;
             }

             String var18 = var8.getLabel();
             String var16 = this.rollWords(var8, var1);
             return TuplesKt.to("NEXT ELSEWHERE: " + var18 + " rolls " + var16, var13);
          }

          Object var17;
          label44: {
             var17 = var10.next();
             Rotation.Slot var11 = (Rotation.Slot)var17;
             if (var11 != var7 && var11.inForBoard() && !var11.ended(var1)) {
                Long var19 = var11.rollBy();
                long var5;
                if (var19 != null) {
                   var5 = var19;
                } else {
                   var5 = 0L;
                }

                if (var1 <= var5 + ROLL_PRESENCE_AFTER_MS) {
                   break label44;
                }
             }

             var3 = false;
          }

          if (var3) {
             var14.add(var17);
          }
       }
    }

    private final BotState.HudBar boardRow(Slot slot, long now, boolean bold, boolean here, Slot lookNext, String waiting) {
        float f;
        String name = slot.getLabel() + (slot.getStarred() ? " *" : "");
        if (slot.ended(now)) {
            long again = slot.recheckDue() - now;
            String note = slot.getListedLate() ? "show late, look in " + INSTANCE.clock(again) : slot.getRecheckAt() > 0 ? "show listed, look in " + longClock(again) : "look again in " + longClock(again);
            return boardRow$says$default(name, bold, here, slot.getProfile() != null ? "OFFLINE" : "ENDED", note, null, 32, null);
        }
        if (slot == this.current && this.rollSeenAt != 0 && !slot.inForBoard()) {
            return boardRow$says(name, bold, here, "NEXT POST", "waiting " + INSTANCE.clock(repostRemaining(slot, now)) + " for it", BotState.Tone.ACTIVE);
        }
        boolean inIt = slot.inForBoard();
        Long by = slot.rollBy();
        if (inIt && by != null && now <= by.longValue() + ROLL_PRESENCE_AFTER_MS) {
            Long from = slot.windowFrom();
            boolean ahead = from != null && from.longValue() > now;
            String clockText = boardClock(slot, now);
            if (Intrinsics.areEqual(clockText, "NOW")) {
                // Red ROLLING only when the draw really is due this second: an exact time is
                // known, or the bot is on this stream watching for it. For a giveaway the bot
                // joined already up, "NOW" is just the latest it could have rolled - it almost
                // certainly drew minutes ago, while the bot was away, so show that instead of
                // a red alert that it could still catch.
                if (here || slot.exact()) {
                    return new BotState.HudBar(name, clockText, 1.0f, BotState.Tone.ALERT, bold, null, 0.0f, "ROLLING", false, true, here, 352, null);
                }
                return boardRow$says$default(name, bold, here, "MISSED", "rolled, bot was away", null, 32, null);
            }
            if (slot.exact()) {
                Intrinsics.checkNotNull(from);
                return new BotState.HudBar(name, clockText, share(from.longValue() - now, 300000L), BotState.Tone.GOOD, bold, null, 0.0f, "EXACT", false, true, here, 352, null);
            }
            // Narrow bounded window: the bot bracketed the post between its last empty check and
            // this sighting to within NARROW_WINDOW_MS, so it knows the roll to within a minute even
            // though it never saw the exact post. Show it as a near-exact countdown (green TIMED),
            // not a vague amber range. Upcoming: "~m:ss" to the middle of the window. Open: "≤m:ss".
            if (from != null && by.longValue() - from.longValue() <= NARROW_WINDOW_MS) {
                long mid = (from.longValue() + by.longValue()) / 2;
                String tight = ahead ? "~" + INSTANCE.clock(mid - now) : "≤" + INSTANCE.clock(by.longValue() - now);
                long fillTo = ahead ? mid : by.longValue();
                return new BotState.HudBar(name, tight, share(Math.max(0L, fillTo - now), 300000L), BotState.Tone.GOOD, bold, null, 0.0f, "TIMED", false, true, here, 352, null);
            }
            float share = share(Math.max(0L, by.longValue() - now), 300000L);
            BotState.Tone tone = BotState.Tone.WARN;
            if (ahead) {
                Intrinsics.checkNotNull(from);
                f = share(from.longValue() - now, 300000L);
            } else {
                f = 0.0f;
            }
            return new BotState.HudBar(name, clockText, share, tone, bold, null, f, "RANGE", true, false, here, 544, null);
        }
        if (inIt && by != null) {
            return boardRow$says$default(name, bold, here, "MISSED", slot == this.current ? "past its latest time" : "rolled, bot was away", null, 32, null);
        }
        if (slot.getLastPresent() && !inIt && slot.cantEnter()) {
            return boardRow$says$default(name, bold, here, "LOCKED", "can't be entered", null, 32, null);
        }
        if (slot.getLastPresent() && !inIt) {
            return boardRow$says(name, bold, here, "NOT IN", "up, not entered yet", BotState.Tone.INFO);
        }
        if (slot == this.current) {
            return checkDone(slot, now) ? boardRow$says$default(name, bold, here, "NONE UP", "no giveaway showing", null, 32, null) : boardRow$says(name, bold, here, "LOOKING", "looking for a giveaway", BotState.Tone.ACTIVE);
        }
        if (slot == lookNext) {
            return boardRow$says(name, bold, here, slot.getLastObservedAt() == 0 ? "NEW" : "NONE UP", "bot looks here next", BotState.Tone.INFO);
        }
        if (slot.getLastObservedAt() == 0) {
            return boardRow$says$default(name, bold, here, "NEW", "not looked at yet", null, 32, null);
        }
        long due = checkDueAt(slot);
        if (due <= now) {
            return boardRow$says$default(name, bold, here, "NONE UP", waiting, null, 32, null);
        }
        return boardRow$says$default(name, bold, here, "NONE UP", "look again in " + INSTANCE.clock(due - now), null, 32, null);
    }

    static /* synthetic */ BotState.HudBar boardRow$says$default(String str, boolean z, boolean z2, String str2, String str3, BotState.Tone tone, int i, Object obj) {
        if ((i & 32) != 0) {
            tone = BotState.Tone.MUTED;
        }
        return boardRow$says(str, z, z2, str2, str3, tone);
    }

    private static final BotState.HudBar boardRow$says(String name, boolean $bold, boolean $here, String tag, String note, BotState.Tone tone) {
        return new BotState.HudBar(name, "", 0.0f, tone, $bold, note, 0.0f, tag, false, false, $here, 832, null);
    }

    private final Slot nextLook(long now) {
        Slot here = this.current;
        if (here != null) {
            if (!(this.navigatingTo == null)) {
                here = null;
            }
            if (here != null) {
                return firstRoll(here, now) != null ? greyCheck(here, now) : patrolStop(here, now);
            }
        }
        return null;
    }

    /* JADX WARN: Code restructure failed: missing block: B:6:0x000e, code lost:
    
        if ((r5.navigatingTo == null) != false) goto L11;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final String waitingNote(long var1) {
       Rotation.Slot var4;
       label26: {
          var4 = this.current;
          if (var4 != null) {
             boolean var3;
             if (this.navigatingTo == null) {
                var3 = true;
             } else {
                var3 = false;
             }

             if (var3) {
                break label26;
             }
          }

          var4 = null;
       }

       Rotation.Slot var5 = this.firstRoll(var4, var1);
       if (var5 == null) {
          return "in line for a look";
       } else {
          String var6;
          var6 = "look between rolls";

          return var6;
       }
    }

    public final long checkDueAt(Slot slot) {
        Intrinsics.checkNotNullParameter(slot, "slot");
        long lastObservedAt = slot.getLastObservedAt() + GREY_STALE_MS;
        long j = 0;
        if (slot.getGaveUpAt() != 0) {
            j = QUIET_REVISIT_MS + slot.getGaveUpAt();
        }
        return Math.max(lastObservedAt, j);
    }

    public final String rollTime(Slot slot, long now) {
        Intrinsics.checkNotNullParameter(slot, "slot");
        Long rollBy = slot.rollBy();
        if (rollBy == null) {
            return "";
        }
        long by = rollBy.longValue();
        Long from = slot.windowFrom();
        if (now > ROLL_PRESENCE_AFTER_MS + by) {
            return "ROLLED";
        }
        if (by <= now) {
            return "NOW";
        }
        if (slot.exact()) {
            return INSTANCE.clock((from != null ? from.longValue() : by) - now);
        }
        if (from == null || from.longValue() <= now) {
            return "by " + INSTANCE.clock(by - now);
        }
        return INSTANCE.clock(from.longValue() - now) + "-" + INSTANCE.clock(by - now);
    }

    /* JADX WARN: Code restructure failed: missing block: B:12:0x003d, code lost:
    
        if ((r11 != null ? r11.longValue() : 0) > r14) goto L17;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final BotState.HudLine nextRollRow(long var1) {
       Iterable var8 = this.slots;
       Collection var7 = new ArrayList();
       Iterator var14 = var8.iterator();

       while (true) {
          boolean var4 = var14.hasNext();
          boolean var3 = true;
          if (!var4) {
             List var11 = (List)var7;
             Rotation.Slot var12 = (Rotation.Slot) CollectionsKt.minWithOrNull(
                var11, ComparisonsKt.compareBy(new Function1[]{new Rotation$nextRollRow$next$2(var1), Rotation$nextRollRow$next$3.INSTANCE})
             );
             if (var12 == null) {
                return this.row("NEXT ROLL none yet", BotState.Tone.PLAIN, true);
             }

             String var15 = StringsKt.take(var12.getLabel(), 14);
             String var18 = StringsKt.padEnd("NEXT " + var15, 19, ' ');
             String var16 = StringsKt.padStart(this.rollTime(var12, var1), 9, ' ');
             String var17 = var18 + var16;
             BotState.Tone var13;
             if (var12.exact()) {
                var13 = BotState.Tone.GOOD;
             } else {
                var13 = BotState.Tone.PLAIN;
             }

             return this.row(var17, var13, true);
          }

          Object var9;
          label35: {
             var9 = var14.next();
             Rotation.Slot var10 = (Rotation.Slot)var9;
             if (var10.getEntered() && !var10.ended(var1)) {
                Long var19 = var10.rollBy();
                long var5;
                if (var19 != null) {
                   var5 = var19;
                } else {
                   var5 = 0L;
                }

                if (var5 > var1) {
                   break label35;
                }
             }

             var3 = false;
          }

          if (var3) {
             var7.add(var9);
          }
       }
    }

    private final Triple<String, String, BotState.Tone> slotScore(Slot slot, long now) {
        if (slot.ended(now)) {
            return new Triple<>("×", "", BotState.Tone.MUTED);
        }
        if (!slot.getEntered()) {
            return (!slot.getLastPresent() || slot.getLastObservedAt() <= 0) ? new Triple<>("○", "", BotState.Tone.MUTED) : new Triple<>("●", "", BotState.Tone.WARN);
        }
        String time = rollTime(slot, now);
        Long from = slot.rollFrom();
        if (Intrinsics.areEqual(time, "ROLLED")) {
            return new Triple<>("○", time, BotState.Tone.MUTED);
        }
        if (Intrinsics.areEqual(time, "NOW") || (from != null && now >= from.longValue())) {
            return new Triple<>("●", time, BotState.Tone.ALERT);
        }
        return new Triple<>("●", time, BotState.Tone.GOOD);
    }

    public final String detail(long now) {
        return this.slots.isEmpty() ? "" : boardAction(now).getLabel();
    }

    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final long getPRESENT_BEFORE_ROLL_MS() {
            return Rotation.PRESENT_BEFORE_ROLL_MS;
        }

        public final void setPRESENT_BEFORE_ROLL_MS$app_debug(long j) {
            Rotation.PRESENT_BEFORE_ROLL_MS = j;
        }

        public final long getROLL_PRESENCE_AFTER_MS() {
            return Rotation.ROLL_PRESENCE_AFTER_MS;
        }

        public final void setROLL_PRESENCE_AFTER_MS$app_debug(long j) {
            Rotation.ROLL_PRESENCE_AFTER_MS = j;
        }

        public final long getHOLD_AFTER_ROLL_MAX_MS() {
            return Rotation.HOLD_AFTER_ROLL_MAX_MS;
        }

        public final void setHOLD_AFTER_ROLL_MAX_MS$app_debug(long j) {
            Rotation.HOLD_AFTER_ROLL_MAX_MS = j;
        }

        public final long getREPOST_WAIT_MS() {
            return Rotation.REPOST_WAIT_MS;
        }

        public final void setREPOST_WAIT_MS$app_debug(long j) {
            Rotation.REPOST_WAIT_MS = j;
        }

        public final long getFF_REPOST_WAIT_MS() {
            return Rotation.FF_REPOST_WAIT_MS;
        }

        public final void setFF_REPOST_WAIT_MS$app_debug(long j) {
            Rotation.FF_REPOST_WAIT_MS = j;
        }

        public final long getREPOST_WAIT_MAX_MS() {
            return Rotation.REPOST_WAIT_MAX_MS;
        }

        public final void setREPOST_WAIT_MAX_MS$app_debug(long j) {
            Rotation.REPOST_WAIT_MAX_MS = j;
        }

        public final double getSTAY_LOSS_MAX() {
            return Rotation.STAY_LOSS_MAX;
        }

        public final void setSTAY_LOSS_MAX$app_debug(double d) {
            Rotation.STAY_LOSS_MAX = d;
        }

        public final double getCHECK_RISK_MAX() {
            return Rotation.CHECK_RISK_MAX;
        }

        public final void setCHECK_RISK_MAX$app_debug(double d) {
            Rotation.CHECK_RISK_MAX = d;
        }

        public final long getBADGE_RENDER_GRACE_MS() {
            return Rotation.BADGE_RENDER_GRACE_MS;
        }

        public final void setBADGE_RENDER_GRACE_MS$app_debug(long j) {
            Rotation.BADGE_RENDER_GRACE_MS = j;
        }

        public final long getNARROW_WINDOW_MS() {
            return Rotation.NARROW_WINDOW_MS;
        }

        public final void setNARROW_WINDOW_MS$app_debug(long j) {
            Rotation.NARROW_WINDOW_MS = j;
        }

        public final long getARRIVED_NO_BADGE_MS() {
            return Rotation.ARRIVED_NO_BADGE_MS;
        }

        public final void setARRIVED_NO_BADGE_MS$app_debug(long j) {
            Rotation.ARRIVED_NO_BADGE_MS = j;
        }

        public final long getRECHECK_AFTER_AWAY_MS() {
            return Rotation.RECHECK_AFTER_AWAY_MS;
        }

        public final void setRECHECK_AFTER_AWAY_MS$app_debug(long j) {
            Rotation.RECHECK_AFTER_AWAY_MS = j;
        }

        public final long getCHECK_MS() {
            return Rotation.CHECK_MS;
        }

        public final void setCHECK_MS$app_debug(long j) {
            Rotation.CHECK_MS = j;
        }

        public final long getGREY_STALE_MS() {
            return Rotation.GREY_STALE_MS;
        }

        public final void setGREY_STALE_MS$app_debug(long j) {
            Rotation.GREY_STALE_MS = j;
        }

        public final long getGREY_HOME_MS() {
            return Rotation.GREY_HOME_MS;
        }

        public final void setGREY_HOME_MS$app_debug(long j) {
            Rotation.GREY_HOME_MS = j;
        }

        public final long getQUIET_REVISIT_MS() {
            return Rotation.QUIET_REVISIT_MS;
        }

        public final void setQUIET_REVISIT_MS$app_debug(long j) {
            Rotation.QUIET_REVISIT_MS = j;
        }

        public final long getMIN_VISIT_MS() {
            return Rotation.MIN_VISIT_MS;
        }

        public final void setMIN_VISIT_MS$app_debug(long j) {
            Rotation.MIN_VISIT_MS = j;
        }

        public final String hours(long ms) {
            long minutes = ms / 60000;
            long j = 60;
            if (minutes % j != 0) {
                return minutes + " minutes";
            }
            if (minutes == 60) {
                return "1 hour";
            }
            return (minutes / j) + " hours";
        }

        public final String clock(long ms) {
            long total = (Math.max(ms, 0L) + 999) / 1000;
            long j = 60;
            String format = String.format("%d:%02d", Arrays.copyOf(new Object[]{Long.valueOf(total / j), Long.valueOf(total % j)}, 2));
            Intrinsics.checkNotNullExpressionValue(format, "format(...)");
            return format;
        }

        public final boolean isCollapse(int count, int before) {
            return count * 2 <= before && before - count >= 3;
        }

        public final String giveawayNumber(String title) {
            List<String> groupValues;
            Intrinsics.checkNotNullParameter(title, "title");
            MatchResult find$default = Rotation.GIVEAWAY_NUMBER.find(title, 0);
            if (find$default == null || (groupValues = find$default.getGroupValues()) == null) {
                return null;
            }
            return groupValues.get(1);
        }

        public final int dipAllowed(int before) {
            return Math.max(5, before / 20);
        }
    }

    /** The smallest of some times, or null if there are none. */
    static Long minL(Iterable<?> xs) {
        Long best = null;
        for (Object o : xs) {
            Long v = (Long) o;
            if (best == null || v < best) best = v;
        }
        return best;
    }

    /** The largest of some times, or null if there are none. */
    static Long maxL(Iterable<?> xs) {
        Long best = null;
        for (Object o : xs) {
            Long v = (Long) o;
            if (best == null || v > best) best = v;
        }
        return best;
    }
}
