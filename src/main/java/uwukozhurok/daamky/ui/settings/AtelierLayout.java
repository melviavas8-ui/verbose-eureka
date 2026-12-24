package uwukozhurok.daamky.ui.settings;

import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.Layout;

/** The main row owns its available space; the module list never dictates the window height. */
final class AtelierLayout implements Layout {
   private final Element navigation;
   private final Element content;
   private final Element character;

   AtelierLayout(Element navigation, Element content, Element character) {
      this.navigation = navigation;
      this.content = content;
      this.character = character;
   }

   record Geometry(float navigationWidth, float gap, float contentWidth, float characterWidth) {
   }

   static Geometry geometry(float width, float height) {
      width = Math.max(0.0F, width);
      // Keep readable category labels on desktop; fall back to an icon rail on narrow windows.
      float navigationWidth = width >= 930.0F ? 214.0F : 66.0F;
      navigationWidth = Math.min(navigationWidth, width * 0.30F);
      float gap = Math.min(14.0F, Math.max(0.0F, (width - navigationWidth) * 0.05F));
      // The character preview is optional decoration. Leave at least two normal card columns
      // before allocating space to it, and suppress it entirely on a short window.
      float remaining = Math.max(0.0F, width - navigationWidth - gap);
      float characterWidth = width >= 1200.0F && height >= 340.0F
         ? Math.min(280.0F, width * 0.17F) : 0.0F;
      if (characterWidth > 0.0F && remaining - characterWidth - gap < 750.0F) {
         characterWidth = 0.0F;
      }
      float contentWidth = Math.max(0.0F, remaining - characterWidth - (characterWidth > 0.0F ? gap : 0.0F));
      return new Geometry(navigationWidth, gap, contentWidth, characterWidth);
   }

   @Override
   public void a(Element element, float width, float height, float[] values) {
      // The parent FlexLayout supplies the remaining space between the header and footer.
      // Avoid measuring every module here and then measuring again for the actual width.
      values[0] = 0.0F;
      values[1] = 0.0F;
   }

   @Override
   public void a_method44(Element element, float x, float y, float width, float height) {
      Geometry geometry = geometry(width, height);
      this.navigation.c(x, y, geometry.navigationWidth(), height);
      float contentX = x + geometry.navigationWidth() + geometry.gap();
      this.content.c(contentX, y, geometry.contentWidth(), height);
      boolean showCharacter = geometry.characterWidth() > 0.0F;
      this.character.a(showCharacter);
      if (showCharacter) {
         this.character.c(contentX + geometry.contentWidth() + geometry.gap(), y, geometry.characterWidth(), height);
      }
   }
}
