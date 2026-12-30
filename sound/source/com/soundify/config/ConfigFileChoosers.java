package com.soundify.config;

import com.soundify.platform.dialog.FileDialogs;
import java.nio.file.Path;
import java.util.Optional;

@Deprecated(forRemoval = false)
public final class ConfigFileChoosers {
   public static Optional<Path> chooseSoundFile(String var0, Path var1) {
      return FileDialogs.chooseSoundFile(var0, var1);
   }

   public static Optional<Path> saveJsonFile(String var0, Path var1) {
      return FileDialogs.saveJsonFile(var0, var1);
   }

   public static Optional<Path> chooseJsonFile(String var0, Path var1) {
      return FileDialogs.chooseJsonFile(var0, var1);
   }

   private ConfigFileChoosers() {
   }

   public static Optional<Path> chooseFolder(String var0, Path var1) {
      return FileDialogs.chooseFolder(var0, var1);
   }
}
