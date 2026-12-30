package com.soundify.feature.inventory;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1661;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1719;
import net.minecraft.class_1723;
import net.minecraft.class_1734;
import net.minecraft.class_1735;
import net.minecraft.class_1799;

public final class InventoryInteractionSounds {
   private static boolean mergedInto(class_1799 var0, class_1799 var1, class_1799 var2) {
      return same(var1, var0) && same(var1, var2) && var2.method_7947() > var1.method_7947();
   }

   public static InventoryInteractionSounds.Sound classify(
      class_1713 var0, int var1, InventoryInteractionSounds.Snapshot var2, InventoryInteractionSounds.Snapshot var3, boolean var4
   ) {
      if (var0 != null && var2 != null && var3 != null && var2.menu() == var3.menu() && var2.slots().size() == var3.slots().size() && !var2.craftingResult()) {
         int var5 = 0;
         boolean var6 = false;
         boolean var7 = false;

         for (int var8 = 0; var8 < var2.slots().size(); var8++) {
            InventoryInteractionSounds.SlotState var9 = var2.slots().get(var8);
            InventoryInteractionSounds.SlotState var10 = var3.slots().get(var8);
            if (!class_1799.method_7973(var9.stack(), var10.stack())) {
               var5++;
               var6 |= var9.machineResult() && removed(var9.stack(), var10.stack());
               var7 |= mergedInto(var2.cursor(), var9.stack(), var10.stack());
            }
         }

         boolean var11 = !class_1799.method_7973(var2.cursor(), var3.cursor());
         boolean var12 = !class_1799.method_7973(var2.clicked(), var3.clicked());
         if (var0 == class_1713.field_7789) {
            int var13 = class_1703.method_7620(var1);
            if (var4 && (var13 == 0 || var13 == 1)) {
               return InventoryInteractionSounds.Sound.NONE;
            } else if (class_1703.method_7594(var1) != 2 || var5 == 0) {
               return InventoryInteractionSounds.Sound.NONE;
            } else if (var5 > 1) {
               return InventoryInteractionSounds.Sound.DISTRIBUTE;
            } else {
               return var7 && removed(var2.cursor(), var3.cursor()) ? InventoryInteractionSounds.Sound.MERGE : InventoryInteractionSounds.Sound.PLACE;
            }
         } else {
            if (!var11 && !var12 && var5 == 0) {
               return InventoryInteractionSounds.Sound.NONE;
            }

            if (!var6 || var0 != class_1713.field_7790 && var0 != class_1713.field_7793 && var0 != class_1713.field_7794 && var0 != class_1713.field_7791) {
               return switch (var0) {
                  case field_7790 -> pickup(var1, var2, var3, var11, var12);
                  case field_7793 -> same(var2.cursor(), var3.cursor()) && var3.cursor().method_7947() > var2.cursor().method_7947() && var5 > 0
                     ? InventoryInteractionSounds.Sound.COLLECT
                     : InventoryInteractionSounds.Sound.NONE;
                  case field_7794 -> quickMove(var2, var3, var12);
                  case field_7791 -> var12
                     ? (var1 == 40 ? InventoryInteractionSounds.Sound.OFFHAND_SWAP : InventoryInteractionSounds.Sound.SWAP)
                     : InventoryInteractionSounds.Sound.NONE;
                  case field_7795 -> !var2.clicked().method_7960() && var12 ? InventoryInteractionSounds.Sound.DROP : InventoryInteractionSounds.Sound.NONE;
                  case field_7796 -> var11 && !var3.cursor().method_7960() ? InventoryInteractionSounds.Sound.HOLD : InventoryInteractionSounds.Sound.NONE;
                  default -> InventoryInteractionSounds.Sound.NONE;
               };
            } else {
               return InventoryInteractionSounds.Sound.MACHINE_TAKE;
            }
         }
      } else {
         return InventoryInteractionSounds.Sound.NONE;
      }
   }

   private InventoryInteractionSounds() {
   }

   public static InventoryInteractionSounds.Snapshot capture(class_1703 var0, class_1703 var1, class_1735 var2, int var3, class_1661 var4) {
      ArrayList var5 = new ArrayList(var1.field_7761.size());

      for (class_1735 var7 : var1.field_7761) {
         var5.add(
            new InventoryInteractionSounds.SlotState(var7.method_7677(), var1 instanceof class_1723 || var7.field_7871 == var4, var7 instanceof class_1719)
         );
      }

      return new InventoryInteractionSounds.Snapshot(
         var0, var0.method_34255(), var2 == null ? class_1799.field_8037 : var2.method_7677(), var2 == null && var3 == -999, var2 instanceof class_1734, var5
      );
   }

   public static InventoryInteractionSounds.Sound classify(
      class_1713 var0, int var1, InventoryInteractionSounds.Snapshot var2, InventoryInteractionSounds.Snapshot var3
   ) {
      return classify(var0, var1, var2, var3, false);
   }

   private static InventoryInteractionSounds.Sound quickMove(InventoryInteractionSounds.Snapshot var0, InventoryInteractionSounds.Snapshot var1, boolean var2) {
      if (var2 && !var0.clicked().method_7960()) {
         int var3 = delta(var0, var1, true);
         int var4 = delta(var0, var1, false);
         if (var3 < 0 && var4 > 0) {
            return InventoryInteractionSounds.Sound.TRANSFER_IN;
         } else {
            return var3 > 0 && var4 < 0 ? InventoryInteractionSounds.Sound.TRANSFER_OUT : InventoryInteractionSounds.Sound.SWAP;
         }
      } else {
         return InventoryInteractionSounds.Sound.NONE;
      }
   }

   private static InventoryInteractionSounds.Sound pickup(
      int var0, InventoryInteractionSounds.Snapshot var1, InventoryInteractionSounds.Snapshot var2, boolean var3, boolean var4
   ) {
      if (var1.outside()) {
         return var3 && removed(var1.cursor(), var2.cursor()) ? InventoryInteractionSounds.Sound.DROP : InventoryInteractionSounds.Sound.NONE;
      }

      if (var1.cursor().method_7960()) {
         if (var3 && !var2.cursor().method_7960()) {
            return var0 == 1
                  && same(var1.clicked(), var2.clicked())
                  && same(var1.clicked(), var2.cursor())
                  && var2.clicked().method_7947() < var1.clicked().method_7947()
               ? InventoryInteractionSounds.Sound.SPLIT
               : InventoryInteractionSounds.Sound.HOLD;
         } else {
            return InventoryInteractionSounds.Sound.NONE;
         }
      } else if (var4 && mergedInto(var1.cursor(), var1.clicked(), var2.clicked()) && removed(var1.cursor(), var2.cursor())) {
         return InventoryInteractionSounds.Sound.MERGE;
      } else {
         return !var4 && !var3 ? InventoryInteractionSounds.Sound.NONE : InventoryInteractionSounds.Sound.PLACE;
      }
   }

   private static int countMatching(class_1799 var0, class_1799 var1) {
      return same(var0, var1) ? var1.method_7947() : 0;
   }

   private static int delta(InventoryInteractionSounds.Snapshot var0, InventoryInteractionSounds.Snapshot var1, boolean var2) {
      int var3 = 0;

      for (int var4 = 0; var4 < var0.slots().size(); var4++) {
         InventoryInteractionSounds.SlotState var5 = var0.slots().get(var4);
         if (var5.player() == var2) {
            class_1799 var6 = var1.slots().get(var4).stack();
            var3 += countMatching(var0.clicked(), var6) - countMatching(var0.clicked(), var5.stack());
         }
      }

      return var3;
   }

   private static boolean same(class_1799 var0, class_1799 var1) {
      return !var0.method_7960() && !var1.method_7960() && class_1799.method_31577(var0, var1);
   }

   private static boolean removed(class_1799 var0, class_1799 var1) {
      return !var0.method_7960() && (var1.method_7960() || same(var0, var1) && var1.method_7947() < var0.method_7947());
   }

   public record SlotState(class_1799 stack, boolean player, boolean machineResult) {
      public SlotState {
         stack = stack.method_7972();
      }
   }

   public record Snapshot(
      Object menu, class_1799 cursor, class_1799 clicked, boolean outside, boolean craftingResult, List<InventoryInteractionSounds.SlotState> slots
   ) {
      public Snapshot {
         cursor = cursor.method_7972();
         clicked = clicked.method_7972();
         slots = List.copyOf(slots);
      }
   }

   public enum Sound {
      MACHINE_TAKE("inventory_machine_take"),
      DISTRIBUTE("inventory_distribute"),
      TRANSFER_OUT("inventory_transfer_out"),
      OFFHAND_SWAP(null),
      HOLD(null),
      MERGE("inventory_merge"),
      TRANSFER_IN("inventory_transfer_in"),
      SPLIT("inventory_split"),
      DROP(null),
      COLLECT("inventory_collect"),
      NONE(null),
      SWAP(null),
      PLACE(null);

      private final String triggerId;

      Sound(String nullxx) {
         this.triggerId = nullxx;
      }

      public String triggerId() {
         return this.triggerId;
      }
   }
}
