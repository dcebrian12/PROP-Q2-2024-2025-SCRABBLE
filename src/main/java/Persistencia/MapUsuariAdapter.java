package Persistencia;

import com.google.gson.*;
import Domini.Usuari;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

/**
 * Adaptador per serialitzar y deserialitzar objectes de tipus HashMap(String, Usuari).
 */
public class MapUsuariAdapter implements JsonSerializer<HashMap<String, Usuari>>, JsonDeserializer<HashMap<String, Usuari>> {
    
    /**
     * Serialitza un mapa d'usuaris a un objecte JSON.
     */
    @Override
    public JsonElement serialize(HashMap<String, Usuari> src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject result = new JsonObject();
        
        for (Map.Entry<String, Usuari> entry : src.entrySet()) {
            String key = entry.getKey();
            Usuari usuari = entry.getValue();
            
            if (usuari != null) {
                JsonElement usuariJson = context.serialize(usuari, Usuari.class);
                result.add(key, usuariJson);
            }
        }
        
        return result;
    }
    
    /**
     * Deserialitza un objeto JSON a un mapa d'usuaris.
     */
    @Override
    public HashMap<String, Usuari> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) 
            throws JsonParseException {
        
        HashMap<String, Usuari> result = new HashMap<>();
        
        if (json == null || !json.isJsonObject()) {
            return result;
        }
        
        JsonObject jsonObject = json.getAsJsonObject();
        
        for (Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            String key = entry.getKey();
            JsonElement value = entry.getValue();
            
            if (value != null && value.isJsonObject()) {
                try {
                    Usuari usuari = context.deserialize(value, Usuari.class);
                    
                    if (usuari != null) {
                        if (usuari.getNom() == null || usuari.getNom().isEmpty()) {
                            usuari.setNom(key);
                        }
                        
                        result.put(key, usuari);
                    }
                } catch (Exception e) {
                }
            }
        }
        
        return result;
    }
}