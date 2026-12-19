package com.Repositories;

import com.Models.Conta;
import com.Models.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class ContaRepository {

    public Conta salvar(Conta conta) {
        if (conta == null) {
            throw new IllegalArgumentException("Conta não pode ser nula.");
        }
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Conta gerenciada;
            if (conta.getId() == null) {
                if (conta.getUsuario() != null && conta.getUsuario().getId() != null) {
                    Usuario usuarioRef = em.getReference(Usuario.class, conta.getUsuario().getId());
                    conta.setUsuario(usuarioRef);
                }
                em.persist(conta);
                gerenciada = conta;
            } else {
                gerenciada = em.merge(conta);
            }

            em.getTransaction().commit();
            return gerenciada;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Conta> buscarPorId(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Conta.class, id));
        } finally {
            em.close();
        }
    }

    public List<Conta> listarTodas() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<Conta> query = em.createQuery(
                    "SELECT c FROM Conta c JOIN FETCH c.usuario ORDER BY c.vencimento ASC, c.situacao ASC, c.id ASC",
                    Conta.class
            );
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Conta> listarPorUsuario(Long usuarioId) {
        if (usuarioId == null) {
            return List.of();
        }
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<Conta> query = em.createQuery(
                    "SELECT c FROM Conta c WHERE c.usuario.id = :usuarioId ORDER BY c.vencimento ASC, c.situacao ASC, c.id ASC",
                    Conta.class
            );
            query.setParameter("usuarioId", usuarioId);
            return query.getResultList();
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

            Conta.Situacao anterior = conta.getSituacao() != null ? conta.getSituacao() : Conta.Situacao.NAO_PAGO;
            if (anterior == novaSituacao) {
                tx.commit();
                return conta;
            }

            Usuario usuario = em.find(Usuario.class, conta.getUsuario().getId());
            BigDecimal carteira = usuario.getCarteira() != null ? usuario.getCarteira() : BigDecimal.ZERO;
            BigDecimal valor = conta.getValor() != null ? conta.getValor() : BigDecimal.ZERO;

            if (anterior != Conta.Situacao.PAGO && novaSituacao == Conta.Situacao.PAGO) {
                if (carteira.compareTo(valor) < 0) {
                    throw new IllegalStateException(
                            "Saldo insuficiente na carteira (R$ " + carteira.toPlainString() +
                            ") para pagar a conta de R$ " + valor.toPlainString() + "."
                    );
                }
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

    public void excluir(Conta conta) {
        if (conta == null || conta.getId() == null) {
            return;
        }
        excluirPorId(conta.getId());
    }

    public void excluirPorId(Long id) {
        if (id == null) {
            return;
        }
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Conta conta = em.find(Conta.class, id);
            if (conta != null) {
                em.remove(conta);
            }
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public Conta salvarEdicaoComCarteira(Conta contaEditada) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Conta atual = em.find(Conta.class, contaEditada.getId());
            if (atual == null) {
                throw new IllegalArgumentException("Conta não encontrada: " + contaEditada.getId());
            }

            Usuario usuario = em.find(Usuario.class, atual.getUsuario().getId());
            BigDecimal carteira = usuario.getCarteira() != null ? usuario.getCarteira() : BigDecimal.ZERO;

            Conta.Situacao sitAntiga = atual.getSituacao() != null ? atual.getSituacao() : Conta.Situacao.NAO_PAGO;
            Conta.Situacao sitNova = contaEditada.getSituacao() != null ? contaEditada.getSituacao() : Conta.Situacao.NAO_PAGO;

            BigDecimal valorAntigo = atual.getValor() != null ? atual.getValor() : BigDecimal.ZERO;
            BigDecimal valorNovo = contaEditada.getValor() != null ? contaEditada.getValor() : BigDecimal.ZERO;

            if (sitAntiga != Conta.Situacao.PAGO && sitNova == Conta.Situacao.PAGO) {
                carteira = carteira.subtract(valorNovo);
            } else if (sitAntiga == Conta.Situacao.PAGO && sitNova != Conta.Situacao.PAGO) {
                carteira = carteira.add(valorAntigo);
            } else if (sitAntiga == Conta.Situacao.PAGO && sitNova == Conta.Situacao.PAGO) {
                // Se mudou o valor de uma conta que já estava paga, ajusta só a diferença
                carteira = carteira.subtract(valorNovo.subtract(valorAntigo));
            }

            usuario.setCarteira(carteira);
            em.merge(usuario);

            atual.setNome(contaEditada.getNome());
            atual.setValor(valorNovo);
            atual.setVencimento(contaEditada.getVencimento());
            atual.setSituacao(sitNova);
            atual.setCategoria(contaEditada.getCategoria());
            atual.setObservacoes(contaEditada.getObservacoes());

            Conta salva = em.merge(atual);
            tx.commit();
            return salva;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

}