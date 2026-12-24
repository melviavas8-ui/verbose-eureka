package uwukozhurok.daamky.config;

import com.google.gson.JsonElement;
import java.util.function.BooleanSupplier;
import uwukozhurok.daamky.loader.internal.LoaderConstantBootstrap;

public abstract class Setting<T> {
   ConfigManager a;
   public final String ce;
   public final T b_recovered1;
   private BooleanSupplier b_recovered2 = () -> true;

   public boolean bq() {
      return this.b_recovered2.getAsBoolean();
   }

   public Setting a(BooleanSupplier booleanSupplier) {
      this.b_recovered2 = booleanSupplier;
      return this;
   }

   public boolean bh() {
      return (this.a.a_method107(this));
   }

   public void a_method80(Object result) {
      this.a.b(this, result);
   }

   public void fg() {
      this.a.b(this, this.b_recovered1);
   }

   protected abstract T a_method81(Object result2);

   protected Setting(String text, T result3) {
      this.ce = text;
      this.b_recovered1 = result3;
   }

   public T a() {
      return (T)this.a.b(this);
   }

   protected abstract T a_method260(JsonElement jsonElement);

   protected abstract JsonElement a_method82(T result4);
}
