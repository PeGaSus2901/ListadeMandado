# Reporte de Desarrollo - Lista de Mandado

## IA Utilizada

Para el desarrollo de esta aplicación, se utilizó el asistente de inteligencia artificial Gemini, un modelo de lenguaje grande de Google.

## Historial de Prompts y Modificaciones

A continuación, se detalla el historial de prompts (instrucciones) y las modificaciones realizadas en el código de la aplicación:

### 1. Creación de la Estructura Inicial

*   **Prompt:** "me pidieron hacer una app de lista de mandado, en la imagen se muestra las caracteristicas"
*   **Modificaciones:**
    *   Creación del modelo de datos `ShoppingItem.kt`.
    *   Creación del `ShoppingListViewModel.kt` para manejar la lógica de la lista.
    *   Actualización de `MainActivity.kt` para mostrar la lista de compras y permitir la interacción del usuario.

### 2. Corrección de Errores y Adición de Categorías

*   **Prompt:** "estan mal colocado el codigo?"
*   **Modificaciones:**
    *   Corrección de errores de formato en `MainActivity.kt`.
    *   Reemplazo de un tema inexistente por el tema predeterminado de Material Design.

### 3. Implementación de Categorías y Filtrado

*   **Prompt:** "andale pero tambien debe de existar el apartado de categorias, por ejemplo categoria de limpieza, de abarrote y asi, y a la hora de seleccionar un articulo, en filtrar me permita ver la lista que seleccione"
*   **Modificaciones:**
    *   Creación de la clase `enum Category.kt`.
    *   Actualización de `ShoppingItem.kt` para incluir una categoría.
    *   Actualización de `ShoppingListViewModel.kt` para manejar la lógica de categorías y filtrado.
    *   Actualización de `MainActivity.kt` para agregar la funcionalidad de categorías y filtrado a la interfaz de usuario.

### 4. Implementación de la "Lista Actual"

*   **Prompt:** "andale pero que exista un boton de seleccion productor y que se guarde en una lista y yo vea la lista en otra pestaña o no se como tu prefieras hacerlo"
*   **Modificaciones:**
    *   Actualización de `ShoppingListViewModel.kt` para incluir una lista de solo los artículos seleccionados (`checkedItems`).
    *   Adición de la dependencia `navigation-compose` a `app/build.gradle.kts`.
    *   Reestructuración de `MainActivity.kt` para tener dos pestañas: "Lista de Compras" y "Lista Actual".

### 5. Administración de Productos y Categorías

*   **Prompt:** "puedes poner alguna opcion de eliminar productos, agregar categorias y eliminar categorias"
*   **Modificaciones:**
    *   `Category.kt` se convirtió en una `data class` para permitir la administración dinámica.
    *   Se actualizó `ShoppingListViewModel.kt` para agregar la lógica de eliminación de productos y la administración de categorías (agregar y eliminar).
    *   Se actualizó `MainActivity.kt` para agregar botones de eliminación a los productos, un botón para "Administrar Categorías" y un cuadro de diálogo para realizar estas acciones.

### 6. Ajuste de la Lógica de Eliminación en la "Lista Actual"

*   **Prompt:** "ahora para el documento que yo tengo que, me pide un historial de prompts pero no se que es, tu sabes ?"
*   **Modificaciones:**
    *   Se ajustó la lógica en `CurrentListScreen` para que al eliminar un producto, este solo se desmarque y no se elimine permanentemente.
    *   Se corrigió un error en `ShoppingListViewModel.kt` que causaba que la "Lista Actual" se viera afectada por los filtros de categoría.
