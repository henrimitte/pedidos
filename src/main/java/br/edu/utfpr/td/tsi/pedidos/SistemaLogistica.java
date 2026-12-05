package br.edu.utfpr.td.tsi.pedidos;

import br.edu.utfpr.td.tsi.pedidos.model.Pedido;
import br.edu.utfpr.td.tsi.pedidos.sqs.ClienteSqs;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.exception.SdkServiceException;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;

import java.util.List;

public class SistemaLogistica {
    private static final Logger logger = LoggerFactory.getLogger(SistemaLogistica.class);
    private static final Gson gson = new Gson();

    private static final String nomeFila = "pedidos-aprovados";
    private static final SqsClient sqsClient = ClienteSqs.getSqsClient();

    public static void main(String[] args) {
        logger.info("Iniciando Sistema de Logística");

        while (true) {
            try {
                ReceiveMessageRequest request = ReceiveMessageRequest.builder()
                        .queueUrl(nomeFila)
                        .waitTimeSeconds(20)
                        .build();

                ReceiveMessageResponse response = sqsClient.receiveMessage(request);
                List<Message> messages = response.messages();
                if (messages.isEmpty()) {
                    logger.info("Não existem mensagens na fila \"{}\"", nomeFila);
                } else {
                    for (Message msg : messages) {
                        Pedido pedido = gson.fromJson(msg.body(), Pedido.class);
                        logger.info("Pedido confirmado: {}", pedido);
                        deleteMessage(msg);
                    }
                }
            } catch (SdkClientException e) {
                logger.error("Erro no cliente. Motivo: {}", e.getMessage());
            } catch (SdkServiceException e) {
                logger.error("Erro no servidor. Motivo: {}", e.getMessage());
            }
        }
    }

    private static void deleteMessage(Message message) {
        String receiptHandle = message.receiptHandle();
        DeleteMessageRequest request = DeleteMessageRequest.builder()
                .queueUrl(nomeFila)
                .receiptHandle(receiptHandle)
                .build();
        try {
            sqsClient.deleteMessage(request);
            logger.info("Mensagem apagada com sucesso da fila \"{}\"", nomeFila);
        } catch (SqsException e) {
            logger.error("Nao foi possivel deletar a mensagem da fila. Motivo: {}", e.awsErrorDetails().errorMessage());
        }
    }
}
