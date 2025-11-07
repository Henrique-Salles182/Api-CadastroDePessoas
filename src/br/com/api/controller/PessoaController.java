package br.com.api.controller;

import com.sun.net.httpserver.HttpHandler;

import br.com.api.model.Pessoa;

import com.sun.net.httpserver.HttpExchange;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class PessoaController implements HttpHandler {

    //criacao de um banco de dados em memoria
    //usaremos o Map para poder encontrar as pessoas pelo id
    private static Map<Long, Pessoa> bancoDeDados = new HashMap<>();

    //um gerador simples de ids unicos
    private Long idAtual = 1L;

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        //loga para saber de qual caminho foi acessado o pessoacontroller
        String caminho = exchange.getRequestURI().getPath();
        System.out.println("PessoaController foi acionado pelo caminho: " + caminho);
        
        //logica para extrair o id da url ex /pessoas/3
        Long id = null;
        try{
            //faz a quebra do caminho
            String[] partes = caminho.split("/");   
            if(partes.length > 2){ //se for maior que 2 o id existe
                id = Long.parseLong(partes[2]);// pega o 1 e o converte para long
            } 
        }catch(NumberFormatException e){
            //esse bloco fica vazio porque se o que vier depois da barra nao for numero, o id fica nulo
        }
        System.out.println("ID extraido da URL: " + id);


        String metodo = exchange.getRequestMethod();
        System.out.println("PessoaController foi acionado pelo metodo: " + metodo);

        // O "switch" é a forma moderna e limpa de fazer "if-else if-else"
        switch (metodo) {
            case "GET":
                System.out.println("Requisicao GET recebida.");
                //aqui ele faz a verificacao se o id e nulo, se for nulo ele traz todas as pessoas
                if(id == null){
                    //inicia pegando a colecao de pessoas do banco de dados
                    var pessoas = bancoDeDados.values();
                    
                    //construir a resposta em formato JSON
                    StringBuilder respostaJson = new StringBuilder();
                    respostaJson.append("[");
                    
                    //itera pela colecao de pessoas
                    int i = 0;
                    for(Pessoa p : pessoas){
                        respostaJson.append("{");
                        respostaJson.append("\"id\": ").append(p.getId()).append(", ");
                        respostaJson.append("\"nome\": \"").append(p.getNome()).append("\", ");
                        respostaJson.append("\"idade\": ").append(p.getIdade());
                        respostaJson.append("}");
                        // a funcao .append() do stringbuilder e uma forma eficiente de concatenar strings em Java
                        //adiciona uma virgula se nao for a ultima pessoa
                        if(i < pessoas.size() - 1){
                            respostaJson.append(", ");
                        }
                        i++;
                        respostaJson.append("]");
                    }
                    //envia a resposta com o codigo 200 (OK)
                    enviarResposta(exchange, 200, respostaJson.toString());
                }else{
                    //aqui ele busca uma pessoa pelo id especifico dela, sela n'ao satifez o if de cima ela cai no else
                    System.out.println("Buscando pessoa com ID: " + id);
                    
                    //tenta encontrar a pessoa no banco de dados
                    Pessoa pessoa = bancoDeDados.get(id);
                    if (pessoa != null) {
                        // --- Pessoa Encontrada ---
                        // Precisamos serializar APENAS esta pessoa
                        StringBuilder jsonBuilder = new StringBuilder();
                        jsonBuilder.append("{");
                        jsonBuilder.append("\"id\":").append(pessoa.getId()).append(",");
                        jsonBuilder.append("\"nome\":\"").append(pessoa.getNome()).append("\",");
                        jsonBuilder.append("\"idade\":").append(pessoa.getIdade());
                        jsonBuilder.append("}");
                        
                        enviarResposta(exchange, 200, jsonBuilder.toString());
                        
                    } else {
                        // --- Pessoa Não Encontrada ---
                        // Retorna um erro 404
                        System.out.println("Pessoa com ID " + id + " nao encontrada.");
                        String resposta = "{\"erro\": \"Pessoa nao encontrada\"}";
                        enviarResposta(exchange, 404, resposta); // 404 = pessoa nao encontrada
                    }
                }
                break; //para parar o switch apos encontrar o caso correto

            case "POST":
                System.out.println("Requisicao POST recebida.");
                
                //ler o corpo da requisicao
                String corpoJson = lerCorpoRequisicao(exchange);
                System.out.println("Corpo da requisicao: " + corpoJson);
                
                //funcao para fazer a desserializacao do json simples
                Map<String, String> dados = parseJsonSimples(corpoJson);
                
                // pegar os dados do mapa 
                String nome = dados.get("nome");
                Integer idade = null;//a idade pode ser nula
                
                //e preciso tratar uma exececao aqui se a idade nao for 30 e sim trinta por exemplo
                try{
                    if (dados.containsKey("idade")){
                        //faz a conversao de string para inteiro
                        idade = Integer.parseInt(dados.get("idade"));
                    }
                }catch(NumberFormatException e){
                    // se der erro na conversao, loga o erro e envia uma resposta de erro ao cliente
                    System.err.println("Erro ao converter idade:" + dados.get("idade"));
                    
                    // envia uma resposta de erro 400 (Bad Request)
                    enviarResposta(exchange, 400, "{\"erro\": \"Idade deve ser um numero valido\"}");
                    return; //sai do metodo handle
                }
                // criacao de uma nova pessoa
                Pessoa novaPessoa = new Pessoa();
                novaPessoa.setNome(nome);
                novaPessoa.setIdade(idade);
                
                //gerar um id unico para a nova pessoa
                novaPessoa.setId(idAtual);
                bancoDeDados.put(idAtual, novaPessoa);//adiciona a nova pessoa no banco de dados
                idAtual++; //incrementa o id para a proxima pessoa
                
                // confirmacao de recebimento da rquisicao
                String jsonResposta = "{\"mensagem\": \"Pessoa criada com sucesso!\"}";
                enviarResposta(exchange, 200, jsonResposta);
                break;

            case "PUT":
                System.out.println("Requisicao PUT recebida.");
                // aqui faz a verificacao se o id e nulo pois o put precisa de um id para saber qual pessoa atualizar
                if (id == null) {
                    // o put precisa de um id valido
                    System.err.println("Requisicao PUT sem ID.");
                    enviarResposta(exchange, 400, "{\"erro\": \"PUT deve ser para um ID especifico (ex: /pessoas/1)\"}"); // 400 = Bad Request
                    break;
                }
                
                // aqui faz a busca da pessoa no banco de dados
                Pessoa pessoaParaAtualizar = bancoDeDados.get(id);
                
                //aqui faz a verificacao se o ide digitado realemente existe no banco de dados
                if (pessoaParaAtualizar == null) {
                    // se o id nao existir a pessoa nao e encontrada e ele retorna o erro 404
                    System.out.println("Pessoa com ID " + id + " nao encontrada para PUT.");
                    enviarResposta(exchange, 404, "{\"erro\": \"Pessoa nao encontrada\"}");
                    break;
                }
                
                // 2. Se encontrou, ler e parsear o corpo (como no POST)
                corpoJson = lerCorpoRequisicao(exchange);
                System.out.println("JSON de atualizacao recebido: " + corpoJson);
                dados = parseJsonSimples(corpoJson);
                
                // 3. Validar e atualizar os campos (try-catch, como no POST)
                try {
                    // Atualiza *apenas* os campos que vieram no JSON
                    if (dados.containsKey("nome")) {
                        pessoaParaAtualizar.setNome(dados.get("nome"));
                    }
                    if (dados.containsKey("idade")) {
                        idade = Integer.parseInt(dados.get("idade"));
                        pessoaParaAtualizar.setIdade(idade);
                    }
                    
                    System.out.println("Pessoa atualizada no banco: " + pessoaParaAtualizar.getNome());
                    
                    // 4. Enviar a resposta de sucesso (200 OK)
                    // (Idealmente, serializamos e enviamos o objeto atualizado de volta)
                    // Vamos apenas serializar o objeto atualizado como fizemos no GET/1
                    StringBuilder jsonBuilder = new StringBuilder();
                    jsonBuilder.append("{");
                    jsonBuilder.append("\"id\":").append(pessoaParaAtualizar.getId()).append(",");
                    jsonBuilder.append("\"nome\":\"").append(pessoaParaAtualizar.getNome()).append("\",");
                    jsonBuilder.append("\"idade\":").append(pessoaParaAtualizar.getIdade());
                    jsonBuilder.append("}");
                    
                    enviarResposta(exchange, 200, jsonBuilder.toString());
                    
                } catch (NumberFormatException e) {
                    System.err.println("Erro ao converter idade: " + dados.get("idade"));
                    enviarResposta(exchange, 400, "{\"erro\": \"Idade deve ser um numero valido\"}");
                }
                break;

            case "DELETE":
                System.out.println("Requisicao DELETE recebida.");
                // verifica se o id e nulo, pois o delete precisa de um id para saber qual pessoa deletar
                if (id == null) {
                    // o delete precisa de um id valido para poder deletar
                    System.err.println("Requisicao DELETE sem ID.");
                    enviarResposta(exchange, 400, "{\"erro\": \"DELETE deve ser para um ID especifico (ex: /pessoas/1)\"}");
                    break;
                }

                // faz a busca da pessoa no banco
                Pessoa pessoaParaDeletar = bancoDeDados.get(id);
                
                if (pessoaParaDeletar == null) {
                    // faz a verificacao do id, se ele nao existir ele retorna o erro 404
                    System.out.println("Pessoa com ID " + id + " nao encontrada para DELETE.");
                    enviarResposta(exchange, 404, "{\"erro\": \"Pessoa nao encontrada\"}");
                    
                } else {
                    // se o id passar na verificacao ele deleta a pessoa do banco
                    bancoDeDados.remove(id);
                    System.out.println("Pessoa deletada do banco: " + pessoaParaDeletar.getNome());
                    
                    // Envia resposta de sucesso (204 No Content) 204 não deve ter corpo na resposta, então enviamos tamanho -1 ou 0.
                    exchange.sendResponseHeaders(204, -1); // 204 = No Content
                    exchange.close(); // Fecha a troca
                }
                break;

            default:
                System.out.println("Metodo nao suportado: " + metodo);
                enviarResposta(exchange, 405, "Metodo nao suportado.");
                break;
        }
    }

    //criacao de um metodo universal privado para poder gerar as respostas do get,post,put e delete
    private void enviarResposta(HttpExchange exchange, int statusDoCodigo, String resposta) throws IOException {
        // Envia os cabeçalhos de resposta HTTP(200, 404, 405), define o codifo de status e o tamanho da resposta
        exchange.sendResponseHeaders(statusDoCodigo, resposta.getBytes().length);

        // Obtém o fluxo de saída do corpo da resposta
        OutputStream os = exchange.getResponseBody();

        // Escreve a resposta no fluxo de saída
        os.write(resposta.getBytes());

        // Fecha o fluxo de saída
        os.close();
    }

    //criacao de motodo universal para ler o corpo da requisicao
    private String lerCorpoRequisicao(HttpExchange exchange) throws IOException{
        // primeiro ele pega o canal de entrada dda requisicao
        InputStream is = exchange.getRequestBody();

        // um tradutor simples para traduzir o bytes em carateres
        InputStreamReader isr = new InputStreamReader(is, "utf-8");
        
        // um leitor simples usando o buffer para ler os caracteres
        BufferedReader br = new BufferedReader(isr);

        // um coletor que pegar as linhas lidas e junta elas em uma unica strig
        String corpo = br.lines().collect(Collectors.joining("\n"));

        // agora tenho que fechar tudo o que foi aberto e retornar o corpo que foi lido
        br.close();
        isr.close();
        is.close();
        return corpo;
    }

    //Converte (deserializa) uma String JSON simples em um Map<String, String>.
    private Map<String, String> parseJsonSimples(String jason){
        Map<String, String> resultado = new HashMap<>();
        
        //Limpa a string removendo chaves, aspas e espacos 
        String jsonLimpo = jason.replace("{", "")
                                .replace("}", "")
                                .replace("\"", "")
                                .trim();
        //Separa os para chave-valor
        String[] pares = jsonLimpo.split(",");
        
        //Itera pelos pares
        for (String par : pares){
            //separa a chave do valor
            String[] chaveValor = par.split(":");
            if (chaveValor.length == 2){
                String chave = chaveValor[0].trim();
                String valor = chaveValor[1].trim();
                resultado.put(chave, valor);
            }
        }
        return resultado;
    }
}
