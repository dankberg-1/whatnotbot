package com.whatnotbot.giveaway;

import kotlin.Metadata;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

public final /* data */ class ProfileView {
    private final boolean listed;
    private final boolean live;
    private final boolean loading;
    private final List<ListedShow> shows;

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ ProfileView copy$default(ProfileView profileView, boolean z, boolean z2, boolean z3, List list, int i, Object obj) {
        if ((i & 1) != 0) {
            z = profileView.live;
        }
        if ((i & 2) != 0) {
            z2 = profileView.loading;
        }
        if ((i & 4) != 0) {
            z3 = profileView.listed;
        }
        if ((i & 8) != 0) {
            list = profileView.shows;
        }
        return profileView.copy(z, z2, z3, list);
    }

    
    public final boolean component1() {
        return this.live;
    }

    
    public final boolean component2() {
        return this.loading;
    }

    
    public final boolean component3() {
        return this.listed;
    }

    public final List<ListedShow> component4() {
        return this.shows;
    }

    public final ProfileView copy(boolean live, boolean loading, boolean listed, List<ListedShow> shows) {
        Intrinsics.checkNotNullParameter(shows, "shows");
        return new ProfileView(live, loading, listed, shows);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ProfileView)) {
            return false;
        }
        ProfileView profileView = (ProfileView) other;
        return this.live == profileView.live && this.loading == profileView.loading && this.listed == profileView.listed && Intrinsics.areEqual(this.shows, profileView.shows);
    }

    public int hashCode() {
        return (((((Boolean.hashCode(this.live) * 31) + Boolean.hashCode(this.loading)) * 31) + Boolean.hashCode(this.listed)) * 31) + this.shows.hashCode();
    }

    public String toString() {
        return "ProfileView(live=" + this.live + ", loading=" + this.loading + ", listed=" + this.listed + ", shows=" + this.shows + ")";
    }

    public ProfileView(boolean live, boolean loading, boolean listed, List<ListedShow> shows) {
        Intrinsics.checkNotNullParameter(shows, "shows");
        this.live = live;
        this.loading = loading;
        this.listed = listed;
        this.shows = shows;
    }

    public /* synthetic */ ProfileView(boolean z, boolean z2, boolean z3, List list, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(z, (i & 2) != 0 ? false : z2, (i & 4) != 0 ? false : z3, (i & 8) != 0 ? CollectionsKt.emptyList() : list);
    }

    public final boolean getLive() {
        return this.live;
    }

    public final boolean getLoading() {
        return this.loading;
    }

    public final boolean getListed() {
        return this.listed;
    }

    public final List<ListedShow> getShows() {
        return this.shows;
    }
}
