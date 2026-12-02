package ec.restaurante.ui;

import ec.restaurante.model.*;
import ec.restaurante.persistence.InventarioRepository;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class InventarioFrame extends JFrame {

    private static final int PAGE_SIZE = 8;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final InventarioRepository repo;
    private final JTable products = new JTable(), low = new JTable(), history = new JTable(), users = new JTable();
    private final DefaultTableModel productRows = model("ID", "Producto", "Precio", "Stock", "Mínimo", "Unidad", "Categoría", "Responsable"), lowRows = model("Producto", "Stock", "Mínimo", "Categoría"), historyRows = model("Fecha", "Tipo", "Producto", "Stock", "Responsable"), userRows = model("ID", "Nombre", "Correo", "Rol");
    private final JTextField search = new JTextField(18);
    private final JComboBox<Object> category = new JComboBox<>();
    private final JComboBox<Usuario> actor = new JComboBox<>();
    private final JLabel pageLabel = new JLabel("Página 1");
    private final JButton previous = new JButton("Anterior"), next = new JButton("Siguiente");
    private int page = 0;
    private boolean hasNext = false;

    public InventarioFrame(InventarioRepository r) {
        super("Inventario del Restaurante");
        repo = r;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 640);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Tahoma", Font.PLAIN, 12));
        tabs.addTab("Productos", productsPanel());
        tabs.addTab("Stock bajo", lowPanel());
        tabs.addTab("Movimientos recientes", historyPanel());
        tabs.addTab("Usuarios", usersPanel());
        add(tabs);
        refreshAll();
    }

    private JPanel productsPanel() {
        JPanel p = page();
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 5));
        top.setBackground(p.getBackground());
        top.add(new JLabel("Filtro:"));
        top.add(search);
        top.add(new JLabel("Categoría:"));
        category.addItem("Todas");
        for (Categoria c : repo.categorias()) {
            category.addItem(c);
        }
        top.add(category);
        JButton find = new JButton("Buscar"), reload = new JButton("Recargar");
        top.add(find);
        top.add(reload);
        p.add(top, BorderLayout.NORTH);
        products.setModel(productRows);
        style(products);
        p.add(new JScrollPane(products), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(p.getBackground());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        actions.setBackground(p.getBackground());
        JButton add = new JButton("Nuevo"), edit = new JButton("Actualizar"), del = new JButton("Eliminar");
        actions.add(add);
        actions.add(edit);
        actions.add(del);
        actions.add(new JLabel("Responsable:"));
        actor.setPreferredSize(new Dimension(165, 25));
        actions.add(actor);
        bottom.add(actions, BorderLayout.WEST);
        JPanel paging = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 2));
        paging.setBackground(p.getBackground());
        paging.add(previous);
        paging.add(pageLabel);
        paging.add(next);
        bottom.add(paging, BorderLayout.EAST);
        p.add(bottom, BorderLayout.SOUTH);
        find.addActionListener(e -> {
            page = 0;
            loadPage();
        });
        search.addActionListener(e -> {
            page = 0;
            loadPage();
        });
        reload.addActionListener(e -> {
            search.setText("");
            category.setSelectedIndex(0);
            page = 0;
            loadPage();
        });
        previous.addActionListener(e -> {
            if (page > 0) {
                page--;
                loadPage();
            }
        });
        next.addActionListener(e -> {
            if (hasNext) {
                page++;
                loadPage();
            }
        });
        add.addActionListener(e -> productDialog(null));
        edit.addActionListener(e -> {
            Long id = selected(products);
            if (id != null) {
                productDialog(repo.producto(id));
            }
        });
        del.addActionListener(e -> deleteProduct());
        return p;
    }

    private JPanel lowPanel() {
        JPanel p = page();
        low.setModel(lowRows);
        style(low);
        p.add(new JLabel("Productos que necesitan reposición"), BorderLayout.NORTH);
        p.add(new JScrollPane(low), BorderLayout.CENTER);
        JPanel b = buttonPanel();
        JButton refresh = new JButton("Actualizar reporte");
        b.add(refresh);
        refresh.addActionListener(e -> refreshLow());
        p.add(b, BorderLayout.SOUTH);
        return p;
    }

    private JPanel historyPanel() {
        JPanel p = page();
        history.setModel(historyRows);
        style(history);
        p.add(new JLabel("Movimientos recientes del inventario"), BorderLayout.NORTH);
        p.add(new JScrollPane(history), BorderLayout.CENTER);
        return p;
    }

    private JPanel usersPanel() {
        JPanel p = page();
        users.setModel(userRows);
        style(users);
        p.add(new JScrollPane(users), BorderLayout.CENTER);
        JPanel b = buttonPanel();
        JButton add = new JButton("Nuevo usuario"), edit = new JButton("Actualizar"), del = new JButton("Eliminar");
        b.add(add);
        b.add(edit);
        b.add(del);
        p.add(b, BorderLayout.SOUTH);
        add.addActionListener(e -> userDialog(null));
        edit.addActionListener(e -> {
            Long id = selected(users);
            if (id != null) {
                userDialog(repo.usuario(id));
            }
        });
        del.addActionListener(e -> deleteUser());
        return p;
    }

    private void productDialog(Producto old) {
        JTextField name = new JTextField(old == null ? "" : old.getNombre(), 20), price = new JTextField(old == null ? "0.00" : old.getPrecio().toPlainString(), 10), stock = new JTextField(old == null ? "0" : "" + old.getStock(), 10), min = new JTextField(old == null ? "5" : "" + old.getStockMinimo(), 10);
        JComboBox<Categoria> cat = new JComboBox<>();
        repo.categorias().forEach(cat::addItem);
        if (old != null) {
            for (int i = 0; i < cat.getItemCount(); i++) {
                if (cat.getItemAt(i).getId().equals(old.getCategoria().getId())) {
                    cat.setSelectedIndex(i);
                }
            }
        }
        JTextArea description = new JTextArea(old == null || old.getDetalle() == null ? "" : Objects.toString(old.getDetalle().getDescripcion(), ""), 2, 24);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        JScrollPane descriptionBox = new JScrollPane(description);
        descriptionBox.setPreferredSize(new Dimension(300, 48));
        descriptionBox.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        JPanel f = form();
        row(f, "Producto", name);
        row(f, "Precio", price);
        row(f, "Stock", stock);
        row(f, "Mínimo", min);
        row(f, "Categoría", cat);
        row(f, "Descripción", descriptionBox);
        if (JOptionPane.showConfirmDialog(this, f, old == null ? "Nuevo producto" : "Actualizar producto", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION)try {
            Usuario by = (Usuario) actor.getSelectedItem();
            if (by == null || name.getText().isBlank()) {
                throw new IllegalArgumentException();
            }
            int s = Integer.parseInt(stock.getText()), m = Integer.parseInt(min.getText());
            BigDecimal cost = new BigDecimal(price.getText());
            if (s < 0 || m < 0 || cost.signum() < 0) {
                throw new IllegalArgumentException();
            }
            Producto p = old == null ? new Producto(name.getText().trim(), s, m, cost, (Categoria) cat.getSelectedItem(), by.getNombre()) : old;
            if (old != null) {
                p.actualizar(name.getText().trim(), s, m, cost, (Categoria) cat.getSelectedItem(), by.getNombre());
            }
            p.guardarDetalle(description.getText().trim());
            repo.guardarProducto(p, by.getId(), old == null);
            search.setText("");
            category.setSelectedIndex(0);
            if (old == null) {
                page = (int) Math.max(0, (repo.totalProductos() - 1) / PAGE_SIZE);
            } else {
                page = 0;
            }
            loadPage();
            refreshLow();
            refreshHistory();
        } catch (Exception ex) {
            message("Completa los campos con datos válidos y selecciona el responsable.");
        }
    }

    private void userDialog(Usuario old) {
        JTextField n = new JTextField(old == null ? "" : old.getNombre(), 20), mail = new JTextField(old == null ? "" : old.getCorreo(), 20);
        JComboBox<String> role = new JComboBox<>(new String[]{"Chef", "Ayudante de cocina", "Administración", "Otro"});
        if (old != null) {
            role.setSelectedItem(old.getRol());
        }
        JPanel f = form();
        row(f, "Nombre", n);
        row(f, "Correo", mail);
        row(f, "Rol", role);
        if (JOptionPane.showConfirmDialog(this, f, old == null ? "Nuevo usuario" : "Actualizar usuario", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            if (n.getText().isBlank() || mail.getText().isBlank()) {
                message("Nombre y correo son obligatorios.");
                return;
            }
            try {
                if (old == null) {
                    repo.guardarUsuario(new Usuario(n.getText().trim(), mail.getText().trim(), (String) role.getSelectedItem()));
                } else {
                    old.actualizar(n.getText().trim(), mail.getText().trim(), (String) role.getSelectedItem());
                    repo.guardarUsuario(old);
                }
                refreshUsers();
            } catch (Exception e) {
                message("No se pudo guardar. Verifica el correo.");
            }
        }
    }

    private void loadPage() {
        Long cat = category.getSelectedItem() instanceof Categoria c ? c.getId() : null;
        List<Producto> rows = repo.buscarProductos(search.getText(), cat, page, PAGE_SIZE);
        hasNext = rows.size() > PAGE_SIZE;
        if (hasNext) {
            rows = rows.subList(0, PAGE_SIZE);
        }
        productRows.setRowCount(0);
        for (Producto p : rows) {
            productRows.addRow(new Object[]{p.getId(), p.getNombre(), p.getPrecio(), p.getStock(), p.getStockMinimo(), Objects.toString(p.getUnidad(), "unidad"), p.getCategoria().getNombre(), Objects.toString(p.getActualizadoPor(), "Sin registro")});
        }
        pageLabel.setText("Página " + (page + 1));
        previous.setEnabled(page > 0);
        next.setEnabled(hasNext);
    }

    private void refreshAll() {
        page = 0;
        loadPage();
        refreshLow();
        refreshHistory();
        refreshUsers();
    }

    private void refreshLow() {
        lowRows.setRowCount(0);
        for (Producto p : repo.bajoStock()) {
            lowRows.addRow(new Object[]{p.getNombre(), p.getStock(), p.getStockMinimo(), p.getCategoria().getNombre()});
        }
    }

    private void refreshHistory() {
        historyRows.setRowCount(0);
        for (MovimientoInventario m : repo.movimientos()) {
            historyRows.addRow(new Object[]{m.getFecha().format(DATE), m.getTipo(), m.getNombreProducto(), m.getCantidad(), m.getUsuario().getNombre()});
        }
    }

    private void refreshUsers() {
        Long old = actor.getSelectedItem() instanceof Usuario u ? u.getId() : null;
        actor.removeAllItems();
        List<Usuario> all = repo.usuarios();
        for (Usuario u : all) {
            actor.addItem(u);
        }
        if (old != null) {
            for (int i = 0; i < actor.getItemCount(); i++) {
                if (actor.getItemAt(i).getId().equals(old)) {
                    actor.setSelectedIndex(i);
                }
            }
        }
        userRows.setRowCount(0);
        for (Usuario u : all) {
            userRows.addRow(new Object[]{u.getId(), u.getNombre(), u.getCorreo(), u.getRol()});
        }
    }

    private void deleteProduct() {
        Long id = selected(products);
        Usuario by = (Usuario) actor.getSelectedItem();
        if (id != null && by != null && JOptionPane.showConfirmDialog(this, "¿Eliminar el producto? El movimiento se conservará.", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            repo.eliminarProducto(id, by.getId());
            if (productRows.getRowCount() == 1 && page > 0) {
                page--;
            }
            loadPage();
            refreshLow();
            refreshHistory();
        }
    }

    private void deleteUser() {
        Long id = selected(users);
        if (id != null && JOptionPane.showConfirmDialog(this, "¿Eliminar el usuario seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)try {
            repo.eliminarUsuario(id);
            refreshUsers();
        } catch (Exception e) {
            message("No se puede eliminar porque tiene movimientos asociados.");
        }
    }

    private Long selected(JTable t) {
        int r = t.getSelectedRow();
        if (r < 0) {
            message("Selecciona un registro de la tabla.");
            return null;
        }
        return ((Number) t.getValueAt(r, 0)).longValue();
    }

    private void message(String s) {
        JOptionPane.showMessageDialog(this, s, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private static JPanel page() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(9, 13, 8, 13));
        p.setBackground(new Color(245, 245, 245));
        return p;
    }

    private static JPanel buttonPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        p.setBackground(new Color(245, 245, 245));
        return p;
    }

    private static JPanel form() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        return p;
    }

    private static void row(JPanel p, String s, Component c) {
        int row = p.getComponentCount() / 2;
        JLabel l = new JLabel(s);
        l.setForeground(Color.BLACK);
        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = row;
        left.anchor = GridBagConstraints.LINE_START;
        left.insets = new Insets(4, 4, 4, 12);
        p.add(l, left);
        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = row;
        right.weightx = 1;
        right.fill = GridBagConstraints.HORIZONTAL;
        right.anchor = GridBagConstraints.LINE_START;
        right.insets = new Insets(4, 4, 4, 4);
        p.add(c, right);
    }

    private static DefaultTableModel model(String... c) {
        return new DefaultTableModel(c, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    private static void style(JTable t) {
        t.setRowHeight(24);
        t.setFont(new Font("Tahoma", Font.PLAIN, 12));
        t.setForeground(Color.BLACK);
        t.setSelectionForeground(Color.BLACK);
        t.setSelectionBackground(new Color(214, 229, 240));
        t.setGridColor(new Color(225, 225, 225));
        t.setFillsViewportHeight(true);
        t.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));
        t.getTableHeader().setForeground(Color.BLACK);
        t.getTableHeader().setBackground(new Color(232, 232, 232));
    }
}
