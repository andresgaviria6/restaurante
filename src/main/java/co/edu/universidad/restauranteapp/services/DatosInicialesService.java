package co.edu.universidad.restauranteapp.services;

import co.edu.universidad.restauranteapp.models.Categoria;
import co.edu.universidad.restauranteapp.models.Insumo;
import co.edu.universidad.restauranteapp.models.Producto;
import co.edu.universidad.restauranteapp.models.RecetaProducto;
import co.edu.universidad.restauranteapp.repositories.CategoriaRepository;
import co.edu.universidad.restauranteapp.repositories.InsumoRepository;
import co.edu.universidad.restauranteapp.repositories.ProductoRepository;
import co.edu.universidad.restauranteapp.repositories.RecetaProductoRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

@Service
public class DatosInicialesService {
    private static final String SEED_PATH = "/db/seed/";

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final InsumoRepository insumos;
    private final RecetaProductoRepository recetas;

    public DatosInicialesService(CategoriaRepository categorias, ProductoRepository productos,
                                 InsumoRepository insumos, RecetaProductoRepository recetas) {
        this.categorias = categorias;
        this.productos = productos;
        this.insumos = insumos;
        this.recetas = recetas;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void cargarDatosIniciales() {
        Map<String, Categoria> categoriasPorNombre = cargarCategorias();
        Map<String, Producto> productosPorNombre = cargarProductos(categoriasPorNombre);
        Map<String, Insumo> insumosPorNombre = cargarInsumos();
        cargarRecetas(productosPorNombre, insumosPorNombre);
    }

    private Map<String, Categoria> cargarCategorias() {
        Map<String, Categoria> porNombre = indexar(categorias.findAll(), Categoria::getNombre);
        for (List<String> row : leerCsv("categorias.csv", 3)) {
            String nombre = row.get(0);
            String key = clave(nombre);
            if (porNombre.containsKey(key)) continue;
            Categoria categoria = new Categoria();
            categoria.setNombre(nombre);
            categoria.setDescripcion(vacioANull(row.get(1)));
            categoria.setActiva(Boolean.parseBoolean(row.get(2)));
            porNombre.put(key, categorias.save(categoria));
        }
        return porNombre;
    }

    private Map<String, Producto> cargarProductos(Map<String, Categoria> categoriasPorNombre) {
        Map<String, Producto> porNombre = indexar(productos.findAll(), Producto::getNombre);
        for (List<String> row : leerCsv("productos.csv", 5)) {
            String nombre = row.get(0);
            String key = clave(nombre);
            if (porNombre.containsKey(key)) continue;
            Categoria categoria = categoriasPorNombre.get(clave(row.get(1)));
            if (categoria == null) throw new IllegalStateException("No existe la categoría «" + row.get(1) + "» del producto «" + nombre + "».");
            Producto producto = new Producto();
            producto.setNombre(nombre);
            producto.setCategoria(categoria);
            producto.setDescripcion(vacioANull(row.get(2)));
            producto.setPrecioEstandar(new BigDecimal(row.get(3)));
            producto.setDisponible(Boolean.parseBoolean(row.get(4)));
            porNombre.put(key, productos.save(producto));
        }
        return porNombre;
    }

    private Map<String, Insumo> cargarInsumos() {
        Map<String, Insumo> porNombre = indexar(insumos.findAll(), Insumo::getNombre);
        for (List<String> row : leerCsv("insumos.csv", 6)) {
            String nombre = row.get(0);
            String key = clave(nombre);
            if (porNombre.containsKey(key)) continue;
            Insumo insumo = new Insumo();
            insumo.setNombre(nombre);
            insumo.setUnidad(row.get(1));
            insumo.setCostoPromedio(new BigDecimal(row.get(2)));
            insumo.setExistencia(new BigDecimal(row.get(3)));
            insumo.setStockMinimo(new BigDecimal(row.get(4)));
            insumo.setActivo(Boolean.parseBoolean(row.get(5)));
            porNombre.put(key, insumos.save(insumo));
        }
        return porNombre;
    }

    private void cargarRecetas(Map<String, Producto> productosPorNombre, Map<String, Insumo> insumosPorNombre) {
        for (List<String> row : leerCsv("recetas_productos.csv", 3)) {
            Producto producto = productosPorNombre.get(clave(row.get(0)));
            Insumo insumo = insumosPorNombre.get(clave(row.get(1)));
            if (producto == null) throw new IllegalStateException("No existe el producto «" + row.get(0) + "» de una receta.");
            if (insumo == null) throw new IllegalStateException("No existe el insumo «" + row.get(1) + "» de una receta.");
            if (recetas.existsByProducto_CodigoAndInsumo_Codigo(producto.getCodigo(), insumo.getCodigo())) continue;
            RecetaProducto receta = new RecetaProducto();
            receta.setProducto(producto);
            receta.setInsumo(insumo);
            receta.setCantidad(new BigDecimal(row.get(2)));
            recetas.save(receta);
        }
    }

    private List<List<String>> leerCsv(String fileName, int columns) {
        ClassPathResource resource = new ClassPathResource(SEED_PATH.substring(1) + fileName);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            if (reader.readLine() == null) throw new IllegalStateException("El archivo de datos iniciales está vacío: " + fileName);
            List<List<String>> rows = new ArrayList<>();
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) continue;
                List<String> values = parseCsvRow(line);
                if (values.size() != columns) throw new IllegalStateException("Formato CSV inválido en " + fileName + ", línea " + lineNumber + ".");
                rows.add(values);
            }
            return rows;
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo leer el archivo de datos iniciales " + fileName + ".", exception);
        }
    }

    private List<String> parseCsvRow(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);
            if (current == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    value.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (current == ',' && !quoted) {
                values.add(value.toString());
                value.setLength(0);
            } else {
                value.append(current);
            }
        }
        if (quoted) throw new IllegalStateException("Hay un campo sin cerrar con comillas en un CSV de datos iniciales.");
        values.add(value.toString());
        return values;
    }

    private <T> Map<String, T> indexar(List<T> rows, Function<T, String> name) {
        return rows.stream().collect(HashMap::new,
                (values, row) -> values.put(clave(name.apply(row)), row), HashMap::putAll);
    }

    private String clave(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private String vacioANull(String value) {
        return value.isBlank() ? null : value;
    }
}
