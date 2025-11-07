package br.com.api.controller;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;

// O HttpHandler mais simples do mundo é uma classe que implementa a interface HttpHandler
// e seu método handle()
public class HelloController implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        System.out.println(">>> HELLOCONTROLLER FOI ACIONADO! <<<");
        // Definindo a resposta como "Hello, World!"
        String response = "Hello, World!";
        // Envia os cabeçalhos de resposta HTTP (código 200 OK e tamanho do corpo)
        exchange.sendResponseHeaders(200, response.getBytes().length);
        // Obtém o fluxo de saída do corpo da resposta
        OutputStream os = exchange.getResponseBody();
        // Escreve a resposta no fluxo de saída
        os.write(response.getBytes());
        // Fecha o fluxo de saída
        os.close();
    }
    
}
