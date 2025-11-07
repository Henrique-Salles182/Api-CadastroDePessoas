package br.com.api;

import com.sun.net.httpserver.HttpServer;

import br.com.api.controller.PessoaController;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Programa {
    public static void main(String[] args){
        try{
            // Criando o servidor HTTP na porta 8080
            HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
            // Adicionando o handler para a raiz "/"
            server.createContext("/pessoas", new PessoaController());
            // Iniciando o servidor
            server.start();
            // Imprimindo uma mensagem no console
            System.out.println("Server started on port 8080");  
        } catch (IOException e){
            e.printStackTrace();
        }
    }
}
