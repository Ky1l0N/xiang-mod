package com.dfzhb.xiang.client;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The JEI page that mimics the reference image:
 *
 * <pre>
 *            聊天框里发 我是萝莉控
 *              自动获取创造ME元件
 *                                      [Creative ME cell icon]
 * </pre>
 */
@SuppressWarnings("removal")
public final class CreativeMeCellRecipeCategory extends AbstractRecipeCategory<CreativeMeCellRecipe> {
    public static final int WIDTH = 320;
    public static final int HEIGHT = 126;

    // The reference image is a 320x126 design rendered at 2x. The frame is
    // deliberately drawn like a twice-sized vanilla slot around a regular
    // 16x16 item, matching the screenshot's oversized icon frame.
    private static final int SLOT_FRAME_X = 270;
    private static final int SLOT_FRAME_Y = 84;
    private static final int SLOT_FRAME_SIZE = 38;
    private static final int SLOT_ITEM_X = SLOT_FRAME_X + 11;
    private static final int SLOT_ITEM_Y = SLOT_FRAME_Y + 11;

    // These are in unscaled font coordinates; drawCenteredLine applies FONT_SCALE.
    private static final int LINE_1_Y = 24;
    private static final int LINE_2_Y = 37;
    private static final float FONT_SCALE = 1.75F;
    private static final int TEXT_COLOR = 0x343642;

    private final IDrawable background;

    public CreativeMeCellRecipeCategory(IGuiHelper guiHelper) {
        super(XiangJeiPlugin.RECIPE_TYPE,
                Component.translatable("jei.xiang.creative_cell.title"),
                guiHelper.createDrawableItemStack(iconStack()),
                WIDTH,
                HEIGHT);
        this.background = new PanelBackground();
    }

    private static ItemStack iconStack() {
        ItemStack cell = CreativeMeCellRecipe.creativeCell();
        return cell.isEmpty() ? new ItemStack(Items.COCOA_BEANS) : cell;
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    /**
     * The panel supplies its own bevel, so JEI should not add its generic
     * recipe border on top.
     */
    @Override
    public boolean needsRecipeBorder() {
        return false;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CreativeMeCellRecipe recipe, IFocusGroup focuses) {
        // Making the cell an OUTPUT ingredient is what links this page to the
        // Creative ME Storage Cell when the player presses R on that item in JEI.
        builder.addOutputSlot(SLOT_ITEM_X, SLOT_ITEM_Y)
                .addItemStack(recipe.cell());
    }

    @Override
    public void draw(CreativeMeCellRecipe recipe,
                     IRecipeSlotsView recipeSlotsView,
                     GuiGraphics graphics,
                     double mouseX,
                     double mouseY) {
        Font font = Minecraft.getInstance().font;
        drawCenteredLine(graphics, font, Component.translatable("jei.xiang.creative_cell.line1").getString(), LINE_1_Y);
        drawCenteredLine(graphics, font, Component.translatable("jei.xiang.creative_cell.line2").getString(), LINE_2_Y);
    }

    private static void drawCenteredLine(GuiGraphics graphics, Font font, String text, int y) {
        // Enlarge the normal Minecraft font to 175%. The reference image's
        // panel is 320x126 at 2x; the Chinese line widths in that image map to
        // roughly this scale while the item icon stays 16x16.
        // Work in the scaled pose's local coordinates so the text ends up
        // centered at WIDTH / 2 regardless of FONT_SCALE.
        float x = WIDTH / (2.0F * FONT_SCALE) - font.width(text) / 2.0F;
        graphics.pose().pushPose();
        graphics.pose().scale(FONT_SCALE, FONT_SCALE, 1.0F);
        graphics.drawString(font, text, Math.round(x), y, TEXT_COLOR, false);
        graphics.pose().popPose();
    }

    private static final class PanelBackground implements IDrawable {
        @Override
        public int getWidth() {
            return WIDTH;
        }

        @Override
        public int getHeight() {
            return HEIGHT;
        }

        @Override
        public void draw(GuiGraphics graphics, int x, int y) {
            // Colors sampled from the reference image.
            graphics.fill(x, y, x + WIDTH, y + HEIGHT, 0xFF747783);
            graphics.fill(x + 1, y + 1, x + WIDTH - 1, y + HEIGHT - 1, 0xFFF7F7FA);
            graphics.fill(x + 2, y + 2, x + WIDTH - 2, y + HEIGHT - 2, 0xFFD8DAE2);

            drawSlotFrame(graphics, x + SLOT_FRAME_X, y + SLOT_FRAME_Y);
        }

        /**
         * A 19x19-equivalent vanilla-style slot frame scaled up 2x, with the
         * actual 16x16 item left at normal size in its center.
         */
        private static void drawSlotFrame(GuiGraphics graphics, int x, int y) {
            int size = SLOT_FRAME_SIZE;
            graphics.fill(x, y, x + size, y + size, 0xFF373737);
            graphics.fill(x + 2, y + 2, x + size - 2, y + size - 2, 0xFFFFFFFF);
            graphics.fill(x + 2, y + 2, x + size - 4, y + size - 4, 0xFF8B8B8B);
            // The original slot art has a light inner corner; these two
            // single-pixel accents make the enlarged frame feel less flat.
            graphics.fill(x + 2, y + size - 4, x + 4, y + size - 2, 0xFF8B8B8B);
            graphics.fill(x + size - 4, y + 2, x + size - 2, y + 4, 0xFFFFFFFF);
        }
    }
}
