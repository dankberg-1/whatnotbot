package com.whatnotbot.giveaway;

import android.os.Build.VERSION;
import android.provider.MediaStore.Downloads;
import kotlin.Metadata;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.format.DateFormat;
import android.util.Log;
import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.io.ByteStreamsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;

public final class BotLog {
    private static final String FILE_NAME = "giveaway-bot-log.txt";
    private static final int KEEP_BYTES = 262144;
    private static final long MAX_BYTES = 524288;
    private static final String TAG = "GiveawayBot";
    private static final int TAIL_BYTES = 49152;
    public static final BotLog INSTANCE = new BotLog();
    private static final Regex STREAM_PREFIX = new Regex("^(?:(\\w+) )?[Ss]tream \\d+ \\(([^)]+)\\): (.*)$", RegexOption.DOT_MATCHES_ALL);
    private static final Regex STREAM_MENTION = new Regex("[Ss]tream \\d+ \\([^)]*\\)");
    private static final Regex TAP_DETAIL = new Regex(" via ACTION_CLICK on (?:badge|button)(?: Rect\\([^)]*\\))?");

    public enum Kind {
        USER,
        SYSTEM,
        MOVE,
        CHECK,
        POST,
        ENTRY,
        ROLL,
        PLAN,
        ENDED,
        ERROR,
        INFO;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<Kind> getEntries() {
            return $ENTRIES;
        }
    }

    private BotLog() {
    }

    public final File file(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        File it = context.getExternalFilesDir(null);
        if (it != null) {
            return new File(it, FILE_NAME);
        }
        return null;
    }

    public static /* synthetic */ void append$default(BotLog botLog, Context context, String str, Kind kind, int i, Object obj) {
        if ((i & 4) != 0) {
            kind = null;
        }
        botLog.append(context, str, kind);
    }

    /* JADX WARN: Code restructure failed: missing block: B:15:0x0050, code lost:
    
        if ((r8.length() > 0) != false) goto L21;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public final void append(Context var1, String var2, BotLog.Kind var3) {
       Object var8;
       MatchResult var9;
       String var22;
       label61: {
          Intrinsics.checkNotNullParameter(var1, "context");
          Intrinsics.checkNotNullParameter(var2, "message");
          Log.d("GiveawayBot", var2);
          Regex var5 = STREAM_PREFIX;
          CharSequence var6 = var2;
          var8 = null;
          var9 = var5.find(var6, 0);
          if (var9 != null) {
             List var17 = var9.getGroupValues();
             if (var17 != null) {
                var22 = (String)var17.get(2);
                break label61;
             }
          }

          var22 = null;
       }

       String var7;
       label56: {
          if (var9 != null) {
             List var18 = var9.getGroupValues();
             if (var18 != null) {
                var7 = (String)var18.get(1);
                if (var7 != null) {
                   boolean var4;
                   if (var7.length() > 0) {
                      var4 = true;
                   } else {
                      var4 = false;
                   }

                   if (var4) {
                      break label56;
                   }
                }
             }
          }

          var7 = null;
       }

       String var19 = (String)var8;
       if (var9 != null) {
          List var10 = var9.getGroupValues();
          var19 = (String)var8;
          if (var10 != null) {
             var19 = (String)var10.get(3);
          }
       }

       if (var9 != null) {
          if (var7 != null) {
             var2 = var7 + ": " + var19;
          } else {
             Intrinsics.checkNotNull(var19);
             boolean var16;
             if (var19.length() > 0) {
                var16 = true;
             } else {
                var16 = false;
             }

             if (var16) {
                var2 = String.valueOf(var19.charAt(0));
                Intrinsics.checkNotNull(var2, "null cannot be cast to non-null type java.lang.String");
                var2 = var2.toUpperCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(var2, "toUpperCase(...)");
                var19 = var19.substring(1);
                Intrinsics.checkNotNullExpressionValue(var19, "substring(...)");
                var2 = var2 + var19;
             } else {
                var2 = var19;
             }
          }
       }

       var19 = TAP_DETAIL.replace(var2, "");
       BotLog.Kind var13;
       if (var3 == null) {
          var13 = this.classify(var19);
       } else {
          var13 = var3;
       }

       StringBuilder var15 = new StringBuilder();
       var15.append(INSTANCE.clock(var1));
       var15.append(" [").append(var13.name()).append("]");
       var15.append(StringsKt.repeat(" ", Math.max(1, 8 - var13.name().length())));
       if (var22 != null) {
          var15.append(var22).append(" · ");
       }

       var15.append(var19);
       var2 = var15.toString();
       Intrinsics.checkNotNullExpressionValue(var2, "toString(...)");
       this.write(var1, var2);
    }

    public final void session(Context context, String title) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(title, "title");
        String day = new SimpleDateFormat("EEE d MMM yyyy", Locale.getDefault()).format(new Date());
        write(context, "");
        write(context, "===== " + day + " · " + title + " =====");
    }

    private final String clock(Context context) {
        String pattern = DateFormat.is24HourFormat(context) ? "HH:mm:ss" : "h:mm:ss a";
        String format = new SimpleDateFormat(pattern, Locale.getDefault()).format(new Date());
        Intrinsics.checkNotNullExpressionValue(format, "format(...)");
        return format;
    }

    private final void write(Context context, String line) {
        try {
            File file = file(context);
            if (file == null) {
                return;
            }
            if (file.length() > MAX_BYTES) {
                String text = FilesKt.readText(file, kotlin.text.Charsets.UTF_8);
                int cut = text.length() - 262144;
                int it = StringsKt.indexOf((CharSequence) text, '\n', cut, false);
                String substring = text.substring(it < 0 ? cut : it + 1);
                Intrinsics.checkNotNullExpressionValue(substring, "substring(...)");
                FilesKt.writeText(file, substring, kotlin.text.Charsets.UTF_8);
            }
            FilesKt.appendText(file, line + "\n", kotlin.text.Charsets.UTF_8);
        } catch (Exception e) {
            Log.w(TAG, "Could not write log file: " + e.getMessage());
        }
    }

    public final Kind classify(String text) {
        Intrinsics.checkNotNullParameter(text, "text");
        String replace = STREAM_MENTION.replace(text, "stream");
        Locale US = Locale.US;
        Intrinsics.checkNotNullExpressionValue(US, "US");
        String t = replace.toLowerCase(US);
        Intrinsics.checkNotNullExpressionValue(t, "toLowerCase(...)");
        return (StringsKt.startsWith(t, "--- node dump", false) || StringsKt.startsWith(t, "run report", false)) ? Kind.INFO : (StringsKt.startsWith(t, "you ", false) || StringsKt.startsWith(t, "paused by you", false) || StringsKt.startsWith(t, "resumed by you", false) || classify$has(t, "stream list changed", "by you", "by hand", "whatnot left", "whatnot is back")) ? Kind.USER : classify$has(t, "failed", "could not", "couldn't", "error", "did not load", "not loaded", "exception", "stuck") ? Kind.ERROR : classify$has(t, "show has ended", "show ended", "all shows ended", "not live right now") ? Kind.ENDED : classify$has(t, "service connected", "service disconnected", "started rotating", "resumed rotating", "stopped scanning", "started scanning", "calibrat") ? Kind.SYSTEM : classify$has(t, "card now says") ? Kind.POST : classify$has(t, "card", "tapped", "sequence", "badge seen", "badge before", "badge when", "entry confirmed", "giveaway entered") ? Kind.ENTRY : classify$has(t, "going to stream", "on stream", "loaded in", "opening", "pop-up", "leaving for", "already on stream", "going back to") ? Kind.MOVE : classify$has(t, "waiting to see", "waiting here for", "staying for", "roll timed", "every stream checked", "has no timer") ? Kind.PLAN : classify$has(t, "new giveaway", "giveaway up", "reposted", "a new giveaway since") ? Kind.POST : classify$has(t, "roll", "winner", "covered", "badge gone", "badge back", "badge still gone", "no badge") ? Kind.ROLL : classify$has(t, "card", "tapped", "enter", "already in", "sequence", "badge seen", "badge before", "badge when") ? Kind.ENTRY : classify$has(t, "checking", "checked", "nothing up", "no giveaway") ? Kind.CHECK : classify$has(t, "staying", "waiting", "watching", "leaving") ? Kind.PLAN : Kind.INFO;
    }

    private static final boolean classify$has(String t, String... words) {
        for (String str : words) {
            if (StringsKt.contains((CharSequence) t, (CharSequence) str, false)) {
                return true;
            }
        }
        return false;
    }

    public final String tail(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        try {
            File file = file(context);
            if (file != null && file.exists()) {
                String text = FilesKt.readText(file, kotlin.text.Charsets.UTF_8);
                return text.length() <= TAIL_BYTES ? text : StringsKt.substringAfter(StringsKt.takeLast(text, TAIL_BYTES), '\n', StringsKt.takeLast(text, TAIL_BYTES));
            }
            return "";
        } catch (Exception e) {
            Log.w(TAG, "Could not read log file: " + e.getMessage());
            return "";
        }
    }

    public final String saveToDownloads(Context context) {
        OutputStream openOutputStream;
        Intrinsics.checkNotNullParameter(context, "context");
        File source = file(context);
        if (source == null || !source.exists() || source.length() == 0 || Build.VERSION.SDK_INT < 29) {
            return null;
        }
        String stamp = new SimpleDateFormat("yyyy-MM-dd-HHmm", Locale.US).format(new Date());
        String name = "giveaway-bot-log-" + stamp + ".txt";
        try {
            ContentValues $this$saveToDownloads_u24lambda_u245 = new ContentValues();
            $this$saveToDownloads_u24lambda_u245.put("_display_name", name);
            $this$saveToDownloads_u24lambda_u245.put("mime_type", "text/plain");
            $this$saveToDownloads_u24lambda_u245.put("relative_path", Environment.DIRECTORY_DOWNLOADS);
            ContentResolver resolver = context.getContentResolver();
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, $this$saveToDownloads_u24lambda_u245);
            if (uri == null || (openOutputStream = resolver.openOutputStream(uri)) == null) {
                return null;
            }
            try (OutputStream out = openOutputStream; FileInputStream in = new FileInputStream(source)) {
                String heading = "Giveaway bot log, saved " + new SimpleDateFormat("EEE d MMM yyyy, HH:mm", Locale.getDefault()).format(new Date()) + "\nLabels: USER you · SYSTEM the bot · MOVE switching streams · CHECK looking for a giveaway · POST giveaway seen · ENTRY entering · ROLL rolls · PLAN decisions · ENDED show over · ERROR problems\n";
                out.write(heading.getBytes(Charsets.UTF_8));
                ByteStreamsKt.copyTo(in, out, 8192);
                return name;
            }
        } catch (Exception e) {
            Log.w(TAG, "Could not save log to Downloads: " + e.getMessage());
            return null;
        }
    }

    public final String saveTextToDownloads(Context context, String prefix, String text) {
        OutputStream openOutputStream;
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(prefix, "prefix");
        Intrinsics.checkNotNullParameter(text, "text");
        if (Build.VERSION.SDK_INT < 29) {
            return null;
        }
        String name = prefix + "-" + new SimpleDateFormat("yyyy-MM-dd-HHmm", Locale.US).format(new Date()) + ".txt";
        try {
            ContentValues values = new ContentValues();
            values.put("_display_name", name);
            values.put("mime_type", "text/plain");
            values.put("relative_path", Environment.DIRECTORY_DOWNLOADS);
            ContentResolver resolver = context.getContentResolver();
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null || (openOutputStream = resolver.openOutputStream(uri)) == null) {
                return null;
            }
            try (OutputStream it = openOutputStream) {
                it.write(text.getBytes(Charsets.UTF_8));
                return name;
            }
        } catch (Exception e) {
            Log.w(TAG, "Could not save " + prefix + " to Downloads: " + e.getMessage());
            return null;
        }
    }

    public final void clear(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        try {
            File file = file(context);
            if (file != null) {
                file.delete();
            }
        } catch (Exception e) {
            Log.w(TAG, "Could not clear log file: " + e.getMessage());
        }
    }
}
