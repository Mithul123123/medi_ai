package com.spring_ai.medi_ai.Repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.spring_ai.medi_ai.Model.EmailVerification;

public interface EmailVerificationRepo extends MongoRepository<EmailVerification, String> 
{
    
}
