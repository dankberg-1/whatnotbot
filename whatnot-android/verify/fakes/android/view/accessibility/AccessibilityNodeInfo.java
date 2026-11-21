package android.view.accessibility;
import android.graphics.Rect;
import java.util.*;
/** A plain tree node standing in for Android's, so screen readers can run off the phone. */
public class AccessibilityNodeInfo {
    public static StringBuilder actions = new StringBuilder();
    public CharSequence text, desc, cls = "android.view.View", pkg = "com.whatnot.whatnot", hint, tooltip, pane, state;
    public String viewId;
    public boolean visible = true, clickable, enabled = true, scrollable, selected;
    public Rect bounds = new Rect();
    public AccessibilityNodeInfo parent;
    public List<AccessibilityNodeInfo> kids = new ArrayList<>();
    public static final class RangeInfo { public float getMin() { return 0; } public float getMax() { return 0; } public float getCurrent() { return 0; } public int getType() { return 0; } }
    public static final class AccessibilityAction {
        int id; public AccessibilityAction(int id, CharSequence l) { this.id = id; }
        public int getId() { return id; }
        public static final AccessibilityAction ACTION_SCROLL_DOWN = new AccessibilityAction(16908346, null);
        public static final AccessibilityAction ACTION_SCROLL_UP = new AccessibilityAction(16908344, null);
    }
    public CharSequence getText() { return text; }
    public CharSequence getContentDescription() { return desc; }
    public CharSequence getClassName() { return cls; }
    public CharSequence getPackageName() { return pkg; }
    public CharSequence getHintText() { return hint; }
    public CharSequence getTooltipText() { return tooltip; }
    public CharSequence getPaneTitle() { return pane; }
    public CharSequence getStateDescription() { return state; }
    public String getViewIdResourceName() { return viewId; }
    public RangeInfo getRangeInfo() { return null; }
    public android.os.Bundle getExtras() { return null; }
    public List<AccessibilityAction> getActionList() { return scrollable ? List.of(AccessibilityAction.ACTION_SCROLL_DOWN, AccessibilityAction.ACTION_SCROLL_UP) : List.of(); }
    public boolean isVisibleToUser() { return visible; }
    public boolean isClickable() { return clickable; }
    public boolean isEnabled() { return enabled; }
    public boolean isScrollable() { return scrollable; }
    public boolean isSelected() { return selected; }
    public boolean isFocused() { return false; }
    public boolean isCheckable() { return false; }
    public boolean isChecked() { return false; }
    public void getBoundsInScreen(Rect r) { r.set(bounds); }
    public AccessibilityNodeInfo getParent() { return parent; }
    public int getChildCount() { return kids.size(); }
    public AccessibilityNodeInfo getChild(int i) { return i < kids.size() ? kids.get(i) : null; }
    public boolean performAction(int a) { actions.append("act ").append(a).append(" on ").append(this).append('\n'); return clickable || scrollable; }
    public boolean performAction(int a, android.os.Bundle b) { return performAction(a); }
    public boolean refresh() { return true; }
    public void recycle() {}
    public List<AccessibilityNodeInfo> findAccessibilityNodeInfosByText(String t) { List<AccessibilityNodeInfo> l = new ArrayList<>(); walk(this, l, t); return l; }
    static void walk(AccessibilityNodeInfo n, List<AccessibilityNodeInfo> l, String t) {
        if ((n.text != null && n.text.toString().contains(t)) || (n.desc != null && n.desc.toString().contains(t))) l.add(n);
        for (AccessibilityNodeInfo k : n.kids) walk(k, l, t);
    }
    public String toString() { return "Node[" + text + "|" + desc + "|" + bounds + "]"; }
}
