package Dev.lyricszymu;

import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LyricsZymu {
   public static final String MOD_ID = "lyricszymu";
   public static final String NAME = "Lyrics Zymu";
   public static final String VERSION_LABEL = "v1.5";
   public static final String CREDIT_DC = "by EBYmc";
   public static final String SERVER_URL = "https://discord.gg/LyricsZymu";
   public static final String CREDIT_SERVER = "EBYmc";
   public static final Logger LOG = LoggerFactory.getLogger("Lyrics Zymu");

   private LyricsZymu() {
   }

   public static Identifier id(String var0) {
      return Identifier.fromNamespaceAndPath("lyricszymu", var0);
   }
}
