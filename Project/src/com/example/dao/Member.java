package com.example.dao;

public class Member {

    private int membershipId;
    private String tier;

    public Member(int membershipId, String tier) {
        this.membershipId = membershipId;
        this.tier = tier;
    }

    public int getMembershipId() {
        return membershipId;
    }

    public String getTier() {
        return tier;
    }

    public void setTier(String tier) {
        this.tier = tier;
    }

    @Override
    public String toString() {
        return "Member{" +
                "membershipId=" + membershipId +
                ", tier='" + tier + '\'' +
                '}';
    }
}