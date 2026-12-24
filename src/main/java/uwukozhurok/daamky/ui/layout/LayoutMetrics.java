package uwukozhurok.daamky.ui.layout;

public final class LayoutMetrics {
   public float sr;
   public float po;
   public int hz;
   public float u;
   public float eq;
   public int ey;
   public float qj;
   public float bm;

   public boolean ai() {
      return (this.hz & 4) != 0;
   }

   public boolean k() {
      return (this.hz & 2) != 0;
   }

   public boolean bg() {
      return (this.hz & 1) != 0;
   }
}
