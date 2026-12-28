package com.soundify.feature.combat;

import java.util.ArrayDeque;
import java.util.Queue;

final class KillstreakDuplicateGuard {
   static final long WINDOW_MILLIS = 500L;
   private final Queue<Long> combatPlayerKills = new ArrayDeque<>();
   private final Queue<Long> chatPlayerKills = new ArrayDeque<>();

   void reset() {
      this.combatPlayerKills.clear();
      this.chatPlayerKills.clear();
   }

   private boolean consume(Queue<Long> var1) {
      return var1.poll() != null;
   }

   boolean consumeChatPlayerKillForCombatAt(long var1) {
      this.cleanUp(var1);
      return this.consume(this.chatPlayerKills);
   }

   void markChatPlayerKillAt(long var1) {
      this.cleanUp(var1);
      this.chatPlayerKills.add(var1);
   }

   private void cleanUp(long var1) {
      this.combatPlayerKills.removeIf(var2 -> var1 - var2 > 500L);
      this.chatPlayerKills.removeIf(var2 -> var1 - var2 > 500L);
   }

   void markCombatPlayerKillAt(long var1) {
      this.cleanUp(var1);
      this.combatPlayerKills.add(var1);
   }

   boolean consumeCombatPlayerKillForChatAt(long var1) {
      this.cleanUp(var1);
      return this.consume(this.combatPlayerKills);
   }
}
