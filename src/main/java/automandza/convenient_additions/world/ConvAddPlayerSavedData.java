package automandza.convenient_additions.world;

//imports
import automandza.convenient_additions.ConvenientAdditionsMod;
import automandza.convenient_additions.network.ConvAddPacketHandler;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;


public class ConvAddPlayerSavedData {
    // very stupid but that's how it is (unreadable don't even try)
    public static final DeferredRegister<Identifier> CONV_ADD_PLAYER_DATA = DeferredRegister.create(BuiltInRegistries.CUSTOM_STAT, ConvenientAdditionsMod.MODID);


    public static String getPlayerStringDataFromServer(Player plyr, String dataID){
        if (!ConvAddPacketHandler.players.isEmpty()) {
            if (ConvAddPacketHandler.players.contains(plyr.toString())) {
                if (ConvAddPacketHandler.stringDataNames.contains(dataID)) {
                    return ConvAddPacketHandler.playerStrings.get(ConvAddPacketHandler.players.indexOf(plyr.toString())).get(ConvAddPacketHandler.stringDataNames.indexOf(dataID));
                }
            }
        }

        return "hard luck";
    }

        /*Identifier playerSavedStringIdentifier = Identifier.fromNamespaceAndPath(ConvenientAdditionsMod.MODID, dataID.toLowerCase());
        String savesPathStr = "\\run\\saves\\";
        String directoryName = ConvenientAdditionsMod.MODID;

        // Specify the path of the directory to be created
        String directoryPath = savesPathStr + directoryName;
        // Create a File object representing the directory
        File directory = new File(directoryPath);
        // Attempt to create the directory
        boolean directoryCreated = directory.mkdir();
        if (directoryCreated) {
            System.out.println("Directory created successfully at: " + directoryPath);
        } else {
            System.out.println("Failed to create directory. It may already exist at: " + directoryPath);
        }

        // Data to be written in file
        String text = "Welcome to GeeksforGeeks\nHappy Learning!";

        String path = savesPathStr+playerSavedStringIdentifier.toString().replace(":","\\");
        System.out.println("path="+path);
        File file1 = new File(path+".txt");

        try {
            // Method createNewFile() method creates blank file.
            if (file1.createNewFile()){
                System.out.println("created file at="+path);
            }
        } catch (IOException e) {
            System.err.println("An error occurred: " + e.getMessage());
        }

        try {
            // Defining the file name of the file
            Path fileName = Path.of(path);
            Files.writeString(fileName, text);

            // Reading the content of the file
            String fileContent = Files.readString(fileName);

            // Printing the content inside the file
            System.out.println(fileContent);
        } catch (IOException e) {
            System.err.println("An error occurred: " + e.getMessage());
        }

        return "hard luck";
    }
*/

    public static void register(IEventBus eventBus){
        CONV_ADD_PLAYER_DATA.register(eventBus);
    }

}
