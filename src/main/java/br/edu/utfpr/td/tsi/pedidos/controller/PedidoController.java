package br.edu.utfpr.td.tsi.pedidos.controller;

import br.edu.utfpr.td.tsi.pedidos.model.Pedido;
import br.edu.utfpr.td.tsi.pedidos.sqs.PedidoSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private PedidoSender pedidoSender;

    @Autowired
    public void setPedidoSender(PedidoSender pedidoSender) {
        this.pedidoSender = pedidoSender;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> cadastrarPedido(@RequestBody Pedido pedido) {
        pedidoSender.enviar(pedido);
        return ResponseEntity.noContent().build();
    }
}
