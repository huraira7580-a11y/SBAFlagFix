=== SBAFlagFix (KryptonMC BedWars Flag Plugin) ===

1. BUILD THE .JAR FILE (Choose A or B):
   A) Easiest (No Java needed on PC - GitHub Actions):
      - Extract this ZIP and upload all files (including .github folder) to a new GitHub repo.
      - Go to the "Actions" tab on GitHub -> click the latest run -> download "SBAFlagFix-JAR".
      - Unzip it to get SBAFlagFix-1.0.0.jar.

   B) On PC (if Maven & JDK 17 are installed):
      - Open terminal inside this folder and run: mvn clean package
      - Find the compiled file at: target/SBAFlagFix-1.0.0.jar

2. INSTALL ON YOUR BEDWARS SERVER:
   - Make sure ProtocolLib is installed in your BedWars server's /plugins folder.
   - Upload SBAFlagFix-1.0.0.jar into /plugins.
   - Stop the server.

3. UPDATE CONFIGS:
   - In plugins/BedWars/config.yml -> set scoreboard: enable: false & enabled: false
   - In plugins/SBA/sbaconfig.yml -> set game-scoreboard: enabled: true
   - In plugins/SBA/sbaconfig.yml -> update team-status:
       team-status:
           target-destroyed: §c✗
           target-exists: §a✓
           alive: '%color%#F# %team%: §a✓ §7%you%'
           destroyed: '%color%#F# %team%: §c%players% §7%you%'
           eliminated: '%color%#F# %team%: §c✗ §7%you%'
   - Start the server and join a match!
