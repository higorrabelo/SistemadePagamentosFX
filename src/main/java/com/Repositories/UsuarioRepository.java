package com.Repositories;

import com.Models.Conta;
import com.Models.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.math.BigDecimal;
import java.util.List;

public class UsuarioRepository {

    public Usuario salvar(Usuario usuario) {
    EntityManager em = JpaUtil.getEntityManager();
    EntityTransaction tx = em.getTransaction();
    try {
        tx.begin();
        if (usuario.getId() == null) {
            em.persist(usuario);
        } else {
            usuario = em.merge(usuario);
        }
        tx.commit();
        return usuario;
    } catch (RuntimeException e) {
        if (tx.isActive()) {
            tx.rollback();
        }
        throw e;
    } finally {
        em.close();
    }
}
    public List<Usuario> listarTodos() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT u FROM Usuario u ORDER BY u.nome", Usuario.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    public Usuario autenticar(String email, String senha) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Usuario> encontrados = em.createQuery(
                            "SELECT u FROM Usuario u WHERE LOWER(u.email) = LOWER(:email)",
                            Usuario.class)
                    .setParameter("email", email.trim())
                    .getResultList();

            if (encontrados.isEmpty()) {
                return null;
            }
            Usuario u = encontrados.get(0);
            return senha.equals(u.getSenha()) ? u : null;
        } finally {
            em.close();
        }
    }
    public Conta alterarSituacao(Long contaId, Conta.Situacao novaSituacao) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Conta conta = em.find(Conta.class, contaId);
            if (conta == null) {
                throw new IllegalArgumentException("Conta não encontrada: " + contaId);
            }

            Conta.Situacao anterior = conta.getSituacao();
            if (anterior == novaSituacao) {
                tx.commit();
                return conta;
            }

            Usuario usuario = em.find(Usuario.class, conta.getUsuario().getId());
            BigDecimal valor = conta.getValor() != null ? conta.getValor() : BigDecimal.ZERO;
            BigDecimal carteira = usuario.getCarteira() != null ? usuario.getCarteira() : BigDecimal.ZERO;

            if (anterior != Conta.Situacao.PAGO && novaSituacao == Conta.Situacao.PAGO) {
                // Se quiser bloquear saldo negativo, valide aqui antes de subtrair:
                // if (carteira.compareTo(valor) < 0) throw new IllegalStateException("Saldo insuficiente na carteira.");
                usuario.setCarteira(carteira.subtract(valor));
            } else if (anterior == Conta.Situacao.PAGO && novaSituacao != Conta.Situacao.PAGO) {
                usuario.setCarteira(carteira.add(valor));
            }

            conta.setSituacao(novaSituacao);
            em.merge(usuario);
            Conta atualizada = em.merge(conta);

            tx.commit();
            return atualizada;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}