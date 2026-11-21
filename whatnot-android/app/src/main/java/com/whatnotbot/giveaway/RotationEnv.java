package com.whatnotbot.giveaway;


public interface RotationEnv {
    boolean busy();

    void closeEndedPopup();

    void dumpScreen(String why);

    void log(String message);

    boolean openLink(String link);

    boolean openLiveShow(int attempt);

    void pressBack();

    void rememberSeller(String link, String seller);

    void startEntry();

    public static final class DefaultImpls {
        public static boolean openLiveShow(RotationEnv $this, int attempt) {
            return false;
        }

        public static boolean busy(RotationEnv $this) {
            return false;
        }
    }
}
