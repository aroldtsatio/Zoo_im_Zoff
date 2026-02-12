# Zoff_im_Zoo

## Current State of the Application

- The Server/Client structure is there.
- There's a functional server that can connect clients and they can communicate by sending packets.
- The Server runs on an SCI server, clients connect to a fixed hostname / port.
- The Client Prototype GUI/functionality is there.
- A game can be started and the Cards are dealt.
- You can see the Hand that was dealt to you.
- The Cards have properties like Name & enemies, by which they can be beaten.
- The Player can register and login to his account.
- The Player can create a lobby and join an existing one

## In Progress

- Game MVP, first playable round

## Future Plans:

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

Or, to skip tests:
```shell
mvn package -Pexec -Dmaven.test.skip=true
```

To test the build:
```shell
mvn test
```

To run the client application from the command line:
```shell
java -jar ./target/Client-runnable.jar
```

To connect the client to a server running on localhost, not remotely:
```shell
java -jar ./target/Client-runnable.jar -l
```

There is also a bash script, so if on linux, simply run:
```shell
./run Client -l
```

To run the server locally hosted on your machine, run:
```
java -jar ./target/Server-runnable.jar
```

There is also a bash script, so if on linux, simply run:
```shell
./restart
```
This will kill all current java instances and run the server from the `.jar`.

To kill the currently running server, recompile and restart:
```shell
./restart -c
```

This will run the above command for you. You can also pass the `-l` flag.

To debug the game table in the client:
```shell
java -DdebugScreen=gametable -jar ./target/Client-runnable.jar -l
```

To skip the login:
```shell
java -DdebugScreen=gametable -DclientName=playerA -jar ./target/Client-runnable.jar -l
```

You don't need to run the server, the tests will do so locally and the actual server is deployed.
The client connects automatically to a fixed hostname/port.
