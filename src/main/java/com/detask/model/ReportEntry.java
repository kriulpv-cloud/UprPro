package com.detask.model;

public class ReportEntry {
    private String memberEmail;
    private String memberRole;
    private int resolvedTasks;
    private int inProgressTasks;

    public ReportEntry() {}

    public ReportEntry(String memberEmail, String memberRole, int resolvedTasks, int inProgressTasks) {
        this.memberEmail = memberEmail;
        this.memberRole = memberRole;
        this.resolvedTasks = resolvedTasks;
        this.inProgressTasks = inProgressTasks;
    }

    public String getMemberEmail() { return memberEmail; }
    public void setMemberEmail(String memberEmail) { this.memberEmail = memberEmail; }

    public String getMemberRole() { return memberRole; }
    public void setMemberRole(String memberRole) { this.memberRole = memberRole; }

    public int getResolvedTasks() { return resolvedTasks; }
    public void setResolvedTasks(int resolvedTasks) { this.resolvedTasks = resolvedTasks; }

    public int getInProgressTasks() { return inProgressTasks; }
    public void setInProgressTasks(int inProgressTasks) { this.inProgressTasks = inProgressTasks; }
}
