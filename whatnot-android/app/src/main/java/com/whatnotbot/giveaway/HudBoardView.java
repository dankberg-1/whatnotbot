package com.whatnotbot.giveaway;

import android.graphics.Paint.Align;
import android.graphics.Paint.Style;
import android.text.TextUtils.TruncateAt;
import android.view.View.MeasureSpec;
import kotlin.Metadata;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import com.whatnotbot.giveaway.BotState;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

public final class HudBoardView extends View {

    @Deprecated
    public static final float ACTION_LEAST = 0.65f;

    @Deprecated
    public static final int BEFORE_WINDOW_ALPHA = 60;
    private static final Companion Companion = new Companion(null);
    private static final List<Pair<BotState.Tone, String>> KEY = CollectionsKt.listOf(new Pair[]{TuplesKt.to(BotState.Tone.GOOD, "exact time"), TuplesKt.to(BotState.Tone.WARN, "time range"), TuplesKt.to(BotState.Tone.ALERT, "rolling"), TuplesKt.to(BotState.Tone.ACTIVE, "bot working")});

    @Deprecated
    public static final float LINE_LEAST = 0.75f;

    @Deprecated
    public static final String QUIET = "#6F7890";

    @Deprecated
    public static final float ROW_LEAST = 0.85f;

    @Deprecated
    public static final String TAG_ON_FILL = "#0C1120";
    private final float actionBarGap;
    private final float actionBarH;
    private final TextPaint actionClockPaint;
    private final float actionLine;
    private final TextPaint actionPaint;
    private final float actionSize;
    private final RectF bar;
    private final float baseNameW;
    private final float baseWidth;
    private final Paint bg;
    private BotState.HudBoard board;
    private final Paint border;
    private final RectF box;
    private float boxWidth;
    private final float clockW;
    private boolean compact;
    private final float detailLine;
    private final Paint fill;
    private final float gap;
    private final float keyDot;
    private final float keyLine;
    private final TextPaint keyPaint;
    private final float keySize;
    private final TextPaint linePaint;
    private final float lineSize;
    private final Paint lit;
    private final TextPaint nameBoldPaint;
    private final TextPaint namePaint;
    private final float nameSize;
    private float nameW;
    private final float nextLine;
    private final Paint outline;
    private final float padH;
    private final float padV;
    private final float radius;
    private final float rowBarH;
    private final TextPaint rowClockPaint;
    private final float rowGap;
    private final float rowH;
    private final float tagH;
    private final TextPaint tagPaint;
    private final float tagSize;
    private final float tagW;
    private final Paint track;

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
                iArr[BotState.Tone.NEXT.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                iArr[BotState.Tone.INFO.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                iArr[BotState.Tone.GOOD.ordinal()] = 5;
            } catch (NoSuchFieldError e5) {
            }
            try {
                iArr[BotState.Tone.WARN.ordinal()] = 6;
            } catch (NoSuchFieldError e6) {
            }
            try {
                iArr[BotState.Tone.MUTED.ordinal()] = 7;
            } catch (NoSuchFieldError e7) {
            }
            try {
                iArr[BotState.Tone.PLAIN.ordinal()] = 8;
            } catch (NoSuchFieldError e8) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    /* JADX WARN: Multi-variable type inference failed */
    public HudBoardView(Context context) {
        this(context, null, 2, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public /* synthetic */ HudBoardView(Context context, AttributeSet attributeSet, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i & 2) != 0 ? null : attributeSet);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public HudBoardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        Intrinsics.checkNotNullParameter(context, "context");
        this.baseWidth = dp(300.0f);
        this.boxWidth = this.baseWidth;
        this.padH = dp(10.0f);
        this.padV = dp(8.0f);
        this.actionLine = dp(21.0f);
        this.detailLine = dp(16.0f);
        this.actionBarGap = dp(4.0f);
        this.actionBarH = dp(4.0f);
        this.nextLine = dp(19.0f);
        this.rowGap = dp(5.0f);
        this.rowH = dp(17.0f);
        this.rowBarH = dp(8.0f);
        this.baseNameW = dp(88.0f);
        this.nameW = this.baseNameW;
        this.tagW = dp(60.0f);
        this.tagH = dp(14.0f);
        this.gap = dp(6.0f);
        this.radius = dp(10.0f);
        this.keyLine = dp(18.0f);
        this.keyDot = dp(7.0f);
        Paint $this$bg_u24lambda_u240 = new Paint(1);
        $this$bg_u24lambda_u240.setColor(Color.parseColor("#F20C1120"));
        this.bg = $this$bg_u24lambda_u240;
        Paint $this$border_u24lambda_u241 = new Paint(1);
        $this$border_u24lambda_u241.setStyle(Paint.Style.STROKE);
        $this$border_u24lambda_u241.setStrokeWidth(dp(1.0f));
        $this$border_u24lambda_u241.setColor(Color.parseColor("#2A3348"));
        this.border = $this$border_u24lambda_u241;
        Paint $this$track_u24lambda_u242 = new Paint(1);
        $this$track_u24lambda_u242.setColor(Color.parseColor("#1A2236"));
        this.track = $this$track_u24lambda_u242;
        Paint $this$lit_u24lambda_u243 = new Paint(1);
        $this$lit_u24lambda_u243.setColor(Color.parseColor("#22304D"));
        this.lit = $this$lit_u24lambda_u243;
        this.fill = new Paint(1);
        Paint $this$outline_u24lambda_u244 = new Paint(1);
        $this$outline_u24lambda_u244.setStyle(Paint.Style.STROKE);
        $this$outline_u24lambda_u244.setStrokeWidth(dp(1.5f));
        this.outline = $this$outline_u24lambda_u244;
        this.actionSize = sp(16.0f);
        TextPaint $this$actionPaint_u24lambda_u245 = new TextPaint(1);
        $this$actionPaint_u24lambda_u245.setTypeface(Typeface.create("sans-serif-condensed", 1));
        $this$actionPaint_u24lambda_u245.setLetterSpacing(0.02f);
        this.actionPaint = $this$actionPaint_u24lambda_u245;
        TextPaint $this$actionClockPaint_u24lambda_u246 = new TextPaint(1);
        $this$actionClockPaint_u24lambda_u246.setTypeface(Typeface.create(Typeface.MONOSPACE, 1));
        $this$actionClockPaint_u24lambda_u246.setTextSize(sp(15.0f));
        $this$actionClockPaint_u24lambda_u246.setTextAlign(Paint.Align.RIGHT);
        this.actionClockPaint = $this$actionClockPaint_u24lambda_u246;
        this.lineSize = sp(12.0f);
        TextPaint $this$linePaint_u24lambda_u247 = new TextPaint(1);
        $this$linePaint_u24lambda_u247.setTypeface(Typeface.create("sans-serif-condensed", 0));
        this.linePaint = $this$linePaint_u24lambda_u247;
        this.nameSize = sp(12.5f);
        TextPaint $this$namePaint_u24lambda_u248 = new TextPaint(1);
        $this$namePaint_u24lambda_u248.setTypeface(Typeface.create("sans-serif-condensed", 0));
        this.namePaint = $this$namePaint_u24lambda_u248;
        TextPaint $this$nameBoldPaint_u24lambda_u249 = new TextPaint(1);
        $this$nameBoldPaint_u24lambda_u249.setTypeface(Typeface.create("sans-serif-condensed", 1));
        this.nameBoldPaint = $this$nameBoldPaint_u24lambda_u249;
        this.tagSize = sp(10.0f);
        TextPaint $this$tagPaint_u24lambda_u2410 = new TextPaint(1);
        $this$tagPaint_u24lambda_u2410.setTypeface(Typeface.create("sans-serif-condensed", 1));
        $this$tagPaint_u24lambda_u2410.setTextAlign(Paint.Align.CENTER);
        $this$tagPaint_u24lambda_u2410.setLetterSpacing(0.04f);
        this.tagPaint = $this$tagPaint_u24lambda_u2410;
        TextPaint $this$rowClockPaint_u24lambda_u2411 = new TextPaint(1);
        $this$rowClockPaint_u24lambda_u2411.setTypeface(Typeface.MONOSPACE);
        $this$rowClockPaint_u24lambda_u2411.setTextSize(sp(11.0f));
        $this$rowClockPaint_u24lambda_u2411.setTextAlign(Paint.Align.RIGHT);
        this.rowClockPaint = $this$rowClockPaint_u24lambda_u2411;
        this.clockW = this.rowClockPaint.measureText("0:00–0:00") + dp(2.0f);
        this.keySize = sp(10.5f);
        TextPaint $this$keyPaint_u24lambda_u2412 = new TextPaint(1);
        $this$keyPaint_u24lambda_u2412.setTypeface(Typeface.create("sans-serif-condensed", 0));
        $this$keyPaint_u24lambda_u2412.setColor(Color.parseColor("#9AA3B5"));
        this.keyPaint = $this$keyPaint_u24lambda_u2412;
        this.box = new RectF();
        this.bar = new RectF();
    }

    private static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final List<Pair<BotState.Tone, String>> getKEY() {
            return HudBoardView.KEY;
        }
    }

    public final BotState.HudBoard getBoard() {
        return this.board;
    }

    public final void setBoard(BotState.HudBoard value) {
        List<BotState.HudBar> rows;
        List<BotState.HudBar> rows2;
        BotState.HudBoard hudBoard = this.board;
        Integer num = null;
        Integer valueOf = (hudBoard == null || (rows2 = hudBoard.getRows()) == null) ? null : Integer.valueOf(rows2.size());
        if (value != null && (rows = value.getRows()) != null) {
            num = Integer.valueOf(rows.size());
        }
        boolean resize = !Intrinsics.areEqual(valueOf, num);
        this.board = value;
        if (resize) {
            requestLayout();
        }
        invalidate();
    }

    public final boolean getCompact() {
        return this.compact;
    }

    public final void setCompact(boolean value) {
        if (this.compact == value) {
            return;
        }
        this.compact = value;
        requestLayout();
        invalidate();
    }

    private final int rowsShown() {
        BotState.HudBoard hudBoard;
        List<BotState.HudBar> rows;
        if (this.compact || (hudBoard = this.board) == null || (rows = hudBoard.getRows()) == null) {
            return 0;
        }
        return rows.size();
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        float f;
        int rows = rowsShown();
        float next = this.compact ? 0.0f : this.nextLine;
        if (View.MeasureSpec.getMode(widthMeasureSpec) == 1073741824) {
            f = View.MeasureSpec.getSize(widthMeasureSpec);
        } else {
            f = this.baseWidth;
        }
        this.boxWidth = f;
        this.nameW = this.baseNameW + (RangesKt.coerceAtLeast(this.boxWidth - this.baseWidth, 0.0f) * 0.6f);
        float key = rows > 0 ? this.keyLine : 0.0f;
        float height = (this.padV * 2) + this.actionLine + this.detailLine + this.actionBarGap + this.actionBarH + next + (rows * (this.rowGap + this.rowH)) + key;
        setMeasuredDimension((int) this.boxWidth, ((int) height) + 1);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        BotState.HudBoard shown = this.board;
        if (shown == null) {
            return;
        }
        float f = 2;
        float inset = this.border.getStrokeWidth() / f;
        this.box.set(inset, inset, getWidth() - inset, getHeight() - inset);
        canvas.drawRoundRect(this.box, this.radius, this.radius, this.bg);
        canvas.drawRoundRect(this.box, this.radius, this.radius, this.border);
        float left = this.padH;
        float right = getWidth() - this.padH;
        float y = this.padV;
        int tone = color(shown.getTone());
        this.actionPaint.setColor(tone);
        this.actionClockPaint.setColor(tone);
        float clockRoom = shown.getClock().length() == 0 ? 0.0f : this.actionClockPaint.measureText(shown.getClock()) + dp(6.0f);
        CharSequence action = fitted(shown.getAction(), this.actionPaint, this.actionSize, (right - left) - clockRoom, 0.65f);
        float baseline = (this.actionLine + y) - dp(5.0f);
        canvas.drawText(action, 0, action.length(), left, baseline, this.actionPaint);
        if (shown.getClock().length() > 0) {
            canvas.drawText(shown.getClock(), right, baseline, this.actionClockPaint);
        }
        float y2 = y + this.actionLine;
        this.linePaint.setColor(Color.parseColor("#D5DBE6"));
        CharSequence detail = fitted(shown.getDetail(), this.linePaint, this.lineSize, right - left, 0.75f);
        canvas.drawText(detail, 0, detail.length(), left, (y2 + this.detailLine) - dp(4.0f), this.linePaint);
        float y3 = y2 + this.detailLine + this.actionBarGap;
        this.bar.set(left, y3, right, this.actionBarH + y3);
        canvas.drawRoundRect(this.bar, this.actionBarH / f, this.actionBarH / f, this.track);
        Float fraction = shown.getFraction();
        if (fraction != null) {
            float fraction2 = fraction.floatValue();
            if (fraction2 > 0.0f) {
                this.fill.setColor(tone);
                this.bar.set(left, y3, left + ((right - left) * fraction2), this.actionBarH + y3);
                canvas.drawRoundRect(this.bar, this.actionBarH / f, this.actionBarH / f, this.fill);
            }
        }
        float y4 = y3 + this.actionBarH;
        if (this.compact) {
            return;
        }
        this.linePaint.setColor(color(shown.getNextTone()));
        CharSequence next = fitted(shown.getNext(), this.linePaint, this.lineSize, right - left, 0.75f);
        float left2 = left;
        float right2 = right;
        canvas.drawText(next, 0, next.length(), left, (y4 + this.nextLine) - dp(4.0f), this.linePaint);
        float y5 = y4 + this.nextLine;
        float y6 = y5;
        for (BotState.HudBar row : shown.getRows()) {
            float y7 = y6 + this.rowGap;
            float right3 = right2;
            drawRow(canvas, row, left2, right3, y7);
            y6 = this.rowH + y7;
            right2 = right3;
            left2 = left2;
        }
        float right4 = right2;
        float left3 = left2;
        if (!shown.getRows().isEmpty()) {
            drawKey(canvas, left3, right4, y6);
        }
    }

    private final void drawKey(Canvas canvas, float left, float right, float top) {
        this.keyPaint.setTextSize(this.keySize);
        float dotGap = dp(4.0f);
        Iterable $this$map$iv = KEY;
        Collection destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
        for (Object item$iv$iv : $this$map$iv) {
            Pair it = (Pair) item$iv$iv;
            destination$iv$iv.add(Float.valueOf(this.keyDot + dotGap + this.keyPaint.measureText((String) it.getSecond())));
        }
        List widths = (List) destination$iv$iv;
        float spare = RangesKt.coerceAtLeast((right - left) - CollectionsKt.sumOfFloat(widths), 0.0f) / (KEY.size() - 1);
        float mid = (top + this.keyLine) - this.keyDot;
        float x = left;
        Iterable $this$forEachIndexed$iv = KEY;
        int $i$f$forEachIndexed = 0;
        int i = 0;
        for (Iterator it2 = $this$forEachIndexed$iv.iterator(); it2.hasNext(); it2 = it2) {
            Object item$iv = it2.next();
            int index$iv = i + 1;
            if (i < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            Pair pair = (Pair) item$iv;
            BotState.Tone tone = (BotState.Tone) pair.component1();
            String words = (String) pair.component2();
            Iterable $this$forEachIndexed$iv2 = $this$forEachIndexed$iv;
            Paint paint = this.fill;
            int $i$f$forEachIndexed2 = $i$f$forEachIndexed;
            int $i$f$forEachIndexed3 = color(tone);
            paint.setColor($i$f$forEachIndexed3);
            float f = 2;
            canvas.drawCircle((this.keyDot / f) + x, mid, this.keyDot / f, this.fill);
            canvas.drawText(words, this.keyDot + x + dotGap, (this.keyPaint.getTextSize() / 3) + mid, this.keyPaint);
            x += ((Number) widths.get(i)).floatValue() + spare;
            i = index$iv;
            $this$forEachIndexed$iv = $this$forEachIndexed$iv2;
            $i$f$forEachIndexed = $i$f$forEachIndexed2;
        }
    }

    private final void drawRow(Canvas canvas, BotState.HudBar row, float left, float right, float top) {
        int parseColor;
        float f;
        float x;
        int tone;
        int i;
        float f2 = 2;
        float mid = top + (this.rowH / f2);
        int tone2 = color(row.getTone());
        boolean quiet = row.getTone() == BotState.Tone.MUTED;
        if (row.getHere()) {
            this.bar.set(left - dp(5.0f), top - dp(2.0f), dp(5.0f) + right, top + this.rowH + dp(2.0f));
            canvas.drawRoundRect(this.bar, dp(5.0f), dp(5.0f), this.lit);
        }
        TextPaint names = row.getBold() ? this.nameBoldPaint : this.namePaint;
        names.setTextSize(this.nameSize);
        if (!quiet) {
            parseColor = tone2;
        } else if (row.getBold()) {
            parseColor = Color.parseColor("#C9CFDB");
        } else {
            parseColor = Color.parseColor(QUIET);
        }
        names.setColor(parseColor);
        CharSequence name = TextUtils.ellipsize(row.getName(), names, this.nameW, TextUtils.TruncateAt.END);
        float f3 = 3;
        canvas.drawText(name, 0, name.length(), left, mid + (names.getTextSize() / f3), names);
        float x2 = left + this.nameW + this.gap;
        if (row.getTag().length() > 0) {
            this.bar.set(x2, mid - (this.tagH / f2), this.tagW + x2, mid + (this.tagH / f2));
            if (row.getSolid()) {
                this.fill.setColor(tone2);
                canvas.drawRoundRect(this.bar, this.tagH / f2, this.tagH / f2, this.fill);
                this.tagPaint.setColor(Color.parseColor(TAG_ON_FILL));
            } else if (!row.getWindow()) {
                canvas.drawRoundRect(this.bar, this.tagH / f2, this.tagH / f2, this.track);
                this.tagPaint.setColor(quiet ? Color.parseColor("#9AA3B5") : tone2);
            } else {
                this.outline.setColor(tone2);
                float half = this.outline.getStrokeWidth() / f2;
                this.bar.inset(half, half);
                canvas.drawRoundRect(this.bar, this.tagH / f2, this.tagH / f2, this.outline);
                this.tagPaint.setColor(tone2);
            }
            f = f2;
            CharSequence tag = fitted(row.getTag(), this.tagPaint, this.tagSize, this.tagW - dp(6.0f), 0.85f);
            tone = tone2;
            x = x2;
            canvas.drawText(tag, 0, tag.length(), x2 + (this.tagW / f), mid + (this.tagPaint.getTextSize() / f3), this.tagPaint);
        } else {
            f = f2;
            x = x2;
            tone = tone2;
        }
        float x3 = x + this.tagW + this.gap;
        String note = row.getNote();
        if (note != null) {
            TextPaint textPaint = this.linePaint;
            if (quiet) {
                i = Color.parseColor(row.getBold() ? "#C9CFDB" : QUIET);
            } else {
                i = tone;
            }
            textPaint.setColor(i);
            CharSequence words = fitted(note, this.linePaint, this.lineSize, right - x3, 0.85f);
            canvas.drawText(words, 0, words.length(), x3, mid + (this.linePaint.getTextSize() / f3), this.linePaint);
            return;
        }
        int tone3 = tone;
        float barEnd = (right - this.clockW) - this.gap;
        float half2 = this.rowBarH / f;
        this.bar.set(x3, mid - half2, barEnd, mid + half2);
        canvas.drawRoundRect(this.bar, half2, half2, this.track);
        if (row.getFraction() > 0.0f) {
            float end = x3 + ((barEnd - x3) * row.getFraction());
            if (row.getWindow()) {
                float opens = ((barEnd - x3) * RangesKt.coerceIn(row.getOpens(), 0.0f, row.getFraction())) + x3;
                this.fill.setColor(tone3);
                if (opens > x3) {
                    this.fill.setAlpha(60);
                    this.bar.set(x3, mid - half2, end, mid + half2);
                    canvas.drawRoundRect(this.bar, half2, half2, this.fill);
                }
                this.fill.setAlpha(255);
                this.bar.set(opens, mid - half2, end, mid + half2);
                canvas.drawRoundRect(this.bar, half2, half2, this.fill);
            } else {
                this.fill.setColor(tone3);
                this.bar.set(x3, mid - half2, end, mid + half2);
                canvas.drawRoundRect(this.bar, half2, half2, this.fill);
            }
        }
        this.rowClockPaint.setColor(tone3);
        canvas.drawText(row.getClock(), right, mid + (this.rowClockPaint.getTextSize() / f3), this.rowClockPaint);
    }

    private final CharSequence fitted(String text, TextPaint paint, float size, float width, float least) {
        paint.setTextSize(size);
        float smallest = size * least;
        while (paint.measureText(text) > width && paint.getTextSize() > smallest) {
            paint.setTextSize(Math.max(smallest, paint.getTextSize() - sp(0.5f)));
        }
        CharSequence ellipsize = TextUtils.ellipsize(text, paint, width, TextUtils.TruncateAt.END);
        Intrinsics.checkNotNullExpressionValue(ellipsize, "ellipsize(...)");
        return ellipsize;
    }

    private final int color(BotState.Tone tone) {
        String str;
        switch (WhenMappings.$EnumSwitchMapping$0[tone.ordinal()]) {
            case 1:
                str = "#FF6B6B";
                break;
            case 2:
            case 3:
                str = "#7DB4FF";
                break;
            case 4:
                str = "#C9CFDB";
                break;
            case 5:
                str = "#6FDC8C";
                break;
            case 6:
                str = "#FFB547";
                break;
            case 7:
                str = "#8A93A6";
                break;
            case 8:
                str = "#F2F4F8";
                break;
            default:
                throw new NoWhenBranchMatchedException();
        }
        return Color.parseColor(str);
    }

    private final float dp(float value) {
        return getResources().getDisplayMetrics().density * value;
    }

    private final float sp(float value) {
        return TypedValue.applyDimension(2, value, getResources().getDisplayMetrics());
    }
}
