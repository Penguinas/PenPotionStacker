package com.penguinas.com.penpotionstacker;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionData;
import java.util.*;
public class GUIListener implements Listener{
    @EventHandler
    public void onClick(InventoryClickEvent e){
        if(!(e.getWhoClicked() instanceof Player))return;
        Player p=(Player)e.getWhoClicked();
        if(!GUIManager.openGUIs.contains(p.getUniqueId()))return;
        Inventory viewTop=e.getView().getTopInventory();
        Inventory viewBottom=e.getView().getBottomInventory();
        int topSize=viewTop.getSize();
        int rawSlot=e.getRawSlot();
        int size=e.getInventory().getSize();
        List<Integer> inputSlots=GUIManager.getInputSlots(size);
        Map<Integer, MenuElement> actionMap=collectActions(e.getInventory());
        if(actionMap.containsKey(rawSlot)){
            e.setCancelled(true);
            MenuElement me=actionMap.get(rawSlot);
            for(String act:me.actions){
                if(act.equalsIgnoreCase("close-menu")){p.closeInventory();}
                if(act.equalsIgnoreCase("stack")){doStack(p,e.getInventory(),inputSlots);}
            }
            Bukkit.getScheduler().runTask(PenPotionStacker.getInstance(), ()->GUIManager.updateDynamicStackButtons(e.getInventory(),p));
            return;
        }
        InventoryAction action=e.getAction();
        Inventory clickedInv=e.getClickedInventory();
        ItemStack cursor=e.getCursor();
        boolean isTopSlot = rawSlot >=0 && rawSlot < topSize;
        if(isTopSlot){
            if(!inputSlots.contains(rawSlot)){e.setCancelled(true);return;}
            if(action==InventoryAction.MOVE_TO_OTHER_INVENTORY){
                e.setCancelled(true);
                if(clickedInv==viewBottom){
                    int fromSlot=e.getSlot();
                    ItemStack from=viewBottom.getItem(fromSlot);
                    if(from!=null && isAllowed(from) && areSamePotionTypeForInventory(viewTop,from,inputSlots)){
                        for(int target:inputSlots){
                            ItemStack targetItem=viewTop.getItem(target);
                            int max=PenPotionStacker.getInstance().getConfig().getInt("max-stack");
                            if(targetItem==null){
                                int placeAmount=Math.min(from.getAmount(),max);
                                ItemStack put=from.clone();
                                put.setAmount(placeAmount);
                                viewTop.setItem(target,put);
                                int remaining=from.getAmount()-placeAmount;
                                if(remaining>0){
                                    from.setAmount(remaining);
                                    viewBottom.setItem(fromSlot,from);
                                }else{
                                    viewBottom.setItem(fromSlot,null);
                                }
                                break;
                            }else{
                                if(!areSamePotionType(targetItem,from))continue;
                                int canAdd=max - targetItem.getAmount();
                                if(canAdd<=0)continue;
                                int toAdd=Math.min(from.getAmount(),canAdd);
                                targetItem.setAmount(targetItem.getAmount()+toAdd);
                                viewTop.setItem(target,targetItem);
                                int remaining=from.getAmount()-toAdd;
                                if(remaining>0){
                                    from.setAmount(remaining);
                                    viewBottom.setItem(fromSlot,from);
                                }else{
                                    viewBottom.setItem(fromSlot,null);
                                }
                                break;
                            }
                        }
                    }
                }else if(clickedInv==viewTop){
                    int fromSlot=e.getSlot();
                    ItemStack from=viewTop.getItem(fromSlot);
                    if(from!=null){
                        Map<Integer, ItemStack> leftover=p.getInventory().addItem(from);
                        if(leftover.isEmpty()){
                            viewTop.setItem(fromSlot,null);
                        }else{
                            int leftSum=0;
                            for(ItemStack it:leftover.values())leftSum+=it.getAmount();
                            ItemStack remain=from.clone();
                            remain.setAmount(leftSum);
                            viewTop.setItem(fromSlot,remain);
                        }
                    }
                }
                Bukkit.getScheduler().runTask(PenPotionStacker.getInstance(), ()->GUIManager.updateDynamicStackButtons(e.getInventory(),p));
                return;
            }
            if(clickedInv==viewBottom){
                e.setCancelled(true);
                int fromSlot=e.getSlot();
                ItemStack from=viewBottom.getItem(fromSlot);
                if(from==null){Bukkit.getScheduler().runTask(PenPotionStacker.getInstance(), ()->GUIManager.updateDynamicStackButtons(e.getInventory(),p));return;}
                if(!isAllowed(from)){Bukkit.getScheduler().runTask(PenPotionStacker.getInstance(), ()->GUIManager.updateDynamicStackButtons(e.getInventory(),p));return;}
                ItemStack targetItem=viewTop.getItem(rawSlot);
                int max=PenPotionStacker.getInstance().getConfig().getInt("max-stack");
                if(targetItem==null){
                    int placeAmount=Math.min(from.getAmount(),max);
                    ItemStack put=from.clone();
                    put.setAmount(placeAmount);
                    viewTop.setItem(rawSlot,put);
                    int remaining=from.getAmount()-placeAmount;
                    if(remaining>0){
                        from.setAmount(remaining);
                        viewBottom.setItem(fromSlot,from);
                    }else{
                        viewBottom.setItem(fromSlot,null);
                    }
                }else{
                    if(!areSamePotionType(targetItem,from)){Bukkit.getScheduler().runTask(PenPotionStacker.getInstance(), ()->GUIManager.updateDynamicStackButtons(e.getInventory(),p));return;}
                    int canAdd=max - targetItem.getAmount();
                    if(canAdd>0){
                        int toAdd=Math.min(from.getAmount(),canAdd);
                        targetItem.setAmount(targetItem.getAmount()+toAdd);
                        viewTop.setItem(rawSlot,targetItem);
                        int remaining=from.getAmount()-toAdd;
                        if(remaining>0){
                            from.setAmount(remaining);
                            viewBottom.setItem(fromSlot,from);
                        }else{
                            viewBottom.setItem(fromSlot,null);
                        }
                    }
                }
                Bukkit.getScheduler().runTask(PenPotionStacker.getInstance(), ()->GUIManager.updateDynamicStackButtons(e.getInventory(),p));
                return;
            }
            if(clickedInv==viewTop){
                e.setCancelled(true);
                ItemStack topItem=viewTop.getItem(rawSlot);
                if(cursor==null){
                    if(topItem==null){Bukkit.getScheduler().runTask(PenPotionStacker.getInstance(), ()->GUIManager.updateDynamicStackButtons(e.getInventory(),p));return;}
                    p.getOpenInventory().setCursor(topItem.clone());
                    viewTop.setItem(rawSlot,null);
                    Bukkit.getScheduler().runTask(PenPotionStacker.getInstance(), ()->GUIManager.updateDynamicStackButtons(e.getInventory(),p));
                    return;
                }else{
                    if(!isAllowed(cursor)){Bukkit.getScheduler().runTask(PenPotionStacker.getInstance(), ()->GUIManager.updateDynamicStackButtons(e.getInventory(),p));return;}
                    transferCursorToSlot(p, e.getInventory(), rawSlot);
                    Bukkit.getScheduler().runTask(PenPotionStacker.getInstance(), ()->GUIManager.updateDynamicStackButtons(e.getInventory(),p));
                    return;
                }
            }
            e.setCancelled(true);
            return;
        }else{
            if(clickedInv==viewBottom){
                e.setCancelled(false);
                Bukkit.getScheduler().runTask(PenPotionStacker.getInstance(), ()->GUIManager.updateDynamicStackButtons(e.getInventory(),p));
                return;
            }
            e.setCancelled(true);
            return;
        }
    }

    private void transferCursorToSlot(Player p, Inventory inv, int rawSlot){
        ItemStack cursor=p.getOpenInventory().getCursor();
        if(cursor==null) return;
        if(!isAllowed(cursor)) return;
        int max=PenPotionStacker.getInstance().getConfig().getInt("max-stack");
        ItemStack targetItem=inv.getItem(rawSlot);
        if(targetItem==null){
            int place=Math.min(cursor.getAmount(), max);
            ItemStack put=cursor.clone();
            put.setAmount(place);
            inv.setItem(rawSlot, put);
            int remaining=cursor.getAmount()-place;
            if(remaining>0){
                cursor.setAmount(remaining);
                p.getOpenInventory().setCursor(cursor);
            }else{
                p.getOpenInventory().setCursor(null);
            }
        }else{
            if(!areSamePotionType(targetItem,cursor)) return;
            int canAdd = max - targetItem.getAmount();
            if(canAdd<=0) return;
            int toAdd = Math.min(cursor.getAmount(), canAdd);
            targetItem.setAmount(targetItem.getAmount()+toAdd);
            inv.setItem(rawSlot, targetItem);
            int remaining = cursor.getAmount()-toAdd;
            if(remaining>0){
                cursor.setAmount(remaining);
                p.getOpenInventory().setCursor(cursor);
            }else{
                p.getOpenInventory().setCursor(null);
            }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e){
        if(!(e.getWhoClicked() instanceof Player))return;
        Player p=(Player)e.getWhoClicked();
        if(!GUIManager.openGUIs.contains(p.getUniqueId()))return;
        int size=e.getInventory().getSize();
        List<Integer> inputSlots=GUIManager.getInputSlots(size);
        Set<Integer> rawSlots=e.getRawSlots();
        for(Integer slot:rawSlots){
            if(slot<0 || slot>=size)continue;
            if(!inputSlots.contains(slot)){e.setCancelled(true);return;}
        }
        ItemStack cursor=e.getCursor();
        if(cursor==null || !isAllowed(cursor)){e.setCancelled(true);return;}
        for(Integer slot:rawSlots){
            ItemStack current=e.getInventory().getItem(slot);
            if(current!=null && !areSamePotionType(current,cursor)){e.setCancelled(true);return;}
        }
        Bukkit.getScheduler().runTask(PenPotionStacker.getInstance(), ()->GUIManager.updateDynamicStackButtons(e.getInventory(),p));
    }

    private Map<Integer,MenuElement> collectActions(Inventory inv){
        Map<Integer,MenuElement> map=new HashMap<>();
        org.bukkit.configuration.ConfigurationSection menu=PenPotionStacker.getInstance().getConfig().getConfigurationSection("menu.items");
        if(menu==null)return map;
        for(String key:menu.getKeys(false)){
            org.bukkit.configuration.ConfigurationSection itemSec=menu.getConfigurationSection(key);
            if(itemSec==null)continue;
            Object slotsObj=itemSec.contains("slots")?itemSec.get("slots"):itemSec.get("slot");
            List<Integer> slots=parseSlotRanges(slotsObj,inv.getSize());
            List<String> actions=itemSec.getStringList("action");
            for(int s:slots)map.put(s,new MenuElement(actions));
        }
        return map;
    }

    private List<Integer> parseSlotRanges(Object rawObj,int size){
        List<Integer> out=new ArrayList<>();
        if(rawObj==null)return out;
        if(rawObj instanceof List){
            List<?> raw=(List<?>)rawObj;
            for(Object o:raw)processToken(o,size,out);
        }else{processToken(rawObj,size,out);}
        return out;
    }

    private void processToken(Object o,int size,List<Integer> out){
        if(o==null)return;
        if(o instanceof Integer){int v=(Integer)o; if(v>=0 && v<size)out.add(v); return;}
        String s=o.toString();
        if(s.contains("-")){
            String[] sp=s.split("-");
            try{int a=Integer.parseInt(sp[0].trim()); int b=Integer.parseInt(sp[1].trim()); if(a>b){int t=a;a=b;b=t;} for(int i=a;i<=b;i++) if(i>=0 && i<size) out.add(i);}catch(Exception ignored){}
        }else{try{int v=Integer.parseInt(s.trim()); if(v>=0 && v<size)out.add(v);}catch(Exception ignored){}}
    }

    private boolean isAllowed(ItemStack it){
        if(it==null) return false;
        if(it.getType()==Material.AIR) return false;
        for(String m:PenPotionStacker.getInstance().getConfig().getStringList("allowed-materials")){
            try{ if(it.getType()==Material.valueOf(m)) return true; }catch(Exception ignored){}
        }
        return false;
    }

    public static boolean areSamePotionType(ItemStack a, ItemStack b){
        if(a==null||b==null) return false;
        if(a.getType()!=b.getType()) return false;
        if(!(a.getItemMeta() instanceof PotionMeta)) return false;
        if(!(b.getItemMeta() instanceof PotionMeta)) return false;
        PotionMeta ma=(PotionMeta)a.getItemMeta();
        PotionMeta mb=(PotionMeta)b.getItemMeta();
        PotionData da=ma.getBasePotionData();
        PotionData db=mb.getBasePotionData();
        if(da.getType()!=db.getType()) return false;
        if(da.isExtended()!=db.isExtended()) return false;
        if(da.isUpgraded()!=db.isUpgraded()) return false;
        return true;
    }

    public static boolean areSamePotionTypeForInventory(Inventory topInv, ItemStack candidate, List<Integer> inputSlots){
        ItemStack first=null;
        for(int s:inputSlots){
            if(s<0||s>=topInv.getSize())continue;
            ItemStack it=topInv.getItem(s);
            if(it==null)continue;
            first=it; break;
        }
        if(first==null) return true;
        return areSamePotionType(first,candidate);
    }

    private void doStack(Player p, Inventory inv, List<Integer> inputSlots){
        int total=0;
        ItemStack first=null;
        int max=PenPotionStacker.getInstance().getConfig().getInt("max-stack");
        List<Integer> usedSlots=new ArrayList<>();
        for(int s:inputSlots){
            if(s<0 || s>=inv.getSize())continue;
            ItemStack it=inv.getItem(s);
            if(it==null)continue;
            if(!isAllowed(it)){
                String msg=PenPotionStacker.getInstance().getConfig().getString("messages.invalid-items");
                msg=Utils.replacePlaceholders(p,msg);
                p.sendMessage(Utils.color(msg));
                Utils.playSound(p,PenPotionStacker.getInstance().getConfig().getString("sounds.invalid-items-sound"));
                return;
            }
            if(first==null) first=it; else{ if(!areSamePotionType(first,it)){
                String msg=PenPotionStacker.getInstance().getConfig().getString("messages.invalid-potions");
                msg=Utils.replacePlaceholders(p,msg);
                p.sendMessage(Utils.color(msg));
                Utils.playSound(p,PenPotionStacker.getInstance().getConfig().getString("sounds.invalid-potions-sound"));
                return;
            } }
            if(it.getAmount()<max){ total+=it.getAmount(); usedSlots.add(s); }
        }
        if(total<2){
            String msg=PenPotionStacker.getInstance().getConfig().getString("messages.not-enough-items");
            msg=Utils.replacePlaceholders(p,msg);
            p.sendMessage(Utils.color(msg));
            Utils.playSound(p,PenPotionStacker.getInstance().getConfig().getString("sounds.not-enough-items-sound"));
            return;
        }
        long costPer=PenPotionStacker.getInstance().getConfig().getLong("cost-per-potion");
        long cost=(long)costPer*total;
        Economy eco=PenPotionStacker.getInstance().getEconomy();
        if(eco==null){
            p.sendMessage(Utils.color(PenPotionStacker.getInstance().getConfig().getString("messages.no-economy")));
            Utils.playSound(p,PenPotionStacker.getInstance().getConfig().getString("sounds.not-enough-money-sound"));
            return;
        }
        if(!eco.has(p,cost)){
            String msg=PenPotionStacker.getInstance().getConfig().getString("messages.not-enough-money");
            msg=msg.replace("{cost}",Utils.format(cost));
            msg=msg.replace("${cost}",Utils.format(cost));
            msg=Utils.replacePlaceholders(p,msg);
            p.sendMessage(Utils.color(msg));
            Utils.playSound(p,PenPotionStacker.getInstance().getConfig().getString("sounds.not-enough-money-sound"));
            return;
        }
        eco.withdrawPlayer(p,cost);
        List<ItemStack> toGive=new ArrayList<>();
        int remaining=total;
        while(remaining>0){
            int take=Math.min(remaining,max);
            ItemStack stack=first.clone();
            stack.setAmount(take);
            toGive.add(stack);
            remaining-=take;
        }
        for(int s:usedSlots){
            if(s<0 || s>=inv.getSize())continue;
            inv.setItem(s,null);
        }
        for(ItemStack st:toGive){
            Map<Integer, ItemStack> leftover=p.getInventory().addItem(st);
            if(!leftover.isEmpty()){
                Location loc=p.getLocation();
                p.getWorld().dropItemNaturally(loc,st);
            }
        }
        String costStr=Utils.format(cost);
        String msg=PenPotionStacker.getInstance().getConfig().getString("messages.success").replace("{amount}",String.valueOf(total)).replace("{cost}",costStr);
        msg=msg.replace("${cost}",costStr);
        msg=Utils.replacePlaceholders(p,msg);
        p.sendMessage(Utils.color(msg));
        Utils.playSound(p,PenPotionStacker.getInstance().getConfig().getString("sounds.success-sound"));
        Bukkit.getScheduler().runTask(PenPotionStacker.getInstance(), ()->GUIManager.updateDynamicStackButtons(inv,p));
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e){
        if(!(e.getPlayer() instanceof Player))return;
        Player p=(Player)e.getPlayer();
        if(!GUIManager.openGUIs.contains(p.getUniqueId()))return;
        GUIManager.openGUIs.remove(p.getUniqueId());
        int size=e.getInventory().getSize();
        List<Integer> inputSlots=GUIManager.getInputSlots(size);
        for(int s:inputSlots){
            if(s<0 || s>=e.getInventory().getSize())continue;
            ItemStack it=e.getInventory().getItem(s);
            if(it==null)continue;
            if(p.getInventory().firstEmpty()!=-1){
                p.getInventory().addItem(it);
            }else{
                Location loc=p.getLocation();
                p.getWorld().dropItemNaturally(loc,it);
            }
        }
    }

    private static class MenuElement{ public List<String> actions; public MenuElement(List<String> a){actions=a==null?new ArrayList<>():a;} }
}