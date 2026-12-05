package domain;

import java.io.Serializable;

/**
 * Classe de regra de negócio do sistema: um item do cardápio de um bar.
 * Atributos: int (codigo), double (preco) e String (nome e categoria).
 */
public class ItemCardapio implements Serializable {

    private static final long serialVersionUID = 1L;

    private int codigo;
    private String nome;
    private String categoria;
    private double preco;

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }
}
