package Persistencia;

import com.google.gson.*;
import Domini.Fitxa;

import java.lang.reflect.Type;

/**
 * Adaptador per serialitzar y deserialitzar objectes de tipus Fitxa.
 */
public class FitxaAdapter implements JsonSerializer<Fitxa>, JsonDeserializer<Fitxa> {
    
    /**
     * Funció per serialitzar un objecte de tipus Fitxa a JSON.
     */
    @Override
    public JsonElement serialize(Fitxa src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject result = new JsonObject();
        
        if (src == null) {
            return result;
        }
        
        result.addProperty("lletra", src.getLletra());
        result.addProperty("valor", src.getValor());
        
        
        if (src.getClass().getDeclaredFields().length > 2) {
            try {
                boolean isBlank = (boolean) src.getClass().getMethod("isBlank").invoke(src);
                result.addProperty("blank", isBlank);
            } catch (Exception e) {
                
            }
        }
        
        return result;
    }
    
    /**
     * Funció per deserialitzar un JSON a un objecte de tipus Fitxa.
     */
    @Override
    public Fitxa deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) 
            throws JsonParseException {
        
        if (json == null || !json.isJsonObject()) {
            throw new JsonParseException("JSON inválido para deserializar a Fitxa");
        }
        
        JsonObject jsonObject = json.getAsJsonObject();
        
        String lletra = jsonObject.get("lletra").getAsString();
        int valor = jsonObject.get("valor").getAsInt();
        
        return new Fitxa(lletra, valor);
    }
}