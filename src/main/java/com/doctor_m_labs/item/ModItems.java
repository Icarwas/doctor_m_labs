package com.doctor_m_labs.item;

import com.doctor_m_labs.item.atcl.*;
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
    public static final Item ATCL_POWER_CORE = AutoRegister.item("doctor_m_labs", "atcl_power_core",
            props -> new ATCLPowerCoreItem(props));
    public static final Item ATCL_POWER_RE = AutoRegister.item("doctor_m_labs", "atcl_power_re",
            props -> new ATCLPowerReModule(props));
    public static final Item ATCL_DAMAGE_UP = AutoRegister.item("doctor_m_labs", "atcl_damage_up",
            props -> new ATCLDamageUpModule(props));
    public static final Item ATCL_CONSTRUCTION = AutoRegister.item("doctor_m_labs", "atcl_construction_module",
            props -> new ATCLConstructionModule(props));
    public static final Item ATCL_COOLING = AutoRegister.item("doctor_m_labs", "atcl_cooling_module",
            props -> new ATCLCoolingModule(props));
    public static final Item ATCL_HIGHLAND = AutoRegister.item("doctor_m_labs", "atcl_high_land_module",
            props -> new ATCLHighLandModule(props));
    public static void register(){
        AutoRegister.items(ModItems.class);
    }
}
