package lab4.scene;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

public final class SceneCatalog {
    private final Map<String, Scene> scenes = new LinkedHashMap<>();

    public void put(Scene scene) {
        scenes.put(scene.name(), scene);
    }

    public void activate(String name) {
        Scene scene = scenes.get(name);
        if (scene == null) {
            throw new NoSuchElementException("场景未配置：" + name);
        }
        scene.activate();
    }
}
