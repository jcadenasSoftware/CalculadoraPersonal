# 🧮 Calculadora Personal

Aplicación de calculadora avanzada para Android desarrollada con Jetpack Compose y Kotlin.

## 📱 Características Principales

### Operaciones Básicas
- **Suma (+)**: Realiza sumas de números enteros y decimales
- **Resta (-)**: Resta números con soporte para resultados negativos
- **Multiplicación (×)**: Multiplica valores numéricos
- **División (÷)**: Divide números con protección contra división por cero

### Operaciones Avanzadas
- **Raíz Cuadrada (√)**: Calcula la raíz cuadrada de números positivos
- **Porcentaje (%)**: Calcula porcentajes de manera inteligente:
  - Solo número + %: Convierte a decimal (ej: 50% = 0.5)
  - Número + operación + %: Calcula el porcentaje del primer número
    - Ejemplo: `100 + 10%` = 110 (suma el 10% de 100)
    - Ejemplo: `200 - 15%` = 170 (resta el 15% de 200)
    - Ejemplo: `50 × 20%` = 10 (multiplica 50 por 0.2)

### Funciones Especiales

#### 📜 Historial de Operaciones
- **Visualización completa**: Todas las operaciones realizadas se guardan en el historial
- **Operaciones en cadena**: El resultado de una operación se convierte en el primer número de la siguiente
- **Última operación destacada**: La operación más reciente aparece resaltada
- **Edición de historial**: 
  - Toca cualquier operación del historial para editarla
  - Al modificar una operación intermedia, el sistema recalcula automáticamente todas las operaciones posteriores
  - Útil para corregir errores sin perder el trabajo realizado

#### 🎨 Temas Personalizables
- **Modo Oscuro**: Tema oscuro predeterminado con colores suaves para reducir la fatiga visual
- **Modo Claro**: Tema claro alternativo con alto contraste
- **Cambio instantáneo**: Usa el botón ☀️/🌙 en la esquina superior derecha

#### 📐 Diseño Responsive
- **Adaptable a tablets**: Interfaz optimizada para tablets en modo retrato
- **Ajuste automático**: Tamaños de texto y botones se adaptan al tamaño de pantalla
- **Orientación fija**: Solo modo vertical para mejor experiencia de uso

## 🎯 Cómo Usar

### Operaciones Simples
1. **Ingresa el primer número** tocando los dígitos
2. **Selecciona una operación** (+, -, ×, ÷)
3. **Ingresa el segundo número**
4. **Presiona "="** para ver el resultado

### Usando Porcentajes
```
Para calcular el 15% de 200:
200 × 15% =
Resultado: 30

Para sumar el 10% a un valor:
100 + 10% =
Resultado: 110

Para restar el 20% de 500:
500 - 20% =
Resultado: 400

Para convertir porcentaje a decimal:
25% =
Resultado: 0.25
```

### Operaciones en Cadena
```
Ejemplo de suma continua:
10 + 5 = 15
    + 3 = 18
    + 2 = 20
```
El resultado de cada operación se usa automáticamente como primer número de la siguiente.

### Editando el Historial
1. **Toca cualquier operación** en el historial
2. La operación se cargará en la calculadora para edición
3. **Modifica el segundo número** o la operación
4. **Presiona "="** para recalcular
5. Todas las operaciones posteriores se actualizarán automáticamente

### Raíz Cuadrada
```
Para calcular √64:
64 √ =
Resultado: 8
```

## 🎨 Interfaz de Usuario

### Áreas de la Pantalla
1. **Título**: "Calculadora Personal" en la parte superior
2. **Botón de tema**: Esquina superior derecha (☀️/🌙)
3. **Historial**: Muestra todas las operaciones realizadas
4. **Expresión actual**: Muestra la operación que estás escribiendo
5. **Pantalla principal**: Número grande mostrando el valor actual
6. **Teclado**: Botones organizados en 5 filas

### Disposición del Teclado
```
[  C  ] [  √  ] [  %  ] [  ÷  ]
[  7  ] [  8  ] [  9  ] [  ×  ]
[  4  ] [  5  ] [  6  ] [  -  ]
[  1  ] [  2  ] [  3  ] [  +  ]
[  0  ] [  .  ] [ ⌫  ] [  =  ]
```

### Colores de Botones
- **Rojo (C)**: Botón de borrado total
- **Naranja**: Botones de operaciones especiales (√, %)
- **Operaciones**: Botones de suma, resta, multiplicación, división
- **Números**: Botones del 0-9
- **Verde (=)**: Botón de calcular resultado

## ⚙️ Funcionalidades Técnicas

### Límites y Validaciones
- **Longitud máxima**: 10 dígitos por número
- **Formato de números**: Separadores de miles automáticos (comas)
- **Decimales**: Hasta 2 decimales en resultados
- **División por cero**: Protegida (retorna 0)
- **Raíz cuadrada**: Solo acepta números positivos

### Gestión de Estado
- **Persistencia**: Los cálculos se mantienen al rotar la pantalla
- **Modo de edición**: El sistema detecta y gestiona la edición de historial
- **Recálculo automático**: Actualiza operaciones en cadena al editar

## 📋 Requisitos Técnicos

- **Android**: Versión mínima compatible definida en `AndroidManifest.xml`
- **Arquitectura**: MVVM (Model-View-ViewModel)
- **UI Framework**: Jetpack Compose
- **Lenguaje**: Kotlin 100%

## 🏗️ Estructura del Proyecto

```
app/src/main/java/com/jaccsoftware/calculadorapersonal/
├── MainActivity.kt              # Actividad principal
├── Calculator.kt                # Interfaz de usuario (Composables)
├── CalculatorViewModel.kt       # Lógica de negocio
├── CalculatorOperation.kt       # Operaciones y estados
└── ui/theme/                    # Temas y colores
```

## 🚀 Instalación y Desarrollo

### Clonar el Repositorio
```bash
git clone https://github.com/jcadenasSoftware/CalculadoraPersonal.git
cd CalculadoraPersonal
```

### Abrir en Android Studio
1. Abre Android Studio
2. File → Open → Selecciona la carpeta del proyecto
3. Espera a que Gradle sincronice las dependencias
4. Conecta un dispositivo Android o inicia un emulador
5. Run → Run 'app'

### Compilar APK
```bash
# Debug APK
./gradlew assembleDebug

# Release APK (requiere configuración de firma)
./gradlew assembleRelease
```

## 📝 Notas de Desarrollo

### Características de Implementación
- **ViewModel**: Gestiona el estado de la calculadora y la lógica de negocio
- **State Management**: Usa `mutableStateOf` para reactividad
- **Formato de números**: Función robusta que maneja separadores de miles y decimales
- **Historial inmutable**: Usa listas inmutables para prevenir bugs
- **Edge-to-edge**: Interfaz moderna que aprovecha toda la pantalla

### Buenas Prácticas Aplicadas
- ✅ Separación de responsabilidades (UI / ViewModel / Models)
- ✅ Composables reutilizables
- ✅ Manejo de errores en operaciones matemáticas
- ✅ Soporte de temas Material 3
- ✅ Diseño responsive y adaptable
- ✅ Código documentado en español

## 📄 Licencia

Este proyecto es de código abierto. Consulta el archivo LICENSE para más detalles.

## 👨‍💻 Autor

**JC Cadenas Software**
- GitHub: [@jcadenasSoftware](https://github.com/jcadenasSoftware)

## 🤝 Contribuciones

Las contribuciones son bienvenidas. Por favor:
1. Haz fork del proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'feat: Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## 📞 Soporte

Si encuentras algún bug o tienes sugerencias, por favor abre un issue en GitHub.

---

Hecho con ❤️ y Kotlin
