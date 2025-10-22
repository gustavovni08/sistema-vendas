package dao;

import model.ProdutoVenda;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateUtil;

import java.util.List;

public class ProdutoVendaDAO {

    public void salvar(ProdutoVenda produtoVenda) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(produtoVenda);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public void atualizar(ProdutoVenda produtoVenda) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(produtoVenda);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public void deletar(ProdutoVenda produtoVenda) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.remove(produtoVenda);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public ProdutoVenda buscarPorId(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(ProdutoVenda.class, id);
        }
    }

    public List<ProdutoVenda> listarTodos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from ProdutoVenda", ProdutoVenda.class).list();
        }
    }

    public List<ProdutoVenda> listarPorVenda(int idVenda) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select pv from ProdutoVenda pv "
                                    + "join fetch pv.produto "
                                    + "where pv.venda.id = :idVenda",
                            ProdutoVenda.class)
                    .setParameter("idVenda", idVenda)
                    .list();
        }
    }

    public List<ProdutoVenda> listarPorPeriodo(java.time.LocalDate dataInicio, java.time.LocalDate dataFim) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Converte LocalDate para LocalDateTime no início e fim do dia
            java.time.LocalDateTime inicio = dataInicio.atStartOfDay();
            java.time.LocalDateTime fim = dataFim.atTime(23, 59, 59);

            return session.createQuery(
                            "select pv from ProdutoVenda pv " +
                                    "join fetch pv.produto " +
                                    "join fetch pv.venda v " +
                                    "where v.dataHora between :inicio and :fim", ProdutoVenda.class)
                    .setParameter("inicio", inicio)
                    .setParameter("fim", fim)
                    .list();
        }
    }

}
