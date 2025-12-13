# Network Assistant Design Document

## Overview

The Network Assistant is a Kotlin Multiplatform (KMP) application that provides network testing and debugging tools for UDP and TCP protocols. The application uses Compose Multiplatform for the UI layer and platform-specific socket implementations for network operations. The architecture follows MVVM pattern with clear separation between UI, business logic, and platform-specific networking code.

## Architecture

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    Compose UI Layer                      │
│  (NetworkAssistantScreen, Protocol Panels, Log View)    │
└────────────────┬────────────────────────────────────────┘
                 │
┌────────────────▼────────────────────────────────────────┐
│                  ViewModel Layer                         │
│         (NetworkAssistantViewModel)                      │
└────────────────┬────────────────────────────────────────┘
                 │
┌────────────────▼────────────────────────────────────────┐
│              Network Service Layer                       │
│  (UdpService, TcpServerService, TcpClientService)       │
└────────────────┬────────────────────────────────────────┘
                 │
┌────────────────▼────────────────────────────────────────┐
│          Platform-Specific Socket Layer                  │
│    (expect/actual for Android, iOS, JVM)                │
└─────────────────────────────────────────────────────────┘
```

### Module Structure

- **composeApp**: Contains UI components and ViewModels
- **shared**: Contains common business logic and expect/actual declarations for platform-specific networking

### Key Design Patterns

1. **MVVM (Model-View-ViewModel)**: Separates UI from business logic
2. **Repository Pattern**: Abstracts network operations behind service interfaces
3. **State Management**: Uses Compose State and StateFlow for reactive UI updates
4. **Expect/Actual**: Provides platform-specific socket implementations

## Components and Interfaces

### 1. UI Components

#### NetworkAssistantScreen
Main composable that orchestrates the entire UI.

```kotlin
@Composable
fun NetworkAssistantScreen(
    viewModel: NetworkAssistantViewModel
)
```

#### ProtocolConfigPanel
Displays configuration options based on selected protocol.

```kotlin
@Composable
fun ProtocolConfigPanel(
    protocolType: ProtocolType,
    config: NetworkConfig,
    onConfigChange: (NetworkConfig) -> Unit,
    onStartStop: () -> Unit,
    isConnected: Boolean
)
```

#### DataLogView
Displays timestamped network events.

```kotlin
@Composable
fun DataLogView(
    logEntries: List<LogEntry>,
    modifier: Modifier = Modifier
)
```

#### SendPanel
Handles data input and transmission.

```kotlin
@Composable
fun SendPanel(
    sendText: String,
    onSendTextChange: (String) -> Unit,
    onSend: () -> Unit,
    sendMode: DataMode,
    onSendModeChange: (DataMode) -> Unit,
    isConnected: Boolean
)
```

### 2. ViewModel

#### NetworkAssistantViewModel
Manages UI state and coordinates network operations.

```kotlin
class NetworkAssistantViewModel : ViewModel() {
    val uiState: StateFlow<NetworkAssistantUiState>
    
    fun selectProtocol(protocol: ProtocolType)
    fun updateConfig(config: NetworkConfig)
    fun startConnection()
    fun stopConnection()
    fun sendData(data: String)
    fun clearLog()
    fun resetStatistics()
}
```

### 3. Network Services

#### NetworkService Interface
Common interface for all network services.

```kotlin
interface NetworkService {
    suspend fun start(config: NetworkConfig)
    suspend fun stop()
    suspend fun send(data: ByteArray)
    val receivedData: Flow<ReceivedData>
    val connectionState: Flow<ConnectionState>
}
```

#### UdpService
Handles UDP socket operations.

```kotlin
class UdpService(
    private val socket: UdpSocket
) : NetworkService {
    override suspend fun start(config: NetworkConfig)
    override suspend fun stop()
    override suspend fun send(data: ByteArray)
}
```

#### TcpServerService
Handles TCP server socket operations.

```kotlin
class TcpServerService(
    private val serverSocket: TcpServerSocket
) : NetworkService {
    override suspend fun start(config: NetworkConfig)
    override suspend fun stop()
    override suspend fun send(data: ByteArray)
    fun acceptConnections(): Flow<TcpClientConnection>
}
```

#### TcpClientService
Handles TCP client socket operations.

```kotlin
class TcpClientService(
    private val socket: TcpClientSocket
) : NetworkService {
    override suspend fun start(config: NetworkConfig)
    override suspend fun stop()
    override suspend fun send(data: ByteArray)
}
```

### 4. Platform-Specific Socket Layer

#### UdpSocket (expect/actual)
```kotlin
expect class UdpSocket() {
    fun bind(address: String, port: Int)
    fun send(data: ByteArray, address: String, port: Int)
    fun receive(): Flow<Pair<ByteArray, SocketAddress>>
    fun close()
}
```

#### TcpServerSocket (expect/actual)
```kotlin
expect class TcpServerSocket() {
    fun bind(address: String, port: Int)
    suspend fun accept(): TcpClientSocket
    fun close()
}
```

#### TcpClientSocket (expect/actual)
```kotlin
expect class TcpClientSocket() {
    suspend fun connect(address: String, port: Int)
    suspend fun send(data: ByteArray)
    fun receive(): Flow<ByteArray>
    fun close()
}
```

## Data Models

### ProtocolType
```kotlin
enum class ProtocolType {
    UDP,
    TCP_SERVER,
    TCP_CLIENT
}
```

### NetworkConfig
```kotlin
data class NetworkConfig(
    val protocolType: ProtocolType,
    val localAddress: String = "0.0.0.0",
    val localPort: Int = 8080,
    val remoteAddress: String = "",
    val remotePort: Int = 8080
)
```

### DataMode
```kotlin
enum class DataMode {
    ASCII,
    HEX
}
```

### LogEntry
```kotlin
data class LogEntry(
    val timestamp: Instant,
    val direction: Direction,
    val data: String,
    val address: String? = null
)

enum class Direction {
    SEND,
    RECEIVE,
    SYSTEM
}
```

### ReceivedData
```kotlin
data class ReceivedData(
    val data: ByteArray,
    val sourceAddress: String,
    val sourcePort: Int
)
```

### ConnectionState
```kotlin
sealed class ConnectionState {
    object Disconnected : ConnectionState()
    object Connecting : ConnectionState()
    object Connected : ConnectionState()
    data class Listening(val port: Int) : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}
```

### NetworkStatistics
```kotlin
data class NetworkStatistics(
    val rxBytes: Long = 0,
    val txBytes: Long = 0
)
```

### NetworkAssistantUiState
```kotlin
data class NetworkAssistantUiState(
    val protocolType: ProtocolType = ProtocolType.UDP,
    val config: NetworkConfig = NetworkConfig(ProtocolType.UDP),
    val connectionState: ConnectionState = ConnectionState.Disconnected,
    val logEntries: List<LogEntry> = emptyList(),
    val sendText: String = "",
    val sendMode: DataMode = DataMode.ASCII,
    val receiveMode: DataMode = DataMode.ASCII,
    val statistics: NetworkStatistics = NetworkStatistics(),
    val receiveSettings: ReceiveSettings = ReceiveSettings(),
    val sendSettings: SendSettings = SendSettings()
)
```

### ReceiveSettings
```kotlin
data class ReceiveSettings(
    val showLogInModeFormat: Boolean = true,
    val autoLineBreak: Boolean = true,
    val saveToFile: Boolean = false,
    val filePath: String = ""
)
```

### SendSettings
```kotlin
data class SendSettings(
    val autoParseFile: Boolean = false,
    val atCommandAutoReturn: Boolean = false,
    val autoSendCheckPosition: Boolean = false,
    val cyclicSendEnabled: Boolean = false,
    val cyclicSendInterval: Int = 1000
)
```

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*


### Property Reflection

After analyzing all acceptance criteria, several redundancies were identified:
- Requirements 2.3-2.6 duplicate IP and port validation from 2.1-2.2
- Requirements 7.1 and 8.1-8.2 duplicate encoding/decoding from 4.4-4.5 and 5.4-5.5
- Log formatting properties (6.2, 6.3) can be combined with logging properties (4.3, 5.1-5.3)

These redundancies will be eliminated in the property definitions below.

### Properties

Property 1: Protocol selection updates configuration panel
*For any* protocol type selection, the configuration panel should display the appropriate fields for that protocol type
**Validates: Requirements 1.2**

Property 2: Valid IP addresses are accepted
*For any* valid IP address string (IPv4 format), the configuration fields should accept the address without error
**Validates: Requirements 2.1, 2.3, 2.5**

Property 3: Valid port numbers are accepted
*For any* port number in the range 1-65535, the configuration fields should accept the port without error
**Validates: Requirements 2.2, 2.4, 2.6**

Property 4: UDP binding succeeds with valid configuration
*For any* valid UDP configuration (valid IP and port), starting the connection should successfully bind to the specified address and port
**Validates: Requirements 3.1**

Property 5: TCP Server listening succeeds with valid configuration
*For any* valid TCP Server configuration (valid IP and port), starting the connection should successfully listen on the specified address and port
**Validates: Requirements 3.2**

Property 6: TCP Client connection succeeds with reachable server
*For any* valid TCP Client configuration pointing to a reachable server, starting the connection should successfully connect
**Validates: Requirements 3.3**

Property 7: Stop releases network resources
*For any* active connection, stopping the connection should close the socket and release all network resources
**Validates: Requirements 3.4**

Property 8: Connection failures are logged
*For any* connection attempt that fails, an error message should appear in the data log
**Validates: Requirements 3.5**

Property 9: Send button enabled with active connection and data
*For any* active connection state and non-empty send field, the send button should be enabled
**Validates: Requirements 4.1**

Property 10: Data transmission occurs on send
*For any* data in the send field when send button is clicked, the data should be transmitted over the active connection
**Validates: Requirements 4.2**

Property 11: Sent data is logged with timestamp
*For any* successfully sent data, a log entry should be created with a timestamp and SEND indicator
**Validates: Requirements 4.3, 6.2**

Property 12: ASCII encoding round trip
*For any* ASCII text string, encoding it for transmission and then decoding it on receipt should produce the original string
**Validates: Requirements 4.4, 5.4, 7.1, 8.1**

Property 13: HEX encoding round trip
*For any* valid hexadecimal string, encoding it to bytes for transmission and then decoding the bytes to hex on receipt should produce an equivalent representation
**Validates: Requirements 4.5, 5.5, 7.2, 8.2**

Property 14: Received UDP data is logged with timestamp
*For any* data received on a UDP connection, a log entry should be created with a timestamp and RECV indicator
**Validates: Requirements 5.1, 6.3**

Property 15: Received TCP Server data is logged with client address
*For any* data received on a TCP Server connection, a log entry should be created with timestamp, RECV indicator, and client address
**Validates: Requirements 5.2, 6.3**

Property 16: Received TCP Client data is logged with timestamp
*For any* data received on a TCP Client connection, a log entry should be created with a timestamp and RECV indicator
**Validates: Requirements 5.3, 6.3**

Property 17: Timestamp format is consistent
*For any* log entry, the timestamp should match the format [YYYY-MM-DD HH:MM:SS.mmm]
**Validates: Requirements 6.1**

Property 18: Connection state changes are logged
*For any* connection state transition, a log entry should be created with the new state
**Validates: Requirements 6.4**

Property 19: Log size is bounded
*For any* sequence of log entries, when the count exceeds 10000, the oldest entries should be removed to maintain the limit
**Validates: Requirements 6.5**

Property 20: HEX display uses space-separated format
*For any* received data in HEX mode, the display should show bytes as space-separated hexadecimal values
**Validates: Requirements 7.2**

Property 21: Log mode prefix is added when enabled
*For any* log entry when "show log in mode format" is enabled, the entry should include a mode indicator prefix
**Validates: Requirements 7.3**

Property 22: Auto line break adds newlines
*For any* received message when "auto line break on receive" is enabled, a newline should be appended to the message
**Validates: Requirements 7.4**

Property 23: Received data is written to file when enabled
*For any* received data when "save received to file" is enabled, the data should be appended to the specified file
**Validates: Requirements 7.5**

Property 24: File contents are transmitted when auto parse enabled
*For any* valid file path in the send field when "auto parse transfer file" is enabled, the file contents should be transmitted instead of the path string
**Validates: Requirements 8.3**

Property 25: CR+LF is appended when AT command mode enabled
*For any* sent message when "AT command auto return" is enabled, the message should have carriage return and line feed appended
**Validates: Requirements 8.4**

Property 26: RX counter increments by received bytes
*For any* received data, the RX counter should increase by exactly the number of bytes received
**Validates: Requirements 9.1**

Property 27: TX counter increments by sent bytes
*For any* sent data, the TX counter should increase by exactly the number of bytes sent
**Validates: Requirements 9.2**

Property 28: Statistics reset zeros counters
*For any* RX and TX counter values, clicking reset statistics should set both counters to zero
**Validates: Requirements 9.3**

Property 29: Statistics are displayed in status bar
*For any* active connection, the current RX and TX byte counts should be visible in the status bar
**Validates: Requirements 9.4**

Property 30: Core features work on all platforms
*For any* platform (Android, iOS, JVM), all core networking features (UDP, TCP Server, TCP Client, send, receive) should function correctly
**Validates: Requirements 10.1, 10.2, 10.3**

## Error Handling

### Network Errors

1. **Bind/Listen Failures**: When a socket cannot bind to the specified address/port (e.g., port already in use), the application should:
   - Transition to Error state with descriptive message
   - Log the error to the data log
   - Keep the UI in a state where the user can modify configuration and retry

2. **Connection Failures**: When a TCP client cannot connect to the remote server, the application should:
   - Transition to Error state with descriptive message
   - Log the error with details (timeout, refused, unreachable)
   - Allow the user to retry or modify configuration

3. **Send Failures**: When data cannot be sent (e.g., connection closed), the application should:
   - Log the error to the data log
   - Transition to Disconnected state
   - Notify the user through the UI

4. **Receive Errors**: When receiving data fails (e.g., connection reset), the application should:
   - Log the error to the data log
   - Attempt to maintain the connection if possible
   - Transition to Disconnected state if connection is lost

### Input Validation Errors

1. **Invalid IP Address**: When the user enters an invalid IP address format, the application should:
   - Display inline validation error
   - Disable the start button
   - Provide guidance on correct format

2. **Invalid Port Number**: When the user enters an invalid port (< 1 or > 65535), the application should:
   - Display inline validation error
   - Disable the start button
   - Provide guidance on valid range

3. **Invalid HEX Data**: When the user enters invalid hexadecimal data in HEX send mode, the application should:
   - Display validation error
   - Disable the send button
   - Highlight the invalid characters

### File Operation Errors

1. **File Not Found**: When auto parse file is enabled and the file doesn't exist, the application should:
   - Log an error message
   - Not attempt to send data
   - Notify the user

2. **File Write Errors**: When save to file is enabled and writing fails, the application should:
   - Log the error
   - Continue receiving data (don't block on file I/O)
   - Notify the user of the write failure

## Testing Strategy

### Unit Testing

The application will use Kotlin's built-in testing framework for unit tests. Unit tests will focus on:

1. **Data Model Tests**:
   - NetworkConfig validation
   - LogEntry creation and formatting
   - DataMode encoding/decoding logic
   - Statistics calculations

2. **ViewModel Tests**:
   - State transitions
   - Configuration updates
   - Log entry management
   - Statistics tracking

3. **Utility Function Tests**:
   - IP address validation
   - Port number validation
   - Timestamp formatting
   - HEX string parsing

### Property-Based Testing

The application will use **Kotest Property Testing** library for property-based tests. Each property-based test will:
- Run a minimum of 100 iterations
- Use random input generation appropriate to the property
- Be tagged with a comment referencing the design document property

Property-based tests will cover:

1. **Encoding/Decoding Properties**:
   - ASCII round trip (Property 12)
   - HEX round trip (Property 13)

2. **Validation Properties**:
   - IP address acceptance (Property 2)
   - Port number acceptance (Property 3)

3. **Counter Properties**:
   - RX counter increments (Property 26)
   - TX counter increments (Property 27)

4. **Log Management Properties**:
   - Log size bounding (Property 19)
   - Timestamp format consistency (Property 17)

5. **Network Operation Properties**:
   - Connection establishment (Properties 4, 5, 6)
   - Data transmission (Property 10)
   - Resource cleanup (Property 7)

### Integration Testing

Integration tests will verify:
- End-to-end UDP communication (send and receive)
- End-to-end TCP Server communication (accept, send, receive)
- End-to-end TCP Client communication (connect, send, receive)
- UI state updates in response to network events
- File I/O operations with network data

### Platform-Specific Testing

Each platform (Android, iOS, JVM) will have:
- Platform-specific socket implementation tests
- UI rendering tests
- Performance tests for large data volumes

## Implementation Notes

### Dependencies

The following dependencies will be added to the project:

```kotlin
// In shared/build.gradle.kts
commonMain.dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.5.0")
}

commonTest.dependencies {
    implementation("io.kotest:kotest-property:5.8.0")
    implementation("io.kotest:kotest-framework-engine:5.8.0")
}

androidMain.dependencies {
    // Android-specific networking if needed
}

iosMain.dependencies {
    // iOS-specific networking if needed
}

jvmMain.dependencies {
    // JVM-specific networking if needed
}
```

### Platform-Specific Socket Implementations

#### Android
- Use `java.net.DatagramSocket` for UDP
- Use `java.net.ServerSocket` and `java.net.Socket` for TCP
- Handle network operations on background threads

#### iOS
- Use `NSStream` or `CFSocket` APIs through Kotlin/Native interop
- Handle network operations on background dispatch queues

#### JVM
- Use `java.net.DatagramSocket` for UDP
- Use `java.net.ServerSocket` and `java.net.Socket` for TCP
- Use coroutines for async operations

### Concurrency Model

- All network I/O operations will use Kotlin coroutines
- UI updates will be dispatched to the main thread
- Background operations will use `Dispatchers.IO`
- Flow will be used for streaming data (received data, connection state)

### Performance Considerations

1. **Log Management**: Implement circular buffer for log entries to prevent memory growth
2. **Large Data**: Stream large data transfers rather than buffering entirely in memory
3. **UI Updates**: Batch log updates to avoid excessive recomposition
4. **File I/O**: Use buffered I/O for file operations

## Future Enhancements

Potential future features not included in this initial design:
- WebSocket support
- SSL/TLS encryption
- Multiple simultaneous connections
- Packet capture and analysis
- Custom protocol definitions
- Scripting support for automated testing
