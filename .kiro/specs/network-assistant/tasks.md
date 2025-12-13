# Implementation Plan

- [x] 1. Set up project dependencies and core data models
  - Add kotlinx-coroutines-core and kotlinx-datetime dependencies to shared module
  - Create ProtocolType, DataMode, Direction enums
  - Create NetworkConfig, LogEntry, ReceivedData, ConnectionState, NetworkStatistics data classes
  - Create ReceiveSettings and SendSettings data classes
  - Create NetworkAssistantUiState data class
  - _Requirements: 1.1, 2.1, 2.2, 6.1, 9.1, 9.2_

- [x] 1.1 Write unit tests for data models
  - Test NetworkConfig creation and validation
  - Test LogEntry timestamp formatting
  - Test NetworkStatistics calculations
  - _Requirements: 1.1, 2.1, 2.2, 6.1, 9.1, 9.2_

- [x] 1.2 Commit changes to Git
  - Run `git add .`
  - Run `git commit -m "feat: add core data models and enums"`

- [x] 2. Implement input validation utilities
  - [x] 2.1 Create IP address validation function
    - Implement IPv4 format validation
    - Handle edge cases (0.0.0.0, 255.255.255.255, localhost)
    - _Requirements: 2.1, 2.3, 2.5_

  - [x] 2.2 Write property test for IP validation
    - **Property 2: Valid IP addresses are accepted**
    - **Validates: Requirements 2.1, 2.3, 2.5**

  - [x] 2.3 Create port number validation function
    - Implement range validation (1-65535)
    - Handle edge cases (boundary values)
    - _Requirements: 2.2, 2.4, 2.6_

  - [x] 2.4 Write property test for port validation
    - **Property 3: Valid port numbers are accepted**
    - **Validates: Requirements 2.2, 2.4, 2.6**

  - [x] 2.5 Commit changes to Git
    - Run `git add .`
    - Run `git commit -m "feat: add input validation utilities with property tests"`

- [x] 3. Implement data encoding and decoding utilities
  - [x] 3.1 Create ASCII encoder/decoder
    - Implement string to ByteArray conversion
    - Implement ByteArray to string conversion
    - _Requirements: 4.4, 5.4, 7.1, 8.1_

  - [x] 3.2 Create HEX encoder/decoder
    - Implement hex string parsing to ByteArray
    - Implement ByteArray to space-separated hex string
    - _Requirements: 4.5, 5.5, 7.2, 8.2_

  - [x] 3.3 Write property test for ASCII round trip
    - **Property 12: ASCII encoding round trip**
    - **Validates: Requirements 4.4, 5.4, 7.1, 8.1**

  - [x] 3.4 Write property test for HEX round trip
    - **Property 13: HEX encoding round trip**
    - **Validates: Requirements 4.5, 5.5, 7.2, 8.2**

  - [x] 3.5 Commit changes to Git
    - Run `git add .`
    - Run `git commit -m "feat: add ASCII and HEX encoding/decoding with property tests"`

- [x] 4. Create platform-specific socket interfaces (expect/actual)
  - [x] 4.1 Define UdpSocket expect class in commonMain
    - Define bind, send, receive, close functions
    - _Requirements: 3.1_

  - [x] 4.2 Define TcpServerSocket expect class in commonMain
    - Define bind, accept, close functions
    - _Requirements: 3.2_

  - [x] 4.3 Define TcpClientSocket expect class in commonMain
    - Define connect, send, receive, close functions
    - _Requirements: 3.3_

  - [x] 4.4 Implement UdpSocket actual for JVM
    - Use java.net.DatagramSocket
    - Implement coroutine-based receive flow
    - _Requirements: 3.1, 10.3_

  - [x] 4.5 Implement TcpServerSocket actual for JVM
    - Use java.net.ServerSocket
    - Implement coroutine-based accept
    - _Requirements: 3.2, 10.3_

  - [x] 4.6 Implement TcpClientSocket actual for JVM
    - Use java.net.Socket
    - Implement coroutine-based send and receive
    - _Requirements: 3.3, 10.3_

  - [x] 4.7 Implement UdpSocket actual for Android
    - Use java.net.DatagramSocket
    - Handle Android-specific threading
    - _Requirements: 3.1, 10.1_

  - [x] 4.8 Implement TcpServerSocket actual for Android
    - Use java.net.ServerSocket
    - Handle Android-specific threading
    - _Requirements: 3.2, 10.1_

  - [x] 4.9 Implement TcpClientSocket actual for Android
    - Use java.net.Socket
    - Handle Android-specific threading
    - _Requirements: 3.3, 10.1_

  - [x] 4.10 Implement UdpSocket actual for iOS
    - Use NSStream or CFSocket APIs
    - Handle iOS-specific threading
    - _Requirements: 3.1, 10.2_

  - [x] 4.11 Implement TcpServerSocket actual for iOS
    - Use NSStream or CFSocket APIs
    - Handle iOS-specific threading
    - _Requirements: 3.2, 10.2_

  - [x] 4.12 Implement TcpClientSocket actual for iOS
    - Use NSStream or CFSocket APIs
    - Handle iOS-specific threading
    - _Requirements: 3.3, 10.2_

  - [x] 4.13 Commit changes to Git
    - Run `git add .`
    - Run `git commit -m "feat: add platform-specific socket implementations (expect/actual)"`

- [x] 5. Implement network service layer
  - [x] 5.1 Create NetworkService interface
    - Define start, stop, send functions
    - Define receivedData and connectionState flows
    - _Requirements: 3.1, 3.2, 3.3, 3.4, 4.2, 5.1, 5.2, 5.3_

  - [x] 5.2 Implement UdpService
    - Implement start with bind operation
    - Implement send operation
    - Implement receive flow
    - Implement stop with resource cleanup
    - Handle errors and state transitions
    - _Requirements: 3.1, 3.4, 3.5, 4.2, 5.1_

  - [x] 5.3 Write property test for UDP binding
    - **Property 4: UDP binding succeeds with valid configuration**
    - **Validates: Requirements 3.1**

  - [x] 5.4 Write property test for resource cleanup
    - **Property 7: Stop releases network resources**
    - **Validates: Requirements 3.4**

  - [x] 5.5 Implement TcpServerService
    - Implement start with listen operation
    - Implement accept connections flow
    - Implement send to connected clients
    - Implement receive from clients
    - Implement stop with resource cleanup
    - Handle errors and state transitions
    - _Requirements: 3.2, 3.4, 3.5, 4.2, 5.2_

  - [x] 5.6 Write property test for TCP Server listening
    - **Property 5: TCP Server listening succeeds with valid configuration**
    - **Validates: Requirements 3.2**

  - [x] 5.7 Implement TcpClientService
    - Implement start with connect operation
    - Implement send operation
    - Implement receive flow
    - Implement stop with resource cleanup
    - Handle errors and state transitions
    - _Requirements: 3.3, 3.4, 3.5, 4.2, 5.3_

  - [x] 5.8 Write property test for TCP Client connection
    - **Property 6: TCP Client connection succeeds with reachable server**
    - **Validates: Requirements 3.3**

  - [x] 5.9 Write property test for connection failure logging
    - **Property 8: Connection failures are logged**
    - **Validates: Requirements 3.5**

  - [x] 5.10 Commit changes to Git
    - Run `git add .`
    - Run `git commit -m "feat: add network service layer with UDP, TCP Server, and TCP Client"`

- [x] 6. Checkpoint - Ensure network services are working
  - Ensure all tests pass, ask the user if questions arise.
  - Run `git add .`
  - Run `git commit -m "checkpoint: network services complete and tested"`

- [x] 7. Implement log management
  - [x] 7.1 Create LogManager class
    - Implement add log entry with timestamp generation
    - Implement log size limiting (max 10000 entries)
    - Implement log formatting with mode indicators
    - Implement clear log function
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 7.3_

  - [x] 7.2 Write property test for timestamp format
    - **Property 17: Timestamp format is consistent**
    - **Validates: Requirements 6.1**

  - [x] 7.3 Write property test for log size bounding
    - **Property 19: Log size is bounded**
    - **Validates: Requirements 6.5**

  - [x] 7.4 Implement file logging functionality
    - Create file writer for received data
    - Handle file I/O errors gracefully
    - _Requirements: 7.5_

  - [x] 7.5 Write property test for file logging
    - **Property 23: Received data is written to file when enabled**
    - **Validates: Requirements 7.5**

  - [x] 7.6 Commit changes to Git
    - Run `git add .`
    - Run `git commit -m "feat: add log management with file logging support"`

- [x] 8. Implement statistics tracking
  - [x] 8.1 Create StatisticsManager class
    - Implement RX counter increment
    - Implement TX counter increment
    - Implement reset function
    - _Requirements: 9.1, 9.2, 9.3_

  - [x] 8.2 Write property test for RX counter
    - **Property 26: RX counter increments by received bytes**
    - **Validates: Requirements 9.1**

  - [x] 8.3 Write property test for TX counter
    - **Property 27: TX counter increments by sent bytes**
    - **Validates: Requirements 9.2**

  - [x] 8.4 Write property test for statistics reset
    - **Property 28: Statistics reset zeros counters**
    - **Validates: Requirements 9.3**

  - [x] 8.5 Commit changes to Git
    - Run `git add .`
    - Run `git commit -m "feat: add statistics tracking with RX/TX counters"`

- [ ] 9. Implement ViewModel
  - [x] 9.1 Create NetworkAssistantViewModel
    - Initialize UI state with default values
    - Implement protocol selection logic
    - Implement configuration update logic
    - Implement start connection logic
    - Implement stop connection logic
    - Implement send data logic
    - Implement clear log logic
    - Implement reset statistics logic
    - Wire up network service callbacks to UI state updates
    - _Requirements: 1.1, 1.2, 2.1-2.6, 3.1-3.5, 4.1-4.5, 5.1-5.5, 6.1-6.5, 9.1-9.5_

  - [ ] 9.2 Write property test for protocol selection
    - **Property 1: Protocol selection updates configuration panel**
    - **Validates: Requirements 1.2**

  - [ ] 9.3 Write property test for send button state
    - **Property 9: Send button enabled with active connection and data**
    - **Validates: Requirements 4.1**

  - [ ] 9.4 Write property test for data transmission
    - **Property 10: Data transmission occurs on send**
    - **Validates: Requirements 4.2**

  - [ ] 9.5 Write property test for sent data logging
    - **Property 11: Sent data is logged with timestamp**
    - **Validates: Requirements 4.3, 6.2**

  - [ ] 9.6 Write property test for received UDP data logging
    - **Property 14: Received UDP data is logged with timestamp**
    - **Validates: Requirements 5.1, 6.3**

  - [ ] 9.7 Write property test for received TCP Server data logging
    - **Property 15: Received TCP Server data is logged with client address**
    - **Validates: Requirements 5.2, 6.3**

  - [ ] 9.8 Write property test for received TCP Client data logging
    - **Property 16: Received TCP Client data is logged with timestamp**
    - **Validates: Requirements 5.3, 6.3**

  - [ ] 9.9 Write property test for connection state logging
    - **Property 18: Connection state changes are logged**
    - **Validates: Requirements 6.4**

  - [x] 9.10 Commit changes to Git
    - Run `git add .`
    - Run `git commit -m "feat: add NetworkAssistantViewModel with complete business logic"`

- [ ] 10. Checkpoint - Ensure ViewModel logic is working
  - Ensure all tests pass, ask the user if questions arise.
  - Run `git add .`
  - Run `git commit -m "checkpoint: ViewModel complete and tested"`

- [x] 11. Implement UI components
  - [x] 11.1 Create ProtocolConfigPanel composable
    - Display protocol type selector dropdown
    - Display local address and port fields for UDP and TCP Server
    - Display remote address and port fields for TCP Client
    - Display start/stop button with connection state
    - Implement input validation with error messages
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 2.1-2.6, 3.1-3.5_

  - [x] 11.2 Create DataLogView composable
    - Display scrollable list of log entries
    - Format timestamps correctly
    - Display direction indicators (SEND/RECV)
    - Display client addresses for TCP Server
    - Implement auto-scroll to bottom
    - _Requirements: 6.1, 6.2, 6.3, 6.4_

  - [x] 11.3 Create SendPanel composable
    - Display send text input field
    - Display ASCII/HEX mode selector
    - Display send button (enabled based on connection state)
    - Display "auto parse transfer file" checkbox
    - Display "AT command auto return" checkbox
    - Display target address selector for UDP
    - _Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 8.1, 8.2, 8.3, 8.4_

  - [x] 11.4 Create StatusBar composable
    - Display connection state indicator
    - Display RX and TX byte counters
    - Display reset statistics button
    - _Requirements: 9.3, 9.4, 9.5_

  - [x] 11.5 Create NetworkAssistantScreen composable
    - Compose all panels into main layout
    - Wire up ViewModel to all components
    - Handle platform-specific layout adjustments
    - _Requirements: All_

  - [x] 11.6 Commit changes to Git
    - Run `git add .`
    - Run `git commit -m "feat: add complete UI components with Compose Multiplatform"`

- [x] 12. Implement send/receive settings features
  - [x] 12.1 Implement auto line break functionality
    - Modify receive handler to append newlines when enabled
    - _Requirements: 7.4_

  - [x] 12.2 Implement log mode prefix functionality
    - Modify log formatter to add mode indicators when enabled
    - _Requirements: 7.3_

  - [x] 12.3 Implement HEX display formatting
    - Ensure HEX values are space-separated
    - _Requirements: 7.2_

  - [x] 12.4 Implement auto parse file functionality
    - Detect file paths in send field
    - Read file contents and send
    - Handle file not found errors
    - _Requirements: 8.3_

  - [x] 12.5 Implement AT command auto return functionality
    - Append CR+LF to sent messages when enabled
    - _Requirements: 8.4_

  - [x] 12.6 Commit changes to Git
    - Run `git add .`
    - Run `git commit -m "feat: add send/receive settings features"`

- [ ] 13. Implement platform-specific UI entry points
  - [x] 13.1 Update Android MainActivity
    - Set up Compose content with NetworkAssistantScreen
    - Initialize ViewModel
    - _Requirements: 10.1_

  - [x] 13.2 Update iOS MainViewController
    - Set up Compose content with NetworkAssistantScreen
    - Initialize ViewModel
    - _Requirements: 10.2_

  - [x] 13.3 Update JVM main function
    - Set up Compose Desktop window with NetworkAssistantScreen
    - Initialize ViewModel
    - _Requirements: 10.3_

  - [x] 13.4 Commit changes to Git
    - Run `git add .`
    - Run `git commit -m "feat: add platform-specific UI entry points for Android, iOS, and JVM"`

- [x] 14. Write cross-platform integration tests
  - [x] 14.1 Write integration test for UDP end-to-end communication
    - Start UDP server
    - Send data from client
    - Verify data received
    - Verify log entries created
    - Verify statistics updated
    - _Requirements: 3.1, 4.2, 5.1, 6.1-6.3, 9.1, 9.2_

  - [x] 14.2 Write integration test for TCP Server end-to-end communication
    - Start TCP server
    - Connect client
    - Send data bidirectionally
    - Verify data received
    - Verify log entries created
    - Verify statistics updated
    - _Requirements: 3.2, 4.2, 5.2, 6.1-6.3, 9.1, 9.2_

  - [x] 14.3 Write integration test for TCP Client end-to-end communication
    - Start external TCP server
    - Connect client
    - Send data
    - Verify data received
    - Verify log entries created
    - Verify statistics updated
    - _Requirements: 3.3, 4.2, 5.3, 6.1-6.3, 9.1, 9.2_

  - [x] 14.4 Commit changes to Git
    - Run `git add .`
    - Run `git commit -m "test: add cross-platform integration tests"`

- [ ] 15. Complete iOS platform implementations
  - [ ] 15.1 Implement iOS UdpSocket
    - Use NSStream or CFSocket APIs for UDP operations
    - Implement bind, send, receive, and close functions
    - Handle iOS-specific threading with dispatch queues
    - _Requirements: 3.1, 10.2_

  - [ ] 15.2 Implement iOS TcpServerSocket
    - Use NSStream or CFSocket APIs for TCP server operations
    - Implement bind, accept, and close functions
    - Handle iOS-specific threading with dispatch queues
    - _Requirements: 3.2, 10.2_

  - [ ] 15.3 Implement iOS TcpClientSocket
    - Use NSStream or CFSocket APIs for TCP client operations
    - Implement connect, send, receive, and close functions
    - Handle iOS-specific threading with dispatch queues
    - _Requirements: 3.3, 10.2_

  - [ ] 15.4 Implement iOS FileLogger
    - Use iOS file system APIs for writing log files
    - Implement write and close functions
    - Handle iOS-specific file paths and permissions
    - _Requirements: 7.5, 10.2_

  - [ ] 15.5 Implement iOS FileReader
    - Use iOS file system APIs for reading files
    - Implement readFile function
    - Handle iOS-specific file paths and permissions
    - _Requirements: 8.3, 10.2_

  - [ ] 15.6 Commit changes to Git
    - Run `git add .`
    - Run `git commit -m "feat: complete iOS platform implementations"`

- [ ] 16. Add Kotest property testing framework
  - [ ] 16.1 Add Kotest dependencies to shared/build.gradle.kts
    - Add io.kotest:kotest-property to commonTest dependencies
    - Add io.kotest:kotest-framework-engine to commonTest dependencies
    - Configure minimum 100 iterations per property test
    - _Requirements: All property-based testing requirements_

  - [ ] 16.2 Commit changes to Git
    - Run `git add .`
    - Run `git commit -m "build: add Kotest property testing framework"`

- [ ] 17. Write remaining property-based tests
  - [ ] 17.1 Write property test for UDP binding
    - **Property 4: UDP binding succeeds with valid configuration**
    - **Validates: Requirements 3.1**

  - [ ] 17.2 Write property test for TCP Server listening
    - **Property 5: TCP Server listening succeeds with valid configuration**
    - **Validates: Requirements 3.2**

  - [ ] 17.3 Write property test for TCP Client connection
    - **Property 6: TCP Client connection succeeds with reachable server**
    - **Validates: Requirements 3.3**

  - [ ] 17.4 Write property test for resource cleanup
    - **Property 7: Stop releases network resources**
    - **Validates: Requirements 3.4**

  - [ ] 17.5 Write property test for connection failure logging
    - **Property 8: Connection failures are logged**
    - **Validates: Requirements 3.5**

  - [ ] 17.6 Write property test for protocol selection
    - **Property 1: Protocol selection updates configuration panel**
    - **Validates: Requirements 1.2**

  - [ ] 17.7 Write property test for send button state
    - **Property 9: Send button enabled with active connection and data**
    - **Validates: Requirements 4.1**

  - [ ] 17.8 Write property test for data transmission
    - **Property 10: Data transmission occurs on send**
    - **Validates: Requirements 4.2**

  - [ ] 17.9 Write property test for sent data logging
    - **Property 11: Sent data is logged with timestamp**
    - **Validates: Requirements 4.3, 6.2**

  - [ ] 17.10 Write property test for received UDP data logging
    - **Property 14: Received UDP data is logged with timestamp**
    - **Validates: Requirements 5.1, 6.3**

  - [ ] 17.11 Write property test for received TCP Server data logging
    - **Property 15: Received TCP Server data is logged with client address**
    - **Validates: Requirements 5.2, 6.3**

  - [ ] 17.12 Write property test for received TCP Client data logging
    - **Property 16: Received TCP Client data is logged with timestamp**
    - **Validates: Requirements 5.3, 6.3**

  - [ ] 17.13 Write property test for timestamp format
    - **Property 17: Timestamp format is consistent**
    - **Validates: Requirements 6.1**

  - [ ] 17.14 Write property test for connection state logging
    - **Property 18: Connection state changes are logged**
    - **Validates: Requirements 6.4**

  - [ ] 17.15 Write property test for log size bounding
    - **Property 19: Log size is bounded**
    - **Validates: Requirements 6.5**

  - [ ] 17.16 Write property test for HEX display format
    - **Property 20: HEX display uses space-separated format**
    - **Validates: Requirements 7.2**

  - [ ] 17.17 Write property test for log mode prefix
    - **Property 21: Log mode prefix is added when enabled**
    - **Validates: Requirements 7.3**

  - [ ] 17.18 Write property test for auto line break
    - **Property 22: Auto line break adds newlines**
    - **Validates: Requirements 7.4**

  - [ ] 17.19 Write property test for file logging
    - **Property 23: Received data is written to file when enabled**
    - **Validates: Requirements 7.5**

  - [ ] 17.20 Write property test for file transmission
    - **Property 24: File contents are transmitted when auto parse enabled**
    - **Validates: Requirements 8.3**

  - [ ] 17.21 Write property test for CR+LF appending
    - **Property 25: CR+LF is appended when AT command mode enabled**
    - **Validates: Requirements 8.4**

  - [ ] 17.22 Write property test for RX counter
    - **Property 26: RX counter increments by received bytes**
    - **Validates: Requirements 9.1**

  - [ ] 17.23 Write property test for TX counter
    - **Property 27: TX counter increments by sent bytes**
    - **Validates: Requirements 9.2**

  - [ ] 17.24 Write property test for statistics reset
    - **Property 28: Statistics reset zeros counters**
    - **Validates: Requirements 9.3**

  - [ ] 17.25 Write property test for cross-platform functionality
    - **Property 30: Core features work on all platforms**
    - **Validates: Requirements 10.1, 10.2, 10.3**

  - [ ] 17.26 Commit changes to Git
    - Run `git add .`
    - Run `git commit -m "test: add comprehensive property-based tests"`

- [ ] 18. Create ReceiveSettingsPanel UI component
  - [ ] 18.1 Create ReceiveSettingsPanel composable
    - Display ASCII/HEX mode selector
    - Display "show log in mode format" checkbox
    - Display "auto line break on receive" checkbox
    - Display "save received to file" checkbox with file path input
    - Wire up to ViewModel state and callbacks
    - _Requirements: 5.4, 5.5, 7.1, 7.2, 7.3, 7.4, 7.5_

  - [ ] 18.2 Integrate ReceiveSettingsPanel into NetworkAssistantScreen
    - Add panel to main layout
    - Connect to ViewModel
    - _Requirements: 5.4, 5.5, 7.1, 7.2, 7.3, 7.4, 7.5_

  - [ ] 18.3 Commit changes to Git
    - Run `git add .`
    - Run `git commit -m "feat: add ReceiveSettingsPanel UI component"`

- [ ] 19. Final checkpoint - Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.
  - Run `git add .`
  - Run `git commit -m "chore: final checkpoint - all features complete"`
  - Run `git tag -a v1.0.0 -m "Network Assistant v1.0.0 - Initial release"`
