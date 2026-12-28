package com.soundify.feature.combat;

import com.soundify.config.SoundifyConfig;
import com.soundify.feature.bedwars.BedwarsSoundConditions;
import com.soundify.feature.item.arrow.ArrowPlayerHitSoundTracker;
import com.soundify.sound.SoundPitch;
import com.soundify.sound.SoundPlayback;
import com.soundify.sound.trigger.SoundTriggers;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_1282;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1665;
import net.minecraft.class_1667;
import net.minecraft.class_1679;
import net.minecraft.class_1685;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3966;
import net.minecraft.class_746;
import net.minecraft.class_7923;
import net.minecraft.class_8111;
import net.minecraft.class_9334;

public class CombatSoundHandler {
   private static final SoundPitch COMBAT_PITCH = new SoundPitch(0.9F, 1.1F);
   private final class_310 mc = class_310.method_1551();
   private final Map<Integer, AttackTracker.State> recentAttacks = new HashMap<>();
   private static final long DEATH_TRACK_TIMEOUT = 1200L;
   private final CombatCooldowns cooldowns = new CombatCooldowns();
   private static final Map<class_1792, String> ITEM_IMPACT_TRIGGERS = createItemImpactTriggers();
   private final Map<CombatSoundHandler.ProjectileImpactKey, Long> supersededProjectileTargets;
   private long lastSpearAttackTime;
   private static final long HIT_CONFIRM_TIMEOUT = 500L;
   private final Map<CombatSoundHandler.ProjectileImpactKey, ProjectileImpactTracker.State> recentLocalArrowImpacts = new HashMap<>();
   private final Map<CombatSoundHandler.ProjectileImpactKey, Long> resolvedProjectileKills;
   private static final long ARROW_KILL_TIMEOUT = 2500L;
   private long lastLocalPlayerSwingSoundTime;
   private static final long SPEAR_KILL_CONFIRM_TIMEOUT = 1000L;
   private int recentSpearTargetId;
   private final Map<Integer, DeathConfirmationTracker.State> recentArrowDeathPackets = new HashMap<>();
   private static final CombatSoundHandler INSTANCE = new CombatSoundHandler();
   private static final double ARROW_KILL_RADIUS_SQ = 25.0;

   private boolean isAttackExpired(AttackTracker.State var1, long var2) {
      return var1.playedImpactSound ? CombatSoundPolicy.expired(var2, var1.damageConfirmedTime, 1200L) : CombatSoundPolicy.expired(var2, var1.time, 500L);
   }

   private void trackLocalProjectileImpact(class_1665 var1, int var2, boolean var3) {
      if (this.mc.field_1687 != null && this.mc.field_1687.method_8608() && this.mc.field_1724 != null && var1 != null) {
         CombatSoundHandler.ProjectileImpactKey var4 = new CombatSoundHandler.ProjectileImpactKey(var1.method_5628(), var2);
         if (var2 == -1) {
            if (this.recentLocalArrowImpacts.containsKey(var4)
               || this.containsProjectile(this.resolvedProjectileKills, var1.method_5628())
               || this.containsProjectile(this.supersededProjectileTargets, var1.method_5628())) {
               return;
            }
         } else if (this.resolvedProjectileKills.containsKey(var4)
            || this.supersededProjectileTargets.containsKey(var4) && CombatSoundHandler.ProjectileKillMatcher.supersessionBlocksImpact(var3)
            || this.recentLocalArrowImpacts.containsKey(var4)) {
            return;
         }

         if (this.isLocalPlayerKillProjectile(var1)) {
            long var5 = System.currentTimeMillis();
            ProjectileImpactTracker.State var7 = new ProjectileImpactTracker.State(
               var1.method_5628(), var2, var2 == -1 || var3, var5, var1.method_23317(), var1.method_23318(), var1.method_23321()
            );
            this.recentLocalArrowImpacts.put(var4, var7);
            DeathConfirmationTracker.State var8 = this.findRecentDeathNear(var7);
            if (var8 != null) {
               this.removeProjectileImpactsForTarget(var1.method_5628(), var8.entityId);
               this.recentArrowDeathPackets.remove(var8.entityId);
               this.markProjectileKillResolved(var1.method_5628(), var8.entityId);
               this.playArrowKillSound(var8.entityId, var8.targetWasPlayer);
            }
         }
      }
   }

   private boolean isLocalPlayerKillProjectile(class_1665 var1) {
      if (!(var1 instanceof class_1667) && !(var1 instanceof class_1679) && !(var1 instanceof class_1685)) {
         return false;
      }

      class_1297 var2 = var1.method_24921();
      if (var2 == null || this.mc.field_1724 == null || !var2.method_5667().equals(this.mc.field_1724.method_5667())) {
         return false;
      }

      if (var1 instanceof class_1685) {
         return true;
      }

      class_1799 var3 = var1.method_59958();
      return var3 == null || var3.method_7960() || var3.method_31574(class_1802.field_8102) || var3.method_31574(class_1802.field_8399);
   }

   public boolean canPlayKnockbackSound(int var1) {
      return this.cooldowns.tryKnockback(var1, System.currentTimeMillis());
   }

   public void onSpearDamageConfirmed(int var1, int var2, class_1282 var3) {
      if (this.mc.field_1687 != null && this.mc.field_1724 != null) {
         boolean var4 = var2 == this.mc.field_1724.method_5628() || var3 != null && var3.method_5529() == this.mc.field_1724;
         class_1799 var5 = this.mc.field_1724.method_6047();
         boolean var6 = var5.method_57826(class_9334.field_63631) || var5.method_57826(class_9334.field_63632);
         boolean var7 = var4 && var3 != null && (var3.method_49708(class_8111.field_63287) || var6);
         AttackTracker.State var8 = this.recentAttacks.get(var1);
         if (!var7) {
            if (var8 != null && var8.usedSpear) {
               this.recentAttacks.remove(var1);
            }
         } else if (this.mc.field_1687.method_8469(var1) instanceof class_1309 var10 && var10 != this.mc.field_1724 && this.canTrackDeathForTarget(var1)) {
            long var11 = System.currentTimeMillis();
            AttackTracker.State var13 = new AttackTracker.State(
               var11, false, false, true, var10 instanceof class_1657, var10.method_6032(), var10.method_6067(), true
            );
            var13.usedSpear = true;
            var13.targetWasPlayer = var10 instanceof class_1657;
            var13.playedImpactSound = true;
            var13.damageConfirmedTime = var11;
            this.recentAttacks.put(var1, var13);
            DeathConfirmationTracker.State var14 = this.recentArrowDeathPackets.get(var1);
            if (var14 != null && !this.isDeathPacketExpired(var14, var11) || !var10.method_5805() || var10.method_31481()) {
               this.recentArrowDeathPackets.remove(var1);
               this.playDeathSoundForAttack(var1, var13, var13.targetWasPlayer);
               this.recentAttacks.remove(var1);
            }
         }
      }
   }

   private DeathConfirmationTracker.State findRecentDeathNear(ProjectileImpactTracker.State var1) {
      long var2 = System.currentTimeMillis();
      DeathConfirmationTracker.State var4 = null;
      double var5 = Double.MAX_VALUE;
      Iterator var7 = this.recentArrowDeathPackets.entrySet().iterator();

      while (var7.hasNext()) {
         DeathConfirmationTracker.State var8 = (DeathConfirmationTracker.State)((Entry)var7.next()).getValue();
         if (this.isDeathPacketExpired(var8, var2)) {
            var7.remove();
         } else if (CombatSoundHandler.ProjectileKillMatcher.matches(var1.targetEntityId, var8.entityId, var1.targetDamageConfirmed)) {
            double var9 = CombatSoundHandler.ProjectileKillMatcher.requiresProximity(var1.targetEntityId) ? var1.distanceToSqr(var8) : 0.0;
            if (!(var9 > 25.0) && var9 < var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   public void onAttackEntity(class_1657 var1, int var2) {
      this.onAttackEntity(var1, var2, false, false, 0.0F, 0.0F, false);
   }

   private void playKillSounds(KillstreakSoundHandler.KillSoundSelection var1) {
      if (var1.originalSound() != null) {
         float var2 = COMBAT_PITCH.next(this.mc.field_1687.method_8409());
         this.playSound(var1.originalSound(), var2, 1.0F);
      }

      if (var1.killstreakSound() != null) {
         this.playSound(var1.killstreakSound(), 1.0F, 1.0F);
      }
   }

   public void onLocalProjectileImpact(class_1665 var1) {
      if (!(var1 instanceof class_1685) || this.mc.field_1687 == null || !BedwarsSoundConditions.isBedwars(this.mc.field_1687)) {
         this.trackLocalProjectileImpact(var1, -1);
      }
   }

   private void trackLocalProjectileImpact(class_1665 var1, int var2) {
      this.trackLocalProjectileImpact(var1, var2, false);
   }

   public CombatSoundHandler() {
      this.resolvedProjectileKills = new HashMap<>();
      this.supersededProjectileTargets = new HashMap<>();
      this.recentSpearTargetId = -1;
   }

   private static Map<class_1792, String> createItemImpactTriggers() {
      IdentityHashMap var0 = new IdentityHashMap();
      putTrigger(
         var0,
         "sword_impact",
         class_1802.field_8091,
         class_1802.field_8528,
         class_1802.field_8371,
         class_1802.field_8845,
         class_1802.field_8802,
         class_1802.field_22022
      );
      putTrigger(
         var0,
         "axe_impact",
         class_1802.field_8406,
         class_1802.field_8062,
         class_1802.field_8475,
         class_1802.field_8825,
         class_1802.field_8556,
         class_1802.field_22025
      );
      putTrigger(
         var0,
         "tool_impact",
         class_1802.field_8647,
         class_1802.field_8387,
         class_1802.field_8403,
         class_1802.field_8335,
         class_1802.field_8377,
         class_1802.field_22024,
         class_1802.field_8167,
         class_1802.field_8431,
         class_1802.field_8609,
         class_1802.field_8303,
         class_1802.field_8527,
         class_1802.field_22026,
         class_1802.field_8876,
         class_1802.field_8776,
         class_1802.field_8699,
         class_1802.field_8322,
         class_1802.field_8250,
         class_1802.field_22023
      );
      var0.put(class_1802.field_49814, "mace_impact");
      var0.put(class_1802.field_8547, "trident_impact");
      var0.put(class_1802.field_8600, "stick_swing");
      return Collections.unmodifiableMap(var0);
   }

   private void markProjectileKillResolved(int var1, int var2) {
      this.resolvedProjectileKills.put(new CombatSoundHandler.ProjectileImpactKey(var1, var2), System.currentTimeMillis());
   }

   private void cleanUpExpiredArrowKills(long var1) {
      Iterator var3 = this.recentLocalArrowImpacts.entrySet().iterator();

      while (var3.hasNext()) {
         if (this.isArrowKillExpired((ProjectileImpactTracker.State)((Entry)var3.next()).getValue(), var1)) {
            var3.remove();
         }
      }

      Iterator var4 = this.recentArrowDeathPackets.entrySet().iterator();

      while (var4.hasNext()) {
         if (this.isDeathPacketExpired((DeathConfirmationTracker.State)((Entry)var4.next()).getValue(), var1)) {
            var4.remove();
         }
      }

      this.resolvedProjectileKills.entrySet().removeIf(var2 -> var1 - var2.getValue() > 2500L);
      this.supersededProjectileTargets.entrySet().removeIf(var2 -> var1 - var2.getValue() > 2500L);
   }

   public void onLocalTridentPlayerHit(class_1685 var1, class_1657 var2) {
      if (var2 != null && this.mc.field_1687 != null && !BedwarsSoundConditions.isBedwars(this.mc.field_1687)) {
         this.trackLocalProjectileImpact(var1, var2.method_5628());
      }
   }

   public void onEntityHealthChanged(class_1309 var1, float var2, float var3) {
      if (this.mc.field_1687 != null && this.mc.field_1687.method_8608()) {
         if (var1 != null && CombatSoundPolicy.hasMeaningfulDamage(var2)) {
            int var4 = var1.method_5628();
            this.cleanUpExpiredAttack(var4, System.currentTimeMillis());
            AttackTracker.State var5 = this.recentAttacks.get(var4);
            if (var5 == null) {
               this.trackSpearDamage(var1, var3);
            } else {
               if (this.confirmWeaponImpact(var4, var5, var1, var3)) {
                  this.recentAttacks.remove(var4);
               }
            }
         }
      }
   }

   public void onSpearChargeStart() {
      this.markRecentSpearAttack();
   }

   private boolean confirmWeaponImpact(int var1, AttackTracker.State var2, class_1309 var3, float var4) {
      long var5 = System.currentTimeMillis();
      if (var2.playedImpactSound) {
         if (CombatSoundPolicy.expired(var5, var2.damageConfirmedTime, 1200L)) {
            return true;
         }

         if (!(var4 <= 0.0F) && var3.method_5805() && !var3.method_31481()) {
            return false;
         }

         this.playDeathSoundForAttack(var1, var2, var2.targetWasPlayer || var3 instanceof class_1657);
         return true;
      } else {
         if (CombatSoundPolicy.expired(var5, var2.time, 500L)) {
            return true;
         }

         this.playWeaponHitSound();
         if (var2.wasCritical) {
            this.playCritSound();
         }

         var2.playedImpactSound = true;
         var2.damageConfirmedTime = var5;
         if (!(var4 <= 0.0F) && var3.method_5805() && !var3.method_31481()) {
            return !var2.trackDeath;
         }

         this.playDeathSoundForAttack(var1, var2, var2.targetWasPlayer || var3 instanceof class_1657);
         return true;
      }
   }

   private void playCritSound() {
      if (this.mc.field_1687 != null) {
         float var1 = COMBAT_PITCH.next(this.mc.field_1687.method_8409());
         this.playSound(SoundTriggers.get("extra_crit"), var1, 1.0F);
      }
   }

   public void onEntityDeathPacket(class_1309 var1) {
      if (this.mc.field_1687 != null && this.mc.field_1687.method_8608() && var1 != null) {
         if (var1 != this.mc.field_1724) {
            long var2 = System.currentTimeMillis();
            AttackTracker.State var4 = this.recentAttacks.get(var1.method_5628());
            if (var4 != null && !this.isAttackExpired(var4, var2)) {
               if (!var4.playedImpactSound) {
                  this.playWeaponHitSound();
                  if (var4.wasCritical) {
                     this.playCritSound();
                  }

                  var4.playedImpactSound = true;
                  var4.damageConfirmedTime = var2;
               }

               this.playDeathSoundForAttack(var1.method_5628(), var4, var4.targetWasPlayer || var1 instanceof class_1657);
               this.recentAttacks.remove(var1.method_5628());
            } else {
               ProjectileImpactTracker.State var5 = this.findRecentLocalArrowImpactNear(var1);
               if (var5 == null) {
                  this.recentArrowDeathPackets.put(var1.method_5628(), new DeathConfirmationTracker.State(System.currentTimeMillis(), var1));
               } else {
                  this.removeProjectileImpactsForTarget(var5.projectileId, var1.method_5628());
                  this.markProjectileKillResolved(var5.projectileId, var1.method_5628());
                  this.playArrowKillSound(var1.method_5628(), var1 instanceof class_1657);
               }
            }
         }
      }
   }

   public static CombatSoundHandler getInstance() {
      return INSTANCE;
   }

   private static boolean containsIgnoreCase(String var0, String var1) {
      int var2 = var1.length();
      int var3 = var0.length() - var2;

      for (int var4 = 0; var4 <= var3; var4++) {
         if (var0.regionMatches(true, var4, var1, 0, var2)) {
            return true;
         }
      }

      return false;
   }

   public void onAttackEntity(class_1657 var1, class_1297 var2) {
      if (var2 != null) {
         if (!var2.method_31481() && !(var2 instanceof class_1309 var3 && !var3.method_5805())) {
            if (this.canTrackDeathForTarget(var2.method_5628())) {
               boolean var9 = var2 instanceof class_1309 && var2 != var1;
               boolean var4 = var2 instanceof class_1657 && var2 != var1;
               float var5 = 0.0F;
               float var6 = 0.0F;
               boolean var7 = false;
               if (var2 instanceof class_1309 var8) {
                  var5 = var8.method_6032();
                  var6 = var8.method_6067();
                  var7 = true;
               }

               this.onAttackEntity(var1, var2.method_5628(), var9, var4, var5, var6, var7);
            }
         }
      }
   }

   private boolean shouldSuppressBedwarsPlayerKillSound(boolean var1) {
      return var1 && BedwarsSoundConditions.isBedwars(this.mc.field_1687);
   }

   private void onAttackEntity(class_1657 var1, int var2, boolean var3, boolean var4, float var5, float var6, boolean var7) {
      if (this.mc.field_1687 != null && this.mc.field_1687.method_8608()) {
         if (var1 == this.mc.field_1724) {
            boolean var8 = this.isCriticalHit(var1);
            boolean var9 = var1.method_6047().method_31574(class_1802.field_49814);
            this.recentAttacks.put(var2, new AttackTracker.State(System.currentTimeMillis(), var8, var9, var3, var4, var5, var6, var7));
         }
      }
   }

   private ProjectileImpactTracker.State findRecentLocalArrowImpactNear(class_1297 var1) {
      long var2 = System.currentTimeMillis();
      ProjectileImpactTracker.State var4 = null;
      double var5 = Double.MAX_VALUE;
      Iterator var7 = this.recentLocalArrowImpacts.entrySet().iterator();

      while (var7.hasNext()) {
         ProjectileImpactTracker.State var8 = (ProjectileImpactTracker.State)((Entry)var7.next()).getValue();
         if (this.isArrowKillExpired(var8, var2)) {
            var7.remove();
         } else if (CombatSoundHandler.ProjectileKillMatcher.matches(var8.targetEntityId, var1.method_5628(), var8.targetDamageConfirmed)) {
            double var9 = CombatSoundHandler.ProjectileKillMatcher.requiresProximity(var8.targetEntityId) ? var8.distanceToSqr(var1) : 0.0;
            if (!(var9 > 25.0) && var9 < var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   private boolean isArrowKillExpired(ProjectileImpactTracker.State var1, long var2) {
      return var2 - var1.time > 2500L;
   }

   private boolean trackSpearDamage(class_1309 var1, float var2) {
      long var3 = System.currentTimeMillis();
      if (var1 != null
         && var1 != this.mc.field_1724
         && this.mc.field_1724 != null
         && this.isRecentSpearAttack(var3)
         && this.recentSpearTargetId == var1.method_5628()) {
         int var5 = var1.method_5628();
         AttackTracker.State var6 = new AttackTracker.State(var3, false, false, true, var1 instanceof class_1657, var1.method_6032(), var1.method_6067(), true);
         var6.usedSpear = true;
         var6.targetWasPlayer = var1 instanceof class_1657;
         var6.playedImpactSound = true;
         var6.damageConfirmedTime = var3;
         this.recentAttacks.put(var5, var6);
         this.recentSpearTargetId = -1;
         if (var2 <= 0.0F || !var1.method_5805() || var1.method_31481()) {
            this.playDeathSoundForAttack(var5, var6, var6.targetWasPlayer);
            this.recentAttacks.remove(var5);
         }

         return true;
      } else {
         return false;
      }
   }

   private void playArrowKillSound(int var1, boolean var2) {
      if (this.mc.field_1687 != null) {
         if (this.canPlayDeathSound(var1)) {
            if (var2) {
               ArrowPlayerHitSoundTracker.getInstance().suppressForPlayerKill(this.mc.field_1687, var1);
            }

            KillstreakSoundHandler var3 = KillstreakSoundHandler.getInstance();
            boolean var4 = SoundifyConfig.get().killstreakEnabled();
            if (!var2 || !this.shouldSuppressBedwarsPlayerKillSound(var2)) {
               if (var2) {
                  this.playSound(SoundTriggers.get("headshot"), 1.0F, 1.0F);
               }

               String var5 = var2 ? "arrow_kill_player" : "arrow_kill";
               KillstreakSoundHandler.KillSoundSelection var6 = var3.selectKillSounds(var5);
               this.playKillSounds(var6);
            }
         }
      }
   }

   private void discardProjectileImpactsSupersededBy(int var1, int var2) {
      HashSet var3 = new HashSet();
      class_1297 var4 = this.mc.field_1687.method_8469(var2);
      DeathConfirmationTracker.State var5 = this.recentArrowDeathPackets.get(var2);

      for (Entry var7 : this.recentLocalArrowImpacts.entrySet()) {
         CombatSoundHandler.ProjectileImpactKey var8 = (CombatSoundHandler.ProjectileImpactKey)var7.getKey();
         ProjectileImpactTracker.State var9 = (ProjectileImpactTracker.State)var7.getValue();
         boolean var10 = var8.targetEntityId() == -1 && (var4 != null && var9.distanceToSqr(var4) <= 25.0 || var5 != null && var9.distanceToSqr(var5) <= 25.0);
         if (CombatSoundHandler.ProjectileKillMatcher.isSupersededByDamage(var8, var1, var2, var10)) {
            var3.add(var8.projectileId());
         }
      }

      long var11 = System.currentTimeMillis();

      for (int var13 : var3) {
         this.removeProjectileImpactsForTarget(var13, var2);
         this.supersededProjectileTargets.put(new CombatSoundHandler.ProjectileImpactKey(var13, var2), var11);
      }
   }

   private void markRecentSpearAttack() {
      this.lastSpearAttackTime = System.currentTimeMillis();
      this.recentSpearTargetId = -1;
      if (this.mc.field_1765 instanceof class_3966 var1 && var1.method_17782() instanceof class_1309 var2 && var2 != this.mc.field_1724) {
         this.recentSpearTargetId = var2.method_5628();
      }
   }

   private void playWeaponHitSound() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         class_1799 var1 = this.mc.field_1724.method_6047();
         class_1792 var2 = var1.method_7909();
         class_3414 var3 = null;
         String var4 = ITEM_IMPACT_TRIGGERS.get(var2);
         if (var4 != null) {
            var3 = SoundTriggers.get(var4);
         }

         if (var3 == null) {
            String var5 = class_7923.field_41178.method_10221(var2).method_12832();
            if (var5.contains("copper_sword")) {
               var3 = SoundTriggers.get("sword_impact");
            } else if (var5.contains("copper_axe")) {
               var3 = SoundTriggers.get("axe_impact");
            } else if (!var5.contains("copper") || !var5.contains("pickaxe") && !var5.contains("shovel") && !var5.contains("hoe")) {
               if (var5.contains("spear")) {
                  var3 = SoundTriggers.get("spear_select");
               }
            } else {
               var3 = SoundTriggers.get("tool_impact");
            }
         }

         if (var3 != null) {
            float var6 = COMBAT_PITCH.next(this.mc.field_1687.method_8409());
            this.playSound(var3, var6, 1.0F);
         }
      }
   }

   private void playDeathSoundForAttack(int var1, AttackTracker.State var2, boolean var3) {
      if (var2.usedSpear) {
         this.playSpearKillSound(var1, var3);
      } else {
         this.playDeathSound(var1, var3, var2.usedMace);
      }
   }

   public void onLocalPlayerSwing() {
      if (this.mc.field_1687 != null && this.mc.field_1687.method_8608() && this.mc.field_1724 != null && !this.mc.field_1724.method_7325()) {
         class_746 var1 = this.mc.field_1724;
         class_1792 var2 = var1.method_6047().method_7909();
         String var3 = class_7923.field_41178.method_10221(var2).method_12832();
         boolean var4 = var3.endsWith("_sword") || var3.equals("sword");
         boolean var5 = var3.endsWith("_axe") || var3.equals("axe");
         boolean var6 = var3.endsWith("_pickaxe")
            || var3.equals("pickaxe")
            || var3.endsWith("_hoe")
            || var3.equals("hoe")
            || var3.endsWith("_shovel")
            || var3.equals("shovel");
         boolean var7 = var2 == class_1802.field_49814;
         boolean var8 = var2 == class_1802.field_8547;
         if (var4 || var5 || var6 || var7 || var8) {
            long var9 = System.currentTimeMillis();
            if (var9 - this.lastLocalPlayerSwingSoundTime >= SoundifyConfig.get().swingSoundCooldownMs()) {
               this.lastLocalPlayerSwingSoundTime = var9;
               float var11 = COMBAT_PITCH.next(this.mc.field_1687.method_8409());
               if (var2 == class_1802.field_8091) {
                  this.playSound(SoundTriggers.get("wooden_sword_swing"), var11, 1.0F);
               } else {
                  String var12 = var5 && this.isCriticalHit(var1)
                     ? "axe_heavy_swing"
                     : (var5 ? "axe_swing" : (var4 ? "sword_swing" : (var6 ? "tool_swing" : (var8 ? "trident_swing" : "mace_swing"))));
                  this.playSound(SoundTriggers.get(var12), var11, 1.0F);
               }
            }
         }
      }
   }

   public void onEntityHurtSound(int var1, String var2) {
      if (this.mc.field_1687 != null && this.mc.field_1687.method_8608()) {
         if (var2 != null) {
            boolean var3 = containsIgnoreCase(var2, "death");
            boolean var4 = containsIgnoreCase(var2, "hurt") || containsIgnoreCase(var2, "hit");
            if (var3 || var4) {
               if (!this.recentAttacks.isEmpty()) {
                  long var5 = System.currentTimeMillis();
                  this.cleanUpExpiredAttack(var1, var5);
                  AttackTracker.State var7 = this.recentAttacks.get(var1);
                  if (var7 != null) {
                     if (var4 && !var7.playedImpactSound && var5 - var7.time <= 500L) {
                        if (this.mc.field_1687.method_8469(var1) instanceof class_1309 var9 && this.confirmWeaponImpact(var1, var7, var9, var9.method_6032())) {
                           this.recentAttacks.remove(var1);
                        }
                     } else if (var3) {
                        if (var7.playedImpactSound && !CombatSoundPolicy.expired(var5, var7.damageConfirmedTime, 1200L)) {
                           this.playDeathSoundForAttack(var1, var7, var7.targetWasPlayer);
                           this.recentAttacks.remove(var1);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void onClientTick() {
      if (this.mc.field_1687 != null && this.mc.field_1687.method_8608()) {
         if (!this.isRecentSpearAttack(System.currentTimeMillis())) {
            this.lastSpearAttackTime = 0L;
            this.recentSpearTargetId = -1;
         }

         if (!this.recentAttacks.isEmpty()
            || !this.recentLocalArrowImpacts.isEmpty()
            || !this.recentArrowDeathPackets.isEmpty()
            || !this.resolvedProjectileKills.isEmpty()
            || !this.supersededProjectileTargets.isEmpty()
            || !this.cooldowns.isEmpty()) {
            long var1 = System.currentTimeMillis();
            Iterator var3 = this.recentAttacks.entrySet().iterator();

            while (var3.hasNext()) {
               Entry var4 = (Entry)var3.next();
               AttackTracker.State var5 = (AttackTracker.State)var4.getValue();
               if (!var5.playedImpactSound) {
                  class_1297 var12 = this.mc.field_1687.method_8469((Integer)var4.getKey());
                  if (var12 instanceof class_1309 var13 && var5.hasInitialVitals) {
                     var5.targetWasPlayer |= var12 instanceof class_1657;
                     float var8 = var13.method_6032();
                     float var9 = var13.method_6067();
                     boolean var10 = var8 < var5.initialHealth - 0.01F;
                     boolean var11 = var9 < var5.initialAbsorption - 0.01F;
                     if (var10 || var11) {
                        if (this.confirmWeaponImpact((Integer)var4.getKey(), var5, var13, var8)) {
                           var3.remove();
                        }
                        continue;
                     }
                  }

                  if (CombatSoundPolicy.expired(var1, var5.time, 500L)) {
                     var3.remove();
                  }
               } else if (CombatSoundPolicy.expired(var1, var5.damageConfirmedTime, 1200L)) {
                  var3.remove();
               } else if (var5.trackDeath) {
                  class_1297 var6 = this.mc.field_1687.method_8469((Integer)var4.getKey());
                  if (var6 instanceof class_1309 var7) {
                     var5.targetWasPlayer |= var6 instanceof class_1657;
                     var5.sawTargetAlive = var5.sawTargetAlive | var7.method_5805();
                     if (var7.method_5805() && !var7.method_31481()) {
                        continue;
                     }
                  } else if (var6 != null && !var6.method_31481()) {
                     continue;
                  }

                  if (var5.sawTargetAlive) {
                     this.playDeathSoundForAttack((Integer)var4.getKey(), var5, var5.targetWasPlayer);
                  }

                  var3.remove();
               }
            }

            this.cleanUpExpiredArrowKills(var1);
            this.cleanUpCooldowns(var1);
         }
      } else {
         this.recentAttacks.clear();
         this.cooldowns.clear();
         this.recentLocalArrowImpacts.clear();
         this.recentArrowDeathPackets.clear();
         this.resolvedProjectileKills.clear();
         this.supersededProjectileTargets.clear();
         this.lastSpearAttackTime = 0L;
         this.recentSpearTargetId = -1;
      }
   }

   private void playDeathSound(int var1, boolean var2, boolean var3) {
      if (this.mc.field_1687 != null) {
         if (this.canPlayDeathSound(var1)) {
            String var4 = var2 ? "player_kill" : "kill";
            KillstreakSoundHandler.KillSoundSelection var5 = KillstreakSoundHandler.getInstance().selectKillSounds(var4);
            this.playKillSounds(var5);
            if (var3) {
               float var6 = COMBAT_PITCH.next(this.mc.field_1687.method_8409());
               this.playSound(SoundTriggers.get("mace_kill"), var6, 1.0F);
            }
         }
      }
   }

   private boolean isCriticalHit(class_1657 var1) {
      return var1.method_7261(0.5F) > 0.9F
         && var1.field_6017 > 0.0
         && !var1.method_24828()
         && !var1.method_6101()
         && !var1.method_5799()
         && !var1.method_6059(class_1294.field_5919)
         && !var1.method_5765();
   }

   public void onLocalArrowEntityHit(class_1665 var1, class_1297 var2) {
      if ((var1 instanceof class_1667 || var1 instanceof class_1679) && var2 instanceof class_1309) {
         this.trackLocalProjectileImpact(var1, var2.method_5628());
      }
   }

   private void playSound(class_3414 var1, float var2, float var3) {
      if (this.mc.field_1724 != null) {
         float var4 = COMBAT_PITCH.applyForSound(var1.comp_3319().toString(), var2);
         SoundPlayback.playOnPlayerConfigured(this.mc.field_1724, var1, var3, var4);
      }
   }

   private static void putTrigger(Map<class_1792, String> var0, String var1, class_1792... var2) {
      for (class_1792 var6 : var2) {
         var0.put(var6, var1);
      }
   }

   private void playOriginalKillSound(String var1) {
      class_3414 var2 = SoundTriggers.byId(var1);
      if (var2 != null && this.mc.field_1687 != null) {
         float var3 = COMBAT_PITCH.next(this.mc.field_1687.method_8409());
         this.playSound(var2, var3, 1.0F);
      }
   }

   public void onLocalProjectileDamageConfirmed(int var1, int var2) {
      if (this.mc.field_1687 != null && this.mc.field_1724 != null) {
         class_1297 var3 = this.mc.field_1687.method_8469(var1);
         class_1297 var4 = this.mc.field_1687.method_8469(var2);
         if (var3 instanceof class_1665 var5 && var4 instanceof class_1657 && this.isLocalPlayerKillProjectile(var5)) {
            ArrowPlayerHitSoundTracker.getInstance().recordLocalPlayerHit(this.mc.field_1687, var1, var2);
         }

         this.discardProjectileImpactsSupersededBy(var1, var2);
         CombatSoundHandler.ProjectileImpactKey var10 = new CombatSoundHandler.ProjectileImpactKey(var1, var2);
         if (!this.resolvedProjectileKills.containsKey(var10)) {
            ProjectileImpactTracker.State var6 = this.recentLocalArrowImpacts.get(var10);
            long var7 = System.currentTimeMillis();
            if (var6 != null) {
               if (!this.isArrowKillExpired(var6, var7)) {
                  this.confirmProjectileImpact(var6);
               }
            } else {
               if (var3 instanceof class_1665 var9 && this.isLocalPlayerKillProjectile(var9)) {
                  this.trackLocalProjectileImpact(var9, var2, true);
               }
            }
         }
      }
   }

   private void playSpearKillSound(int var1, boolean var2) {
      if (this.mc.field_1687 != null) {
         if (this.canPlayDeathSound(var1)) {
            String var3 = SpearKillSoundSelector.trigger();
            KillstreakSoundHandler var4 = KillstreakSoundHandler.getInstance();
            boolean var5 = SoundifyConfig.get().killstreakEnabled();
            if (!this.shouldSuppressBedwarsPlayerKillSound(var2)) {
               KillstreakSoundHandler.KillSoundSelection var6 = var4.selectKillSounds(var3);
               this.playKillSounds(var6);
            } else if (var5) {
               var4.queueOriginalSoundForNextKill(var3);
            } else {
               this.playOriginalKillSound(var3);
            }
         }
      }
   }

   private boolean canTrackDeathForTarget(int var1) {
      return this.cooldowns.canTrackDeath(var1, System.currentTimeMillis());
   }

   private boolean isDeathPacketExpired(DeathConfirmationTracker.State var1, long var2) {
      return var2 - var1.time > 2500L;
   }

   private void removeProjectileImpactsForTarget(int var1, int var2) {
      this.recentLocalArrowImpacts.keySet().removeIf(var2x -> CombatSoundHandler.ProjectileKillMatcher.belongsToResolvedTarget(var2x, var1, var2));
   }

   private boolean isRecentSpearAttack(long var1) {
      return this.lastSpearAttackTime != 0L && var1 >= this.lastSpearAttackTime && !CombatSoundPolicy.expired(var1, this.lastSpearAttackTime, 1000L);
   }

   private boolean canPlayDeathSound(int var1) {
      return this.cooldowns.tryDeath(var1, System.currentTimeMillis());
   }

   public void onSpearAttack() {
      this.markRecentSpearAttack();
   }

   private void cleanUpExpiredAttack(int var1, long var2) {
      AttackTracker.State var4 = this.recentAttacks.get(var1);
      if (var4 != null && this.isAttackExpired(var4, var2)) {
         this.recentAttacks.remove(var1);
      }
   }

   private boolean containsProjectile(Map<CombatSoundHandler.ProjectileImpactKey, ?> var1, int var2) {
      return var1.keySet().stream().anyMatch(var1x -> CombatSoundHandler.ProjectileKillMatcher.belongsToProjectile(var1x, var2));
   }

   private void cleanUpCooldowns(long var1) {
      this.cooldowns.cleanup(var1);
   }

   private void confirmProjectileImpact(ProjectileImpactTracker.State var1) {
      var1.targetDamageConfirmed = true;
      DeathConfirmationTracker.State var2 = this.findRecentDeathNear(var1);
      if (var2 != null) {
         this.removeProjectileImpactsForTarget(var1.projectileId, var2.entityId);
         this.recentArrowDeathPackets.remove(var2.entityId);
         this.markProjectileKillResolved(var1.projectileId, var2.entityId);
         this.playArrowKillSound(var2.entityId, var2.targetWasPlayer);
      }
   }

   record ProjectileImpactKey(int projectileId, int targetEntityId) {
   }

   static final class ProjectileKillMatcher {
      static boolean belongsToResolvedTarget(CombatSoundHandler.ProjectileImpactKey var0, int var1, int var2) {
         return ProjectileKillTracker.belongsToResolvedTarget(var0.targetEntityId(), var0.projectileId(), var1, var2);
      }

      static boolean belongsToProjectile(CombatSoundHandler.ProjectileImpactKey var0, int var1) {
         return ProjectileKillTracker.belongsToProjectile(var0.projectileId(), var1);
      }

      static boolean matches(int var0, int var1, boolean var2) {
         return ProjectileKillTracker.matches(var0, var1, var2);
      }

      private ProjectileKillMatcher() {
      }

      static boolean requiresProximity(int var0) {
         return ProjectileKillTracker.requiresProximity(var0);
      }

      static boolean isSupersededByDamage(CombatSoundHandler.ProjectileImpactKey var0, int var1, int var2, boolean var3) {
         return ProjectileKillTracker.isSupersededByDamage(var0.projectileId(), var0.targetEntityId(), var1, var2, var3);
      }

      static boolean supersessionBlocksImpact(boolean var0) {
         return ProjectileKillTracker.supersessionBlocksImpact(var0);
      }
   }
}
