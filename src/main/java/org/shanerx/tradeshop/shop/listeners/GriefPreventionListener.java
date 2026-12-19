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

package org.shanerx.tradeshop.shop.listeners;

import io.papermc.paper.event.player.PlayerOpenSignEvent;
import me.ryanhamshire.GriefPrevention.events.ClaimPermissionCheckEvent;
import org.bukkit.block.Block;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.shanerx.tradeshop.shop.ShopType;

import java.util.UUID;

/**
 * Only registered when GriefPrevention is installed.
 * <p>
 * GriefPrevention treats a right click on a block inside a claim, made while holding an item that could alter it
 * (dye, ink, honeycomb, bone meal...), as a build attempt and denies it for players without build trust.
 * That stops customers from using shops inside claims whenever they happen to hold such an item, i.e. the shop's cost.
 * TradeShop already refuses every form of editing on its shop signs, so those clicks are safe to let through.
 * <p>
 * Depending on its version GriefPrevention runs that check either against the click itself or against a
 * simulated block placement on the clicked block, so the click being processed is tracked here and any
 * permission check for the same player on the same sign is approved while it is.
 */
public class GriefPreventionListener implements Listener {

    private UUID activePlayer;
    private Block activeSign;

    // Runs before GriefPrevention handles the click
    @EventHandler(priority = EventPriority.LOWEST)
    public void onShopSignClickStart(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && ShopType.isShop(event.getClickedBlock())) {
            activePlayer = event.getPlayer().getUniqueId();
            activeSign = event.getClickedBlock();
        } else {
            clearActiveClick();
        }
    }

    // Runs after everything else has handled the click
    @EventHandler(priority = EventPriority.MONITOR)
    public void onShopSignClickEnd(PlayerInteractEvent event) {
        clearActiveClick();
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClaimPermissionCheck(ClaimPermissionCheckEvent event) {
        if (event.getDenialReason() == null) return;

        Event trigger = event.getTriggeringEvent();

        // Opening the sign editor on a shop sign is refused by TradeShop itself
        if (trigger instanceof PlayerOpenSignEvent) {
            if (ShopType.isShop(((PlayerOpenSignEvent) trigger).getSign())) event.setDenialReason(null);
            return;
        }

        if (activeSign == null || !activePlayer.equals(event.getCheckedUUID())) return;

        Block target = null;
        if (trigger instanceof PlayerInteractEvent) {
            target = ((PlayerInteractEvent) trigger).getClickedBlock();
        } else if (trigger instanceof BlockEvent) {
            target = ((BlockEvent) trigger).getBlock();
        }

        if (activeSign.equals(target)) event.setDenialReason(null);
    }

    private void clearActiveClick() {
        activePlayer = null;
        activeSign = null;
    }
}
