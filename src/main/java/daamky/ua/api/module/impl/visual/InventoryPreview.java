package daamky.ua.api.module.impl.visual;

import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.settings.impl.BooleanSetting;
import daamky.ua.api.theme.ClientTheme;
import daamky.ua.api.theme.ThemeManager;
import java.util.Optional;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.ShulkerBoxBlock;

/** A client-side preview of a shulker's actual, synchronized container component. */
public final class InventoryPreview extends Module {
   private static final int COLUMNS = 9;
   private static final int ROWS = 3;
   private static final int CAPACITY = COLUMNS * ROWS;
   private static InventoryPreview instance;
   private static boolean tooltipRegistered;
   private ItemContainerContents cachedContents;
   private PreviewData cachedPreview;
   private final BooleanSetting showEmpty = this.register(new BooleanSetting("Show Empty", "Show the grid for empty shulker boxes.", true));

   public InventoryPreview() {
      super("Inventory Preview", "Shows shulker contents in a themed inventory tooltip.", ModuleCategory.VISUAL);
      if (!tooltipRegistered) {
         TooltipComponentCallback.EVENT.register(data -> data instanceof PreviewData preview ? new PreviewComponent(preview) : null);
         tooltipRegistered = true;
      }
      instance = this;
   }

   public static Optional<TooltipComponent> tooltipFor(ItemStack stack) {
      InventoryPreview module = instance;
      if (module == null || !module.isEnabled() || stack.isEmpty()
         || !(stack.getItem() instanceof BlockItem blockItem)
         || !(blockItem.getBlock() instanceof ShulkerBoxBlock)) {
         return Optional.empty();
      }
      TooltipDisplay display = stack.get(DataComponents.TOOLTIP_DISPLAY);
      if (display != null && (display.hideTooltip() || !display.shows(DataComponents.CONTAINER))) {
         return Optional.empty();
      }
      ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
      if (contents == null) {
         return Optional.empty();
      }
      if (module.cachedContents != contents || module.cachedPreview == null) {
         NonNullList<ItemStack> slots = NonNullList.withSize(CAPACITY, ItemStack.EMPTY);
         contents.copyInto(slots); // Preserve empty slots rather than packing the items together.
         int occupied = 0;
         for (ItemStack item : slots) {
            if (!item.isEmpty()) occupied++;
         }
         module.cachedContents = contents;
         module.cachedPreview = new PreviewData(slots, occupied);
      }
      if (module.cachedPreview.occupied() == 0 && !module.showEmpty.getValue()) return Optional.empty();
      return Optional.of(module.cachedPreview);
   }

   @Override
   protected void onDisable() {
      this.cachedContents = null;
      this.cachedPreview = null;
   }

   private record PreviewData(NonNullList<ItemStack> slots, int occupied) implements TooltipComponent {}

   private static final class PreviewComponent implements ClientTooltipComponent {
      private static final int PAD = 5;
      private static final int PITCH = 19;
      private static final int HEADER = 17;
      private static final int WIDTH = PAD * 2 + COLUMNS * PITCH;
      private static final int HEIGHT = HEADER + ROWS * PITCH + PAD;
      private final PreviewData data;

      private PreviewComponent(PreviewData data) {
         this.data = data;
      }

      @Override
      public int getHeight(Font font) {
         return HEIGHT + 3;
      }

      @Override
      public int getWidth(Font font) {
         return WIDTH;
      }

      @Override
      public void renderImage(Font font, int x, int y, int width, int height, GuiGraphics graphics) {
         ClientTheme theme = ThemeManager.current();
         int accent = theme.accent().getRGB();
         int surface = theme.surfaceDeep().getRGB();
         int slotFill = theme.surfaceDark().getRGB();
         int slotBorder = theme.surfaceBright().getRGB();
         int gridY = y + HEADER;

         // Chamfered panel with a slim theme accent. No blur or per-frame textures.
         graphics.fill(x + 2, y, x + WIDTH - 2, y + HEIGHT, surface);
         graphics.fill(x, y + 2, x + WIDTH, y + HEIGHT - 2, surface);
         graphics.fill(x + 3, y + 2, x + 5, y + 12, accent);
         graphics.drawString(font, "SHULKER", x + 9, y + 4, 0xFFF2F5FF, false);
         String counter = data.occupied() + "/" + CAPACITY;
         graphics.drawString(font, counter, x + WIDTH - PAD - font.width(counter), y + 4, theme.accentBright().getRGB(), false);
         graphics.fill(x + PAD, y + HEADER - 3, x + WIDTH - PAD, y + HEADER - 2, slotBorder);

         for (int i = 0; i < CAPACITY; i++) {
            int sx = x + PAD + (i % COLUMNS) * PITCH;
            int sy = gridY + (i / COLUMNS) * PITCH;
            graphics.fill(sx, sy, sx + 18, sy + 18, slotBorder);
            graphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, slotFill);
            ItemStack item = data.slots().get(i);
            if (!item.isEmpty()) {
               graphics.renderItem(item, sx + 1, sy + 1, i);
               graphics.renderItemDecorations(font, item, sx + 1, sy + 1);
            }
         }
      }
   }
}
