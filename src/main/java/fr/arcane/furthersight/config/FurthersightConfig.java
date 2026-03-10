package fr.arcane.furthersight.config;

import com.cupboard.config.ICommonConfig;
import com.google.gson.JsonObject;

public class FurthersightConfig implements ICommonConfig {
    public int maxRenderDistance = 64;

    @Override
    public JsonObject serialize() {
        final JsonObject root = new JsonObject();
        final JsonObject entry = new JsonObject();
        entry.addProperty("desc:", "Maximum allowed render distance, default 64");
        entry.addProperty("maxRenderDistance", maxRenderDistance);
        root.add("maxRenderDistance", entry);
        return root;
    }

    @Override
    public void deserialize(JsonObject data) {
        maxRenderDistance = data.get("maxRenderDistance").getAsJsonObject().get("maxRenderDistance").getAsInt();
    }
}
