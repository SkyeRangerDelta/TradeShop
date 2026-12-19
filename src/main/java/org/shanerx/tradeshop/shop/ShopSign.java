/*
 *
 *                         Copyright (c) 2016-2023
 *                SparklingComet @ http://shanerx.org
 *               KillerOfPie @ http://killerofpie.github.io
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *                http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 *
 *  NOTICE: All modifications made by others to the source code belong
 *  to the respective contributor. No contributor should be held liable for
 *  any damages of any kind, whether be material or moral, which were
 *  caused by their contribution(s) to the project. See the full License for more information.
 *
 */

package org.shanerx.tradeshop.shop;

import org.bukkit.Material;
import org.shanerx.tradeshop.TradeShop;
import org.shanerx.tradeshop.data.config.Setting;
import org.shanerx.tradeshop.utils.Utils;
import org.shanerx.tradeshop.utils.debug.DebugLevels;
import org.shanerx.tradeshop.utils.versionmanagement.Version;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

enum Signs {
    SIGN("", "1.13.2", "&0"),
    OAK_SIGN("1.14.0", "", "&0"),
    SPRUCE_SIGN("1.14.0", "", "&0"),
    BIRCH_SIGN("1.14.0", "", "&0"),
    JUNGLE_SIGN("1.14.0", "", "&0"),
    ACACIA_SIGN("1.14.0", "", "&0"),
    DARK_OAK_SIGN("1.14.0", "", "&f"),
    CRIMSON_SIGN("1.16.0", "", "&0"),
    WARPED_SIGN("1.16.0", "", "&0"),
    MANGROVE_SIGN("1.19.0", "", "&0"),
    CHERRY_SIGN("1.20.0", "", "&0"),
    BAMBOO_SIGN("1.20.0", "", "&0"),
    PALE_OAK_SIGN("1.21.4", "", "&0");

    private final List<Integer> minVer = Arrays.asList(new Integer[3]);
    private final List<Integer> maxVer = Arrays.asList(new Integer[3]);
    private boolean hasMin = true, hasMax = true;
    private final String defaultColour;

    Signs(String minVersion, String maxVersion, String defaultColour) {
        this.defaultColour = defaultColour;

        if (minVersion.equalsIgnoreCase(""))
            hasMin = false;

        if (maxVersion.equalsIgnoreCase(""))
            hasMax = false;

        if (hasMin) {
            String[] minVerArray = minVersion.split("[.]");
            for (int i = 0; i < minVerArray.length; i++) {
                minVer.set(i, Integer.parseInt(minVerArray[i]));
            }
        }

        if (hasMax) {
            String[] maxVerArray = maxVersion.split("[.]");
            for (int i = 0; i < maxVerArray.length; i++) {
                maxVer.set(i, Integer.parseInt(maxVerArray[i]));
            }
        }
    }

    public boolean hasMinVersion() {
        return hasMin;
    }

    public boolean hasMaxVersion() {
        return hasMax;
    }

    public List<Integer> getMinVer() {
        return minVer;
    }

    public List<Integer> getMaxVer() {
        return maxVer;
    }

    public String getMinVersionAsString() {
        return hasMinVersion() ? getMinVer().get(0) + "." + getMinVer().get(1) + "." + getMinVer().get(2) : "None";
    }

    public String getMaxVersionAsString() {
        return hasMaxVersion() ? getMaxVer().get(0) + "." + getMaxVer().get(1) + "." + getMaxVer().get(2) : "None";
    }

    public static Signs match(Material mat) {
        // Covers X_SIGN, X_WALL_SIGN, X_HANGING_SIGN and X_WALL_HANGING_SIGN
        return valueOf(mat.toString().replace("WALL_", "").replace("HANGING_", ""));
    }

    public String getDefaultColour() {
        return defaultColour;
    }
}

public class ShopSign extends Utils {

    private final Version version = TradeShop.getPlugin().getVersion();
    private final ArrayList<Material> signTypes = new ArrayList<>();

    public ShopSign() {
        TradeShop plugin = TradeShop.getPlugin();
        for (Signs type : Signs.values()) {
            boolean pass = true;
            plugin.getDebugger().log(type.toString(), DebugLevels.STARTUP);
            plugin.getDebugger().log(String.format("MinVer: %s", type.getMinVersionAsString()), DebugLevels.STARTUP);
            plugin.getDebugger().log(String.format("MaxVer: %s", type.getMaxVersionAsString()), DebugLevels.STARTUP);

            if (type.hasMinVersion() && version.isBelow(type.getMinVer().get(0), type.getMinVer().get(1), type.getMinVer().get(2))) {
                pass = false;
            } else if (type.hasMaxVersion() && version.isAbove(type.getMaxVer().get(0), type.getMaxVer().get(1), type.getMaxVer().get(2))) {
                pass = false;
            }

            if (pass) {
                addSignType(type.toString());
                addSignType(type.toString().replace("_SIGN", "_WALL_SIGN"));
                if (version.isAtLeast(1, 20, 0)) {
                    addSignType(type.toString().replace("_SIGN", "_HANGING_SIGN"));
                    addSignType(type.toString().replace("_SIGN", "_WALL_HANGING_SIGN"));
                }

            }
        }
    }

    private void addSignType(String materialName) {
        Material material = Material.matchMaterial(materialName);
        if (material != null) signTypes.add(material);
    }

    public List<Material> getSignTypes() {
        return signTypes;
    }

    /**
     * Returns the configured text colour for the passed sign material,
     * falling back to the built-in default when the config has no entry for it (i.e. sign types added after the config was generated)
     *
     * @param signMaterial material of the sign
     * @return colour code string to prefix sign text with
     */
    public static String getSignColour(Material signMaterial) {
        Signs sign = Signs.match(signMaterial);
        String colour = Setting.SHOP_SIGN_DEFAULT_COLOURS.getMappedString(sign.name());

        return colour != null ? colour : sign.getDefaultColour();
    }

    public static Map<String, String> getDefaultColourMap() {
        final Version version = TradeShop.getPlugin().getVersion();
        Map<String, String> colourMap = new HashMap<>();

        for (Signs value : Signs.values()) {
            String key = value.name().toLowerCase().replace("_", "-");

            colourMap.put(key, value.getDefaultColour());

            if (value.hasMinVersion() && version.isBelow(value.getMinVer().get(0), value.getMinVer().get(1), value.getMinVer().get(2)))
                colourMap.remove(key);
            if (value.hasMaxVersion() && version.isAbove(value.getMaxVer().get(0), value.getMaxVer().get(1), value.getMaxVer().get(2)))
                colourMap.remove(key);
        }

        return colourMap;
    }
}