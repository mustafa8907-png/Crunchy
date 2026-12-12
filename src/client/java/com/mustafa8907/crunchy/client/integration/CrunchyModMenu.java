package com.mustafa8907.crunchy.client.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * ModMenu entegrasyonu. ModMenu kuruluysa mod listesinde Crunchy'nin
 * yaninda "Ayarlar" dugmesi gorunur ve CrunchyConfigScreen'i acar;
 * kurulu degilse bu sinif hic yuklenmez (entrypoint sadece ModMenu
 * tarafindan cagrilir).
 */
public class CrunchyModMenu implements ModMenuApi {

    @Override
    public ConfigScreenFactory<CrunchyConfigScreen> getModConfigScreenFactory() {
        return CrunchyConfigScreen::new;
    }
}
