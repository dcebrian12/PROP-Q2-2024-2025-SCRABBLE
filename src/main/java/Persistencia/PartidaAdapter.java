package Persistencia;

import com.google.gson.*;
import Domini.Partida;
import Domini.Persona;
import Domini.Usuari;
import Domini.Taulell;
import Domini.Fitxa;
import Domini.Bossa;
import Domini.Bot;

import java.lang.reflect.Type;
import java.util.List;
import java.util.ArrayList;

/**
 * Adaptador per serialitzar y deserialitzar objectes de tipus Partida. Per a serialitzar guarda els noms dels
 * jugadors (i no l'objecte Usuari La resta d'atributs es guarden de manera estandard, utilitzant els adaptadors 
 * necessaris per atributs que representen objectes.
 * Per deserialitzar, es reconstrueixen els objectes de tipus Usuari a partir dels noms guardats en el JSON i afegeix 
 * uns Usuaris dummy inexistents, que desprès son reconstruits al ControladorDomini.
 */
public class PartidaAdapter implements JsonSerializer<Partida>, JsonDeserializer<Partida> {
    
    /**
     * Funció per serialitzar un objecte de tipus Partida a JSON.
     */
    @Override
    public JsonElement serialize(Partida src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject result = new JsonObject();
        
        if (src == null) {
            return result;
        }
        
        result.addProperty("nom", src.getNom());
        result.addProperty("idioma", src.getIdioma());
        result.addProperty("partidaAcabada", src.getPartidaAcabada());
        result.addProperty("partidaPausada", src.getPartidaPausada());
        result.addProperty("tornActual", src.getTornActualIndex());
            
        
        JsonArray puntuacionsArray = new JsonArray();
        List<Integer> puntuacions = src.getPuntuacions();
        for (Integer puntuacio : puntuacions) {
            puntuacionsArray.add(puntuacio);
        }
        result.add("puntuacions", puntuacionsArray);
        
        JsonArray jugadorsArray = new JsonArray();
        List<Usuari> jugadors = src.getJugadors();
        for (Usuari jugador : jugadors) {
            if (jugador != null) {
                jugadorsArray.add(jugador.getNom());
            }
        }
        result.add("jugadorsIds", jugadorsArray);
        
        Taulell taulell = src.getTaulell();
        if (taulell != null) {
            JsonElement taulellJson = context.serialize(taulell);
            result.add("taulell", taulellJson);
        }
        
        JsonArray atrilsArray = new JsonArray();
        List<List<Fitxa>> atrils = src.getAtrils();
        for (List<Fitxa> atril : atrils) {
            JsonArray atrilArray = new JsonArray();
            for (Fitxa fitxa : atril) {
                JsonElement fitxaJson = context.serialize(fitxa);
                atrilArray.add(fitxaJson);
            }
            atrilsArray.add(atrilArray);
        }
        result.add("atrils", atrilsArray);
        
        Bossa bossa = src.getBossa();
        if (bossa != null) {
            JsonElement bossaJson = context.serialize(bossa);
            result.add("bossa", bossaJson);
        }
        
        return result;
    }
    
    /**
     * Funció per deserialitzar un JSON a un objecte de tipus Partida.
     */
    @Override
    public Partida deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) 
            throws JsonParseException {
        
        if (json == null || !json.isJsonObject()) {
            throw new JsonParseException("JSON inválido para deserializar a Partida");
        }
        
        JsonObject jsonObject = json.getAsJsonObject();
        
        String nom = jsonObject.has("nom") ? jsonObject.get("nom").getAsString() : "";
        String idioma = jsonObject.has("idioma") ? jsonObject.get("idioma").getAsString() : "catalan";
        
        Partida partida = new Partida(nom, idioma);
        
        if (jsonObject.has("partidaAcabada")) {
            boolean acabada = jsonObject.get("partidaAcabada").getAsBoolean();
            if (acabada) partida.acabarPartida();
        }
        
        if (jsonObject.has("partidaPausada")) {
            boolean pausada = jsonObject.get("partidaPausada").getAsBoolean();
            if (pausada) partida.guardarPartida();
        }
        
        if (jsonObject.has("tornActual")) {
            int tornActual = jsonObject.get("tornActual").getAsInt();
            partida.setTornActual(tornActual);
        }
        
        if (jsonObject.has("puntuacions")) {
            JsonArray puntuacionsArray = jsonObject.getAsJsonArray("puntuacions");
            List<Integer> puntuacions = new ArrayList<>();
            for (JsonElement element : puntuacionsArray) {
                puntuacions.add(element.getAsInt());
            }
            partida.setPuntuacions(puntuacions);
        }
        
        if (jsonObject.has("taulell")) {
            Taulell taulell = context.deserialize(
            jsonObject.get("taulell"), Taulell.class);
            partida.setTaulell(taulell);
        }
        
        if (jsonObject.has("atrils")) {
            JsonArray atrilsArray = jsonObject.getAsJsonArray("atrils");
            List<List<Fitxa>> atrils = new ArrayList<>();
            
            for (JsonElement atrilElement : atrilsArray) {
                JsonArray atrilArray = atrilElement.getAsJsonArray();
                List<Fitxa> atril = new ArrayList<>();
                
                for (JsonElement fitxaElement : atrilArray) {
                    Fitxa fitxa = context.deserialize(fitxaElement, Fitxa.class);
                    atril.add(fitxa);
                }
                
                atrils.add(atril);
            }
            
            partida.setAtrils(atrils);
        }
        
        if (jsonObject.has("bossa")) {
            Bossa bossa = context.deserialize(
                jsonObject.get("bossa"), 
                Bossa.class);
            partida.setBossa(bossa);
        }
        
        if (jsonObject.has("jugadorsIds")) {
            JsonArray jugadorsArray = jsonObject.getAsJsonArray("jugadorsIds");
            List<String> jugadorsIds = new ArrayList<>();
            
            for (JsonElement element : jugadorsArray) {
                String name = element.getAsString();
                Usuari jugador;
                if (name.equals("bot"))
                    jugador = Bot.getInstance(); 
                else jugador = new Persona(name, "", "", "", "");
                partida.addJugadorPersistencia(jugador);
            }
            
        }        
        return partida;
    }
}