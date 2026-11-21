S=/tmp/claude-0/-home-user-whatnotbot/a6e76f37-8e72-5907-8248-9586d29948bf/scratchpad; B=/home/user/whatnotbot/whatnot-android/app/build
KS=$(find /root/.gradle -name "kotlin-stdlib-1.9.24.jar" | head -1); AJ=/opt/android-sdk/platforms/android-34/android.jar
NEW=$B/intermediates/javac/debug/compileDebugJavaWithJavac/classes:$B/tmp/kotlin-classes/debug; OLD=$S/cls
cd $S/harness && rm -rf out && javac -cp $NEW:$KS:$AJ -d out Harness.java 2>&1 | grep -v Picked
SEEDS=${1:-6}; MIN=${2:-60}
timeout 900 java -cp out:$NEW:$KS:$AJ Harness $SEEDS $MIN > run_NEW.txt 2> err_NEW.txt; echo "NEW exit $?"
timeout 900 java -cp out:$OLD:$KS:$AJ Harness $SEEDS $MIN > run_OLD.txt 2> err_OLD.txt; echo "OLD exit $?"
grep -v Picked err_NEW.txt | head -5
echo "lines $(wc -l < run_NEW.txt) vs $(wc -l < run_OLD.txt); differing $(diff run_NEW.txt run_OLD.txt | grep -c '^[<>]')"
diff run_NEW.txt run_OLD.txt | head -${3:-20}
