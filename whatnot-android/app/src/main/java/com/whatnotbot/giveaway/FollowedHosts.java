package com.whatnotbot.giveaway;

import kotlin.Metadata;
import com.whatnotbot.giveaway.FollowedHosts;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;

public final class FollowedHosts {
    public static final FollowedHosts INSTANCE = new FollowedHosts();
    private static final Regex LIVE = new Regex("live\\s*[·•]\\s*[\\d.,]+\\s*[kKmM]?", RegexOption.IGNORE_CASE);
    private static final Regex USERNAME = new Regex("[A-Za-z0-9_.-]{2,40}");
    private static final Set<String> NOT_HOSTS = SetsKt.setOf(new String[]{"home", "categories", "activity", "account", "live", "shows", "repacks", "follow", "following", "share", "shop", "support", "reviews", "clips", "sold", "today", "tomorrow", "message", "unfollow", "bookmark", "inbox", "notifications", "referrals"});
    private static final Regex COUNT = new Regex("\\d[\\d.,]*\\s*[kKmM]?");
    private static final Regex COMING = new Regex("\\d{1,2}:\\d{2}\\s*[ap]\\.?\\s?m", RegexOption.IGNORE_CASE);

    private FollowedHosts() {
    }

    public static final /* data */ class Label {
        private final int bottom;
        private final int left;
        private final int right;
        private final String text;
        private final int top;

        public static /* synthetic */ Label copy$default(Label label, String str, int i, int i2, int i3, int i4, int i5, Object obj) {
            if ((i5 & 1) != 0) {
                str = label.text;
            }
            if ((i5 & 2) != 0) {
                i = label.left;
            }
            int i6 = i;
            if ((i5 & 4) != 0) {
                i2 = label.top;
            }
            int i7 = i2;
            if ((i5 & 8) != 0) {
                i3 = label.right;
            }
            int i8 = i3;
            if ((i5 & 16) != 0) {
                i4 = label.bottom;
            }
            return label.copy(str, i6, i7, i8, i4);
        }

        
        public final String component1() {
            return this.text;
        }

        
        public final int component2() {
            return this.left;
        }

        
        public final int component3() {
            return this.top;
        }

        
        public final int component4() {
            return this.right;
        }

        
        public final int component5() {
            return this.bottom;
        }

        public final Label copy(String text, int left, int top, int right, int bottom) {
            Intrinsics.checkNotNullParameter(text, "text");
            return new Label(text, left, top, right, bottom);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Label)) {
                return false;
            }
            Label label = (Label) other;
            return Intrinsics.areEqual(this.text, label.text) && this.left == label.left && this.top == label.top && this.right == label.right && this.bottom == label.bottom;
        }

        public int hashCode() {
            return (((((((this.text.hashCode() * 31) + Integer.hashCode(this.left)) * 31) + Integer.hashCode(this.top)) * 31) + Integer.hashCode(this.right)) * 31) + Integer.hashCode(this.bottom);
        }

        public String toString() {
            return "Label(text=" + this.text + ", left=" + this.left + ", top=" + this.top + ", right=" + this.right + ", bottom=" + this.bottom + ")";
        }

        public Label(String text, int left, int top, int right, int bottom) {
            Intrinsics.checkNotNullParameter(text, "text");
            this.text = text;
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
        }

        public final int getBottom() {
            return this.bottom;
        }

        public final int getLeft() {
            return this.left;
        }

        public final int getRight() {
            return this.right;
        }

        public final String getText() {
            return this.text;
        }

        public final int getTop() {
            return this.top;
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:9:0x0071, code lost:
    
        if (com.whatnotbot.giveaway.FollowedHosts.INSTANCE.hostOf(r19.get(r14), r19, r20, r21, true) == null) goto L13;
     */
    /* JADX WARN: Removed duplicated region for block: B:12:0x007d A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:16:0x0020 A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public final List<Integer> liveMarks(List<FollowedHosts.Label> var1, int var2, int var3) {
       Intrinsics.checkNotNullParameter(var1, "labels");
       Iterable var6 = CollectionsKt.getIndices(var1);
       Collection var5 = new ArrayList();

       for (Object var7 : var6) {
          int var4 = ((Number)var7).intValue();
          String var8 = StringsKt.trim(((FollowedHosts.Label)var1.get(var4)).getText()).toString();
          boolean var9;
          if (INSTANCE.isLive(var8) || COUNT.matches(var8) && !bookmarkCount(var1.get(var4), var1) && INSTANCE.hostOf((FollowedHosts.Label)var1.get(var4), var1, var2, var3, true) != null) {
             var9 = true;
          } else {
             var9 = false;
          }

          if (var9) {
             var5.add(var7);
          }
       }

       return (List<Integer>)var5;
    }

    /**
     * Whether a number is the bookmark count of a show that has not started: it sits right under
     * the Bookmark button. Read as a viewer count, it made an offline host look live.
     */
    static boolean bookmarkCount(Label count, List<Label> labels) {
        int middle = (count.getLeft() + count.getRight()) / 2;
        for (Label l : labels) {
            if (!l.getText().trim().equalsIgnoreCase("Bookmark")) continue;
            int size = Math.max(l.getBottom() - l.getTop(), l.getRight() - l.getLeft());
            if (middle >= l.getLeft() - size / 2 && middle <= l.getRight() + size / 2
                && count.getTop() >= l.getTop() && count.getTop() <= l.getBottom() + size) {
                return true;
            }
        }
        return false;
    }

    public final boolean isLive(String text) {
        Intrinsics.checkNotNullParameter(text, "text");
        return LIVE.matches(StringsKt.trim((CharSequence) text).toString());
    }

    public final List<String> comingHosts(List<Label> labels, int screenWidth, int screenHeight) {
        Intrinsics.checkNotNullParameter(labels, "labels");
        List<Label> $this$filter$iv = labels;
        Collection destination$iv$iv = new ArrayList();
        for (Object element$iv$iv : $this$filter$iv) {
            Label it = (Label) element$iv$iv;
            if (it.getText().length() <= 40 && COMING.containsMatchIn(it.getText())) {
                destination$iv$iv.add(element$iv$iv);
            }
        }
        Iterable $this$mapNotNull$iv = (List) destination$iv$iv;
        Collection destination$iv$iv2 = new ArrayList();
        for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
            String hostOf$default = hostOf$default(INSTANCE, (Label) element$iv$iv$iv, labels, screenWidth, screenHeight, false, 16, null);
            if (hostOf$default != null) {
                destination$iv$iv2.add(hostOf$default);
            }
        }
        return CollectionsKt.distinct((List) destination$iv$iv2);
    }

    public final boolean hasLive(String text) {
        Intrinsics.checkNotNullParameter(text, "text");
        return LIVE.containsMatchIn(text);
    }

    /* JADX WARN: Code restructure failed: missing block: B:23:0x0074, code lost:
    
        if (r4 == null) goto L29;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public final String hostFromHeader(String header) {
        if (header == null) return null;
        String first = (String) CollectionsKt.firstOrNull(StringsKt.split(header, new char[]{'|'}, false, 0));
        if (first == null) return null;
        String name = StringsKt.removePrefix(StringsKt.trim(first).toString(), "@");
        if (!USERNAME.matches(name)) return null;
        if (NOT_HOSTS.contains(name.toLowerCase(Locale.ROOT))) return null;
        boolean allDigits = true;
        for (int k = 0; k < name.length(); k++) {
            if (!Character.isDigit(name.charAt(k))) { allDigits = false; break; }
        }
        return allDigits ? null : name;
    }

    public final List<String> liveHosts(List<Label> labels, int screenWidth, int screenHeight) {
        Intrinsics.checkNotNullParameter(labels, "labels");
        final int rowSlack = RangesKt.coerceAtLeast(screenHeight / 50, 1);
        Iterable $this$map$iv = liveMarks(labels, screenWidth, screenHeight);
        Collection destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
        for (Object item$iv$iv : $this$map$iv) {
            int it = ((Number) item$iv$iv).intValue();
            destination$iv$iv.add(labels.get(it));
        }
        Iterable $this$mapNotNull$iv = CollectionsKt.sortedWith((List) destination$iv$iv, ComparisonsKt.compareBy(new Function1<Label, Comparable<?>>() { // from class: com.whatnotbot.giveaway.FollowedHosts$liveHosts$2
            
            @Override // kotlin.jvm.functions.Function1
            public final Comparable<?> invoke(FollowedHosts.Label it2) {
                Intrinsics.checkNotNullParameter(it2, "it");
                return Integer.valueOf(it2.getTop() / rowSlack);
            }
        }, new Function1<Label, Comparable<?>>() { // from class: com.whatnotbot.giveaway.FollowedHosts$liveHosts$3
            @Override // kotlin.jvm.functions.Function1
            public final Comparable<?> invoke(FollowedHosts.Label it2) {
                Intrinsics.checkNotNullParameter(it2, "it");
                return Integer.valueOf(it2.getLeft());
            }
        }));
        Collection destination$iv$iv2 = new ArrayList();
        for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
            Label live = (Label) element$iv$iv$iv;
            String hostOf$default = hostOf$default(INSTANCE, live, labels, screenWidth, screenHeight, false, 16, null);
            if (hostOf$default != null) {
                destination$iv$iv2.add(hostOf$default);
            }
        }
        return CollectionsKt.distinct((List) destination$iv$iv2);
    }

    public final Integer liveLabelOf(String host, List<Label> labels, int screenWidth, int screenHeight) {
        Object element$iv;
        Intrinsics.checkNotNullParameter(host, "host");
        Intrinsics.checkNotNullParameter(labels, "labels");
        Iterable $this$firstOrNull$iv = liveMarks(labels, screenWidth, screenHeight);
        Iterator it = $this$firstOrNull$iv.iterator();
        while (true) {
            if (it.hasNext()) {
                element$iv = it.next();
                int i = ((Number) element$iv).intValue();
                if (StringsKt.equals(hostOf$default(INSTANCE, labels.get(i), labels, screenWidth, screenHeight, false, 16, null), host, true)) {
                    break;
                }
            } else {
                element$iv = null;
                break;
            }
        }
        return (Integer) element$iv;
    }

    static /* synthetic */ String hostOf$default(FollowedHosts followedHosts, Label label, List list, int i, int i2, boolean z, int i3, Object obj) {
        boolean z2;
        if ((i3 & 16) == 0) {
            z2 = z;
        } else {
            z2 = false;
        }
        return followedHosts.hostOf(label, list, i, i2, z2);
    }

    /* JADX WARN: Removed duplicated region for block: B:23:0x00a4 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:27:0x001b A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final String hostOf(FollowedHosts.Label live, List<FollowedHosts.Label> labels, int screenWidth, int screenHeight, boolean underName) {
        int maxGap = screenHeight * 6 / 100;
        int maxShift = screenWidth / 4;
        int overlap = screenHeight / 50;
        Label best = null;
        int bestGap = Integer.MAX_VALUE;
        for (Label l : labels) {
            String text = StringsKt.trim(l.getText()).toString();
            if (!USERNAME.matches(text)) continue;
            if (NOT_HOSTS.contains(text.toLowerCase(Locale.ROOT))) continue;
            if (COUNT.matches(text)) continue;
            if (l.getBottom() > live.getTop() + overlap) continue;
            if (live.getTop() - l.getBottom() > maxGap) continue;
            if (Math.abs(l.getLeft() - live.getLeft()) > maxShift) continue;
            if (underName && !(live.getLeft() <= l.getLeft() + screenWidth / 36 && l.getBottom() <= live.getTop())) continue;
            int gap = live.getTop() - l.getBottom();
            // minByOrNull: the first of equal gaps wins
            if (best == null || gap < bestGap) {
                best = l;
                bestGap = gap;
            }
        }
        return best == null ? null : StringsKt.trim(best.getText()).toString();
    }
}
