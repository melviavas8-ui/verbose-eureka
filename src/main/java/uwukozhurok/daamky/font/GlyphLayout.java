package uwukozhurok.daamky.font;

import java.util.TreeSet;

final class GlyphLayout {
   static final int[] bh = b();

   private static void a(TreeSet<Integer> treeSet, int value, int value2) {
      for (int index = value; index <= value2; index++) {
         treeSet.add(index);
      }
   }

   private static int[] b() {
      TreeSet<Integer> treeSet2 = new TreeSet();
      a(treeSet2, 32, 126);
      a(treeSet2, 160, 255);
      a(treeSet2, 1024, 1119);
      int[] values = new int[]{
         1168,
         1169,
         1170,
         1171,
         1178,
         1179,
         1186,
         1187,
         1198,
         1199,
         1200,
         1201,
         1210,
         1211,
         1240,
         1241,
         1256,
         1257,
         8211,
         8212,
         8216,
         8217,
         8218,
         8220,
         8221,
         8222,
         8226,
         8230,
         8242,
         8243,
         8249,
         8250,
         8470,
         8239,
         8381,
         8364,
         8376,
         8372,
         8592,
         8593,
         8594,
         8595,
         8722,
         8804,
         8805,
         8776,
         8734,
         10003,
         9733
      };

      for (int value3 : values) {
         treeSet2.add(value3);
      }

      return treeSet2.stream().mapToInt(Integer::intValue).toArray();
   }

   private GlyphLayout() {
   }
}
