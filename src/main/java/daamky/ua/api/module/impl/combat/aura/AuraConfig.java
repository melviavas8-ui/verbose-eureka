package daamky.ua.api.module.impl.combat.aura;

import java.util.Set;
import daamky.ua.api.module.impl.combat.AuraModule;
import daamky.ua.utils.string.chat.ChatMessage;

public final class AuraConfig {
    private AuraConfig() {}

    public static void applySpookyTime(AuraModule a) {
        a.mode.setValue("FunTime New");
        a.attackRange.setValue(3.1);
        a.lookRange.setValue(0.9);
        a.keepTargetRange.setValue(4.4);
        a.targetType.setValue(Set.of("Players", "Mobs", "Animals", "Naked Players"));
        a.targetPriority.setValue("Distance");
        a.options.setValue(Set.of("Pause While Using", "Release Shield"));
        a.moveFix.setValue("Target");
        a.onlyCriticals.setValue(true);
        a.smartCriticals.setValue(true);
        a.criticalBalance.setValue(false);
        a.hitMoment.setValue("Legit");
        a.randomFallMin.setValue(0.0);
        a.randomFallMax.setValue(0.25);
        a.staticFall.setValue(0.0);
        a.maxDamage.setValue(false);
        a.legitfov.setValue(true);
        ChatMessage.brandmessage("Applied SpookyTime Preset");
    }

    public static void applyFunTime(AuraModule a) {
        applyFunTimeSettings(a, "FunTime New");
        ChatMessage.brandmessage("Applied FunTime Preset");
    }

    public static void applySpaceTimes(AuraModule a) {
        applyFunTimeSettings(a, "HolyWorld New");
        ChatMessage.brandmessage("Applied SpaceTimes Preset");
    }

    public static void applyHolyWorld(AuraModule a) {
        applyFunTimeSettings(a, "HolyWorld New");
        ChatMessage.brandmessage("Applied HolyWorld Preset");
    }

    private static void applyFunTimeSettings(AuraModule a, String rotation) {
        a.mode.setValue(rotation);
        a.attackRange.setValue(3.1);
        a.lookRange.setValue(0.9);
        a.keepTargetRange.setValue(4.4);
        a.targetType.setValue(Set.of("Players", "Mobs", "Naked Players"));
        a.targetPriority.setValue("Distance");
        a.options.setValue(Set.of("Pause While Using", "Release Shield"));
        a.moveFix.setValue("Free");
        a.onlyCriticals.setValue(true);
        a.smartCriticals.setValue(true);
        a.criticalBalance.setValue(false);
        a.hitMoment.setValue("Legit");
        a.randomFallMin.setValue(0.0);
        a.randomFallMax.setValue(0.25);
        a.staticFall.setValue(0.0);
        a.maxDamage.setValue(false);
        a.legitfov.setValue(true);
    }

    public static void applyReallyWorld(AuraModule a) {
        a.mode.setValue("ReallyWorld");
        a.attackRange.setValue(3.1);
        a.lookRange.setValue(1.2);
        a.keepTargetRange.setValue(4.8);
        a.targetType.setValue(Set.of("Players", "Mobs", "Animals", "Naked Players"));
        a.targetPriority.setValue("Distance");
        a.options.setValue(Set.of("Pause While Using", "Release Shield"));
        a.moveFix.setValue("Chase");
        a.onlyCriticals.setValue(true);
        a.smartCriticals.setValue(false);
        a.criticalBalance.setValue(false);
        a.hitMoment.setValue("Static");
        a.randomFallMin.setValue(0.0);
        a.randomFallMax.setValue(0.25);
        a.staticFall.setValue(0.0);
        a.maxDamage.setValue(false);
        a.legitfov.setValue(true);
        ChatMessage.brandmessage("Applied ReallyWorld Preset");
    }

    public static void applyHypeMC(AuraModule a) {
        a.mode.setValue("ReallyWorld");
        a.attackRange.setValue(3.1);
        a.lookRange.setValue(0.9);
        a.keepTargetRange.setValue(4.4);
        a.targetType.setValue(Set.of("Players", "Mobs", "Animals", "Naked Players"));
        a.targetPriority.setValue("Distance");
        a.options.setValue(Set.of("Pause While Using", "Release Shield"));
        a.moveFix.setValue("Free");
        a.onlyCriticals.setValue(true);
        a.smartCriticals.setValue(true);
        a.criticalBalance.setValue(false);
        a.hitMoment.setValue("Legit");
        a.randomFallMin.setValue(0.0);
        a.randomFallMax.setValue(0.25);
        a.staticFall.setValue(0.0);
        a.maxDamage.setValue(false);
        a.legitfov.setValue(true);
        ChatMessage.brandmessage("Applied HypeMC Preset");
    }
}