package automandza.convenient_additions.world;

//imports
import automandza.convenient_additions.ConvenientAdditionsMod;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.LevelResource;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;



            /* file format
                <playerName>|<dataID>|<ench1Name>:<ench1Level>,<ench2Name>:<ench2Level>
            */



public class ConvAddPlayerSavedData {
    public static String getPlayerStringDataFromServer(ServerLevel svrLevel, Player plyr, String dataID){
        // Data to be written in file if blank
        String blankText = "hard luck";
        // The path of the directory to be created
        Path savesPath = svrLevel.getServer().getWorldPath(LevelResource.ROOT).normalize().toAbsolutePath().resolve(ConvenientAdditionsMod.MODID);
        // The text file being edited / created
        File playerDataFile = new File(savesPath+"\\playerData.txt");

        try {
            // Defining the file name of the file
            Path fileName = Path.of(playerDataFile.toString());

            if (Files.readAllLines(fileName).isEmpty()) {
                // Write to file if empty
                Files.writeString(fileName, blankText);
            }

            // Reading the content of the file
            List<String> fileContent = Files.readAllLines(fileName);

            /* file format
                <playerName>|<dataID>|<ench1Name>:<ench1Level>,<ench2Name>:<ench2Level>
            */
            if (!fileContent.getFirst().equals("hard luck")) {
                for (String fileFullLine : fileContent) {
                    // removes random brackets
                    fileFullLine = fileFullLine.replace("[","").replace("]", "");

                    String foundPlrName = fileFullLine.substring(0, fileFullLine.indexOf("|")); // <playerName>
                    String foundDataID = fileFullLine.substring(fileFullLine.indexOf("|")+1); // <dataID>|<dataValue>
                    String foundDataString = foundDataID.substring(foundDataID.indexOf("|")+1); // <dataValue>
                    foundDataID = foundDataID.substring(0, foundDataID.indexOf("|")); // <dataID>

                    // player name and dataID match
                    if (plyr.getName().toString().equals(foundPlrName) && dataID.equals(foundDataID)){
                        return foundDataString;
                    }
                }
            } else {
                //System.out.println("File is empty");
            }

        } catch (IOException e) {
            System.out.println("Warning: " + e.getMessage());
            System.out.println("Likely files were not created yet, should be fixed automatically");

            // Create a File object representing the directory
            File directory = new File(savesPath.toString());
            // Attempt to create the directory
            boolean directoryCreated = directory.mkdir();
            if (directoryCreated) {
                System.out.println("Directory created successfully at: " + savesPath.toString());
            } else {
                System.err.println("Failed to create directory. It may already exist at: " + savesPath.toString());
            }

            try {
                // Method createNewFile() method creates blank file.
                if (playerDataFile.createNewFile()){
                    System.out.println("created file at="+savesPath);
                }
            } catch (IOException ei) {
                System.err.println("An error occurred: " + ei.getMessage());
            }
        }

        return blankText;
    }


    public static void setPlayerDataOnWorldFile(ServerLevel svrLevel, Player player, String dataID, String value) {
        // The path of the directory to be created
        Path savesPath = svrLevel.getServer().getWorldPath(LevelResource.ROOT).normalize().toAbsolutePath().resolve(ConvenientAdditionsMod.MODID);
        // The text file being edited / created
        File playerDataFile = new File(savesPath+"\\playerData.txt");

        try {
            // Defining the file name of the file
            Path fileName = Path.of(playerDataFile.toString());

            /* file format
                <playerName>|<dataID>|<ench1Name>:<ench1Level>,<ench2Name>:<ench2Level>
            */

            // Reading the content of the file
            List<String> initialFileContent = Files.readAllLines(fileName);
            String lineToAdd = player.getName().toString()+"|"+dataID+"|"+value;

            if (!initialFileContent.getFirst().equals("hard luck")){
                int i = 0;
                boolean dataFound = false;
                for (String fileFullLine : initialFileContent){
                    // removes random brackets
                   fileFullLine = fileFullLine.replace("[","").replace("]", "");

                    String foundPlrName = fileFullLine.substring(0, fileFullLine.indexOf("|")); // <playerName>
                    String foundDataID = fileFullLine.substring(fileFullLine.indexOf("|")+1); // <dataID>|<dataValue>
                    String foundDataString = foundDataID.substring(foundDataID.indexOf("|")+1); // <dataValue>
                    foundDataID = foundDataID.substring(0, foundDataID.indexOf("|")); // <dataID>

                    if (player.getName().toString().equals(foundPlrName) && dataID.equals(foundDataID)){
                         initialFileContent.set(i, lineToAdd);
                        dataFound = true;
                    }
                    i++;
                }

                if (!dataFound){
                    initialFileContent.add(lineToAdd);
                }
                Files.write(fileName, initialFileContent);

            } else {
                // Write to file if empty
                Files.writeString(fileName, lineToAdd);
            }


        } catch (IOException e) {
            System.out.println("Warning: " + e.getMessage());
        }
    }

         /*
        if (!ConvAddPacketHandler.players.isEmpty()) {
            if (ConvAddPacketHandler.players.contains(plyr.toString())) {
                if (ConvAddPacketHandler.stringDataNames.contains(dataID)) {
                    return ConvAddPacketHandler.playerStrings.get(ConvAddPacketHandler.players.indexOf(plyr.toString())).get(ConvAddPacketHandler.stringDataNames.indexOf(dataID));
                }
            }
        }

        return "hard luck";
    }
         */

}
