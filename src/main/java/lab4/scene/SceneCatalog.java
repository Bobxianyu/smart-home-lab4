package lab4.scene;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public final class SceneCatalog {
    private final Map<String, Scene> scenes = new LinkedHashMap<>();

    public void put(Scene scene) {
        // 同名场景整体替换，不能把已删除的命令拼回新配置。
        scenes.put(scene.name(), scene);
    }

    public List<String> names() {
        return List.copyOf(scenes.keySet());
    }

    public void activate(String name) {
        Scene scene = name == null ? null : scenes.get(name.strip());
        if (scene == null) {
            throw new NoSuchElementException("场景未配置：" + name);
        }
        scene.execute();
    }
}
