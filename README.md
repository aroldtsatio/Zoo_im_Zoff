# Zoff_im_Zoo

## Current State of the Application

The Server/Client structure is there.
There's a functional server that can connect clients and they can communicate by sending packets.
The Client Prototype GUI/functionality is there.
A game can be started and the Cards are dealt.

## In Progress

- Card basics

## Future Plans:

- More fleshed out client, a menu, playercount selection
- Game MVP, cards get displayed (client)
- Show the game on a table (client), choose a nickname and view card hand (server/client)
- Playable first round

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
The server runs on port 1234
