package com.penguinas.com.penpotionstacker;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class PenCommands implements CommandExecutor, TabCompleter{
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args){
        if(command.getName().equalsIgnoreCase("stacker")){
            if(!(sender instanceof Player))return true;
            Player p=(Player)sender;
            GUIManager.openGUI(p);
            return true;
        }
        if(command.getName().equalsIgnoreCase("penstacker")){
            if(args.length==0){
                sender.sendMessage(Utils.color("&6PenPotionStacker &7- &fИспользование: /penstacker reload"));
                return true;
            }
            if(args[0].equalsIgnoreCase("reload")){
                if(!sender.hasPermission("penstacker.reload") && !sender.isOp()){
                    sender.sendMessage(Utils.color("&cУ вас нет прав."));
                    return true;
                }
                PenPotionStacker.getInstance().reloadConfig();
                sender.sendMessage(Utils.color("&aКонфигурация перезагружена."));
                return true;
            }
            sender.sendMessage(Utils.color("&cНеизвестная команда. Подсказка: /penstacker reload"));
            return true;
        }
        return false;
    }
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args){
        if(!command.getName().equalsIgnoreCase("penstacker"))return Collections.emptyList();
        if(args.length==1){
            List<String> subs=new ArrayList<>();
            subs.add("reload");
            return filter(subs,args[0]);
        }
        return Collections.emptyList();
    }
    private List<String> filter(List<String> list, String prefix){
        if(prefix==null||prefix.isEmpty())return list;
        List<String> out=new ArrayList<>();
        for(String s:list)if(s.toLowerCase().startsWith(prefix.toLowerCase()))out.add(s);
        return out;
    }
}