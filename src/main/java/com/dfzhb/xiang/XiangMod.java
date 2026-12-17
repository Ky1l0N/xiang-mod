package com.dfzhb.xiang;

import net.neoforged.fml.common.Mod;

/**
 * Entry point for the Xiang mod.
 *
 * <p>The mod itself has no blocks or items. Its behavior lives in
 * {@link ChatRewardHandler} (server-side chat trigger) and the client-side
 * JEI plugin.</p>
 */
@Mod(XiangMod.MOD_ID)
public final class XiangMod {
    public static final String MOD_ID = "xiang";

    public XiangMod() {
    }
}
