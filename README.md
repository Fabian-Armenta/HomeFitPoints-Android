# Memoria Técnica: HomeFitPoints (Android)

### 1. Objetivo de la App
**HomeFitPoints** es una aplicación nativa diseñada para fomentar el hábito del ejercicio en casa a través de la gamificación.

Su objetivo principal es motivar al usuario mediante un sistema de **puntos y niveles** (Principiante, Intermedio, Avanzado) que se desbloquean conforme se completa el historial de entrenamientos.

La app prioriza una experiencia "Local-First" garantizando que el usuario pueda entrenar y registrar su progreso inmediatamente, integrando funcionalidades de respaldo en la nube de forma opcional.

### 2. Descripción del Logo
El isotipo de la aplicación presenta una silueta humana estilizada realizando un levantamiento de pesas (press militar) sobre un fondo de color **Naranja** (`#FF7A00`).

* **Simbolismo:** La figura representa la fuerza, la superación personal y el "triunfo" al terminar una rutina.
* **Color:** Se eligió el naranja como color primario por su psicología asociada a la energía, vitalidad, entusiasmo y juventud.

### 3. Justificación Técnica

* **Dispositivo:** **Móvil Android**. La naturaleza de la app es personal; el usuario lleva el dispositivo consigo al espacio de entrenamiento.
* **Sistema Operativo:** **Android 8.0+ (API 26)**. Se seleccionó esta versión mínima para asegurar compatibilidad con la gran mayoría de dispositivos activos modernos, permitiendo el uso optimizado de librerías de Jetpack y notificaciones avanzadas.
* **Orientaciones:** Exclusivamente **Portrait (Vertical)**. Definido en el `AndroidManifest.xml`, ya que las listas de ejercicios y el temporizador se consumen mejor en formato vertical sin interrupciones.


### 4. Arquitectura de Datos y API
La aplicación consume información dinámica para evitar datos estáticos ("hardcoded"), permitiendo actualizaciones remotas de rutinas.

* **Fuente de Datos:** API REST (Simulada en Postman).
* **Consumo:** Implementado con **Retrofit 2** para el manejo eficiente de peticiones HTTP y **Gson** para el parseo automático de JSON a objetos Kotlin.
* **Manejo de Hilos:** Las peticiones de red se ejecutan en hilos secundarios (IO Dispatcher) para no bloquear la interfaz de usuario.

### 5. Credenciales de Acceso
La aplicación cuenta con una arquitectura híbrida:

* **Modo Invitado (Persistencia Local):** Utiliza `SharedPreferences` para guardar puntos, historial y progreso de nivel localmente, permitiendo el uso inmediato sin internet.
* **Modo Registrado (Autenticación en Nube):**
  Utiliza **Firebase Authentication** para el manejo de sesiones reales.

  Si se desea omitir el registro y probar el login directo:
    * **Usuario de Prueba:** `fabian10@gmail.com`
    * **Contraseña:** `Fabian10`

### 6. Dependencias y Tecnologías
Desarrollada en **Kotlin** utilizando el ecosistema moderno de Android.

**Tecnologías Clave y Conceptos del Módulo:**
* **Kotlin Coroutines (Suspend Functions & LifecycleScope):** Implementación de **multiprocesamiento y procesos en segundo plano**. Se utilizan para la descarga de datos (API), la gestión del temporizador de ejercicios y las operaciones asíncronas de Login/Registro, garantizando una UI fluida.
* **Retrofit & Gson:** Cliente HTTP estándar de la industria para la comunicación con APIs RESTful.
* **Firebase Auth:** Gestión segura de identidad en la nube.
* **SharedPreferences:** Persistencia de datos primitivos y serialización JSON (Gson) para guardar el historial de entrenamientos y configuración de perfil localmente.
* **Android Views (XML):** Diseño de interfaces complejas utilizando `ConstraintLayout`, `RecyclerView` (listas optimizadas), `CardView` y `VideoView` para la reproducción multimedia local (bucle de video).
* **Custom Views:** Implementación manual de gráficas de barras utilizando `LinearLayouts` ponderados (Weights) y Drawables personalizados, demostrando dominio en la construcción de UI sin depender de librerías externas de gráficos.
* **Connectivity Manager:** Detección en tiempo real del estado de la red para manejar modos offline/online.

### 7. Alcances y Roadmap (Mejoras Futuras)
**Alcance Actual (v1.0):**
* Ciclo completo de entrenamiento (Lista -> Detalle -> Ejecución -> Victoria).
* Sistema de niveles y bloqueo de rutinas.
* Gráficas de progreso semanal y estadísticas de favoritos.
* Autenticación real y edición de perfil.

**Roadmap (v2.0):**

* **Sincronización en la Nube (Data Merging)**: Implementación de un algoritmo de fusión para sincronizar el progreso local con Firestore al iniciar sesión en múltiples dispositivos.

* **Notificaciones Push**: Recordatorios personalizados basados en los días de inactividad del usuario.
* **Modo Social**: Tablas de clasificación (Leaderboards) para competir con amigos.

### 8. Demo de la App

Puedes ver el video del funcionamiento de la app (versión conceptual) aquí:

**[Ver video en YouTube](https://youtube.com/shorts/-skHXFv0G_Q)**

### 9. Autoría
**Desarrollado por:** Luis Fabian Armenta Chora

**Curso:** Diplomado de Desarrollo de Aplicaciones para Dispositivos Móviles Emisión 14

**Fecha:** Diciembre 2025

---
*Este proyecto fue creado con fines exclusivamente académicos y educativos, demostrando la paridad funcional entre plataformas iOS y Android.*