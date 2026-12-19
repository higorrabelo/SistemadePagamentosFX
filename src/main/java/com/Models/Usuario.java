package com.Models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "usuarios")
public class Usuario implements Comparable<Usuario> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false, length = 120)
    private String nome;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "senha", nullable = false, length = 255)
    private String senha; // Armazene sempre hash (ex.: BCrypt)

    @Column(name = "data_nascimento")
    private LocalDate dataNascimento;

    @Column(name = "endereco", columnDefinition = "TEXT")
    private String endereco;

    @Column(name = "renda_mensal", nullable = false, precision = 12, scale = 2)
    private BigDecimal rendaMensal;

    @Column(name = "carteira", nullable = false, precision = 12, scale = 2)
    private BigDecimal carteira;

    @Column(name = "ativo", nullable = false)
    private boolean ativo;

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Conta> contas = new ArrayList<>();

    public Usuario() {
        this.rendaMensal = BigDecimal.ZERO;
        this.carteira = BigDecimal.ZERO;
        this.ativo = true;
        this.dataCriacao = LocalDateTime.now();
    }

    public Usuario(Long id, String nome, String email, String senha, LocalDate dataNascimento,
                   String endereco, BigDecimal rendaMensal, BigDecimal carteira) {
        this();
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.dataNascimento = dataNascimento;
        this.endereco = endereco;
        this.rendaMensal = rendaMensal != null ? rendaMensal : BigDecimal.ZERO;
        this.carteira = carteira != null ? carteira : BigDecimal.ZERO;
    }

    public void adicionarConta(Conta conta) {
        contas.add(conta);
        conta.setUsuario(this);
    }

    public void removerConta(Conta conta) {
        contas.remove(conta);
        conta.setUsuario(null);
    }

    @Override
    public int compareTo(Usuario outro) {
        if (outro == null) {
            return 1;
        }
        return Comparator.comparing(Usuario::getNome, Comparator.nullsLast(String::compareToIgnoreCase))
                .thenComparing(Usuario::getId, Comparator.nullsLast(Long::compareTo))
                .compare(this, outro);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Usuario other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", email='" + email + '\'' +
                ", dataNascimento=" + dataNascimento +
                ", rendaMensal=" + rendaMensal +
                ", carteira=" + carteira +
                ", ativo=" + ativo +
                ", dataCriacao=" + dataCriacao +
                '}';
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }

    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }

    public BigDecimal getRendaMensal() { return rendaMensal; }
    public void setRendaMensal(BigDecimal rendaMensal) {
        this.rendaMensal = rendaMensal != null ? rendaMensal : BigDecimal.ZERO;
    }

    public BigDecimal getCarteira() { return carteira; }
    public void setCarteira(BigDecimal carteira) {
        this.carteira = carteira != null ? carteira : BigDecimal.ZERO;
    }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }

    public List<Conta> getContas() { return contas; }
    public void setContas(List<Conta> contas) { this.contas = contas; }
}