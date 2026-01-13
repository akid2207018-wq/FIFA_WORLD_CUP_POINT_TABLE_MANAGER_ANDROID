package com.fifa.worldcup.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Team entity representing a FIFA World Cup team
 */
@Entity(tableName = "teams",
        indices = {
            @Index(value = "name", unique = true),
            @Index(value = "code", unique = true),
            @Index(value = "group_name")
        })
public class Team {
    
    @PrimaryKey
    private int id;
    
    @ColumnInfo(name = "name")
    private String name;
    
    @ColumnInfo(name = "code")
    private String code;
    
    @ColumnInfo(name = "group_name")
    private String group;
    
    @ColumnInfo(name = "played", defaultValue = "0")
    private int played;
    
    @ColumnInfo(name = "won", defaultValue = "0")
    private int won;
    
    @ColumnInfo(name = "drawn", defaultValue = "0")
    private int drawn;
    
    @ColumnInfo(name = "lost", defaultValue = "0")
    private int lost;
    
    @ColumnInfo(name = "goals_for", defaultValue = "0")
    private int goalsFor;
    
    @ColumnInfo(name = "goals_against", defaultValue = "0")
    private int goalsAgainst;
    
    @ColumnInfo(name = "goal_difference", defaultValue = "0")
    private int goalDifference;
    
    @ColumnInfo(name = "points", defaultValue = "0")
    private int points;
    
    @ColumnInfo(name = "qualified", defaultValue = "0")
    private boolean qualified;
    
    @ColumnInfo(name = "flag")
    private String flag;

    // Constructors
    public Team() {
    }

    public Team(int id, String name, String code, String group) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.group = group;
        this.played = 0;
        this.won = 0;
        this.drawn = 0;
        this.lost = 0;
        this.goalsFor = 0;
        this.goalsAgainst = 0;
        this.goalDifference = 0;
        this.points = 0;
        this.qualified = false;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public int getPlayed() {
        return played;
    }

    public void setPlayed(int played) {
        this.played = played;
    }

    public int getWon() {
        return won;
    }

    public void setWon(int won) {
        this.won = won;
    }

    public int getDrawn() {
        return drawn;
    }

    public void setDrawn(int drawn) {
        this.drawn = drawn;
    }

    public int getLost() {
        return lost;
    }

    public void setLost(int lost) {
        this.lost = lost;
    }

    public int getGoalsFor() {
        return goalsFor;
    }

    public void setGoalsFor(int goalsFor) {
        this.goalsFor = goalsFor;
    }

    public int getGoalsAgainst() {
        return goalsAgainst;
    }

    public void setGoalsAgainst(int goalsAgainst) {
        this.goalsAgainst = goalsAgainst;
    }

    public int getGoalDifference() {
        return goalDifference;
    }

    public void setGoalDifference(int goalDifference) {
        this.goalDifference = goalDifference;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public boolean isQualified() {
        return qualified;
    }

    public void setQualified(boolean qualified) {
        this.qualified = qualified;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    /**
     * Reset team statistics to zero
     */
    public void resetStatistics() {
        this.played = 0;
        this.won = 0;
        this.drawn = 0;
        this.lost = 0;
        this.goalsFor = 0;
        this.goalsAgainst = 0;
        this.goalDifference = 0;
        this.points = 0;
        this.qualified = false;
    }

    /**
     * Calculate goal difference
     */
    public void calculateGoalDifference() {
        this.goalDifference = this.goalsFor - this.goalsAgainst;
    }

    @Override
    public String toString() {
        return name + " (" + code + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Team team = (Team) o;
        return id == team.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
