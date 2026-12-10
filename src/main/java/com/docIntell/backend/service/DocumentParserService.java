package com.docIntell.backend.service;

import com.docIntell.backend.exception.DocumentProcessException;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class DocumentParserService {

    private final static Logger log= LoggerFactory.getLogger(DocumentParserService.class);

    public List<Document> parse(MultipartFile file) {

        String fileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "Document";
        String contentType = file.getContentType() != null ? file.getContentType().toLowerCase() : "";

        try{

         Resource resource = new ByteArrayResource(file.getBytes()){
             @Override
             public @Nullable String getFilename() {
                 return super.getFilename();
             }
         };

         if(fileName.toLowerCase().endsWith(".pdf") || contentType.contains("pdf")){
             return parsePdf(resource);
         }else{
             return parseGenericFile(resource);
         }



        }catch(IOException e){
            log.error("FAILED to read the file bytes: {}", fileName, e);
            throw new DocumentProcessException("FAILED to read the file uploaded"+fileName, e);
        } catch (Exception e) {
            log.error("Error at Document Parsing: {}", fileName, e);
            throw new DocumentProcessException("Error at Document Parsing: "+fileName, e);
        }
    }

    private List<Document> parseGenericFile(Resource resource) {

        PdfDocumentReaderConfig config = PdfDocumentReaderConfig.builder()
                .withPageBottomMargin(0)
                .withPageTopMargin(0)
                .build();

        PagePdfDocumentReader documentReader = new PagePdfDocumentReader(resource,config);
        return documentReader.read();

    }

    private List<Document> parsePdf(Resource resource) {
        TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(resource);
        return  tikaDocumentReader.read();
    }
}
