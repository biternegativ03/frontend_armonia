# Integración Backend REST con Retrofit

## Configuración completada

### 1. Dependencias agregadas
- `build.gradle.kts`: Retrofit 2.9.0, Moshi, OkHttp 4.12.0 con logging interceptor

### 2. Archivos creados
- `data/remote/dto/CycleDtos.kt`: DTOs matching backend responses
- `data/remote/CycleApi.kt`: Interface Retrofit con endpoints anotados
- `data/remote/RetrofitClient.kt`: Cliente Retrofit singleton con Moshi
- `data/remote/RemoteCycleRepository.kt`: Repositorio que abstrae llamadas API
- `di/AppContainer.kt`: Actualizado con `provideRemoteCycleRepository()`

### 3. Permisos
- `AndroidManifest.xml`: Agregados `INTERNET` y `ACCESS_NETWORK_STATE`

## Uso en ViewModels

```kotlin
// Ejemplo en tu ViewModel
class CycleViewModel(
    private val remoteRepo: RemoteCycleRepository = AppContainer.provideRemoteCycleRepository()
) : ViewModel() {

    private val _nextPeriod = MutableStateFlow<LocalDate?>(null)
    val nextPeriod: StateFlow<LocalDate?> = _nextPeriod.asStateFlow()

    fun loadNextPeriod() {
        viewModelScope.launch {
            try {
                _nextPeriod.value = remoteRepo.getNextPeriod()
            } catch (e: Exception) {
                Log.e("CycleViewModel", "Error loading next period", e)
            }
        }
    }

    fun registerPeriod(date: LocalDate) {
        viewModelScope.launch {
            try {
                remoteRepo.insertCycleStart(date)
                loadNextPeriod() // Recargar predicción
            } catch (e: Exception) {
                Log.e("CycleViewModel", "Error registering period", e)
            }
        }
    }
}
```

## Configuración IP Backend

### Emulador Android (AVD)
Base URL ya configurada: `http://10.0.2.2:8080/api/`

### Dispositivo físico
Editar `RetrofitClient.kt` línea BASE_URL con IP local de tu PC:
```kotlin
private const val BASE_URL = "http://192.168.1.100:8080/api/"
```

Obtener IP local (PowerShell):
```powershell
ipconfig | Select-String "IPv4"
```

## Pruebas manuales

### 1. Levantar backend
```powershell
cd C:\workspace\armonia_backend
docker compose up -d
./gradlew.bat bootRun
```

### 2. Probar endpoint con curl
```powershell
# Registrar nuevo periodo
curl -X POST http://localhost:8080/api/cycles `
  -H "Content-Type: application/json" `
  -d '{"date":"2025-11-01"}'

# Obtener predicción próximo periodo
curl http://localhost:8080/api/cycles/next-period

# Listar todos los ciclos
curl http://localhost:8080/api/cycles
```

### 3. Ejecutar app Android
- Sync Gradle
- Run app en emulador/dispositivo
- Verificar logs OkHttp en Logcat (tag: `OkHttp`)

## Troubleshooting

### Error "Unable to resolve host"
- Verificar que backend esté corriendo (`curl http://localhost:8080/api/cycles`)
- Si usas dispositivo físico, verificar misma red WiFi
- Verificar firewall Windows permite puerto 8080

### Error 204 No Content
- Normal cuando no hay datos aún
- Registrar primer periodo desde la app

### JSON parsing errors
- Verificar DTOs coincidan con backend
- Ver logs OkHttp en Logcat para ver respuesta raw

## Próximos pasos opcionales
1. Manejo de errores con `sealed class Result<T>`
2. Caché local híbrido (Room + Remote)
3. Sincronización offline/online
4. Loading states y retry logic
5. OpenAPI spec generation para validar contratos
