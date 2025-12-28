package com.penguinas.com.penpotionstacker;
import net.md_5.bungee.api.ChatColor;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.entity.Player;
import org.bukkit.Sound;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
public class Utils{
    private static final Pattern hexPattern=Pattern.compile("&#([A-Fa-f0-9]{6})");
    public static String color(String input){
        if(input==null)return "";
        Matcher m=hexPattern.matcher(input);
        StringBuffer sb=new StringBuffer();
        while(m.find()){
            m.appendReplacement(sb, ChatColor.of("#"+m.group(1)).toString());
        }
        m.appendTail(sb);
        return ChatColor.translateAlternateColorCodes('&',sb.toString());
    }
    public static List<String> colorList(List<String> in){
        List<String> out=new ArrayList<>();
        if(in==null)return out;
        for(String s:in)out.add(color(s));
        return out;
    }
    public static String stripColor(String in){return ChatColor.stripColor(color(in));}
    public static String format(long n){
        DecimalFormatSymbols symbols=new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator(',');
        DecimalFormat df=new DecimalFormat("#,###",symbols);
        df.setGroupingUsed(true);
        return df.format(n);
    }
    public static void playSound(org.bukkit.entity.Player p,String s){
        if(s==null||s.isEmpty())return;
        try{
            Sound sound=Sound.valueOf(s);
            p.playSound(p.getLocation(),sound,1f,1f);
        }catch(Exception ignored){}
    }
    public static String replacePlaceholders(Player p,String input){
        if(input==null)return "";
        String out=input;
        Economy eco=PenPotionStacker.getInstance().getEconomy();
        long bal=0;
        if(eco!=null && p!=null)bal=(long)eco.getBalance(p);
        out=out.replace("%balance%",format(bal));
        int max=PenPotionStacker.getInstance().getConfig().getInt("max-stack");
        out=out.replace("%max-stack%",String.valueOf(max));
        return color(out);
    }
    public static List<String> replacePlaceholders(Player p,List<String> input){
        List<String> out=new ArrayList<>();
        if(input==null)return out;
        for(String s:input)out.add(replacePlaceholders(p,s));
        return out;
    }
    public static String replacePlaceholdersWithValues(Player p,String input,long cost,int amount){
        if(input==null)return "";
        String out=replacePlaceholders(p,input);
        out=out.replace("{cost}",format(cost));
        out=out.replace("${cost}",format(cost));
        out=out.replace("{amount}",String.valueOf(amount));
        return color(out);
    }
    public static List<String> replacePlaceholdersWithValues(Player p,List<String> input,long cost,int amount){
        List<String> out=new ArrayList<>();
        if(input==null)return out;
        for(String s:input)out.add(replacePlaceholdersWithValues(p,s,cost,amount));
        return out;
    }
}