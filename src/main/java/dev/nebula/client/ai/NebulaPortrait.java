package dev.nebula.client.ai;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;

/** Native pixel portrait: no texture loading, UV cropping or resource-pack dependency. */
public final class NebulaPortrait {
    private NebulaPortrait() {}
    public static final int HEAD_HEIGHT = 32;
    private static final String[] FEMALE = {
        ".....HHHHHH.....",
        "...HHhhhhhhHH...",
        "..HhhLLLLLLhhH..",
        ".HhLLhhhhhhLhhH.",
        ".HhLhsssssHhLhH.",
        ".HhhsssssHhLhhH.",
        ".HhsssssHhhLhhH.",
        ".HhsesssesshhhH.",
        ".HhsesssesshhhH.",
        ".HhssbsssbshhhH.",
        ".HhhssmssshhhhH.",
        "..HhhssssshhhH..",
        "..HhHsssssHhhH..",
        ".HhhHHssHHHhhH..",
        ".HhhhHsssHhhhhH.",
        "..HHHHHHHHHHHH.."
    };
    private static final String[] MALE = {
        ".....HHHHHH.....",
        "...HHhhhhhhHH...",
        "..HhhLLLLLLhhH..",
        ".HhLLhhhhhhLhhH.",
        ".HhLhhHHHHhhLhH.",
        ".HhhhsssssHhhhH.",
        ".HhssssssssshhH.",
        ".HhsessssesshhH.",
        ".HhsessssesshhH.",
        ".HhsssbssssshhH.",
        ".HhhsssmssshhhH.",
        "..HhssssssshhH..",
        "..HHhsssssHHH...",
        "...HHHssHHH.....",
        "..HHHHssHHHH....",
        "...HHHHHHHHH...."
    };
    public static void render(GuiGraphics g, Identifier texture, int x, int y, int w, int h,
                              int sw, int sh, NebulaVoice.VoiceState state, boolean animated, long now) {
        boolean male = NebulaVoice.VOICE_MALE.equals(NebulaVoice.selectedVoice());
        String[] rows = male ? MALE : FEMALE;
        int hair = male ? 0xFF302347 : 0xFF42215D;
        int mid = male ? 0xFF614B89 : 0xFF7846AA;
        int shine = male ? 0xFF9E85DB : 0xFFCF9DFF;
        boolean blink = animated && Math.floorMod(now, 4200L) < 120;
        NebulaExpression.Mood mood = NebulaExpression.current();
        boolean speaking = state == NebulaVoice.VoiceState.SPEAKING;
        String subtitle = speaking && animated ? NebulaVoice.subtitle() : "";
        char syllable = subtitle.isEmpty() ? ' ' : Character.toLowerCase(subtitle.charAt((int)Math.floorMod(now / 110L, (long)subtitle.length())));
        boolean openMouth = speaking && animated && "aeiou".indexOf(syllable) >= 0;
        boolean happy = animated && speaking && (mood == NebulaExpression.Mood.HAPPY || mood == NebulaExpression.Mood.PLAYFUL);
        for (int row=0; row<16; row++) for (int col=0; col<16; col++) {
            char c=rows[row].charAt(col);
            int color=switch(c) {
                case 'H' -> 0xFF241936;
                case 'h' -> hair;
                case 'L' -> shine;
                case 's' -> 0xFFFFD5BD;
                case 'e' -> blink || happy ? 0xFF654567 : mid;
                case 'b' -> 0xFFE996A9;
                case 'm' -> openMouth ? 0xFF803E62 : 0xFFB96483;
                case 'C' -> 0xFF7162B8;
                default -> 0;
            };
            if(color==0) continue;
            int x0=x+col*w/16, x1=x+(col+1)*w/16;
            int y0=y+row*h/16, y1=y+(row+1)*h/16;
            g.fill(x0,y0,x1,y1,color);
        }
    }
}
