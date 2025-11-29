# Guía de Prueba Rápida - Backend + App Android

## Setup Backend

### Opción 1: MongoDB con Docker (recomendado)
Si tienes Docker instalado:
```powershell
cd C:\workspace\armonia_backend
docker compose up -d
```

### Opción 2: MongoDB Atlas (Cloud - GRATIS)
1. Crear cuenta en https://www.mongodb.com/cloud/atlas/register
2. Crear cluster gratuito (M0)
3. Crear usuario de base de datos
4. Obtener connection string (ej: `mongodb+srv://user:pass@cluster.mongodb.net/armonia`)
5. Configurar variable de entorno:
```powershell
$env:MONGODB_URI = "mongodb+srv://user:pass@cluster.mongodb.net/armonia"
```

### Opción 3: MongoDB local (instalación manual)
Descargar e instalar: https://www.mongodb.com/try/download/community
```powershell
# Después de instalar, arrancar servicio
net start MongoDB
```

## Arrancar Backend

```powershell
cd C:\workspace\armonia_backend
.\gradlew.bat bootRun
```

Backend estará disponible en: `http://localhost:8080`

## Probar Backend (sin app Android)

### Test 1: Health check
```powershell
curl http://localhost:8080/actuator/health
```
Esperado: `{"status":"UP"}`

### Test 2: Registrar primer periodo
```powershell
$body = @{date="2025-11-01"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/cycles" -Method POST -Body $body -ContentType "application/json"
```

### Test 3: Obtener predicción
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/cycles/next-period"
```
Esperado: `{"date":"2025-11-29"}`

### Test 4: Listar ciclos
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/cycles"
```

## Configurar App Android

### 1. Sync Gradle
En Android Studio: File > Sync Project with Gradle Files

### 2. Configurar IP (solo dispositivo físico)
Si usas dispositivo físico (NO emulador):

Obtener tu IP local:
```powershell
ipconfig | Select-String "IPv4"
```

Editar `app/src/main/java/com/armoniaciclica/app/data/remote/RetrofitClient.kt`:
```kotlin
// Cambiar de:
private const val BASE_URL = "http://10.0.2.2:8080/api/"
// A (ejemplo con tu IP):
private const val BASE_URL = "http://192.168.1.100:8080/api/"
```

### 3. Ejecutar app
- Run app en emulador o dispositivo
- Verificar logs en Logcat filtrando por "OkHttp" para ver requests/responses

## Verificar Conectividad App ↔ Backend

### En la app (código ejemplo para ViewModel):
```kotlin
viewModelScope.launch {
    try {
        val repo = AppContainer.provideRemoteCycleRepository()
        val cycles = repo.getAllCycleStarts()
        Log.d("TEST", "Ciclos obtenidos: ${cycles.size}")
    } catch (e: Exception) {
        Log.e("TEST", "Error conectando a backend", e)
    }
}
```

### Troubleshooting común

**Error: "Unable to resolve host 10.0.2.2"**
- Verificar que backend esté corriendo
- Probar desde PC: `curl http://localhost:8080/actuator/health`

**Error: "Failed to connect to /10.0.2.2:8080"**
- Backend no está corriendo o puerto incorrecto
- Verificar firewall Windows permite puerto 8080

**Error: "JsonDataException" o parsing errors**
- Ver logs OkHttp para respuesta raw
- Verificar DTOs coinciden con backend

**404 Not Found**
- Verificar URL base termina en `/api/`
- Ver logs backend para verificar ruta esperada

## Próximos pasos

Una vez verificada la conectividad:
1. Implementar pantallas de UI que usen `RemoteCycleRepository`
2. Agregar loading states y error handling
3. Considerar caché híbrido (Room local + sincronización remota)
4. Agregar autenticación (JWT) si la app es multi-usuario

## Ejemplo completo en ViewModel

```kotlin
class CycleViewModel : ViewModel() {
    private val remoteRepo = AppContainer.provideRemoteCycleRepository()
    
    private val _uiState = MutableStateFlow<CycleUiState>(CycleUiState.Loading)
    val uiState: StateFlow<CycleUiState> = _uiState.asStateFlow()
    
    init {
        loadData()
    }
    
    private fun loadData() {
        viewModelScope.launch {
            _uiState.value = CycleUiState.Loading
            try {
                val cycles = remoteRepo.getAllCycleStarts()
                val nextPeriod = remoteRepo.getNextPeriod()
                _uiState.value = CycleUiState.Success(cycles, nextPeriod)
            } catch (e: Exception) {
                _uiState.value = CycleUiState.Error(e.message ?: "Error desconocido")
            }
        }
    }
    
    fun registerPeriod(date: LocalDate) {
        viewModelScope.launch {
            try {
                remoteRepo.insertCycleStart(date)
                loadData() // Recargar
            } catch (e: Exception) {
                Log.e("CycleViewModel", "Error registering period", e)
            }
        }
    }
}

sealed class CycleUiState {
    object Loading : CycleUiState()
    data class Success(val cycles: List<LocalDate>, val nextPeriod: LocalDate?) : CycleUiState()
    data class Error(val message: String) : CycleUiState()
}
```
