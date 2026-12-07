<h1 align="center">Advancement Sets</h1>
<p align="center">Steam & PSN like Achievement Sets for Minecraft</p>
<p align="center">
    <img alt="Discord" src="https://img.shields.io/discord/1579319166777950373">
</p>

<picture>
    <source srcset="assets/example.png">
    <img src="assets/example.png" alt="Advancements Sets Example">
</picture>

# Supported Versions
Currently the mod is only supported on **26.3.0 NeoForge**. Other Modloader & Version support is planned

# How To

### Install Sets
1. Go to your `.minecraft` folder or your instance folder
2. Look for (or create if you have never launched your instance) the `advancementsets` folder
3. Drag and drop your `*.set.json` file into your `advancementsets` folder

### Create Sets
1. Create a `<modname>.set.json` file
2. Fill out required information  
    ```json
    {
        "id": "set_id",
        "name": "Set Name",
        "icon": "minecraft:dirt_block",
        "advancements": [
            "minecraft:story/root",
        ]
    }
    ```
    * All Advancement ID's added into the array will be added into the set
    * You can add multiple sets into one file that will all be tracked separately