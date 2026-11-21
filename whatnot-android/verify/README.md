# Checking a build against an earlier one

The source here was rebuilt from the app-44 APK (decompiled). These programs prove a build
behaves exactly like an earlier APK by running both on the same inputs and comparing every
line of output:

- `Harness.java`: the rotation, through simulated hours of streams (show links and seller
  usernames, covered badges, failed and locked entries, offline hosts), printing every log
  line, the board and the action line.
- `Harness2.java`: the Followed Hosts readers on thousands of random screens, and the route
  to a followed host's stream.
- `Harness3.java`: every screen-reading method of the service on real screens from a bot log
  and thousands of mutations of them. `fakes/` stands in for the Android classes they need.

`compare.sh` and `compare3.sh` run them; the earlier APK's classes come from dex2jar.
