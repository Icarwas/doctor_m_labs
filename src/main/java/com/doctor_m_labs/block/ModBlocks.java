package com.doctor_m_labs.block;

import mosslib.core.api.AutoRegister;

public final class ModBlocks{
    private ModBlocks(){}

    public static void register(){
        AutoRegister.blocksWithItems(ModBlocks.class);
    }
}
