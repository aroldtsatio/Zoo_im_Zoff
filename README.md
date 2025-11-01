# Zoff_im_Zoo

## Current State of the Application

There are placeholders for both the client and server application.
The packet and I/O stream structure is there.

## In Progress

- WIP: Basic Server, get/send data from/to client
- WIP: Basic Client, GUI/buttons, fetching/uploading simple data from/to server

## Future Plans:

- More fleshed out client, a menu, playercount selection
- Game MVP, cards get dealt (server) / displayed (client)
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
