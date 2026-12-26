package com.spring_ai.medi_ai.Repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.spring_ai.medi_ai.Model.Conversation;
import com.spring_ai.medi_ai.Model.Session;
import java.util.List;


public interface SessionRepo extends MongoRepository<Session,String>
 {
    Session findByUserId(String userId);
    Session findFirstByUserIdOrderByUpdatedAtDesc(String userId);
    List<Session> findAllByUserId(String userId);
    Session  findBySessionid(String sessionid);
   
    
}
