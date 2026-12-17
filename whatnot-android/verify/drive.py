import subprocess, sys, math, os
NEW=os.popen('echo $PWD').read()  # placeholder
B="/home/user/whatnotbot/whatnot-android/app/build"
KS=subprocess.check_output("find /root/.gradle -name kotlin-stdlib-1.9.24.jar",shell=True).decode().split()[0]
AJ="/opt/android-sdk/platforms/android-34/android.jar"
CP=f"out:{B}/intermediates/javac/debug/compileDebugJavaWithJavac/classes:{B}/tmp/kotlin-classes/debug:{KS}:{AJ}"
seeds=int(sys.argv[1]); minutes=int(sys.argv[2]); fast=sys.argv[3]; streams=sys.argv[4]
configs=sys.argv[5:]  # first is baseline label 'base', rest are knob strings
def runcfg(knobs):
    cmd=["java",f"-Dfast={fast}",f"-Dstreams={streams}","-Draw=1"]
    if knobs: cmd.append(f"-Dknobs={knobs}")
    cmd+=["-cp",CP,"Sweep",str(seeds),str(minutes)]
    out=subprocess.check_output(cmd,stderr=subprocess.DEVNULL).decode().strip()
    return [int(x) for x in out.split()]
base=runcfg("")
bm=sum(base)/len(base)*60/minutes
print(f"baseline: {bm:.1f}/h  (n={seeds})")
for knobs in configs:
    v=runcfg(knobs)
    deltas=[(v[i]-base[i])*60/minutes for i in range(len(base))]
    dm=sum(deltas)/len(deltas)
    sd=math.sqrt(sum((d-dm)**2 for d in deltas)/len(deltas))
    se=sd/math.sqrt(len(deltas))
    vm=sum(v)/len(v)*60/minutes
    flag=""
    if dm>2*se and dm>0: flag=" <== WIN"
    elif dm<-2*se: flag=" (worse)"
    print(f"  {knobs:40s} {vm:5.1f}/h   delta {dm:+5.1f} ± {2*se:.1f}{flag}")
