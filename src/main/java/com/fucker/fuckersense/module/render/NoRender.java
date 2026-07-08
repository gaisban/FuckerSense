package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;

public class NoRender extends Module {

    private final Setting<Boolean> hurtCam = new Setting<>("HurtCam", "Remove hurt camera effect", true);
    private final Setting<Boolean> weather = new Setting<>("Weather", "Remove weather", true);
    private final Setting<Boolean> fog = new Setting<>("Fog", "Remove fog", true);
    private final Setting<Boolean> pumpkin = new Setting<>("Pumpkin", "Remove pumpkin overlay", true);
    private final Setting<Boolean> portal = new Setting<>("Portal", "Remove portal overlay", true);
    private final Setting<Boolean> fire = new Setting<>("Fire", "Remove fire overlay", true);
    private final Setting<Boolean> water = new Setting<>("Water", "Remove water overlay", true);
    private final Setting<Boolean> bossBar = new Setting<>("BossBar", "Remove boss bars", false);
    private final Setting<Boolean> scoreboard = new Setting<>("Scoreboard", "Remove scoreboard", false);
    private final Setting<Boolean> vignette = new Setting<>("Vignette", "Remove vignette", true);
    private final Setting<Boolean> hand = new Setting<>("Hand", "Remove hand rendering", false);
    private final Setting<Boolean> armor = new Setting<>("Armor", "Remove armor rendering", false);

    public NoRender() {
        super("NoRender", "Hides various visual effects", Category.RENDER);
        addSetting(hurtCam);
        addSetting(weather);
        addSetting(fog);
        addSetting(pumpkin);
        addSetting(portal);
        addSetting(fire);
        addSetting(water);
        addSetting(bossBar);
        addSetting(scoreboard);
        addSetting(vignette);
        addSetting(hand);
        addSetting(armor);
    }

    public boolean noHurtCam() { return hurtCam.getValue(); }
    public boolean noWeather() { return weather.getValue(); }
    public boolean noFog() { return fog.getValue(); }
    public boolean noPumpkin() { return pumpkin.getValue(); }
    public boolean noPortal() { return portal.getValue(); }
    public boolean noFire() { return fire.getValue(); }
    public boolean noWater() { return water.getValue(); }
    public boolean noBossBar() { return bossBar.getValue(); }
    public boolean noScoreboard() { return scoreboard.getValue(); }
    public boolean noVignette() { return vignette.getValue(); }
    public boolean noHand() { return hand.getValue(); }
    public boolean noArmor() { return armor.getValue(); }
}
