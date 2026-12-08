package mistakenotebook.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import mistakenotebook.model.Mistake;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public final class NotebookStore {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public record SavedNote(String topic, String question, String answer, String whyWrong,
                            String photoPath, int missed, boolean fixed) {}

    public record SavedNotebook(int xp, List<SavedNote> notes) {}

    private final Path file;

    public NotebookStore() {
        this(Path.of(System.getProperty("user.home"), ".schrodingers-note", "notebook.json"));
    }

    public NotebookStore(Path file) {
        this.file = file;
    }

    public SavedNotebook load() throws IOException {
        if (!Files.exists(file)) return new SavedNotebook(0, List.of());

        SavedNotebook saved = MAPPER.readValue(file.toFile(), SavedNotebook.class);
        if (saved == null || saved.xp() < 0 || saved.notes() == null) {
            throw new IOException("The saved notebook has an invalid format.");
        }
        for (SavedNote note : saved.notes()) {
            if (note == null || note.topic() == null || note.topic().isBlank()
                || note.question() == null || note.question().isBlank() || note.missed() < 0) {
                throw new IOException("The saved notebook contains an invalid note.");
            }
        }
        return saved;
    }

    public void save(List<Mistake> notes, int xp) throws IOException {
        if (xp < 0) throw new IllegalArgumentException("XP cannot be negative.");

        List<SavedNote> savedNotes = new ArrayList<>(notes.size());
        for (Mistake note : notes) {
            savedNotes.add(new SavedNote(note.getTopic(), note.getQuestion(), note.getAnswer(),
                note.getWhyWrong(), note.getPhotoPath(), note.getMissed(), note.isFixed()));
        }

        Path parent = file.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path temporaryFile = Files.createTempFile(parent, "notebook-", ".tmp");
        try {
            MAPPER.writerWithDefaultPrettyPrinter()
                .writeValue(temporaryFile.toFile(), new SavedNotebook(xp, savedNotes));
            try {
                Files.move(temporaryFile, file, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }
}
