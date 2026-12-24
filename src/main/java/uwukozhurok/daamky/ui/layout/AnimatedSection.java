package uwukozhurok.daamky.ui.layout;

import uwukozhurok.daamky.core.ClientSettings;
import uwukozhurok.daamky.render.canvas.Canvas;

/** Lazily mounted, clipped and smoothly resized section. No spring or overshoot. */
public final class AnimatedSection extends Element {
   private final Element content;
   private final Runnable build;
   private final Runnable update;
   private boolean opened;
   private boolean mounted;
   private float progress;
   private float measuredWidth = -1.0F;

   public AnimatedSection(Element content, Runnable build, Runnable update, boolean initiallyOpen) {
      this.content = this.c(content);
      this.build = build;
      this.update = update;
      this.opened = initiallyOpen;
      this.progress = initiallyOpen ? 1.0F : 0.0F;
      if (initiallyOpen) mount();
      this.a(initiallyOpen);
   }

   private void mount() {
      if (!mounted) {
         build.run();
         mounted = true;
      }
   }

   public boolean isOpen() { return opened; }

   public float fraction() { return progress * progress * (3.0F - 2.0F * progress); }

   public void setOpen(boolean open) {
      opened = open;
      if (open) {
         mount();
         this.a(true);
      }
      if (ClientSettings.bc) {
         progress = open ? 1.0F : 0.0F;
         this.a(open);
         this.io();
      }
   }

   @Override
   public void p_method191(float dt) {
      if (!this.isVisible()) return;
      float next = ClientSettings.bc ? (opened ? 1.0F : 0.0F)
         : Math.max(0.0F, Math.min(1.0F, progress + (opened ? dt : -dt) / 0.18F));
      if (next != progress) {
         progress = next;
         this.io();
      }
      if (!opened && progress <= 0.0F) {
         this.a(false);
         return;
      }
      // Only mounted, visible settings have their dynamic visibility evaluated.
      update.run();
      super.p_method191(dt);
   }

   private void measureContent(float width) {
      if (measuredWidth != width || content.z()) {
         content.e(width, Float.POSITIVE_INFINITY);
         measuredWidth = width;
      }
   }

   @Override
   public void e(float width, float height) {
      measureContent(width);
      this.jm = this.cz = content.getMeasuredWidth();
      this.iy = this.me = content.ae() * fraction();
   }

   @Override
   public void c(float x, float y, float width, float height) {
      super.c(x, y, width, height);
      measureContent(width);
      content.c(x, y, width, content.ae());
   }

   @Override
   public boolean q() { return true; }

   @Override
   public void c(UiContext context) {
      if (!this.isVisible() || bounds.mj <= 0.5F) return;
      float unit = context.gr;
      Canvas canvas = context.a;
      // Avoid drawing controls outside the animated height, including during a close.
      canvas.b(bounds.tx * unit, bounds.nt * unit, bounds.qu * unit, bounds.mj * unit);
      float oldBottom = context.ev;
      float oldTop = context.ha;
      float oldAlpha = Canvas.sa;
      context.ha = Math.max(oldTop, bounds.nt);
      context.ev = Math.min(oldBottom, bounds.nt + bounds.mj);
      Canvas.sa = oldAlpha * fraction();
      try {
         content.c(context);
      } finally {
         Canvas.sa = oldAlpha;
         context.ha = oldTop;
         context.ev = oldBottom;
         canvas.bm();
      }
   }
}
