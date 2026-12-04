package models.persistencia;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import controllers.ConversionResult;
import controllers.Exceptions.FileFormatException;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import models.Automaton.DFA;

// Guarda y carga una conversión (la expresión regular y su AFD mínimo) en un archivo .json, con Gson.
//
// Forma del archivo:
// {
//   "regex": "(a|b)*abb",
//   "minimalDfa": { "initial_state": ..., "states": [...], "alphabet": [...], "final_states": [...], "delta": [...] }
// }

public class JsonRepository implements Repository<ConversionResult> {

    // Lo que se escribe en el archivo. El AFN y el AFD intermedio no se guardan.
    private record SavedConversion(String regex, DFA minimalDfa) {
    }

    private final Gson gson = new GsonBuilder().enableComplexMapKeySerialization().setPrettyPrinting().create();

    @Override
    public void save(ConversionResult result, File file) {
        try (Writer writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            gson.toJson(new SavedConversion(result.regex(), result.minimalDfa()), writer);
        } catch (IOException e) {
            throw new FileFormatException("Error al guardar el archivo .json: " + e.getMessage(), e);
        }
    }

    @Override
    public ConversionResult load(File file) {
        SavedConversion saved;
        try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            saved = gson.fromJson(reader, SavedConversion.class);
        } catch (IOException e) { // no se pudo leer el archivo
            throw new FileFormatException("Error al leer el archivo .json: " + e.getMessage(), e);
        } catch (RuntimeException e) { // el contenido no es un JSON con la forma esperada
            throw new FileFormatException("El archivo .json no corresponde a una conversión válida", e);
        }

        if (saved == null) throw new FileFormatException("El archivo .json cargado está vacío");
        if (saved.regex() == null || !isComplete(saved.minimalDfa())) {
            throw new FileFormatException("El archivo .json no corresponde a una conversión válida");
        }
        return ConversionResult.ofMinimal(saved.regex(), saved.minimalDfa());
    }

    // Gson deja en null los campos que no vienen en el archivo
    private static boolean isComplete(DFA dfa) {
        return dfa != null && dfa.getStates() != null && dfa.getAlphabet() != null && dfa.getFinal_states() != null
                && dfa.getDelta() != null && dfa.getInitial_state() != null && dfa.hasState(dfa.getInitial_state());
    }
}
