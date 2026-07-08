package com.fucker.fuckersense.module.combat;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;

public class AntiKB extends Module {
    public AntiKB() {
        super("AntiKB", "Prevents knockback (legacy)", Category.COMBAT);
        setHidden(true);
    }
}
