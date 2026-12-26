package com.doctor_m_labs.item;

import com.doctor_m_labs.entities.ModEntities;
import mosslib.core.api.AutoRegister;

public final class ModItems {
    private ModItems(){}

    public static void register(){
        AutoRegister.items(ModItems.class);
    }
}
