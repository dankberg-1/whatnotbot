package com.whatnotbot.giveaway;

import kotlin.Metadata;
import java.util.List;
import kotlin.jvm.internal.Intrinsics;

public interface Screen {
    BadgeReading badge();

    Boolean badgeSaysIn();

    boolean chatBox();

    boolean ended();

    String header();

    boolean infoPage();

    ProfileView profile();

    boolean showsName(String name);

    String strayGiveawayLabels();

    List<String> winnerTexts();

    public static final class DefaultImpls {
        public static ProfileView profile(Screen $this) {
            return null;
        }

        public static boolean showsName(Screen $this, String name) {
            Intrinsics.checkNotNullParameter(name, "name");
            return false;
        }
    }
}
