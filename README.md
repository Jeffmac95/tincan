# Tincan

A lightweight terminal-based chat server written in Java using sockets and multithreading.

___

## Features
* Real-time messaging
* Multiple clients supported
* Multithreaded server
* Chat rooms
* Colored text
* Simple command protocol

## Commands
* `/who`
* `/rooms`
* `/join [roomname]`
* `/quit`

## Running Tincan
Start the server:
```
javac src/Server.java && java -cp src Server
```
Connect as a client:
```
javac src/Client.java && java -cp src Client
```
Or connect via netcat:
```
nc localhost 5000
```

## Tech Stack
* Java 21 (Oracle OpenJDK 21.0.4)
* TCP Sockets
* Multithreading
* ANSI colors