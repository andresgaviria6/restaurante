(() => {
  const storageKey = 'saborUrbanoProductos';
  const initialProducts = [
    ['Empanada de papa y carne','Fritos','Unidad',2000],
    ['Empanada de arroz y carne','Fritos','Unidad',2000],
    ['Butifarra','Fritos','Unidad',1000],
    ['Torta de carne','Fritos','Unidad',10000],
    ['Pastel de pollo','Fritos','Unidad',3000],
    ['Palito de queso','Fritos','Unidad',3000],
    ['Perro','Comidas rápidas','Unidad',11000],
    ['Hamburguesa','Comidas rápidas','Personalizable',20000],
    ['Salchipapa clásica','Comidas rápidas','Papa y salchicha',10000],
    ['Salchipapa especial','Comidas rápidas','Tocineta, queso y huevo de codorniz',15000],
    ['Arepa de queso','Comidas rápidas','Unidad',10000],
    ['Carne asada de res','Fuertes','Con acompañamientos',20000],
    ['Carne asada de cerdo','Fuertes','Con acompañamientos',20000],
    ['Carne asada de pollo','Fuertes','Con acompañamientos',20000],
    ['Chuzo de cerdo','Fuertes','Unidad',20000],
    ['Chuzo de pollo','Fuertes','Unidad',20000],
    ['Chorizo con arepa y papa','Fuertes','Porción',10000],
    ['Picada pequeña','Fuertes','Porción',35000],
    ['Picada grande','Fuertes','Porción',55000],
    ['Tinto','Bebidas','Taza',1000],
    ['Aromática','Bebidas','Taza',1000],
    ['Café','Bebidas','Taza',2000],
    ['Perico','Bebidas','Café con leche',1500],
    ['Milo','Bebidas','Taza',3000]
  ];

  function getProducts() {
    const raw = localStorage.getItem(storageKey);
    if (raw !== null) {
      const products = JSON.parse(raw);
      let changed = false;
      initialProducts.forEach(([name, category, description, price]) => {
        if (products.some(product => product.name.toLocaleLowerCase() === name.toLocaleLowerCase())) return;
        products.push({ id: nextId(products), name, category, description, price, active: true, available: true });
        changed = true;
      });
      if (changed) saveProducts(products);
      return products;
    }
    const products = initialProducts.map(([name, category, description, price], id) => ({ id, name, category, description, price, active: true, available: true }));
    localStorage.setItem(storageKey, JSON.stringify(products));
    return products;
  }

  function saveProducts(products) {
    localStorage.setItem(storageKey, JSON.stringify(products));
  }

  function nextId(products) {
    return products.reduce((max, product) => Math.max(max, Number(product.id)), -1) + 1;
  }

  window.RestauranteCatalogo = { getProducts, saveProducts, nextId, categories: ['Fritos','Comidas rápidas','Fuertes','Bebidas'] };
})();
