package com.evoting.model;

public class Vote {
    private int voteId;
    private int userId;
    private int candidateId;

    public Vote() { }

    public Vote(int voteId, int userId, int candidateId) {
        this.voteId      = voteId;
        this.userId      = userId;
        this.candidateId = candidateId;
    }

    public int  getVoteId()              { return voteId; }
    public void setVoteId(int voteId)    { this.voteId = voteId; }
    public int  getUserId()              { return userId; }
    public void setUserId(int userId)    { this.userId = userId; }
    public int  getCandidateId()         { return candidateId; }
    public void setCandidateId(int id)   { this.candidateId = id; }
}
