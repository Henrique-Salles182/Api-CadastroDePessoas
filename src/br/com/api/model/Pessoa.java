package br.com.api.model;

public class Pessoa {
    private Long id;
    private String nome;
    private Integer idade;

    public Pessoa(){
    }

    public Pessoa(Long id, String nome, Integer idade){
        this.id = id;
        this.nome = nome;
        this.idade = idade;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long novoId) {
        if(novoId == null){
            this.id = null;
            return;
        }

        if(novoId >= 0){
            this.id = novoId;
        }else{
            System.err.println("Id inv[alido] " + novoId);
        }
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String novoNome) {
        //isBlank() verifica se é nulo ou vazio ou só tem espaços
        if(novoNome == null || novoNome.isBlank()){
            System.err.println("Nome inválido: " + novoNome);
        }else{
            this.nome = novoNome;
        }         
    }

    public Integer getIdade() {
        return idade;
    }

    public void setIdade(Integer novaIdade) {
        if(novaIdade == null){
            this.idade = null;
            return;
        }

        if(novaIdade >= 0 && novaIdade <= 150){
            this.idade = novaIdade;
        }else{
            System.err.println("Idade inválida: " + novaIdade);
        }
    }
}
