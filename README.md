# Ferreyra.Karina.Final.Java.2024
# CRUD - Tienda Electrónica (Gestión de Productos)

## Sobre mí
* **Estudiante:** Karina Ferreyra
* **Carrera:** Tecnicatura Universitaria en Programación — UTN Facultad Regional Avellaneda
* **Materia:** Programación II (2º Cuatrimestre)
* **Instancia:** Examen Final

---

## Resumen de la Aplicación

Sistema de escritorio desarrollado en **Java** con interfaz gráfica en **JavaFX** para administrar el inventario de una tienda de productos electrónicos (`Smartphone`, `Notebook` y `Periférico`).

### Funcionalidades principales
* **Gestión CRUD completa:** Alta, búsqueda, modificación y baja de productos con validación de datos y manejo de excepciones propias (`ProductoDuplicadoException`, `ProductoNoEncontradoException`).
* **Polimorfismo e Interfaces:** Cálculo dinámico de precios finales con impuestos/recargos según el tipo de producto y aplicación de descuentos mediante la interfaz `Promocionable`.
* **Ordenamiento y Filtrado:** Ordenamiento natural por código (`Comparable`), ordenamiento por precio y stock (`Comparator`), y filtrado dinámico utilizando *wildcards* con límites superiores e inferiores (`? extends Producto` y `? super Producto`).
* **Interfaces Funcionales:** Actualización masiva de precios en lote mediante `Consumer<Producto>` y cálculo de unidades totales en stock mediante `Function<Producto, Double>`.
* **Iteración Personalizada:** Recorrido del inventario mediante la implementación de `Iterable<Producto>` y un `Iterator` propio.
* **Persistencia Multi-formato:** Guardado y recuperación completa del inventario en binario (`.dat`), CSV (`.csv`) y JSON (`.json`), además de exportación de reportes filtrados legibles en texto plano (`.txt`).

### Cómo usar la aplicación
1. Ejecutar la clase `gestionproductos.Lanzador` (configurada como *Main Class* del proyecto).
2. Utilizar el **panel lateral derecho** para dar de alta nuevos productos seleccionando su categoría (`Smartphone`, `Notebook` o `Periferico`), o hacer clic sobre cualquier fila de la tabla para editar sus datos o eliminarla.
3. Utilizar la **barra superior** para ordenar la tabla, filtrar por categoría/disponibilidad, aplicar aumentos porcentuales masivos o consultar el total de unidades en stock.
4. Utilizar la **barra inferior** para guardar, cargar o exportar los datos en los distintos formatos de archivo.

### Demostración de la Interfaz Gráfica
<img width="1437" height="781" alt="captura_app_final" src="https://github.com/user-attachments/assets/9d00aba9-0357-4bf0-8145-895d45770169" />



---

## Diagrama de Clases UML

<img width="6393" height="5045" alt="mermaid-diagram-2026-12-05-164830" src="https://github.com/user-attachments/assets/6f5701fc-ffa5-4775-91de-f84fa4a4423b" />


La arquitectura está dividida por capas según su responsabilidad:
* `modelo`: Clase abstracta `Producto` y sus derivadas `Smartphone`, `Notebook` y `Periferico`.
* `interfaces`: `Promocionable` e `IGestorCrud<T>`.
* `enums`: `EstadoProducto`, `TipoDescuento`, `SistemaOperativo`, `UsoNotebook` y `TipoConexion`.
* `servicio`: `GestorProductos`, `ComparadorPorPrecio` y `ComparadorPorStock`.
* `persistencia`: `GestorArchivos`.
* `excepciones`: `ProductoDuplicadoException` y `ProductoNoEncontradoException`.
* `vista`: `AppJavaFX`, `TablaProductos` y `PanelFormulario`.

---

## Archivos Generados (Ejemplos Prácticos)

### 1. Serialización Binaria (`productos.dat`)
Almacena la lista completa de objetos `Producto` (`List<Producto>`) en formato binario mediante `ObjectOutputStream` y `ObjectInputStream`, aprovechando la implementación de `Serializable` en la clase base.

### 2. Archivo CSV (`productos.csv`)
Guarda los registros separados por punto y coma (`;`), incluyendo una columna inicial `TIPO` para reconstruir cada subclase al leer el archivo:

```csv
TIPO;CODIGO;NOMBRE;PRECIO_BASE;STOCK;ESTADO;ATRIBUTO_1;ATRIBUTO_2
SMARTPHONE;S01;Samsung Galaxy S24;850000.0;10;DISPONIBLE;256;ANDROID
NOTEBOOK;N01;Lenovo ThinkPad;950000.0;8;DISPONIBLE;16;OFICINA
PERIFERICO;P01;Mouse Logitech G502;75000.0;25;DISPONIBLE;USB;true
```

### 3. Archivo JSON (`productos.json`)
Estructura cada entidad como un objeto JSON con pares clave-valor:

```json
[
  {
    "codigo": "S01",
    "nombre": "Samsung Galaxy S24",
    "precioBase": 850000.0,
    "stock": 10,
    "estado": "DISPONIBLE",
    "tipo": "SMARTPHONE",
    "almacenamientoGB": 256,
    "sistemaOperativo": "ANDROID"
  },
  {
    "codigo": "N01",
    "nombre": "Lenovo ThinkPad",
    "precioBase": 950000.0,
    "stock": 8,
    "estado": "DISPONIBLE",
    "tipo": "NOTEBOOK",
    "ramGB": 16,
    "usoRecomendado": "OFICINA"
  }
]
```

### 4. Reporte Exportado en Texto Plano (`reporte.txt`)
Exporta el listado filtrado actual en pantalla con un encabezado descriptivo y formato legible:

```text
==========================================================================
   TIENDA ELECTRÓNICA - REPORTE DE INVENTARIO FILTRADO
   Criterio aplicado: Notebooks
   Fecha de emisión: 05/12/2026 16:30 | Cantidad de ítems: 1
==========================================================================

• [N01] Lenovo ThinkPad | Base: \$950000,00 | Final: \$1049750,00 | Stock: 8 | Estado: DISPONIBLE | Uso: OFICINA | RAM: 16GB

==========================================================================
```
