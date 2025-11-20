# Zoff_im_Zoo

## Current State of the Application

The Server/Client structure is there.
There's a functional server that can connect clients and they can communicate by sending packets.
The Client Prototype GUI/functionality is there.
A game can be started and the Cards are dealt.
The Cards have properties like Name & enemies, by which they can be beaten.

## In Progress

- Game MVP, first playable round

## Future Plans:

- allow multiple lobbies at once
- calculate & display player score

## Future Maybes:

- Assets instead of placeholders

## TO BUILD FROM SOURCE:

Make sure you have `maven` and a capable `JRE` (23+) installed. The following commands are assumed
to be run from the project root folder (where the `pom.xml` file is located).

To compile & package the project correctly:
```shell
mvn package -Pexec
```

To run the client application from the command line:
```shell
java -jar ./target/Client-runnable.jar
```

To run the server application from the command line:
```shell
java -jar ./target/Server-runnable.jar
```

The server connects automatically to port 1234.
