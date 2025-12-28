package com.penguinas.com.penpotionstacker;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
public class PenPotionStacker extends JavaPlugin{
    private Economy economy;
    private static PenPotionStacker instance;
    public PenPotionStacker(){instance=this;}
    @Override
    public void onEnable(){
        instance=this;
        saveDefaultConfig();
        RegisteredServiceProvider<Economy> rsp=getServer().getServicesManager().getRegistration(Economy.class);
        if(rsp!=null)economy=rsp.getProvider();
        PenCommands cmd=new PenCommands();
        getCommand("penstacker").setExecutor(cmd);
        getCommand("penstacker").setTabCompleter(cmd);
        getCommand("stacker").setExecutor(cmd);
        getServer().getPluginManager().registerEvents(new GUIListener(),this);
    }
    @Override
    public void onDisable(){}
    public static PenPotionStacker getInstance(){return instance;}
    public Economy getEconomy(){return economy;}
}