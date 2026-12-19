package com.Models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;

@Entity
@Table(
        name = "contas",
        indexes = {
                @Index(name = "idx_contas_usuario_id", columnList = "usuario_id"),
                @Index(name = "idx_contas_vencimento", columnList = "vencimento")
        }
)
public class Conta implements Comparable<Conta> {

    public enum Situacao {
        NAO_PAGO,
        PAGO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "nome", nullable = false, length = 120)
    private String nome;

    @Column(name = "valor", nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(name = "vencimento", nullable = false)
    private LocalDate vencimento;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao", nullable = false, length = 20)
    private Situacao situacao;

    @Column(name = "categoria", length = 60)
    private String categoria;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    public Conta() {
        this.valor = BigDecimal.ZERO;
        this.situacao = Situacao.NAO_PAGO;
    }

    public Conta(Long id, Usuario usuario, String nome, BigDecimal valor,
                 LocalDate vencimento, Situacao situacao, String categoria, String observacoes) {
        this();
        this.id = id;
        this.usuario = usuario;
        this.nome = nome;
        this.valor = valor != null ? valor : BigDecimal.ZERO;
        this.vencimento = vencimento;
        this.situacao = situacao != null ? situacao : Situacao.NAO_PAGO;
        this.categoria = categoria;
        this.observacoes = observacoes;
    }

    @Override
    public int compareTo(Conta outra) {
        if (outra == null) {
            return 1;
        }
        return Comparator.comparing(Conta::getVencimento, Comparator.nullsLast(LocalDate::compareTo))
                .thenComparing(Conta::getSituacao, Comparator.nullsLast(Enum::compareTo))
                .thenComparing(Conta::getId, Comparator.nullsLast(Long::compareTo))
                .compare(this, outra);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Conta other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        Long usuarioId = usuario != null ? usuario.getId() : null;
        return "Conta{" +
                "id=" + id +
                ", usuarioId=" + usuarioId +
                ", nome='" + nome + '\'' +
                ", valor=" + valor +
                ", vencimento=" + vencimento +
                ", situacao=" + situacao +
                ", categoria='" + categoria + '\'' +
                '}';
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) {
        this.valor = valor != null ? valor : BigDecimal.ZERO;
    }

    public LocalDate getVencimento() { return vencimento; }
    public void setVencimento(LocalDate vencimento) { this.vencimento = vencimento; }

    public Situacao getSituacao() { return situacao; }
    public void setSituacao(Situacao situacao) {
        this.situacao = situacao != null ? situacao : Situacao.NAO_PAGO;
    }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
}