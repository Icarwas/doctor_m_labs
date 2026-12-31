package com.doctor_m_labs.item;

import com.doctor_m_labs.item.ngiw.NGIWAItem;
import com.doctor_m_labs.item.ngiw.NGIWHItem;
import com.doctor_m_labs.item.ngiw.NGIWLItem;
import mosslib.core.api.AutoRegister;
import net.minecraft.world.item.Item;

public final class ModItems {
    private ModItems(){}

    public static final Item NGIWLItem = AutoRegister.item("doctor_m_labs","ngiw_l",props -> new NGIWLItem(props.stacksTo(1)));
    public static final Item NGIWHItem = AutoRegister.item("doctor_m_labs","ngiw_h",props -> new NGIWAItem(props.stacksTo(1)));
    public static final Item NGIWAItem = AutoRegister.item("doctor_m_labs","ngiw_a",props -> new NGIWHItem(props.stacksTo(1)));

    public static void register(){
        AutoRegister.items(ModItems.class);
    }
}
