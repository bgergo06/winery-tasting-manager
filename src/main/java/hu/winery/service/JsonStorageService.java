package hu.winery.service;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import hu.winery.domain.*;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class JsonStorageService {
    private final Gson gson;

    public JsonStorageService() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(Wine.class, new WinePolymorphicAdapter())
                .create();
    }

    public void saveWines(List<Wine> wines, Path filePath) throws WineryException {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            Type listType = new TypeToken<List<Wine>>() {}.getType();
            try (Writer writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                gson.toJson(wines, listType, writer);
            }
        } catch (IOException e) {
            throw new WineryException("Hiba történt a borok JSON fájlba mentésekor: " + filePath, e);
        }
    }

    public List<Wine> loadWines(Path filePath) throws WineryException {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }
        try (Reader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            Type listType = new TypeToken<List<Wine>>() {}.getType();
            List<Wine> loaded = gson.fromJson(reader, listType);
            return loaded != null ? loaded : new ArrayList<>();
        } catch (IOException | JsonParseException e) {
            throw new WineryException("Hiba történt a borok JSON fájlból történő betöltésekor: " + filePath, e);
        }
    }

    public void saveSessions(List<TastingSession> sessions, Path filePath) throws WineryException {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            try (Writer writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                gson.toJson(sessions, writer);
            }
        } catch (IOException e) {
            throw new WineryException("Hiba történt a kóstolási napló JSON mentésekor: " + filePath, e);
        }
    }

    public List<TastingSession> loadSessions(Path filePath) throws WineryException {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }
        try (Reader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            Type listType = new TypeToken<List<TastingSession>>() {}.getType();
            List<TastingSession> loaded = gson.fromJson(reader, listType);
            return loaded != null ? loaded : new ArrayList<>();
        } catch (IOException | JsonParseException e) {
            throw new WineryException("Hiba történt a kóstolási napló betöltésekor: " + filePath, e);
        }
    }

    private static class WinePolymorphicAdapter implements JsonSerializer<Wine>, JsonDeserializer<Wine> {
        private static final String TYPE_FIELD = "wineType";

        @Override
        public JsonElement serialize(Wine src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject jsonObject = context.serialize(src, src.getClass()).getAsJsonObject();
            jsonObject.addProperty(TYPE_FIELD, src.getClass().getSimpleName());
            return jsonObject;
        }

        @Override
        public Wine deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            JsonObject jsonObject = json.getAsJsonObject();
            JsonElement typeElement = jsonObject.get(TYPE_FIELD);
            if (typeElement == null) {
                throw new JsonParseException("Hiányzó 'wineType' mező a JSON objektumban.");
            }
            String typeName = typeElement.getAsString();
            return switch (typeName) {
                case "RedWine" -> context.deserialize(jsonObject, RedWine.class);
                case "WhiteWine" -> context.deserialize(jsonObject, WhiteWine.class);
                case "SparklingWine" -> context.deserialize(jsonObject, SparklingWine.class);
                default -> throw new JsonParseException("Ismeretlen bortípus a JSON-ben: " + typeName);
            };
        }
    }
}