package net.ethereum.client;

public final class Theme {
    public static final int[] ACCENTS = {0xFFD4AF37, 0xFFFFD35A, 0xFFB8862B, 0xFFC9C9D1};
    public static final String[] ACCENT_NAMES = {"Gold", "Bright Gold", "Bronze", "Silver"};
    public static int accentIndex = 0;

    public static final int BLACK = 0xF00B0B0D;
    public static final int PANEL = 0xFF17171A;
    public static final int CARD = 0xFF1E1E22;
    public static final int HOVER = 0xFF29292F;
    public static final int GRAY = 0xFF9A9AA2;
    public static final int WHITE = 0xFFECECF0;
    public static final int HUD_BG = 0x90000000;

    public static int accent() { return ACCENTS[accentIndex]; }

    private Theme() {}
}
