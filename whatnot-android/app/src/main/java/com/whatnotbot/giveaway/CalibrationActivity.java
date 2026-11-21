package com.whatnotbot.giveaway;

import android.content.Context;
import kotlin.Metadata;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Point;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import com.whatnotbot.giveaway.Calibration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

public final class CalibrationActivity extends AppCompatActivity {
    private static final String WHATNOT_PACKAGE = "com.whatnot.whatnot";
    private Button btnOpenWhatnot;
    private Button btnReset;
    private Button btnStart;
    private final Function0<Unit> calibrationListener = new Function0<Unit>() { // from class: com.whatnotbot.giveaway.CalibrationActivity$calibrationListener$1
        @Override // kotlin.jvm.functions.Function0
        public /* bridge */ /* synthetic */ Unit invoke() {
            invoke2();
            return Unit.INSTANCE;
        }

        /* renamed from: invoke, reason: avoid collision after fix types in other method */
        public final void invoke2() {
            CalibrationActivity.this.render();
        }
    };
    private TextView instructions;
    private TextView targetDismiss;
    private TextView targetEnter;
    private TextView targetOpen;

    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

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
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calibration);
        setTitle(getString(R.string.calibrate_title));
        ActionBar supportActionBar = getSupportActionBar();
        if (supportActionBar != null) {
            supportActionBar.setDisplayHomeAsUpEnabled(true);
        }
        Calibration.INSTANCE.init(this);
        View findViewById = findViewById(R.id.calibrationInstructions);
        Intrinsics.checkNotNullExpressionValue(findViewById, "findViewById(...)");
        this.instructions = (TextView) findViewById;
        View findViewById2 = findViewById(R.id.targetOpen);
        Intrinsics.checkNotNullExpressionValue(findViewById2, "findViewById(...)");
        this.targetOpen = (TextView) findViewById2;
        View findViewById3 = findViewById(R.id.targetEnter);
        Intrinsics.checkNotNullExpressionValue(findViewById3, "findViewById(...)");
        this.targetEnter = (TextView) findViewById3;
        View findViewById4 = findViewById(R.id.targetDismiss);
        Intrinsics.checkNotNullExpressionValue(findViewById4, "findViewById(...)");
        this.targetDismiss = (TextView) findViewById4;
        View findViewById5 = findViewById(R.id.btnStartCalibration);
        Intrinsics.checkNotNullExpressionValue(findViewById5, "findViewById(...)");
        this.btnStart = (Button) findViewById5;
        View findViewById6 = findViewById(R.id.btnOpenWhatnot);
        Intrinsics.checkNotNullExpressionValue(findViewById6, "findViewById(...)");
        this.btnOpenWhatnot = (Button) findViewById6;
        View findViewById7 = findViewById(R.id.btnResetCalibration);
        Intrinsics.checkNotNullExpressionValue(findViewById7, "findViewById(...)");
        this.btnReset = (Button) findViewById7;
        Button button = this.btnStart;
        Button button2 = null;
        if (button == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnStart");
            button = null;
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.whatnotbot.giveaway.CalibrationActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CalibrationActivity.onCreate$lambda$0(CalibrationActivity.this, view);
            }
        });
        Button button3 = this.btnOpenWhatnot;
        if (button3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnOpenWhatnot");
            button3 = null;
        }
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.whatnotbot.giveaway.CalibrationActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CalibrationActivity.onCreate$lambda$1(CalibrationActivity.this, view);
            }
        });
        Button button4 = this.btnReset;
        if (button4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnReset");
        } else {
            button2 = button4;
        }
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.whatnotbot.giveaway.CalibrationActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CalibrationActivity.onCreate$lambda$2(CalibrationActivity.this, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$0(CalibrationActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.toggleCapture();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$1(CalibrationActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.openWhatnot();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$2(CalibrationActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Calibration.INSTANCE.reset();
        Toast.makeText(this$0, R.string.calibrate_reset_done, 0).show();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        Calibration.INSTANCE.addListener(this.calibrationListener);
        render();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        Calibration.INSTANCE.removeListener(this.calibrationListener);
        super.onStop();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        if (isFinishing() && Calibration.INSTANCE.getCapturing()) {
            Calibration.INSTANCE.cancel();
        }
        super.onDestroy();
    }

    @Override // androidx.appcompat.app.AppCompatActivity
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private final void toggleCapture() {
        if (Calibration.INSTANCE.getCapturing()) {
            Calibration.INSTANCE.cancel();
        } else {
            if (GiveawayAccessibilityService.INSTANCE.getInstance() == null) {
                Toast.makeText(this, R.string.calibrate_needs_service, 1).show();
                return;
            }
            Calibration.INSTANCE.begin();
            BotLog.append$default(BotLog.INSTANCE, this, "Calibration started, waiting for taps in Whatnot", null, 4, null);
            openWhatnot();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void render() {
        String string;
        boolean capturing = Calibration.INSTANCE.getCapturing();
        Calibration.Target next = Calibration.INSTANCE.getNextTarget();
        TextView textView = this.instructions;
        TextView textView2 = null;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("instructions");
            textView = null;
        }
        if (!capturing || next == null) {
            string = Calibration.INSTANCE.isCalibrated() ? getString(R.string.calibrate_complete) : getString(R.string.calibrate_intro);
        } else {
            string = getString(R.string.calibrate_now_tap, new Object[]{getString(promptFor(next))});
        }
        textView.setText(string);
        Button button = this.btnStart;
        if (button == null) {
            Intrinsics.throwUninitializedPropertyAccessException("btnStart");
            button = null;
        }
        button.setText(capturing ? R.string.calibrate_cancel : R.string.calibrate_start);
        TextView textView3 = this.targetOpen;
        if (textView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("targetOpen");
            textView3 = null;
        }
        renderTarget(textView3, Calibration.Target.OPEN);
        TextView textView4 = this.targetEnter;
        if (textView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("targetEnter");
            textView4 = null;
        }
        renderTarget(textView4, Calibration.Target.ENTER);
        TextView textView5 = this.targetDismiss;
        if (textView5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("targetDismiss");
        } else {
            textView2 = textView5;
        }
        renderTarget(textView2, Calibration.Target.DISMISS);
    }

    private final void renderTarget(TextView view, Calibration.Target target) {
        Point point = Calibration.INSTANCE.point(target);
        String source = getString(Calibration.INSTANCE.isCaptured(target) ? R.string.calibrate_source_measured : R.string.calibrate_source_default);
        Intrinsics.checkNotNullExpressionValue(source, "getString(...)");
        view.setText(getString(R.string.calibrate_target_line, new Object[]{getString(promptFor(target)), Integer.valueOf(point.x), Integer.valueOf(point.y), source}));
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

    private final void openWhatnot() {
        Intent intent = whatnotLaunchIntent();
        if (intent == null) {
            BotLog.append$default(BotLog.INSTANCE, this, "Could not resolve a launch intent for Whatnot", null, 4, null);
            Toast.makeText(this, R.string.calibrate_open_manually, 1).show();
        } else {
            intent.addFlags(268435456);
            startActivity(intent);
        }
    }

    private final Intent whatnotLaunchIntent() {
        Object element$iv;
        Intent it = getPackageManager().getLaunchIntentForPackage(WHATNOT_PACKAGE);
        if (it != null) {
            return it;
        }
        Intent launcher = new Intent("android.intent.action.MAIN").addCategory("android.intent.category.LAUNCHER");
        Intrinsics.checkNotNullExpressionValue(launcher, "addCategory(...)");
        Iterable queryIntentActivities = getPackageManager().queryIntentActivities(launcher, 0);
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
                boolean z = true;
                if (!StringsKt.contains((CharSequence) it3, (CharSequence) "whatnot", true) || Intrinsics.areEqual(it3, getPackageName())) {
                    z = false;
                }
                if (z) {
                    break;
                }
            } else {
                element$iv = null;
                break;
            }
        }
        String found = (String) element$iv;
        if (found == null) {
            return null;
        }
        BotLog.append$default(BotLog.INSTANCE, this, "Found Whatnot under package '" + found + "'", null, 4, null);
        return getPackageManager().getLaunchIntentForPackage(found);
    }
}
