package daamky.ua.access;

/**
 * Duck-typed accessor implemented on {@code LivingEntityRenderState} so the
 * cosmetic renderer can look up equipment by the rendered player's name
 * instead of only drawing cosmetics for the local player.
 */
public interface CosmeticRenderStateAccessor {
    void daamky$setCosmeticOwner(String playerName);

    String daamky$getCosmeticOwner();
}
