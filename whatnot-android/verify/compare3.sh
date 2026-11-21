S=/tmp/claude-0/-home-user-whatnotbot/a6e76f37-8e72-5907-8248-9586d29948bf/scratchpad; B=/home/user/whatnotbot/whatnot-android/app/build; H=$S/harness
KS=$(find /root/.gradle -name "kotlin-stdlib-1.9.24.jar" | head -1); MJ=$(find /root/.gradle/caches -path "*transformed/android.jar" | head -1)
NEW=$B/intermediates/javac/debug/compileDebugJavaWithJavac/classes:$B/tmp/kotlin-classes/debug; OLD=$S/cls
cd $H && rm -rf fk && mkdir fk && javac -d fk -cp $MJ $(find fakes -name "*.java") 2>&1 | grep -v Picked
rm -rf out3 && javac -cp fk:$NEW:$KS:$MJ -d out3 Harness3.java 2>&1 | grep -v Picked
LOG=/root/.claude/uploads/a6e76f37-8e72-5907-8248-9586d29948bf/079c6f9d-giveaway-bot-log-2026-11-21-0645.txt
for v in NEW OLD; do if [ $v = NEW ]; then CP=$NEW; else CP=$OLD; fi
  timeout 900 java -cp fk:out3:$CP:$KS:$MJ Harness3 $LOG ${1:-200} > h3_$v.txt 2> h3err_$v.txt; echo "$v exit $? lines $(wc -l < h3_$v.txt)"; grep -v Picked h3err_$v.txt | head -8; done
echo "differing $(diff h3_NEW.txt h3_OLD.txt | grep -c '^[<>]')"; diff h3_NEW.txt h3_OLD.txt | head -${2:-16} | cut -c1-260
