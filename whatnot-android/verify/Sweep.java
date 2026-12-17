import com.whatnotbot.giveaway.*;
import java.util.*;
import java.lang.reflect.*;
import kotlin.jvm.functions.Function1;

/** Minimal world sim; applies -Dknobs=NAME=val,NAME=val and prints mean attended/hour. */
public class Sweep {
    static final long T0=1_000_000L, ROLL=300_000L; static long now;
    static class Host{String name;long gapMin,gapMax;boolean ended;long postAt=-1,rollAt=-1,lastRoll=-1,coverUntil=-1,offlineFrom=Long.MAX_VALUE,offlineTo=Long.MAX_VALUE;int id=0;boolean locked;Host(String n,long a,long b,boolean e){name=n;gapMin=a;gapMax=b;ended=e;}}
    static boolean offline(Host h){return now>=h.offlineFrom&&now<h.offlineTo;}

    static void applyKnobs(){
        String k=System.getProperty("knobs",""); if(k.isEmpty())return;
        Object C=Rotation.INSTANCE;
        for(String pair:k.split(",")){ if(pair.isEmpty())continue; String name=pair.substring(0,pair.indexOf('=')); String val=pair.substring(pair.indexOf('=')+1);
            String setter="set"+name+"$app_debug";
            boolean done=false;
            for(Method m:C.getClass().getMethods()){ if(!m.getName().equals(setter))continue; Class<?> p=m.getParameterTypes()[0];
                try{ if(p==long.class)m.invoke(C,Long.parseLong(val)); else if(p==int.class)m.invoke(C,Integer.parseInt(val)); else if(p==double.class)m.invoke(C,Double.parseDouble(val)); else if(p==float.class)m.invoke(C,Float.parseFloat(val)); done=true; }catch(Exception e){throw new RuntimeException(e);} }
            if(!done) throw new RuntimeException("no setter for "+name);
        }
    }

    public static void main(String[] a){
        int seeds=Integer.parseInt(a[0]), minutes=Integer.parseInt(a[1]);
        long tot=0; long[] per=new long[seeds];
        for(int s=1;s<=seeds;s++){per[s-1]=run(s,minutes);tot+=per[s-1];}
        if(System.getProperty("raw")!=null){ StringBuilder b=new StringBuilder(); for(long v:per)b.append(v).append(' '); System.out.println(b.toString().trim()); return; }
        double mean=(double)tot/seeds*60.0/minutes;
        // std of per-run hourly
        double var=0; for(long v:per){double hv=v*60.0/minutes; var+=(hv-mean)*(hv-mean);} var/=seeds;
        System.out.printf("%.1f/h  (sd %.1f, n=%d)%n", mean, Math.sqrt(var), seeds);
    }

    static long run(int seed,int minutes){
        StreamStats.INSTANCE.resetMemory(); HostBook.INSTANCE.resetMemory(); applyKnobs();
        Random rnd=new Random(seed);
        long[][] habits={{1000,10000},{60000,300000},{10000,40000},{1000,60000},{2400000,5400000},{60000,300000},{5000,20000},{30000,90000}};
        if(Integer.getInteger("fast",0)==1) habits=new long[][]{{1000,8000},{2000,10000},{3000,12000},{1000,6000},{2000,9000},{1000,10000},{5000,15000},{2000,8000}};
        int n=Integer.getInteger("streams",8);
        List<Host> hosts=new ArrayList<>(); List<Streams.Entry> entries=new ArrayList<>();
        for(int i=0;i<n;i++){long[] hb=habits[i%habits.length]; Host h=new Host("host"+i,hb[0],hb[1],(i%habits.length)==4&&(seed+i)%2==0);
            if((seed+i)%3==0&&(i%habits.length)==6){h.offlineFrom=T0+600_000;h.offlineTo=T0+2_400_000;}
            h.postAt=T0-rnd.nextInt(300_000)+(rnd.nextBoolean()?0:200_000);h.rollAt=h.postAt+ROLL;h.id=1;hosts.add(h);
            boolean pr=seed%2==1; entries.add(new Streams.Entry(pr?"https://www.whatnot.com/user/"+h.name:"https://www.whatnot.com/live/s"+i,(i%habits.length)==2,pr?null:h.name));}
        final Host[] on={null}; final long[] loadedAt={0}; final boolean[] entryPending={false}; final boolean[] onProfile={false}; final Set<String> entered=new HashSet<>(); final long[] att={0};
        RotationEnv env=new RotationEnv(){ public boolean busy(){return false;} public void closeEndedPopup(){} public void dumpScreen(String w){} public void log(String m){}
            public boolean openLink(String link){ if(link.contains("/user/")){int i=Integer.parseInt(link.substring(link.lastIndexOf('t')+1));on[0]=hosts.get(i);onProfile[0]=true;}else{int i=Integer.parseInt(link.substring(link.lastIndexOf('s')+1));on[0]=hosts.get(i);onProfile[0]=false;} loadedAt[0]=now+3000+rnd.nextInt(1500);return true;}
            public boolean openLiveShow(int at){ if(!onProfile[0]||on[0]==null||offline(on[0]))return false; onProfile[0]=false; loadedAt[0]=now+2500+rnd.nextInt(1500);return true;}
            public void pressBack(){} public void rememberSeller(String a,String b){} public void startEntry(){entryPending[0]=true;} };
        Rotation rot=new Rotation(env);
        rot.setMode(System.getProperty("mode","FAST_FURIOUS").equals("ORIGINAL")?Rotation.Mode.ORIGINAL:Rotation.Mode.FAST_FURIOUS);
        now=T0; rot.start(entries,(Function1<String,String>)(l->null)); long end=T0+minutes*60_000L;
        for(now=T0;now<end;now+=1000){
            for(Host h:hosts){ if(now>=h.rollAt&&h.rollAt>0){String key=h.name+"#"+h.id; boolean present=on[0]==h&&now>=loadedAt[0]; if(entered.contains(key)&&present)att[0]++; h.lastRoll=h.rollAt;h.rollAt=-1;h.postAt=now+h.gapMin+(long)(rnd.nextDouble()*(h.gapMax-h.gapMin));}
                if(h.rollAt<0&&now>=h.postAt){h.id++;h.rollAt=h.postAt+ROLL;h.locked=rnd.nextInt(20)==0;if(rnd.nextInt(10)==0)h.coverUntil=-2;}
                if(h.coverUntil==-2&&h.rollAt>0&&now>=h.postAt+120_000)h.coverUntil=now+8000+rnd.nextInt(6000);}
            Host h=on[0]; boolean loaded=h!=null&&now>=loadedAt[0]&&!onProfile[0]&&!offline(h); boolean profileShown=h!=null&&now>=loadedAt[0]&&onProfile[0]; final Host cur=h;
            Screen screen=new Screen(){ public BadgeReading badge(){if(!loaded||cur.ended||cur.rollAt<0||now<cur.postAt||now<cur.coverUntil)return new BadgeReading(false,null);return new BadgeReading(true,(int)Math.min(400,(now-cur.postAt)/1000*3));}
                public Boolean badgeSaysIn(){if(!loaded||cur.rollAt<0||(now/7000)%3==0)return null;return entered.contains(cur.name+"#"+cur.id);}
                public boolean chatBox(){return loaded&&!cur.ended;} public boolean ended(){return loaded&&cur.ended;} public String header(){return loaded?cur.name+" | 5.0":null;} public boolean infoPage(){return false;}
                public ProfileView profile(){if(!profileShown)return null;boolean live=!offline(cur)&&!cur.ended;return new ProfileView(live,false,false,live?List.of():List.of(new ListedShow("Tomorrow 9:00 PM",3_600_000L)));}
                public boolean showsName(String n){return false;} public String strayGiveawayLabels(){return null;}
                public List<String> winnerTexts(){return loaded&&cur.lastRoll>0&&now-cur.lastRoll<6000?List.of("Giveaway Winner"):List.of();} };
            rot.tick(screen,now);
            if(entryPending[0]){entryPending[0]=false;now+=3000;boolean up=loaded&&cur.rollAt>0&&now<cur.rollAt&&!cur.locked;boolean failed=up&&rnd.nextInt(25)==0;if(failed)up=false;if(up)entered.add(cur.name+"#"+cur.id);boolean blocked=loaded&&cur.rollAt>0&&cur.locked;rot.entryFinished(new EntryResult(up,up||blocked||failed?CardState.LIVE:CardState.SPENT,false,false,blocked,failed,false,up?"GIVEAWAY #"+cur.id:null,now),now);}
        }
        return att[0];
    }
}
