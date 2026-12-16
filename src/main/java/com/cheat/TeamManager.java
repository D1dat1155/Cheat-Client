package com.cheat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.Formatting;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TeamManager {
    public static final Set<String> teammates = new HashSet<>();
    public static String myTeamKey = "";
    public static String myClanTag = "";
    public static String sidebarTeam = "";
    private static long lastUpdate = 0;

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            teammates.clear();
            myTeamKey = "";
            myClanTag = "";
            sidebarTeam = "";
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastUpdate < 1000) return;
        lastUpdate = now;
        update(client);
    }

    public static void update(MinecraftClient client) {
        try {
            Set<String> newSet = new HashSet<>();
            Scoreboard sb = client.world.getScoreboard();
            if (sb == null) return;

            String myName = client.player.getNameForScoreboard();
            Team myTeam = sb.getScoreHolderTeam(myName);
            PlayerListEntry myEntry = client.getNetworkHandler() != null
                    ? client.getNetworkHandler().getPlayerListEntry(client.player.getUuid()) : null;
            Team myTabTeam = myEntry != null ? myEntry.getScoreboardTeam() : null;

            myTeamKey = teamKey(myTeam != null ? myTeam : myTabTeam);
            myClanTag = extractClanTag(getPrefix(myTeam != null ? myTeam : myTabTeam));
            sidebarTeam = readSidebarTeam(sb);

            for (PlayerEntity p : client.world.getPlayers()) {
                if (p == client.player) continue;
                String name = p.getName().getString();
                String profile = p.getGameProfile().getName();
                Team pTeam = sb.getScoreHolderTeam(p.getNameForScoreboard());
                PlayerListEntry pEntry = client.getNetworkHandler() != null
                        ? client.getNetworkHandler().getPlayerListEntry(p.getUuid()) : null;
                Team pTabTeam = pEntry != null ? pEntry.getScoreboardTeam() : null;

                boolean same = false;
                String pTeamKey = teamKey(pTeam != null ? pTeam : pTabTeam);
                if (!myTeamKey.isEmpty() && myTeamKey.equals(pTeamKey)) same = true;

                String pClan = extractClanTag(getPrefix(pTeam != null ? pTeam : pTabTeam));
                if (!myClanTag.isEmpty() && myClanTag.equalsIgnoreCase(pClan)) same = true;

                if (!sidebarTeam.isEmpty()) {
                    String pPrefix = getPrefix(pTeam != null ? pTeam : pTabTeam);
                    String pDisp = pEntry != null && pEntry.getDisplayName() != null
                            ? stripColor(pEntry.getDisplayName().getString()) : "";
                    if (pPrefix.toLowerCase().contains(sidebarTeam.toLowerCase())
                            || pDisp.toLowerCase().contains(sidebarTeam.toLowerCase())) {
                        same = true;
                    }
                }

                Formatting myColor = getColor(myTeam != null ? myTeam : myTabTeam);
                Formatting pColor = getColor(pTeam != null ? pTeam : pTabTeam);
                if (!myTeamKey.isEmpty() && myColor != null && myColor != Formatting.RESET && myColor == pColor) {
                    same = true;
                }

                if (same) {
                    newSet.add(name);
                    newSet.add(profile);
                    newSet.add(p.getUuidAsString());
                }
            }

            teammates.clear();
            teammates.addAll(newSet);
        } catch (Throwable ignored) {}
    }

    private static String teamKey(Team t) {
        if (t == null) return "";
        return t.getName() + "|" + t.getColor().getName() + "|" + stripColor(t.getPrefix().getString());
    }

    private static Formatting getColor(Team t) {
        return t != null ? t.getColor() : null;
    }

    private static String getPrefix(Team t) {
        return t != null ? stripColor(t.getPrefix().getString()) : "";
    }

    private static String stripColor(String s) {
        if (s == null) return "";
        return s.replaceAll("§[0-9a-fk-orA-FK-OR]", "").trim();
    }

    private static String extractClanTag(String prefix) {
        if (prefix == null || prefix.isEmpty()) return "";
        Matcher m = Pattern.compile("\\[[^\\]]{1,12}\\]").matcher(prefix);
        return m.find() ? m.group() : "";
    }

    private static String readSidebarTeam(Scoreboard sb) {
        try {
            ScoreboardObjective obj = sb.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
            if (obj == null) return "";
            for (ScoreboardPlayerScore score : sb.getAllPlayerScores(obj)) {
                String line = stripColor(score.getPlayerName());
                String low = line.toLowerCase();
                if (low.contains("команда") || low.contains("клан") || low.contains("тим") || low.contains("team")) {
                    int idx = line.indexOf(':');
                    if (idx == -1) idx = line.indexOf(' ');
                    if (idx != -1 && idx + 1 < line.length()) {
                        String val = line.substring(idx + 1).trim();
                        if (!val.isEmpty() && !val.equalsIgnoreCase("нет") && !val.equalsIgnoreCase("none")) {
                            return val;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return "";
    }

    public static boolean isTeammate(Entity e) {
        if (e == null || teammates.isEmpty()) return false;
        if (e instanceof PlayerEntity p) {
            return teammates.contains(p.getName().getString())
                    || teammates.contains(p.getGameProfile().getName())
                    || teammates.contains(p.getUuidAsString());
        }
        return false;
    }
                  }
