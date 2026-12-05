package br.edu.utfpr.td.tsi.pedidos.sqs;

import br.edu.utfpr.td.tsi.pedidos.model.Pedido;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.exception.SdkServiceException;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

@Component
public class PedidoSender {

    private static final Logger logger = LoggerFactory.getLogger(PedidoSender.class);
    private final Gson gson = new Gson();

    private final SqsClient sqsClient = ClienteSqs.getSqsClient();

    public void enviar(Pedido pedido) {
        try {
            pedido.setStatusPedido("CRIADO");

            String nomeFila = "pedidos-novos";
            SendMessageRequest request = SendMessageRequest.builder()
                    .queueUrl(nomeFila)
                    .messageBody(gson.toJson(pedido))
                    .build();

            sqsClient.sendMessage(request);
        } catch (SdkClientException e) {
            logger.error("Erro no cliente. Motivo: {}", e.getMessage());
        } catch (SdkServiceException e) {
            logger.error("Erro no servidor. Motivo: {}", e.getMessage());
        }
    }

}
