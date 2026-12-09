package Dev.lyricszymu.streambridge.pipeline;

import java.util.List;

public final class MessageQueue<T> {
   private final Object[] ring;
   private final int capacity;
   private int head;
   private int tail;
   private int count;
   private long droppedCount;

   public MessageQueue(int var1) {
      this.capacity = Math.max(8, var1);
      this.ring = new Object[this.capacity];
   }

   public synchronized void offer(T var1) {
      if (var1 != null) {
         if (this.count == this.capacity) {
            this.ring[this.head] = null;
            this.head = (this.head + 1) % this.capacity;
            this.count--;
            this.droppedCount++;
         }

         this.ring[this.tail] = var1;
         this.tail = (this.tail + 1) % this.capacity;
         this.count++;
      }
   }

   public synchronized T poll() {
      if (this.count == 0) {
         return null;
      } else {
         Object var1 = this.ring[this.head];
         this.ring[this.head] = null;
         this.head = (this.head + 1) % this.capacity;
         this.count--;
         return (T)var1;
      }
   }

   public synchronized int drainTo(List<? super T> var1, int var2) {
      if (var1 != null && var2 > 0 && this.count != 0) {
         int var3 = Math.min(this.count, var2);

         for (int var4 = 0; var4 < var3; var4++) {
            Object var5 = this.ring[this.head];
            this.ring[this.head] = null;
            this.head = (this.head + 1) % this.capacity;
            this.count--;
            if (var5 != null) {
               var1.add((T)var5);
            }
         }

         return var3;
      } else {
         return 0;
      }
   }

   public synchronized int drainAll(List<? super T> var1) {
      return var1 != null && this.count != 0 ? this.drainTo(var1, this.count) : 0;
   }

   public synchronized int snapshotLatest(List<? super T> var1, int var2) {
      if (var1 != null && var2 > 0 && this.count != 0) {
         int var3 = Math.min(this.count, var2);
         int var4 = this.count - var3;

         for (int var5 = 0; var5 < var3; var5++) {
            int var6 = (this.head + var4 + var5) % this.capacity;
            Object var7 = this.ring[var6];
            if (var7 != null) {
               var1.add((T)var7);
            }
         }

         return var3;
      } else {
         return 0;
      }
   }

   public synchronized int size() {
      return this.count;
   }

   public int capacity() {
      return this.capacity;
   }

   public synchronized boolean isEmpty() {
      return this.count == 0;
   }

   public synchronized long droppedCount() {
      return this.droppedCount;
   }

   public synchronized void clear() {
      for (int var1 = 0; var1 < this.capacity; var1++) {
         this.ring[var1] = null;
      }

      this.head = 0;
      this.tail = 0;
      this.count = 0;
   }
}
