# Pruebas - Pet Service

Guía completa para ejecutar y gestionar las pruebas unitarias e integración del Pet Service.

## Estructura de Tests

```
src/test/java/com/petservice/
├── controller/
│   └── PetControllerTest.java          # Tests del controlador REST
├── service/
│   └── PetServiceTest.java             # Tests del servicio de negocio
├── repository/
│   └── PetRepositoryTest.java          # Tests de integración con BD (H2)
├── security/
│   └── JwtAuthenticationFilterTest.java # Tests del filtro JWT
└── exception/
    └── GlobalExceptionHandlerTest.java  # Tests del manejador global de excepciones
```

## Tipos de Tests

### 1. **GlobalExceptionHandlerTest.java**
Tests unitarios para los 3 manejadores de excepciones:

- **RuntimeException (3 tests)**
  - `handleRuntimeException_withMessage_returnsErrorResponse()` - Valida que se capture y formatee correctamente
  - `handleRuntimeException_withMessageAndCause_returnsErrorWithCause()` - Valida que incluya la causa raíz
  - `handleRuntimeException_nullMessage_returnsNull()` - Valida manejo de excepciones sin mensaje

- **DataIntegrityViolationException (2 tests)**
  - `handleDataIntegrityViolation_withCause_returnsErrorResponse()` - Valida formato de error
  - `handleDataIntegrityViolation_uniqueConstraint_returnsErrorResponse()` - Simula violación de constrains

- **MethodArgumentNotValidException (3 tests)**
  - `handleValidationExceptions_singleFieldError_returnsErrorMap()` - Un error de validación
  - `handleValidationExceptions_multipleFieldErrors_returnsAllErrors()` - Múltiples errores
  - `handleValidationExceptions_noFieldErrors_returnsEmptyMap()` - Sin errores

### 2. **JwtAuthenticationFilterTest.java**
Tests del filtro JWT con los siguientes escenarios:

- **Token Válido (2 tests)**
  - `doFilterInternal_validToken_setsAuthenticationInContext()` - Token válido activa autenticación
  - `doFilterInternal_validToken_withDetails_setsDetails()` - Se establece información del request

- **Sin Authorization Header (2 tests)**
  - `doFilterInternal_noAuthorizationHeader_skipAuthentication()` - Sin header, se salta
  - `doFilterInternal_emptyAuthorizationHeader_skipAuthentication()` - Header vacío, se salta

- **Formato Incorrecto (2 tests)**
  - `doFilterInternal_bearerPrefixMissing_skipAuthentication()` - Token sin "Bearer" prefix
  - `doFilterInternal_basicAuthFormat_skipAuthentication()` - Usa Basic Auth en lugar de Bearer

- **Token Expirado (1 test)**
  - `doFilterInternal_expiredToken_skipAuthentication()` - Token con fecha de expiración pasada

- **Token Inválido (3 tests)**
  - `doFilterInternal_malformedToken_skipAuthentication()` - Formato JWT inválido
  - `doFilterInternal_signedWithWrongKey_skipAuthentication()` - Firmado con clave diferente
  - `doFilterInternal_emptyToken_skipAuthentication()` - Token vacío después de "Bearer"

### 3. **PetRepositoryTest.java**
Tests de integración con H2 para los 3 métodos del repositorio:

- **findByOwnerId() - 4 tests**
  - `findByOwnerId_withMultiplePets_returnsAllPetsForOwner()` - Busca múltiples mascotas
  - `findByOwnerId_withSinglePet_returnsOnePet()` - Busca una sola mascota
  - `findByOwnerId_noOwnerWithId_returnsEmptyList()` - Owner que no existe
  - `findByOwnerId_differentOwners_returnsSeparateLists()` - Múltiples owners retornan listas diferentes

- **findByIdAndOwnerId() - 5 tests**
  - `findByIdAndOwnerId_correctIds_returnsPet()` - ID y Owner ID correctos
  - `findByIdAndOwnerId_correctIdWrongOwner_returnsEmpty()` - ID correcto, owner incorrecto
  - `findByIdAndOwnerId_wrongIdCorrectOwner_returnsEmpty()` - ID incorrecto, owner correcto
  - `findByIdAndOwnerId_bothWrong_returnsEmpty()` - Ambos incorrectos
  - `findByIdAndOwnerId_multipleCallsForDifferentPets_returnsCorrectPets()` - Múltiples consultas

- **findByLost() - 6 tests**
  - `findByLost_true_returnsAllLostPets()` - Busca mascotas perdidas
  - `findByLost_false_returnsAllFoundPets()` - Busca mascotas encontradas
  - `findByLost_true_multipleCallsReturnsConsistentResults()` - Consistencia en múltiples llamadas
  - `findByLost_afterAddingNewLostPet_returnsUpdatedList()` - Refleja nuevos registros
  - `findByLost_mixedOwners_ignoresOwnershipBoundary()` - Ignora límites de propiedad

## Ejecución de Tests

### Ejecutar todos los tests
```bash
mvn test
```

### Ejecutar tests de una clase específica
```bash
# GlobalExceptionHandlerTest
mvn test -Dtest=GlobalExceptionHandlerTest

# JwtAuthenticationFilterTest
mvn test -Dtest=JwtAuthenticationFilterTest

# PetRepositoryTest
mvn test -Dtest=PetRepositoryTest

# PetControllerTest
mvn test -Dtest=PetControllerTest

# PetServiceTest
mvn test -Dtest=PetServiceTest
```

### Ejecutar un método específico de test
```bash
mvn test -Dtest=GlobalExceptionHandlerTest#handleRuntimeException_withMessage_returnsErrorResponse

mvn test -Dtest=JwtAuthenticationFilterTest#doFilterInternal_validToken_setsAuthenticationInContext

mvn test -Dtest=PetRepositoryTest#findByOwnerId_withMultiplePets_returnsAllPetsForOwner
```

### Ejecutar tests que coincidan con un patrón
```bash
# Todos los tests que contengan "RuntimeException"
mvn test -Dtest=GlobalExceptionHandlerTest -Dgroups=RuntimeException

# Todos los tests del filtro JWT
mvn test -Dtest=JwtAuthenticationFilterTest
```

## Cobertura de Tests (Coverage)

### Generar reporte de cobertura con JaCoCo
1. **Configurar el plugin en `pom.xml`** (si no está configurado):
```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.10</version>
    <executions>
        <execution>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

2. **Ejecutar tests con cobertura**:
```bash
mvn clean test jacoco:report
```

3. **Ver el reporte**:
- Abre `target/site/jacoco/index.html` en el navegador
- Contiene cobertura de líneas, branches y métodos

### Filtrar cobertura por módulo
```bash
# Ver cobertura específica de exception handlers
mvn clean test jacoco:report && grep -A 5 "GlobalExceptionHandler" target/site/jacoco/com.petservice.exception/index.html

# Ver cobertura de security
mvn clean test jacoco:report && grep -A 5 "JwtAuthenticationFilter" target/site/jacoco/com.petservice.security/index.html
```

## Configuración de Tests

### Base de Datos de Tests (H2)
Los tests de repositorio usan **H2 en memoria** (configurado automáticamente en Spring Boot Test):
- No requiere base de datos externa
- Se ejecutan rápidamente
- Se limpian después de cada test

Ubicación de configuración: `src/test/resources/application-test.properties` (si existe)

### Mocks y Fixtures
- **GlobalExceptionHandlerTest**: Usa `@ExtendWith(MockitoExtension.class)` para mocks
- **JwtAuthenticationFilterTest**: Crea tokens JWT válidos/expirados para pruebas
- **PetRepositoryTest**: Usa `@DataJpaTest` y `TestEntityManager` para tests de BD

## Troubleshooting

### "Token verification failed"
El test de JWT expirado es intencional. Si aparece durante tests, significa que el test está funcionando correctamente.

### "Data integrity violation"
Verificar que los tests de exception handler capturan correctamente las violaciones de constrains.

### Tests lentos
- `PetRepositoryTest` es más lento porque usa BD real (H2)
- Los tests de JWT y excepciones son rápidos (mocks)
- Para optimizar: ejecutar por categoría según necesidad

### Fallos en findByLost
Asegurarse de que `TestEntityManager.clear()` se ejecuta entre tests para evitar caché.

## Mejores Prácticas

1. ✅ **Ejecutar antes de commit**: `mvn clean test`
2. ✅ **Mantener tests pequeños**: Un comportamiento por test
3. ✅ **Usar AssertJ**: Para assertions legibles (`assertThat().contains()`)
4. ✅ **Mockear dependencias externas**: JWT, BD, HTTP clients
5. ✅ **Limpiar estado**: Use `@BeforeEach` y `SecurityContextHolder.clearContext()`
6. ✅ **Revisar cobertura**: Apuntar a mínimo 80% de cobertura
7. ✅ **Nombres descriptivos**: Los nombres de métodos documentan qué se prueba

## Integración Continua

Para CI/CD (GitHub Actions, Jenkins, etc.):
```bash
mvn clean verify -DskipTests=false
```

Esto ejecuta tests y genera reportes automáticamente.
