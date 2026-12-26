package com.spring_ai.medi_ai.Model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "Sessions")
public class Session 
{
    @Id
    private String sessionid;
    private String userId;
    private String description;
    private LocalDateTime updatedAt;
    public Session(String userId)
    {
        
        this.userId=userId;
        
    }
    public String getUserId()
    {
        return this.userId;
    
    }
    public String getDescription()
    {
        return description;
    }
    public void setDescription(String description)
    {
        this.description=description;
    }
    public String getSessionid()
    {
        return this.sessionid;
    
    }
    public void setUpdatedAt(LocalDateTime UpdateAt)
    {
        this.updatedAt=UpdateAt;
    }
}
