package ec.restaurante.persistence;

import ec.restaurante.model.*;
import jakarta.persistence.*;
import java.util.*;

public class InventarioRepository {

    public long totalProductos() {
        EntityManager e = JpaUtil.em();
        try {
            return e.createQuery("SELECT COUNT(p) FROM Producto p", Long.class).getSingleResult();
        } finally {
            e.close();
        }
    }
    // JPQL con filtros, ordenamiento y paginación en base de datos.

    public List<Producto> buscarProductos(String texto, Long categoria, int pagina, int tamano) {
        EntityManager e = JpaUtil.em();
        try {
            return e.createQuery("SELECT p FROM Producto p JOIN FETCH p.categoria WHERE (:texto='' OR LOWER(p.nombre) LIKE :patron) AND (:categoria IS NULL OR p.categoria.id=:categoria) ORDER BY p.id ASC", Producto.class).setParameter("texto", texto == null ? "" : texto.trim().toLowerCase()).setParameter("patron", "%" + (texto == null ? "" : texto.trim().toLowerCase()) + "%").setParameter("categoria", categoria).setFirstResult(Math.max(0, pagina) * tamano).setMaxResults(tamano + 1).getResultList();
        } finally {
            e.close();
        }
    }

    public List<Categoria> categorias() {
        EntityManager e = JpaUtil.em();
        try {
            return e.createQuery("SELECT c FROM Categoria c ORDER BY c.nombre", Categoria.class).getResultList();
        } finally {
            e.close();
        }
    }

    public List<Usuario> usuarios() {
        EntityManager e = JpaUtil.em();
        try {
            return e.createQuery("SELECT u FROM Usuario u ORDER BY u.nombre", Usuario.class).getResultList();
        } finally {
            e.close();
        }
    }

    public List<Producto> bajoStock() {
        EntityManager e = JpaUtil.em();
        try {
            return e.createQuery("SELECT p FROM Producto p JOIN FETCH p.categoria WHERE p.stock<=p.stockMinimo ORDER BY p.stock ASC", Producto.class).getResultList();
        } finally {
            e.close();
        }
    }

    public List<MovimientoInventario> movimientos() {
        EntityManager e = JpaUtil.em();
        try {
            return e.createQuery("SELECT m FROM MovimientoInventario m JOIN FETCH m.usuario ORDER BY m.fecha DESC", MovimientoInventario.class).setMaxResults(100).getResultList();
        } finally {
            e.close();
        }
    }

    public Producto producto(Long id) {
        EntityManager e = JpaUtil.em();
        try {
            return e.createQuery("SELECT p FROM Producto p JOIN FETCH p.categoria LEFT JOIN FETCH p.detalle WHERE p.id=:id", Producto.class).setParameter("id", id).getSingleResult();
        } finally {
            e.close();
        }
    }

    public Usuario usuario(Long id) {
        EntityManager e = JpaUtil.em();
        try {
            return e.find(Usuario.class, id);
        } finally {
            e.close();
        }
    }

    public void guardarProducto(Producto p, Long uid, boolean nuevo) {
        EntityManager e = JpaUtil.em();
        EntityTransaction t = e.getTransaction();
        try {
            t.begin();
            Usuario u = e.find(Usuario.class, uid);
            Producto managed;
            if (nuevo) {
                e.persist(p);
                managed = p;
            } else {
                managed = e.merge(p);
            }
            e.flush();
            e.persist(new MovimientoInventario(nuevo ? "Creación" : "Actualización", managed.getStock(), managed, u));
            t.commit();
        } catch (RuntimeException x) {
            if (t.isActive()) {
                t.rollback();
            }
            throw x;
        } finally {
            e.close();
        }
    }

    public void eliminarProducto(Long id, Long uid) {
        EntityManager e = JpaUtil.em();
        EntityTransaction t = e.getTransaction();
        try {
            t.begin();
            Producto p = e.find(Producto.class, id);
            Usuario u = e.find(Usuario.class, uid);
            if (p != null) {
                e.persist(new MovimientoInventario("Eliminación", p.getStock(), p, u));
                e.flush();
                e.createQuery("UPDATE MovimientoInventario m SET m.producto=NULL WHERE m.producto.id=:id").setParameter("id", id).executeUpdate();
                e.remove(p);
            }
            t.commit();
        } catch (RuntimeException x) {
            if (t.isActive()) {
                t.rollback();
            }
            throw x;
        } finally {
            e.close();
        }
    }

    public void guardarUsuario(Usuario u) {
        EntityManager e = JpaUtil.em();
        EntityTransaction t = e.getTransaction();
        try {
            t.begin();
            if (u.getId() == null) {
                e.persist(u);
            } else {
                e.merge(u);
            }
            t.commit();
        } catch (RuntimeException x) {
            if (t.isActive()) {
                t.rollback();
            }
            throw x;
        } finally {
            e.close();
        }
    }

    public void eliminarUsuario(Long id) {
        EntityManager e = JpaUtil.em();
        EntityTransaction t = e.getTransaction();
        try {
            t.begin();
            Usuario u = e.find(Usuario.class, id);
            if (e.createQuery("SELECT COUNT(m) FROM MovimientoInventario m WHERE m.usuario.id=:id", Long.class).setParameter("id", id).getSingleResult() > 0) {
                throw new IllegalStateException();
            }
            if (u != null) {
                e.remove(u);
            }
            t.commit();
        } catch (RuntimeException x) {
            if (t.isActive()) {
                t.rollback();
            }
            throw x;
        } finally {
            e.close();
        }
    }

    public void inicializar() {
        EntityManager e = JpaUtil.em();
        EntityTransaction t = e.getTransaction();
        try {
            t.begin();
            if (e.createQuery("SELECT COUNT(c) FROM Categoria c", Long.class).getSingleResult() == 0) {
                for (String n : List.of("Platos típicos", "Platos fuertes", "Picaditas", "Ensaladas", "Pastas", "Hamburguesas", "Cafetería")) {
                    e.persist(new Categoria(n));
                }
            }
            List<Usuario> cs = e.createQuery("SELECT u FROM Usuario u WHERE u.correo='chef@restaurante.local'", Usuario.class).getResultList();
            Usuario chef;
            if (cs.isEmpty()) {
                chef = new Usuario("Chef de cocina", "chef@restaurante.local", "Chef");
                e.persist(chef);
                e.flush();
            } else {
                chef = cs.get(0);
            }
            e.createQuery("UPDATE MovimientoInventario m SET m.usuario=:chef WHERE LOWER(m.usuario.rol)='jefa' OR LOWER(m.usuario.nombre)='jefa'").setParameter("chef", chef).executeUpdate();
            e.createQuery("DELETE FROM Usuario u WHERE LOWER(u.rol)='jefa' OR LOWER(u.nombre)='jefa'").executeUpdate();
            t.commit();
        } catch (RuntimeException x) {
            if (t.isActive()) {
                t.rollback();
            }
            throw x;
        } finally {
            e.close();
        }
    }
}
