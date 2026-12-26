package com.doctor_m_labs.block;

import mosslib.core.api.AutoRegister;

public final class ModBlockEntities {
    private ModBlockEntities() {}

    public static void register(){
        AutoRegister.blocksWithItems(ModBlockEntities.class);
    }
}
