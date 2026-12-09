package util;

import java.io.*;

public class SaveManager {
    private static final String SAVE_DIRECTORY = "saves";

    public void save(GameSaveData data) throws IOException {
        File directory = new File(SAVE_DIRECTORY);
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("Folder penyimpanan tidak dapat dibuat.");
        }
        File target = new File(directory, "nexus-defense.save");
        try (ObjectOutputStream output = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(target)))) {
            output.writeObject(data);
        }
    }

    public GameSaveData load() throws IOException, ClassNotFoundException {
        File target = new File(SAVE_DIRECTORY, "nexus-defense.save");
        if (!target.isFile()) throw new FileNotFoundException("Belum ada save game.");
        try (ObjectInputStream input = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(target)))) {
            Object value = input.readObject();
            if (!(value instanceof GameSaveData)) {
                throw new IOException("Format save game tidak dikenali.");
            }
            return (GameSaveData) value;
        }
    }

    public boolean hasSave() {
        return new File(SAVE_DIRECTORY, "nexus-defense.save").isFile();
    }
}
