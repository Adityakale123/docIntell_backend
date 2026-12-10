package com.docIntell.backend.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
@Getter
@Setter
public class AppProperties {

    private RagProperties rag = new RagProperties();
    private CorsProperties cors = new CorsProperties();

    @NoArgsConstructor
    @Setter
    @AllArgsConstructor
    @Getter
    public static class CorsProperties{
        private String allowedOrigins="*";
        private String allowedHeaders="*";
        private String allowedMethods="GET,POST,PUT,DELETE,OPTIONS,PATCH";

    }


    @NoArgsConstructor
    @Setter
    @AllArgsConstructor
    @Getter
    public static class RagProperties{
        private int chunkSize=600;
        private int minCHunkSizeChars=350;
        private int minChunkLengthToEmbed=5;
        private int maxNumChunks=1000;
//        private int chunkOverlap=100;
        private int topK=5;
        private double similarityThreshold=0.0;
    }

}
