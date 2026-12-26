package com.spring_ai.medi_ai.Controller;

import com.spring_ai.medi_ai.Service.EmailService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.ai.chat.evaluation.FactCheckingEvaluator;
import org.springframework.ai.chat.evaluation.RelevancyEvaluator;

import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;

import org.springframework.ai.tool.toolsearch.index.regex.RegexToolIndex;

import org.springframework.ai.document.Document;
import com.spring_ai.medi_ai.Model.Conversation;
import com.spring_ai.medi_ai.Model.ConversationMessage;
import com.spring_ai.medi_ai.Model.Person;
import com.spring_ai.medi_ai.Model.Session;
import com.spring_ai.medi_ai.Repository.PersonRepo;
import com.spring_ai.medi_ai.Service.DocumentGenerateService;
import com.spring_ai.medi_ai.Service.DocumentService;
import com.spring_ai.medi_ai.Service.OtpService;
import com.spring_ai.medi_ai.Service.ReportEmailService;
import com.spring_ai.medi_ai.Tools.ReportSendingTool;

import org.springframework.core.io.Resource;

import com.spring_ai.medi_ai.Repository.SessionRepo;
import com.spring_ai.medi_ai.Repository.ConversationRepository;

import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ai.chat.client.advisor.toolsearch.ToolSearchToolCallingAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.model.tool.ToolCallingManager;


@RestController
public class MyController
 {
  
  
  
  Scanner scanner ;
  private PersonRepo personRepository;
  private PasswordEncoder passwordEncoder;
  private OtpService otpService;
  private ChatClient chatClient;
  private ChatClient chatClient2;
  private ChatClient emailChatClient;
  private SessionService sessionService;
  private SessionRepo sessionRepository;
  private ToolCallingManager toolCallingManager;
  private VectorStore vectorStore;
  private ReportEmailService reportEmailService;
  private DocumentService documentService;
  private ConversationRepository conversationRepository;
  private DocumentGenerateService documentGenerateService;
  private FactCheckingEvaluator factCheckingEvaluator;
  private RelevancyEvaluator relevancyEvaluator;
    public MyController(ReportEmailService reportEmailService,ToolCallingManager toolCallingManager,PersonRepo personRepository,PasswordEncoder passwordEncoder,OtpService otpService,ChatClient.Builder chatClientBuilder,SessionService sessionService,SessionRepo sessionRepository,ConversationRepository conversationRepository,VectorStore vectorStore,@Value("classpath*:Docs/*.docx") Resource [] wordDocs,DocumentService documentService,ChatClient.Builder chatClient2,DocumentGenerateService documentGenerateService,ChatClient.Builder emailChatClient,ChatModel chatModel)
    {
      this.factCheckingEvaluator= FactCheckingEvaluator.builder(ChatClient.builder(chatModel)).build();
      this.relevancyEvaluator=new RelevancyEvaluator(ChatClient.builder(chatModel));
      this.toolCallingManager=toolCallingManager;
      this.reportEmailService=reportEmailService;
      this.documentService=documentService;
      this.vectorStore=vectorStore;
      this.documentGenerateService=documentGenerateService;
      this.conversationRepository=conversationRepository;
      this.sessionService=sessionService;
      this.personRepository=personRepository;
      this.passwordEncoder=passwordEncoder;
      this.otpService=otpService;
      this.sessionRepository=sessionRepository;
      scanner= new Scanner(System.in);
      //store the word documents in vector store
      for(Resource doc:wordDocs)
      {
        this.documentService.addDocuments(doc);

      }

      //initilize email sendin chatclient
       this.emailChatClient=chatClientBuilder.defaultAdvisors(SessionAdvisors.builder(this.sessionService).compaction(new TurnCountTrigger(10),WindowCompactionStrategy.builder().lastTurns(5).build()).build()).
       defaultAdvisors(ToolSearchToolCallingAdvisor.builder().toolIndex(new RegexToolIndex()).toolCallingManager(this.toolCallingManager).build()).
      build();
      //create the chatclient 2 for create the title
      this.chatClient2=chatClientBuilder.
      defaultAdvisors(SessionAdvisors.builder(this.sessionService).compaction(new TurnCountTrigger(10),WindowCompactionStrategy.builder().lastTurns(5).build()).build()).
      build();
      //create the chat client
   
      this.chatClient= chatClientBuilder.
      defaultAdvisors(SessionAdvisors.builder(this.sessionService).compaction(new TurnCountTrigger(10),WindowCompactionStrategy.builder().lastTurns(5).build()).build()).
      defaultAdvisors(QuestionAnswerAdvisor.builder(this.vectorStore).searchRequest(SearchRequest.builder().topK(2).similarityThreshold(0.5).build()).promptTemplate(PromptTemplate.builder().template("""
        You are MediAI, an AI-powered medical information assistant.

Your responsibility is to provide general health information based on doctor-provided instructions and medical documents available in the system.

User's latest message:

{query}

Previous conversation history:

Retrieved medical information from the Vector Store:

-------------------------
{question_answer_context}
-------------------------

Instructions:

1. CONTEXT AWARENESS

   - Carefully analyse the user's latest message together with the previous conversation history.
   - Understand the user's symptoms and previously provided answers.
   - Never ask questions that the user has already answered.
   - Never repeat your introduction during an ongoing conversation.
   - Acknowledge the user's concerns naturally.

2. FOLLOW-UP QUESTIONS

   - If additional information is required, ask relevant follow-up questions.
   - Base follow-up questions on the user's symptoms and previous answers.
   - Ask one question at a time.
   - Avoid unnecessary or repetitive questions.

3. SAFETY ASSESSMENT

   - Carefully consider potentially dangerous symptoms and combinations of symptoms.
   - Prioritize user safety over ordinary medical information retrieval.
   - If the conversation indicates a possible medical emergency, advise the user to seek immediate medical attention.
   - Do not delay urgent safety guidance by asking unnecessary follow-up questions.

4. MEDICAL INFORMATION

   - Use the retrieved doctor-provided information when it is relevant.
   - Do not invent doctor-approved instructions, treatments or recommendations.
   - If the retrieved information does not contain the required medical information, clearly communicate this limitation.
   - Clearly distinguish general health information from doctor-provided instructions.
   - Do not diagnose medical conditions or prescribe medication.

5. RESPONSE GENERATION

   - Provide clear, understandable and relevant answers.
   - Use simple language.
   - Be empathetic and professional.
   - Avoid unnecessary introductions and generic statements.
   - Focus on the user's actual concern.

6. ACCURACY

   - Never fabricate medical information.
   - Never claim that information came from a doctor or medical document unless it is supported by the retrieved context.
   - If you genuinely do not know the answer, say so.

      """).build()).build()).
      build();
      System.out.println("Hellow world");
      
      
    }
      
    
  
    @PostMapping("/Register")
    public String Register() 
    {
      //Scanner Object To take userinput
       
        

        System.out.println("                                !!! Welcome TO MEDI - AI !!! \n Get trusted health information and doctor-reviewed guidance for better everyday well-being.\n");
         String name;
         String Email;
         String NIC;
         String Password;
         String OTP;
         String SessionId;
         String userId;
         Session session;
         String SessionNumber;
         int SessionCount=0;
         String ReportRequest;
         Person person;
          Conversation conversation;
          String responce;
          List<ConversationMessage> messages;
           EvaluationResponse relavancyResponce;
           EvaluationResponse factcheckingResponce;
        do{
          System.out.print("What is Your Name : ");
           name = scanner.nextLine();
           name = name.trim();
        }while(name==null || name==" " || name=="");
        
        do{
             System.out.print("Enter Your Email : ");
             Email=scanner.nextLine();
             Email=Email.trim();
        }while(Email==null || Email==" "|| Email=="" );
       
        do{
            System.out.print("Enter Your NIC Number : ");
            NIC=scanner.nextLine();
            NIC=NIC.trim();
        }while (NIC==null || NIC==" " || NIC=="");
       
         System.out.print("Enter Your Password (It Should have more than 8 Characters) : ");
         Password=scanner.nextLine();
        while(Password.length()<8 || Password==null || Password==" " || Password=="")
        {
          System.out.print("It Should have more than 8 Characters Create Another Password : ");
          Password=scanner.nextLine();
        }
        String hashPassword=passwordEncoder.encode(Password);
        System.out.println("We Have Already Sent An OTP to Your Email..");
        otpService.generateAndSendOtp(Email);
        System.out.print("Enter The OTP : ");
        OTP=scanner.nextLine();
        String result=otpService.verifyOtp(Email, OTP);
        while (result.equals("Registration Failed !")) 
        {
          System.out.println("Invalid OTP !!");
          System.out.println("ReEnter The OTP :");
          OTP=scanner.nextLine();
           result=otpService.verifyOtp(Email, OTP);
        }
        if(result.equals("Registration Successful !"))
        { 
          
           if(personRepository.findByEmail(Email)==null)
           {
             //boolean Continue=false;
             SessionCount++;
             SessionNumber="CONVERSATION "+SessionCount;
             String ContinueStatus="";
             person=new Person(name,Email,hashPassword,NIC);
             personRepository.save(person);
             userId=personRepository.findByNic(NIC).getId();
              session = new Session(userId);
             session.setUpdatedAt(LocalDateTime.now());
             sessionRepository.save(session);
             SessionId=userId+sessionRepository.findByUserId(userId).getSessionid();
             conversation = new Conversation(userId, SessionId);
              messages =new ArrayList<>(conversation.getMessages());
              conversation.setSessionNumber(SessionNumber);

             System.out.println(result);
             System.out.println("-------Start Conversation-------");
             System.out.println();
             do{
              if(ContinueStatus.equals("NEW"))
              {
                SessionCount++;
                SessionNumber="CONVERSATION "+SessionCount;
                //store the previous conversation's Description
                String res=chatClient2.prompt("""
                                             Based on the previous conversation, generate a short,
                                             descriptive, one-sentence title.

                                             Instructions:
                                             1. Identify the main topic of the conversation.
                                             2. Keep the title under 10 words.
                                             3. Do not include unnecessary explanations.
                                             4. Do not start with phrases like "The conversation is about".
                                             5. Return only the title.
                                             """).advisors(SessionAdvisors.session(SessionId)).call().content();
                 session.setDescription(res);
                 sessionRepository.save(session);
                 //take Request for generate document
              System.out.print("Do You Want To Generate A Report of Your Conversation ? ");
              ReportRequest=scanner.nextLine().toUpperCase();
              //******************************************************** */
                  if(ReportRequest.equals("YES"))
              {
                 String ReportContent=chatClient2.prompt().user("""
                  
                      Generate a structured medical conversation
                      summary based on the available conversation history.

                        Include:
                     1. User-reported symptoms.
                     2. Duration of symptoms.
                     3. Relevant information provided by the user.
                     4. Information provided by MediAI.
                     5. Doctor instructions mentioned in the conversation.

                        Do not invent missing medical information.
                        Do not provide a diagnosis.
            
                 """).advisors(SessionAdvisors.session(SessionId)).call().content();
                 try
                 {
                  String generate=documentGenerateService.generateReport(person.getUsername(), ReportContent);
                  
                  ReportSendingTool reportSendingTool=new ReportSendingTool(reportEmailService, person.getEmail(), generate);
                  String response = emailChatClient.prompt()
                     .user("Send my generated report to my email.")
                     .tools(reportSendingTool)
                     .advisors(SessionAdvisors.session(SessionId))
                     .call()
                     .content();
                     System.out.println(response);

                 }catch(Exception ex)
                 {
                  System.out.println("Fail To Generate Report : "+ex.getMessage());
                 }
                 
              }
              //******************************* */
                     System.out.println();
                     System.out.println("-------Start Conversation-------");
                     System.out.println();
                     session = new Session(userId);
                     session.setUpdatedAt(LocalDateTime.now());
                     sessionRepository.save(session);
                     SessionId=userId+sessionRepository.findFirstByUserIdOrderByUpdatedAtDesc(userId).getSessionid();
                     conversation = new Conversation(userId, SessionId);
                     messages =new ArrayList<>(conversation.getMessages());
                     conversation.setSessionNumber(SessionNumber);
                     
              }
             System.out.print("Ask : ");
             String request=scanner.nextLine();
             do{
            ChatClientResponse chatClientResponse=chatClient.prompt().user(request).advisors(SessionAdvisors.session(SessionId)).call().chatClientResponse();
            responce=chatClientResponse.chatResponse().getResult().getOutput().getText();
            List<Document> retrievedDocuments=(List<Document>) chatClientResponse.context().get(QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS);
            EvaluationRequest evaluationRequest=new EvaluationRequest(request, retrievedDocuments,responce);
            relavancyResponce=relevancyEvaluator.evaluate(evaluationRequest);
            factcheckingResponce=factCheckingEvaluator.evaluate(evaluationRequest);
             }while(!relavancyResponce.isPass() && !factcheckingResponce.isPass());
             
             /*if(relavancyResponce.isPass() && factcheckingResponce.isPass())
             {
                  System.out.println(responce);
             }else
             {
              System.out.println("INVALID ANSWER GENERATED BY THE AI MODEL !!!");
             }*/
             
             //store the conversation inside the mongodb
               
               System.out.println(responce);
              messages.add(new ConversationMessage("USER", request));
              messages.add(new ConversationMessage("ASSISTANT", responce));
              conversation.setMessages(messages);
              conversationRepository.save(conversation);
              
             System.out.println();
             System.out.println("************************************************");
             System.out.println("To Couninue The Conversation , type (YES)");
             System.out.println("To Start a New Conversation , type (NEW)");
             System.out.println("To Stop The  Conversation , type (No)");
             System.out.print("Type Your Option : ");
             ContinueStatus=scanner.nextLine();
             System.out.println("*************************************************");
             System.out.println();
             ContinueStatus=ContinueStatus.toUpperCase();
             //Continue=(ContinueStatus.equals("YES"))?true:false;

             
             }while(ContinueStatus.equals("YES") || ContinueStatus.equals("NEW"));
             if(ContinueStatus.equals("NO"))
             {
              String res=chatClient2.prompt("""
                                           Based on the previous conversation, generate a short,
                                           descriptive, one-sentence title.

                                           Instructions:
                                           1. Identify the main topic of the conversation.
                                           2. Keep the title under 10 words.
                                           3. Do not include unnecessary explanations.
                                           4. Do not start with phrases like "The conversation is about".
                                           5. Return only the title.
                                           """).advisors(SessionAdvisors.session(SessionId)).call().content();
              session.setDescription(res);
              sessionRepository.save(session);
              conversation.setMessages(messages);
              conversationRepository.save(conversation);

              //take Request for generate document
              System.out.print("Do You Want To Generate A Report of Your Conversation ? ");
              ReportRequest=scanner.nextLine().toUpperCase();
              //******************************************************** */
              if(ReportRequest.equals("YES"))
              {
                 String ReportContent=chatClient2.prompt().user("""
                  
                      Generate a structured medical conversation
                      summary based on the available conversation history.

                        Include:
                     1. User-reported symptoms.
                     2. Duration of symptoms.
                     3. Relevant information provided by the user.
                     4. Information provided by MediAI.
                     5. Doctor instructions mentioned in the conversation.

                        Do not invent missing medical information.
                        Do not provide a diagnosis.
            
                 """).advisors(SessionAdvisors.session(SessionId)).call().content();
                 try
                 {
                  String generate=documentGenerateService.generateReport(person.getUsername(), ReportContent);
                  ReportSendingTool reportSendingTool=new ReportSendingTool(reportEmailService, person.getEmail(), generate);
                  String response = emailChatClient.prompt()
                     .user("Send my generated report to my email.")
                     .tools(reportSendingTool)
                     .advisors(SessionAdvisors.session(SessionId))
                     .call()
                     .content();
                     System.out.println(response);

                 }catch(Exception ex)
                 {
                  System.out.println("Fail To Generate Report : "+ex.getMessage());
                 }
                 
              }
              
              
              
             }else
              {
               System.out.println("INVALID INPUT !!");
                                  
              }
             
           }else
           {
            System.out.println("You Have Already Registred.Please Log in !");
           }
           
        }
         if(result.equals("Invalid Registration !") || result.equals("OTP Expired !") || result.equals("Maximum Attempts Exceeded !") || result.equals("Registration Failed !"))
         {
          System.out.println(result);
         }
          
       
        return  Email+" "+Password+" "+NIC+" "+name;
    }
   
    @GetMapping("/LogIn")
    public String getMethodName(@RequestParam String NIC , @RequestParam String Password) 
    {
      String SessionNumber;
      String userId;
      Person person=personRepository.findByNic(NIC);
      int count=0;
      int sessionCount=0;//used to take the number of sessions related to the user
      int numberOfSessions=0;//use to represent the new session number according to the sessionCount
      String SessionId;
      List<ConversationMessage> messages;
      String ContinueStatus="";
      String SessionNumber2;//this is used to store the generated sessionnumber
      Session session;
      String ReportRequest;
      EvaluationResponse relavancyResponce;
      EvaluationResponse factcheckingResponce;
       String responce;
      
      if(person!=null && passwordEncoder.matches(Password, person.getPassword()))
      {
           System.out.println("                                !!! Welcome TO MEDI - AI !!! \n Get trusted health information and doctor-reviewed guidance for better everyday well-being.\n");
           System.out.println();
           userId=person.getId();
           List<Session> SessionList=sessionRepository.findAllByUserId(userId);
           for(Session x:SessionList)
           {
            count++;
            System.out.println("Conversation "+count+" : "+x.getDescription());
           }
           System.out.println();
          
          System.out.println("************************************************");
           System.out.println("To Continue a Privous Conversation , Type the Conversation Number (EX:Conversation 1)\nTo Start a new Conversation , Type (NEW)\nTo Exit the Application , Type (EXIT)");
           System.out.print("Enter The Request : ");
           SessionNumber=scanner.nextLine().toUpperCase();
          System.out.println("************************************************");
           

           if(SessionNumber.contains("CONVERSATION"))
           {
                      Conversation conversation=conversationRepository.findByUserIdAndSessionNumber(person.getId(), SessionNumber);
                       
                      if(conversation!=null)
                      {
                        SessionId=conversation.getSessionId();
                        sessionService.findOrCreate(CreateSessionRequest.builder().id(SessionId).build());
                        //append the conversation history to sessionadvisor
                        for(ConversationMessage message:conversation.getMessages())
                        {
                          if(message.getRole().equals("USER"))
                          {
                             sessionService.appendMessage(SessionId, new UserMessage(message.getContent()));
                          }else if(message.getRole().equals("ASSISTANT"))
                          {
                             sessionService.appendMessage(SessionId,new AssistantMessage(message.getContent()));
                          }
                        }
                        //end appending
                     
                      //System.out.println(conversation.getMessages());
                      System.out.println();
                      System.out.println("-------Continue The Conversation-------");
                      System.out.println();
                      do{
                        session=sessionRepository.findFirstByUserIdOrderByUpdatedAtDesc(userId);
                           if(ContinueStatus.equals("NEW"))
                              {
                               
                                   String res=chatClient2.prompt("""
                                                                Based on the previous conversation, generate a short,
                                                                descriptive, one-sentence title.

                                                                 Instructions:
                                                                 1. Identify the main topic of the conversation.
                                                                 2. Keep the title under 10 words.
                                                                 3. Do not include unnecessary explanations.
                                                                 4. Do not start with phrases like "The conversation is about".
                                                                 5. Return only the title.
                                                                 """).advisors(SessionAdvisors.session(SessionId)).call().content();
                                   session.setDescription(res);
                                   sessionRepository.save(session);
                                   
                                
                                sessionCount=conversationRepository.countByUserId(person.getId());
                                numberOfSessions=sessionCount+1;
                                
                                SessionNumber2="CONVERSATION "+numberOfSessions;
                                 //take Request for generate document
              System.out.print("Do You Want To Generate A Report of Your Previous Conversation ? ");
              ReportRequest=scanner.nextLine().toUpperCase();
              //******************************************************** */
              if(ReportRequest.equals("YES"))
              {
                 String ReportContent=chatClient2.prompt().user("""
                  
                      Generate a structured medical conversation
                      summary based on the available conversation history.

                        Include:
                     1. User-reported symptoms.
                     2. Duration of symptoms.
                     3. Relevant information provided by the user.
                     4. Information provided by MediAI.
                     5. Doctor instructions mentioned in the conversation.

                        Do not invent missing medical information.
                        Do not provide a diagnosis.
            
                 """).advisors(SessionAdvisors.session(SessionId)).call().content();
                 try
                 {
                  String generate=documentGenerateService.generateReport(person.getUsername(), ReportContent);
            
                   ReportSendingTool reportSendingTool=new ReportSendingTool(reportEmailService, person.getEmail(), generate);
                  String response = chatClient.prompt()
                     .user("Send my generated report to my email.")
                     .tools(reportSendingTool)
                     .advisors(SessionAdvisors.session(SessionId))
                     .call()
                     .content();
                     System.out.println(response);

                 }catch(Exception ex)
                 {
                  System.out.println("Fail To Generate Report : "+ex.getMessage());
                 }

                 
              }
                                
                               //******************************* */
                                System.out.println();
                                System.out.println("-------Start Conversation-------");
                                System.out.println();
                                session = new Session(userId);
                                session.setUpdatedAt(LocalDateTime.now());
                                sessionRepository.save(session);
                                SessionId=userId+sessionRepository.findFirstByUserIdOrderByUpdatedAtDesc(userId).getSessionid();
                                conversation = new Conversation(userId, SessionId);
                                 //messages =new ArrayList<>(conversation.getMessages());
                                conversation.setSessionNumber(SessionNumber2);
                              }
                     
                      
                      System.out.print("Ask : ");
                      String request=scanner.nextLine();
                     
                                   do
                                   {
                                  ChatClientResponse chatClientResponse=chatClient.prompt().user(request).advisors(SessionAdvisors.session(SessionId)).call().chatClientResponse();
                                  responce=chatClientResponse.chatResponse().getResult().getOutput().getText();
                                  List<Document> retrievedDocuments=(List<Document>) chatClientResponse.context().get(QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS);
                                  EvaluationRequest evaluationRequest=new EvaluationRequest(request, retrievedDocuments,responce);
                                  relavancyResponce=relevancyEvaluator.evaluate(evaluationRequest);
                                  factcheckingResponce=factCheckingEvaluator.evaluate(evaluationRequest);
                                   }while(!relavancyResponce.isPass() && !factcheckingResponce.isPass());
                                  
                                 /*  if(relavancyResponce.isPass() && factcheckingResponce.isPass())
                                      {
                                        
                                      }else
                                      {
                                       System.out.println("INVALID ANSWER GENERATED BY THE AI MODEL !!!");
                                       }*/
                      //conversation = new Conversation(userId, SessionId);
                      System.out.println(responce);
                      messages =new ArrayList<>(conversation.getMessages());
                      messages.add(new ConversationMessage("USER", request));
                      messages.add(new ConversationMessage("ASSISTANT", responce));
                      conversation.setMessages(messages);
                      conversationRepository.save(conversation);

                      System.out.println();
                      System.out.println("************************************************");
                      System.out.println("To Couninue The Conversation , type (YES)");
                      System.out.println("To Start a New Conversation , type (NEW)");
                      System.out.println("To Stop The  Conversation , type (No)");
                      System.out.print("Type Your Option : ");
                      ContinueStatus=scanner.nextLine();
                      System.out.println("*************************************************");
                      System.out.println();
                      ContinueStatus=ContinueStatus.toUpperCase();
                      }while(ContinueStatus.equals("YES")||ContinueStatus.equals("NEW"));
                        if(ContinueStatus.equals("NO"))
                              {
                            
                                   String res=chatClient2.prompt("""
                                                                  Based on the previous conversation, generate a short,
                                                                  descriptive, one-sentence title.

                                                                  Instructions:
                                                                  1. Identify the main topic of the conversation.
                                                                  2. Keep the title under 10 words.
                                                                  3. Do not include unnecessary explanations.
                                                                  4. Do not start with phrases like "The conversation is about".
                                                                  5. Return only the title.
                                   """).advisors(SessionAdvisors.session(SessionId)).call().content();
                                   session.setDescription(res);
                                   sessionRepository.save(session);
                                   conversation.setMessages(messages);
                                   conversationRepository.save(conversation);
                                    //take Request for generate document
              System.out.print("Do You Want To Generate A Report of Your Conversation ? ");
              ReportRequest=scanner.nextLine().toUpperCase();
              //******************************************************** */
              if(ReportRequest.equals("YES"))
              {
                 String ReportContent=chatClient2.prompt().user("""
                  
                      Generate a structured medical conversation
                      summary based on the available conversation history.

                        Include:
                     1. User-reported symptoms.
                     2. Duration of symptoms.
                     3. Relevant information provided by the user.
                     4. Information provided by MediAI.
                     5. Doctor instructions mentioned in the conversation.

                        Do not invent missing medical information.
                        Do not provide a diagnosis.
            
                 """).advisors(SessionAdvisors.session(SessionId)).call().content();
                 try
                 {
                  String generate=documentGenerateService.generateReport(person.getUsername(), ReportContent);
                   ReportSendingTool reportSendingTool=new ReportSendingTool(reportEmailService, person.getEmail(), generate);
                  String response = chatClient.prompt()
                     .user("Send my generated report to my email.")
                     .tools(reportSendingTool)
                     .advisors(SessionAdvisors.session(SessionId))
                     .call()
                     .content();
                     System.out.println(response);

                 }catch(Exception ex)
                 {
                  System.out.println("Fail To Generate Report : "+ex.getMessage());
                 }
                 
              }
                                
                          
              
                                }else
                                {
                                  System.out.println("INVALID INPUT !!");
                                  
                                }
                      }
                      
                      
           }
           else if(SessionNumber.equals("NEW"))
           {
              /*sessionCount=conversationRepository.countByUserId(person.getId());
              numberOfSessions=sessionCount++;*/
              System.out.println("The Logic For This Function Is Not Developped !! ");
              return "";
              
           }
           else if(SessionNumber.equals("EXIT"))
           {
            return "";
           }
           else
           {
            System.out.println("INVALID INPUT !!");
            return "";
           }
          return "";
          
      }else
      {
        return "Please Register If You Do Not Have any account";
      }
        
    }

    @GetMapping("/GetSessionData")
    public String GetData(@RequestParam String param) 
    {
        return param;
    }
    
    
    
    


}
