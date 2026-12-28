package com.soundify.security;

public final class BuildFlags {
   public static final String RESOURCE_RELEASE;
   public static final String MINECRAFT_VERSION;
   public static final String MOD_VERSION;
   public static final boolean LOCAL_RESOURCES = false;
   public static final boolean NO_LOGIN = false;
   public static long Ꮸ;

   static {
      byte[] var1 = new byte[19987 ^ 19995];
      var1["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length()
         >>> "\u0000\u0000".length()] = (byte)(18635 ^ -18573);
      var1[2421 ^ 2416] = (byte)(2310 ^ 2352);
      var1[5859 ^ 5856] = (byte)(30968 ^ 30931);
      var1["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(184 >>> "\u0000\u0000".length());
      var1[24115 ^ 24117] = (byte)(21552 ^ 21534);
      var1[4452 ^ 4451] = (byte)(204 >>> "\u0000\u0000".length());
      var1[12370 ^ 12370] = (byte)(13843 ^ 13858);
      var1[7113 ^ 7115] = (byte)(8803 ^ 8791);
      var1[15675 ^ 15679] = (byte)(200 >>> "\u0000\u0000".length());
      RESOURCE_RELEASE = new String(var1);
      var1 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()];
      var1["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)("\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            .length()
         >>> "\u0000\u0000".length());
      var1[9789 ^ 9788] = (byte)(20986 ^ 20940);
      var1[28879 ^ 28876] = (byte)(1838 ^ 1821);
      var1[30143 ^ 30143] = (byte)(20532 ^ 20486);
      var1[20057 ^ 20059] = (byte)(1933 ^ 1955);
      MINECRAFT_VERSION = new String(var1);
      var1 = new byte["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()];
      var1[16417 ^ 16419] = (byte)(28447 ^ 28513);
      var1["\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(2741 ^ 2689);
      var1[32500 ^ 32500] = (byte)(196 >>> "\u0000\u0000".length());
      var1["\u0000\u0000\u0000\u0000".length() >>> "\u0000\u0000".length()] = (byte)(9510 ^ 9480);
      MOD_VERSION = new String(var1);
   }

   private BuildFlags() {
      long var10001 = Ꮸ;

      while (true) {
         switch ((int)var10001) {
            case -1476235221:
               var10001 = 20880L ^ 879506420730808594L;
               break;
            case -838563618:
               var10001 = 32038L ^ 1959600739311383442L;
               break;
            case 1456984983:
            default:
               super();
               return;
         }

         var10001 /= 21481L ^ -6521401256643877275L;
      }
   }
}
