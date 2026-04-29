package com.evoting.model;

public class User {
    private int     userId;
    private String  name;
    private String  email;
    private String  password;   // hashed
    private boolean hasVoted;

    public User() { }

    public User(int userId, String name, String email, String password, boolean hasVoted) {
        this.userId   = userId;
        this.name     = name;
        this.email    = email;
        this.password = password;
        this.hasVoted = hasVoted;
    }

    public int     getUserId()                 { return userId;   }
    public void    setUserId(int userId)       { this.userId = userId; }
    public String  getName()                   { return name;     }
    public void    setName(String name)        { this.name = name; }
    public String  getEmail()                  { return email;    }
    public void    setEmail(String email)      { this.email = email; }
    public String  getPassword()               { return password; }
    public void    setPassword(String password){ this.password = password; }
    public boolean hasVoted()                  { return hasVoted; }
    public void    setHasVoted(boolean v)      { this.hasVoted = v; }

    @Override
    public String toString() {
        return "User{id=" + userId + ", name='" + name + "', email='" + email + "', hasVoted=" + hasVoted + "}";
    }
}
