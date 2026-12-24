package uwukozhurok.daamky.font;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

public final class TrueTypeReader {
   public final int nn;
   private final int xp;
   public final int ut;
   public final int uz;
   public final int dp;
   private final Map al = new HashMap();
   public final int ci;
   private final int cm;
   private final int ix;
   public final int uj;
   private final ByteBuffer a;
   private final int gf;
   private final int sy;
   public final int qu;
   private final List<int[]> g = new ArrayList();
   public final int cd;

   private int d_method153(String text) {
      Integer result = (Integer)this.al.get(text);
      if (result == null) {
         throw new IllegalArgumentException("font has no '" + text + "' table");
      } else {
         return result;
      }
   }

   public int a_method155(int value) {
      if (this.xp == 0) {
         return 0;
      }

      int value2 = Math.min(value, this.xp - 1);
      return this.b(this.ix + 4 * value2);
   }

   private int b(int value3, int value4) {
      return (value4 & 4) == 0 ? 0 : this.e(value3 + 2 * Integer.bitCount(value4 & 3));
   }

   private int b(int value5) {
      return this.a.getShort(value5) & 65535;
   }

   public boolean d_method154(String text2) {
      return this.al.containsKey(text2);
   }

   private int u(int value6) {
      int value7 = this.b(this.gf + 6);
      int value8 = this.gf + 14;
      int value9 = value8 + value7 + 2;
      int value10 = value9 + value7;
      int value11 = value10 + value7;
      int value12 = 0;
      int value13 = value7 / 2 - 1;

      while (value12 < value13) {
         int value14 = value12 + value13 >>> 1;
         if (this.b(value8 + 2 * value14) < value6) {
            value12 = value14 + 1;
         } else {
            value13 = value14;
         }
      }

      int value15 = this.b(value9 + 2 * value12);
      if (value6 >= value15 && value6 <= this.b(value8 + 2 * value12)) {
         int value16 = this.e(value10 + 2 * value12);
         int value17 = this.b(value11 + 2 * value12);
         if (value17 == 0) {
            return value6 + value16 & 65535;
         }

         int value18 = this.b(value11 + 2 * value12 + value17 + 2 * (value6 - value15));
         return value18 == 0 ? 0 : value18 + value16 & 65535;
      } else {
         return 0;
      }
   }

   private int l(int value19) {
      if (this.b(value19) != 0) {
         return -1;
      }

      int value20 = this.b(value19 + 2);
      int value21 = value19 + 4;

      for (int index = 0; index < value20; index++) {
         int value22 = this.b(value21 + 2);
         int value23 = this.b(value21 + 4);
         if (value23 >> 8 == 0 && (value23 & 1) != 0 && (value23 & 4) == 0) {
            return value21;
         }

         value21 += value22;
      }

      return -1;
   }

   private int[] a_method156(int value24) {
      int value25 = this.b(value24 + 2);
      int value26 = -1;
      int value27 = -1;
      byte value28 = 0;

      for (int index2 = 0; index2 < value25; index2++) {
         int value29 = value24 + 4 + 8 * index2;
         int value30 = this.b(value29);
         int value31 = this.b(value29 + 2);
         int value32 = value24 + this.a.getInt(value29 + 4);
         int value33 = this.b(value32);
         byte value34 = 0;
         if (value33 != 12 || (value30 != 3 || value31 != 10) && value30 != 0) {
            if (value33 == 4 && value30 == 3 && value31 == 1) {
               value34 = 4;
            } else if (value33 == 4 && value30 == 0) {
               value34 = 3;
            }
         } else {
            value34 = 5;
         }

         if (value34 > value28) {
            value28 = value34;
            value26 = value32;
            value27 = value33;
         }
      }

      return new int[]{value26, value27};
   }

   private int a(int[] values, int value35, int value36) {
      for (int value37 : values) {
         int value38 = this.b(value37);
         int value39 = this.d(value37 + this.b(value37 + 2), value35);
         if (value39 >= 0) {
            int value40 = this.b(value37 + 4);
            int value41 = this.b(value37 + 6);
            int value42 = 2 * Integer.bitCount(value40 & 0xFF);
            int value43 = 2 * Integer.bitCount(value41 & 0xFF);
            if (value38 == 1) {
               if (value39 < this.b(value37 + 8)) {
                  int value44 = value37 + this.b(value37 + 10 + 2 * value39);
                  int value45 = 2 + value42 + value43;
                  int value46 = 0;
                  int value47 = this.b(value44) - 1;

                  while (value46 <= value47) {
                     int value48 = value46 + value47 >>> 1;
                     int value49 = this.b(value44 + 2 + value48 * value45);
                     if (value49 < value36) {
                        value46 = value48 + 1;
                     } else {
                        if (value49 <= value36) {
                           return this.b(value44 + 2 + value48 * value45 + 2, value40);
                        }

                        value47 = value48 - 1;
                     }
                  }
               }
            } else if (value38 == 2) {
               int value50 = this.g(value37 + this.b(value37 + 8), value35);
               int value51 = this.g(value37 + this.b(value37 + 10), value36);
               int value52 = this.b(value37 + 12);
               int value53 = this.b(value37 + 14);
               if (value50 < value52 && value51 < value53) {
                  return this.b(value37 + 16 + (value50 * value53 + value51) * (value42 + value43), value40);
               }
            }
         }
      }

      return 0;
   }

   public int e(int value54, int value55) {
      if (this.g.isEmpty()) {
         return this.sy >= 0 ? this.a(value54, value55) : 0;
      }

      int value56 = 0;

      for (int[] values2 : this.g) {
         value56 += this.a(values2, value54, value55);
      }

      return value56;
   }

   private int a(int value57, int value58) {
      int value59 = this.b(this.sy + 6);
      int value60 = this.sy + 14;
      int value61 = value57 << 16 | value58;
      int value62 = 0;
      int value63 = value59 - 1;

      while (value62 <= value63) {
         int value64 = value62 + value63 >>> 1;
         int value65 = value60 + 6 * value64;
         int value66 = this.b(value65) << 16 | this.b(value65 + 2);
         if (Integer.compareUnsigned(value66, value61) < 0) {
            value62 = value64 + 1;
         } else {
            if (Integer.compareUnsigned(value66, value61) <= 0) {
               return this.e(value65 + 4);
            }

            value63 = value64 - 1;
         }
      }

      return 0;
   }

   private void ad(int value67) {
      int value68 = value67 + this.b(value67 + 6);
      int value69 = value67 + this.b(value67 + 8);
      TreeSet<Integer> treeSet = new TreeSet();
      int value70 = this.b(value68);

      for (int index3 = 0; index3 < value70; index3++) {
         int value71 = value68 + 2 + 6 * index3;
         if (this.a.getInt(value71) == 1801810542) {
            int value72 = value68 + this.b(value71 + 4);
            int value73 = this.b(value72 + 2);

            for (int index4 = 0; index4 < value73; index4++) {
               treeSet.add(this.b(value72 + 4 + 2 * index4));
            }
         }
      }

      int value74 = this.b(value69);

      for (int value75 : treeSet) {
         if (value75 < value74) {
            int value76 = value69 + this.b(value69 + 2 + 2 * value75);
            int value77 = this.b(value76);
            int value78 = this.b(value76 + 4);
            ArrayList<Integer> items = new ArrayList();

            for (int index5 = 0; index5 < value78; index5++) {
               int value79 = value76 + this.b(value76 + 6 + 2 * index5);
               int value80 = value77;
               if (value77 == 9) {
                  value80 = this.b(value79 + 2);
                  value79 += this.a.getInt(value79 + 4);
               }

               if (value80 == 2) {
                  items.add(value79);
               }
            }

            if (!items.isEmpty()) {
               this.g.add(items.stream().mapToInt(Integer::intValue).toArray());
            }
         }
      }
   }

   private int e(int value81) {
      return this.a.getShort(value81);
   }

   public boolean bk() {
      return !this.g.isEmpty() || this.sy >= 0;
   }

   private int d(int value82, int value83) {
      int value84 = this.b(value82);
      int value85 = this.b(value82 + 2);
      if (value84 == 1) {
         int value86 = 0;
         int value87 = value85 - 1;

         while (value86 <= value87) {
            int value88 = value86 + value87 >>> 1;
            int value89 = this.b(value82 + 4 + 2 * value88);
            if (value89 < value83) {
               value86 = value88 + 1;
            } else {
               if (value89 <= value83) {
                  return value88;
               }

               value87 = value88 - 1;
            }
         }
      } else if (value84 == 2) {
         int value90 = 0;
         int value91 = value85 - 1;

         while (value90 <= value91) {
            int value92 = value90 + value91 >>> 1;
            int value93 = value82 + 4 + 6 * value92;
            if (value83 < this.b(value93)) {
               value91 = value92 - 1;
            } else {
               if (value83 <= this.b(value93 + 2)) {
                  return this.b(value93 + 4) + value83 - this.b(value93);
               }

               value90 = value92 + 1;
            }
         }
      }

      return -1;
   }

   private int o(int value94) {
      int int2 = this.a.getInt(this.gf + 12);
      int value95 = 0;
      int value96 = int2 - 1;

      while (value95 <= value96) {
         int value97 = value95 + value96 >>> 1;
         int value98 = this.gf + 16 + 12 * value97;
         int int3 = this.a.getInt(value98);
         int int4 = this.a.getInt(value98 + 4);
         if (value94 < int3) {
            value96 = value97 - 1;
         } else {
            if (value94 <= int4) {
               return this.a.getInt(value98 + 8) + (value94 - int3);
            }

            value95 = value97 + 1;
         }
      }

      return 0;
   }

   private int g(int value99, int value100) {
      int value101 = this.b(value99);
      if (value101 == 1) {
         int value102 = this.b(value99 + 2);
         int value103 = this.b(value99 + 4);
         return value100 >= value102 && value100 < value102 + value103 ? this.b(value99 + 6 + 2 * (value100 - value102)) : 0;
      }

      if (value101 == 2) {
         int value104 = 0;
         int value105 = this.b(value99 + 2) - 1;

         while (value104 <= value105) {
            int value106 = value104 + value105 >>> 1;
            int value107 = value99 + 4 + 6 * value106;
            if (value100 < this.b(value107)) {
               value105 = value106 - 1;
            } else {
               if (value100 <= this.b(value107 + 2)) {
                  return this.b(value107 + 4);
               }

               value104 = value106 + 1;
            }
         }
      }

      return 0;
   }

   public int s(int value108) {
      if (this.gf < 0) {
         return 0;
      } else {
         return this.cm == 12 ? this.o(value108) : (value108 <= 65535 ? this.u(value108) : 0);
      }
   }

   public TrueTypeReader(byte[] values3) {
      this.a = ByteBuffer.wrap(values3).order(ByteOrder.BIG_ENDIAN);
      int value109 = this.b(4);

      for (int index6 = 0; index6 < value109; index6++) {
         int value110 = 12 + 16 * index6;
         String text3 = new String(new char[]{(char)this.a.get(value110), (char)this.a.get(value110 + 1), (char)this.a.get(value110 + 2), (char)this.a.get(value110 + 3)});
         this.al.put(text3, this.a.getInt(value110 + 8));
      }

      int value111 = this.d_method153("head");
      int value112 = this.d_method153("hhea");
      int value113 = this.d_method153("maxp");
      this.dp = this.b(value111 + 18);
      this.ci = this.b(value113 + 4);
      this.qu = this.e(value112 + 4);
      this.nn = this.e(value112 + 6);
      this.ut = this.e(value112 + 8);
      this.xp = this.b(value112 + 34);
      this.ix = this.d_method153("hmtx");
      Integer result2 = (Integer)this.al.get("OS/2");
      if (result2 != null) {
         int value114 = this.b(result2);
         this.uz = this.b(result2 + 4);
         this.cd = value114 >= 2 ? this.e(result2 + 86) : this.dp / 2;
         this.uj = value114 >= 2 ? this.e(result2 + 88) : this.dp * 7 / 10;
      } else {
         this.uz = 400;
         this.cd = this.dp / 2;
         this.uj = this.dp * 7 / 10;
      }

      int[] values4 = this.a_method156(this.d_method153("cmap"));
      this.gf = values4[0];
      this.cm = values4[1];
      Integer result3 = (Integer)this.al.get("GPOS");
      if (result3 != null) {
         this.ad(result3);
      }

      Integer result4 = (Integer)this.al.get("kern");
      this.sy = this.g.isEmpty() && result4 != null ? this.l(result4) : -1;
   }
}
