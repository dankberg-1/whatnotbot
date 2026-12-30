import com.whatnotbot.giveaway.*;
import java.util.*;
import kotlin.jvm.functions.Function1;

/** Simulated hours where Whatnot can drop an entry while the stream is left (-Dlapse), hosts can end
    a giveaway early (-Dearly), and the badge draws a moment after the stream loads. Counts rolls
    really attended (present AND entered) against what the bot's report claims. */
public class Sim58 {
    static final long T0=1_000_000L, ROLL=300_000L; static long now;
    static class H{String n;long a,b,post,roll=-1,last=-1;int id=0;}
    static long unseen,samples,skipped; static long real,claim,lost,entries,moves,logsLost,early,ghost; static boolean dump=Boolean.getBoolean("dump");
    static int cnt(H h){return (int)Math.min(250,(now-h.post)/1000);}
    public static void main(String[] a)throws Exception{ int s0=Integer.parseInt(a[0]),s1=Integer.parseInt(a[1]); for(String kv:System.getProperty("knobs","").split(",")){if(kv.isEmpty())continue;String[] q=kv.split("=");java.lang.reflect.Field f=Rotation.class.getDeclaredField(q[0]);f.setAccessible(true);double v=Double.parseDouble(q[1]);Class<?> t=f.getType();if(t==long.class)f.setLong(null,(long)v);else if(t==int.class)f.setInt(null,(int)v);else f.setDouble(null,v);}
        for(int s=s0;s<=s1;s++)run(s,60); double r=s1-s0+1;
        System.out.printf("really attended %.1f | bot claims %.1f | there but NOT entered %.1f | stream changes %.0f | lost-entry logs %.1f ended-early logs %.1f | streams not in a roll went unlooked at %.0fs on average | left a stream with a giveaway up, not entered %.1f%n",real/r,claim/r,ghost/r,moves/r,logsLost/r,early/r,unseen/1000.0/samples,skipped/r); }
    static void run(int seed,int min)throws Exception{
        StreamStats.INSTANCE.resetMemory();HostBook.INSTANCE.resetMemory(); Random w=new Random(seed),r=new Random(seed*31L+7);
        double lapse=Double.parseDouble(System.getProperty("lapse","0.3")),earlyP=Double.parseDouble(System.getProperty("early","0.03"));
        int N=Integer.getInteger("streams",10);
        // Scroll cost: finding a host in the Followed Hosts list means swiping to its (random) depth.
        // perHost = ms added per host of depth. 325 = old scroll (calibrated so N=20 ~= 5.8s avg load,
        // matching the real log); ~160 = app-67 scroll (bigger swipe + shorter settle, ~half the cost).
        double perHost=Double.parseDouble(System.getProperty("perHost","325"));
        long[][] hb=Integer.getInteger("fast",0)==1?new long[][]{{1000,8000},{2000,10000},{3000,12000},{1000,6000},{2000,9000},{1000,10000},{5000,15000},{2000,8000}}
            :new long[][]{{5000,14000},{60000,300000},{10000,40000},{1000,60000},{8000,20000},{60000,300000},{5000,20000},{30000,90000}};
        List<H> hs=new ArrayList<>();List<Streams.Entry> es=new ArrayList<>();
        for(int i=0;i<N;i++){H h=new H();h.n="hostname"+i;h.a=hb[i%8][0];h.b=hb[i%8][1];h.post=T0-w.nextInt(280_000);hs.add(h);es.add(new Streams.Entry("https://www.whatnot.com/user/"+h.n,false,h.n));}
        H[] on={null};long[] at={0},draw={0};boolean[] pend={false};Set<String> in=new HashSet<>();
        RotationEnv env=new RotationEnv(){public boolean busy(){return false;}public void closeEndedPopup(){}public void dumpScreen(String x){}
            public void log(String m){if(dump)System.out.printf("%d:%02d %s%n",(now-T0)/60000,(now-T0)/1000%60,m);if(m.contains("entry was lost"))logsLost++;if(m.contains("ended early"))early++;}
            public boolean openLink(String l){moves++;if(on[0]!=null&&now>=draw[0]&&on[0].roll>0&&!in.contains(on[0].n+"#"+on[0].id)&&on[0].post<now-1200&&on[0].roll-now>4000){skipped++;if(dump)System.out.println("   ^^^ SKIPPED a giveaway up on "+on[0].n+", there "+(now-at[0])/1000.0+"s, badge drawn "+(now-draw[0])/1000.0+"s ago, up "+(now-on[0].post)/1000+"s");}if(on[0]!=null&&r.nextDouble()<lapse)in.remove(on[0].n+"#"+on[0].id);on[0]=hs.get(Integer.parseInt(l.substring(l.indexOf("hostname")+8)));int depth=r.nextInt(Math.max(1,N));at[0]=now+2200+r.nextInt(1500)+(long)(depth*perHost);draw[0]=at[0]+300+r.nextInt(1300);return true;}
            public boolean openLiveShow(int x){return false;}public void pressBack(){}public void rememberSeller(String x,String y){}public void startEntry(){pend[0]=true;}};
        Rotation rot=new Rotation(env);rot.setExactNames(true);rot.setMode(Rotation.Mode.valueOf(System.getProperty("mode","ORIGINAL")));now=T0;rot.start(es,(Function1<String,String>)(l->l.substring(l.lastIndexOf('/')+1)));
        java.lang.reflect.Method f=null;try{f=Rotation.class.getMethod("wantsFastTicks",long.class);}catch(NoSuchMethodException e){}
        long next=T0,end=T0+min*60000L,freeze=0;long done=0;
        for(now=T0;now<end;now+=50){
            for(H h:hs){if(h.roll>0&&now>=h.roll){boolean p=on[0]==h&&now>=at[0];String k=h.n+"#"+h.id;if(p){if(in.contains(k))real++;else ghost++;}h.last=h.roll;h.roll=-1;h.post=now+h.a+(long)(w.nextDouble()*(h.b-h.a));}
                if(h.roll<0&&now>=h.post){h.id++;h.roll=h.post+(w.nextDouble()<earlyP?60_000+w.nextInt(200_000):ROLL);}}
            H c=on[0];
            if(pend[0]&&done==0)done=now+(1400+r.nextInt(1300));
            if(done>0){if(now<done)continue;done=0;pend[0]=false;boolean up=c!=null&&c.roll>0;String k=c==null?"":c.n+"#"+c.id;boolean was=in.contains(k);if(up)in.add(k);
                rot.entryFinished(new EntryResult(up,up?(was?CardState.SPENT:CardState.LIVE):CardState.UNKNOWN,!up,false,false,false,false,up?"GIVEAWAY #"+c.id:null,now),now);next=now;}
            if(now<next)continue;
            boolean l=c!=null&&now>=at[0],b=l&&now>=draw[0]&&c.roll>0;
            rot.tick(new Screen(){public BadgeReading badge(){return b?new BadgeReading(true,cnt(c)):new BadgeReading(false,null);}public Boolean badgeSaysIn(){return null;}public boolean chatBox(){return l;}public boolean ended(){return false;}
                public String header(){return l?c.n+" | 5.0":null;}public boolean infoPage(){return false;}public ProfileView profile(){return null;}public boolean showsName(String n){return false;}public String strayGiveawayLabels(){return null;}
                public List<String> winnerTexts(){return l&&c.last>0&&now-c.last<6000?List.of("Giveaway Winner"):List.of();}},now);
            if(now-T0>300000)for(Rotation.Slot sl:rot.getSlots()){if(sl.getEntered())continue;samples++;unseen+=now-Math.max(T0,sl.getLastObservedAt());} boolean fast=f!=null?(Boolean)f.invoke(rot,now):rot.getNavigatingTo()!=null; next=now+(fast?350:1000);
        }
        java.util.regex.Matcher m=java.util.regex.Pattern.compile("olls attended (\\d+)").matcher(String.valueOf(rot.getStats().report()));if(m.find())claim+=Long.parseLong(m.group(1));
    }
}
