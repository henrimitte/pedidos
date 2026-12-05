package br.edu.utfpr.td.tsi.pedidos.sqs;

import software.amazon.awssdk.auth.credentials.ProfileCredentialsProvider;
import software.amazon.awssdk.services.sqs.SqsClient;

public class ClienteSqs {

    private static final ProfileCredentialsProvider credentialsProvider = ProfileCredentialsProvider.builder().build();

    private static final SqsClient sqsClient = SqsClient.builder()
            .credentialsProvider(credentialsProvider)
            .build();

    public static SqsClient getSqsClient() {
        return sqsClient;
    }
}
