package uwukozhurok.daamky.core;

public enum FeatureCategory {
   COMBAT("Combat"),
   MOVEMENT("Movement"),
   RENDER("Render"),
   PLAYER("Player"),
   MISC("Misc"),
   HVH("HvH"),
   COSMETICS("Cosmetics"),
   SETTINGS("Settings");

   public final String ft;

   FeatureCategory(String text) {
      this.ft = text;
   }
}
