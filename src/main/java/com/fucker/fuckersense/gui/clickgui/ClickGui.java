package com.fucker.fuckersense.gui.clickgui;

import com.fucker.fuckersense.FuckerSense;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.FuckerFont;
import com.fucker.fuckersense.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ClickGui extends Screen {

    private final List<Panel> panels = new ArrayList<>();
    private Panel draggingPanel = null;
    private int dragX, dragY;
    private Module bindingModule = null;

    private static final int PANEL_WIDTH = 120;
    private static final int PANEL_HEADER_HEIGHT = 24;
    private static final int MODULE_HEIGHT = 18;
    private static final int SETTING_HEIGHT = 16;

    public enum Theme {
        NEVERLOSE("NeverLose", new Color(15, 15, 25, 240), new Color(255, 107, 138), new Color(74, 90, 240)),
        FATALITY("Fatality", new Color(10, 10, 10, 240), new Color(255, 0, 80), new Color(180, 0, 255)),
        ASTOLOFO("Astolfo", new Color(20, 20, 30, 240), new Color(255, 105, 180), new Color(147, 112, 219)),
        RISE("Rise", new Color(0, 0, 0, 200), new Color(0, 255, 255), new Color(255, 0, 255));

        public final String name;
        public final Color background;
        public final Color accent1;
        public final Color accent2;

        Theme(String name, Color background, Color accent1, Color accent2) {
            this.name = name;
            this.background = background;
            this.accent1 = accent1;
            this.accent2 = accent2;
        }
    }

    private static Theme currentTheme = Theme.NEVERLOSE;

    public static void setTheme(Theme theme) { currentTheme = theme; }
    public static Theme getTheme() { return currentTheme; }

    public ClickGui() {
        super(Text.literal("FuckerSense ClickGUI"));
        int x = 30, y = 30;
        for (Category category : Category.values()) {
            panels.add(new Panel(category, x, y, PANEL_WIDTH));
            x += PANEL_WIDTH + 15;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        RenderUtil.drawGlass(context, 0, 0, width, height, 0, new Color(5, 5, 10, 200));

        String title = "FuckerSense";
        int titleWidth = FuckerFont.getStringWidth(title, 1.6f);
        FuckerFont.drawGradientString(context, title, width / 2 - titleWidth / 2, 8, 
            currentTheme.accent1, currentTheme.accent2, 1.6f);

        String subtitle = "v" + FuckerSense.VERSION + " | " + currentTheme.name;
        FuckerFont.drawString(context, subtitle, width / 2 - FuckerFont.getStringWidth(subtitle, 0.7f) / 2, 28, 
            new Color(150, 150, 170), 0.7f);

        FuckerFont.drawString(context, "Press T to switch theme", 10, height - 15, 
            new Color(100, 100, 120), 0.6f);

        for (Panel panel : panels) {
            panel.render(context, mouseX, mouseY);
        }

        if (bindingModule != null) {
            String bindText = "Press key for " + bindingModule.getName() + "...";
            int bw = FuckerFont.getStringWidth(bindText, 1.0f);
            RenderUtil.drawRoundedRect(context, width/2 - bw/2 - 10, height/2 - 15, bw + 20, 30, 8, 
                new Color(0, 0, 0, 200));
            FuckerFont.drawString(context, bindText, width/2 - bw/2, height/2 - 6, 
                currentTheme.accent1, 1.0f);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (bindingModule != null) {
            bindingModule = null;
            return true;
        }
        for (Panel panel : panels) {
            if (panel.isHeaderHovered((int) mouseX, (int) mouseY)) {
                if (button == 0) {
                    draggingPanel = panel;
                    dragX = (int) (mouseX - panel.x);
                    dragY = (int) (mouseY - panel.y);
                } else if (button == 1) {
                    panel.expanded = !panel.expanded;
                }
                return true;
            }
            if (panel.mouseClicked((int) mouseX, (int) mouseY, button)) {
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingPanel = null;
        for (Panel panel : panels) {
            panel.mouseReleased((int) mouseX, (int) mouseY, button);
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingPanel != null && button == 0) {
            draggingPanel.x = (int) mouseX - dragX;
            draggingPanel.y = (int) mouseY - dragY;
        }
        for (Panel panel : panels) {
            panel.mouseDragged((int) mouseX, (int) mouseY);
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        for (Panel panel : panels) {
            if (panel.isHovered((int) mouseX, (int) mouseY)) {
                panel.scroll((int) verticalAmount);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (bindingModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                bindingModule.setKeyBind(-1);
            } else {
                bindingModule.setKeyBind(keyCode);
            }
            bindingModule = null;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            MinecraftClient.getInstance().setScreen(null);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_T) {
            Theme[] themes = Theme.values();
            int next = (currentTheme.ordinal() + 1) % themes.length;
            setTheme(themes[next]);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }

    private class Panel {
        Category category;
        int x, y, width;
        boolean expanded = true;
        int scrollOffset = 0, maxScroll = 0;
        Module expandedModule = null;
        boolean draggingSlider = false;
        Setting<?> draggedSetting = null;

        Panel(Category category, int x, int y, int width) {
            this.category = category;
            this.x = x;
            this.y = y;
            this.width = width;
        }

        void scroll(int amount) {
            scrollOffset = Math.max(0, Math.min(scrollOffset - amount * 20, maxScroll));
        }

        void render(DrawContext context, int mouseX, int mouseY) {
            int currentY = y;
            List<Module> modules = FuckerSense.INSTANCE.getModuleManager().getModulesByCategory(category);
            int contentHeight = modules.size() * MODULE_HEIGHT;
            if (expandedModule != null) {
                contentHeight += expandedModule.getSettings().size() * SETTING_HEIGHT + 4;
            }
            int panelHeight = PANEL_HEADER_HEIGHT + (expanded ? Math.min(contentHeight, 300) : 0);
            maxScroll = Math.max(0, contentHeight - 300);

            RenderUtil.drawGlass(context, x, currentY, width, panelHeight, 8, currentTheme.background);
            RenderUtil.drawGradientRect(context, x, currentY, width, 3, currentTheme.accent1, currentTheme.accent2);
            RenderUtil.drawRoundedRect(context, x, currentY, width, PANEL_HEADER_HEIGHT, 8, 
                new Color(category.getColor()));

            FuckerFont.drawString(context, category.getName(), x + 10, currentY + 7, Color.WHITE, 0.95f);
            FuckerFont.drawString(context, expanded ? "-" : "+", x + width - 18, currentY + 7, Color.WHITE, 0.9f);

            currentY += PANEL_HEADER_HEIGHT;

            if (expanded) {
                context.enableScissor(x, currentY, x + width, currentY + Math.min(contentHeight, 300));
                int renderY = currentY - scrollOffset;

                for (Module module : modules) {
                    if (module.isHidden()) continue;
                    if (renderY > currentY + 300) break;
                    if (renderY + MODULE_HEIGHT < currentY) {
                        renderY += MODULE_HEIGHT;
                        continue;
                    }

                    boolean hovered = isModuleHovered(mouseX, mouseY, renderY, currentY);
                    boolean enabled = module.isEnabled();

                    if (enabled) {
                        RenderUtil.drawGradientRect(context, x + 2, renderY, 3, MODULE_HEIGHT, 
                            currentTheme.accent1, currentTheme.accent2);
                    }
                    if (hovered) {
                        RenderUtil.drawRoundedRect(context, x + 2, renderY, width - 4, MODULE_HEIGHT, 4, 
                            new Color(60, 60, 80, 150));
                    }

                    Color textColor = enabled ? currentTheme.accent1 : new Color(180, 180, 200);
                    FuckerFont.drawString(context, module.getName(), x + 12, renderY + 5, textColor, 0.85f);

                    if (module.getKeyBind() != -1) {
                        String keyName = GLFW.glfwGetKeyName(module.getKeyBind(), 0);
                        if (keyName == null) keyName = "?";
                        FuckerFont.drawString(context, "[" + keyName.toUpperCase() + "]", x + width - 35, renderY + 5, 
                            new Color(100, 100, 120), 0.6f);
                    }

                    if (!module.getSettings().isEmpty()) {
                        String arrow = expandedModule == module ? "v" : ">";
                        FuckerFont.drawString(context, arrow, x + width - 14, renderY + 5, 
                            new Color(120, 120, 140), 0.7f);
                    }

                    renderY += MODULE_HEIGHT;

                    if (expandedModule == module) {
                        for (Setting<?> setting : module.getSettings()) {
                            if (!setting.isVisible()) continue;
                            if (renderY > currentY + 300) break;
                            if (renderY + SETTING_HEIGHT < currentY) {
                                renderY += SETTING_HEIGHT;
                                continue;
                            }

                            boolean settingHovered = isSettingHovered(mouseX, mouseY, renderY, currentY);
                            if (settingHovered) {
                                RenderUtil.drawRoundedRect(context, x + 6, renderY, width - 12, SETTING_HEIGHT, 3, 
                                    new Color(40, 40, 60, 180));
                            }

                            FuckerFont.drawString(context, setting.getName(), x + 14, renderY + 3, 
                                new Color(140, 140, 160), 0.75f);

                            if (setting.isBoolean()) {
                                boolean val = (Boolean) setting.getValue();
                                int toggleX = x + width - 28;
                                int toggleY = renderY + 3;
                                RenderUtil.drawRoundedRect(context, toggleX, toggleY, 20, 10, 5, 
                                    val ? currentTheme.accent1 : new Color(60, 60, 80));
                                RenderUtil.drawCircle(context, toggleX + (val ? 14 : 6), toggleY + 5, 4, Color.WHITE);
                            } else if (setting.isNumber()) {
                                Number val = (Number) setting.getValue();
                                Number min = (Number) setting.getMin();
                                Number max = (Number) setting.getMax();
                                if (min != null && max != null) {
                                    float pct = (val.floatValue() - min.floatValue()) / (max.floatValue() - min.floatValue());
                                    int barWidth = width - 50;
                                    RenderUtil.drawRoundedRect(context, x + 14, renderY + 10, barWidth, 4, 2, 
                                        new Color(40, 40, 60));
                                    RenderUtil.drawRoundedRect(context, x + 14, renderY + 10, (int)(barWidth * pct), 4, 2, 
                                        currentTheme.accent1);
                                    String valStr = String.format("%.1f", val.floatValue());
                                    FuckerFont.drawString(context, valStr, x + width - 32, renderY + 2, 
                                        currentTheme.accent2, 0.7f);
                                }
                            } else if (setting.isMode()) {
                                String val = String.valueOf(setting.getValue());
                                FuckerFont.drawString(context, val, x + width - 14 - FuckerFont.getStringWidth(val, 0.7f), 
                                    renderY + 3, currentTheme.accent2, 0.7f);
                            }
                            renderY += SETTING_HEIGHT;
                        }
                        renderY += 4;
                    }
                }
                context.disableScissor();

                if (maxScroll > 0) {
                    int scrollbarHeight = (300 * 300) / contentHeight;
                    int scrollbarY = currentY + (scrollOffset * 300) / contentHeight;
                    RenderUtil.drawRoundedRect(context, x + width - 4, scrollbarY, 3, scrollbarHeight, 2, 
                        new Color(80, 80, 100, 150));
                }
            }
            RenderUtil.drawRoundedRectOutline(context, x, y, width, panelHeight, 8, 
                new Color(category.getColor()), 1.0f);
        }

        boolean mouseClicked(int mouseX, int mouseY, int button) {
            if (!expanded || bindingModule != null) return false;
            int currentY = y + PANEL_HEADER_HEIGHT - scrollOffset;
            List<Module> modules = FuckerSense.INSTANCE.getModuleManager().getModulesByCategory(category);

            for (Module module : modules) {
                if (module.isHidden()) continue;

                if (isModuleHoveredInBounds(mouseX, mouseY, currentY, y + PANEL_HEADER_HEIGHT)) {
                    if (button == 0) {
                        if (mouseX > x + width - 40 && module.getKeyBind() != -1) {
                            bindingModule = module;
                            return true;
                        }
                        module.toggle();
                    } else if (button == 1) {
                        if (!module.getSettings().isEmpty()) {
                            expandedModule = expandedModule == module ? null : module;
                        }
                    } else if (button == 2) {
                        bindingModule = module;
                        return true;
                    }
                    return true;
                }

                currentY += MODULE_HEIGHT;

                if (expandedModule == module) {
                    for (Setting<?> setting : module.getSettings()) {
                        if (!setting.isVisible()) continue;
                        if (isSettingHoveredInBounds(mouseX, mouseY, currentY, y + PANEL_HEADER_HEIGHT)) {
                            if (button == 0) {
                                if (setting.isBoolean()) {
                                    setting.setValue(!(Boolean) setting.getValue());
                                } else if (setting.isMode()) {
                                    Object[] modes = setting.getModes();
                                    if (modes != null) {
                                        int idx = 0;
                                        for (int i = 0; i < modes.length; i++) {
                                            if (modes[i].equals(setting.getValue())) { idx = i; break; }
                                        }
                                        setting.setValue(modes[(idx + 1) % modes.length]);
                                    }
                                } else if (setting.isNumber()) {
                                    draggingSlider = true;
                                    draggedSetting = setting;
                                }
                            }
                            return true;
                        }
                        currentY += SETTING_HEIGHT;
                    }
                    currentY += 4;
                }
            }
            return false;
        }

        void mouseReleased(int mouseX, int mouseY, int button) {
            draggingSlider = false;
            draggedSetting = null;
        }

        void mouseDragged(int mouseX, int mouseY) {
            if (draggingSlider && draggedSetting != null && draggedSetting.isNumber()) {
                Number min = (Number) draggedSetting.getMin();
                Number max = (Number) draggedSetting.getMax();
                if (min != null && max != null) {
                    int barX = x + 14;
                    int barWidth = width - 50;
                    float pct = MathHelper.clamp((mouseX - barX) / (float) barWidth, 0, 1);
                    float val = min.floatValue() + pct * (max.floatValue() - min.floatValue());
                    if (draggedSetting.getValue() instanceof Integer) {
                        draggedSetting.setValue((int) val);
                    } else if (draggedSetting.getValue() instanceof Float) {
                        draggedSetting.setValue(val);
                    } else {
                        draggedSetting.setValue((double) val);
                    }
                }
            }
        }

        boolean isHeaderHovered(int mouseX, int mouseY) {
            return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + PANEL_HEADER_HEIGHT;
        }

        boolean isHovered(int mouseX, int mouseY) {
            int panelHeight = PANEL_HEADER_HEIGHT;
            if (expanded) {
                List<Module> modules = FuckerSense.INSTANCE.getModuleManager().getModulesByCategory(category);
                int contentHeight = modules.size() * MODULE_HEIGHT;
                panelHeight += Math.min(contentHeight, 300);
            }
            return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + panelHeight;
        }

        boolean isModuleHovered(int mouseX, int mouseY, int currentY, int clipTop) {
            return mouseY >= Math.max(currentY, clipTop) && mouseY <= currentY + MODULE_HEIGHT 
                && mouseX >= x && mouseX <= x + width;
        }

        boolean isModuleHoveredInBounds(int mouseX, int mouseY, int currentY, int clipTop) {
            return isModuleHovered(mouseX, mouseY, currentY, clipTop);
        }

        boolean isSettingHovered(int mouseX, int mouseY, int currentY, int clipTop) {
            return mouseY >= Math.max(currentY, clipTop) && mouseY <= currentY + SETTING_HEIGHT 
                && mouseX >= x && mouseX <= x + width;
        }

        boolean isSettingHoveredInBounds(int mouseX, int mouseY, int currentY, int clipTop) {
            return isSettingHovered(mouseX, mouseY, currentY, clipTop);
        }
    }
}