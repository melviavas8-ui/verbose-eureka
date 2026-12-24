package uwukozhurok.daamky.visibility;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;

public final class VisibilityCache {
   private static final int ih = 16000;
   private static final int bi = 112;
   private static final double d = 0.5;
   private static final int ki = 6;
   private static final double s = 0.010000000000000002;
   private static final long ev = 500000000L;
   private static final long eq = 1000000000L;
   private static final long cg = 5000000000L;
   private final Long2ObjectOpenHashMap a_recovered1;
   private final double[] n;
   private int fy;
   private int fp;
   public int mz;
   private final double[] f;
   private final double[] c;
   private LevelChunkSection a_recovered2;
   private int lg;
   private final Int2ObjectOpenHashMap a_recovered3 = new Int2ObjectOpenHashMap();
   private int cq;
   private final double[] a_recovered4;
   private final int[] ab;
   private long ed;
   public int tk;
   private long dz;
   private ClientLevel a_recovered5;
   private static final int vh = 0;
   private int cz;
   private int yn;
   private static final int hl = 2;
   private int sd;
   private final VoxelRaycast.Handler a_recovered6;
   private static final int fm = 1;

   private boolean a(int value, int value2, int value3, int value4) {
      if (value2 < value && this.ab[value2] != 0) {
         return this.ab[value2] < 0 ? value3 == 0 : value3 == value4;
      } else {
         return false;
      }
   }

   private void b(long time, long time2) {
      if (time != this.ed) {
         this.ed = time;
         this.mz = this.sd;
         this.tk = this.fy;
         this.sd = this.fy = 0;
         this.cz = 16000;
         this.cq = Integer.MIN_VALUE;
         this.a_recovered2 = null;
         if (time2 - this.dz > 2000000000L) {
            this.dz = time2;
            this.b(time2);
         }
      }
   }

   private static double a(double amount, double amount2, double amount3) {
      return amount * amount + amount2 * amount2 + amount3 * amount3;
   }

   private static int b(double amount4) {
      return Math.max(1, Math.min(6, (int)Math.ceil(amount4 / 0.5 - 1.0E-6)));
   }

   public boolean g(int value5) {
      VisibilityCache.Entry entry = (VisibilityCache.Entry)this.a_recovered3.get(value5);
      return entry != null && entry.cn;
   }

   public void k() {
      this.lg++;
   }

   public boolean a(ClientLevel world2, long time3, int value6, AABB box, double amount5, double amount6, double amount7) {
      long timestamp = System.nanoTime();
      this.b(time3, timestamp);
      VisibilityCache.Entry entry2 = (VisibilityCache.Entry)this.a_recovered3.get(value6);
      if (entry2 == null) {
         this.a_recovered3.put(value6, entry2 = new VisibilityCache.Entry());
      }

      return this.a(
         world2,
         entry2,
         timestamp,
         amount5,
         amount6,
         amount7,
         box.minX - 0.10000000000000002,
         box.minY - 0.10000000000000002,
         box.minZ - 0.10000000000000002,
         box.maxX + 0.10000000000000002,
         box.maxY + 0.10000000000000002,
         box.maxZ + 0.10000000000000002
      );
   }

   public boolean a(ClientLevel world3, long time4, BlockPos blockPos, double amount8, double amount9, double amount10, double amount11, double amount12, double amount13) {
      long timestamp2 = System.nanoTime();
      this.b(time4, timestamp2);
      long time5 = blockPos.asLong();
      VisibilityCache.Entry entry3 = (VisibilityCache.Entry)this.a_recovered1.get(time5);
      if (entry3 == null) {
         this.a_recovered1.put(time5, entry3 = new VisibilityCache.Entry());
      }

      double x = blockPos.getX();
      double y2 = blockPos.getY();
      double z = blockPos.getZ();
      return this.a(world3, entry3, timestamp2, amount11, amount12, amount13, x - amount8, y2 + amount9, z - amount8, x + 1.0 + amount8, y2 + amount10, z + 1.0 + amount8);
   }

   private boolean b(int value7, int value8, int value9) {
      int value10 = value7 >> 4;
      int value11 = value8 >> 4;
      int value12 = value9 >> 4;
      if (value10 != this.cq || value11 != this.fp || value12 != this.yn) {
         this.cq = value10;
         this.fp = value11;
         this.yn = value12;
         this.a_recovered2 = null;
         int value13 = this.a_recovered5.getSectionIndexFromSectionY(value11);
         if (value13 >= 0 && value13 < this.a_recovered5.getSectionsCount()) {
            LevelChunk worldChunk = this.a_recovered5.getChunkSource().getChunkNow(value10, value12);
            if (worldChunk != null) {
               this.a_recovered2 = worldChunk.getSection(value13);
            }
         }
      }

      LevelChunkSection a_recovered22 = this.a_recovered2;
      return a_recovered22 != null && !a_recovered22.hasOnlyAir() && a_recovered22.getBlockState(value7 & 15, value8 & 15, value9 & 15).isSolidRender();
   }

   private int a(double amount14, double amount15, double amount16, double amount17, double amount18, double amount19, double amount20, double amount21, double amount22) {
      this.c[0] = amount17;
      this.c[1] = amount18;
      this.c[2] = amount19;
      this.f[0] = amount20;
      this.f[1] = amount21;
      this.f[2] = amount22;
      this.n[0] = amount14;
      this.n[1] = amount15;
      this.n[2] = amount16;
      boolean enabled = true;

      for (int index = 0; index < 3; index++) {
         this.ab[index] = this.n[index] < this.c[index] ? -1 : (this.n[index] > this.f[index] ? 1 : 0);
         if (this.ab[index] != 0) {
            enabled = false;
         }
      }

      if (enabled) {
         return 0;
      }

      if (this.a(amount14, amount15, amount16, (amount17 + amount20) * 0.5, (amount18 + amount21) * 0.5, (amount19 + amount22) * 0.5)) {
         return 0;
      }

      for (int index2 = 0; index2 < 3; index2++) {
         if (this.ab[index2] != 0) {
            int value14 = (index2 + 1) % 3;
            int value15 = (index2 + 2) % 3;
            int value16 = b(this.f[value14] - this.c[value14]);
            int value17 = b(this.f[value15] - this.c[value15]);
            this.a_recovered4[index2] = this.ab[index2] < 0 ? this.c[index2] : this.f[index2];

            for (int index3 = 0; index3 <= value16; index3++) {
               this.a_recovered4[value14] = index3 == value16 ? this.f[value14] : this.c[value14] + (this.f[value14] - this.c[value14]) * index3 / value16;

               for (int index4 = 0; index4 <= value17; index4++) {
                  this.a_recovered4[value15] = index4 == value17 ? this.f[value15] : this.c[value15] + (this.f[value15] - this.c[value15]) * index4 / value17;
                  if (!this.a(index2, value14, index3, value16) && !this.a(index2, value15, index4, value17)) {
                     if (this.cz <= 0) {
                        return 2;
                     }

                     if (this.a(amount14, amount15, amount16, this.a_recovered4[0], this.a_recovered4[1], this.a_recovered4[2])) {
                        return 0;
                     }
                  }
               }
            }
         }
      }

      return this.cz <= 0 ? 2 : 1;
   }

   private void b(long time6) {
      ObjectIterator objectIterator = this.a_recovered3.int2ObjectEntrySet().fastIterator();

      while (objectIterator.hasNext()) {
         if (time6 - ((VisibilityCache.Entry)((it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry)objectIterator.next()).getValue()).y > 5000000000L) {
            objectIterator.remove();
         }
      }

      objectIterator = this.a_recovered1.long2ObjectEntrySet().fastIterator();

      while (objectIterator.hasNext()) {
         if (time6 - ((VisibilityCache.Entry)((it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry)objectIterator.next()).getValue()).y > 5000000000L) {
            objectIterator.remove();
         }
      }
   }

   public VisibilityCache() {
      this.a_recovered1 = new Long2ObjectOpenHashMap();
      this.cq = Integer.MIN_VALUE;
      this.a_recovered6 = this::b;
      this.ed = Long.MIN_VALUE;
      this.c = new double[3];
      this.f = new double[3];
      this.n = new double[3];
      this.a_recovered4 = new double[3];
      this.ab = new int[3];
   }

   private boolean a(double amount23, double amount24, double amount25, double amount26, double amount27, double amount28) {
      boolean enabled2 = VoxelRaycast.a(amount23, amount24, amount25, amount26, amount27, amount28, this.a_recovered6, 112);
      this.cz = this.cz - Math.max(1, VoxelRaycast.r);
      return enabled2;
   }

   public void g() {
      this.a_recovered3.clear();
      this.a_recovered1.clear();
      this.a_recovered5 = null;
      this.a_recovered2 = null;
      this.cq = Integer.MIN_VALUE;
   }

   private boolean a(
      ClientLevel world4,
      VisibilityCache.Entry entry4,
      long time7,
      double amount29,
      double amount30,
      double amount31,
      double amount32,
      double amount33,
      double amount34,
      double amount35,
      double amount36,
      double amount37
   ) {
      entry4.y = time7;
      double amount38 = (amount32 + amount35) * 0.5;
      double amount39 = (amount33 + amount36) * 0.5;
      double amount40 = (amount34 + amount37) * 0.5;
      boolean enabled3 = a(amount29 - entry4.f, amount30 - entry4.e, amount31 - entry4.p) < 0.010000000000000002
         && a(amount38 - entry4.a, amount39 - entry4.q, amount40 - entry4.r) < 0.010000000000000002;
      if (!enabled3 || (entry4.cn ? entry4.uu != this.lg || time7 - entry4.bv >= 1000000000L : time7 - entry4.bv >= 500000000L)) {
         if (this.cz <= 0) {
            return false;
         }

         if (this.a_recovered5 != world4) {
            this.a_recovered5 = world4;
            this.a_recovered2 = null;
            this.cq = Integer.MIN_VALUE;
         }

         int value18 = this.a(amount29, amount30, amount31, amount32, amount33, amount34, amount35, amount36, amount37);
         this.fy++;
         if (value18 == 2) {
            return false;
         }

         entry4.cn = value18 == 1;
         entry4.f = amount29;
         entry4.e = amount30;
         entry4.p = amount31;
         entry4.a = amount38;
         entry4.q = amount39;
         entry4.r = amount40;
         entry4.bv = time7;
         entry4.uu = this.lg;
         if (entry4.cn) {
            this.sd++;
         }

         return entry4.cn;
      } else {
         if (entry4.cn) {
            this.sd++;
         }

         return entry4.cn;
      }
   }

   private static final class Entry {
      double a;
      boolean cn;
      double q;
      double f;
      long y;
      int uu;
      long bv = -4611686018427387904L;
      double e;
      double r;
      double p;
   }
}
