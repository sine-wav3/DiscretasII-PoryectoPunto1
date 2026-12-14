# Gramáticas formales: documentación con lemas y trazas matemáticas

**Proyecto de Matemáticas Discretas II, puntos 1, 2 y 3**
Escuela de Ingeniería de Sistemas y Computación, Universidad del Valle

---

## Tabla de contenido

1. [Enunciado y alcance](#1-enunciado-y-alcance)
2. [Marco teórico y notación](#2-marco-teórico-y-notación)
3. [Gramáticas de ejemplo usadas en el documento](#3-gramáticas-de-ejemplo-usadas-en-el-documento)
4. [Punto 1: ingreso y modificación de la gramática](#4-punto-1-ingreso-y-modificación-de-la-gramática)
5. [Punto 2: pertenencia de una frase](#5-punto-2-pertenencia-de-una-frase)
6. [Punto 3: generación de frases](#6-punto-3-generación-de-frases)
7. [Correspondencia entre la teoría y el código](#7-correspondencia-entre-la-teoría-y-el-código)
8. [Casos de prueba verificados](#8-casos-de-prueba-verificados)
9. [Complejidad, límites y limitaciones](#9-complejidad-límites-y-limitaciones)

> **Sobre las trazas.** Los veredictos, las derivaciones y los conteos de este documento son la salida real de las opciones 4 y 5 del programa. Los "niveles" de la búsqueda en anchura (secciones 5 y 6) se obtuvieron instrumentando el mismo algoritmo con las mismas clases (`Derivador`, etc.), porque el programa solo imprime el resultado final. Las demostraciones marcadas como *esquema* son argumentos completos en su idea pero escritos de forma breve.

---

## 1. Enunciado y alcance

Dada una gramática **G = (V, T, S, P)**, el programa debe:

| Punto | Requerimiento | Opción del menú |
|---|---|---|
| 1 | Ingresar V, T, S y P, y permitir **modificarlos** para obtener otras frases | 1, 2 y 3 |
| 2 | Determinar si una frase (ej: `aabbcc`) **pertenece** a la gramática | 4 |
| 3 | Generar **al menos 10 frases** y, si no hay tantas, **indicar que llegó al límite** | 5 |

El programa acepta **gramáticas de tipo 0** (sin restricciones), es decir, con lados izquierdos de varios símbolos, como `CB -> BC`. Esto es necesario para lenguajes como aⁿbⁿcⁿ, que ninguna gramática libre de contexto puede generar.

---

## 2. Marco teórico y notación

### 2.1 Definiciones

| Concepto | Definición |
|---|---|
| **Gramática** | G = (V, T, S, P): V vocabulario, T ⊆ V terminales, S ∈ V − T símbolo inicial, P conjunto finito de producciones |
| **No terminales** | N = V − T |
| **Producción** | α → β con α ∈ V⁺ (contiene al menos un símbolo de N) y β ∈ V* |
| **Paso de derivación** | Si (α → β) ∈ P y u = xαy, entonces u ⇒ xβy |
| **Derivación** | u ⇒\* v si existe u = u₀ ⇒ u₁ ⇒ … ⇒ uₖ = v, con k ≥ 0. Su **longitud** es k |
| **Forma sentencial** | Toda u ∈ V\* con S ⇒\* u. Se escribe F(G) al conjunto de todas ellas |
| **Frase** | Forma sentencial formada solo por terminales |
| **Lenguaje** | L(G) = { w ∈ T\* : S ⇒\* w } |
| **Cadena vacía** | λ. En el programa se escribe `lambda` (también `λ` o `ε`) y se guarda como `""` |

### 2.2 Clasificación de Chomsky y gramáticas monótonas

| Tipo | Restricción sobre cada producción α → β |
|---|---|
| 0 (sin restricciones) | Ninguna adicional |
| 1 (sensible al contexto) | \|α\| ≤ \|β\| |
| 2 (libre de contexto) | α es un único no terminal |
| 3 (regular) | Además, β = terminal o terminal·no terminal |

**Definición (gramática monótona).** G es *monótona* si \|α\| ≤ \|β\| para toda (α → β) ∈ P. Una producción con \|β\| < \|α\| se llama **contractiva** (toda regla lambda lo es, pues \|λ\| = 0 < \|α\|). En el código, `Derivador.esContractiva(P)` responde si G **no** es monótona.

Dos resultados clásicos de la teoría que justifican el diseño del punto 2:

- Para gramáticas **monótonas**, el problema "¿w ∈ L(G)?" es **decidible**.
- Para gramáticas de **tipo 0** en general, es **indecidible**: no existe ningún algoritmo que siempre responda sí o no.

---

## 3. Gramáticas de ejemplo usadas en el documento

| Nombre | Producciones | Lenguaje | ¿Monótona? |
|---|---|---|---|
| **G₁** | `S → aSb \| ab` | { aⁿbⁿ : n ≥ 1 } | Sí |
| **G₂** | `S → aBC \| aSBC`, `CB → BC`, `aB → ab`, `bB → bb`, `bC → bc`, `cC → cc` | { aⁿbⁿcⁿ : n ≥ 1 } | Sí |
| **G₃** | `S → aSb \| lambda` | { aⁿbⁿ : n ≥ 0 } | **No** (tiene regla lambda) |
| **G₄** | `S → a \| b` | { a, b } | Sí |

Para G₁, G₂ y G₃ el vocabulario es V = {S, a, b} (G₂: {S, B, C, a, b, c}) y T es el conjunto de minúsculas.

### Lema 3.1 (lenguaje de G₁)
L(G₁) = { aⁿbⁿ : n ≥ 1 }.

*Demostración.* (⊇) Para n = 1, S ⇒ ab. Para n ≥ 2, aplicando n − 1 veces `S → aSb` y luego `S → ab`: S ⇒ⁿ⁻¹ aⁿ⁻¹ S bⁿ⁻¹ ⇒ aⁿbⁿ. (⊆) Por inducción sobre la longitud de la derivación: toda forma sentencial de G₁ es de la forma aᵏSbᵏ (k ≥ 0) o aᵏbᵏ (k ≥ 1), y las reglas preservan esa forma. 

### Lema 3.2 (lenguaje de G₂, esquema)
L(G₂) = { aⁿbⁿcⁿ : n ≥ 1 }.

*Esquema.* (⊇) Para n = 2 la derivación completa se muestra en la sección 5.5. (⊆) Cada aplicación de una regla de S agrega exactamente una `a`, una `B` y una `C`, y ninguna otra regla crea ni destruye a esos símbolos salvo transformando `B → b` y `C → c`. Por tanto, en toda frase hay el mismo número n de a, b y c. En cuanto al orden, las reglas `aB → ab`, `bB → bb` exigen que la B tenga a su izquierda una `a` o una `b`, y `bC → bc`, `cC → cc` exigen una `b` o una `c`. Los terminales nunca se mueven, así que ninguna `c` puede quedar a la izquierda de una `b`. La frase tiene la forma aⁿbⁿcⁿ. 

---

## 4. Punto 1: ingreso y modificación de la gramática

### 4.1 Modelo formal

El programa guarda el estado **G = (V, T, S, P)** en la clase `Gramatica`, donde S puede estar sin definir (`null`) mientras se ingresan los datos. Cada símbolo es **un solo carácter**, así que una cadena como `aabbcc` es la secuencia de los símbolos a, a, b, b, c, c.

**Sintaxis de entrada de las producciones** (la interpreta `ParserEntrada`):

```
línea         ::= izquierda "->" alternativa { "|" alternativa }
izquierda     ::= símbolo { símbolo }                 (espacios ignorados)
alternativa   ::= símbolo { símbolo } | "lambda" | "λ" | "ε"
```

Una línea con k alternativas se descompone en k producciones. Por ejemplo, `S -> aSb | ab` produce S → aSb y S → ab. Una alternativa vacía (`S -> a|`) se rechaza para no crear una regla lambda por accidente.

### 4.2 Invariantes del modelo

| N.º | Invariante |
|---|---|
| **I1** | T ⊆ V |
| **I2** | Si S está definido, entonces S ∈ V − T |
| **I3** | Toda (α → β) ∈ P cumple: α ∈ V⁺ con al menos un símbolo de V − T, y β ∈ V\* |
| **I4** | P no tiene producciones repetidas (P es un conjunto) |
| **I5** | `estaCompleta()` ⟹ V − T ≠ ∅ |

### Lema 4.1 (preservación de los invariantes)
Toda operación pública de `Gramatica` que termina sin error preserva I1–I4, y una operación que lanza `IllegalArgumentException` **no modifica** el estado.

*Demostración.* Se revisa cada operación:

| Operación | Efecto sobre (V, T, S, P) | Por qué preserva los invariantes |
|---|---|---|
| `definirVocabulario(V')` | V := V', T := ∅, S := indefinido, P := ∅ | T, S y P quedan vacíos, así que I1–I4 se cumplen trivialmente |
| `definirTerminales(T')` | T := T', S := indefinido, P := ∅ | Se verifica T' ⊆ V (I1) y T' ≠ V. Al reiniciar S y P no queda nada que pueda violar I2–I4 |
| `definirSimboloInicial(s)` | S := s | Se verifica s ∈ V y s ∉ T, que es exactamente I2 |
| `agregarSimbolo(s, esT)` | V := V ∪ {s}; si esT, T := T ∪ {s} | I1 se mantiene. Los símbolos previos conservan su clasificación, así que las producciones siguen cumpliendo I3 |
| `eliminarSimbolo(s)` | V := V − {s}, T := T − {s}, si S = s entonces S := indefinido, P := P − {p : s aparece en p} | Las producciones restantes no usan s, así que siguen dentro de V (I3). S sigue en V − T o queda indefinido (I2) |
| `agregarProduccion(α, β)` | P := P ∪ {α → β} | `crearProduccionValida` verifica los símbolos de α y β en V y que α tenga un no terminal (I3). Se rechaza si ya existe (I4) |
| `reemplazarProduccion(i, α, β)` | Sustituye la i-ésima producción | Mismas validaciones que la anterior. Se permite repetir la que ya ocupa la posición i |
| `eliminarProduccion(i)` | Quita la i-ésima | Un subconjunto de P sigue cumpliendo I3 e I4 |

Como las validaciones ocurren **antes** de modificar las colecciones, un error no deja el estado a medias. 

### Lema 4.2 (la gramática completa tiene un no terminal)
Si `estaCompleta()` es verdadero, entonces V − T ≠ ∅ (I5).

*Demostración.* `estaCompleta()` exige S definido. Por I2, S ∈ V − T. 

> **Consecuencia práctica.** Se puede eliminar un símbolo y dejar V − T vacío (ver la traza 4.3, operación 4), pero entonces S queda indefinido y las opciones 4 y 5 se niegan a ejecutarse. El programa nunca opera con una gramática inconsistente.

### 4.3 Traza matemática de modificaciones

Se parte de G₁ y se aplica una secuencia de operaciones del menú de modificación. Se muestra el estado después de cada una.

```
G₀:  V = {S, a, b}        T = {a, b}        S = S        P = {S→aSb, S→ab}
     L(G₀) = { aⁿbⁿ : n ≥ 1 }

Op 1 · agregarSimbolo('c', terminal)
     V = {S, a, b, c}     T = {a, b, c}     S = S        P = {S→aSb, S→ab}

Op 2 · agregarProduccion("S", "c")
     P = {S→aSb, S→ab, S→c}
     L = { aⁿbⁿ : n ≥ 1 } ∪ { aᵏcbᵏ : k ≥ 0 }
     (porque S ⇒ᵏ aᵏSbᵏ ⇒ aᵏcbᵏ)

Op 3 · eliminarSimbolo('b')           → se eliminan 2 producciones (S→aSb y S→ab)
     V = {S, a, c}        T = {a, c}        S = S        P = {S→c}
     L = { c }

Op 4 · eliminarSimbolo('S')           → se elimina 1 producción (S→c)
     V = {a, c}           T = {a, c}        S = indefinido   P = ∅
     V − T = ∅  ⟹  estaCompleta() = falso  (Lema 4.2, contrarrecíproco)
```

**Operaciones rechazadas** (el estado no cambia, por el Lema 4.1), estando en el estado posterior a la Op 3:

| Operación | Motivo del rechazo | Invariante |
|---|---|---|
| `agregarProduccion("a", "c")` | Lado izquierdo sin no terminal | I3 |
| `agregarProduccion("S", "d")` | `d` no pertenece a V | I3 |
| `agregarProduccion("S", "c")` | Producción repetida | I4 |
| `definirSimboloInicial('a')` | `a` es terminal | I2 |

La **modificación de la gramática** que pide el enunciado permite probar distintas variantes sin reiniciar el programa. Por ejemplo, desde G₁ se agrega `lambda` para obtener G₃, y la opción 5 pasa a producir también la cadena vacía.

---

## 5. Punto 2: pertenencia de una frase

### 5.1 Planteamiento

**Problema.** Dados G y w ∈ T\*, decidir si w ∈ L(G), es decir, si existe una derivación S ⇒\* w.

**Algoritmo** (`VerificadorPertenencia.verificar`): búsqueda en anchura (BFS) sobre las formas sentenciales.

```
límite := |w|               si G es monótona
límite := |w| + 10          si G tiene producciones contractivas   (MARGEN_CONTRACTIVA)

visitadas := { S };  cola := [ S ]
mientras cola no vacía:
    u := sacar(cola)
    si u = w:  devolver PERTENECE  (más la derivación, reconstruida con "padre")
    para cada forma v tal que u ⇒ v:               (Derivador.aplicarUnPaso)
        si |v| > límite:  marcar "podado" y descartar
        si v ya fue visitada:  descartar
        si |visitadas| ≥ MAX_ESTADOS:  devolver INDETERMINADO
        registrar v (con padre u) y encolarla
al agotar la cola:
    si G es monótona  o  no hubo poda:  devolver NO_PERTENECE
    en otro caso:  devolver INDETERMINADO
```

Las formas se generan aplicando **cada producción en cada posición** donde su lado izquierdo aparece, incluyendo apariciones solapadas (por eso `Derivador` avanza con `pos + 1`).

### 5.2 Lemas

#### Lema 5.1 (monotonía de las longitudes)
Si G es monótona y u ⇒ v, entonces \|u\| ≤ \|v\|. En consecuencia, si u ⇒\* v, entonces \|u\| ≤ \|v\|.

*Demostración.* Sea u = xαy y v = xβy con (α → β) ∈ P. Entonces \|v\| = \|u\| − \|α\| + \|β\| ≥ \|u\|, pues \|β\| ≥ \|α\|. La segunda parte sale por inducción sobre la longitud de la derivación. 

#### Lema 5.2 (la poda por longitud es segura)
Sea G monótona y w ∈ T\*. Entonces S ⇒\* w si y solo si existe una derivación S = u₀ ⇒ u₁ ⇒ … ⇒ uₖ = w con \|uᵢ\| ≤ \|w\| para todo i.

*Demostración.* (⇐) Es inmediata. (⇒) Sea S = u₀ ⇒ … ⇒ uₖ = w cualquier derivación de w. Por el Lema 5.1, \|u₀\| ≤ \|u₁\| ≤ … ≤ \|uₖ\| = \|w\|, así que todas sus formas ya cumplen la cota. 

#### Lema 5.3 (finitud del espacio de búsqueda)
El número de cadenas de V\* de longitud a lo sumo n es

> \|Fₙ\| = 1 + \|V\| + \|V\|² + … + \|V\|ⁿ

*Demostración.* Hay \|V\|ⁱ cadenas de longitud exactamente i. Se suman para i = 0, …, n. 

*Ejemplo.* Para G₂ (\|V\| = 6) y n = 6: \|F₆\| = 1 + 6 + 36 + 216 + 1296 + 7776 + 46656 = **55 987**. El algoritmo solo explora las que son **alcanzables** desde S: en la traza 5.5 son apenas 13.

#### Lema 5.4 (minimalidad de la derivación encontrada)
Si el algoritmo devuelve PERTENECE, la derivación que entrega tiene **longitud mínima** entre todas las derivaciones de w.

*Demostración.* La cola es FIFO, así que las formas se procesan por niveles: primero las que están a 1 paso de S, luego a 2, etc. Cada forma queda registrada la primera vez que se descubre, es decir, en su nivel mínimo, y su "padre" pertenece al nivel anterior. Por eso el camino reconstruido desde w hasta S tiene exactamente nivel(w) pasos, que es la distancia mínima. 

### 5.3 Teoremas

#### Teorema 5.1 (terminación)
El algoritmo siempre termina.

*Demostración.* Cada forma se encola a lo sumo una vez (mapa `padre`) y solo se encolan formas con longitud ≤ límite, que son finitas (Lema 5.3). Además `MAX_ESTADOS` acota la cantidad explícitamente. 

#### Teorema 5.2 (corrección y completitud para gramáticas monótonas)
Si G es monótona, el algoritmo devuelve PERTENECE exactamente cuando w ∈ L(G) y NO_PERTENECE exactamente cuando w ∉ L(G). Nunca devuelve INDETERMINADO, salvo que se agote `MAX_ESTADOS`.

*Demostración.* Con límite = \|w\|, el grafo explorado contiene **todas** las derivaciones cuyas formas miden a lo sumo \|w\|. Por el Lema 5.2, si w ∈ L(G), alguna de ellas llega a w, y el BFS la encuentra. Si w ∉ L(G), ninguna llega a w, y la cola termina por vaciarse. Cualquier forma descartada por la poda no pertenece a ninguna derivación de w (Lema 5.2). 

#### Proposición 5.3 (gramáticas con producciones contractivas)
Si G tiene producciones contractivas, entonces:

1. **PERTENECE es siempre correcto** (se exhibe una derivación real).
2. **NO_PERTENECE es correcto cuando no hubo poda:** el conjunto de formas visitadas es cerrado bajo ⇒ y contiene a S, luego es igual a F(G), y w no está en él.
3. Si **hubo poda** y no se encontró w, el algoritmo devuelve **INDETERMINADO**: podría existir una derivación que pase por formas más largas que el límite.

Esto no es una debilidad del programa: para gramáticas de tipo 0 no existe un algoritmo que siempre decida (Sección 2.2), así que un veredicto de tres valores es lo honesto.

### 5.4 Resultado clave sobre G₂

#### Lema 5.5 (longitud de toda derivación en G₂)
Toda derivación S ⇒\* aⁿbⁿcⁿ en G₂ tiene **exactamente** n(n + 5)/2 pasos.

*Demostración (esquema).* Se cuentan los pasos por tipo de regla:

1. **Reglas de S:** cada una agrega una `a`, y solo ellas crean `a`. Hay exactamente n aplicaciones (n − 1 de `S → aSBC` y 1 de `S → aBC`).
2. **Reglas de conversión** (`aB→ab`, `bB→bb`, `bC→bc`, `cC→cc`): cada B y cada C se convierte exactamente una vez, lo que da n + n = 2n pasos.
3. **Intercambios `CB → BC`:** se llama *inversión* a un par (C a la izquierda de una B). Una regla de S inserta un bloque BC a la izquierda de las k letras B ya existentes, así que crea k inversiones. En total se crean 0 + 1 + … + (n − 1) = n(n − 1)/2. Cada intercambio elimina exactamente una, y ninguna otra regla crea inversiones. Todas deben eliminarse, porque los terminales no se mueven y no puede quedar una `c` a la izquierda de una `b`. Por lo tanto hay exactamente n(n − 1)/2 intercambios.

Total: n + 2n + n(n − 1)/2 = **n(n + 5)/2**. 

**Comprobación con el programa** (longitud de la derivación que entrega la opción 4):

| n | 1 | 2 | 3 | 4 | 5 |
|---|---|---|---|---|---|
| Pasos obtenidos | 3 | 7 | 12 | 18 | 25 |
| n(n + 5)/2 | 3 | 7 | 12 | 18 | 25 |

Como consecuencia, la frase aⁿbⁿcⁿ aparece en el nivel n(n + 5)/2 del BFS: para n = 10 es el nivel **75**.

### 5.5 Trazas matemáticas

#### Traza A: G₁, w = `aabb` (PERTENECE)

|w| = 4, G₁ es monótona, así que **límite = 4**.

| Nivel | Formas del nivel | Descartadas por poda (\|v\| > 4) |
|---|---|---|
| N₀ | `S` | |
| N₁ | `aSb`, `ab` | `aaSbb` (longitud 5) |
| N₂ | `aabb` ← **es w** | |

Derivación devuelta (2 pasos, mínima por el Lema 5.4):

```
S  ⇒  aSb  ⇒  aabb
      (S→aSb) (S→ab)
```

#### Traza B: G₁, w = `aab` (NO PERTENECE)

|w| = 3, **límite = 3**.

| Nivel | Formas del nivel | Descartadas por poda (\|v\| > 3) |
|---|---|---|
| N₀ | `S` | |
| N₁ | `aSb`, `ab` | `aaSbb` (5), `aabb` (4) |
| N₂ | (vacío) | |

La cola se vacía con **3 formas visitadas** (S, aSb, ab). Como G₁ es monótona, el Teorema 5.2 garantiza que **aab ∉ L(G₁)**. Esto coincide con el Lema 3.1, ya que la cantidad de a y de b debe ser igual.

#### Traza C: G₂, w = `aabbcc` (PERTENECE)

|w| = 6, **límite = 6**.

| Nivel | Formas del nivel (todas con \|u\| ≤ 6) | Descartadas |
|---|---|---|
| N₀ | `S` | |
| N₁ | `aBC`, `aSBC` | `aaSBCBC` (7) |
| N₂ | `abC`, `aaBCBC` | |
| N₃ | `abc`, `aaBBCC`, `aabCBC` | |
| N₄ | `aabBCC`, `aabcBC` | |
| N₅ | `aabbCC` | |
| N₆ | `aabbcC` | |
| N₇ | `aabbcc` ← **es w** | |

Se descubrieron **13 formas** (1 + 2 + 2 + 3 + 2 + 1 + 1 + 1) frente a las 55 987 posibles del Lema 5.3. Derivación devuelta (7 pasos = 2·(2 + 5)/2 por el Lema 5.5):

```
S  ⇒  aSBC     (S → aSBC)
   ⇒  aaBCBC   (S → aBC)
   ⇒  aaBBCC   (CB → BC)      un intercambio: n(n−1)/2 = 1
   ⇒  aabBCC   (aB → ab)
   ⇒  aabbCC   (bB → bb)
   ⇒  aabbcC   (bC → bc)
   ⇒  aabbcc   (cC → cc)
```

La cantidad de pasos por tipo coincide con el Lema 5.5: **2** reglas de S, **1** intercambio y **4** conversiones (2n = 4).

#### Traza D: G₂, w = `aabbc` (NO PERTENECE)

|w| = 5, **límite = 5**.

| Nivel | Formas del nivel | Descartadas por poda (\|v\| > 5) |
|---|---|---|
| N₀ | `S` | |
| N₁ | `aBC`, `aSBC` | `aaBCBC` (6), `aaSBCBC` (7) |
| N₂ | `abC` | |
| N₃ | `abc` | |
| N₄ | (vacío) | |

Se visitan **5 formas** y la cola se vacía. Por el Teorema 5.2, aabbc ∉ L(G₂). El Lema 3.2 lo confirma: tiene 2 a, 2 b y 1 c.

#### Traza E: G₃, w = `aabb` (PERTENECE) y `lambda` (PERTENECE)

G₃ tiene una regla lambda, así que es contractiva y **límite = |w| + 10**.

```
aabb   :  S  ⇒  aSb  ⇒  aaSbb  ⇒  aabb          (S→aSb, S→aSb, S→lambda)
lambda :  S  ⇒  λ                                (S→lambda, 1 paso)
```

El primer caso pasa por una forma más larga (`aaSbb`, longitud 5) que la frase (longitud 4): por eso las gramáticas contractivas necesitan un margen y no se puede podar con \|w\|.

#### Traza F: G₃, w = `aab` (INDETERMINADO)

|w| = 3, G₃ es contractiva, **límite = 13**. Las formas con longitud ≤ 13 son aᵏSbᵏ (2k + 1 ≤ 13, es decir, k = 0..6: **7 formas**) y aᵏbᵏ (2k ≤ 13, k = 0..6: **7 formas**), con un total de **14 visitadas**, igual que el valor que reporta el programa.

La cola se vacía **con poda** (se descartaron formas más largas que 13), por lo que la Proposición 5.3 solo permite responder **INDETERMINADO**. Matemáticamente aab ∉ L(G₃), pero el algoritmo no puede demostrarlo en general porque tendría que descartar derivaciones arbitrariamente largas. Cuando esto ocurre el programa lo informa de forma explícita en lugar de dar un "NO" que podría ser incorrecto.

---

## 6. Punto 3: generación de frases

### 6.1 Planteamiento

**Problema.** Dada una cantidad *c* y una longitud máxima *L* para las formas intermedias, producir hasta *c* elementos distintos de L(G), o informar que se llegó al límite.

**Algoritmo** (`GeneradorFrases.generar`): el mismo BFS del punto 2, sin una frase objetivo.

```
visitadas := { S };  cola := [ S ];  frases := []
mientras cola no vacía:
    u := sacar(cola)
    si u está formada solo por terminales:         (Derivador.esTerminal)
        agregar u a frases
        si |frases| = c:  devolver (frases, sin límite)
        continuar                                   (una frase no se deriva más)
    para cada v tal que u ⇒ v:
        si |v| > L:  marcar "podado" y descartar
        si v ya fue visitada:  descartar
        si |visitadas| ≥ MAX_ESTADOS:  devolver (frases, límite de exploración)
        registrar v y encolarla
al agotar la cola:
    si hubo poda:    límite = "L es insuficiente, aumentar L"
    si no hubo poda: límite = "el lenguaje es finito"
```

### 6.2 Lemas

#### Lema 6.1 (completitud del generador para gramáticas monótonas)
Si G es monótona y el generador termina agotando la cola, la lista que entrega es **exactamente**

> { w ∈ L(G) : \|w\| ≤ L }.

*Demostración.* (⊆) Todo terminal que sale de la cola es forma sentencial y, por tanto, está en L(G); además mide a lo sumo L. (⊇) Sea w ∈ L(G) con \|w\| ≤ L. Por el Lema 5.2, existe una derivación de w con todas sus formas de longitud ≤ \|w\| ≤ L. Ninguna fue podada, así que el BFS las visita todas y w llega a salir de la cola. Cada frase se registra una sola vez gracias al conjunto de visitadas. 

#### Lema 6.2 (orden de las frases)
Las frases se entregan en orden no decreciente de **d(w)**, la longitud de su derivación más corta.

*Demostración.* Es consecuencia del recorrido por niveles (Lema 5.4): una frase sale de la cola al procesarse su nivel d(w), y los niveles se procesan en orden. 

> No equivale necesariamente a orden por longitud de la frase, pero en G₁ y G₂ sí coinciden, porque d crece con n.

#### Lema 6.3 (criterio de lenguaje finito)
Si la cola se agota **sin ninguna poda**, entonces L(G) es **finito** y la lista entregada es **todo** L(G).

*Demostración.* Sin poda, el conjunto de visitadas contiene a S y es cerrado bajo ⇒, luego es igual a F(G). Como es finito (se terminó de explorar), F(G) es finito y L(G) ⊆ F(G) también. Todas las frases de F(G) salieron de la cola. 

*Nota.* Si hubo poda, **no** se puede concluir que L(G) sea infinito, solo que con ese L la búsqueda quedó incompleta. Por eso el mensaje que ve el usuario dice "aumente la longitud máxima".

#### Lema 6.4 (cantidad de frases con una cota L)
Para las gramáticas de ejemplo, con cota L el generador encuentra exactamente:

| Gramática | Frases con cota L | Justificación |
|---|---|---|
| G₁ | ⌊L / 2⌋ | aⁿbⁿ mide 2n, se necesita 2n ≤ L (Lema 6.1) |
| G₂ | ⌊L / 3⌋ | aⁿbⁿcⁿ mide 3n, se necesita 3n ≤ L (Lema 6.1) |

*Demostración.* Aplicar el Lema 6.1 con los lenguajes de los Lemas 3.1 y 3.2. 

Para cumplir con las **10 frases** que pide el enunciado: G₁ requiere L ≥ 20 y G₂ requiere L ≥ 30.

### 6.3 Trazas matemáticas

#### Traza G: G₁, c = 3, L = 6

Se muestra la cola paso a paso (el programa real solo imprime el resultado final):

| Paso | Se saca de la cola | Acción | Cola después |
|---|---|---|---|
| 1 | `S` | Se encolan `aSb`, `ab` | `aSb`, `ab` |
| 2 | `aSb` | Se encolan `aaSbb`, `aabb` | `ab`, `aaSbb`, `aabb` |
| 3 | `ab` | **Frase n.º 1** (terminal) | `aaSbb`, `aabb` |
| 4 | `aaSbb` | `aaaSbbb` (7 > 6) **se descarta**. Se encola `aaabbb` | `aabb`, `aaabbb` |
| 5 | `aabb` | **Frase n.º 2** | `aaabbb` |
| 6 | `aaabbb` | **Frase n.º 3**, meta cumplida | |

Resultado: `ab`, `aabb`, `aaabbb`, en el orden de d(w) = 1, 2, 3 (Lema 6.2).

#### Traza H: G₄, c = 5, L = 10 (el límite es "lenguaje finito")

| Paso | Se saca de la cola | Acción |
|---|---|---|
| 1 | `S` | Se encolan `a`, `b` |
| 2 | `a` | **Frase n.º 1** |
| 3 | `b` | **Frase n.º 2** |
| fin | cola vacía | Se visitaron 3 formas, **sin poda** |

Se pidieron 5 frases y solo hay 2. Como no hubo poda, el Lema 6.3 permite afirmar que L(G₄) = { a, b } es finito. El programa muestra:
`LÍMITE ALCANZADO: La gramática solo genera 2 frases distintas (el lenguaje es finito).`

#### Traza I: G₃, c = 3, L = 12 (aparece la cadena vacía)

| Paso | Se saca de la cola | Acción |
|---|---|---|
| 1 | `S` | Se encolan `aSb` y `λ` |
| 2 | `aSb` | Se encolan `aaSbb`, `ab` |
| 3 | `λ` | **Frase n.º 1**: la cadena vacía (el programa la muestra como `lambda`) |
| 4 | `aaSbb` | Se encolan `aaaSbbb`, `aabb` |
| 5 | `ab` | **Frase n.º 2** |
| 6 | `aaaSbbb` | Se encolan `aaaaSbbbb`, `aaabbb` |
| 7 | `aabb` | **Frase n.º 3**, meta cumplida |

Obsérvese el orden por d(w): d(λ) = 1, d(ab) = 2, d(aabb) = 3, que difiere del orden de longitud solo en que λ (longitud 0) va primero, como era de esperar.

#### Traza J: G₂, tres configuraciones del límite (resultados reales)

| c | L | Frases entregadas | Formas visitadas | ¿Límite? |
|---|---|---|---|---|
| 3 | 9 | `abc`, `aabbcc`, `aaabbbccc` | 37 | No (meta cumplida) |
| 10 | 12 | `abc`, `aabbcc`, `aaabbbccc`, `aaaabbbbcccc` (**4**) | 106 | **Sí**: la cota L = 12 solo admite ⌊12/3⌋ = 4 (Lema 6.4) |
| 10 | 30 | aⁿbⁿcⁿ para n = 1, …, 10 (**10**) | 123 020 | No (meta cumplida) |

La segunda fila es el caso en que el programa debe informar el límite. El mensaje es: *"Con formas intermedias de hasta 12 símbolos solo se encontraron 4 frases. Aumente la longitud máxima para buscar más."*

---

## 7. Correspondencia entre la teoría y el código

| Resultado | Dónde se implementa |
|---|---|
| Invariantes I1–I4, Lema 4.1 | `Gramatica`: `definirTerminales`, `definirSimboloInicial`, `crearProduccionValida`, `eliminarSimbolo` |
| Lema 4.2 (I5) | `Gramatica.estaCompleta()`, usado como guarda en las opciones 4 y 5 |
| Sintaxis de las producciones | `ParserEntrada.parsearProducciones` |
| Paso de derivación u ⇒ v | `Derivador.aplicarUnPaso` |
| Gramática monótona / contractiva | `Derivador.esContractiva` |
| Formas sentenciales terminales (frases) | `Derivador.esTerminal` |
| Lema 5.2 (poda segura), límite = \|w\| | `VerificadorPertenencia`: variable `limite` |
| Margen para producciones contractivas | `VerificadorPertenencia.MARGEN_CONTRACTIVA` |
| Lema 5.4 (minimalidad) | Cola FIFO (`ArrayDeque`) y reconstrucción con el mapa `padre` |
| Teorema 5.1 (terminación) | Mapa `padre` (visitadas) y `MAX_ESTADOS` |
| Veredicto de tres valores (Prop. 5.3) | `enum Veredicto` y la bandera `podado` |
| Lemas 6.1 y 6.3 | `GeneradorFrases`: parámetro `longitudMax` y bandera `podado` |
| Mensaje "límite alcanzado" | `GeneradorFrases.Resultado` y `MenuPrincipal.generarFrases` |

---

## 8. Casos de prueba verificados

Resultados reales obtenidos con el programa.

**Punto 2: pertenencia**

| Gramática | Frase | Veredicto | Derivación o detalle |
|---|---|---|---|
| G₁ | `aabb` | PERTENECE | `S ⇒ aSb ⇒ aabb` |
| G₁ | `ab` | PERTENECE | `S ⇒ ab` |
| G₁ | `aab` | NO PERTENECE | 3 formas visitadas |
| G₁ | `ba` | NO PERTENECE | |
| G₁ | `lambda` | NO PERTENECE | Sin regla lambda y \|S\| = 1 > 0, no puede derivar λ |
| G₂ | `abc` | PERTENECE | `S ⇒ aBC ⇒ abC ⇒ abc` (3 pasos) |
| G₂ | `aabbcc` | PERTENECE | 7 pasos (traza C) |
| G₂ | `aaabbbccc` | PERTENECE | 12 pasos |
| G₂ | `aabbc` | NO PERTENECE | 5 formas visitadas (traza D) |
| G₂ | `abcabc` | NO PERTENECE | |
| G₃ | `aabb` | PERTENECE | `S ⇒ aSb ⇒ aaSbb ⇒ aabb` |
| G₃ | `lambda` | PERTENECE | `S ⇒ λ` |
| G₃ | `aab` | **INDETERMINADO** | Contractiva, límite 13, 14 visitadas (traza F) |
| G₂ | `abcd` | Error | `d` no es terminal |

**Punto 3: generación**

| Gramática | c | L | Resultado |
|---|---|---|---|
| G₁ | 10 | 20 | `ab`, `aabb`, …, aˡ⁰bˡ⁰ (10 frases, 20 visitadas) |
| G₁ | 10 | 12 | 6 frases y **límite alcanzado** (⌊12/2⌋ = 6) |
| G₂ | 10 | 30 | aⁿbⁿcⁿ, n = 1..10 (10 frases) |
| G₂ | 10 | 12 | 4 frases y **límite alcanzado** (⌊12/3⌋ = 4) |
| G₃ | 5 | 12 | `lambda`, `ab`, `aabb`, `aaabbb`, `aaaabbbb` |
| G₄ | 10 | 10 | 2 frases y **límite alcanzado**: lenguaje finito |

---

## 9. Complejidad, límites y limitaciones

**Complejidad.** En el peor caso se exploran todas las cadenas de V\* de longitud ≤ n, es decir, 1 + \|V\| + … + \|V\|ⁿ (Lema 5.3), un crecimiento **exponencial** en n. En la práctica se explora una fracción pequeña (13 de 55 987 en la traza C), pero G₂ con L = 30 llega a 123 020 formas visitadas (del orden de 0,4 s en el entorno de prueba, dependiente del equipo).

**Parámetros de seguridad.**

| Constante | Valor | Para qué sirve |
|---|---|---|
| `MAX_ESTADOS` | 2 000 000 | Tope de formas distintas en memoria. Si se alcanza, el resultado es INDETERMINADO (punto 2) o "límite de exploración" (punto 3) |
| `MARGEN_CONTRACTIVA` | 10 | Margen de longitud extra cuando hay producciones contractivas |

**Limitaciones.**

1. Cada símbolo es un solo carácter, así que no hay no terminales de varias letras como `<expr>`.
2. Con producciones contractivas, el programa **no puede** garantizar un "NO" (Proposición 5.3). Esto es una limitación teórica, no un defecto del programa.
3. Los resultados del generador dependen de L: con una cota pequeña puede reportar "límite" aunque el lenguaje sea infinito (Lema 6.3, nota).
4. Las derivaciones que muestra el programa son las **más cortas** (Lema 5.4), no necesariamente las más "naturales" para una persona.