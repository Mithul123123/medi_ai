package com.spring_ai.medi_ai.Repository;
import com.spring_ai.medi_ai.Model.Person;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;



public interface PersonRepo extends MongoRepository<Person, String> 
{
     Person findByNic(String nic);
     Person  findByPassword(String password);
     Person findByNicAndPassword(String nic, String password);
     Person findByEmail(String email);

    
} 
