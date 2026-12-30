package com.whatnotbot.giveaway;

import kotlin.Metadata;
import com.whatnotbot.giveaway.FollowedHosts;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

public final class FollowedRoute {
    public static final int BACKS_MAX = 3;
    public static final long BACK_WAIT_MS = 2500;
    public static final int FAILURES_MAX = 3;
    public static final int HOME_OPENS_MAX = 2;
    public static final long HOME_WAIT_MS = 6000;
    public static final long OFF_PAGE_MS = 1800000;
    public static final long OTHER_PAGE_WAIT_MS = 1200;
    public static final long PAGE_LOAD_WAIT_MS = 3000;
    public static final long PAGE_SETTLE_MS = 350;
    public static final int SCROLLS_MAX = 12;
    public static final long SCROLL_SETTLE_MS = 450;
    public static final long TAB_SETTLE_MS = 1200;
    public static final int TAPS_MAX = 2;
    public static final long TAP_WAIT_MS = 3500;
    public static final int WRONG_STREAMS_MAX = 2;
    public static final long WRONG_STREAM_MS = 3000;
    private int backs;
    private boolean down;
    private boolean dumped;
    private int failures;
    private final RouteHands hands;
    private int homeOpens;
    private String host;
    private String lastView;
    private final HashMap<String, Long> offPage;
    private final Function0<List<String>> order;
    private boolean reversed;
    private boolean sawBottom;
    private boolean sawTop;
    private int scrollWay;
    private int scrolls;
    private long settleMs;
    private Step step;
    private long stepAt;
    private boolean tabPressed;
    private boolean tabWanted;
    private int taps;
    private boolean triedBothWays;
    private boolean viaProfile;
    private int workingWay;
    private String wrongSeen;
    private int wrongStreams;
    private static final List<String> WAYS = CollectionsKt.listOf(new String[]{"the list's own scroll", "a slow swipe"});

    public interface PageLook {
        Boolean canScroll(boolean down);

        boolean chatBox();

        int getHeight();

        int getWidth();

        List<FollowedHosts.Label> labels();

        void pressShow(int label, boolean tap);

        void pressTab();

        void scroll(boolean down, int way);

        String streamHost();

        boolean tabShown();
    }

    public interface RouteHands {
        void dump(String why);

        void log(String message);

        boolean openHome();

        boolean openProfile(String host);

        void pressBack();
    }

    private enum Step {
        LEAVE,
        HOME,
        FIND,
        TAPPED;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<Step> getEntries() {
            return $ENTRIES;
        }
    }

    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[Step.values().length];
            try {
                iArr[Step.LEAVE.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[Step.HOME.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[Step.FIND.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                iArr[Step.TAPPED.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public FollowedRoute(RouteHands hands, Function0<? extends List<String>> order) {
        Intrinsics.checkNotNullParameter(hands, "hands");
        Intrinsics.checkNotNullParameter(order, "order");
        this.hands = hands;
        this.order = (Function0) order;
        this.offPage = new HashMap<>();
        this.step = Step.FIND;
        this.down = true;
    }

    public final String getHost() {
        return this.host;
    }

    public final boolean getActive() {
        return this.host != null;
    }

    public final int getFailures() {
        return this.failures;
    }

    public final boolean getGivenUp() {
        return this.failures >= 3;
    }

    private final String key(String host) {
        String lowerCase = host.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        return lowerCase;
    }

    public final void notOnPage(Collection<String> hosts, long now) {
        Intrinsics.checkNotNullParameter(hosts, "hosts");
        Collection<String> $this$forEach$iv = hosts;
        for (Object element$iv : $this$forEach$iv) {
            String it = (String) element$iv;
            this.offPage.put(key(it), Long.valueOf(now));
        }
    }

    public final void forget() {
        this.offPage.clear();
    }

    /* JADX WARN: Removed duplicated region for block: B:11:0x0034  */
    /* JADX WARN: Removed duplicated region for block: B:14:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public final boolean fromProfile(String var1, long var2) {
       Intrinsics.checkNotNullParameter(var1, "host");
       boolean var7 = this.getGivenUp();
       boolean var6 = true;
       boolean var5 = var6;
       if (!var7) {
          boolean var9;
          label22: {
             Long var8 = this.offPage.get(this.key(var1));
             if (var8 != null) {
                if (var2 - var8 < 1800000L) {
                   var9 = true;
                } else {
                   var9 = false;
                }

                if (var9) {
                   var9 = true;
                   break label22;
                }
             }

             var9 = false;
          }

          if (var9) {
             var5 = var6;
          } else {
             var5 = false;
          }
       }

       return var5;
    }

    public final boolean start(String host, PageLook look, long now) {
        Intrinsics.checkNotNullParameter(host, "host");
        this.host = host;
        this.viaProfile = fromProfile(host, now);
        this.backs = 0;
        this.homeOpens = 0;
        this.tabWanted = false;
        this.tabPressed = false;
        this.taps = 0;
        this.scrolls = 0;
        this.sawTop = false;
        this.sawBottom = false;
        this.reversed = false;
        this.scrollWay = this.workingWay;
        this.lastView = null;
        this.triedBothWays = false;
        this.wrongStreams = 0;
        this.wrongSeen = null;
        String then = this.viaProfile ? "their profile from Whatnot's home - they have no show on Followed Hosts" : "their live show on Followed Hosts";
        if (look == null) {
            this.hands.log("Opening " + host + ": Whatnot's home, then " + then);
            home(now);
        } else if (look.chatBox()) {
            this.hands.log("Opening " + host + ": Back out of this stream, then " + then);
            this.backs = 1;
            this.hands.pressBack();
            go(Step.LEAVE, now);
        } else if (look.tabShown()) {
            this.hands.log("Opening " + host + ": " + then);
            atHome(host, now);
        } else {
            this.hands.log("Opening " + host + ": Back to Whatnot's home, then " + then);
            this.backs = 1;
            this.hands.pressBack();
            go(Step.LEAVE, now);
        }
        return true;
    }

    public final void stop(boolean arrived) {
        if (this.host != null && arrived) {
            this.failures = 0;
        }
        this.host = null;
    }

    public final void offScreen(long now) {
        if (this.host == null) {
            return;
        }
        if (this.step != Step.HOME || now - this.stepAt >= 6000) {
            this.hands.log("Whatnot is off screen with " + this.host + "'s stream not open yet - opening Whatnot's home");
            home(now);
        }
    }

    public final void tick(PageLook look, long now) {
        Intrinsics.checkNotNullParameter(look, "look");
        String host = this.host;
        if (host == null) {
        }
        long waited = now - this.stepAt;
        switch (WhenMappings.$EnumSwitchMapping$0[this.step.ordinal()]) {
            case 1:
                leave(host, look, now, waited);
                break;
            case 2:
                if (!look.chatBox() && look.tabShown()) {
                    atHome(host, now);
                    break;
                } else if (waited >= 6000) {
                    fallBack(host, "Whatnot's home did not come up", true);
                    break;
                }
                break;
            case 3:
                find(host, look, now, waited);
                break;
            case 4:
                if (!look.chatBox()) {
                    if (waited >= TAP_WAIT_MS && look.tabShown()) {
                        if (this.taps < 2) {
                            go(Step.FIND, now);
                            this.settleMs = 0L;
                            break;
                        } else {
                            if (!this.dumped) {
                                this.dumped = true;
                                this.hands.dump(host + "'s live show on Followed Hosts pressed and tapped, still not open");
                            }
                            fallBack(host, "their live show there was pressed and tapped and did not open", true);
                            break;
                        }
                    }
                } else {
                    String shown = look.streamHost();
                    if (shown == null || StringsKt.equals(shown, host, true) || waited < 3000) {
                        this.wrongSeen = null;
                        break;
                    } else if (!StringsKt.equals(shown, this.wrongSeen, true)) {
                        this.wrongSeen = shown;
                        break;
                    } else {
                        this.wrongSeen = null;
                        this.wrongStreams++;
                        if (this.wrongStreams >= 2) {
                            fallBack(host, "their live show there opened " + shown + "'s stream instead, twice", true);
                            break;
                        } else {
                            this.hands.log("Tapping " + host + "'s live show opened " + shown + "'s stream instead - Back to try again");
                            this.backs = 1;
                            this.hands.pressBack();
                            go(Step.LEAVE, now);
                            break;
                        }
                    }
                }
                break;
        }
    }

    private final void leave(String host, PageLook look, long now, long waited) {
        if (!look.chatBox() && look.tabShown()) {
            atHome(host, now);
            return;
        }
        boolean stream = look.chatBox();
        if (waited < (stream ? BACK_WAIT_MS : 1200L)) {
            return;
        }
        if (this.backs < 3) {
            this.backs++;
            this.hands.log(stream ? "Still on the stream " + (waited / 1000) + "s after Back - pressing Back again" : "Not back at Whatnot's home yet - the page the stream was opened from is up - pressing Back again");
            this.hands.pressBack();
            this.stepAt = now;
            return;
        }
        this.hands.log("Back " + this.backs + " times has not reached Whatnot's home - opening it");
        home(now);
    }

    private final void atHome(String host, long now) {
        if (this.viaProfile) {
            this.host = null;
            this.hands.openProfile(host);
        } else {
            go(Step.FIND, now);
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:156:0x0406  */
    /* JADX WARN: Removed duplicated region for block: B:157:0x040a  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private final void find(String var1, FollowedRoute.PageLook var2, long var3, long var5) {
       if (!var2.chatBox() && var2.tabShown()) {
          if (var5 >= this.settleMs) {
             List var16 = var2.labels();
             Integer var11 = FollowedHosts.INSTANCE.liveLabelOf(var1, var16, var2.getWidth(), var2.getHeight());
             if (var11 != null) {
                this.taps++;
                boolean var30;
                if (this.taps > 1) {
                   var30 = true;
                } else {
                   var30 = false;
                }

                FollowedRoute.RouteHands var39 = this.hands;
                if (var30) {
                   var1 = "Followed Hosts: pressing " + var1 + "'s live show did nothing - tapping it";
                } else {
                   var1 = "Followed Hosts: " + var1 + "'s live show is on screen, pressing it";
                }

                var39.log(var1);
                var2.pressShow(var11, var30);
                this.go(FollowedRoute.Step.TAPPED, var3);
             } else {
                List var17 = FollowedHosts.INSTANCE.liveHosts(var16, var2.getWidth(), var2.getHeight());
                List var14 = FollowedHosts.INSTANCE.comingHosts(var16, var2.getWidth(), var2.getHeight());
                List var15 = this.order.invoke();
                Iterable var10 = var17;
                Collection var18 = new ArrayList();

                for (Object var21 : var10) {
                   String var20 = (String)var21;
                   Iterable var13 = var15;
                   boolean var7;
                   if (var13 instanceof Collection && ((Collection)var13).isEmpty()) {
                      var7 = false;
                   } else {
                      Iterator var12 = var13.iterator();

                      while (true) {
                         if (!var12.hasNext()) {
                            var7 = false;
                            break;
                         }

                         if (StringsKt.equals((String)var12.next(), var20, true)) {
                            var7 = true;
                            break;
                         }
                      }
                   }

                   if (var7) {
                      var18.add(var21);
                   }
                }

                List var40 = (List)var18;
                if (!this.tabPressed && this.scrolls == 0 && (this.tabWanted || var17.isEmpty() ^ true && var40.isEmpty())) {
                   this.tabPressed = true;
                   var2.pressTab();
                   this.stepAt = var3;
                   this.settleMs = 1200L;
                   this.lastView = null;
                } else if (!var17.isEmpty() || !var14.isEmpty() || this.scrolls != 0 || var5 >= 3000L) {
                   String var42 = "";
                   String var43 = CollectionsKt.joinToString(FollowedHosts.INSTANCE.liveMarks(var16, var2.getWidth(), var2.getHeight()), ", ", "", "", -1, "...", new FollowedRoute$find$view$1(var16));
                   String var31 = CollectionsKt.joinToString(var17, ", ", "", "", -1, "...", null);
                   String var51 = var43 + "|" + var31;
                   if (this.scrolls > 0 && Intrinsics.areEqual(var51, this.lastView)) {
                      if (!this.triedBothWays) {
                         this.triedBothWays = true;
                         this.scrollWay = 1 - this.scrollWay;
                         var42 = " - the page did not move, trying " + WAYS.get(this.scrollWay) + " instead";
                      } else {
                         if (this.down) {
                            this.sawBottom = true;
                         } else {
                            this.sawTop = true;
                         }

                         this.triedBothWays = false;
                         this.scrollWay = this.workingWay;
                      }
                   } else {
                      if (this.scrolls > 0) {
                         this.workingWay = this.scrollWay;
                      }

                      this.triedBothWays = false;
                   }

                   if (Intrinsics.areEqual(var2.canScroll(false), false)) {
                      this.sawTop = true;
                   }

                   if (Intrinsics.areEqual(var2.canScroll(true), false) || var14.isEmpty() ^ true || var17.isEmpty()) {
                      this.sawBottom = true;
                   }

                   if (this.sawTop && this.sawBottom) {
                      this.offPage.put(this.key(var1), var3);
                      this.host = null;
                      FollowedRoute.RouteHands var38 = this.hands;
                      String var23;
                      if (var17.isEmpty()) {
                         var23 = "nobody on screen";
                      } else {
                         var23 = CollectionsKt.joinToString(var17, ", ", "", "", -1, "...", null);
                      }

                      var38.log(
                         "Followed Hosts: "
                            + var1
                            + " has no live show on the page (live there: "
                            + var23
                            + ") - opening their profile from here, and from now on"
                      );
                      this.hands.openProfile(var1);
                   } else if (this.scrolls >= 12) {
                      int var29 = this.scrolls;
                      this.fallBack(var1, "their live show was not found on Followed Hosts in " + var29 + " moves of the page", false);
                   } else {
                      boolean var9 = false;
                      boolean var24;
                      if (var42.length() == 0) {
                         var24 = true;
                      } else {
                         var24 = false;
                      }

                      if (var24) {
                         if (!this.sawBottom) {
                            if (this.sawTop) {
                               var9 = true;
                            } else {
                               int var24i = 0;
                               Iterator var44 = var15.iterator();

                               int var8;
                               while (true) {
                                  if (!var44.hasNext()) {
                                     var8 = -1;
                                     break;
                                  }

                                  if (StringsKt.equals((String)var44.next(), var1, true)) {
                                     var8 = var24i;
                                     break;
                                  }

                                  var24i++;
                               }

                               Iterable var45 = var40;
                               Collection var52 = new ArrayList(CollectionsKt.collectionSizeOrDefault(var45, 10));
                               Iterator var50 = var45.iterator();
                               List var33 = var15;

                               while (var50.hasNext()) {
                                  String var49 = (String)var50.next();
                                  var24i = 0;
                                  Iterator var47 = var33.iterator();

                                  while (true) {
                                     if (!var47.hasNext()) {
                                        var24i = -1;
                                        break;
                                     }

                                     if (StringsKt.equals((String)var47.next(), var49, true)) {
                                        break;
                                     }

                                     var24i++;
                                  }

                                  var52.add(var24i);
                               }

                               label176: {
                                  List var34 = (List)var52;
                                  if (var8 >= 0 && var34.isEmpty() ^ true) {
                                     var10 = var34;
                                     boolean var28;
                                     if (var10 instanceof Collection && ((Collection)var10).isEmpty()) {
                                        var28 = true;
                                     } else {
                                        label261: {
                                           Iterator var36 = var10.iterator();

                                           while (var36.hasNext()) {
                                              if (((Number)var36.next()).intValue() > var8) {
                                                 var28 = true;
                                              } else {
                                                 var28 = false;
                                              }

                                              if (!var28) {
                                                 var28 = false;
                                                 break label261;
                                              }
                                           }

                                           var28 = true;
                                        }
                                     }

                                     if (var28) {
                                        var9 = false;
                                        break label176;
                                     }
                                  }

                                  var9 = true;
                               }

                               if (this.scrolls != 0 && var9 != this.down) {
                                  if (!this.reversed) {
                                     this.reversed = true;
                                  } else {
                                     var9 = this.down;
                                  }
                               }
                            }
                         }

                         this.down = var9;
                      }

                      this.scrolls++;
                      this.lastView = var51;
                      FollowedRoute.RouteHands var46 = this.hands;
                      String var37;
                      if (var17.isEmpty()) {
                         var37 = "no live show";
                      } else {
                         var37 = CollectionsKt.joinToString(var17, ", ", "", "", -1, "...", null);
                      }

                      String var41;
                      if (this.down) {
                         var41 = "down";
                      } else {
                         var41 = "up";
                      }

                      var46.log(
                         "Followed Hosts: " + var1 + "'s live show is not on screen (showing " + var37 + ") - moving the page " + var41 + " by " + WAYS.get(this.scrollWay) + var42
                      );
                      var2.scroll(this.down, this.scrollWay);
                      this.stepAt = var3;
                      this.settleMs = SCROLL_SETTLE_MS;
                   }
                }
             }
          }
       } else {
          this.step = FollowedRoute.Step.LEAVE;
       }
    }

    private final void go(Step to, long now) {
        this.step = to;
        this.stepAt = now;
        this.settleMs = to == Step.FIND ? 350L : 0L;
    }

    private final void home(long now) {
        String host = this.host;
        if (host == null) {
            return;
        }
        if (this.homeOpens >= 2) {
            fallBack(host, "Whatnot's home could not be brought up", true);
            return;
        }
        this.homeOpens++;
        this.tabWanted = true;
        this.tabPressed = false;
        this.scrolls = 0;
        this.sawTop = false;
        this.sawBottom = false;
        this.reversed = false;
        this.lastView = null;
        this.hands.openHome();
        go(Step.HOME, now);
    }

    private final void fallBack(String host, String why, boolean failed) {
        this.host = null;
        if (failed) {
            this.failures++;
        }
        this.hands.log("Followed Hosts: " + host + " - " + why + ". Opening their profile instead");
        if (failed && getGivenUp()) {
            this.hands.log("Followed Hosts has not opened a stream " + this.failures + " times running - opening every host from their profile for the rest of this run");
        }
        this.hands.openProfile(host);
    }
}
