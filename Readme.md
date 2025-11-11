# 📱 Gestor de Clientes - Aplicación CRM

## 📋 Información del Proyecto

**Materia:** Programación Multimedia y Dispositivos Móviles (PMDM)  
**Nivel Educativo:** 2º DAM  
**Curso:** 2024/2025  
**Tecnologías:** Kotlin, Android SDK, SQLite, Material Design

---

## 📝 Descripción

Aplicación móvil Android que implementa un sistema de gestión de clientes (CRM básico) con persistencia local. Permite registrar, buscar, editar y eliminar clientes de forma eficiente mediante una interfaz intuitiva y profesional.

---

## ✨ Funcionalidades Implementadas

### ✅ Requisitos Básicos

- **Pantalla Principal con RecyclerView**: Lista scrolleable de clientes mostrando nombre, email y teléfono
- **FloatingActionButton**: Botón + flotante para agregar nuevos clientes
- **Formulario de Cliente**: Pantalla dedicada para crear/editar clientes
- **Validaciones Completas**:
  - Nombre: Obligatorio, mínimo 2 caracteres
  - Email: Obligatorio, formato válido (usuario@dominio.com)
  - Teléfono: Obligatorio, mínimo 9 dígitos, solo números y símbolos permitidos
- **Persistencia en SQLite**: Base de datos local con SQLiteOpenHelper
- **CRUD Completo**: Crear, Leer, Actualizar y Eliminar clientes
- **Carga Automática**: Los datos se cargan al iniciar la app

### 🌟 Extras Implementados

- ✅ **Búsqueda en Tiempo Real**: Filtrado instantáneo por nombre o email mientras escribes
- ✅ **Contador de Clientes**: Muestra el total de clientes registrados y resultados de búsqueda
- ✅ **AlertDialog de Confirmación**: Diálogo antes de eliminar para evitar borrados accidentales
- ✅ **Confirmación al Salir**: Pregunta si deseas descartar cambios sin guardar
- ✅ **Diseño Material Design**: Interfaz moderna con CardView, TextInputLayout, colores profesionales
- ✅ **Feedback Visual**: Mensajes Toast y errores en campos con indicadores rojos
- ✅ **Patrón Singleton**: DatabaseHelper optimizado para una única instancia
- ✅ **Gestión del Ciclo de Vida**: onResume actualiza datos automáticamente

---

## 🏗️ Arquitectura del Proyecto

### Estructura de Paquetes
```
com.example.gestorclientes/
├── model/
│   └── Cliente.kt                    # Modelo de datos (data class)
├── database/
│   └── DatabaseHelper.kt             # Gestión SQLite (Singleton)
├── adapter/
│   └── ClientesAdapter.kt            # Adapter del RecyclerView
├── MainActivity.kt                   # Pantalla principal (lista)
└── FormularioClienteActivity.kt     # Pantalla de formulario
```

### Patrón de Diseño: MVC

- **Modelo**: `Cliente.kt` + `DatabaseHelper.kt` (lógica de datos)
- **Vista**: Archivos XML en `res/layout/` (interfaz de usuario)
- **Controlador**: Activities (MainActivity, FormularioClienteActivity)

---

## 💾 Modelo de Datos

### Clase Cliente
```kotlin
@Parcelize
data class Cliente(
    val id: Int = 0,
    val nombre: String,
    val email: String,
    val telefono: String
) : Parcelable
```

**Anotación @Parcelize**: Permite pasar objetos Cliente entre Activities de forma eficiente.

### Base de Datos SQLite

**Nombre BD:** `clientes.db`  
**Versión:** 1

**Tabla: clientes**

| Columna   | Tipo    | Restricciones              |
|-----------|---------|----------------------------|
| id        | INTEGER | PRIMARY KEY AUTOINCREMENT  |
| nombre    | TEXT    | NOT NULL                   |
| email     | TEXT    | NOT NULL                   |
| telefono  | TEXT    | NOT NULL                   |

**Operaciones CRUD Implementadas:**
```kotlin
// Create
insertarCliente(cliente: Cliente): Long

// Read
obtenerTodosLosClientes(): List
buscarClientes(query: String): List
contarClientes(): Int

// Update
actualizarCliente(cliente: Cliente): Int

// Delete
eliminarCliente(id: Int): Int
```

---

## 🎨 Diseño de la Interfaz

### Material Design Components

- **MaterialCardView**: Tarjetas elevadas para cada cliente
- **TextInputLayout**: Campos de texto con validación visual
- **FloatingActionButton**: Botón de acción principal
- **RecyclerView**: Lista optimizada y eficiente
- **AlertDialog**: Diálogos de confirmación y mensajes

### Paleta de Colores

- **Color Primario**: #2196F3 (Azul Material)
- **Fondo**: #F5F5F5 (Gris claro)
- **Texto Principal**: #212121 (Gris oscuro)
- **Texto Secundario**: #666666 (Gris medio)
- **Error**: Rojo Material (proporcionado por el tema)

---

## 🚀 Instalación y Ejecución

### Requisitos Previos

- Android Studio Hedgehog (2023.1.1) o superior
- JDK 8 o superior
- SDK de Android:
  - Minimum SDK: API 24 (Android 7.0)
  - Target SDK: API 34 (Android 14)
- Dispositivo físico o emulador Android

### Pasos de Instalación

1. **Clonar o descargar** el proyecto
```
   git clone [URL_DEL_REPOSITORIO]
```

2. **Abrir en Android Studio**
   - File → Open
   - Seleccionar la carpeta del proyecto
   - Esperar a que Gradle sincronice (1-2 minutos)

3. **Configurar emulador o dispositivo**
   - **Emulador**: Tools → Device Manager → Create Virtual Device
   - **Físico**: Habilitar "Opciones de desarrollador" y "Depuración USB"

4. **Ejecutar la aplicación**
   - Click en Run ▶️ (Shift + F10)
   - Seleccionar dispositivo
   - Esperar la instalación

---

## 📱 Manual de Usuario

### Pantalla Principal

**Funciones disponibles:**
- **Ver lista de clientes**: Scroll vertical para navegar
- **Buscar clientes**: Escribe en la barra superior para filtrar
- **Ver contador**: Número total de clientes en la parte superior
- **Agregar cliente**: Toca el botón + flotante (esquina inferior derecha)
- **Editar cliente**: Toca sobre cualquier cliente de la lista
- **Eliminar cliente**: Mantén presionado sobre un cliente

### Agregar un Nuevo Cliente

1. En la pantalla principal, toca el botón **+** flotante
2. Completa el formulario:
   - **Nombre**: Mínimo 2 caracteres (ej: "Juan Pérez")
   - **Email**: Formato válido (ej: "juan@email.com")
   - **Teléfono**: Mínimo 9 dígitos (ej: "612345678")
3. Toca **"Guardar"**
4. Verás un mensaje de confirmación
5. El cliente aparecerá en la lista

### Editar un Cliente

1. En la lista, **toca** sobre el cliente que deseas editar
2. Modifica los campos necesarios
3. Toca **"Actualizar"**
4. Los cambios se reflejarán inmediatamente

### Eliminar un Cliente

1. En la lista, **mantén presionado** sobre el cliente
2. Aparecerá un diálogo de confirmación
3. Toca **"Eliminar"** para confirmar o **"Cancelar"**
4. El cliente se eliminará de la base de datos

### Buscar Clientes

1. En la barra de búsqueda superior, escribe:
   - Nombre del cliente (ej: "Juan")
   - Email (ej: "gmail")
2. La lista se filtrará **en tiempo real**
3. El contador mostrará los resultados encontrados

---

## 🔒 Validaciones Implementadas

### Campo Nombre

✅ **No puede estar vacío**
```
Error: "El nombre es obligatorio"
```

✅ **Mínimo 2 caracteres**
```
Error: "El nombre debe tener al menos 2 caracteres"
```

### Campo Email

✅ **No puede estar vacío**
```
Error: "El email es obligatorio"
```

✅ **Formato válido (usa Patterns.EMAIL_ADDRESS)**
```
Error: "Formato de email inválido"
Válidos: usuario@dominio.com, nombre.apellido@empresa.es
Inválidos: usuario@, @dominio, usuario.com
```

### Campo Teléfono

✅ **No puede estar vacío**
```
Error: "El teléfono es obligatorio"
```

✅ **Mínimo 9 dígitos**
```
Error: "El teléfono debe tener al menos 9 dígitos"
```

✅ **Solo números y símbolos permitidos (+, -, (, ), espacio)**
```
Error: "El teléfono solo puede contener números y símbolos +()-"
Válidos: 612345678, +34 612 345 678, (91) 123-4567
Inválidos: 12345, abc123, 612-abc-678
```

### Feedback Visual

- **Campo correcto**: Borde normal (gris/azul)
- **Campo con error**: Borde rojo + mensaje de error debajo
- **Operación exitosa**: Toast verde con mensaje de confirmación

---

## 🧪 Casos de Uso y Pruebas

### Caso 1: Agregar Cliente Válido
**Entrada:**
- Nombre: "María García"
- Email: "maria.garcia@email.com"
- Teléfono: "634567890"

**Resultado Esperado:**
✅ Cliente guardado correctamente
✅ Aparece en la lista
✅ Toast: "Cliente agregado correctamente"

### Caso 2: Agregar Cliente con Email Inválido
**Entrada:**
- Nombre: "Pedro López"
- Email: "pedro@"
- Teléfono: "612345678"

**Resultado Esperado:**
❌ No se guarda
❌ Error en campo email: "Formato de email inválido"

### Caso 3: Búsqueda Funcional
**Datos en BD:**
- Juan Pérez (juan@email.com)
- María García (maria@gmail.com)
- Pedro López (pedro@hotmail.com)

**Búsqueda:** "gmail"

**Resultado Esperado:**
✅ Solo muestra: María García
✅ Contador: "Resultados: 1 de 3"

### Caso 4: Eliminar con Confirmación
**Acción:** Mantener presionado sobre "Juan Pérez"

**Resultado Esperado:**
✅ Aparece AlertDialog
✅ Mensaje: "¿Estás seguro de que deseas eliminar a Juan Pérez?"
✅ Botones: "Eliminar" y "Cancelar"

---

## 🎓 Conceptos Técnicos Aplicados

### SQLite y Persistencia
- **SQLiteOpenHelper**: Creación y gestión de la base de datos
- **Patrón Singleton**: Una única instancia de DatabaseHelper
- **Operaciones CRUD**: Insert, Update, Delete, Query
- **Cursor**: Lectura de datos de la BD
- **ContentValues**: Inserción y actualización de registros

### RecyclerView y Adapter
- **ViewHolder Pattern**: Optimización de memoria y rendimiento
- **Adapter Personalizado**: ClientesAdapter con lógica propia
- **notifyDataSetChanged()**: Actualización de la UI tras cambios
- **LinearLayoutManager**: Disposición vertical de ítems

### Ciclo de Vida de Activities
- **onCreate()**: Inicialización de vistas y configuración
- **onResume()**: Actualización de datos al volver a la pantalla
- **onActivityResult()**: Recepción de resultados de otras activities
- **onBackPressed()**: Control del botón atrás con confirmación

### Eventos y Listeners
- **OnClickListener**: Click normal (editar)
- **OnLongClickListener**: Click largo (eliminar)
- **TextWatcher**: Detección de cambios en texto (búsqueda)
- **AlertDialog**: Confirmaciones interactivas

### Validaciones
- **Patterns.EMAIL_ADDRESS**: Validación de formato de email
- **Regex**: Expresiones regulares para teléfono
- **TextInputLayout**: Feedback visual de errores

### Pasar Datos entre Activities
- **Parcelize**: Serialización eficiente de objetos
- **Intent.putExtra()**: Envío de datos
- **Intent.getParcelableExtra()**: Recepción de datos
- **startActivityForResult()**: Comunicación bidireccional

---

## 📦 Dependencias Gradle
```gradle
dependencies {
    // Core Android
    implementation 'androidx.core:core-ktx:1.12.0'
    implementation 'androidx.appcompat:appcompat:1.6.1'
    
    // Material Design
    implementation 'com.google.android.material:material:1.11.0'
    
    // Layouts
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'androidx.coordinatorlayout:coordinatorlayout:1.2.0'
    
    // RecyclerView
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
}
```

---

## 🐛 Solución de Problemas Comunes

### Error: "Database is locked"
**Causa:** Múltiples conexiones abiertas a la BD  
**Solución:** Usar el patrón Singleton en DatabaseHelper

### Error: "RecyclerView no se actualiza"
**Causa:** No se llama a notifyDataSetChanged()  
**Solución:** Usar `adapter.actualizarLista(nuevaLista)`

### Error: "La app se cierra al eliminar"
**Causa:** ID incorrecto o BD no inicializada  
**Solución:** Verificar que DatabaseHelper.getInstance() se llama correctamente

### Error: "No aparecen los datos al abrir"
**Causa:** No se llama a cargarClientes() en onCreate()  
**Solución:** Añadir `cargarClientes()` en el método onCreate() de MainActivity

---

## 📈 Posibles Mejoras Futuras

- [ ] Exportar clientes a CSV/Excel
- [ ] Importar contactos desde el teléfono
- [ ] Sincronización con Firebase (nube)
- [ ] Categorías o etiquetas para clientes
- [ ] Historial de interacciones con cada cliente
- [ ] Modo oscuro (Dark Mode)
- [ ] Backup automático de la BD
- [ ] Estadísticas y gráficos
- [ ] Ordenar clientes por diferentes criterios
- [ ] Añadir foto de perfil a cada cliente

---

## 👨‍💻 Autor

**Proyecto Académico - 2º DAM**  
Materia: PMDM (Programación Multimedia y Dispositivos Móviles)  
Centro Educativo: [Nombre del Centro]  
Curso: 2024/2025

