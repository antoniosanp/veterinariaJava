# Arquitectura de Vistas: Interfaz, Clase Abstracta e Implementaciones

Este documento explica el diseño de la capa de presentación (`view`) del proyecto **Clínica Veterinaria Huellas Sanas**, cómo está estructurada, por qué las vistas son intercambiables y cómo los `controller` orquestan la navegación entre ellas.

---

## 1. La Interfaz `View` — El Contrato de la Capa de Presentación

```java
public interface View {
    void showMessage(String msg);
    void showError(String msg);

    void showUsuarios(List<Usuario> list);
    void showClientes(List<Cliente> list);
    void showVeterinarios(List<Veterinario> list);
    void showMascotas(List<Mascota> list);
    void showCitas(List<Cita> list);
    void showDiagnosticos(List<Diagnostico> list);

    void showUsuario(Usuario u);
    void showCliente(Cliente c);
    void showVeterinario(Veterinario v);
    void showMascota(Mascota m);
    void showCita(Cita c);
    void showDiagnostico(Diagnostico d);

    String askInput(String prompt);
    boolean confirm(String question);
    void showMenu(String[] options, String title);
    int getMenuChoice();
}
```

### ¿Qué define?
- **Salida**: métodos para mostrar mensajes, errores, listas y entidades individuales.
- **Entrada**: métodos para pedir datos (`askInput`), confirmar acciones (`confirm`) y capturar la opción de un menú (`getMenuChoice`).
- **Menús**: `showMenu` dibuja/renderiza las opciones disponibles.

### ¿Por qué es clave?
```
Controller ──conoce──► View (interfaz)
   │
   └── No sabe si por detrás hay consola, Swing, web, etc.
```
El `controller` **solo conoce la interfaz**. Esto es el corazón del **desacoplamiento**: podemos cambiar toda la tecnología de la UI sin tocar una sola línea de lógica de negocio en los controladores.

---

## 2. La Clase Abstracta `BaseView` — Comportamiento Común Reutilizable

```java
public abstract class BaseView implements View {
    protected String formatListEmpty() { ... }
    protected String formatClientes(List<Cliente> list) { ... }
    protected String formatMascotas(List<Mascota> list) { ... }
    // ... etc para todas las entidades
    protected String buildMenu(String[] options, String title) { ... }
}
```

### Responsabilidad
`BaseView` **no decide** cómo se muestra la información al usuario (eso lo hacen las clases hijas), pero sí **centraliza toda la lógica de formateo** de texto:
- Si una lista está vacía, retorna `"(Sin registros)"`.
- Si tiene elementos, construye tablas alineadas con `StringBuilder` y `String.format`.
- `buildMenu()` genera la representación ASCII del menú (bordes, números, títulos).

### Patrón aplicado: *Template Method* parcial
Las hijas heredan estos métodos protegidos y los invocan a su conveniencia. Así:
- **No hay duplicación** de código de formateo entre `ConsoleView` y `SwingView`.
- Si mañana necesitamos cambiar el ancho de una columna, lo hacemos **una sola vez** en `BaseView`.

---

## 3. Clases Hijas: `ConsoleView` y `SwingView`

### 3.1 `ConsoleView` — Interfaz de Consola

```java
public class ConsoleView extends BaseView {
    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void showMessage(String msg) {
        System.out.println("[INFO] " + msg);
    }

    @Override
    public String askInput(String prompt) {
        System.out.print(prompt + ": ");
        return scanner.nextLine().trim();
    }

    @Override
    public void showMenu(String[] options, String title) {
        System.out.println("\n" + buildMenu(options, title));
    }

    @Override
    public int getMenuChoice() { ... }
}
```

| Aspecto | Implementación |
|---------|----------------|
| Salida | `System.out.println` / `System.err.println` |
| Entrada | `Scanner` leyendo de `System.in` |
| Menú | Imprime por consola el menú ASCII generado por `BaseView.buildMenu()` |
| Estilo | `[INFO]`, `[ERROR]`, tablas con bordes de texto |

### 3.2 `SwingView` — Interfaz Gráfica Ligera

```java
public class SwingView extends BaseView {
    @Override
    public void showMessage(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public String askInput(String prompt) {
        return JOptionPane.showInputDialog(null, prompt);
    }

    @Override
    public void showMenu(String[] options, String title) {
        // El menú en Swing se gestiona en getMenuChoice
    }

    @Override
    public int getMenuChoice() {
        String[] opts = { "Login", "Registrar usuario", "Gestionar clientes", ... };
        Object sel = JOptionPane.showInputDialog(..., opts, ...);
        // Retorna el índice seleccionado + 1
    }
}
```

| Aspecto | Implementación |
|---------|----------------|
| Salida | `JOptionPane.showMessageDialog` |
| Entrada | `JOptionPane.showInputDialog` |
| Menú | `JOptionPane.showInputDialog` con lista desplegable (`JComboBox` implícito) |
| Estilo | Ventanas emergentes modales con iconos nativos del sistema operativo |

---

## 4. ¿Por qué `ConsoleView` y `SwingView` son Intercambiables?

### 4.1 Polimorfismo
Ambas clases **son** un `View`:
```java
View view = new ConsoleView();   // ✅ válido
View view = new SwingView();     // ✅ válido
```
Desde la perspectiva de quien las usa (el `controller`), ambas responden a los **mismos mensajes** (`showMessage`, `askInput`, etc.).

### 4.2 Principio de Sustitución de Liskov (LSP)
Podemos reemplazar una instancia de `ConsoleView` por una de `SwingView` en cualquier parte del código donde se espere un `View`, y el programa **seguirá funcionando correctamente**.

### 4.3 Inyección de Dependencias
El `MainController` no crea la vista; **la recibe** por su constructor:
```java
public MainController(View view) {
    this.view = view;
    // ...
}
```
Esto permite que el punto de entrada (`Main.java`) decida cuál instancia crear:
```java
public static void main(String[] args) {
    AppConfig app = AppConfig.getInstance();
    View view;
    if (app.getViewType().equalsIgnoreCase("swing")) {
        view = new SwingView();
    } else {
        view = new ConsoleView();
    }
    new MainController(view).run();
}
```
Cambiando una sola línea en `app.properties` (`view.type=swing` o `view.type=console`), la **toda la aplicación** cambia de tecnología de UI sin recompilar lógica de negocio.

---

## 5. Flujo de Controllers y Navegación entre Vistas

### 5.1 Arquitectura General
```
┌─────────────┐
│   Main.java │  ← Decide qué View instanciar
└──────┬──────┘
       │ inyecta View
       ▼
┌──────────────┐
│ MainController│ ← Orquestador principal
└──────┬───────┘
       │ usa la misma instancia de View
   ┌───┴───┬────────┬──────────┬──────────┬─────────────┐
   ▼       ▼        ▼          ▼          ▼             ▼
AuthCtrl ClienteCtrl VeterinarioCtrl MascotaCtrl CitaCtrl DiagnosticoCtrl
```

### 5.2 Ciclo de Vida de la Navegación

#### Paso 1: Autenticación
```
MainController.run()
    └──► muestra menú "Autenticación"
         ├──► Opción 1 → authController.login()
         │                  └──► usa view.askInput("Email")
         │                      usa view.askInput("Contraseña")
         │                      usa view.showMessage("Bienvenido...")
         │                  └──► retorna Optional<Usuario>
         ├──► Opción 2 → authController.registrar()
         └──► Opción 3 → sale del programa
```

> **Punto clave**: `AuthController` no sabe si el usuario escribió en una consola negra o en un `JOptionPane`. Solo invoca `view.askInput(...)` y el objeto polimórfico hace el resto.

#### Paso 2: Menú Principal
Una vez autenticado, `MainController` entra en un segundo bucle:
```java
while (running) {
    view.showMenu(opts, "Menú Principal | Usuario: " + usuarioAutenticado.getNombre());
    int choice = view.getMenuChoice();
    switch (choice) {
        case 1 -> clienteController.run();   // ► entra a sub-módulo
        case 2 -> veterinarioController.run();
        case 3 -> mascotaController.run();
        // ...
        case 7 -> running = false;           // ◄ vuelve a login/sale
    }
}
```

#### Paso 3: Navegación a Sub-Controladores
Cada sub-controller tiene su **propio bucle interno** y su propio menú:

```java
// ClienteController.run()
public void run() {
    String[] opts = {"Listar", "Buscar por ID", "Crear", "Actualizar", "Eliminar", "Volver"};
    boolean running = true;
    while (running) {
        view.showMenu(opts, "Gestión de Clientes");
        switch (view.getMenuChoice()) {
            case 1 -> listar();    // usa view.showClientes(...)
            case 2 -> buscar();    // usa view.askInput(...) luego view.showCliente(...)
            case 3 -> crear();     // usa view.askInput(...) varias veces
            case 4 -> actualizar();
            case 5 -> eliminar();  // usa view.confirm(...)
            case 6 -> running = false;  // ◄□□ RETORNA AL MainController
        }
    }
}
```

### 5.3 ¿Cómo se "vuelve" de una vista a otra?

No hay navegación de vistas en el sentido gráfico (no se abren ni cierran ventanas). En su lugar, hay **apilamiento de control de flujo**:

```
MainController.run()      [nivel 0]
    └──► clienteController.run()   [nivel 1]
             └──► listar()         [nivel 2]
             └──► crear()          [nivel 2]
             └──► running = false  [salida nivel 1]
    └──► vuelve al while de MainController [nivel 0]
```

Cuando el usuario elige **"Volver"** (opción 6), el `ClienteController` simplemente pone `running = false`, su `while` termina, el método `run()` finaliza y el **hilo de ejecución regresa** al `switch` de `MainController`, que a su vez vuelve a mostrar el menú principal con `view.showMenu(...)`.

Este patrón se repite con **todos** los módulos (Veterinarios, Mascotas, Citas, Diagnósticos), de modo que la navegación es:

```
Menú Principal
    ├──► Clientes ──► [Listar | Buscar | Crear | Actualizar | Eliminar]
    │                    └──► Volver ──► Menú Principal
    ├──► Veterinarios ──► [...]
    │                        └──► Volver ──► Menú Principal
    ├──► Mascotas ──► [...]
    │                    └──► Volver ──► Menú Principal
    ├──► Citas ──► [...]
    ├──► Diagnósticos ──► [...]
    ├──► Registro Integral (lógica directa en MainController)
    └──► Cerrar sesión ──► Fin de MainController.run()
```

### 5.4 Comunicación Controller → View en el flujo

Independientemente de qué `View` esté activa, el diálogo es idéntico:

| Acción del usuario | Llamada en Controller | Comportamiento ConsoleView | Comportamiento SwingView |
|--------------------|-----------------------|---------------------------|--------------------------|
| Ver listado | `view.showClientes(list)` | Imprime tabla en consola | Muestra `JOptionPane` con tabla de texto |
| Escribir dato | `view.askInput("Nombre")` | `Scanner.nextLine()` en terminal | `JOptionPane.showInputDialog(...)` |
| Confirmar borrado | `view.confirm("¿Eliminar?")` | Lee `s/n` por consola | Muestra `YES_NO_OPTION` |
| Elegir menú | `view.getMenuChoice()` | Lee número por teclado | Muestra lista desplegable |
| Ver error | `view.showError("ID inválido")` | `System.err.println` | `ERROR_MESSAGE` en popup |

---

## 6. Resumen de Capas y Responsabilidades

| Capa | Clases principales | Responsabilidad |
|------|-------------------|-----------------|
| **Interfaz** | `View` | Contrato: qué operaciones de UI existen |
| **Abstracta** | `BaseView` | Código compartido (formateo de texto, tablas, menús ASCII) |
| **Concreta** | `ConsoleView`, `SwingView` | Tecnología específica: consola vs ventanas emergentes |
| **Orquestador** | `MainController` | Muestra login → menú principal → despacha sub-controllers |
| **Sub-Controller** | `AuthController`, `ClienteController`, ... | Flujo de un módulo concreto; usa `View` para interactuar |
| **Entrada** | `Main.java` | Factoría: decide qué implementación de `View` construir |

---

## 7. Conclusión

La arquitectura de vistas del proyecto demuestra los principios fundacionales del diseño orientado a objetos:

1. **Programar contra interfaces**, no contra implementaciones.
2. **Reutilizar código común** mediante herencia (`BaseView`).
3. **Intercambiar tecnologías** sin afectar la lógica de negocio gracias al polimorfismo.
4. **Centralizar la navegación** en un orquestador (`MainController`) que delega en controladores especializados, todos compartiendo la **misma instancia de `View`** para mantener coherencia en la experiencia de usuario.

