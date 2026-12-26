package com.spring_ai.medi_ai.Service;

import java.util.List;

import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.core.io.Resource;
import org.springframework.ai.document.Document;

@Service
public class DocumentService 
{
    private VectorStore vectorStore;
    public DocumentService(VectorStore vectorStore)
    {
        this.vectorStore=vectorStore;
    }

    //create chunks , embding and store in the vector Store
    public void addDocuments(Resource wordResource)
    {
        TikaDocumentReader reader=new TikaDocumentReader(wordResource);
        TokenTextSplitter splitter=TokenTextSplitter.builder().withChunkSize(800).withChunkOverlap(100).build();
        List<Document> chunks=splitter.apply(reader.get());
        vectorStore.write(chunks);
    }
    
}
