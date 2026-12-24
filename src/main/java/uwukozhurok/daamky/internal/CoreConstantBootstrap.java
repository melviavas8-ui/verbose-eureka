package uwukozhurok.daamky.internal;

import java.lang.invoke.CallSite;
import java.lang.invoke.ConstantCallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;

public final class CoreConstantBootstrap {
   public static int my = (int)(System.nanoTime() >>> 3) | 1;

   private CoreConstantBootstrap() {
   }

   public static Object el(Lookup lookup, String text, Class<?> class2, String text2, int value) {
      return gg(text2, value ^ text.hashCode() ^ lookup.lookupClass().getName().hashCode());
   }

   public static Object bu(Lookup lookup2, String text3, Class<?> class3, int value2, int value3) {
      return value2 ^ ef(value3 ^ text3.hashCode() ^ lookup2.lookupClass().getName().hashCode());
   }

   public static Object mp(Lookup lookup3, String text4, Class<?> class4, long time, int value4) {
      int value5 = value4 ^ text4.hashCode() ^ lookup3.lookupClass().getName().hashCode();
      return time ^ ((long)ef(value5) << 32 | ef(~value5) & 4294967295L);
   }

   public static CallSite wq(Lookup lookup4, String text5, MethodType methodType, int value6, String text6, String text7, int value7) throws ReflectiveOperationException {
      int value8 = value7 ^ lookup4.lookupClass().getName().hashCode();
      Class class5 = Class.forName(gg(text6, value8), false, lookup4.lookupClass().getClassLoader());
      String text8 = gg(text7, ~value8);
      MethodHandle methodHandle = value6 == 0 ? lookup4.findStatic(class5, text8, methodType) : lookup4.findVirtual(class5, text8, methodType.dropParameterTypes(0, 1));
      return new ConstantCallSite(methodHandle.asType(methodType));
   }

   static String gg(String text9, int value9) {
      int value10 = value9 ^ 373937687;
      char[] values = new char[text9.length()];

      for (int index = 0; index < values.length; index++) {
         value10 = value10 * -2019508635 + -2004215643;
         values[index] = (char)(text9.charAt(index) ^ value10 >>> 25);
      }

      return new String(values);
   }

   static int ef(int value11) {
      int value12 = (value11 ^ 373937687) * -2019508635 + -2004215643;
      return value12 ^ value12 >>> 15;
   }
}
