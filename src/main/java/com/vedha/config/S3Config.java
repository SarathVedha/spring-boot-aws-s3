package com.vedha.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Data
@Slf4j
@Configuration
@ConfigurationProperties(prefix = "aws")
// Spring property source will not support yml reading by default
// Supports only properties files by default
@PropertySource(value = "classpath:aws.yml", factory = YamlPropertySourceFactory.class)
public class S3Config {

    private String region;

    private String accessKey;

    private String secretKey;

    private String s3BucketName;

    @Bean
    StaticCredentialsProvider initS3Credentials() {

        return StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey));
    }

    @Bean
    S3Client initS3Client(StaticCredentialsProvider initS3Credentials) {

        return S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(initS3Credentials)
                .build();
    }

    @Bean
    S3Presigner initS3Presigner(StaticCredentialsProvider initS3Credentials) {

        return S3Presigner.builder()
                .region(Region.of(region))
                .credentialsProvider(initS3Credentials)
                .build();
    }

    @Bean
    ApplicationRunner applicationRunner(S3Client initS3Client) {

        return args -> {

            log.warn("Default AWS Region: {}", Region.of(region));
            log.warn("Default S3 Bucket: {}", s3BucketName);

            initS3Client.listBuckets()
                    .buckets()
                    .forEach(bucket -> log.warn("Available S3 Bucket: {}", bucket));
        };
    }

}
