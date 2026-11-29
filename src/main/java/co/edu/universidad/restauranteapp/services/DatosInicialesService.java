package co.edu.universidad.restauranteapp.services;

import co.edu.universidad.restauranteapp.models.Categoria;
import co.edu.universidad.restauranteapp.models.Producto;
import co.edu.universidad.restauranteapp.repositories.CategoriaRepository;
import co.edu.universidad.restauranteapp.repositories.ProductoRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DatosInicialesService {
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public DatosInicialesService(CategoriaRepository categorias, ProductoRepository productos) {
        this.categorias = categorias;
        this.productos = productos;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void cargarMenuInicial() {
        Map<String, Categoria> categoriasPorNombre = new LinkedHashMap<>();
        for (String nombre : List.of("Fritos", "Comidas rápidas", "Fuertes", "Bebidas")) {
            Categoria categoria = categorias.findAll().stream()
                    .filter(actual -> actual.getNombre().equalsIgnoreCase(nombre))
                    .findFirst().orElseGet(() -> {
                        Categoria nueva = new Categoria();
                        nueva.setNombre(nombre);
                        return categorias.save(nueva);
                    });
            categoriasPorNombre.put(nombre, categoria);
        }

        List<ProductoInicial> menu = List.of(
                new ProductoInicial("Empanada de papa y carne", "Fritos", "Unidad", 2000),
                new ProductoInicial("Empanada de arroz y carne", "Fritos", "Unidad", 2000),
                new ProductoInicial("Butifarra", "Fritos", "Unidad", 1000),
                new ProductoInicial("Torta de carne", "Fritos", "Unidad", 10000),
                new ProductoInicial("Pastel de pollo", "Fritos", "Unidad", 3000),
                new ProductoInicial("Palito de queso", "Fritos", "Unidad", 3000),
                new ProductoInicial("Perro", "Comidas rápidas", "Unidad", 11000),
                new ProductoInicial("Hamburguesa", "Comidas rápidas", "Personalizable", 20000),
                new ProductoInicial("Salchipapa clásica", "Comidas rápidas", "Papa y salchicha", 10000),
                new ProductoInicial("Salchipapa especial", "Comidas rápidas", "Tocineta, queso y huevo de codorniz", 15000),
                new ProductoInicial("Arepa de queso", "Comidas rápidas", "Unidad", 10000),
                new ProductoInicial("Carne asada de res", "Fuertes", "Con acompañamientos", 20000),
                new ProductoInicial("Carne asada de cerdo", "Fuertes", "Con acompañamientos", 20000),
                new ProductoInicial("Carne asada de pollo", "Fuertes", "Con acompañamientos", 20000),
                new ProductoInicial("Chuzo de cerdo", "Fuertes", "Unidad", 20000),
                new ProductoInicial("Chuzo de pollo", "Fuertes", "Unidad", 20000),
                new ProductoInicial("Chorizo con arepa y papa", "Fuertes", "Porción", 10000),
                new ProductoInicial("Picada pequeña", "Fuertes", "Porción", 35000),
                new ProductoInicial("Picada grande", "Fuertes", "Porción", 55000),
                new ProductoInicial("Tinto", "Bebidas", "Taza", 1000),
                new ProductoInicial("Aromática", "Bebidas", "Taza", 1000),
                new ProductoInicial("Café", "Bebidas", "Taza", 2000),
                new ProductoInicial("Perico", "Bebidas", "Café con leche", 1500),
                new ProductoInicial("Milo", "Bebidas", "Taza", 3000)
        );

        for (ProductoInicial inicial : menu) {
            if (productos.existsByNombreIgnoreCase(inicial.nombre())) continue;
            Producto producto = new Producto();
            producto.setNombre(inicial.nombre());
            producto.setDescripcion(inicial.descripcion());
            producto.setPrecioEstandar(BigDecimal.valueOf(inicial.precio()));
            producto.setCategoria(categoriasPorNombre.get(inicial.categoria()));
            productos.save(producto);
        }
    }

    private record ProductoInicial(String nombre, String categoria, String descripcion, long precio) {}
}
