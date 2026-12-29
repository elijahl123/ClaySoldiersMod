![](https://raw.githubusercontent.com/SanAndreasP/ClaySoldiersMod/c68469697af8eb163348182866e35ebd62c6fc13/resources/assets/claysoldiers/logo.png)
===============
A Minecraft Mod which adds tiny clay soldiers and additional content for those.

### For Players:
This version runs on **Minecraft 26.4.1** with the [Fabric Loader](https://fabricmc.net/use/) and needs the [Fabric API](https://modrinth.com/mod/fabric-api).
Put the jar files of this mod and the Fabric API into your `mods` folder. For multiplayer, both need to be installed on the server and on all clients.<br>
The configuration can be found in `config/claysoldiers.json5` after the first launch.

If you experience any bug, issue, crash whilst using this mod or you have any feature request, feel free to open a new issue in this repository.

### For Modders:
If you want to add a new feature / possible bugfix to the mod, feel free to fork this repo, make your changes and make a Pull Request. Read the ***For Developers*** section below on how to get a workspace built.<br>
If you want to develop an addon for this mod, add the jar file as a dependency and implement `ICsmPlugin` (new teams, upgrades and effects) and, for the client side, `ICsmClientPlugin` (render layers and lexicon entries).
Register them in your `fabric.mod.json` with the entrypoints `claysoldiers` and `claysoldiers_client`.

### For Developers
You need the Java Development Kit (JDK) 25.
* `./gradlew build` creates the jar file in `build/libs` and runs the server tests
* `./gradlew runClient` starts the game with the mod
* `./gradlew runGameTest` runs the tests on a server, `./gradlew runClientGameTest` starts a client which saves screenshots to `build/run/clientGameTest/screenshots`
* To use an IDE, open the folder as a Gradle project. The run configurations are created automatically.


Have fun playing :squirrel:
