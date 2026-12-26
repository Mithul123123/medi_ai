package com.spring_ai.medi_ai.Repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.spring_ai.medi_ai.Model.Conversation;
import java.util.List;


public interface ConversationRepository extends MongoRepository<Conversation, String> {

    Conversation findByUserIdAndSessionId(String userId,String sessionId);
    Conversation findByUserIdAndSessionNumber(String userId, String sessionNumber);
    Conversation  findByUserId(String userId);
    int countByUserId(String userId);
}
