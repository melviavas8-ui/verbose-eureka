package daamky.ua.api.module.impl.movement;

import daamky.ua.api.module.BasicModule;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpearItem;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.util.Hand;

@Module(name = "SpearSpeed", category = ModuleCategory.MOVEMENT, description = "Автоматически использует копье с чарами 'Рывок' для ускорения по бинду.")
public class SpearSpeed extends BasicModule {

    private final MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onEnable() {
        // Модуль активируется по бинду (как ClickPearl)
        // В большинстве базовых классов это уже обрабатывается.
        // Если нет, можно добавить обработку нажатия клавиши в методе onTick.
    }

    @Override
    public void onTick() {
        // Проверяем, что игрок в мире и модуль включен
        if (mc.player == null || mc.world == null || !this.isEnabled()) return;

        // Ищем копье с чарами "Рывок" (Lunge) в инвентаре
        ItemStack spear = findSpearWithLunge();
        if (spear == null) return;

        // Экипируем копье в руку (если оно не там)
        equipSpear(spear);

        // Используем копье левым кликом (атака/удар)
        useSpearLeftClick();
    }

    /**
     * Ищет копье с чарами Lunge в инвентаре (хотбар или основной инвентарь).
     */
    private ItemStack findSpearWithLunge() {
        // Проверяем хотбар (слоты 0-8)
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (isValidSpear(stack)) {
                return stack;
            }
        }
        // Проверяем основной инвентарь (слоты 9-35)
        for (int i = 9; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (isValidSpear(stack)) {
                return stack;
            }
        }
        return null;
    }

    private boolean isValidSpear(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        // Проверяем, что это копье (в зависимости от мода, класс может быть SpearItem)
        if (!(stack.getItem() instanceof SpearItem)) return false;
        // Проверяем наличие чаракта "Рывок" (Lunge)
        return EnchantmentHelper.getLevel(Enchantments.LUNGE, stack) > 0;
    }

    /**
     * Экипирует копье в основную руку.
     */
    private void equipSpear(ItemStack spear) {
        // Если копье уже в руке, ничего не делаем
        if (mc.player.getMainHandStack() == spear) return;

        // Ищем слот с копьем и переключаемся на него
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i) == spear) {
                mc.player.getInventory().selectedSlot = i;
                return;
            }
        }
        // Если копье в основном инвентаре, его нужно переместить в хотбар.
        // Для простоты можно использовать своп (например, через mc.interactionManager)
        // или просто пропустить, если копье не в хотбаре.
    }

    /**
     * Эмулирует левый клик (удар) для использования копья.
     */
    private void useSpearLeftClick() {
        // Левый клик по копью вызывает "удар" (jab), который толкает игрока вперед
        // при наличии чаракта Lunge.
        if (mc.interactionManager != null) {
            // Атакуем пустоту или используем предмет
            mc.interactionManager.attackEntity(mc.player, null); // В некоторых версиях просто вызывается атака
            // Или можно использовать: mc.doAttack();
        }
        // Альтернатива: вызвать метод использования предмета левой рукой
        // mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
    }
}