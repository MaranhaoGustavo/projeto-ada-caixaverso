package com.scaletoinsight;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.BucketAlreadyExistsException;
import software.amazon.awssdk.services.s3.model.BucketAlreadyOwnedByYouException;

import java.net.URI;

@ApplicationScoped
public class S3Service {

    @ConfigProperty(name = "s3.endpoint")
    String endpoint;

    @ConfigProperty(name = "s3.bucket")
    String bucket;

    @ConfigProperty(name = "s3.prefix")
    String prefix;

    private S3Client s3Client;

    @PostConstruct
    void init() {
        s3Client = S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.US_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create("test", "test")))
                .forcePathStyle(true)
                .build();

        try {
            s3Client.createBucket(r -> r.bucket(bucket));
        } catch (BucketAlreadyExistsException | BucketAlreadyOwnedByYouException e) {
            // bucket já existe, ignora
        }
    }

    public void upload(Venda venda) {
        String key = prefix + "/" + venda.id + ".json";
        String json = String.format(
                """
                {"id":%d,"produto":"%s","valor":%s,"quantidade":%d,"criadoEm":"%s"}
                """,
                venda.id, venda.produto, venda.valor, venda.quantidade, venda.criadoEm);

        s3Client.putObject(r -> r.bucket(bucket).key(key), RequestBody.fromString(json));
    }
}
