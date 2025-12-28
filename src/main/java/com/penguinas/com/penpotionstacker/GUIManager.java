package com.penguinas.com.penpotionstacker;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
public class GUIManager{
    public static final List<java.util.UUID> openGUIs=new ArrayList<>();
    public static void openGUI(Player p){
        int rows=PenPotionStacker.getInstance().getConfig().getInt("rows");
        if(rows<1)rows=1;
        if(rows>6)rows=6;
        String rawTitle=PenPotionStacker.getInstance().getConfig().getString("menu-title");
        String title=Utils.replacePlaceholders(p,rawTitle);
        Inventory inv=Bukkit.createInventory(null,rows*9,Utils.color(title));
        List<Integer> inputSlots=parseSlotRanges(PenPotionStacker.getInstance().getConfig().getList("stack-slot"),inv.getSize());
        ConfigurationSection menu=PenPotionStacker.getInstance().getConfig().getConfigurationSection("menu.items");
        Map<Integer, ItemStack> menuItems=new java.util.HashMap<>();
        if(menu!=null){
            for(String key:menu.getKeys(false)){
                ConfigurationSection itemSec=menu.getConfigurationSection(key);
                if(itemSec==null)continue;
                String matName=itemSec.getString("material","GRAY_STAINED_GLASS_PANE");
                Material mat;
                try{mat=Material.valueOf(matName);}catch(Exception ex){mat=Material.GRAY_STAINED_GLASS_PANE;}
                Object slotsObj=itemSec.contains("slots")?itemSec.get("slots"):itemSec.get("slot");
                List<Integer> slots=parseSlotRanges(slotsObj,inv.getSize());
                String display=itemSec.getString("displayname","");
                display=Utils.replacePlaceholders(p,display);
                List<String> lore=itemSec.getStringList("lore");
                lore=Utils.replacePlaceholders(p,lore);
                ItemStack item=new ItemStack(mat);
                ItemMeta meta=item.getItemMeta();
                if(display!=null)meta.setDisplayName(Utils.color(display));
                if(lore!=null)meta.setLore(Utils.colorList(lore));
                item.setItemMeta(meta);
                for(int s:slots)if(s>=0 && s<inv.getSize())menuItems.put(s,item.clone());
            }
        }
        for(int i=0;i<inv.getSize();i++){
            if(inputSlots.contains(i)){
                inv.setItem(i,null);
                continue;
            }
            if(menuItems.containsKey(i)){
                inv.setItem(i,menuItems.get(i));
                continue;
            }
        }
        p.openInventory(inv);
        if(!openGUIs.contains(p.getUniqueId()))openGUIs.add(p.getUniqueId());
        updateDynamicStackButtons(inv,p);
    }
    private static List<Integer> parseSlotRanges(Object rawObj,int size){
        List<Integer> out=new ArrayList<>();
        if(rawObj==null)return out;
        if(rawObj instanceof List){
            List<?> raw=(List<?>)rawObj;
            for(Object o:raw)processSlotToken(o,size,out);
        }else{
            processSlotToken(rawObj,size,out);
        }
        return out;
    }
    private static void processSlotToken(Object o,int size,List<Integer> out){
        if(o==null)return;
        if(o instanceof Integer){
            int v=(Integer)o;
            if(v>=0 && v<size)out.add(v);
            return;
        }
        String s=o.toString();
        if(s.contains("-")){
            String[] sp=s.split("-");
            try{
                int a=Integer.parseInt(sp[0].trim());
                int b=Integer.parseInt(sp[1].trim());
                if(a>b){int t=a;a=b;b=t;}
                for(int i=a;i<=b;i++)if(i>=0 && i<size)out.add(i);
            }catch(Exception ignored){}
        }else{
            try{
                int v=Integer.parseInt(s.trim());
                if(v>=0 && v<size)out.add(v);
            }catch(Exception ignored){}
        }
    }
    public static List<Integer> getInputSlots(int invSize){
        return parseSlotRanges(PenPotionStacker.getInstance().getConfig().getList("stack-slot"),invSize);
    }
    public static void updateDynamicStackButtons(Inventory inv, Player p){
        int total=0;
        int maxStack=PenPotionStacker.getInstance().getConfig().getInt("max-stack");
        List<Integer> inputSlots=getInputSlots(inv.getSize());
        ItemStack first=null;
        for(int s:inputSlots){
            if(s<0 || s>=inv.getSize())continue;
            ItemStack it=inv.getItem(s);
            if(it==null)continue;
            if(first==null)first=it;
            else{
                if(!GUIListener.areSamePotionType(first,it))return;
            }
            if(it.getAmount()<maxStack)total+=it.getAmount();
        }
        ConfigurationSection menu=PenPotionStacker.getInstance().getConfig().getConfigurationSection("menu.items");
        if(menu==null)return;
        for(String key:menu.getKeys(false)){
            ConfigurationSection itemSec=menu.getConfigurationSection(key);
            if(itemSec==null)continue;
            List<String> actions=itemSec.getStringList("action");
            if(actions==null)continue;
            boolean hasStackAction=false;
            for(String a:actions)if("stack".equalsIgnoreCase(a))hasStackAction=true;
            if(!hasStackAction)continue;
            Object slotsObj=itemSec.contains("slots")?itemSec.get("slots"):itemSec.get("slot");
            List<Integer> slots=parseSlotRanges(slotsObj,inv.getSize());
            String display=itemSec.getString("displayname","");
            List<String> lore=itemSec.getStringList("lore");
            long costPer=PenPotionStacker.getInstance().getConfig().getLong("cost-per-potion");
            long cost=costPer*total;
            for(int s:slots){
                if(s<0||s>=inv.getSize())continue;
                ItemStack it=inv.getItem(s);
                if(it==null)continue;
                ItemMeta meta=it.getItemMeta();
                if(display!=null)meta.setDisplayName(Utils.replacePlaceholdersWithValues(p,display,cost,total));
                if(lore!=null)meta.setLore(Utils.replacePlaceholdersWithValues(p,lore,cost,total));
                it.setItemMeta(meta);
                inv.setItem(s,it);
            }
        }
    }
}