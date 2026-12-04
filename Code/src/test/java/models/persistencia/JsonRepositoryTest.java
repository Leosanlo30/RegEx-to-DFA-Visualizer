package models.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import controllers.ConversionResult;
import controllers.Exceptions.FileFormatException;
import controllers.RegexConverter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import models.Automaton.DFA;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JsonRepositoryTest {

    private final JsonRepository repository = new JsonRepository();

    @TempDir
    Path folder;

    private File file(String name, String content) throws IOException {
        Path path = folder.resolve(name);
        Files.writeString(path, content);
        return path.toFile();
    }

    @Test
    void saveAndLoad_keepTheRegexAndTheAutomaton() {
        ConversionResult original = new RegexConverter().convert("(a|b)*abb");
        File file = folder.resolve("conversion.json").toFile();

        repository.save(original, file);
        ConversionResult loaded = repository.load(file);

        assertEquals("(a|b)*abb", loaded.regex());
        DFA dfa = loaded.minimalDfa();
        assertEquals(original.minimalDfa().getStates(), dfa.getStates());
        assertEquals(original.minimalDfa().getDelta(), dfa.getDelta());
        assertEquals(original.minimalDfa().getInitial_state(), dfa.getInitial_state());
        assertTrue(dfa.accepts("babb"));
        assertFalse(dfa.accepts("ab"));
        assertFalse(loaded.hasPipeline());
    }

    @Test
    void saveAndLoad_keepTheEpsilonSymbol() {
        File file = folder.resolve("epsilon.json").toFile();

        repository.save(new RegexConverter().convert("(a|ε)b"), file);

        assertEquals("(a|ε)b", repository.load(file).regex());
    }

    @Test
    void load_emptyFile_throws() throws IOException {
        FileFormatException ex = assertThrows(FileFormatException.class, () -> repository.load(file("vacio.json", "")));

        assertEquals("El archivo .json cargado está vacío", ex.getMessage());
    }

    @Test
    void load_jsonWithoutAConversion_throws() throws IOException {
        assertThrows(FileFormatException.class, () -> repository.load(file("otro.json", "{\"nombre\": \"x\"}")));
        assertThrows(FileFormatException.class, () -> repository.load(file("roto.json", "{ esto no es json")));
        assertThrows(FileFormatException.class, () -> repository.load(file("lista.json", "[1, 2, 3]")));
    }

    @Test
    void load_missingFile_throws() {
        assertThrows(FileFormatException.class, () -> repository.load(folder.resolve("no-existe.json").toFile()));
    }
}
