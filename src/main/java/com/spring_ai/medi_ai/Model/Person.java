package com.spring_ai.medi_ai.Model;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;



@Document(collection = "persons")
public class Person 
{
    @Id
    private String id;
    
    private String username;
   
    private String email;
    
    private String password;
    
    private String nic;

    public Person(){}
    public Person(String username, String email,String password,String nic)
    {
     this.username=username;
     this.email=email;
     this.password=password;
     this.nic=nic;
    }
    public String getUsername()
    {
        return username;
    }
    public String getEmail()
    {
        return email;
    }
    public String getPassword()
    {
        return password;
    }
    public String getNic()
    {
        return nic;
    }
    public String getId()
    {
        return id;
    }

    
}
